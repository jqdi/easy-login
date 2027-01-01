package io.github.jqdi.easylogin.spring.boot.starter.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@ConfigurationProperties(prefix = "easylogin.weixin-mp")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WeixinMpProperties {
	/**
	 * 公众号/APP/网站应用的appid
	 */
	String appid;
	/**
	 * 公众号/APP/网站应用的Secret
	 */
	String secret;
	/**
	 * 网站应用的redirectUri（仅网站应用需填）
	 */
	String redirectUri;
}

