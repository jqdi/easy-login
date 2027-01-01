package io.github.jqdi.easylogin.core.weibo.authorization.request;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;

import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.util.HttpUtil;
import io.github.jqdi.easylogin.core.util.JsonUtil;
import io.github.jqdi.easylogin.core.weibo.authorization.model.WeiboToken;
import io.github.jqdi.easylogin.core.weibo.model.WeiboUserInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 微博授权码 REST API实现（微博无合适的官方Java登录SDK，直接调用微博OAuth2 REST接口）
 *
 * @author JQ棣
 */
@Slf4j
public class WeiboApiAuthorizationRequest implements IWeiboAuthorizationRequest {
	/**
	 * 授权码换取令牌接口
	 */
	private static final String ACCESS_TOKEN_URL = "https://api.weibo.com/oauth2/access_token";
	/**
	 * 用户信息接口
	 */
	private static final String USER_INFO_URL = "https://api.weibo.com/2/users/show.json";

	private final String appKey;
	private final String appSecret;
	private final String redirectUri;

	public WeiboApiAuthorizationRequest(String appKey, String appSecret, String redirectUri) {
		if (StringUtils.isAnyBlank(appKey, appSecret, redirectUri)) {
			throw new LoginException("缺失参数");
		}
		this.appKey = appKey;
		this.appSecret = appSecret;
		this.redirectUri = redirectUri;
	}

	/**
	 * <pre>
	 * 官网：https://open.weibo.com/wiki/Oauth2/access_token
	 * </pre>
	 */
	@Override
	public WeiboToken getToken(String code) {
		try {
			Map<String, String> params = new LinkedHashMap<>();
			params.put("client_id", appKey);
			params.put("client_secret", appSecret);
			params.put("grant_type", "authorization_code");
			params.put("code", code);
			params.put("redirect_uri", redirectUri);

			String response = HttpUtil.postForm(ACCESS_TOKEN_URL, params);
			log.debug("WeiboAccessToken response:{}", response);
			JsonNode node = JsonUtil.toJsonNode(response);
			if (node == null || node.has("error")) {
				log.error("weibo access_token error:{}", response);
				throw new LoginException("获取微博accessToken失败");
			}

			WeiboToken weiboToken = new WeiboToken();
			weiboToken.setAccessToken(text(node, "access_token"));
			weiboToken.setUid(text(node, "uid"));
			JsonNode expiresIn = node.get("expires_in");
			if (expiresIn != null && expiresIn.isNumber()) {
				weiboToken.setExpiresIn(expiresIn.asInt());
			}
			if (StringUtils.isBlank(weiboToken.getAccessToken())) {
				throw new LoginException("获取微博accessToken失败");
			}
			return weiboToken;
		} catch (LoginException e) {
			throw e;
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}

	/**
	 * <pre>
	 * 官网：https://open.weibo.com/wiki/2/users/show/json
	 * </pre>
	 */
	@Override
	public WeiboUserInfo getUserInfo(String accessToken, String uid) {
		try {
			String url = USER_INFO_URL + "?uid=" + encode(uid) + "&access_token=" + encode(accessToken);
			String response = HttpUtil.get(url);
			JsonNode user = JsonUtil.toJsonNode(response);
			if (user == null || user.has("error")) {
				log.error("weibo users/show error:{}", response);
				throw new LoginException("获取微博用户信息失败");
			}

			WeiboUserInfo userInfo = new WeiboUserInfo();
			String id = text(user, "id");
			userInfo.setUid(StringUtils.defaultIfBlank(id, uid));
			userInfo.setName(text(user, "screen_name"));
			String avatar = text(user, "avatar_large");
			if (StringUtils.isBlank(avatar)) {
				avatar = text(user, "profile_image_url");
			}
			userInfo.setAvatar(avatar);
			userInfo.setLocation(text(user, "location"));
			userInfo.setDescription(text(user, "description"));
			userInfo.setGender(text(user, "gender"));
			userInfo.setBlog(text(user, "url"));
			if (StringUtils.isBlank(userInfo.getUid())) {
				throw new LoginException("获取微博用户信息失败");
			}
			return userInfo;
		} catch (LoginException e) {
			throw e;
		} catch (Exception e) {
			log.error("request error", e);
			throw new LoginException(e.getMessage());
		}
	}

	private static String text(JsonNode node, String field) {
		JsonNode value = node.get(field);
		if (value == null || value.isNull()) {
			return null;
		}
		return value.asText();
	}

	private static String encode(String value) {
		try {
			return URLEncoder.encode(value == null ? "" : value, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			throw new LoginException(e.getMessage());
		}
	}
}
