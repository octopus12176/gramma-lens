package com.grammalens.translator.application.usecase

import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.repository.SharedTranslationRepository

class CreateShareUseCase(
    private val sharedTranslationRepository: SharedTranslationRepository
) {
    fun invoke(result: TranslationResult): String {
        return sharedTranslationRepository.save(result)
    }
}
