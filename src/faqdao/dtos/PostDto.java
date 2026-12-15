package faqdao.dtos;

import java.sql.Date;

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
