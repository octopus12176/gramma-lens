# paths: backend/src/main/kotlin/**/Main.kt, frontend/src/utils/escapeHtml.ts, frontend/src/**/*.ts

# セキュリティガイド

## 重要な対策

### 1. OpenAI API キー管理
**現在**: 環境変数 + リクエストパラメータ
**本番**: 環境変数のみ + HTTPS 強制

### 2. CORS設定
**現在**: `anyHost()` (開発用)
**本番**: `allowHost("example.com", "https")` に限定 (未設定だと API キー消費リスク)

### 3. XSS対策（フロントエンド）
**必須**: `innerHTML` 前に `escapeHtml()` を使用
対象フィールド: `analysis.*` (notes, syntax, sentencePattern, sentenceSlots, words[].meaning, idioms)

### 4. SQL インジェクション
**本番 DB 導入時**: プレースホルダ `?` を使用、ORM/QueryBuilder 推奨（sqldelight, exposed）

### 5. リクエスト検証
**本番**: リクエストサイズ制限 1MB (`application.conf`), レート制限 (IP/ユーザー単位), タイムアウト 30秒

### 6. ロギング（機密情報露出防止）
**本番**: API キーをマスク (`sk-***`)、エラーは詳細をログのみ保存（クライアントに汎用メッセージ返却）

### 7. HTTPS強制
**本番必須**: HTTP → HTTPS リダイレクト、HSTS ヘッダ設定

### 8. 共有データの有効期限
**本番推奨**: 24h～7d の有効期限設定、期限切れ定期クリーンアップ

### 9. API レート制限
**本番推奨**: Redis 使用（IP/ユーザー単位、例: 1分で10リクエスト上限）

## チェックするべき点

実装時に以下を確認：
- [ ] XSS: API レスポンス→`innerHTML` 時に `escapeHtml()` 使用
- [ ] CORS: 本番で `anyHost()` を削除、特定オリジンのみ許可
- [ ] API キー: 環境変数で管理、リクエストパラメータで指定しない
- [ ] ログ: API キーがマスクされている
- [ ] HTTPS: 本番で強制（HTTP リダイレクト）
- [ ] SQL: DB使用時はプレースホルダを使用
- [ ] リクエストサイズ: 1MB 制限設定
- [ ] エラーメッセージ: 内部構造が推測できない汎用メッセージ
