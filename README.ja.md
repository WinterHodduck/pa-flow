# PA-Flow

[한국어](README.md) · [English](README.en.md) · [简体中文](README.zh-CN.md) · **日本語**

**1件の支出が、申請 → 承認 → 予算への反映 → 分析へと進む流れを実装した、社内向けの支出承認・予算管理ERP**

▶️ **[デモ動画を見る（韓国語）](https://youtu.be/G_N8IfkGxYw)**

メニューを増やす代わりに、この1つの流れを深く作り込みました。金額が狂わないこと、権限が漏れないこと、誰がいつ処理したかが残ることを目標にしています。

> Pearl Abyssの公開資料を参考に制作した**個人ポートフォリオ**であり、同社の実際のシステムとは関係ありません。社員・組織・予算・承認のデータはすべて架空のものです。`ir_quarterly`テーブルのみ、公開されている3Q26 Earnings Letterの数値を使用しています。

アプリの画面、コードのコメント、リンク先の文書は韓国語です。操作に必要なボタンには、韓国語の名称をかっこ内に記載しています。

| 文書の詳細と承認 | 予算状況 |
|---|---|
| ![文書の詳細](docs/images/detail.png) | ![予算状況](docs/images/budget.png) |

## 主な機能

- **電子承認**: 支出申請書の作成、申請、承認、差し戻し、取り下げ。金額に応じて承認ルートを自動で作成します。
- **予算**: 申請すると予約、最終承認で執行、差し戻し・取り下げで予約を解除します。残りの予算を超える金額は申請できません。
- **権限**: セッションログイン、役割ごとのアクセス制限、ログインに5回失敗するとアカウントをロック。文書を閲覧できるのは、起案者と承認ルートに含まれる人だけです。
- **分析**: 承認が遅れる段階をSQLとPythonで分析しました。→ [分析レポート（韓国語）](analysis/README.md)

| 金額（ウォン） | 承認ルート |
|---|---|
| 1,000,000未満 | チーム長 |
| 1,000,000以上 | チーム長 → 本部長 |
| 10,000,000以上 | チーム長 → 本部長 → 財務チーム長 |

## 技術スタック

| 領域 | 使用技術 |
|---|---|
| バックエンド | Java 17、Spring Boot 4.2、Spring Security、Spring Data JPA |
| DB | MySQL 8.4 |
| フロントエンド | React 19、Vite 8、React Router |
| 分析 | SQL（CTE、ウィンドウ関数）、pandas、matplotlib、Google Analytics 4 |
| テスト | JUnit、AssertJ |
| 実行環境 | Docker Compose、nginx |

## 解決した課題

### 1. 2人が同じ予算を同時に使ったら？

残りの予算の60%にあたる文書を2件同時に申請すると、どちらも「まだ足りる」と判断し、予算を超えてしまう可能性があります。

- `Budget`に`@Version`を付けた**楽観的ロック**により、後から保存したリクエストを409で拒否します。
- 最初はデッドロックが発生しました。元帳へのINSERTが先に予算の行をロックし、その後お互いのUPDATEを待ち続けたことが原因です。`flush()`で予算のUPDATEを先に実行するよう順序を変えて解決しました。
- 同時申請とダブルクリックの状況を[結合テスト](backend/src/test/java/com/paflow/budget/BudgetConcurrencyTest.java)で再現し、1件だけが反映されることを確認しています。

### 2. 予算の金額が正しいことをどう証明するか？

予算の合計とは別に、予約・執行・解除をすべて**元帳**（`budget_transaction`）に記録します。文書、承認ルート、予算、元帳は1つのトランザクションにまとめているため、一緒に保存されるか、一緒に取り消されます。[点検SQL](db/05_ledger_check.sql)で合計と元帳が一致しない予算を探し、0件であれば正常です。

### 3. 状態の誤った変更をどう防ぐか？

「承認済みの文書を再び申請する」といったリクエストを防ぐため、許可する状態の変化を`DocumentStatus` enumの1か所にまとめました。ルールにない変化はすべて409で拒否します。実際に、画面側のミスで申請が2回送信されたとき、このチェックが2回目のリクエストを防ぎました。

### 4. 申請だけが失敗すると文書が増え続ける問題

作成は成功し、申請だけが失敗した場合、もう一度押すと新しい文書が作られていました。保存後に詳細画面へ移動し、作成済みの文書を申請し直すように変更しました。

## 構成

```mermaid
flowchart LR
    U[ブラウザ<br/>React] -->|/api| S[Spring Security<br/>ログイン・CSRF検査]
    S --> C[Controller] --> V[Service<br/>権限・状態・予算のルール] --> R[Repository] --> D[(MySQL)]
    D --> A[SQL + Python<br/>ボトルネック分析]
```

```
pa-flow/
├─ backend/     Spring Boot API (approval, budget, employee, security, common)
├─ frontend/    Reactの画面
├─ db/          テーブル、ダミーデータ、点検・分析SQL
├─ analysis/    Pythonによる分析とレポート
├─ docker-compose.yml   DB・バックエンド・画面をまとめて起動
├─ project-documents/01_ERP_spec.md   業務ルールとAPI一覧（韓国語）
└─ project-documents/02_ERD.md        ERDと設計の理由（韓国語）
```

## 実行方法

### まとめて起動する（Docker）

[Docker Desktop](https://www.docker.com/products/docker-desktop/)があれば、DB、バックエンド、画面が一度に起動します。初回は必要なファイルをダウンロードするため、数分かかります。

```bash
docker compose up --build
```

http://localhost:3000 を開き、下の[アカウント](#4-ログインしてみる)でログインします。終了するときは`Ctrl+C`、データも初期状態に戻すときは`docker compose down -v`を実行します。

### 個別にインストールして起動する（開発用）

**必要なもの**: JDK 17、MySQL 8.0以上、Node.js 22.22以上

### 1. DBを作成する

プロジェクトのフォルダで順番に実行します。`00`～`02`は最初の1回だけ実行します。

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/00_create_db.sql
mysql -u root -p --default-character-set=utf8mb4 < db/01_schema.sql
mysql -u root -p --default-character-set=utf8mb4 < db/02_seed.sql
```

アプリが使用するアカウントを作成します。rootで接続し、パスワードを決めて実行してください。

```sql
CREATE USER 'paflow_app'@'localhost' IDENTIFIED BY 'change_me';
GRANT SELECT, INSERT, UPDATE, DELETE ON paflow.* TO 'paflow_app'@'localhost';
```

### 2. バックエンドを起動する

```bash
cd backend
cp application-local.properties.example src/main/resources/application-local.properties
# コピーしたファイルのパスワード（必要ならポートも）を変更してから実行
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

### 3. 画面を起動する

新しいターミナルで実行し、http://127.0.0.1:5173 を開きます。

```bash
cd frontend
npm install
npm run dev
```

### 4. ログインしてみる

すべてのアカウントのパスワードは`paflow1234!`です（ローカルでの練習専用）。

| アカウント | 役割 | 試せること |
|---|---|---|
| web.staff1@example.com | Webサービスチームの社員 | 支出申請書の作成、申請（상신）、取り下げ（회수） |
| web.lead@example.com | Webサービスチーム長 | 承認待ち一覧（결재함）で承認（승인）、差し戻し（반려） |
| finance.lead@example.com | 財務チーム長 | 10,000,000ウォン以上の文書の最終承認 |

### テスト

MySQLが起動していて、上の1と2の設定が終わった状態で実行します。

```bash
cd backend
./gradlew test
```

## まだ実装していないこと

- 監査ログはテーブルを設計しただけで、記録する機能はありません。
- 予算編成は画面がなく、SQLで入力します。
- 財務チームがすべての文書を閲覧できる権限は、設計のみです。
