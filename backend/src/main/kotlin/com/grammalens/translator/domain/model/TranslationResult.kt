package com.grammalens.translator.domain.model

import java.time.Instant

/**
 * 翻訳処理の結果を表すドメインモデル
 *
 * @property inputText ユーザーが入力した元テキスト
 * @property direction 翻訳の方向（ja-en または en-ja）
 * @property translation 翻訳結果のテキスト
 * @property analysis 翻訳結果に関連する文法・単語解析データ
 * @property createdAt 翻訳が実行された日時（デフォルト: 現在時刻）
 */
data class TranslationResult(
    val inputText: String,
    val direction: TranslationDirection,
    val translation: String,
    val analysis: TranslationAnalysis,
    val createdAt: Instant = Instant.now()
)
