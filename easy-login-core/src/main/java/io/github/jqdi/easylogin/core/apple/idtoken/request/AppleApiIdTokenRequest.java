package io.github.jqdi.easylogin.core.apple.idtoken.request;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.KeyType;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import io.github.jqdi.easylogin.core.apple.model.AppleUserInfo;
import io.github.jqdi.easylogin.core.exception.LoginException;
import lombok.extern.slf4j.Slf4j;

/**
 * Apple ID Token API实现（Apple无官方服务端SDK，验签使用nimbus-jose-jwt）
 * 
 * @author JQ棣
 */
@Slf4j
public class AppleApiIdTokenRequest implements IAppleIdTokenRequest {
	/**
	 * Apple签发者
	 */
	public static final String ISSUER = "https://appleid.apple.com";
	/**
	 * Apple公钥地址
	 */
	public static final String KEYS_URL = "https://appleid.apple.com/auth/keys";
	/**
	 * 过期时间允许的时钟偏差，单位为秒
	 */
	private static final int CLOCK_SKEW_SECONDS = 60;

	private final String clientId;
	private final RemoteJWKSet<SecurityContext> jwkSource;

	public AppleApiIdTokenRequest(String clientId) {
		if (StringUtils.isBlank(clientId)) {
			throw new LoginException("缺失参数");
		}
		this.clientId = clientId;
		try {
			this.jwkSource = new RemoteJWKSet<>(new URL(KEYS_URL));
		} catch (MalformedURLException e) {
			log.error("init AppleApiIdTokenRequest error", e);
			throw new LoginException(e.getMessage());
		}
	}

	/**
	 * <pre>
	 * 官网：https://developer.apple.com/documentation/signinwithapplerestapi/fetch-apple's-public-key-for-verifying-token-signature
	 * </pre>
	 */
	@Override
	public AppleUserInfo getUserInfoByIdToken(String idToken) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(idToken);
			JWSHeader header = signedJWT.getHeader();
			if (!JWSAlgorithm.RS256.equals(header.getAlgorithm())) {
				throw new LoginException("Apple idToken算法不支持");
			}
			String kid = header.getKeyID();
			if (StringUtils.isBlank(kid)) {
				throw new LoginException("Apple idToken校验失败");
			}

			// 从Apple公钥集中获取验签公钥
			List<JWK> jwks = jwkSource.get(
					new JWKSelector(new JWKMatcher.Builder().keyID(kid).keyType(KeyType.RSA).build()), null);
			if (jwks == null || jwks.isEmpty()) {
				throw new LoginException("Apple idToken校验失败");
			}
			RSAKey rsaKey = jwks.get(0).toRSAKey();
			if (!signedJWT.verify(new RSASSAVerifier(rsaKey))) {
				throw new LoginException("Apple idToken校验失败");
			}

			JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
			log.debug("AppleIdToken claims:{}", claims.getClaims());
			if (!ISSUER.equals(claims.getIssuer())) {
				throw new LoginException("Apple idToken校验失败");
			}
			List<String> audience = claims.getAudience();
			if (audience == null || !audience.contains(clientId)) {
				throw new LoginException("Apple idToken校验失败");
			}
			Date expirationTime = claims.getExpirationTime();
			if (expirationTime == null
					|| expirationTime.getTime() + CLOCK_SKEW_SECONDS * 1000L < System.currentTimeMillis()) {
				throw new LoginException("Apple idToken已过期");
			}

			AppleUserInfo userInfo = new AppleUserInfo();
			userInfo.setSub(claims.getSubject());
			userInfo.setEmail(claims.getStringClaim("email"));
			userInfo.setEmailVerified(getBooleanClaim(claims, "email_verified"));
			userInfo.setIsPrivateEmail(getBooleanClaim(claims, "is_private_email"));
			if (StringUtils.isBlank(userInfo.getSub())) {
				throw new LoginException("获取Apple用户信息失败");
			}
			return userInfo;
		} catch (LoginException e) {
			throw e;
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}

	private Boolean getBooleanClaim(JWTClaimsSet claims, String key) {
		Object value = claims.getClaim(key);
		if (value instanceof Boolean) {
			return (Boolean) value;
		}
		if (value instanceof String) {
			return Boolean.valueOf((String) value);
		}
		return null;
	}
}
