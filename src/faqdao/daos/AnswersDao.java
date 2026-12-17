package faqdao.daos;

import faqdao.dtos.DbConfig;
import faqdao.dtos.AnswerDto;
import java.sql.DriverManager;
import java.sql.SQLException;
import faqdao.util.FaqDaoException;
import java.util.List;
import java.util.ArrayList;

/**
 * Answersテーブル用のDAO
 */
public class AnswersDao {
	private DbConfig _dbConfig;
	
	/**
	 * コンストラクタ
	 * @param dbConfig DBのURLやUserやパスワードを含んだデータオブジェクト
	 */
	public AnswersDao(DbConfig dbConfig) {
		_dbConfig = dbConfig;
	}
	
	/**
	 * レコード作成メソッド
	 * @param userId 回答したユーザーのid
	 * @param postId 回答した質問のid
	 * @param content 回答内容
	 */
	public void create(int userId, int postId, String content) {
		var query = """
			INSERT INTO answers(userId, postId, content) VALUES (?, ?, ?);
		""";
		
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
		
		try(var conn = DriverManager.getConnection(url, userName, password);
			var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, userId);
			stmt.setInt(2, postId);
			stmt.setString(3, content);
			stmt.execute();
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
	}
	
	/**
	 * 回答の一覧を取得するためのメソッド
	 * @param limit 何個のレコードを取得するか
	 * @param offset 何番目以降のレコードを取得するか
	 * @return 回答情報を含んだDto
	 */
	public List<AnswerDto> read(int limit, int offset) {
		var query = """
			SELECT 
				answers.id AS id,
				answers.userId AS userId,
				users.name AS userName,
				answers.postId AS postId,
				posts.title AS postTitle,
				answers.content AS content,
				answers.createDate AS createDate
			FROM answers
			INNER JOIN users ON answers.userId = users.id
			INNER JOIN posts ON answers.postId = posts.id
			WHERE answers.deleteFlag = 0
			LIMIT ? OFFSET ?;
		""";
			
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
		
		var result = new ArrayList<AnswerDto>();
		var answerDtoTmp = (AnswerDto)null;
		try(var conn = DriverManager.getConnection(url, userName, password);
			var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, limit);
			stmt.setInt(2, offset);
			try(var resultSet = stmt.executeQuery()) {
				while(resultSet.next()) {
					answerDtoTmp = new AnswerDto(
						resultSet.getInt("id"),
						resultSet.getInt("userId"),
						resultSet.getString("userName"),
						resultSet.getInt("postId"),
						resultSet.getString("postTitle"),
						resultSet.getString("content"),
						resultSet.getDate("createDate")
					);
					
					result.add(answerDtoTmp);
				}
			}
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
		
		return result;
	}
	
	/**
	 * 回答を更新するためのメソッド
	 * @param id 対象のレコードid
	 * @param userId 更新後のuserId
	 * @param postId 更新後のpostId
	 * @param content 更新後の回答内容
	 * @exception faqdao.util.FaqDaoException 存在しないidが指定された際投げられる
	 */
	public void update(int id, int userId, int postId, String content) {
		var query = """
			UPDATE answers SET userId = ?, postId = ?, content = ? 
			WHERE id = ?;
		""";
		
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
			
		var updateRow = 0;
		try(var conn = DriverManager.getConnection(url, userName, password);
			var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, userId);
			stmt.setInt(2, postId);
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
	 * idで指定した回答を論理削除するメソッド
	 * @param id 削除したいレコードのid
	 * @exception faqdao.util.FaqDaoException 存在しないidが指定された際投げられる
	 */
	public void delete(int id) {
		var query = """
			UPDATE answers SET deleteFlag = 1
			WHERE id = ?;
		""";
			
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
			
		var updateRow = 0;
		try(var conn = DriverManager.getConnection(url, userName, password);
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
