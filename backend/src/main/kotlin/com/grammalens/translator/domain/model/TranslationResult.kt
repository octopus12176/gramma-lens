package com.grammalens.translator.domain.model

import java.time.Instant

data class TranslationResult(
    val inputText: String,
    val direction: TranslationDirection,
    val translation: String,
    val analysis: TranslationAnalysis,
    val createdAt: Instant = Instant.now()
)
