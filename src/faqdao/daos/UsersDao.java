package faqdao.daos;

import faqdao.dtos.DbConfig;
import java.sql.DriverManager;
import java.sql.SQLException;
import faqdao.util.FaqDaoException;
import faqdao.dtos.UserDto;
import java.util.List;
import java.util.ArrayList;

/**
 * Usersテーブル用のDAO
 */
public class UsersDao {
	private DbConfig _dbConfig;
	
	/**
	 * コンストラクタ
	 * @param dbConfig DBのURLやUserやパスワードを含んだデータオブジェクト
	 */
	public UsersDao(DbConfig dbConfig) {
		_dbConfig = dbConfig;
	}
	
	/**
	 * 新しいユーザーレコードを登録するためのメソッド
	 * @param name ユーザー名
	 * @param passwordHash Hash化済みのパスワード
	 * @param mail メールアドレス
	 */
	public void create(String name, String passwordHash, String mail) {
		var query = """
			INSERT INTO users(name, passwordHash, mail) VALUES (?, ?, ?);
		""";
		
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
		
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			
			stmt.setString(1, name);
			stmt.setString(2, passwordHash);
			stmt.setString(3, mail);
			
			var result = stmt.executeUpdate();
			assert result == 1;
			
		}catch (SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
	}
	
	/**
	 * 登録済みのユーザー情報を取得するためのメソッド
	 * @param limit 何件取得するか
	 * @param offset 何番目から取得するか
	 * @return ユーザー情報のDTOのList
	 */
	public List<UserDto> read(int limit, int offset) {
		var query = """
			SELECT * FROM users
			WHERE deleteFlag = 0
			LIMIT ? OFFSET ?;
		""";
		
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
		
		var result = new ArrayList<UserDto>();
		
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, limit);
			stmt.setInt(2, offset);
			try (var resultSet = stmt.executeQuery()) {
				var userDtoTmp = (UserDto)null;
				while(resultSet.next()) {
					userDtoTmp = new UserDto(
						resultSet.getInt("id"),
						resultSet.getString("name"),
						resultSet.getDate("createDate"),
						resultSet.getString("passwordHash"),
						resultSet.getString("mail")
					);
					
					result.add(userDtoTmp);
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
	 * ユーザー情報更新用メソッド
	 * @param id 更新したい対象のレコードのid
	 * @param name 更新後の名前
	 * @param passwordHash 更新後のハッシュ化済みパスワード
	 * @param mail 更新後のメールアドレス。
	 * @exception faqdao.util.FaqDaoException 存在しないidが指定された際投げられる
	 */
	public void update(int id, String name, String passwordHash, String mail) {
		var query = """
			UPDATE users SET name = ?, passwordHash = ?, mail = ?
			WHERE id = ?;
		""";
			
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
			
		var updateRow = 0;
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			stmt.setString(1, name);
			stmt.setString(2, passwordHash);
			stmt.setString(3, mail);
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
	 * 指定したユーザー情報を論理削除するメソッド
	 * @param id 削除対象のレコードのid
	 * @exception faqdao.util.FaqDaoException 存在しないidが指定された際投げられる
	 */
	public void delete(int id) {
		var query = """
			UPDATE users SET deleteFlag = 1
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
	
	/**
	 * メールアドレスからハッシュ化されたパスワードを取得するメソッド
	 * @param mail 検索するメールアドレス
	 * @return メールドレスに紐付くハッシュ値があるなら返し、ないならnullを返す。
	 */
	public String getPasswordHashFromMail(String mail) {
		var query = """
			SELECT passwordHash FROM users
			WHERE mail = ?;
		""";
		
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
		var result = (String)null;
		
		try(var conn = DriverManager.getConnection(url, userName, password);
			var stmt = conn.prepareStatement(query)) {
			stmt.setString(1, mail);
			try(var resultSet = stmt.executeQuery()) {
				var isExists = resultSet.next();
				if (isExists) result = resultSet.getString("passwordHash");
			}
		}catch(SQLException sqlException) {
			var message = "削除できるレコードが存在しません。";
			var faqDaoException = new FaqDaoException(message);
			throw faqDaoException;
		}
		
		return result;
	}
}
