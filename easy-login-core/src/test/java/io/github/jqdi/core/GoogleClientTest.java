package io.github.jqdi.core;

import io.github.jqdi.core.repository.CacheOauthRepository;
import io.github.jqdi.core.repository.CacheTempOauthRepository;
import io.github.jqdi.core.repository.CacheVerifycodeRepository;
import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.google.authorization.GoogleAuthorizationClient;
import io.github.jqdi.easylogin.core.google.authorization.request.GoogleSdkAuthorizationRequest;
import io.github.jqdi.easylogin.core.google.authorization.request.IGoogleAuthorizationRequest;
import io.github.jqdi.easylogin.core.google.idtoken.GoogleIdTokenClient;
import io.github.jqdi.easylogin.core.google.idtoken.request.GoogleSdkIdTokenRequest;
import io.github.jqdi.easylogin.core.google.idtoken.request.IGoogleIdTokenRequest;
import io.github.jqdi.easylogin.core.mobile.MobileCodeBindClient;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import io.github.jqdi.easylogin.core.repository.VerifycodeRepository;

public class GoogleClientTest {

	public static void main(String[] args) throws Exception {
		OauthRepository oauthRepository = new CacheOauthRepository();
		OauthTempRepository oauthTempRepository = new CacheTempOauthRepository();

		String clientId = "51s3ad13sa1d.apps.googleusercontent.com";
		String clientSecret = "LTAIkcl1bVhsEpGf";
		String redirectUri = "http://localhost:8080/demo5/loginByGoogle";

		IGoogleAuthorizationRequest authorizationRequest = new GoogleSdkAuthorizationRequest(clientId, clientSecret);

//		authorizationRequest.getToken("test", redirectUri);
//		authorizationRequest.getUserInfoByIdToken("test");

		// 授权码模式
		LoginClient loginClient = new GoogleAuthorizationClient(oauthRepository, oauthTempRepository, authorizationRequest, redirectUri);
		String code = "aaaaaa";
		String userId = loginClient.login(LoginParams.builder().googleAuthorization(code).build());
		System.out.println(userId);// 是null代表要绑定账号

		// ID Token模式
		IGoogleIdTokenRequest idTokenRequest = new GoogleSdkIdTokenRequest(clientId);
		LoginClient googleIdTokenClient = new GoogleIdTokenClient(oauthRepository, oauthTempRepository,
				idTokenRequest);
		String idToken = "aaaaaa";
		userId = googleIdTokenClient.login(LoginParams.builder().googleIdToken(idToken).build());
		System.out.println(userId);// 是null代表要绑定账号

		VerifycodeRepository verifycodeRepository = new CacheVerifycodeRepository();
		loginClient = new MobileCodeBindClient(oauthRepository, oauthTempRepository, verifycodeRepository);

		String mobile = "15288888888";
		String verifycode = "123456";
		userId = loginClient.login(LoginParams.builder().mobileCodeBind(mobile, verifycode, code).build());
		System.out.println(userId);
	}
}
