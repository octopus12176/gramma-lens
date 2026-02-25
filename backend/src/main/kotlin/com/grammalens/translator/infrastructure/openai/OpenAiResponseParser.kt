package com.grammalens.translator.infrastructure.openai

import com.grammalens.translator.infrastructure.openai.dto.OpenAiChatResponse
import com.grammalens.translator.infrastructure.openai.dto.StructuredTranslationPayload
import kotlinx.serialization.json.Json

/**
 * OpenAI Chat APIのレスポンスをパースし、構造化ペイロードに変換するパーサー
 * JSON形式の検証とデシリアライゼーションを担当
 */
class OpenAiResponseParser {
    // 未知のフィールドを無視するJSONデコーダーを作成
    private val json = Json {
        ignoreUnknownKeys = true
    }

    /**
     * APIレスポンスが長さ制限で途中切れになったかを判定する
     * @param response APIレスポンス
     * @return finishReasonが"length"の場合true
     */
    fun hasLengthFinishReason(response: OpenAiChatResponse): Boolean {
        return response.choices.firstOrNull()?.finishReason == "length"
    }

    /**
     * OpenAIのレスポンスをパースし、構造化翻訳ペイロードに変換する
     * モデルからのJSON応答を抽出し、デシリアライゼーションを実施
     * @param response OpenAI APIレスポンス
     * @return パースされた構造化ペイロード
     * @throws IllegalStateException レスポンスが空またはJSON形式が無効な場合
     */
    fun parse(response: OpenAiChatResponse): StructuredTranslationPayload {
        val rawContent = response.choices.firstOrNull()?.message?.content
            ?: throw IllegalStateException("OpenAI の応答が空です。")

        val extractedJson = extractJsonBlock(rawContent)
        return try {
            json.decodeFromString(StructuredTranslationPayload.serializer(), extractedJson)
        } catch (exception: Exception) {
            throw IllegalStateException("OpenAI のJSON解析に失敗しました。 raw=$rawContent", exception)
        }
    }

    private fun extractJsonBlock(rawContent: String): String {
        val strippedFence = rawContent
            .replace(Regex("^```(?:json)?\\s*"), "")
            .replace(Regex("\\s*```$"), "")
            .trim()

        val firstBrace = strippedFence.indexOf('{')
        val lastBrace = strippedFence.lastIndexOf('}')
        if (firstBrace == -1 || lastBrace == -1 || lastBrace <= firstBrace) {
            throw IllegalStateException("JSON形式の応答が見つかりませんでした。")
        }
        return strippedFence.substring(firstBrace, lastBrace + 1)
    }
}
