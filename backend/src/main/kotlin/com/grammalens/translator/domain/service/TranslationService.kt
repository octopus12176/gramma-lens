package com.grammalens.translator.domain.service

import com.grammalens.translator.domain.model.TranslationDirection
import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.model.AnalysisDetailLevel

interface TranslationService {
    suspend fun translate(
        inputText: String,
        direction: TranslationDirection,
        apiKeyOverride: String?,
        model: String,
        detailLevel: AnalysisDetailLevel
    ): TranslationResult
}
