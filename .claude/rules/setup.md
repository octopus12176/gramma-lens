# paths: backend/build.gradle.kts, frontend/package.json, .github/workflows/**/*.yml

# 開発環境と運用

## 前提条件

**バックエンド**: JDK 17+, Gradle 8.0+ (./gradlew 含む)
**フロントエンド**: Node.js 18+, npm 9.0.0+
**その他**: Git, OpenAI API キー

## 開発フロー

1. `export OPENAI_API_KEY="sk-..."` 設定
2. `cd backend && gradle run` (localhost:8080)
3. `cd frontend && npm install && npm run dev` (localhost:5173)

## ビルド

**バックエンド**: `gradle build` → `build/libs/translator-0.1.0.jar`
**フロントエンド**: `npm run build` → `dist/` (型チェック + バンドル)
**テスト**: 未実装 (`gradle test`, Vitest)

## 本番デプロイ

**Docker** - バックエンド: `eclipse-temurin:17-jdk-alpine` + JAR, フロントエンド: Node builder → Nginx

**デプロイパターン**:
1. バックエンドと同じサーバー (`/` → dist, `/api` → API)
2. Nginx リバースプロキシ (`/` → 静的, `/api` → API)
3. CDN + API (`dist/` を S3/CloudFlare Pages へ、CORS必須)

**例**: `gcloud run deploy gramma-lens-backend --source ./backend --set-env-vars OPENAI_API_KEY=$OPENAI_API_KEY`

## 本番チェックリスト

デプロイ前に確認:

**セキュリティ**
- [ ] CORS: `anyHost()` を削除、特定オリジンのみ許可
- [ ] HTTPS: 強制（HTTP → HTTPS リダイレクト）
- [ ] HSTS: ヘッダ設定
- [ ] API キー: 環境変数で管理
- [ ] ログ: API キーがマスクされている

**機能**
- [ ] ヘルスチェック: エンドポイント実装
- [ ] エラーメッセージ: 内部構造が推測できない

**性能・運用**
- [ ] フロントエンド: バンドルサイズ確認
- [ ] ロギング: ログ集約設定（CloudLogging等）
- [ ] モニタリング: エラー監視（Sentry等）
- [ ] 共有データ: 有効期限設定（24h～7d推奨）
- [ ] レート制限: IP単位でのリクエスト制限実装

## トラブルシューティング

ポート競合: `lsof -i :8080` / `lsof -i :5173`
キャッシュクリア: `gradle --stop && gradle clean build` / `npm cache clean --force && rm -rf node_modules && npm install`
メモリ不足: `GRADLE_OPTS="-Xmx2g"` / `NODE_OPTIONS="--max-old-space-size=4096"`

## CI/CD (GitHub Actions)

`push main` 時に `./gradlew build` と `npm ci && npm run build` 実行、GCP デプロイ
