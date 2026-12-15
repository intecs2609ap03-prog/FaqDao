package faqdao.dtos;

import java.sql.Date;

/**
 * 質問テーブルの情報を取得するときに使用するDTO
 * @param id 対象のレコードのid
 * @param userId 質問したユーザのid
 * @param userName 質問したユーザの名前
 * @param title 質問のタイトル
 * @param content 質問内容
 * @param createDate 作成日時
 */
public record PostDto(int id, int userId, String userName, String title, String content, Date createDate) {
	@Override
	public String toString() {
		return "id=" + id + 
			   " userId=" + userId + 
			   " userName=" + userName + 
			   " title=" + title + 
			   " content=" + content +
			   " createDate=" + createDate;
	}
}
