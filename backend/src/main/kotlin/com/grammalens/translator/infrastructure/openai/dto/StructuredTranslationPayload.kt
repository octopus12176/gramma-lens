package com.grammalens.translator.infrastructure.openai.dto

import kotlinx.serialization.Serializable

/**
 * OpenAI APIから得られた構造化翻訳結果
 * JSONスキーマで生成されたモデルの応答をパースするためのDO
 * @param translation 翻訳結果テキスト
 * @param grammar 文法的な解説ポイントのリスト
 * @param idioms 関連する熟語・定型表現のリスト
 * @param sentencePattern 文型（例："SVO"）
 * @param sentenceSlots 文の要素構造（例："S=..., V=..."）
 * @param syntax 文全体の構造解説
 * @param words 解説対象の単語トークンリスト
 * @param notes 補足事項
 */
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

/**
 * 文法的な解説ポイント
 * @param label 項目名（例："動詞の時制"）
 * @param value 詳細な説明内容
 */
@Serializable
data class StructuredGrammarPoint(
    val label: String = "",
    val value: String = ""
)

/**
 * 翻訳対象テキスト内の単語トークン
 * @param word 単語テキスト
 * @param reading 読み方（オプション、主に日本語の場合に有効）
 * @param type 品詞（"noun", "verb", "adj", "prep", "adv", "particle", "other"など）
 * @param meaning 単語の意味説明
 */
@Serializable
data class StructuredWord(
    val word: String = "",
    val reading: String? = null,
    val type: String = "other",
    val meaning: String = ""
)
