package com.grammalens.translator.infrastructure.openai

import com.grammalens.translator.domain.model.AnalysisDetailLevel
import com.grammalens.translator.domain.model.GrammarPoint
import com.grammalens.translator.domain.model.TranslationAnalysis
import com.grammalens.translator.domain.model.TranslationDirection
import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.model.WordToken
import com.grammalens.translator.domain.model.WordType
import com.grammalens.translator.domain.service.TranslationService
import com.grammalens.translator.infrastructure.openai.dto.OpenAiChatRequest
import com.grammalens.translator.infrastructure.openai.dto.OpenAiMessage
import com.grammalens.translator.infrastructure.openai.dto.OpenAiResponseFormat
import com.grammalens.translator.infrastructure.openai.dto.StructuredTranslationPayload

/**
 * OpenAiTranslationServiceはOpenAI APIを用いた翻訳処理を提供するサービスクラスです。
 * APIキーの解決、リクエスト生成、レスポンス解析、フォールバック戦略などを担当します。
 * @property chatClient OpenAIチャットクライアント
 * @property promptFactory プロンプト生成ファクトリ
 * @property responseParser レスポンス解析器
 * @property defaultApiKey デフォルトAPIキー
 */
class OpenAiTranslationService(
    private val chatClient: OpenAiChatClient,
    private val promptFactory: OpenAiPromptFactory,
    private val responseParser: OpenAiResponseParser,
    private val defaultApiKey: String?
) : TranslationService {
    // 翻訳処理のエントリーポイント。必要なパラメータを受け取り内部処理へ委譲。
    override suspend fun translate(
        inputText: String,
        direction: TranslationDirection,
        apiKeyOverride: String?,
        model: String,
        detailLevel: AnalysisDetailLevel
    ): TranslationResult {
        return translateInternal(
            inputText = inputText,
            direction = direction,
            apiKeyOverride = apiKeyOverride,
            model = model,
            detailLevel = detailLevel
        )
    }

    /**
     * 実際の翻訳処理。APIキー解決、リクエスト生成、フォールバック戦略、レスポンス解析を行う。
     * @param inputText 入力テキスト
     * @param direction 翻訳方向
     * @param apiKeyOverride APIキーの上書き
     * @param model 使用するモデル名
     * @param detailLevel 分析詳細レベル
     * @param forceCompact コンパクト出力を強制するか
     * @return 翻訳結果
     * @throws IllegalStateException 出力が途中で切れた場合
     * @throws IllegalArgumentException 翻訳結果が空の場合
     */
    private suspend fun translateInternal(
        inputText: String,
        direction: TranslationDirection,
        apiKeyOverride: String?,
        model: String,
        detailLevel: AnalysisDetailLevel,
        forceCompact: Boolean = false
    ): TranslationResult {
        // APIキー解決とフォールバック戦略をこのサービス層で制御する。
        val apiKey = resolveApiKey(apiKeyOverride)
        val resolvedMaxTokens = resolveMaxTokens(detailLevel, forceCompact)
        val request = OpenAiChatRequest(
            model = model,
            temperature = 0.2,
            maxTokens = resolvedMaxTokens,
            responseFormat = OpenAiResponseFormat(type = "json_object"),
            messages = listOf(
                OpenAiMessage(role = "system", content = promptFactory.buildSystemPrompt(detailLevel, forceCompact)),
                OpenAiMessage(role = "user", content = promptFactory.buildUserPrompt(inputText, direction, detailLevel, forceCompact))
            )
        )
        val rawResponse = chatClient.createChatCompletion(apiKey, request)
        if (responseParser.hasLengthFinishReason(rawResponse)) {
            // 長さ超過時は detailLevel を段階的に下げ、最後に compact で救済する。
            val fallback = nextLowerLevel(detailLevel)
            if (fallback != null) {
                return translateInternal(
                    inputText = inputText,
                    direction = direction,
                    apiKeyOverride = apiKeyOverride,
                    model = model,
                    detailLevel = fallback,
                    forceCompact = forceCompact
                )
            }
            if (!forceCompact) {
                return translateInternal(
                    inputText = inputText,
                    direction = direction,
                    apiKeyOverride = apiKeyOverride,
                    model = model,
                    detailLevel = AnalysisDetailLevel.SIMPLE,
                    forceCompact = true
                )
            }
            throw IllegalStateException("出力が上限に達して途中で切れました。入力文を短くして再試行してください。")
        }
        val payload = normalizePayload(
            payload = responseParser.parse(rawResponse),
            detailLevel = detailLevel,
            forceCompact = forceCompact
        )
        val translationText = payload.translation.trim()
        require(translationText.isNotEmpty()) { "翻訳結果が空です。" }

        val grammarPoints = payload.grammar.map { GrammarPoint(it.label, it.value) }
        val wordTokens = payload.words.map {
            WordToken(
                word = it.word,
                reading = it.reading?.ifBlank { null },
                type = WordType.fromApiValue(it.type),
                meaning = it.meaning
            )
        }

        return TranslationResult(
            inputText = inputText,
            direction = direction,
            translation = translationText,
            analysis = TranslationAnalysis(
                grammar = grammarPoints,
                words = wordTokens,
                idioms = payload.idioms,
                sourceSentence = inputText,
                sentencePattern = payload.sentencePattern,
                sentenceSlots = payload.sentenceSlots,
                syntax = payload.syntax,
                notes = payload.notes
            )
        )
    }

    /**
     * APIキーを解決し、未設定の場合は例外を投げる。
     * @param apiKeyOverride リクエストごとに上書きするAPIキー（null可）
     * @return 使用するAPIキー
     * @throws IllegalArgumentException APIキーが未設定の場合
     */
    private fun resolveApiKey(apiKeyOverride: String?): String {
        val resolved = apiKeyOverride?.takeIf { it.isNotBlank() } ?: defaultApiKey
        return resolved?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("OpenAI APIキーを取得できませんでした。入力欄に設定するか、サーバー環境変数 OPENAI_API_KEY を設定してください。")
    }

    /**
     * 詳細レベルを一段階下げる。SIMPLEの場合はnullを返す。
     * @param detailLevel 現在の分析詳細レベル
     * @return 一段階下の分析詳細レベル、またはnull
     */
    private fun nextLowerLevel(detailLevel: AnalysisDetailLevel): AnalysisDetailLevel? {
        return when (detailLevel) {
            AnalysisDetailLevel.ADVANCED -> AnalysisDetailLevel.STANDARD
            AnalysisDetailLevel.STANDARD -> AnalysisDetailLevel.SIMPLE
            AnalysisDetailLevel.SIMPLE -> null
        }
    }

    /**
     * maxTokens値を詳細レベルやforceCompactに応じて決定する。
     * @param detailLevel 分析詳細レベル
     * @param forceCompact コンパクト出力を強制するか
     * @return maxTokens値
     */
    private fun resolveMaxTokens(detailLevel: AnalysisDetailLevel, forceCompact: Boolean): Int {
        if (forceCompact) {
            return 420
        }
        return detailLevel.maxTokens
    }

    /**
     * レスポンスペイロードを詳細レベルやforceCompactに応じて正規化する。
     * @param payload OpenAIからの構造化翻訳ペイロード
     * @param detailLevel 分析詳細レベル
     * @param forceCompact コンパクト出力を強制するか
     * @return 正規化されたペイロード
     */
    private fun normalizePayload(
        payload: StructuredTranslationPayload,
        detailLevel: AnalysisDetailLevel,
        forceCompact: Boolean
    ): StructuredTranslationPayload {
        if (forceCompact) {
            return payload.copy(
                grammar = payload.grammar.take(3),
                words = payload.words.take(6),
                idioms = payload.idioms.take(2),
                syntax = payload.syntax.trim().take(200),
                notes = payload.notes.trim().take(120)
            )
        }

        return when (detailLevel) {
            AnalysisDetailLevel.SIMPLE -> payload.copy(
                grammar = payload.grammar.take(3),
                words = payload.words.take(6),
                idioms = payload.idioms.take(2),
                syntax = payload.syntax.trim().take(220),
                notes = payload.notes.trim().take(120)
            )
            AnalysisDetailLevel.STANDARD -> payload.copy(
                grammar = payload.grammar.take(6),
                words = payload.words.take(10),
                idioms = payload.idioms.take(3),
                syntax = payload.syntax.trim().take(360),
                notes = payload.notes.trim().take(220)
            )
            AnalysisDetailLevel.ADVANCED -> {
                val normalizedNotes = ensureCultureSentence(payload.notes.trim().take(360))
                payload.copy(
                    grammar = payload.grammar.take(8),
                    words = payload.words.take(14),
                    idioms = payload.idioms.take(5),
                    syntax = payload.syntax.trim().take(560),
                    notes = normalizedNotes
                )
            }
        }
    }

    /**
     * notesに文化的背景文が含まれていない場合は追加する。
     * @param notes 備考テキスト
     * @return 文化的背景文を含むnotes
     */
    private fun ensureCultureSentence(notes: String): String {
        if (notes.contains("文化的背景:")) {
            return notes
        }
        if (notes.isBlank()) {
            return "文化的背景: 特になし。"
        }
        return "$notes\n文化的背景: 特になし。"
    }
}
