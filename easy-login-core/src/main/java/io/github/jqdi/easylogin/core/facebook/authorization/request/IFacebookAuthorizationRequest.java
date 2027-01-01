package io.github.jqdi.easylogin.core.facebook.authorization.request;

import io.github.jqdi.easylogin.core.facebook.authorization.model.FacebookToken;
import io.github.jqdi.easylogin.core.facebook.model.FacebookUserInfo;

/**
 * Facebook授权码请求
 * 
 * @author JQ棣
 */
public interface IFacebookAuthorizationRequest {
	/**
	 * 授权码换取令牌
	 * 
	 * @param code
	 *            授权码
	 * @param redirectUri
	 *            与授权时传入的redirect_uri保持一致
	 * @return 令牌
	 */
	FacebookToken getToken(String code, String redirectUri);

	/**
	 * 根据访问令牌获取用户信息
	 * 
	 * @param accessToken
	 *            访问令牌
	 * @return 用户信息
	 */
	FacebookUserInfo getUserInfo(String accessToken);
}
