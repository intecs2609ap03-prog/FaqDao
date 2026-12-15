package faqdao.dtos;

import java.sql.Date;

public record UserDto(int id, String name, Date createDate, String passwordHash, String mail) {
	@Override
	public String toString() {
		return "id=" + id + " name=" + name + " createDate=" + createDate + " passwordHash=" + passwordHash + " mail=" + mail;
	}
}
