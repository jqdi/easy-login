package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.weibo-access-token")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WeiboAccessTokenProperties {
	/**
	 * 微博应用App Key（App Key / Client ID），用于校验accessToken是否属于本应用
	 */
	String appKey;
}
