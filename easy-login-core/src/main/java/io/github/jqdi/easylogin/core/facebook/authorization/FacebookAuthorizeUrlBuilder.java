package io.github.jqdi.easylogin.core.facebook.authorization;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import org.apache.commons.lang3.StringUtils;

import io.github.jqdi.easylogin.core.exception.LoginException;

/**
 * Facebook授权登录授权地址构建（网站应用/服务端授权码模式）
 * 
 * @author JQ棣
 */
public class FacebookAuthorizeUrlBuilder {
	private static final String AUTHORIZE_URL = "https://www.facebook.com/v27.0/dialog/oauth";
	private static final String SCOPE = "email,public_profile";

	private final String appId;
	private final String redirectUri;

	public FacebookAuthorizeUrlBuilder(String appId, String redirectUri) {
		if (StringUtils.isBlank(appId) || StringUtils.isBlank(redirectUri)) {
			throw new LoginException("缺失参数");
		}
		this.appId = appId;
		this.redirectUri = redirectUri;
	}

	/**
	 * <pre>
	 * 生成Facebook授权地址，前端跳转该地址完成授权
	 * 官网：https://developers.facebook.com/documentation/facebook-login/guides/advanced/manual-flow
	 * </pre>
	 *
	 * @param state
	 *            自定义参数，可选，用于防止CSRF
	 * @return 授权地址
	 */
	public String buildAuthorizeUrl(String state) {
		return AUTHORIZE_URL + "?client_id=" + encode(appId) +
				"&redirect_uri=" + encode(redirectUri) + "&response_type=code" + "&scope=" +
				encode(SCOPE) + "&state=" + encode(StringUtils.defaultString(state));
	}

	private String encode(String value) {
		try {
			return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
		} catch (UnsupportedEncodingException e) {
			throw new LoginException(e.getMessage());
		}
	}
}
