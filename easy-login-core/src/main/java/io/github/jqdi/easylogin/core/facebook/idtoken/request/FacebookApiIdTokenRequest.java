package io.github.jqdi.easylogin.core.facebook.idtoken.request;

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

import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.facebook.model.FacebookUserInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * Facebook Limited Login OIDC ID Token API实现（验签使用nimbus-jose-jwt）
 * 
 * @author JQ棣
 */
@Slf4j
public class FacebookApiIdTokenRequest implements IFacebookIdTokenRequest {
	/**
	 * Facebook签发者
	 */
	public static final String ISSUER = "https://www.facebook.com";
	/**
	 * Facebook公钥地址
	 */
	public static final String KEYS_URL = "https://www.facebook.com/.well-known/oauth/openid/jwks/";
	/**
	 * 过期时间允许的时钟偏差，单位为秒
	 */
	private static final int CLOCK_SKEW_SECONDS = 60;

	private final String appId;
	private final RemoteJWKSet<SecurityContext> jwkSource;

	public FacebookApiIdTokenRequest(String appId) {
		if (StringUtils.isBlank(appId)) {
			throw new LoginException("缺失参数");
		}
		this.appId = appId;
		try {
			this.jwkSource = new RemoteJWKSet<>(new URL(KEYS_URL));
		} catch (MalformedURLException e) {
			log.error("init FacebookApiIdTokenRequest error", e);
			throw new LoginException(e.getMessage());
		}
	}

	/**
	 * <pre>
	 * 官网：https://developers.facebook.com/documentation/facebook-login/ios/limited-login/token/validating
	 * </pre>
	 */
	@Override
	public FacebookUserInfo getUserInfoByIdToken(String idToken) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(idToken);
			JWSHeader header = signedJWT.getHeader();
			if (!JWSAlgorithm.RS256.equals(header.getAlgorithm())) {
				throw new LoginException("Facebook idToken算法不支持");
			}
			String kid = header.getKeyID();
			if (StringUtils.isBlank(kid)) {
				throw new LoginException("Facebook idToken校验失败");
			}

			// 从Facebook公钥集中获取验签公钥
			List<JWK> jwks = jwkSource.get(
					new JWKSelector(new JWKMatcher.Builder().keyID(kid).keyType(KeyType.RSA).build()), null);
			if (jwks == null || jwks.isEmpty()) {
				throw new LoginException("Facebook idToken校验失败");
			}
			RSAKey rsaKey = jwks.get(0).toRSAKey();
			if (!signedJWT.verify(new RSASSAVerifier(rsaKey))) {
				throw new LoginException("Facebook idToken校验失败");
			}

			JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
			log.debug("FacebookIdToken claims:{}", claims.getClaims());
			if (!ISSUER.equals(claims.getIssuer())) {
				throw new LoginException("Facebook idToken校验失败");
			}
			List<String> audience = claims.getAudience();
			if (audience == null || !audience.contains(appId)) {
				throw new LoginException("Facebook idToken校验失败");
			}
			Date expirationTime = claims.getExpirationTime();
			if (expirationTime == null
					|| expirationTime.getTime() + CLOCK_SKEW_SECONDS * 1000L < System.currentTimeMillis()) {
				throw new LoginException("Facebook idToken已过期");
			}

			FacebookUserInfo userInfo = new FacebookUserInfo();
			userInfo.setSub(claims.getSubject());
			userInfo.setName(claims.getStringClaim("name"));
			userInfo.setGivenName(claims.getStringClaim("given_name"));
			userInfo.setFamilyName(claims.getStringClaim("family_name"));
			userInfo.setEmail(claims.getStringClaim("email"));
			userInfo.setPicture(claims.getStringClaim("picture"));
			if (StringUtils.isBlank(userInfo.getSub())) {
				throw new LoginException("获取Facebook用户信息失败");
			}
			return userInfo;
		} catch (LoginException e) {
			throw e;
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}
}
