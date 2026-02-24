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

fun Route.translationRoutes(
    translateTextUseCase: TranslateTextUseCase,
    createShareUseCase: CreateShareUseCase,
    getSharedTranslationUseCase: GetSharedTranslationUseCase
) {
    route("/api") {
        post("/translate") {
            val request = call.receive<TranslateRequest>()

            val result = translateTextUseCase(
                TranslateCommand(
                    text = request.text,
                    direction = request.direction,
                    apiKey = request.apiKey,
                    model = request.model,
                    detailLevel = request.detailLevel
                )
            )

            val shareId = createShareUseCase.invoke(result)
            val shareUrl = buildShareUrl(shareId)

            call.respond(
                status = HttpStatusCode.OK,
                message = result.toTranslateResponse(
                    shareId = shareId,
                    shareUrl = shareUrl
                )
            )
        }

        get("/share/{shareId}") {
            val shareId = call.parameters["shareId"]
                ?: throw IllegalArgumentException("shareId が指定されていません。")

            val result = getSharedTranslationUseCase.invoke(shareId)
                ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("共有データが見つかりませんでした。"))

            call.respond(HttpStatusCode.OK, result.toSharedResponse(shareId))
        }
    }
}

private fun buildShareUrl(shareId: String): String {
    return "/?share=$shareId"
}
