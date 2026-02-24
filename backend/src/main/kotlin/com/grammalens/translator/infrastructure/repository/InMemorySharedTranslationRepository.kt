package com.grammalens.translator.infrastructure.repository

import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.repository.SharedTranslationRepository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class InMemorySharedTranslationRepository : SharedTranslationRepository {
    private val storage = ConcurrentHashMap<String, TranslationResult>()

    override fun save(result: TranslationResult): String {
        // URLに使いやすい短い識別子を生成する。
        val shareId = UUID.randomUUID().toString().replace("-", "").take(12)
        storage[shareId] = result
        return shareId
    }

    override fun findById(shareId: String): TranslationResult? {
        return storage[shareId]
    }
}
