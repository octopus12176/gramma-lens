package com.grammalens.translator.domain.model

/**
 * 文法解析での注目点を表すモデル
 *
 * @property label 文法的な特徴や表現のラベル（例: "敬語", "比喩表現"）
 * @property value 詳細な説明
 */
data class GrammarPoint(
    val label: String,
    val value: String
)

/**
 * 単語の品詞を表すenum
 */
enum class WordType {
    NOUN,        // 名詞
    VERB,        // 動詞
    ADJ,         // 形容詞
    PREP,        // 前置詞
    ADV,         // 副詞
    PARTICLE,    // 助詞
    OTHER;       // その他

    /**
     * 品詞を API レスポンス用の文字列値に変換
     *
     * @return 小文字の品詞名（例: "noun", "verb"）
     */
    fun toApiValue(): String {
        return name.lowercase()
    }

    companion object {
        /**
         * API リクエストの文字列値から WordType に変換
         *
         * @param value API で受け取った品詞の文字列
         * @return 対応する WordType（不正な値は OTHER）
         */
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

/**
 * 翻訳対象テキスト内の単語を表すモデル
 *
 * @property word 単語のテキスト
 * @property reading 単語の読み方（日本語の場合。英語の場合は null）
 * @property type 単語の品詞
 * @property meaning 単語の意味・訳語
 */
data class WordToken(
    val word: String,
    val reading: String?,
    val type: WordType,
    val meaning: String
)

/**
 * 翻訳結果に関連する文法・語彙解析のデータをまとめたモデル
 *
 * @property grammar 文法的な注目点の一覧
 * @property words テキスト内の各単語の解析情報
 * @property idioms 含まれる慣用句やイディオムの一覧
 * @property sourceSentence 元のテキスト（全体）
 * @property sentencePattern 文の構造パターン（例: "S+V+O"）
 * @property sentenceSlots 文の成分スロット（例: "[主語], [述語], [目的語]"）
 * @property syntax 構文解析の結果
 * @property notes 補足情報や文化的背景（detailLevel により内容が異なる）
 */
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
