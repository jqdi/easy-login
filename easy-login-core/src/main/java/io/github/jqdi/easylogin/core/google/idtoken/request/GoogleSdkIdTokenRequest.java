package io.github.jqdi.easylogin.core.google.idtoken.request;

import java.util.Collections;

import org.apache.commons.lang3.StringUtils;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;

import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.google.model.GoogleUserInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * Google ID Token官方SDK实现（google-api-client）
 * 
 * @author JQ棣
 */
@Slf4j
public class GoogleSdkIdTokenRequest implements IGoogleIdTokenRequest {
	private final GoogleIdTokenVerifier idTokenVerifier;

	public GoogleSdkIdTokenRequest(String clientId) {
		HttpTransport httpTransport = new NetHttpTransport();
		JsonFactory jsonFactory = GsonFactory.getDefaultInstance();
		idTokenVerifier = new GoogleIdTokenVerifier.Builder(httpTransport, jsonFactory)
				.setAudience(Collections.singletonList(clientId)).build();
	}

	/**
	 * <pre>
	 * 官网：https://developers.google.com/identity/gsi/web/guides/verify-google-id-token
	 * </pre>
	 */
	@Override
	public GoogleUserInfo getUserInfoByIdToken(String idToken) {
		try {
			GoogleIdToken googleIdToken = idTokenVerifier.verify(idToken);
			if (googleIdToken == null) {
				throw new LoginException("Google idToken校验失败");
			}
			GoogleIdToken.Payload payload = googleIdToken.getPayload();
			log.debug("GoogleIdToken payload:{}", payload);

			GoogleUserInfo userInfo = new GoogleUserInfo();
			userInfo.setSub(payload.getSubject());
			userInfo.setName(getStringClaim(payload, "name"));
			userInfo.setGivenName(getStringClaim(payload, "given_name"));
			userInfo.setFamilyName(getStringClaim(payload, "family_name"));
			userInfo.setPicture(getStringClaim(payload, "picture"));
			userInfo.setEmail(payload.getEmail());
			userInfo.setEmailVerified(payload.getEmailVerified());
			userInfo.setLocale(getStringClaim(payload, "locale"));
			if (StringUtils.isBlank(userInfo.getSub())) {
				throw new LoginException("获取Google用户信息失败");
			}
			return userInfo;
		} catch (LoginException e) {
			throw e;
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}

	private String getStringClaim(GoogleIdToken.Payload payload, String key) {
		Object value = payload.get(key);
		return value == null ? null : String.valueOf(value);
	}
}
