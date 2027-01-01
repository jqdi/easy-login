package io.github.jqdi.easylogin.core.google.authorization.request;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;

import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.google.authorization.model.GoogleToken;
import io.github.jqdi.easylogin.core.google.idtoken.request.GoogleSdkIdTokenRequest;
import io.github.jqdi.easylogin.core.google.idtoken.request.IGoogleIdTokenRequest;
import io.github.jqdi.easylogin.core.google.model.GoogleUserInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * Google授权码官方SDK实现（google-api-client）
 * 
 * @author JQ棣
 */
@Slf4j
public class GoogleSdkAuthorizationRequest implements IGoogleAuthorizationRequest {
	/**
	 * 授权范围
	 */
	public static final List<String> SCOPES = Collections
			.unmodifiableList(Arrays.asList("openid", "email", "profile"));

	private final GoogleAuthorizationCodeFlow authorizationCodeFlow;
	private final IGoogleIdTokenRequest idTokenRequest;

	public GoogleSdkAuthorizationRequest(String clientId, String clientSecret) {
		HttpTransport httpTransport = new NetHttpTransport();
		JsonFactory jsonFactory = GsonFactory.getDefaultInstance();
		authorizationCodeFlow = new GoogleAuthorizationCodeFlow.Builder(httpTransport, jsonFactory, clientId,
				StringUtils.defaultString(clientSecret), SCOPES).build();
		idTokenRequest = new GoogleSdkIdTokenRequest(clientId);
	}

	/**
	 * <pre>
	 * 官网：https://developers.google.com/identity/protocols/oauth2/web-server#exchange-authorization-code
	 * </pre>
	 */
	@Override
	public GoogleToken getToken(String code, String redirectUri) {
		try {
			GoogleTokenResponse tokenResponse = authorizationCodeFlow.newTokenRequest(code).setRedirectUri(redirectUri)
					.execute();
			log.debug("GoogleTokenResponse:{}", tokenResponse);

			GoogleToken googleToken = new GoogleToken();
			googleToken.setAccessToken(tokenResponse.getAccessToken());
			Long expiresInSeconds = tokenResponse.getExpiresInSeconds();
			googleToken.setExpiresIn(expiresInSeconds == null ? null : expiresInSeconds.intValue());
			googleToken.setRefreshToken(tokenResponse.getRefreshToken());
			googleToken.setScope(tokenResponse.getScope());
			googleToken.setTokenType(tokenResponse.getTokenType());
			googleToken.setIdToken(tokenResponse.getIdToken());
			if (StringUtils.isBlank(googleToken.getAccessToken())) {
				throw new LoginException("获取Google accessToken失败");
			}
			return googleToken;
		} catch (LoginException e) {
			throw e;
		} catch (TokenResponseException e) {
			log.error("getToken error", e);
			String errorDescription = e.getDetails() == null ? null : e.getDetails().getErrorDescription();
			throw new LoginException(StringUtils.defaultIfBlank(errorDescription, e.getMessage()));
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}

	@Override
	public GoogleUserInfo getUserInfoByIdToken(String idToken) {
		return idTokenRequest.getUserInfoByIdToken(idToken);
	}
}
