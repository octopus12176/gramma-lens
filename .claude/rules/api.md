# paths: backend/src/main/kotlin/**/presentation/dto/ApiDtos.kt, backend/src/main/kotlin/**/presentation/route/TranslationRoutes.kt, frontend/src/types/api.ts

# API 仕様

## エンドポイント一覧

| メソッド | パス | 説明 |
|---------|------|------|
| POST | `/api/translate` | テキストを翻訳・分析 |
| GET | `/api/share/{shareId}` | 共有データを取得 |
| GET | `/` | ヘルスチェック |

## POST /api/translate

### リクエスト

```json
{
  "text": "Hello, world!",
  "direction": "en-ja",
  "apiKey": "sk-proj-...",
  "model": "gpt-4o-mini",
  "detailLevel": "standard"
}
```

| フィールド | 型 | 必須 | 説明 | デフォルト |
|----------|-----|------|------|----------|
| `text` | string | ✓ | 翻訳対象テキスト（1200文字以内） | - |
| `direction` | string | ✓ | `"ja-en"` または `"en-ja"` | - |
| `apiKey` | string | - | OpenAI APIキー | 環境変数 `OPENAI_API_KEY` |
| `model` | string | - | OpenAI モデル | `"gpt-4o-mini"` |
| `detailLevel` | string | - | `"simple"`, `"standard"`, `"advanced"` | `"standard"` |

**validation:**
- `text` > 1200文字 → 400 Bad Request
- `direction` 不正値 → 400 Bad Request
- API キー未設定・無効 → 502 Bad Gateway
- OpenAI API タイムアウト → 504 Gateway Timeout

### レスポンス (200 OK)

```json
{
  "translation": "こんにちは、世界！",
  "analysis": {
    "grammar": [
      { "label": "挨拶", "value": "一般的な挨拶表現" }
    ],
    "words": [
      { "word": "Hello", "type": "interjection", "meaning": "挨拶" }
    ],
    "idioms": [],
    "sourceSentence": "Hello, world!",
    "sentencePattern": "Exclamation",
    "sentenceSlots": "[Greeting], [Object]!",
    "syntax": "Interjection + Noun construction",
    "notes": "オプション（detailLevel依存）"
  },
  "inputText": "Hello, world!",
  "direction": "en-ja",
  "shareId": "abc123",
  "shareUrl": "/?share=abc123",
  "createdAt": "2025-02-24T12:34:56.789Z"
}
```

## GET /api/share/{shareId}

### リクエスト

```
GET /api/share/abc123
```

### レスポンス (200 OK)

`/api/translate` と同じだが `shareUrl` フィールドなし。

### エラーレスポンス

- **404 Not Found**: 共有データが見つからない
- **400 Bad Request**: `shareId` パラメータ未指定

## GET /

ヘルスチェック

### レスポンス (200 OK)

```json
{
  "service": "Gramma Lens Translator API",
  "health": "ok"
}
```

## データモデル概要

**TranslateRequest**: `text`, `direction`, `apiKey?`, `model?`, `detailLevel?`
**TranslateResponse**: `translation`, `analysis`, `inputText`, `direction`, `shareId`, `shareUrl`, `createdAt`
**SharedTranslationResponse**: 上記から `shareUrl` を除く
**AnalysisResponse**: `grammar[]`, `words[]`, `idioms[]`, `sourceSentence`, `sentencePattern`, `sentenceSlots`, `syntax`, `notes`
- `GrammarPointResponse`: `label`, `value`
- `WordTokenResponse`: `word`, `reading?`, `type`, `meaning`
**ErrorResponse**: `message`

## 共有機能仕様

- `shareId`: ランダム生成（現在: メモリ内保存、サーバー再起動で消える）
- 本番: DB/KV ストアへの置き換え推奨
- 有効期限: 設定なし（本番では 24h～7d 推奨）

## CORS ポリシー

開発: `Access-Control-Allow-Origin: *`
本番: `Access-Control-Allow-Origin: https://example.com` に制限

## 開発・本番の主な差異

| 項目 | 開発 | 本番 |
|------|------|------|
| CORS | anyHost() | 特定オリジンのみ |
| API キー管理 | 環境変数 | 環境変数のみ |
| 共有データ | メモリ（再起動で消える） | DB/KV |
| HTTPS | 不要 | 必須 |
| レート制限 | なし | あり推奨 |
