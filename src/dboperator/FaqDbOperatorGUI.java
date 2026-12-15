package dboperator;

import easybuttons.EasyButtons;
import java.sql.SQLException;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class FaqDbOperatorGUI {
	// これら定数は本来環境変数に保存すべき部分
	// 接続文字列の?allowMultiQueries=trueはjdbcはマルチクエリを許可するというオプション。
	private static final String DB_CONN_STR = "jdbc:mysql://localhost:3306/?allowMultiQueries=true";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "pass";

	public static void main(String[] args) {
		var easyButtons = new EasyButtons(); 
		easyButtons.addButton("現在のDBを削除", FaqDbOperatorGUI::現在のDBを削除);
		easyButtons.addButton("現在のDBを削除して空のDBを作成", FaqDbOperatorGUI::現在のDBを削除して空のDBを作成);
		easyButtons.addButton("現在のDBを削除して空テーブルまで作成", FaqDbOperatorGUI::現在のDBを削除して空テーブルまで作成);
		easyButtons.addButton("現在のDBを削除してダミーデータまで作成", FaqDbOperatorGUI::現在のDBを削除してダミーデータまで作成);
		easyButtons.addButton("全テーブルの内容を取得", FaqDbOperatorGUI::全テーブルの内容を取得);
		easyButtons.show();
	}
	
	private static String 現在のDBを削除(String arg) { 
		var query = """
			DROP DATABASE IF EXISTS faq_database;
		""";
			
		try(var conn = DriverManager.getConnection(DB_CONN_STR, DB_USER, DB_PASSWORD);
			var stmt = conn.createStatement()) {
			stmt.execute(query);
		}catch(SQLException e) {
			return "現在のDBを削除にてエラー発生\n" + e.toString();
		}
		
		return "現在のDBを削除完了"; 
	}
	
	private static String 現在のDBを削除して空のDBを作成(String arg) { 
		var query = """
			DROP DATABASE IF EXISTS faq_db;
			CREATE DATABASE IF NOT EXISTS faq_db;
			USE faq_db;
		""";
				
		try(var conn = DriverManager.getConnection(DB_CONN_STR, DB_USER, DB_PASSWORD);
			var stmt = conn.createStatement()) {
			stmt.execute(query);
		}catch(SQLException e) {
			return "現在のDBを削除にてエラー発生\n" + e.toString();
		}
			
		return "現在のDBを削除して空のDBを作成完了";
	}
	
	private static String 現在のDBを削除して空テーブルまで作成(String arg) { 
		var query = """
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
		""";
					
		try(var conn = DriverManager.getConnection(DB_CONN_STR, DB_USER, DB_PASSWORD);
			var stmt = conn.createStatement()) {
			stmt.execute(query);
		}catch(SQLException e) {
			return "現在のDBを削除して空テーブルまで作成にてエラー発生\n" + e.toString();
		}
				
		return "現在のDBを削除して空テーブルまで作成完了";
	}
	
	private static String 現在のDBを削除してダミーデータまで作成(String arg) { 
		var query = """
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
			
			INSERT INTO posts (userId, title, content) VALUES (1, '南部の質問', '南部のコンテンツ');
			INSERT INTO posts (userId, title, content) VALUES (2, '有坂の質問', '有坂のコンテンツ');
			INSERT INTO posts (userId, title, content) VALUES (3, '豊和の質問', '豊和のコンテンツ');
			
			INSERT INTO answers (userId, postId, content) VALUES (1, 1, '南部の南部のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (1, 2, '南部の有坂のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (1, 3, '南部の豊和のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (2, 1, '有坂の南部のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (2, 2, '有坂の有坂のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (2, 3, '有坂の豊和のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (3, 1, '豊和の南部のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (3, 2, '豊和の有坂のための回答');
			INSERT INTO answers (userId, postId, content) VALUES (3, 3, '豊和の豊和のための回答');
		""";
					
		try(var conn = DriverManager.getConnection(DB_CONN_STR, DB_USER, DB_PASSWORD);
			var stmt = conn.createStatement()) {
			stmt.execute(query);
		}catch(SQLException e) {
			return "現在のDBを削除してダミーデータまで作成にてエラー発生\n" + e.toString();
		}
				
		return "現在のDBを削除してダミーデータまで作成完了"; 
	}
	
	private static String 全テーブルの内容を取得(String arg) {
		var sb = new StringBuilder();

		try (var conn = DriverManager.getConnection(DB_CONN_STR, DB_USER, DB_PASSWORD);
			 var stmt = conn.createStatement()) {

			sb.append("=== users ===\n");
			appendUsers(stmt, sb);

			sb.append("\n=== posts ===\n");
			appendPosts(stmt, sb);

			sb.append("\n=== answers ===\n");
			appendAnswers(stmt, sb);

		} catch (SQLException e) {
			return "全テーブルの内容を取得にてエラー発生\n" + e.toString();
		}

		return sb.toString();
	}

	private static void appendUsers(Statement stmt, StringBuilder sb) throws SQLException {
		var sql = "SELECT id, name, createDate, passwordHash, mail, deleteFlag FROM faq_db.users ORDER BY id";
		try (ResultSet rs = stmt.executeQuery(sql)) {
			boolean hasRow = false;
			while (rs.next()) {
				hasRow = true;
				sb.append("id=").append(rs.getInt("id"))
				  .append(", name=").append(rs.getString("name"))
				  .append(", createDate=").append(rs.getDate("createDate"))
				  .append(", passwordHash=").append(rs.getString("passwordHash"))
				  .append(", mail=").append(rs.getString("mail"))
				  .append(", deleteFlag=").append(rs.getInt("deleteFlag"))
				  .append("\n");
			}
			if (!hasRow) {
				sb.append("(データなし)\n");
			}
		}
	}

	private static void appendPosts(Statement stmt, StringBuilder sb) throws SQLException {
		var sql = "SELECT id, userId, title, content, createDate, deleteFlag FROM faq_db.posts ORDER BY id";
		try (ResultSet rs = stmt.executeQuery(sql)) {
			boolean hasRow = false;
			while (rs.next()) {
				hasRow = true;
				sb.append("id=").append(rs.getInt("id"))
				  .append(", userId=").append(rs.getInt("userId"))
				  .append(", title=").append(rs.getString("title"))
				  .append(", content=").append(rs.getString("content"))
				  .append(", createDate=").append(rs.getDate("createDate"))
				  .append(", deleteFlag=").append(rs.getInt("deleteFlag"))
				  .append("\n");
			}
			if (!hasRow) {
				sb.append("(データなし)\n");
			}
		}
	}

	private static void appendAnswers(Statement stmt, StringBuilder sb) throws SQLException {
		var sql = "SELECT id, userId, postId, content, createDate, deleteFlag FROM faq_db.answers ORDER BY id";
		try (ResultSet rs = stmt.executeQuery(sql)) {
			boolean hasRow = false;
			while (rs.next()) {
				hasRow = true;
				sb.append("id=").append(rs.getInt("id"))
				  .append(", userId=").append(rs.getInt("userId"))
				  .append(", postId=").append(rs.getInt("postId"))
				  .append(", content=").append(rs.getString("content"))
				  .append(", createDate=").append(rs.getDate("createDate"))
				  .append(", deleteFlag=").append(rs.getInt("deleteFlag"))
				  .append("\n");
			}
			if (!hasRow) {
				sb.append("(データなし)\n");
			}
		}
	}
}
