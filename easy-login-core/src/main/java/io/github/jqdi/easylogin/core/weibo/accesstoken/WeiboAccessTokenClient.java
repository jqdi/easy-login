package io.github.jqdi.easylogin.core.weibo.accesstoken;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.constants.IdentityType;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.model.BindAuthCode;
import io.github.jqdi.easylogin.core.model.BindAuthCode.BindUserOauth;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import io.github.jqdi.easylogin.core.weibo.accesstoken.request.IWeiboAccessTokenRequest;
import io.github.jqdi.easylogin.core.weibo.model.WeiboUserInfo;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 微博授权登录（accessToken模式，适用于微博客户端SDK/implicit授权直接返回access_token的场景）
 *
 * @author JQ棣
 */
public class WeiboAccessTokenClient implements LoginClient {
	private final OauthRepository oauthRepository;
	private final OauthTempRepository oauthTempRepository;
	private final IWeiboAccessTokenRequest weiboRequest;

	public WeiboAccessTokenClient(OauthRepository oauthRepository, OauthTempRepository oauthTempRepository,
			IWeiboAccessTokenRequest weiboRequest) {
		this.oauthRepository = oauthRepository;
		this.oauthTempRepository = oauthTempRepository;
		this.weiboRequest = weiboRequest;
	}

	/**
	 * <pre>
	 * 官网：https://open.weibo.com/wiki/Oauth2/get_token_info
	 * </pre>
	 */
	@Override
	public String login(LoginParams params) {
		String accessToken = params.getAuthcode();

		if (StringUtils.isBlank(accessToken)) {
			throw new LoginException("缺失参数");
		}

		WeiboUserInfo userInfo = weiboRequest.getUserInfoByAccessToken(accessToken);
		String uid = userInfo.getUid();
		if (StringUtils.isBlank(uid)) {
			throw new LoginException("获取微博用户信息失败");
		}

		// 根据uid查询user_id
		String userId = oauthRepository.getUserId(IdentityType.WEIBO_UID, uid);
		if (userId != null) {
			return userId;
		}

		Map<String, String> attachDataMap = new HashMap<>();
		attachDataMap.put("nickname", userInfo.getName());
		attachDataMap.put("headimgurl", userInfo.getAvatar());

		// 存储BindAuthCode相关信息
		BindAuthCode bindAuthCode = new BindAuthCode();
		bindAuthCode.setAttachDataMap(attachDataMap);
		List<BindUserOauth> binds = new ArrayList<>();
		binds.add(new BindUserOauth().setIdentityType(IdentityType.WEIBO_UID).setIdentifier(uid));
		bindAuthCode.setBinds(binds);
		oauthTempRepository.saveBindAuthCode(accessToken, bindAuthCode);

		return null;
	}
}
