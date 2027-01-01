package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.weibo-authorization")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WeiboAuthorizationProperties {
	/**
	 * 微博应用App Key（App Key / Client ID）
	 */
	String appKey;
	/**
	 * 微博应用App Secret（App Secret / Client Secret）
	 */
	String appSecret;
	/**
	 * 微博授权回调地址
	 */
	String redirectUri;
}
