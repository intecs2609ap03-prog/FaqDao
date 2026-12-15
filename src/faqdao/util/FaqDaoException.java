package faqdao.util;

import java.lang.RuntimeException;

/**
 * 本DAOプロジェクト上から発生する例外
 */
public class FaqDaoException extends RuntimeException {
	/**
	 * コンストラクタ
	 * @param msg エラーメッセージ
	 */
	public FaqDaoException(String msg) {
		super(msg);
	}
	
	@Override
	public String toString() {
		var className = this.getClass().getName();
		return className + ":" + super.toString();
	}
}
