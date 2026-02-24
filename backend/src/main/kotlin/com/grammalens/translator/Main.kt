package com.grammalens.translator

import com.grammalens.translator.application.usecase.CreateShareUseCase
import com.grammalens.translator.application.usecase.GetSharedTranslationUseCase
import com.grammalens.translator.application.usecase.TranslateTextUseCase
import com.grammalens.translator.infrastructure.openai.OpenAiChatClient
import com.grammalens.translator.infrastructure.openai.OpenAiPromptFactory
import com.grammalens.translator.infrastructure.openai.OpenAiResponseParser
import com.grammalens.translator.infrastructure.openai.OpenAiTranslationService
import com.grammalens.translator.infrastructure.repository.InMemorySharedTranslationRepository
import com.grammalens.translator.presentation.dto.ErrorResponse
import com.grammalens.translator.presentation.route.translationRoutes
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation as ClientContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.call
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

fun main() {
    val server = embeddedServer(
        factory = Netty,
        port = 8080,
        host = "0.0.0.0",
        module = Application::module
    )
    server.start(wait = true)
}

fun Application.module() {
    val jsonConfig = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val httpClient = HttpClient(CIO) {
        install(ClientContentNegotiation) {
            json(jsonConfig)
        }
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println(message)
                }
            }
            level = LogLevel.INFO
        }
    }

    val sharedRepository = InMemorySharedTranslationRepository()
    // インフラ層の実装をDIして、アプリケーション層のユースケースを組み立てる。
    val openAiChatClient = OpenAiChatClient(httpClient)
    val openAiPromptFactory = OpenAiPromptFactory()
    val openAiResponseParser = OpenAiResponseParser()
    val translationService = OpenAiTranslationService(
        chatClient = openAiChatClient,
        promptFactory = openAiPromptFactory,
        responseParser = openAiResponseParser,
        defaultApiKey = System.getenv("OPENAI_API_KEY")
    )

    val translateTextUseCase = TranslateTextUseCase(translationService)
    val createShareUseCase = CreateShareUseCase(sharedRepository)
    val getSharedTranslationUseCase = GetSharedTranslationUseCase(sharedRepository)

    install(CallLogging)
    install(io.ktor.server.plugins.contentnegotiation.ContentNegotiation) {
        json(jsonConfig)
    }
    install(CORS) {
        anyHost()
        allowHeader("Content-Type")
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
    }
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(io.ktor.http.HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "リクエストが不正です。"))
        }
        exception<IllegalStateException> { call, cause ->
            call.respond(io.ktor.http.HttpStatusCode.BadGateway, ErrorResponse(cause.message ?: "外部API連携でエラーが発生しました。"))
        }
        exception<HttpRequestTimeoutException> { call, _ ->
            call.respond(io.ktor.http.HttpStatusCode.GatewayTimeout, ErrorResponse("OpenAI API の応答がタイムアウトしました。時間をおいて再試行してください。"))
        }
        exception<Throwable> { call, _ ->
            call.respond(io.ktor.http.HttpStatusCode.InternalServerError, ErrorResponse("サーバー内部で予期せぬエラーが発生しました。"))
        }
    }

    routing {
        // ヘルスチェック用の簡易エンドポイント。
        get("/") {
            call.respond(
                mapOf(
                    "service" to "Gramma Lens Translator API",
                    "health" to "ok"
                )
            )
        }
        translationRoutes(
            translateTextUseCase = translateTextUseCase,
            createShareUseCase = createShareUseCase,
            getSharedTranslationUseCase = getSharedTranslationUseCase
        )
    }
}
