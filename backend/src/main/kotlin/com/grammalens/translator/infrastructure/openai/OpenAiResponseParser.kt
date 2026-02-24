package com.grammalens.translator.infrastructure.openai

import com.grammalens.translator.infrastructure.openai.dto.OpenAiChatResponse
import com.grammalens.translator.infrastructure.openai.dto.StructuredTranslationPayload
import kotlinx.serialization.json.Json

class OpenAiResponseParser {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    // 長さ制限で打ち切られたかを判定し、上位サービスの再試行判断に使う。
    fun hasLengthFinishReason(response: OpenAiChatResponse): Boolean {
        return response.choices.firstOrNull()?.finishReason == "length"
    }

    // モデル応答を厳密JSONとして読み取り、構造化ペイロードへ変換する。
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
