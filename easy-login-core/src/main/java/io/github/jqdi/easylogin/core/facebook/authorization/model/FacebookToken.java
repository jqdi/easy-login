package io.github.jqdi.easylogin.core.facebook.authorization.model;

import lombok.Data;

/**
 * Facebook令牌
 * 
 * @author JQ棣
 */
@Data
public class FacebookToken {
	/**
	 * 访问令牌
	 */
	private String accessToken;
	/**
	 * 令牌类型
	 */
	private String tokenType;
	/**
	 * 令牌有效期，单位为秒
	 */
	private Integer expiresIn;
	/**
	 * ID令牌（JWT，仅OIDC授权码流程返回）
	 */
	private String idToken;
}
