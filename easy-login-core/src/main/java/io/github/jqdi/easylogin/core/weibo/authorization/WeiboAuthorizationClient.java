package io.github.jqdi.easylogin.core.weibo.authorization;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.constants.IdentityType;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.model.BindAuthCode;
import io.github.jqdi.easylogin.core.model.BindAuthCode.BindUserOauth;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import io.github.jqdi.easylogin.core.weibo.authorization.model.WeiboToken;
import io.github.jqdi.easylogin.core.weibo.authorization.request.IWeiboAuthorizationRequest;
import io.github.jqdi.easylogin.core.weibo.model.WeiboUserInfo;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 微博授权登录（授权码模式，适用于网站应用/服务端授权）
 *
 * @author JQ棣
 */
public class WeiboAuthorizationClient implements LoginClient {
	private final OauthRepository oauthRepository;
	private final OauthTempRepository oauthTempRepository;
	private final IWeiboAuthorizationRequest weiboRequest;

	public WeiboAuthorizationClient(OauthRepository oauthRepository, OauthTempRepository oauthTempRepository,
			IWeiboAuthorizationRequest weiboRequest) {
		this.oauthRepository = oauthRepository;
		this.oauthTempRepository = oauthTempRepository;
		this.weiboRequest = weiboRequest;
	}

	/**
	 * <pre>
	 * 官网：https://open.weibo.com/wiki/Oauth2/access_token
	 * </pre>
	 */
	@Override
	public String login(LoginParams params) {
		String code = params.getAuthcode();

		if (StringUtils.isBlank(code)) {
			throw new LoginException("缺失参数");
		}

		WeiboToken weiboToken = weiboRequest.getToken(code);
		if (StringUtils.isBlank(weiboToken.getAccessToken())) {
			throw new LoginException("获取微博accessToken失败");
		}
		WeiboUserInfo userInfo = weiboRequest.getUserInfo(weiboToken.getAccessToken(), weiboToken.getUid());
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
		oauthTempRepository.saveBindAuthCode(code, bindAuthCode);

		return null;
	}
}
