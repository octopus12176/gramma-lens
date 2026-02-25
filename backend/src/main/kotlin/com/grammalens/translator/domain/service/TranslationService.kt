package com.grammalens.translator.domain.service

import com.grammalens.translator.domain.model.TranslationDirection
import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.model.AnalysisDetailLevel

/**
 * 翻訳と文法解析を実行するサービスインターフェース
 *
 * ビジネスロジック層として、翻訳エンジン（OpenAI等）との連携を抽象化します。
 * フレームワークに依存しない純粋なドメインインターフェースです。
 */
interface TranslationService {
    /**
     * テキストを翻訳し、文法・語彙解析を実行
     *
     * @param inputText 翻訳対象のテキスト
     * @param direction 翻訳の方向（日本語→英語 または 英語→日本語）
     * @param apiKeyOverride リクエストで指定された OpenAI API キー（null の場合は環境変数を使用）
     * @param model 使用する OpenAI モデル（例: "gpt-4o-mini"）
     * @param detailLevel 解析の詳細度（simple, standard, advanced）
     * @return 翻訳結果と解析情報を含む TranslationResult
     * @throws IllegalStateException API キーが不正・未設定、または API 通信エラーが発生した場合
     * @throws IllegalArgumentException 入力値が不正な場合
     */
    suspend fun translate(
        inputText: String,
        direction: TranslationDirection,
        apiKeyOverride: String?,
        model: String,
        detailLevel: AnalysisDetailLevel
    ): TranslationResult
}
