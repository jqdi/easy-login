package io.github.jqdi.easylogin.core.apple.authorization.request.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/**
 * Apple令牌响应
 * 
 * @author JQ棣
 */
@Data
public class AppleTokenResp {
	/**
	 * 访问令牌
	 */
	@JsonProperty("access_token")
	private String accessToken;
	/**
	 * 令牌类型
	 */
	@JsonProperty("token_type")
	private String tokenType;
	/**
	 * 令牌有效期，单位为秒
	 */
	@JsonProperty("expires_in")
	private Integer expiresIn;
	/**
	 * 刷新令牌
	 */
	@JsonProperty("refresh_token")
	private String refreshToken;
	/**
	 * ID令牌（JWT）
	 */
	@JsonProperty("id_token")
	private String idToken;
	/**
	 * 错误信息
	 */
	@JsonProperty("error")
	private String error;
}
