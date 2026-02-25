package com.grammalens.translator.application.usecase

import com.grammalens.translator.application.dto.TranslateCommand
import com.grammalens.translator.domain.model.AnalysisDetailLevel
import com.grammalens.translator.domain.model.TranslationDirection
import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.service.TranslationService

/**
 * テキスト翻訳・文法解析のメインユースケース。
 *
 * クライアントからの翻訳リクエストを受け取り、以下の処理を実行する：
 * - リクエストの入力検証（テキストの長さ、言語方向、モデル名）
 * - パラメータの正規化と値の解決
 * - ドメインサービスへの委譲
 * - 翻訳結果と文法解析情報を返す
 */
class TranslateTextUseCase(
    private val translationService: TranslationService
) {
    companion object {
        /** デフォルトで使用する OpenAI モデル */
        private const val DEFAULT_MODEL = "gpt-4.1-nano"

        /** リクエストで指定可能な OpenAI モデルの一覧 */
        private val ALLOWED_MODELS = setOf(
            "gpt-4.1-nano",
            "gpt-4o-mini",
            "gpt-4.1"
        )
    }

    /**
     * テキスト翻訳を実行する。
     *
     * 処理フロー：
     * 1. テキストのトリム・バリデーション（空文字、1200文字超過の判定）
     * 2. 翻訳方向（ja-en / en-ja）の解析
     * 3. OpenAI API キーの解決（リクエスト指定値 or 環境変数）
     * 4. モデル名の検証と解決
     * 5. 詳細度レベルの解析
     * 6. ドメインサービスへ委譲
     *
     * @param command 翻訳リクエスト情報（テキスト、言語方向、APIキー等）
     * @return 翻訳結果（翻訳文、文法解析、共有ID等を含む）
     * @throws IllegalArgumentException テキストが空 or 1200文字超過、direction / model が不正な場合
     */
    suspend operator fun invoke(command: TranslateCommand): TranslationResult {
        // テキストをトリムして空白を除去
        val sanitizedText = command.text.trim()

        // バリデーション：空文字チェック
        require(sanitizedText.isNotEmpty()) { "text は空にできません。" }

        // バリデーション：最大文字数チェック
        require(sanitizedText.length <= 1200) { "text は 1200 文字以内で指定してください。" }

        // 翻訳方向（ja-en または en-ja）を解析
        val direction = TranslationDirection.fromRawValue(command.direction)

        // OpenAI API キーを解決
        // リクエストで指定されたキーがあればそれを使用、なければ環境変数から取得
        val apiKeyOverride = command.apiKey?.trim()?.ifBlank { null }

        // モデル名を検証・解決
        val model = resolveModel(command.model)

        // 詳細度レベル（simple / standard / advanced）を解析
        val detailLevel = AnalysisDetailLevel.fromRawValue(command.detailLevel)

        // ドメインサービスに翻訳処理を委譲
        return translationService.translate(
            inputText = sanitizedText,
            direction = direction,
            apiKeyOverride = apiKeyOverride,
            model = model,
            detailLevel = detailLevel
        )
    }

    /**
     * リクエストで指定されたモデル名を検証し、有効なモデル名を返す。
     *
     * 指定がない or 空文字の場合はデフォルトモデルを返す。
     * 許可リストに含まれていないモデル名の場合は例外をスロー。
     *
     * @param requestedModel リクエストで指定されたモデル名（null or String）
     * @return 検証済みのモデル名
     * @throws IllegalArgumentException モデル名が許可リストに含まれていない場合
     */
    private fun resolveModel(requestedModel: String?): String {
        // 空白を除去し、空文字の場合はデフォルトを使用
        val model = requestedModel?.trim()?.ifBlank { null } ?: DEFAULT_MODEL

        // 許可リストに含まれているか検証
        require(ALLOWED_MODELS.contains(model)) { "model が不正です。" }

        return model
    }
}
