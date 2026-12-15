DROP DATABASE IF EXISTS faq_db;
CREATE DATABASE IF NOT EXISTS faq_db;
USE faq_db;

CREATE TABLE users (
    id INT AUTO_INCREMENT, #ID
    name VARCHAR(60) NOT NULL, #名前
    createDate DATE NOT NULL DEFAULT CURRENT_TIMESTAMP, #作成日
    passwordHash VARCHAR(256) NOT NULL UNIQUE, #ハッシュ値
    mail VARCHAR(256) NOT NULL UNIQUE, #メール
    deleteFlag TINYINT(1) NOT NULL DEFAULT 0, #論理削除フラグ

    PRIMARY KEY (id)
);

CREATE TABLE posts (
    id INT AUTO_INCREMENT, #ID
    userId INT, #ユーザーの外部キー
    title VARCHAR(60) NOT NULL, #タイトル
    content VARCHAR(512) NOT NULL, #コンテント
    createDate DATE NOT NULL DEFAULT CURRENT_TIMESTAMP, #作成日
    deleteFlag TINYINT(1) NOT NULL DEFAULT 0, #論理削除フラグ

    PRIMARY KEY (id),
    FOREIGN KEY (userId) REFERENCES users(id)
);

CREATE TABLE answers (
    id INT AUTO_INCREMENT,
    userId INT, #ユーザーの外部キー
    postId INT, # postの外部キー
    content VARCHAR(512) NOT NULL,
    createDate DATE NOT NULL DEFAULT CURRENT_TIMESTAMP, #作成日
    deleteFlag TINYINT(1) NOT NULL DEFAULT 0, #論理削除フラグ

    PRIMARY KEY (id),
    FOREIGN KEY (userId) REFERENCES users(id),
    FOREIGN KEY (postId) REFERENCES posts(id)
);

#ダミーデータ
INSERT INTO users (name, passwordHash, mail) VALUES ('南部', 'AAA', 'AAA@gmail.com');
INSERT INTO users (name, passwordHash, mail) VALUES ('有坂', 'BBB', 'BBB@gmail.com');
INSERT INTO users (name, passwordHash, mail) VALUES ('豊和', 'CCC', 'CCC@gmail.com');

INSERT INTO posts (usersId, title, content) VALUES (1, '南部の質問', '南部のコンテンツ');
INSERT INTO posts (usersId, title, content) VALUES (2, '有坂の質問', '有坂のコンテンツ');
INSERT INTO posts (usersId, title, content) VALUES (3, '豊和の質問', '豊和のコンテンツ');

INSERT INTO answers (userId, postId, content) VALUES (1, 1, '南部の南部のための回答');
INSERT INTO answers (userId, postId, content) VALUES (1, 2, '南部の有坂のための回答');
INSERT INTO answers (userId, postId, content) VALUES (1, 3, '南部の豊和のための回答');
INSERT INTO answers (userId, postId, content) VALUES (2, 1, '有坂の南部のための回答');
INSERT INTO answers (userId, postId, content) VALUES (2, 2, '有坂の有坂のための回答');
INSERT INTO answers (userId, postId, content) VALUES (2, 3, '有坂の豊和のための回答');
INSERT INTO answers (userId, postId, content) VALUES (3, 1, '豊和の南部のための回答');
INSERT INTO answers (userId, postId, content) VALUES (3, 2, '豊和の有坂のための回答');
INSERT INTO answers (userId, postId, content) VALUES (3, 3, '豊和の豊和のための回答');

/*
MariaDB [faq_db]> select * from users;
+----+------+------------+--------------+---------------+------------+
| id | name | createDate | passwordHash | mail          | deleteFlag |
+----+------+------------+--------------+---------------+------------+
|  1 | 南部 | 2026-12-08 | AAA          | AAA@gmail.com |          0 |
|  2 | 有坂 | 2026-12-08 | BBB          | BBB@gmail.com |          0 |
|  3 | 豊和 | 2026-12-08 | CCC          | CCC@gmail.com |          0 |
+----+------+------------+--------------+---------------+------------+
3 rows in set (0.000 sec)

MariaDB [faq_db]> select * from posts
    -> ;
+----+---------+------------+------------------+------------+------------+
| id | userId  | title      | content          | createDate | deleteFlag |
+----+---------+------------+------------------+------------+------------+
|  1 |       1 | 南部の質問 | 南部のコンテンツ | 2026-12-08 |          0 |
|  2 |       2 | 有坂の質問 | 有坂のコンテンツ | 2026-12-08 |          0 |
|  3 |       3 | 豊和の質問 | 豊和のコンテンツ | 2026-12-08 |          0 |
+----+---------+------------+------------------+------------+------------+
3 rows in set (0.000 sec)

MariaDB [faq_db]> select * from answers;
+----+--------+--------+------------------------+------------+------------+
| id | userId | postId | content                | createDate | deleteFlag |
+----+--------+--------+------------------------+------------+------------+
|  1 |      1 |      1 | 南部の南部のための回答 | 2026-12-08 |          0 |
|  2 |      1 |      2 | 南部の有坂のための回答 | 2026-12-08 |          0 |
|  3 |      1 |      3 | 南部の豊和のための回答 | 2026-12-08 |          0 |
|  4 |      2 |      1 | 有坂の南部のための回答 | 2026-12-08 |          0 |
|  5 |      2 |      2 | 有坂の有坂のための回答 | 2026-12-08 |          0 |
|  6 |      2 |      3 | 有坂の豊和のための回答 | 2026-12-08 |          0 |
|  7 |      3 |      1 | 豊和の南部のための回答 | 2026-12-08 |          0 |
|  8 |      3 |      2 | 豊和の有坂のための回答 | 2026-12-08 |          0 |
|  9 |      3 |      3 | 豊和の豊和のための回答 | 2026-12-08 |          0 |
+----+--------+--------+------------------------+------------+------------+
9 rows in set (0.000 sec)

MariaDB [faq_db]>
*/