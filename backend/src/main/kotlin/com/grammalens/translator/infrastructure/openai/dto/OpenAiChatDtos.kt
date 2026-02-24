package com.grammalens.translator.infrastructure.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenAiChatRequest(
    val model: String,
    val messages: List<OpenAiMessage>,
    val temperature: Double,
    @SerialName("response_format")
    val responseFormat: OpenAiResponseFormat,
    @SerialName("max_tokens")
    val maxTokens: Int
)

@Serializable
data class OpenAiResponseFormat(
    val type: String
)

@Serializable
data class OpenAiMessage(
    val role: String,
    val content: String
)

@Serializable
data class OpenAiChatResponse(
    val choices: List<OpenAiChoice> = emptyList()
)

@Serializable
data class OpenAiChoice(
    val message: OpenAiMessage,
    @SerialName("finish_reason")
    val finishReason: String? = null
)
