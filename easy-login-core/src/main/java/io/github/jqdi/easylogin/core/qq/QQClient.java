package io.github.jqdi.easylogin.core.qq;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.constants.IdentityType;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.model.BindAuthCode;
import io.github.jqdi.easylogin.core.model.BindAuthCode.BindUserOauth;
import io.github.jqdi.easylogin.core.qq.model.TokenOpenid;
import io.github.jqdi.easylogin.core.qq.model.UserInfo;
import io.github.jqdi.easylogin.core.qq.request.IQQRequest;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * QQ授权登录
 * 
 * @author JQ棣
 */
public class QQClient implements LoginClient {
	private OauthRepository oauthRepository;
	private OauthTempRepository oauthTempRepository;
	private IQQRequest qqRequest;

	public QQClient(OauthRepository oauthRepository, OauthTempRepository oauthTempRepository, IQQRequest qqRequest) {
		this.oauthRepository = oauthRepository;
		this.oauthTempRepository = oauthTempRepository;
		this.qqRequest = qqRequest;
	}

	/**
	 * <pre>
	 * 官网（Step2：通过Authorization Code获取Access Token）：https://wiki.connect.qq.com/%e4%bd%bf%e7%94%a8authorization_code%e8%8e%b7%e5%8f%96access_token
	 * </pre>
	 */
	@Override
	public String login(LoginParams params) {
		String redirectUri = params.getCodeOrPasswordOrIv();
		String code = params.getAuthcode();
		
		if (StringUtils.isBlank(code)) {
			throw new LoginException("缺失参数");
		}

		TokenOpenid tokenOpenid = qqRequest.token(code, redirectUri);
		String openid = tokenOpenid.getOpenid();
		if (StringUtils.isBlank(openid)) {// token接口拿不到openid
			openid = qqRequest.getOpenid(tokenOpenid.getAccessToken());
		}

		UserInfo userInfo = qqRequest.getUserInfo(tokenOpenid.getAccessToken(), openid);

		// 根据openid查询user_id
		String userId = oauthRepository.getUserId(IdentityType.QQ_OPENID, openid);

		if (userId == null) {
			// 存储BindAuthCode相关信息
			BindAuthCode bindAuthCode = new BindAuthCode();
            Map<String, String> attachDataMap = new HashMap<>();
            if (userInfo != null) {
                attachDataMap.put("nickname", userInfo.getNickname());
                attachDataMap.put("headimgurl", userInfo.getHeadimgurl());
            }
            bindAuthCode.setAttachDataMap(attachDataMap);
			List<BindUserOauth> binds = new ArrayList<>();
			binds.add(new BindUserOauth().setIdentityType(IdentityType.QQ_OPENID).setIdentifier(openid));
			bindAuthCode.setBinds(binds);

			oauthTempRepository.saveBindAuthCode(code, bindAuthCode);

			// QQ没有绑定账号
			return null;
		}

		return userId;
	}
}

