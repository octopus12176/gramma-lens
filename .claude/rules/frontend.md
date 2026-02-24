# paths: frontend/src/**/*.ts, frontend/src/**/*.tsx, frontend/*.html, frontend/package.json, frontend/tsconfig.json

# フロントエンド開発ガイド

TypeScript + Vite で実装。

## プロジェクト構成

```
frontend/
├── src/
│   ├── main.ts              UI・イベント処理（翻訳、共有機能など）
│   ├── types/api.ts         API 型定義
│   ├── api/translatorApi.ts API 呼び出し関数
│   └── utils/escapeHtml.ts  XSS対策用エスケープ
├── index.html               HTML エントリーポイント
├── package.json
├── tsconfig.json
└── vite.config.ts           API プロキシ設定
```

## 重要なルール

### 1. API型定義との同期
`frontend/src/types/api.ts` とバックエンド `ApiDtos.kt` は常に同期。
型ズレはビルド失敗の原因。

```typescript
// ✓ 型チェック済み
const response: TranslateResponse = await requestTranslation(request)

// ✗ any型は避ける
const response: any = await requestTranslation(request)
```

### 2. XSS対策：HTML エスケープ必須
API レスポンスを `innerHTML` に渡す前に **必ず** `escapeHtml()` を使用。

**良い例:**
```typescript
const safeText = escapeHtml(response.analysis.notes)
element.innerHTML = `<p>${safeText}</p>`
```

**悪い例（XSS脆弱性）:**
```typescript
element.innerHTML = `<p>${response.analysis.notes}</p>`  // ✗ 危険
```

エスケープが必要なフィールド:
- `analysis.notes`, `analysis.syntax`, `analysis.sentencePattern`, `analysis.sentenceSlots`
- すべての `analysis.words[].meaning`, `analysis.idioms`

### 3. 開発サーバーのAPI プロキシ
`vite.config.ts` で `/api/*` → `http://localhost:8080/api/*` に自動プロキシ。
本番: バックエンドと同じドメインで配信するか CORS 対応。

### 4. 共有機能フロー
1. 翻訳実行 → `shareId` と `shareUrl` 取得
2. URL パラメータ `?share=<shareId>` でシェア
3. 他ユーザー訪問 → `/api/share/{shareId}` で GET して表示

```typescript
const params = new URLSearchParams(window.location.search)
const shareId = params.get("share")
if (shareId) {
  const sharedData = await fetchSharedTranslation(shareId)
  displayTranslationResult(sharedData)
}
```

## よく使うコマンド

```bash
cd frontend

npm install              # 依存関係インストール
npm run dev             # 開発サーバー起動（ホットリロード有効）
npm run build           # ビルド（型チェック + バンドル）
npm run preview         # ビルド結果プレビュー
```

## TypeScript 設定

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "strict": true,
    "module": "ESNext",
    "esModuleInterop": true,
    "skipLibCheck": true,
    "forceConsistentCasingInFileNames": true
  }
}
```

重要: `strict: true` で厳密なチェック有効。型エラーでビルド失敗。

## デバッグ

```bash
# npm install 失敗時
npm cache clean --force
rm -rf node_modules package-lock.json
npm install

# ビルド失敗：型エラー確認
npm run build  # エラー行番号表示

# 開発サーバーが起動しない（ポート競合）
lsof -i :5173
npm run dev -- --port 3000
```

## ビルド出力

`dist/` ディレクトリ: `index.html`, `assets/main-*.js/.css`
→ setup.md の「デプロイパターン」を参照
