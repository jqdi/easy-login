package io.github.jqdi.core;

import io.github.jqdi.core.repository.CacheOauthRepository;
import io.github.jqdi.core.repository.CacheTempOauthRepository;
import io.github.jqdi.core.repository.CacheVerifycodeRepository;
import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.apple.authorization.AppleAuthorizationClient;
import io.github.jqdi.easylogin.core.apple.authorization.request.AppleApiAuthorizationRequest;
import io.github.jqdi.easylogin.core.apple.authorization.request.IAppleAuthorizationRequest;
import io.github.jqdi.easylogin.core.apple.idtoken.AppleIdTokenClient;
import io.github.jqdi.easylogin.core.apple.idtoken.request.AppleApiIdTokenRequest;
import io.github.jqdi.easylogin.core.apple.idtoken.request.IAppleIdTokenRequest;
import io.github.jqdi.easylogin.core.mobile.MobileCodeBindClient;
import io.github.jqdi.easylogin.core.repository.OauthRepository;
import io.github.jqdi.easylogin.core.repository.OauthTempRepository;
import io.github.jqdi.easylogin.core.repository.VerifycodeRepository;

public class AppleClientTest {

	public static void main(String[] args) throws Exception {
		OauthRepository oauthRepository = new CacheOauthRepository();
		OauthTempRepository oauthTempRepository = new CacheTempOauthRepository();

		String clientId = "com.example.service";
		String teamId = "TEAMID1234";
		String keyId = "KEYID12345";
		// Apple开发者后台生成的.p8私钥文件内容（PKCS#8格式）
		String privateKey = "-----BEGIN PRIVATE KEY-----\nxxxxxxxx\n-----END PRIVATE KEY-----";
		String redirectUri = "http://localhost:8080/demo7/loginByApple";

		IAppleAuthorizationRequest authorizationRequest = new AppleApiAuthorizationRequest(clientId, teamId, keyId,
				privateKey);

//		authorizationRequest.getToken("test", redirectUri);
//		authorizationRequest.getUserInfoByIdToken("test");

		// 授权码模式
		LoginClient loginClient = new AppleAuthorizationClient(oauthRepository, oauthTempRepository,
				authorizationRequest, redirectUri);
		String code = "aaaaaa";
		String userId = loginClient.login(LoginParams.builder().appleAuthorization(code).build());
		System.out.println(userId);// 是null代表要绑定账号

		// ID Token模式
		IAppleIdTokenRequest idTokenRequest = new AppleApiIdTokenRequest(clientId);
		LoginClient appleIdTokenClient = new AppleIdTokenClient(oauthRepository, oauthTempRepository, idTokenRequest);
		String idToken = "aaaaaa";
		userId = appleIdTokenClient.login(LoginParams.builder().appleIdToken(idToken).build());
		System.out.println(userId);// 是null代表要绑定账号

		VerifycodeRepository verifycodeRepository = new CacheVerifycodeRepository();
		loginClient = new MobileCodeBindClient(oauthRepository, oauthTempRepository, verifycodeRepository);

		String mobile = "15288888888";
		String verifycode = "123456";
		userId = loginClient.login(LoginParams.builder().mobileCodeBind(mobile, verifycode, code).build());
		System.out.println(userId);
	}
}
