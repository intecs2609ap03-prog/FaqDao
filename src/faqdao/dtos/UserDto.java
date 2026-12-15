package faqdao.dtos;

import java.sql.Date;

/**
 * ユーザーテーブルの情報を取得するときに使用するDTO
 * @param id 対象のレコードのid
 * @param name ユーザー名
 * @param createDate 作成日時
 * @param passwordHash ハッシュ化済みパスワード
 * @param mail メールアドレス
 */
public record UserDto(int id, String name, Date createDate, String passwordHash, String mail) {
	@Override
	public String toString() {
		return "id=" + id + " name=" + name + " createDate=" + createDate + " passwordHash=" + passwordHash + " mail=" + mail;
	}
}
