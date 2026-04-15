# Book Management API

Kotlin、Spring Boot、jOOQ、Flyway を使用した書籍・著者管理バックエンド API です。

## 技術スタック

- **言語**: Kotlin
- **フレームワーク**: Spring Boot 3.3
- **DB アクセス**: jOOQ 3.19
- **マイグレーション**: Flyway
- **データベース**: PostgreSQL 16
- **ビルド**: Gradle (Kotlin DSL)
- **Java**: 21

---

## 起動手順

### 1. データベースの起動

Docker を使用して PostgreSQL を起動します:

```bash
docker compose up -d
```

PostgreSQL 16 がポート `5432` で起動します。接続情報は以下のとおりです:
- **データベース名**: `bookmanagement`
- **ユーザー**: `postgres`
- **パスワード**: `password`

次の手順に進む前に、コンテナが正常に起動していることを確認してください:

```bash
docker compose ps
```

### 2. jOOQ コードの生成

jOOQ のクラスは SQL マイグレーションファイルから生成されます。初回と、マイグレーションファイルを変更した際に実行してください:

```bash
./gradlew generateJooq
```

### 3. アプリケーションの起動

```bash
./gradlew bootRun
```

起動時に Flyway マイグレーションが自動で実行されます。アプリケーションは `http://localhost:8080` で起動します。

---

## Swagger を使った API テスト

アプリケーション起動後、ブラウザで Swagger UI を開いてください:

```
http://localhost:8080/swagger-ui.html
```

Swagger UI からできること:
- 利用可能なエンドポイントの一覧確認
- ブラウザから直接リクエストの送信
- リクエスト・レスポンスのスキーマおよびバリデーションルールの確認

> レスポンスヘッダーに `X-Trace-Id` が含まれます。この値を使って、アプリケーションログと対応するリクエストを特定できます。

---

## ユニットテストの実行

ユニットテストは [MockK](https://mockk.io/) を使用しており、データベースなしで実行できます。

```bash
./gradlew test
```

### テストクラス一覧

| クラス | テスト内容 |
|--------|-----------|
| `AuthorServiceTest` | 著者の作成・更新・書籍取得・存在しない場合のエラー |
| `BookServiceTest` | 書籍の作成・更新・無効なステータス遷移・存在しない場合のエラー |

### 特定のテストクラスのみ実行

```bash
./gradlew test --tests "com.example.bookmanagement.service.AuthorServiceTest"
./gradlew test --tests "com.example.bookmanagement.service.BookServiceTest"
```

### 特定のテストケースのみ実行

```bash
./gradlew test --tests "com.example.bookmanagement.service.BookServiceTest.create should return BookResponse with correct data"
```

---

## ログ

アプリケーションログはコンソールと `logs/application.log` の両方に出力されます。

各ログ行には `traceId` が含まれており、`X-Trace-Id` レスポンスヘッダーと照合することで、リクエストとログを紐付けることができます:

```
2026-04-15 09:01:23 [http-nio-8080-exec-1] [a1b2c3d4-...] INFO  c.e.b.filter.AccessLogFilter - POST /api/books -> 201 (45ms) [127.0.0.1]
```
