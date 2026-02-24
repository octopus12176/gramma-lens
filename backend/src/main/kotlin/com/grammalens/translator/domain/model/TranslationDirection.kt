package com.grammalens.translator.domain.model

enum class TranslationDirection(
    val rawValue: String,
    val sourceLabel: String,
    val targetLabel: String,
    val sourceCode: String,
    val targetCode: String
) {
    JA_EN("ja-en", "日本語", "英語", "JA", "EN"),
    EN_JA("en-ja", "英語", "日本語", "EN", "JA");

    companion object {
        fun fromRawValue(rawValue: String): TranslationDirection {
            return entries.firstOrNull { it.rawValue == rawValue }
                ?: throw IllegalArgumentException("direction は ja-en / en-ja のどちらかを指定してください。")
        }
    }
}
