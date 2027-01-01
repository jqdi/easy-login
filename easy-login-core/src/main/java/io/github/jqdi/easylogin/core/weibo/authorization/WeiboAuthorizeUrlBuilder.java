package io.github.jqdi.easylogin.core.weibo.authorization;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import org.apache.commons.lang3.StringUtils;

import io.github.jqdi.easylogin.core.exception.LoginException;

/**
 * 微博授权登录授权地址构建（网站应用/服务端授权码模式）
 *
 * @author JQ棣
 */
public class WeiboAuthorizeUrlBuilder {
	private static final String AUTHORIZE_URL = "https://api.weibo.com/oauth2/authorize";

	private final String appKey;
	private final String redirectUri;

	public WeiboAuthorizeUrlBuilder(String appKey, String redirectUri) {
		if (StringUtils.isBlank(appKey) || StringUtils.isBlank(redirectUri)) {
			throw new LoginException("缺失参数");
		}
		this.appKey = appKey;
		this.redirectUri = redirectUri;
	}

	/**
	 * <pre>
	 * 生成微博授权地址，前端跳转该地址完成授权
	 * 官网：https://open.weibo.com/wiki/Oauth2/authorize
	 * </pre>
	 *
	 * @param state
	 *            自定义参数，可选，用于防止CSRF
	 * @return 授权地址
	 */
	public String buildAuthorizeUrl(String state) {
		return AUTHORIZE_URL + "?client_id=" + encode(appKey) + "&redirect_uri=" + encode(redirectUri)
				+ "&response_type=code" + "&state=" + encode(StringUtils.defaultString(state));
	}

	private String encode(String value) {
		try {
			return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
		} catch (UnsupportedEncodingException e) {
			throw new LoginException(e.getMessage());
		}
	}
}
