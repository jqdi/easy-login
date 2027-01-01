package io.github.jqdi.easylogin.core.weibo.accesstoken.request;

import io.github.jqdi.easylogin.core.weibo.model.WeiboUserInfo;

/**
 * 微博accessToken请求（客户端SDK/implicit模式直接获取的access_token）
 *
 * @author JQ棣
 */
public interface IWeiboAccessTokenRequest {
	/**
	 * 根据accessToken校验并获取用户信息
	 *
	 * @param accessToken
	 *            微博访问令牌
	 * @return 用户信息
	 */
	WeiboUserInfo getUserInfoByAccessToken(String accessToken);
}
