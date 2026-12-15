package faqdao.util;

import java.lang.RuntimeException;

public class FaqDaoException extends RuntimeException {
	public FaqDaoException(String msg) {
		super(msg);
	}
	
	@Override
	public String toString() {
		var className = this.getClass().getName();
		return className + ":" + super.toString();
	}
}
