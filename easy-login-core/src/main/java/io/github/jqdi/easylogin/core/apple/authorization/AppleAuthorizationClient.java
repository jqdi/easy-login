package io.github.jqdi.easylogin.core.apple.authorization;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.apple.authorization.model.AppleToken;
import io.github.jqdi.easylogin.core.apple.authorization.request.IAppleAuthorizationRequest;
import io.github.jqdi.easylogin.core.apple.model.AppleUserInfo;
import io.github.jqdi.easylogin.core.constants.IdentityType;
import io.github.jqdi.easylogin.core.exception.LoginException;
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
 * Apple授权登录（授权码模式，适用于网站应用/服务端授权）
 *
 * @author JQ棣
 */
public class AppleAuthorizationClient implements LoginClient {
	private final OauthRepository oauthRepository;
	private final OauthTempRepository oauthTempRepository;
	private final IAppleAuthorizationRequest appleRequest;
	private final String redirectUri;

	public AppleAuthorizationClient(OauthRepository oauthRepository, OauthTempRepository oauthTempRepository,
			IAppleAuthorizationRequest appleRequest, String redirectUri) {
		if (StringUtils.isBlank(redirectUri)) {
			throw new LoginException("缺失参数");
		}
		this.oauthRepository = oauthRepository;
		this.oauthTempRepository = oauthTempRepository;
		this.appleRequest = appleRequest;
		this.redirectUri = redirectUri;
	}

	/**
	 * <pre>
	 * 官网：https://developer.apple.com/documentation/signinwithapplerestapi
	 * </pre>
	 */
	@Override
	public String login(LoginParams params) {
		String code = params.getAuthcode();

		if (StringUtils.isBlank(code)) {
			throw new LoginException("缺失参数");
		}

		AppleToken appleToken = appleRequest.getToken(code, redirectUri);
		if (StringUtils.isBlank(appleToken.getIdToken())) {
			throw new LoginException("获取Apple idToken失败");
		}
		AppleUserInfo userInfo = appleRequest.getUserInfoByIdToken(appleToken.getIdToken());
		String sub = userInfo.getSub();
		if (StringUtils.isBlank(sub)) {
			throw new LoginException("获取Apple用户信息失败");
		}

		// 根据sub查询user_id
		String userId = oauthRepository.getUserId(IdentityType.APPLE_SUB, sub);
		if (userId != null) {
			return userId;
		}

		String email = userInfo.getEmail();
		if (StringUtils.isNotBlank(email) && !Boolean.FALSE.equals(userInfo.getEmailVerified())) {
			// 能拿到已验证邮箱时，使用邮箱查找用户（未返回email_verified时按已验证处理）
			userId = oauthRepository.getUserId(IdentityType.EMAIL, email);
			if (userId == null) {// 账号不存在
				// 创建新用户
				userId = oauthRepository.registerUser(IdentityType.EMAIL, email);
			}

			// 绑定Apple账号与邮箱账号关系
			oauthRepository.bindOauth(userId, IdentityType.APPLE_SUB, sub, code);

			return userId;
		}

		// 存储BindAuthCode相关信息（Apple未绑定账号且未获取到已验证邮箱，需走手机号/邮箱绑定流程）
		BindAuthCode bindAuthCode = new BindAuthCode();
		Map<String, String> attachDataMap = new HashMap<>();
		if (StringUtils.isNotBlank(email)) {
			attachDataMap.put("email", email);
		}
		bindAuthCode.setAttachDataMap(attachDataMap);
		List<BindUserOauth> binds = new ArrayList<>();
		binds.add(new BindUserOauth().setIdentityType(IdentityType.APPLE_SUB).setIdentifier(sub));
		bindAuthCode.setBinds(binds);
		oauthTempRepository.saveBindAuthCode(code, bindAuthCode);

		return null;
	}
}
