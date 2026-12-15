package faqdao.dtos;

import java.sql.Date;

/**
 * 回答情報取得用のDTO
 * @param id レコードのid
 * @param userId 回答したユーザのid
 * @param userName 回答したユーザーの名前
 * @param postId 回答した質問のid
 * @param postTitle 回答した質問のタイトル
 * @param content 回答内容
 * @param createDate 作成日時
 */
public record AnswerDto(int id, int userId, String userName,int postId, String postTitle, String content, Date createDate) {
	@Override
	public String toString() {
		return "id=" + id + 
			   " userId=" + userId + 
			   " userName=" + userName + 
			   " postId=" + postId + 
			   " postTitle=" + postTitle +
			   " content=" + content +
			   " createDate" + createDate;
	}
}
