package io.github.jqdi.easylogin.core.google.authorization;

import org.apache.commons.lang3.StringUtils;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;

import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.google.authorization.request.GoogleSdkAuthorizationRequest;

/**
 * Google授权登录授权地址构建（网站应用/服务端授权码模式）
 * 
 * @author JQ棣
 */
public class GoogleAuthorizeUrlBuilder {
	private final GoogleAuthorizationCodeFlow authorizationCodeFlow;
	private final String redirectUri;

	public GoogleAuthorizeUrlBuilder(String clientId, String clientSecret, String redirectUri) {
		if (StringUtils.isBlank(clientId) || StringUtils.isBlank(redirectUri)) {
			throw new LoginException("缺失参数");
		}
		HttpTransport httpTransport = new NetHttpTransport();
		JsonFactory jsonFactory = GsonFactory.getDefaultInstance();
		this.authorizationCodeFlow = new GoogleAuthorizationCodeFlow.Builder(httpTransport, jsonFactory, clientId,
				StringUtils.defaultString(clientSecret), GoogleSdkAuthorizationRequest.SCOPES).build();
		this.redirectUri = redirectUri;
	}

	/**
	 * <pre>
	 * 生成Google授权地址，前端跳转该地址完成授权
	 * 官网：https://developers.google.com/identity/protocols/oauth2/web-server#createurlauthorization
	 * </pre>
	 * 
	 * @param state
	 *            自定义参数，可选，用于防止CSRF
	 * @return 授权地址
	 */
	public String buildAuthorizeUrl(String state) {
		return authorizationCodeFlow.newAuthorizationUrl().setRedirectUri(redirectUri)
				.setState(StringUtils.defaultString(state)).build();
	}
}
