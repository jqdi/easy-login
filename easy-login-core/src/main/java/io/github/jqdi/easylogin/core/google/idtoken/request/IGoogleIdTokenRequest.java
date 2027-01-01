package io.github.jqdi.easylogin.core.google.idtoken.request;

import io.github.jqdi.easylogin.core.google.model.GoogleUserInfo;

/**
 * Google ID Token请求
 * 
 * @author JQ棣
 */
public interface IGoogleIdTokenRequest {
	/**
	 * 校验idToken并获取用户信息
	 * 
	 * @param idToken
	 *            ID令牌（JWT）
	 * @return 用户信息
	 */
	GoogleUserInfo getUserInfoByIdToken(String idToken);
}
