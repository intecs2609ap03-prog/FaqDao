package faqdao.sandbox;

import faqdao.daos.UsersDao;
import faqdao.dtos.DbConfig;

public class App {

	public static void main(String[] args) {
		var url = "jdbc:mysql://localhost:3306/faq_db";
		var user = "root";
		var password = "pass";
		
		var dbConfig = new DbConfig(url, user, password);
		var usersDao = new UsersDao(dbConfig);
		
		var result = usersDao.getPasswordHashFromMail("BBB@gmail.com");
		System.out.println(result);
	}
}
