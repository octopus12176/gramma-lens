package com.grammalens.translator.infrastructure.openai.dto

import kotlinx.serialization.Serializable

@Serializable
data class StructuredTranslationPayload(
    val translation: String = "",
    val grammar: List<StructuredGrammarPoint> = emptyList(),
    val idioms: List<String> = emptyList(),
    val sentencePattern: String = "",
    val sentenceSlots: String = "",
    val syntax: String = "",
    val words: List<StructuredWord> = emptyList(),
    val notes: String = ""
)

@Serializable
data class StructuredGrammarPoint(
    val label: String = "",
    val value: String = ""
)

@Serializable
data class StructuredWord(
    val word: String = "",
    val reading: String? = null,
    val type: String = "other",
    val meaning: String = ""
)
