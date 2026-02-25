package com.grammalens.translator.infrastructure.openai

import com.grammalens.translator.infrastructure.openai.dto.OpenAiChatRequest
import com.grammalens.translator.infrastructure.openai.dto.OpenAiChatResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess

/**
 * OpenAI Chat Completions APIとの通信を担当するクライアント
 * HTTP通信の責務に特化し、エラーハンドリングとレスポンスパースを行う
 */
class OpenAiChatClient(
    private val httpClient: HttpClient
) {
    /**
     * OpenAI Chat Completions APIにリクエストを送信する
     * @param apiKey OpenAI APIキー
     * @param request Chat Completions リクエスト
     * @return APIレスポンス
     * @throws IllegalStateException タイムアウト、接続エラー、またはAPIエラーが発生した場合
     */
    suspend fun createChatCompletion(
        apiKey: String,
        request: OpenAiChatRequest
    ): OpenAiChatResponse {
        val response = try {
            httpClient.post("https://api.openai.com/v1/chat/completions") {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer $apiKey")
                setBody(request)
            }
        } catch (_: HttpRequestTimeoutException) {
            throw IllegalStateException("OpenAI API の応答がタイムアウトしました。時間をおいて再試行してください。")
        } catch (exception: Exception) {
            throw IllegalStateException("OpenAI API への接続に失敗しました。ネットワーク状態を確認して再試行してください。", exception)
        }

        if (!response.status.isSuccess()) {
            val errorBody = response.body<String>()
            throw IllegalStateException(OpenAiErrorMapper.toUserMessage(response.status.value, errorBody))
        }

        return response.body()
    }
}
