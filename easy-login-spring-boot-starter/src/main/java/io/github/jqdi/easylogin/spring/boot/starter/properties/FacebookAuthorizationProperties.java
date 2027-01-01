package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.facebook-authorization")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FacebookAuthorizationProperties {
	/**
	 * Facebook 应用ID（App ID）
	 */
	String appId;
	/**
	 * Facebook 应用密钥（App Secret）
	 */
	String appSecret;
	/**
	 * Facebook 授权回调地址
	 */
	String redirectUri;
}
