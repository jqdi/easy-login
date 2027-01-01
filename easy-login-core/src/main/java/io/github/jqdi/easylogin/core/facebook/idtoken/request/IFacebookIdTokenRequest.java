package io.github.jqdi.easylogin.core.facebook.idtoken.request;

import io.github.jqdi.easylogin.core.facebook.model.FacebookUserInfo;

/**
 * Facebook ID Token请求
 * 
 * @author JQ棣
 */
public interface IFacebookIdTokenRequest {
	/**
	 * 校验idToken并获取用户信息
	 * 
	 * @param idToken
	 *            ID令牌（JWT）
	 * @return 用户信息
	 */
	FacebookUserInfo getUserInfoByIdToken(String idToken);
}
