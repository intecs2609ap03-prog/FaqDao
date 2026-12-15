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
			INSERT INTO users(name, passwordHash, mail) VALUE (?, ?, ?);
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
	 */
	public void update(int id, String name, String passwordHash, String mail) {
		var query = """
			UPDATE posts SET name = ?, passwordHash = ?, mail = ?
			WHERE id = ?;
		""";
			
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
			
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			stmt.setString(1, name);
			stmt.setString(2, passwordHash);
			stmt.setString(3, mail);
			stmt.setInt(4, id);
			stmt.execute();
				
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
	}
	
	/**
	 * 指定したユーザー情報を論理削除するメソッド
	 * @param id 削除対象のレコードのid
	 */
	public void delete(int id) {
		var query = """
			UPDATE users SET deleteFlag = 1
			WHERE id = ?;
		""";
				
		var url = _dbConfig.Url();
		var userName = _dbConfig.UserName();
		var password = _dbConfig.Password();
				
		try (var conn = DriverManager.getConnection(url, userName, password);
			 var stmt = conn.prepareStatement(query)) {
			stmt.setInt(1, id);
			stmt.execute();
					
		}catch(SQLException sqlException) {
			var msg = sqlException.getMessage();
			var faqDaoException = new FaqDaoException(msg);
			throw faqDaoException;
		}
	}
}
