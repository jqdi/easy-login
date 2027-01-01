package io.github.jqdi.easylogin.core.google.authorization.model;

import lombok.Data;

/**
 * Google令牌
 * 
 * @author JQ棣
 */
@Data
public class GoogleToken {
	/**
	 * 访问令牌
	 */
	private String accessToken;
	/**
	 * 令牌有效期，单位为秒
	 */
	private Integer expiresIn;
	/**
	 * 刷新令牌（首次授权且scope包含offline时返回）
	 */
	private String refreshToken;
	/**
	 * 授权范围
	 */
	private String scope;
	/**
	 * 令牌类型
	 */
	private String tokenType;
	/**
	 * ID令牌（JWT，scope包含openid时返回）
	 */
	private String idToken;
}
