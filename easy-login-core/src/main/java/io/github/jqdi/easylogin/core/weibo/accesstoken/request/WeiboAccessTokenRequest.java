package io.github.jqdi.easylogin.core.weibo.accesstoken.request;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;

import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.util.HttpUtil;
import io.github.jqdi.easylogin.core.util.JsonUtil;
import io.github.jqdi.easylogin.core.weibo.model.WeiboUserInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 微博accessToken REST实现（客户端SDK/implicit模式直接拿到access_token，服务端先校验令牌再拉取用户信息）
 *
 * @author JQ棣
 */
@Slf4j
public class WeiboAccessTokenRequest implements IWeiboAccessTokenRequest {
	/**
	 * 令牌信息接口（返回uid/app_id/expires_in）
	 */
	private static final String TOKEN_INFO_URL = "https://api.weibo.com/oauth2/get_token_info";
	/**
	 * 用户信息接口
	 */
	private static final String USER_INFO_URL = "https://api.weibo.com/2/users/show.json";

	/**
	 * 微博应用App Key，用于校验accessToken是否属于本应用，可为空
	 */
	private final String appKey;

	public WeiboAccessTokenRequest(String appKey) {
		this.appKey = appKey;
	}

	/**
	 * <pre>
	 * 官网：https://open.weibo.com/wiki/Oauth2/get_token_info
	 * 官网：https://open.weibo.com/wiki/2/users/show/json
	 * </pre>
	 */
	@Override
	public WeiboUserInfo getUserInfoByAccessToken(String accessToken) {
		if (StringUtils.isBlank(accessToken)) {
			throw new LoginException("缺失参数");
		}
		try {
			// 1. 校验accessToken并获取uid
			String tokenInfoResp = HttpUtil.get(TOKEN_INFO_URL + "?access_token=" + encode(accessToken));
			JsonNode tokenInfo = JsonUtil.toJsonNode(tokenInfoResp);
			if (tokenInfo == null || tokenInfo.has("error")) {
				log.error("weibo get_token_info error:{}", tokenInfoResp);
				throw new LoginException("微博accessToken校验失败");
			}
			String uid = text(tokenInfo, "uid");
			if (StringUtils.isBlank(uid)) {
				throw new LoginException("微博accessToken校验失败");
			}
			// 校验accessToken是否属于本应用
			String appId = text(tokenInfo, "app_id");
			if (StringUtils.isNotBlank(appKey) && StringUtils.isNotBlank(appId) && !appKey.equals(appId)) {
				throw new LoginException("微博accessToken不属于本应用");
			}

			// 2. 拉取用户信息
			String userInfoResp = HttpUtil.get(
					USER_INFO_URL + "?uid=" + encode(uid) + "&access_token=" + encode(accessToken));
			JsonNode user = JsonUtil.toJsonNode(userInfoResp);
			if (user == null || user.has("error")) {
				log.error("weibo users/show error:{}", userInfoResp);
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
			return URLEncoder.encode(value, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			throw new LoginException(e.getMessage());
		}
	}
}
