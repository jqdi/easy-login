package io.github.jqdi.core;

import io.github.jqdi.core.repository.CacheOauthRepository;
import io.github.jqdi.core.repository.CacheTempOauthRepository;
import io.github.jqdi.core.repository.CacheVerifycodeRepository;
import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.email.EmailCodeBindClient;
import io.github.jqdi.easylogin.core.facebook.authorization.FacebookAuthorizationClient;
import io.github.jqdi.easylogin.core.facebook.authorization.model.FacebookToken;
import io.github.jqdi.easylogin.core.facebook.authorization.request.FacebookSdkAuthorizationRequest;
import io.github.jqdi.easylogin.core.facebook.authorization.request.IFacebookAuthorizationRequest;
import io.github.jqdi.easylogin.core.facebook.idtoken.FacebookIdTokenClient;
import io.github.jqdi.easylogin.core.facebook.idtoken.request.FacebookApiIdTokenRequest;
import io.github.jqdi.easylogin.core.facebook.idtoken.request.IFacebookIdTokenRequest;
import io.github.jqdi.easylogin.core.facebook.model.FacebookUserInfo;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import io.github.jqdi.easylogin.core.repository.VerifycodeRepository;

public class FacebookClientTest {

	public static void main(String[] args) throws Exception {
		OauthRepository oauthRepository = new CacheOauthRepository();
		OauthTempRepository oauthTempRepository = new CacheTempOauthRepository();

		String appId = "YOUR_FACEBOOK_APP_ID";
		String appSecret = "YOUR_FACEBOOK_APP_SECRET";
		String redirectUri = "http://localhost:8080/demo9/loginByFacebook";

		IFacebookAuthorizationRequest authorizationRequest = new FacebookSdkAuthorizationRequest(appId, appSecret);

//		authorizationRequest.getToken("test", redirectUri);
//		authorizationRequest.getUserInfo("test");

		// 授权码模式（使用模拟请求演示登录流程）
		IFacebookAuthorizationRequest fakeAuthorizationRequest = new FakeFacebookAuthorizationRequest();
		LoginClient loginClient = new FacebookAuthorizationClient(oauthRepository, oauthTempRepository,
				fakeAuthorizationRequest, redirectUri);
		String code = "aaaaaa";
		String userId = loginClient.login(LoginParams.builder().facebookAuthorization(code).build());
		System.out.println(userId);// 是null代表要绑定账号

		// ID Token模式
		IFacebookIdTokenRequest idTokenRequest = new FacebookApiIdTokenRequest(appId);
//		idTokenRequest.getUserInfoByIdToken("test");
		IFacebookIdTokenRequest fakeIdTokenRequest = new FakeFacebookIdTokenRequest();
		LoginClient facebookIdTokenClient = new FacebookIdTokenClient(oauthRepository, oauthTempRepository,
				fakeIdTokenRequest);
		String idToken = "bbbbbb";
		userId = facebookIdTokenClient.login(LoginParams.builder().facebookIdToken(idToken).build());
		System.out.println(userId);

		VerifycodeRepository verifycodeRepository = new CacheVerifycodeRepository();
		loginClient = new EmailCodeBindClient(oauthRepository, oauthTempRepository, verifycodeRepository);

		String email = "facebook-user@example.com";
		String verifycode = "123456";
		userId = loginClient.login(LoginParams.builder().emailCodeBind(email, verifycode, idToken).build());
		System.out.println(userId);
	}

	private static class FakeFacebookAuthorizationRequest implements IFacebookAuthorizationRequest {
		@Override
		public FacebookToken getToken(String code, String redirectUri) {
			FacebookToken token = new FacebookToken();
			token.setAccessToken("access_token");
			token.setTokenType("bearer");
			token.setExpiresIn(5184000);
			return token;
		}

		@Override
		public FacebookUserInfo getUserInfo(String accessToken) {
			FacebookUserInfo userInfo = new FacebookUserInfo();
			userInfo.setSub("facebook-user-id");
			userInfo.setName("Facebook User");
			userInfo.setEmail("facebook-user@example.com");
			userInfo.setPicture("https://example.com/avatar.png");
			return userInfo;
		}
	}

	private static class FakeFacebookIdTokenRequest implements IFacebookIdTokenRequest {
		@Override
		public FacebookUserInfo getUserInfoByIdToken(String idToken) {
			FacebookUserInfo userInfo = new FacebookUserInfo();
			userInfo.setSub("facebook-user-id-2");
			userInfo.setName("Facebook User 2");
			return userInfo;
		}
	}
}
