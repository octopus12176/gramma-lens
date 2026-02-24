package com.grammalens.translator.domain.model

data class GrammarPoint(
    val label: String,
    val value: String
)

enum class WordType {
    NOUN,
    VERB,
    ADJ,
    PREP,
    ADV,
    PARTICLE,
    OTHER;

    fun toApiValue(): String {
        return name.lowercase()
    }

    companion object {
        fun fromApiValue(value: String): WordType {
            return when (value.lowercase()) {
                "noun" -> NOUN
                "verb" -> VERB
                "adj" -> ADJ
                "prep" -> PREP
                "adv" -> ADV
                "particle" -> PARTICLE
                else -> OTHER
            }
        }
    }
}

data class WordToken(
    val word: String,
    val reading: String?,
    val type: WordType,
    val meaning: String
)

data class TranslationAnalysis(
    val grammar: List<GrammarPoint>,
    val words: List<WordToken>,
    val idioms: List<String>,
    val sourceSentence: String,
    val sentencePattern: String,
    val sentenceSlots: String,
    val syntax: String,
    val notes: String
)
