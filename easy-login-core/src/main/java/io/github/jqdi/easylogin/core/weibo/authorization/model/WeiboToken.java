package io.github.jqdi.easylogin.core.weibo.authorization.model;

import lombok.Data;

/**
 * 微博令牌
 *
 * @author JQ棣
 */
@Data
public class WeiboToken {
	/**
	 * 访问令牌
	 */
	private String accessToken;
	/**
	 * 微博用户uid（微博换取令牌时随access_token一并返回）
	 */
	private String uid;
	/**
	 * 令牌有效期，单位为秒
	 */
	private Integer expiresIn;
}
