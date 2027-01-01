package io.github.jqdi.easylogin.core.apple.authorization.model;

import lombok.Data;

/**
 * Apple令牌
 * 
 * @author JQ棣
 */
@Data
public class AppleToken {
	/**
	 * 访问令牌
	 */
	private String accessToken;
	/**
	 * 令牌有效期，单位为秒
	 */
	private Integer expiresIn;
	/**
	 * 刷新令牌
	 */
	private String refreshToken;
	/**
	 * 令牌类型
	 */
	private String tokenType;
	/**
	 * ID令牌（JWT）
	 */
	private String idToken;
}
