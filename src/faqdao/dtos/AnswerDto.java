package faqdao.dtos;

import java.sql.Date;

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
