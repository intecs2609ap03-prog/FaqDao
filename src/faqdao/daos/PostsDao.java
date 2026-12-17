package faqdao.daos;

import faqdao.dtos.DbConfig;
import faqdao.dtos.PostDto;
import java.sql.DriverManager;
import java.sql.SQLException;
import faqdao.util.FaqDaoException;
import java.util.List;
import java.util.ArrayList;

/**
 * Postsテーブル用のDAO
 */
public class PostsDao {
	private DbConfig _dbConfig;
	
	/**
	 * コンストラクタ
	 * @param dbConfig DBのURLやUserやパスワードを含んだデータオブジェクト
	 */
	public PostsDao(DbConfig dbConfig) {
		_dbConfig = dbConfig;
	}
	
	/**
	 * あたらしいpostsテーブルのレコードを作成するためのメソッド
	 * @param userId 質問したユーザーのid
	 * @param title 質問のタイトル
	 * @param content 質問の内容
	 */
	public void create(int userId, String title, String content) {
		var query = """
			INSERT INTO posts(userId, title, content) VALUES (?, ?, ?);
		""";
		
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
		
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			
			stmt.setInt(1, userId);
			stmt.setString(2, title);
			stmt.setString(3, content);
			stmt.execute();
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
	}
	
	/**
	 * 登録されている質問を取得するためのメソッド
	 * @param limit 取得する件数
	 * @param offset 何番目から取得するか
	 * @return 質問情報を来るんだDTOのList
	 */
	public List<PostDto> read(int limit, int offset) {
		var query = """
			SELECT
				posts.id AS id,
				posts.userId AS userId,
				users.name AS userName,
				posts.title AS title,
				posts.content AS content,
				posts.createDate AS createDate
			FROM posts
			INNER JOIN users ON posts.userId = users.id 
			WHERE posts.deleteFlag = 0
			LIMIT ? OFFSET ?;
		""";
		
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
		
		var result = new ArrayList<PostDto>();
		
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, limit);
			stmt.setInt(2, offset);
			try (var resultSet = stmt.executeQuery()) {
				var postDtoTmp = (PostDto)null;
				while(resultSet.next()) {
					postDtoTmp = new PostDto(
						resultSet.getInt("id"),
						resultSet.getInt("userId"),
						resultSet.getString("userName"),
						resultSet.getString("title"),
						resultSet.getString("content"),
						resultSet.getDate("createDate")
					);
					
					result.add(postDtoTmp);
				}
			}
			return result;
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
	}
	
	/**
	 * 質問を更新するためのメソッド
	 * @param id 更新対象の質問のid
	 * @param userId 更新後の質問ユーザーid
	 * @param title 更新後のタイトル
	 * @param content 更新後の質問内容
	 * @exception faqdao.util.FaqDaoException 存在しないidが指定された際投げられる
	 */
	public void update(int id, int userId, String title, String content) {
		var query = """
			UPDATE posts SET userId = ?, title = ?, content = ?
			WHERE id = ?;
		""";
				
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
			
		var updateRow = 0;
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, userId);
			stmt.setString(2, title);
			stmt.setString(3, content);
			stmt.setInt(4, id);
			updateRow = stmt.executeUpdate();
					
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
		
		if(updateRow <= 0) {
			var message = "更新できるレコードが存在しません。";
			var faqDaoException = new FaqDaoException(message);
			throw faqDaoException;
		}
	}
	
	/**
	 * 登録された質問を論理削除するためのメソッド
	 * @param id 削除したい対象レコードのid
	 * @exception faqdao.util.FaqDaoException 存在しないidが指定された際投げられる
	 */
	public void delete(int id) {
		var query = """
			UPDATE posts SET deleteFlag = 1 
			WHERE id = ?;
		""";
				
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
				
		var updateRow = 0;
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, id);
			updateRow = stmt.executeUpdate();
					
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
		
		if(updateRow <= 0) {
			var message = "削除できるレコードが存在しません。";
			var faqDaoException = new FaqDaoException(message);
			throw faqDaoException;
		}
	}
}
