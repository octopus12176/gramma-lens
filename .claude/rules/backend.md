# paths: backend/src/main/kotlin/**/*.kt, backend/build.gradle.kts

# バックエンド開発ガイド

Kotlin + Ktor で実装。オニオンアーキテクチャを採用。

## アーキテクチャ概要

```
backend/src/main/kotlin/com/grammalens/translator/
├── domain/            【ビジネスロジック層】他層に依存しない
│   ├── model/         エンティティ、ドメインモデル
│   ├── service/       サービスインターフェース
│   └── repository/    リポジトリインターフェース
├── application/       【ユースケース層】Domain層を利用
│   ├── usecase/
│   └── dto/
├── infrastructure/    【実装層】外部連携（OpenAI, DB等）
│   ├── openai/
│   └── repository/
├── presentation/      【API層】HTTP処理
│   ├── route/
│   └── dto/
└── Main.kt            DI組み立て＆起動
```

## 重要なルール

### 1. Domain層の独立性維持
- Domain層はフレームワーク非依存
- 外部ライブラリをインポートしない
- ビジネスロジックのみ実装

**良い例:**
```kotlin
// domain/service/TranslationService.kt
interface TranslationService {
    suspend fun translate(text: String, direction: TranslationDirection): TranslationResult
}
```

**悪い例:**
```kotlin
// HttpClient等をインポート → NG
import io.ktor.client.HttpClient
```

### 2. DI管理
- すべてのDIは `Main.kt` の `module()` で組み立て
- 新規依存関係は必ずここで追加

### 3. 詳細度別プロンプト
`AnalysisDetailLevel` に応じた異なるプロンプトを生成（`OpenAiPromptFactory`）
- `simple`: 翻訳中心、notes空文字列
- `standard`: 翻訳 + 実用的な文法解説
- `advanced`: フル解析 + 文化的背景を含む

### 4. 共有データの永続化
現在: `InMemorySharedTranslationRepository`（メモリ保存、再起動で消える）
本番: DatabaseやKVストア（`SharedTranslationRepository`インターフェース実装切り替え）

### 5. エラーハンドリング
`Main.kt` の `StatusPages`:
- `IllegalArgumentException` → 400
- `IllegalStateException` → 502 (OpenAI API エラー)
- `HttpRequestTimeoutException` → 504

### 6. CORS設定（本番では修正必須）
現在: `anyHost()` で全オリジンを許可
本番: `allowHost("example.com", "https")` に変更

## よく使うコマンド

```bash
cd backend

gradle run              # 開発サーバー起動
gradle build            # ビルド
gradle clean build      # クリーンビルド
gradle compileKotlin    # コンパイルのみ
gradle dependencies     # 依存関係確認
```

## 環境変数

- `OPENAI_API_KEY`: OpenAI API キー（環境変数で管理推奨）

未設定で APIKey パラメータ指定なし → API呼び出し失敗

## 設定値・本番修正

### CORS
```kotlin
install(CORS) {
    allowHost("example.com", "https")  // 信頼できるオリジンのみ
    allowHeader("Content-Type")
    allowMethod(HttpMethod.Get)
    allowMethod(HttpMethod.Post)
}
```

### ロギング（API キー露出防止）
```kotlin
// API キーをマスク
val masked = message.replace(Regex("""sk-[A-Za-z0-9-]+"""), "sk-***")
```

### リクエストサイズ制限
`application.conf`:
```
ktor.server.request.max-size = 1048576  # 1MB
```

## デバッグ

```bash
# ビルドキャッシュクリア
gradle clean build

# Gradle daemon 再起動
gradle --stop
gradle build

# JVM ヒープサイズ指定
java -Xmx512m -jar translator-0.1.0.jar
```
