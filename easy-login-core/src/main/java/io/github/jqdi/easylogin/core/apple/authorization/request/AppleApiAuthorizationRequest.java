package io.github.jqdi.easylogin.core.apple.authorization.request;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.interfaces.ECPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import io.github.jqdi.easylogin.core.apple.authorization.model.AppleToken;
import io.github.jqdi.easylogin.core.apple.authorization.request.model.AppleTokenResp;
import io.github.jqdi.easylogin.core.apple.idtoken.request.AppleApiIdTokenRequest;
import io.github.jqdi.easylogin.core.apple.idtoken.request.IAppleIdTokenRequest;
import io.github.jqdi.easylogin.core.apple.model.AppleUserInfo;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.util.HttpUtil;
import io.github.jqdi.easylogin.core.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * Apple授权码API实现（Apple无官方服务端SDK，走REST API；client_secret的JWT签发使用nimbus-jose-jwt）
 * 
 * @author JQ棣
 */
@Slf4j
public class AppleApiAuthorizationRequest implements IAppleAuthorizationRequest {
	/**
	 * Apple令牌地址
	 */
	public static final String TOKEN_URL = "https://appleid.apple.com/auth/token";
	/**
	 * client_secret的aud
	 */
	private static final String AUDIENCE = "https://appleid.apple.com";
	/**
	 * client_secret有效期，单位为秒（Apple最长6个月）
	 */
	private static final long CLIENT_SECRET_EXPIRES_SECONDS = 3600L;

	private final String clientId;
	private final String teamId;
	private final String keyId;
	private final ECPrivateKey privateKey;
	private final IAppleIdTokenRequest idTokenRequest;

	public AppleApiAuthorizationRequest(String clientId, String teamId, String keyId, String privateKey) {
		if (StringUtils.isAnyBlank(clientId, teamId, keyId, privateKey)) {
			throw new LoginException("缺失参数");
		}
		this.clientId = clientId;
		this.teamId = teamId;
		this.keyId = keyId;
		this.privateKey = parsePrivateKey(privateKey);
		this.idTokenRequest = new AppleApiIdTokenRequest(clientId);
	}

	/**
	 * <pre>
	 * 官网：https://developer.apple.com/documentation/signinwithapplerestapi/generate-and-validate-tokens
	 * </pre>
	 */
	@Override
	public AppleToken getToken(String code, String redirectUri) {
		try {
			Map<String, String> params = new HashMap<>();
			params.put("client_id", clientId);
			params.put("client_secret", buildClientSecret());
			params.put("code", code);
			params.put("grant_type", "authorization_code");
			if (StringUtils.isNotBlank(redirectUri)) {
				params.put("redirect_uri", redirectUri);
			}

			String jsonResponse = HttpUtil.postForm(TOKEN_URL, params);
			log.debug("jsonResponse:{}", jsonResponse);
			AppleTokenResp tokenResp = JsonUtil.toEntity(jsonResponse, AppleTokenResp.class);
			if (tokenResp == null) {
				throw new LoginException("获取Apple令牌失败");
			}
			if (StringUtils.isNotBlank(tokenResp.getError())) {
				throw new LoginException(tokenResp.getError());
			}

			AppleToken appleToken = new AppleToken();
			appleToken.setAccessToken(tokenResp.getAccessToken());
			appleToken.setExpiresIn(tokenResp.getExpiresIn());
			appleToken.setRefreshToken(tokenResp.getRefreshToken());
			appleToken.setTokenType(tokenResp.getTokenType());
			appleToken.setIdToken(tokenResp.getIdToken());
			if (StringUtils.isBlank(appleToken.getAccessToken())) {
				throw new LoginException("获取Apple accessToken失败");
			}
			return appleToken;
		} catch (LoginException e) {
			throw e;
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}

	@Override
	public AppleUserInfo getUserInfoByIdToken(String idToken) {
		return idTokenRequest.getUserInfoByIdToken(idToken);
	}

	/**
	 * 生成client_secret（ES256签名JWT）
	 */
	private String buildClientSecret() throws JOSEException {
		long now = System.currentTimeMillis();
		JWTClaimsSet claims = new JWTClaimsSet.Builder().issuer(teamId).subject(clientId).audience(AUDIENCE)
				.issueTime(new Date(now)).expirationTime(new Date(now + CLIENT_SECRET_EXPIRES_SECONDS * 1000L))
				.build();
		SignedJWT clientSecret = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.ES256).keyID(keyId).build(), claims);
		clientSecret.sign(new ECDSASigner(privateKey));
		return clientSecret.serialize();
	}

	/**
	 * 解析Apple私钥（.p8文件内容，PKCS#8格式）
	 */
	private ECPrivateKey parsePrivateKey(String privateKey) {
		try {
			String normalized = privateKey.replace("-----BEGIN PRIVATE KEY-----", "")
					.replace("-----END PRIVATE KEY-----", "").replace("\\r", "").replace("\\n", "")
					.replaceAll("\\s", "");
			byte[] keyBytes = Base64.getDecoder().decode(normalized);
			PrivateKey key = KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
			if (!(key instanceof ECPrivateKey)) {
				throw new LoginException("Apple私钥解析失败");
			}
			return (ECPrivateKey) key;
		} catch (LoginException e) {
			throw e;
		} catch (Exception e) {
			log.error("parse Apple privateKey error", e);
			throw new LoginException("Apple私钥解析失败");
		}
	}
}
