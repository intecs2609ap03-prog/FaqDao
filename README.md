# FAQサイト用DAOサンプル

[リファレンス](https://intecs2609ap03-prog.github.io/FaqDao/)

FAQサイトのデータベースアクセスを学ぶためのJava DAOサンプルです。ユーザー・質問・回答の登録、一覧取得、更新、論理削除を行うDAOと、各テーブルのデータを受け渡すDTOを含みます。学習用のサンプルであり、そのまま本番環境で使うことを想定していません。

## 必要なもの

- JDK 21
- MySQL（または互換データベース）
- MySQL Connector/J 8.4.0
- Eclipse（このリポジトリはEclipse Javaプロジェクトとして設定されています）

## セットアップ

1. リポジトリをチェックアウトし、Eclipseで「既存プロジェクトをワークスペースへインポート」します。
2. MySQL Connector/J 8.4.0を[公式ダウンロードページ](https://dev.mysql.com/downloads/connector/j/)から入手し、ライセンスを確認したうえで、次の場所へ**手動で**配置してください。

   ```text
   libs/mysql-connector-j-8.4.0.jar
   ```

   ライセンス上の理由からConnector/JのJARはこのリポジトリに含めていません。`.gitignore`でも`libs/mysql-connector-j-*.jar`を除外しています。配置後、Eclipseのプロジェクト・ビルド・パスにこのJARが追加されていることを確認してください（`.classpath`には上記パスが登録済みです）。
3. 接続先のMySQLを起動し、初期化SQLを実行します。

   ```sh
   mysql -u root -p < etc/db設計.sql
   ```

   このSQLは`faq_db`データベースを削除して作り直し、テーブルとサンプルデータを登録します。**既存の`faq_db`内のデータは失われるため、学習用の環境でのみ実行してください。**
4. `src/faqdao/sandbox/App.java`の接続URL、ユーザー名、パスワードを自分の環境に合わせて変更します。初期値はローカル学習用の例です。実際の認証情報をコミットしないでください。

   ```java
   var url = "jdbc:mysql://localhost:3306/faq_db";
   var user = "your_user";
   var password = "your_password";
   ```

5. Eclipseで`faqdao.sandbox.App`を実行すると、回答一覧を取得してコンソールに表示します。

## SQLひな型作成用GUIツールについて
![img1](./etc/img_for_readme.png)
`src/dboperator/FaqDbOperatorGUI.java`には、MySQL上に本DAO用のDB基盤を作成・確認するためのGUIツールが含まれています。Eclipseでプロジェクトを開き、`FaqDbOperatorGUI`を実行すると、次の操作をボタンから選べます。

| ボタン | 動作 |
| --- | --- |
| 現在のDBを削除 | `faq_database`を削除します |
| 現在のDBを削除して空のDBを作成 | `faq_db`を削除して作り直します |
| 現在のDBを削除して空テーブルまで作成 | `faq_db`を作り直し、`users`、`posts`、`answers`の空テーブルを作成します |
| 現在のDBを削除してダミーデータまで作成 | `faq_db`と3テーブルを作り直し、動作確認用のサンプルデータを登録します |
| 全テーブルの内容を取得 | `faq_db`内の3テーブルの内容を表示します |

実行前に、`FaqDbOperatorGUI.java`の`DB_CONN_STR`、`DB_USER`、`DB_PASSWORD`を利用するMySQL環境に合わせてください。初期値は`localhost:3306`、ユーザー`root`、パスワード`pass`です。Connector/Jも必要です（セットアップの手順を参照）。EasyButtonsライブラリは`libs/EasyButtons.jar`として同梱されています。

**注意:** DBを作り直すボタンは既存データを削除します。特に空DB・空テーブル・ダミーデータ作成の各操作は`faq_db`を削除してから作成し直すため、必要なデータがある環境では実行しないでください。`現在のDBを削除`ボタンだけは`faq_database`を削除する実装です。いずれも学習用の環境でのみ使用してください。

## 主な構成

| パス | 内容 |
| --- | --- |
| `src/faqdao/daos/` | `UsersDao`、`PostsDao`、`AnswersDao`。各テーブルのCRUD操作 |
| `src/faqdao/dtos/` | DAOから返すDTOとDB接続情報を保持する`DbConfig` |
| `src/faqdao/util/FaqDaoException.java` | DAO操作で発生するSQL例外を包む実行時例外 |
| `src/faqdao/sandbox/App.java` | DAOの利用例 |
| `etc/db設計.sql` | `faq_db`のテーブル定義とサンプルデータ |
| `docs/` | 生成済みJava APIドキュメント |

データベースは`users`、`posts`、`answers`の3テーブルで構成されます。各DAOは`DbConfig`を受け取り、`read(limit, offset)`でページング付きの一覧を取得します。`delete(id)`はレコードを物理削除せず、`deleteFlag`を設定する論理削除です。

## DAOの利用例

```java
var config = new DbConfig(
    "jdbc:mysql://localhost:3306/faq_db",
    "your_user",
    "your_password"
);

var answersDao = new AnswersDao(config);
var answers = answersDao.read(100, 0);
answers.forEach(System.out::println);
```

`DbConfig`、`AnswersDao`などはそれぞれ`faqdao.dtos`、`faqdao.daos`パッケージにあります。ユーザーや質問を操作する場合は、対応する`UsersDao`または`PostsDao`を使用してください。

## 注意事項

- このプロジェクトにはMaven/Gradleのビルド設定はありません。Eclipseの設定を利用するか、各自でビルド環境を用意してください。
- `App.java`の接続情報はコード内のサンプル値です。共有環境や本番環境では、環境変数や安全な設定管理に置き換えてください。
- SQLのサンプルパスワード値（`AAA`など）はダミーデータであり、安全なパスワードハッシュではありません。
- `THIRD_PARTY_NOTICE.txt`に同梱ライブラリのライセンス情報があります。追加の依存ライブラリを利用する場合も、それぞれのライセンスを確認してください。
