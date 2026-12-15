package io.github.jqdi.easylogin.core.repository;

/**
 * 密码存储
 * 
 * @author JQ棣
 */
public interface PasswordRepository<T> {
	/**
	 * 检查密码
	 * 
	 * @param userId
	 *            用户ID
	 * @param password
	 *            密码
	 * @return
	 */
	boolean checkPassword(T userId, String password);
}

