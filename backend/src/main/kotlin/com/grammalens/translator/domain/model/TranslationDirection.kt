package com.grammalens.translator.domain.model

/**
 * 翻訳の方向（日本語→英語、英語→日本語）を表すenum
 *
 * @property rawValue API リクエストで使用される文字列値（"ja-en" または "en-ja"）
 * @property sourceLabel 元言語のラベル
 * @property targetLabel 目標言語のラベル
 * @property sourceCode 元言語のコード
 * @property targetCode 目標言語のコード
 */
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
        /**
         * API リクエストの文字列値から TranslationDirection を取得
         *
         * @param rawValue "ja-en" または "en-ja"
         * @return 対応する TranslationDirection
         * @throws IllegalArgumentException 不正な rawValue が指定された場合
         */
        fun fromRawValue(rawValue: String): TranslationDirection {
            return entries.firstOrNull { it.rawValue == rawValue }
                ?: throw IllegalArgumentException("direction は ja-en / en-ja のどちらかを指定してください。")
        }
    }
}
