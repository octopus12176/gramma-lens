package com.grammalens.translator.presentation.dto

import com.grammalens.translator.domain.model.GrammarPoint
import com.grammalens.translator.domain.model.TranslationAnalysis
import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.model.WordToken
import kotlinx.serialization.Serializable

@Serializable
data class TranslateRequest(
    val text: String,
    val direction: String,
    val apiKey: String? = null,
    val model: String? = null,
    val detailLevel: String? = null
)

@Serializable
data class TranslateResponse(
    val translation: String,
    val analysis: AnalysisResponse,
    val inputText: String,
    val direction: String,
    val shareId: String,
    val shareUrl: String,
    val createdAt: String
)

@Serializable
data class SharedTranslationResponse(
    val translation: String,
    val analysis: AnalysisResponse,
    val inputText: String,
    val direction: String,
    val shareId: String,
    val createdAt: String
)

@Serializable
data class AnalysisResponse(
    val grammar: List<GrammarPointResponse>,
    val words: List<WordTokenResponse>,
    val idioms: List<String>,
    val sourceSentence: String,
    val sentencePattern: String,
    val sentenceSlots: String,
    val syntax: String,
    val notes: String
)

@Serializable
data class GrammarPointResponse(
    val label: String,
    val value: String
)

@Serializable
data class WordTokenResponse(
    val word: String,
    val reading: String? = null,
    val type: String,
    val meaning: String
)

@Serializable
data class ErrorResponse(
    val message: String
)

fun TranslationResult.toTranslateResponse(shareId: String, shareUrl: String): TranslateResponse {
    return TranslateResponse(
        translation = translation,
        analysis = analysis.toResponse(),
        inputText = inputText,
        direction = direction.rawValue,
        shareId = shareId,
        shareUrl = shareUrl,
        createdAt = createdAt.toString()
    )
}

fun TranslationResult.toSharedResponse(shareId: String): SharedTranslationResponse {
    return SharedTranslationResponse(
        translation = translation,
        analysis = analysis.toResponse(),
        inputText = inputText,
        direction = direction.rawValue,
        shareId = shareId,
        createdAt = createdAt.toString()
    )
}

private fun TranslationAnalysis.toResponse(): AnalysisResponse {
    return AnalysisResponse(
        grammar = grammar.map(GrammarPoint::toResponse),
        words = words.map(WordToken::toResponse),
        idioms = idioms,
        sourceSentence = sourceSentence,
        sentencePattern = sentencePattern,
        sentenceSlots = sentenceSlots,
        syntax = syntax,
        notes = notes
    )
}

private fun GrammarPoint.toResponse(): GrammarPointResponse {
    return GrammarPointResponse(label = label, value = value)
}

private fun WordToken.toResponse(): WordTokenResponse {
    return WordTokenResponse(
        word = word,
        reading = reading,
        type = type.toApiValue(),
        meaning = meaning
    )
}
