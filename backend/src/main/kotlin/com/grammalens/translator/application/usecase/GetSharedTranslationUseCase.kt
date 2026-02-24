package com.grammalens.translator.application.usecase

import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.repository.SharedTranslationRepository

class GetSharedTranslationUseCase(
    private val sharedTranslationRepository: SharedTranslationRepository
) {
    fun invoke(shareId: String): TranslationResult? {
        return sharedTranslationRepository.findById(shareId)
    }
}
