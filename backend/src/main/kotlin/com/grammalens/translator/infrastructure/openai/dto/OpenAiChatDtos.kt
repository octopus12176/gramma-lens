package com.grammalens.translator.infrastructure.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * OpenAI Chat Completions APIへのリクエストDO
 * @param model 使用するモデル名（例: "gpt-4o-mini"）
 * @param messages メッセージのリスト（システムプロンプト + ユーザープロンプト）
 * @param temperature 応答の多様性度（0.0～2.0、低いほど決定的）
 * @param responseFormat JSON形式を強制するための設定
 * @param maxTokens 応答の最大トークン数
 */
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

/**
 * APIリクエストのレスポンスフォーマット指定
 * @param type "json_object" を指定すると、APIが有効なJSON形式のみを返す
 */
@Serializable
data class OpenAiResponseFormat(
    val type: String
)

/**
 * Chat APIのメッセージオブジェクト
 * @param role メッセージの役割（"system", "user", "assistant"など）
 * @param content メッセージ本文
 */
@Serializable
data class OpenAiMessage(
    val role: String,
    val content: String
)

/**
 * OpenAI Chat APIのレスポンスDO
 * @param choices 生成結果の選択肢リスト
 */
@Serializable
data class OpenAiChatResponse(
    val choices: List<OpenAiChoice> = emptyList()
)

/**
 * レスポンスの生成結果
 * @param message モデルが生成したメッセージ
 * @param finishReason 生成停止の理由（"stop", "length"など）
 */
@Serializable
data class OpenAiChoice(
    val message: OpenAiMessage,
    @SerialName("finish_reason")
    val finishReason: String? = null
)
