package com.grammalens.translator.application.usecase

import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.repository.SharedTranslationRepository

/**
 * 共有IDから翻訳結果を取得するユースケース。
 *
 * 他ユーザーが共有URLを訪問した際、その URL に含まれる shareId を使って
 * 対応する翻訳結果をリポジトリから取得する。
 */
class GetSharedTranslationUseCase(
    private val sharedTranslationRepository: SharedTranslationRepository
) {
    /**
     * 指定された共有IDから翻訳結果を取得する。
     *
     * @param shareId 取得対象の共有ID
     * @return 共有データが存在する場合は [TranslationResult]、存在しない場合は null
     */
    fun invoke(shareId: String): TranslationResult? {
        return sharedTranslationRepository.findById(shareId)
    }
}
