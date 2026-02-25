package com.grammalens.translator.infrastructure.repository

import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.repository.SharedTranslationRepository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * 翻訳結果をメモリに保存する共有リポジトリ実装
 * サーバーが再起動されるとデータが消えるため、開発環境での使用を想定
 * 本番環境ではDatabaseやRedisなどの永続ストレージを使用した実装に置き換える必要あり
 */
class InMemorySharedTranslationRepository : SharedTranslationRepository {
    // スレッドセーフなマップで翻訳結果を管理する。キーはshareId、値はTranslationResult
    private val storage = ConcurrentHashMap<String, TranslationResult>()

    /**
     * 翻訳結果をメモリに保存し、シェアID（共有ID）を返す
     * @param result 保存する翻訳結果
     * @return ランダムに生成された12文字のシェアID
     */
    override fun save(result: TranslationResult): String {
        // UUIDから短い識別子を生成（URLクエリパラメータとして使いやすくするため）
        val shareId = UUID.randomUUID().toString().replace("-", "").take(12)
        storage[shareId] = result
        return shareId
    }

    /**
     * シェアIDで指定された翻訳結果を取得する
     * @param shareId シェアID
     * @return 見つかった場合はTranslationResult、見つからない場合はnull
     */
    override fun findById(shareId: String): TranslationResult? {
        return storage[shareId]
    }
}
