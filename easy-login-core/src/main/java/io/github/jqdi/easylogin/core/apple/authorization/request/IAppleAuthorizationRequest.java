package io.github.jqdi.easylogin.core.apple.authorization.request;

import io.github.jqdi.easylogin.core.apple.authorization.model.AppleToken;
import io.github.jqdi.easylogin.core.apple.model.AppleUserInfo;

/**
 * Apple授权码请求
 * 
 * @author JQ棣
 */
public interface IAppleAuthorizationRequest {
	/**
	 * 授权码换取令牌
	 * 
	 * @param code
	 *            授权码
	 * @param redirectUri
	 *            与授权时传入的redirect_uri保持一致
	 * @return 令牌
	 */
	AppleToken getToken(String code, String redirectUri);

	/**
	 * 校验idToken并获取用户信息
	 * 
	 * @param idToken
	 *            ID令牌（JWT）
	 * @return 用户信息
	 */
	AppleUserInfo getUserInfoByIdToken(String idToken);
}
