package io.github.jqdi.easylogin.core.facebook.idtoken;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.constants.IdentityType;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.facebook.idtoken.request.IFacebookIdTokenRequest;
import io.github.jqdi.easylogin.core.facebook.model.FacebookUserInfo;
import io.github.jqdi.easylogin.core.model.BindAuthCode;
import io.github.jqdi.easylogin.core.model.BindAuthCode.BindUserOauth;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Facebook授权登录（Limited Login OIDC ID Token模式，适用于iOS/Android Limited Login）
 *
 * @author JQ棣
 */
public class FacebookIdTokenClient implements LoginClient {
	private final OauthRepository oauthRepository;
	private final OauthTempRepository oauthTempRepository;
	private final IFacebookIdTokenRequest facebookRequest;

	public FacebookIdTokenClient(OauthRepository oauthRepository, OauthTempRepository oauthTempRepository,
			IFacebookIdTokenRequest facebookRequest) {
		this.oauthRepository = oauthRepository;
		this.oauthTempRepository = oauthTempRepository;
		this.facebookRequest = facebookRequest;
	}

	/**
	 * <pre>
	 * 官网：https://developers.facebook.com/documentation/facebook-login/ios/limited-login/token/validating
	 * </pre>
	 */
	@Override
	public String login(LoginParams params) {
		String idToken = params.getAuthcode();

		if (StringUtils.isBlank(idToken)) {
			throw new LoginException("缺失参数");
		}

		FacebookUserInfo userInfo = facebookRequest.getUserInfoByIdToken(idToken);
		String sub = userInfo.getSub();
		if (StringUtils.isBlank(sub)) {
			throw new LoginException("获取Facebook用户信息失败");
		}

		// 根据sub查询user_id
		String userId = oauthRepository.getUserId(IdentityType.FACEBOOK_SUB, sub);
		if (userId != null) {
			return userId;
		}

		Map<String, String> attachDataMap = new HashMap<>();
		attachDataMap.put("nickname", userInfo.getName());
		attachDataMap.put("headimgurl", userInfo.getPicture());
		String email = userInfo.getEmail();
		if (StringUtils.isNotBlank(email)) {
			attachDataMap.put("email", email);

			// 能拿到邮箱时，使用邮箱查找用户
			userId = oauthRepository.getUserId(IdentityType.EMAIL, email);
			if (userId == null) {// 账号不存在
				// 创建新用户
				userId = oauthRepository.registerUser(IdentityType.EMAIL, email, attachDataMap);
			}

			// 绑定Facebook账号与邮箱账号关系
			oauthRepository.bindOauth(userId, IdentityType.FACEBOOK_SUB, sub, idToken);

			return userId;
		}

		// 存储BindAuthCode相关信息（Facebook未绑定账号且未获取到邮箱，需走手机号/邮箱绑定流程）
		BindAuthCode bindAuthCode = new BindAuthCode();
		bindAuthCode.setAttachDataMap(attachDataMap);
		List<BindUserOauth> binds = new ArrayList<>();
		binds.add(new BindUserOauth().setIdentityType(IdentityType.FACEBOOK_SUB).setIdentifier(sub));
		bindAuthCode.setBinds(binds);
		oauthTempRepository.saveBindAuthCode(idToken, bindAuthCode);

		return null;
	}
}
