package io.github.jqdi.easylogin.core.apple.idtoken.request;

import io.github.jqdi.easylogin.core.apple.model.AppleUserInfo;

/**
 * Apple ID Token请求
 * 
 * @author JQ棣
 */
public interface IAppleIdTokenRequest {
	/**
	 * 校验idToken并获取用户信息
	 * 
	 * @param idToken
	 *            ID令牌（JWT）
	 * @return 用户信息
	 */
	AppleUserInfo getUserInfoByIdToken(String idToken);
}
