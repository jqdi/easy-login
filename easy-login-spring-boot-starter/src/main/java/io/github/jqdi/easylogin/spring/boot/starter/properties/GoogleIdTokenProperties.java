package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.google-id-token")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoogleIdTokenProperties {
	/**
	 * Google OAuth 2.0 客户端ID
	 */
	String clientId;
}
