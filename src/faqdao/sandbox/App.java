package faqdao.sandbox;

import faqdao.daos.AnswersDao;
import faqdao.dtos.DbConfig;

public class App {

	public static void main(String[] args) {
		var url = "jdbc:mysql://localhost:3306/faq_db";
		var user = "root";
		var password = "pass";
		
		var dbConfig = new DbConfig(url, user, password);
		var answersDao = new AnswersDao(dbConfig);
		
		var list = answersDao.read(100, 0);
		for (var l : list) System.out.println(l);
	}

}
