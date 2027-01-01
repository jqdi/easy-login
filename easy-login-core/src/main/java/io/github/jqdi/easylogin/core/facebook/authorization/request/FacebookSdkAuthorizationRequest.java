package io.github.jqdi.easylogin.core.facebook.authorization.request;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import com.restfb.AccessToken;
import com.restfb.DefaultFacebookClient;
import com.restfb.FacebookClient;
import com.restfb.Parameter;
import com.restfb.Version;
import com.restfb.exception.FacebookGraphException;
import com.restfb.types.User;

import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.facebook.authorization.model.FacebookToken;
import io.github.jqdi.easylogin.core.facebook.model.FacebookUserInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * Facebook授权码RestFB实现（Meta无官方登录SDK，RestFB为Java社区标准Graph API客户端）
 * 
 * @author JQ棣
 */
@Slf4j
public class FacebookSdkAuthorizationRequest implements IFacebookAuthorizationRequest {
	/**
	 * Facebook用户信息字段
	 */
	private static final String USER_FIELDS = "id,name,email,picture.type(large)";

	private final String appId;
	private final String appSecret;
	/**
	 * 未绑定用户accessToken的基础客户端，可复用；获取用户信息时再派生Token级客户端
	 */
	private final FacebookClient facebookClient;

	public FacebookSdkAuthorizationRequest(String appId, String appSecret) {
		if (StringUtils.isAnyBlank(appId, appSecret)) {
			throw new LoginException("缺失参数");
		}
		this.appId = appId;
		this.appSecret = appSecret;
		this.facebookClient = new DefaultFacebookClient(null, appSecret, Version.LATEST);
	}

	/**
	 * <pre>
	 * 官网：https://developers.facebook.com/documentation/facebook-login/guides/advanced/manual-flow
	 * RestFB：https://restfb.com/documentation/#access-token
	 * </pre>
	 */
	@Override
	public FacebookToken getToken(String code, String redirectUri) {
		try {
			AccessToken accessToken = facebookClient.obtainUserAccessToken(appId, appSecret, redirectUri, code);
			log.debug("FacebookAccessToken:{}", accessToken);
			if (accessToken == null || StringUtils.isBlank(accessToken.getAccessToken())) {
				throw new LoginException("获取Facebook accessToken失败");
			}

			FacebookToken facebookToken = new FacebookToken();
			facebookToken.setAccessToken(accessToken.getAccessToken());
			facebookToken.setTokenType(accessToken.getTokenType());
			Date expiresAt = accessToken.getExpires();
			if (expiresAt != null) {
				long expiresIn = (expiresAt.getTime() - System.currentTimeMillis()) / 1000L;
				facebookToken.setExpiresIn(expiresIn > 0 ? (int) expiresIn : 0);
			}
			return facebookToken;
		} catch (LoginException e) {
			throw e;
		} catch (FacebookGraphException e) {
			log.error("getToken error", e);
			throw new LoginException(StringUtils.defaultIfBlank(e.getErrorMessage(), e.getMessage()));
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}

	/**
	 * <pre>
	 * 官网：https://developers.facebook.com/documentation/facebook-login/guides/advanced/manual-flow#exchangecode
	 * RestFB：https://restfb.com/documentation/#selecting-specific-fields
	 * </pre>
	 */
	@Override
	public FacebookUserInfo getUserInfo(String accessToken) {
		try {
			User user = facebookClient.createClientWithAccessToken(accessToken)
					.fetchObject("me", User.class, Parameter.with("fields", USER_FIELDS));
			log.debug("FacebookUser:{}", user);
			if (user == null || StringUtils.isBlank(user.getId())) {
				throw new LoginException("获取Facebook用户信息失败");
			}

			FacebookUserInfo userInfo = new FacebookUserInfo();
			userInfo.setSub(user.getId());
			userInfo.setName(user.getName());
			userInfo.setEmail(user.getEmail());
			if (user.getPicture() != null) {
				userInfo.setPicture(user.getPicture().getUrl());
			}
			return userInfo;
		} catch (LoginException e) {
			throw e;
		} catch (FacebookGraphException e) {
			log.error("getUserInfo error", e);
			throw new LoginException(StringUtils.defaultIfBlank(e.getErrorMessage(), e.getMessage()));
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}
}
