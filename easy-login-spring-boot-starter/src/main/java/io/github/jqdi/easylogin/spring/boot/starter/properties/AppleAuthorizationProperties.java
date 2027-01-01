package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.apple-authorization")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppleAuthorizationProperties {
	/**
	 * Apple 服务ID（client_id，网站应用为 Service ID 或 App ID）
	 */
	String clientId;
	/**
	 * Apple 开发者 Team ID
	 */
	String teamId;
	/**
	 * Apple 私钥 Key ID
	 */
	String keyId;
	/**
	 * Apple 私钥（.p8 文件内容，PKCS#8 格式，支持完整 PEM 或去掉头尾的 Base64）
	 */
	String privateKey;
	/**
	 * Apple 授权回调地址
	 */
	String redirectUri;
}
