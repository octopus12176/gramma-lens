package com.grammalens.translator.infrastructure.openai

/**
 * OpenAI APIのエラーレスポンスをユーザーフレンドリーなメッセージに変換するマッパー
 * HTTPステータスコードとエラーボディを分析し、適切なエラーメッセージを返す
 */
object OpenAiErrorMapper {
    /**
     * OpenAI APIのエラーをユーザー向けメッセージに変換する
     * @param statusCode HTTPステータスコード
     * @param rawBody APIレスポンスのボディ
     * @return ユーザーに表示するエラーメッセージ（日本語）
     */
    fun toUserMessage(statusCode: Int, rawBody: String): String {
        val body = rawBody.lowercase()
        if (body.contains("insufficient_quota")) {
            return "OpenAI API の利用上限に達しました。課金設定と利用上限を確認してください。"
        }
        if (body.contains("rate_limit_exceeded")) {
            return "OpenAI API のレート制限に達しました。少し待ってから再試行してください。"
        }
        if (body.contains("invalid_api_key")) {
            return "OpenAI APIキーが無効です。キーを再発行して設定してください。"
        }
        if (statusCode == 401) {
            return "OpenAI APIキーを取得できませんでした。キーが未設定または不正です。"
        }
        if (statusCode == 429) {
            return "OpenAI API の呼び出し制限に達しました。時間をおいて再試行してください。"
        }
        return "OpenAI API 呼び出しに失敗しました: $statusCode $rawBody"
    }
}
