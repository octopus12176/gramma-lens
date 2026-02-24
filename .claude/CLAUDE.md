# CLAUDE.md

**Gramma Lens**: 日本語↔英語翻訳＋文法解説Web app | Kotlin/Ktor + TypeScript/Vite

## クイックスタート

```bash
export OPENAI_API_KEY="sk-..."
cd backend && gradle run        # localhost:8080
cd frontend && npm install && npm run dev  # localhost:5173
```

## 重要ルール

- **環境変数**: 開発開始前に `export OPENAI_API_KEY="sk-..."` を設定
- **言語統一**: コードコメント、コミットメッセージ、ドキュメントは**日本語**で統一
- **型同期**: `frontend/src/types/api.ts` ↔ `backend/.../ApiDtos.kt` は完全同期
- **コミット前チェック**: 必ず `gradle build && npm run build` を実行して型チェック
- **XSS対策**: `innerHTML` 前に必ず `escapeHtml()` を使用（詳細は [`frontend.md`](./.claude/rules/frontend.md)）
- **セキュリティ・CORS**: 本番環境では必ず [`security.md`](./.claude/rules/security.md) のチェックリストを確認

## ドキュメント

- [`backend.md`](./.claude/rules/backend.md) - アーキテクチャ（オニオン）、DI
- [`frontend.md`](./.claude/rules/frontend.md) - TS 設定、共有機能フロー
- [`api.md`](./.claude/rules/api.md) - エンドポイント、リクエスト/レスポンス仕様
- [`security.md`](./.claude/rules/security.md) - XSS、CORS、API キー、本番対応
- [`setup.md`](./.claude/rules/setup.md) - セットアップ、ビルド、本番チェックリスト
