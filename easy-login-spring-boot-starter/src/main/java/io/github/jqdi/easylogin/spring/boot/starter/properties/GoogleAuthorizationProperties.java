package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.google-authorization")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoogleAuthorizationProperties {
	/**
	 * Google OAuth 2.0 客户端ID
	 */
	String clientId;
	/**
	 * Google OAuth 2.0 客户端密钥
	 */
	String clientSecret;
	/**
	 * Google 授权回调地址
	 */
	String redirectUri;
}
