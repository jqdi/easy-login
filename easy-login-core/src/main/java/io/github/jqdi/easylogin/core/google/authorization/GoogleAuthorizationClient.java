package io.github.jqdi.easylogin.core.google.authorization;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.constants.IdentityType;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.google.authorization.model.GoogleToken;
import io.github.jqdi.easylogin.core.google.authorization.request.IGoogleAuthorizationRequest;
import io.github.jqdi.easylogin.core.google.model.GoogleUserInfo;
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
 * Google授权登录（授权码模式，适用于网站应用/服务端授权）
 *
 * @author JQ棣
 */
public class GoogleAuthorizationClient implements LoginClient {
	private final OauthRepository oauthRepository;
	private final OauthTempRepository oauthTempRepository;
	private final IGoogleAuthorizationRequest googleRequest;
	private final String redirectUri;

	public GoogleAuthorizationClient(OauthRepository oauthRepository, OauthTempRepository oauthTempRepository,
			IGoogleAuthorizationRequest googleRequest, String redirectUri) {
		if (StringUtils.isBlank(redirectUri)) {
			throw new LoginException("缺失参数");
		}
		this.oauthRepository = oauthRepository;
		this.oauthTempRepository = oauthTempRepository;
		this.googleRequest = googleRequest;
		this.redirectUri = redirectUri;
	}

	/**
	 * <pre>
	 * 官网：https://developers.google.com/identity/protocols/oauth2/web-server
	 * </pre>
	 */
	@Override
	public String login(LoginParams params) {
		String code = params.getAuthcode();

		if (StringUtils.isBlank(code)) {
			throw new LoginException("缺失参数");
		}

		GoogleToken googleToken = googleRequest.getToken(code, redirectUri);
		if (StringUtils.isBlank(googleToken.getIdToken())) {
			throw new LoginException("获取Google idToken失败");
		}
		GoogleUserInfo userInfo = googleRequest.getUserInfoByIdToken(googleToken.getIdToken());
		String sub = userInfo.getSub();
		if (StringUtils.isBlank(sub)) {
			throw new LoginException("获取Google用户信息失败");
		}

		// 根据sub查询user_id
		String userId = oauthRepository.getUserId(IdentityType.GOOGLE_SUB, sub);
		if (userId != null) {
			return userId;
		}

		Map<String, String> attachDataMap = new HashMap<>();
		attachDataMap.put("nickname", userInfo.getName());
		attachDataMap.put("headimgurl", userInfo.getPicture());
		String email = userInfo.getEmail();
		if (StringUtils.isNotBlank(email)) {
			attachDataMap.put("email", email);

			// 能拿到已验证邮箱时，使用邮箱查找用户（未返回email_verified时按已验证处理）
			if (!Boolean.FALSE.equals(userInfo.getEmailVerified())) {
				userId = oauthRepository.getUserId(IdentityType.EMAIL, email);
				if (userId == null) {// 账号不存在
					// 创建新用户
					userId = oauthRepository.registerUser(IdentityType.EMAIL, email, attachDataMap);
				}

				// 绑定Google账号与邮箱账号关系
				oauthRepository.bindOauth(userId, IdentityType.GOOGLE_SUB, sub, code);

				return userId;
			}
		}

		// 存储BindAuthCode相关信息（Google未绑定账号且未获取到已验证邮箱，需走手机号/邮箱绑定流程）
		BindAuthCode bindAuthCode = new BindAuthCode();
		bindAuthCode.setAttachDataMap(attachDataMap);
		List<BindUserOauth> binds = new ArrayList<>();
		binds.add(new BindUserOauth().setIdentityType(IdentityType.GOOGLE_SUB).setIdentifier(sub));
		bindAuthCode.setBinds(binds);
		oauthTempRepository.saveBindAuthCode(code, bindAuthCode);

		return null;
	}
}
