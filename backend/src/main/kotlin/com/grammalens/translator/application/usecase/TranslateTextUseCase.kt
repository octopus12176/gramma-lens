package com.grammalens.translator.application.usecase

import com.grammalens.translator.application.dto.TranslateCommand
import com.grammalens.translator.domain.model.AnalysisDetailLevel
import com.grammalens.translator.domain.model.TranslationDirection
import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.service.TranslationService

class TranslateTextUseCase(
    private val translationService: TranslationService
) {
    companion object {
        private const val DEFAULT_MODEL = "gpt-4.1-nano"
        private val ALLOWED_MODELS = setOf(
            "gpt-4.1-nano",
            "gpt-4o-mini",
            "gpt-4.1"
        )
    }

    suspend operator fun invoke(command: TranslateCommand): TranslationResult {
        val sanitizedText = command.text.trim()
        require(sanitizedText.isNotEmpty()) { "text は空にできません。" }
        require(sanitizedText.length <= 1200) { "text は 1200 文字以内で指定してください。" }

        val direction = TranslationDirection.fromRawValue(command.direction)
        // APIキーは毎回送る方式とサーバー環境変数の両方に対応する。
        val apiKeyOverride = command.apiKey?.trim()?.ifBlank { null }
        val model = resolveModel(command.model)
        val detailLevel = AnalysisDetailLevel.fromRawValue(command.detailLevel)

        return translationService.translate(
            inputText = sanitizedText,
            direction = direction,
            apiKeyOverride = apiKeyOverride,
            model = model,
            detailLevel = detailLevel
        )
    }

    private fun resolveModel(requestedModel: String?): String {
        val model = requestedModel?.trim()?.ifBlank { null } ?: DEFAULT_MODEL
        require(ALLOWED_MODELS.contains(model)) { "model が不正です。" }
        return model
    }
}
