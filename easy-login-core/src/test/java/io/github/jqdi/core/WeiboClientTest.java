package io.github.jqdi.core;

import io.github.jqdi.core.repository.CacheOauthRepository;
import io.github.jqdi.core.repository.CacheTempOauthRepository;
import io.github.jqdi.core.repository.CacheVerifycodeRepository;
import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.mobile.MobileCodeBindClient;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import io.github.jqdi.easylogin.core.repository.VerifycodeRepository;
import io.github.jqdi.easylogin.core.weibo.accesstoken.WeiboAccessTokenClient;
import io.github.jqdi.easylogin.core.weibo.accesstoken.request.IWeiboAccessTokenRequest;
import io.github.jqdi.easylogin.core.weibo.accesstoken.request.WeiboAccessTokenRequest;
import io.github.jqdi.easylogin.core.weibo.authorization.WeiboAuthorizationClient;
import io.github.jqdi.easylogin.core.weibo.authorization.model.WeiboToken;
import io.github.jqdi.easylogin.core.weibo.authorization.request.IWeiboAuthorizationRequest;
import io.github.jqdi.easylogin.core.weibo.authorization.request.WeiboApiAuthorizationRequest;
import io.github.jqdi.easylogin.core.weibo.model.WeiboUserInfo;

public class WeiboClientTest {

	public static void main(String[] args) throws Exception {
		OauthRepository oauthRepository = new CacheOauthRepository();
		OauthTempRepository oauthTempRepository = new CacheTempOauthRepository();

		String appKey = "YOUR_WEIBO_APP_KEY";
		String appSecret = "YOUR_WEIBO_APP_SECRET";
		String redirectUri = "http://localhost:8080/demo11/loginByWeibo";

		IWeiboAuthorizationRequest authorizationRequest = new WeiboApiAuthorizationRequest(appKey, appSecret,
				redirectUri);

//		authorizationRequest.getToken("test");
//		authorizationRequest.getUserInfo("test_access_token", "test_uid");

		// 授权码模式（使用模拟请求演示登录流程）
		IWeiboAuthorizationRequest fakeAuthorizationRequest = new FakeWeiboAuthorizationRequest();
		LoginClient loginClient = new WeiboAuthorizationClient(oauthRepository, oauthTempRepository,
				fakeAuthorizationRequest);
		String code = "aaaaaa";
		String userId = loginClient.login(LoginParams.builder().weiboAuthorization(code).build());
		System.out.println(userId);// 是null代表要绑定账号

		// accessToken模式
		IWeiboAccessTokenRequest accessTokenRequest = new WeiboAccessTokenRequest(appKey);
//		accessTokenRequest.getUserInfoByAccessToken("test_access_token");
		IWeiboAccessTokenRequest fakeAccessTokenRequest = new FakeWeiboAccessTokenRequest();
		LoginClient weiboAccessTokenClient = new WeiboAccessTokenClient(oauthRepository, oauthTempRepository,
				fakeAccessTokenRequest);
		String accessToken = "bbbbbb";
		userId = weiboAccessTokenClient.login(LoginParams.builder().weiboAccessToken(accessToken).build());
		System.out.println(userId);

		VerifycodeRepository verifycodeRepository = new CacheVerifycodeRepository();
		loginClient = new MobileCodeBindClient(oauthRepository, oauthTempRepository, verifycodeRepository);

		String mobile = "15288888888";
		String verifycode = "123456";
		userId = loginClient.login(LoginParams.builder().mobileCodeBind(mobile, verifycode, accessToken).build());
		System.out.println(userId);
	}

	private static class FakeWeiboAuthorizationRequest implements IWeiboAuthorizationRequest {
		@Override
		public WeiboToken getToken(String code) {
			WeiboToken token = new WeiboToken();
			token.setAccessToken("access_token");
			token.setUid("weibo-uid");
			token.setExpiresIn(86400);
			return token;
		}

		@Override
		public WeiboUserInfo getUserInfo(String accessToken, String uid) {
			WeiboUserInfo userInfo = new WeiboUserInfo();
			userInfo.setUid("weibo-uid");
			userInfo.setName("微博用户");
			userInfo.setAvatar("https://example.com/avatar.png");
			return userInfo;
		}
	}

	private static class FakeWeiboAccessTokenRequest implements IWeiboAccessTokenRequest {
		@Override
		public WeiboUserInfo getUserInfoByAccessToken(String accessToken) {
			WeiboUserInfo userInfo = new WeiboUserInfo();
			userInfo.setUid("weibo-uid-2");
			userInfo.setName("微博用户2");
			userInfo.setAvatar("https://example.com/avatar2.png");
			return userInfo;
		}
	}
}
