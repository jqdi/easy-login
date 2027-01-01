package io.github.jqdi.easylogin.core.weibo.authorization.request;

import io.github.jqdi.easylogin.core.weibo.authorization.model.WeiboToken;
import io.github.jqdi.easylogin.core.weibo.model.WeiboUserInfo;

/**
 * 微博授权码请求
 *
 * @author JQ棣
 */
public interface IWeiboAuthorizationRequest {
	/**
	 * 授权码换取令牌
	 *
	 * @param code
	 *            授权码
	 * @return 令牌（含accessToken与uid）
	 */
	WeiboToken getToken(String code);

	/**
	 * 根据访问令牌获取用户信息
	 *
	 * @param accessToken
	 *            访问令牌
	 * @param uid
	 *            微博用户uid
	 * @return 用户信息
	 */
	WeiboUserInfo getUserInfo(String accessToken, String uid);
}
