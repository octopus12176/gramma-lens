package com.grammalens.translator.application.usecase

import com.grammalens.translator.domain.model.TranslationResult
import com.grammalens.translator.domain.repository.SharedTranslationRepository

/**
 * 翻訳結果を共有可能な状態で保存するユースケース。
 *
 * 翻訳実行後、その結果を他ユーザーと共有するために必要な処理を行う。
 * 一意な共有ID (shareId) を生成し、リポジトリに保存する。
 */
class CreateShareUseCase(
    private val sharedTranslationRepository: SharedTranslationRepository
) {
    /**
     * 翻訳結果を共有用に保存し、共有IDを返す。
     *
     * @param result 保存対象の翻訳結果
     * @return 共有用ID（他ユーザーがこのIDで結果を取得可能）
     */
    fun invoke(result: TranslationResult): String {
        return sharedTranslationRepository.save(result)
    }
}
