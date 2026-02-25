package com.grammalens.translator.domain.model

/**
 * 翻訳の分析詳細度レベルを表すenum
 *
 * simple: 翻訳中心、補足情報は最小限
 * standard: 翻訳＋実用的な文法解説（デフォルト）
 * advanced: フル解析＋文化的背景や応用例を含む
 *
 * @property rawValue API リクエストで使用される文字列値
 * @property maxTokens OpenAI API に対して指定する最大トークン数（プロンプト生成時の参考値）
 */
enum class AnalysisDetailLevel(
    val rawValue: String,
    val maxTokens: Int
) {
    // 翻訳中心、補足情報なし
    SIMPLE("simple", 1200),
    // 翻訳＋実用的な文法・表現解説（デフォルト）
    STANDARD("standard", 1800),
    // フル解析＋文化的背景、応用例等
    ADVANCED("advanced", 2500);

    companion object {
        /**
         * API リクエストの文字列値から AnalysisDetailLevel を取得
         *
         * @param rawValue "simple", "standard", "advanced" のいずれか
         * @return 対応する AnalysisDetailLevel（不正な値や null の場合は STANDARD）
         */
        fun fromRawValue(rawValue: String?): AnalysisDetailLevel {
            return entries.firstOrNull { it.rawValue == rawValue } ?: STANDARD
        }
    }
}
