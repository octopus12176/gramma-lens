# Gramma Lens (JP/EN 翻訳 + 文法解説)

日本語→英語 / 英語→日本語の翻訳と、文法解説・語句分解・解釈メモを返すアプリです。  
デザインは `translator-pop.html` のテイストを踏襲しています。

## 技術スタック

- バックエンド: Kotlin + Ktor
- フロントエンド: TypeScript + Vite
- 生成AI: OpenAI Chat Completions API

## フォルダ構成（オニオンアーキテクチャ）

```text
backend/
  src/main/kotlin/com/grammalens/translator/
    domain/          # エンティティ・ドメインインターフェース
    application/     # ユースケース
    infrastructure/  # OpenAI連携・インメモリ共有リポジトリ実装
    presentation/    # APIのDTOとルーティング
    Main.kt          # DI組み立てとKtor起動

frontend/
  src/
    api/             # バックエンドAPI呼び出し
    types/           # 型定義
    utils/           # 共通ユーティリティ
    main.ts          # 画面ロジック
    style.css        # デザイン
```

## バックエンド起動

1. OpenAI APIキーを環境変数に設定（任意）
   - `export OPENAI_API_KEY="sk-..."`
2. バックエンド起動
   - `cd backend`
   - `gradle run`

## フロントエンド起動

1. 依存関係インストール
   - `cd frontend`
   - `npm install`
2. 開発サーバー起動
   - `npm run dev`

## 共有機能

- 翻訳成功時に `shareId` と `shareUrl` を生成します。
- UIの「共有」ボタンでURLをコピーできます。
- 共有URLを開くと `?share=<id>` から結果を再表示します。

## APIエンドポイント

- `POST /api/translate`
  - body: `{ "text": "...", "direction": "ja-en|en-ja", "apiKey": "sk-...", "model": "gpt-4.1-nano|gpt-4.1", "detailLevel": "simple|standard|advanced" }`
  - `apiKey` 未指定時は `OPENAI_API_KEY` を使用
  - `text` は 1200 文字以内
  - `model` 未指定時は `gpt-4.1-nano`（低コスト）
  - `detailLevel` 未指定時は `standard`（解説量バランス）
- `GET /api/share/{shareId}`
  - 共有済み翻訳データを返却

## 補足

- 共有データはインメモリ保存のため、サーバー再起動で消えます。
- 本番運用では DB か KV ストアへ置き換えてください。
- `detailLevel` の出力方針:
  - `simple`: 翻訳中心、文法は最小限、`notes` は空
  - `standard`: 翻訳 + 実用的な文法/構文解説
  - `advanced`: フル解析 + `文化的背景:` を含む補足
