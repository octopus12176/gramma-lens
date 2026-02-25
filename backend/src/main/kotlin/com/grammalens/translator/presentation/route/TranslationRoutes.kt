package com.grammalens.translator.presentation.route

import com.grammalens.translator.application.dto.TranslateCommand
import com.grammalens.translator.application.usecase.CreateShareUseCase
import com.grammalens.translator.application.usecase.GetSharedTranslationUseCase
import com.grammalens.translator.application.usecase.TranslateTextUseCase
import com.grammalens.translator.presentation.dto.ErrorResponse
import com.grammalens.translator.presentation.dto.TranslateRequest
import com.grammalens.translator.presentation.dto.toSharedResponse
import com.grammalens.translator.presentation.dto.toTranslateResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

/**
 * 翻訳・分析・共有機能の API エンドポイント登録
 *
 * @param translateTextUseCase テキスト翻訳 + 分析のユースケース
 * @param createShareUseCase 翻訳結果を共有データとして保存するユースケース
 * @param getSharedTranslationUseCase 共有データを取得するユースケース
 */
fun Route.translationRoutes(
    translateTextUseCase: TranslateTextUseCase,
    createShareUseCase: CreateShareUseCase,
    getSharedTranslationUseCase: GetSharedTranslationUseCase
) {
    route("/api") {
        // POST /api/translate - テキストを翻訳・分析し、共有機能のIDを生成
        post("/translate") {
            // リクエストボディを TranslateRequest にデシリアライズ
            val request = call.receive<TranslateRequest>()

            // ユースケースを実行：翻訳 + 分析
            val result = translateTextUseCase(
                TranslateCommand(
                    text = request.text,
                    direction = request.direction,
                    apiKey = request.apiKey,
                    model = request.model,
                    detailLevel = request.detailLevel
                )
            )

            // 翻訳結果を共有用データとして保存し shareId を取得
            val shareId = createShareUseCase.invoke(result)
            val shareUrl = buildShareUrl(shareId)

            // 200 OK で TranslateResponse を返す
            call.respond(
                status = HttpStatusCode.OK,
                message = result.toTranslateResponse(
                    shareId = shareId,
                    shareUrl = shareUrl
                )
            )
        }

        // GET /api/share/{shareId} - 共有されたデータを取得
        get("/share/{shareId}") {
            // URL パラメータから shareId を取得
            val shareId = call.parameters["shareId"]
                ?: throw IllegalArgumentException("shareId が指定されていません。")

            // ユースケースで共有データを検索
            val result = getSharedTranslationUseCase.invoke(shareId)
                ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("共有データが見つかりませんでした。"))

            // 200 OK で SharedTranslationResponse を返す
            call.respond(HttpStatusCode.OK, result.toSharedResponse(shareId))
        }
    }
}

/**
 * 翻訳結果の共有URL を生成
 *
 * @param shareId 共有データのID
 * @return シェアURL（例: "/?share=abc123"）
 */
private fun buildShareUrl(shareId: String): String {
    return "/?share=$shareId"
}
