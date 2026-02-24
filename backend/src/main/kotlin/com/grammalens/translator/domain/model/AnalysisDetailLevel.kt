package com.grammalens.translator.domain.model

enum class AnalysisDetailLevel(
    val rawValue: String,
    val maxTokens: Int
) {
    SIMPLE("simple", 1200),
    STANDARD("standard", 1800),
    ADVANCED("advanced", 2500);

    companion object {
        fun fromRawValue(rawValue: String?): AnalysisDetailLevel {
            return entries.firstOrNull { it.rawValue == rawValue } ?: STANDARD
        }
    }
}
