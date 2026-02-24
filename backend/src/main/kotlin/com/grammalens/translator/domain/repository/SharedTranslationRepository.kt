package com.grammalens.translator.domain.repository

import com.grammalens.translator.domain.model.TranslationResult

interface SharedTranslationRepository {
    fun save(result: TranslationResult): String
    fun findById(shareId: String): TranslationResult?
}
