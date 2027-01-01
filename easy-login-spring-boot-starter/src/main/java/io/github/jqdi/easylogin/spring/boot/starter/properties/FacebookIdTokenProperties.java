package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.facebook-id-token")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FacebookIdTokenProperties {
	/**
	 * Facebook 应用ID（App ID，用于校验 idToken 的 aud）
	 */
	String appId;
}
