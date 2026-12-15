package faqdao.dtos;

/**
 * DBのコネクションオブジェクトを作成するのに必要最低限の情報を含んだデーターオブジェクト
 * @param Url DBへのurl
 * @param UserName DBへログインするユーザー名
 * @param Password DBへログインするユーザのパスワード
 */
public record DbConfig(String Url, String UserName, String Password) {}