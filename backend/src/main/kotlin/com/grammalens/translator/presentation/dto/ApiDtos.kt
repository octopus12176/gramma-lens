package com.grammalens.translator.presentation.dto

import com.grammalens.translator.domain.model.GrammarPoint
import com.grammalens.translator.domain.model.TranslationAnalysis
import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.model.WordToken
import kotlinx.serialization.Serializable

/**
 * クライアントからのリクエストボディ
 * POST /api/translate で受け取る翻訳リクエスト
 */
@Serializable
data class TranslateRequest(
    val text: String,              // 翻訳対象のテキスト（1200文字以内）
    val direction: String,         // 翻訳方向（"ja-en" または "en-ja"）
    val apiKey: String? = null,    // OpenAI API キー（指定がない場合は環境変数を使用）
    val model: String? = null,     // OpenAI モデル（デフォルト: "gpt-4o-mini"）
    val detailLevel: String? = null // 分析詳細度（"simple", "standard", "advanced"）
)

/**
 * 翻訳・分析結果をクライアントに返すレスポンス
 * 共有機能の shareId, shareUrl を含む
 */
@Serializable
data class TranslateResponse(
    val translation: String,      // 翻訳結果
    val analysis: AnalysisResponse, // 文法・単語などの詳細分析
    val inputText: String,        // クライアントから受け取ったテキスト（検証用）
    val direction: String,        // 翻訳方向（"ja-en" または "en-ja"）
    val shareId: String,          // この翻訳結果を識別するID
    val shareUrl: String,         // シェアURL（?share=<shareId>）
    val createdAt: String         // レスポンス生成日時（ISO 8601形式）
)

/**
 * 共有翻訳結果をクライアントに返すレスポンス
 * GET /api/share/{shareId} のレスポンスボディ
 * TranslateResponse から shareUrl を除いたもの
 */
@Serializable
data class SharedTranslationResponse(
    val translation: String,      // 翻訳結果
    val analysis: AnalysisResponse, // 文法・単語などの詳細分析
    val inputText: String,        // 元のテキスト
    val direction: String,        // 翻訳方向
    val shareId: String,          // 共有ID（URL パラメータから取得したもの）
    val createdAt: String         // レスポンス生成日時
)

/**
 * 翻訳テキストの文法・単語解析結果
 * detailLevel に応じて contents.notes が変わる
 */
@Serializable
data class AnalysisResponse(
    val grammar: List<GrammarPointResponse>, // 文法解説のリスト
    val words: List<WordTokenResponse>,      // 単語分析のリスト
    val idioms: List<String>,               // イディオム・表現の説明リスト
    val sourceSentence: String,             // 解析対象の元文（英語または日本語）
    val sentencePattern: String,            // 文の種類（"Statement", "Question" など）
    val sentenceSlots: String,              // 文の構造パターン（例: "[主語] [述語] [目的語]."）
    val syntax: String,                     // 文法的な構造説明（例: "Noun + Verb + Noun construction"）
    val notes: String                       // 追加の文法解説（detailLevel: advancedで詳細）
)

/**
 * 文法的なポイント（単一の解説）
 */
@Serializable
data class GrammarPointResponse(
    val label: String,  // 文法用語（例: "現在完了"）
    val value: String   // その解説テキスト
)

/**
 * 単語の分析結果
 */
@Serializable
data class WordTokenResponse(
    val word: String,      // 単語テキスト
    val reading: String? = null, // 読み方（日本語の場合はひらがな、英語は null）
    val type: String,      // 品詞（"noun", "verb", "adjective" など）
    val meaning: String    // 意味・訳
)

/**
 * エラー時のレスポンス
 */
@Serializable
data class ErrorResponse(
    val message: String  // エラーメッセージ（ユーザーに表示可能な汎用メッセージ）
)

/**
 * ドメインモデルの TranslationResult を
 * API レスポンス用の TranslateResponse に変換
 * 共有機能の shareId, shareUrl を追加
 *
 * @param shareId この翻訳結果を識別するID
 * @param shareUrl シェアURL（?share=<shareId>）
 * @return API レスポンス用の TranslateResponse オブジェクト
 */
fun TranslationResult.toTranslateResponse(shareId: String, shareUrl: String): TranslateResponse {
    return TranslateResponse(
        translation = translation,
        analysis = analysis.toResponse(),
        inputText = inputText,
        direction = direction.rawValue,  // Enum → 文字列
        shareId = shareId,
        shareUrl = shareUrl,
        createdAt = createdAt.toString()  // LocalDateTime → ISO 8601文字列
    )
}

/**
 * ドメインモデルの TranslationResult を
 * 共有翻訳用のレスポンス SharedTranslationResponse に変換
 * shareUrl は含まない
 *
 * @param shareId この翻訳結果を識別するID
 * @return API レスポンス用の SharedTranslationResponse オブジェクト
 */
fun TranslationResult.toSharedResponse(shareId: String): SharedTranslationResponse {
    return SharedTranslationResponse(
        translation = translation,
        analysis = analysis.toResponse(),
        inputText = inputText,
        direction = direction.rawValue,  // Enum → 文字列
        shareId = shareId,
        createdAt = createdAt.toString()  // LocalDateTime → ISO 8601文字列
    )
}

/**
 * ドメインモデルの TranslationAnalysis を
 * API レスポンス用の AnalysisResponse に変換
 *
 * @return API レスポンス用の AnalysisResponse オブジェクト
 */
private fun TranslationAnalysis.toResponse(): AnalysisResponse {
    return AnalysisResponse(
        grammar = grammar.map(GrammarPoint::toResponse),  // GrammarPoint → GrammarPointResponse に変換
        words = words.map(WordToken::toResponse),        // WordToken → WordTokenResponse に変換
        idioms = idioms,
        sourceSentence = sourceSentence,
        sentencePattern = sentencePattern,
        sentenceSlots = sentenceSlots,
        syntax = syntax,
        notes = notes
    )
}

/**
 * ドメインモデルの GrammarPoint を
 * API レスポンス用の GrammarPointResponse に変換
 *
 * @return API レスポンス用の GrammarPointResponse オブジェクト
 */
private fun GrammarPoint.toResponse(): GrammarPointResponse {
    return GrammarPointResponse(label = label, value = value)
}

/**
 * ドメインモデルの WordToken を
 * API レスポンス用の WordTokenResponse に変換
 *
 * @return API レスポンス用の WordTokenResponse オブジェクト
 */
private fun WordToken.toResponse(): WordTokenResponse {
    return WordTokenResponse(
        word = word,
        reading = reading,
        type = type.toApiValue(),  // Enum → 文字列
        meaning = meaning
    )
}
