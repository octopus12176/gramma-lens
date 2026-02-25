package com.grammalens.translator.domain.repository

import com.grammalens.translator.domain.model.TranslationResult

/**
 * 共有翻訳データの永続化を抽象化するリポジトリインターフェース
 *
 * 翻訳結果をシェア可能にするためのデータ永続化層です。
 * 現在は InMemorySharedTranslationRepository で実装され、メモリに保存されます。
 * 本番環境ではデータベースや KV ストア（Redis等）に置き換えることを推奨します。
 */
interface SharedTranslationRepository {
    /**
     * 翻訳結果を永続化し、シェア用 ID を生成・返却
     *
     * @param result 保存する翻訳結果
     * @return 生成されたシェア ID
     */
    fun save(result: TranslationResult): String

    /**
     * シェア ID を指定して、保存された翻訳結果を取得
     *
     * @param shareId シェア ID
     * @return 対応する翻訳結果、存在しない場合は null
     */
    fun findById(shareId: String): TranslationResult?
}
