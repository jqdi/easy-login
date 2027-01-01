package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.apple-id-token")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppleIdTokenProperties {
	/**
	 * Apple 服务ID（client_id，用于校验 idToken 的 aud）
	 */
	String clientId;
}
