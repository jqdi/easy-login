package io.github.jqdi.easylogin.core.apple.authorization;

import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import io.github.jqdi.easylogin.core.exception.LoginException;

/**
 * Apple授权登录授权地址构建（网站应用/服务端授权码模式）
 * 
 * @author JQ棣
 */
public class AppleAuthorizeUrlBuilder {
	private static final String AUTHORIZE_URL = "https://appleid.apple.com/auth/authorize";
	private static final String SCOPE = "name email";
	private static final String RESPONSE_MODE = "form_post";

	private final String clientId;
	private final String redirectUri;

	public AppleAuthorizeUrlBuilder(String clientId, String redirectUri) {
		if (StringUtils.isBlank(clientId) || StringUtils.isBlank(redirectUri)) {
			throw new LoginException("缺失参数");
		}
		this.clientId = clientId;
		this.redirectUri = redirectUri;
	}

	/**
	 * <pre>
	 * 生成Apple授权地址，前端跳转该地址完成授权
	 * 官网：https://developer.apple.com/documentation/signinwithapplerestapi/request-an-authorization-to-the-sign-in-with-apple-server.
	 * </pre>
	 *
	 * @param state
	 *            自定义参数，可选，用于防止CSRF
	 * @return 授权地址
	 */
	public String buildAuthorizeUrl(String state) {
		return AUTHORIZE_URL + "?client_id=" + encode(clientId) +
                "&redirect_uri=" + encode(redirectUri) + "&response_type=code" + "&scope=" +
                encode(SCOPE) + "&response_mode=" + RESPONSE_MODE + "&state=" +
                encode(StringUtils.defaultString(state));
	}

	private String encode(String value) {
		try {
			return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
		} catch (UnsupportedEncodingException e) {
			throw new LoginException(e.getMessage());
		}
	}
}
