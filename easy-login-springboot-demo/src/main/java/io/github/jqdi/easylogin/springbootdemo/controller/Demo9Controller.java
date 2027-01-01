package io.github.jqdi.easylogin.springbootdemo.controller;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.core.facebook.authorization.FacebookAuthorizeUrlBuilder;
import io.github.jqdi.easylogin.spring.boot.starter.LoginType;
import io.github.jqdi.easylogin.springbootdemo.req.LoginByEmailReq;
import io.github.jqdi.easylogin.springbootdemo.resp.LoginResp;

@RestController
@RequestMapping("/demo9")
@ConditionalOnProperty(prefix = "easylogin.facebookAuthorization", name = { "appId", "appSecret", "redirectUri" })
public class Demo9Controller {

	@Autowired
	private FacebookAuthorizeUrlBuilder facebookAuthorizeUrlBuilder;

	@Autowired
	@Qualifier(LoginType.FACEBOOK_AUTHORIZATION)
	private LoginClient facebookClient;

	@Autowired
	@Qualifier(LoginType.EMAIL_CODE_BIND)
	private LoginClient emailCodeBindClient;

	Map<String, String> cache = new HashMap<>();

	/**
	 * 获取Facebook授权登录授权地址，前端跳转该地址完成授权（授权码模式）
	 */
	@GetMapping(value = "/authorizeUrl")
	public String authorizeUrl() {
		String state = RandomStringUtils.randomAlphabetic(10);
		cache.put("state", state);
		return facebookAuthorizeUrlBuilder.buildAuthorizeUrl(state);
	}

	/**
	 * Facebook授权回调登录（授权码模式；能获取到邮箱时直接按邮箱查找/注册用户并绑定Facebook账号，获取不到邮箱且未绑定时needBind=true，走loginByEmailBind逻辑绑定邮箱）
	 */
	@GetMapping(value = "/loginByFacebook")
	public LoginResp loginByFacebook(String code, String state) {
		// 可校验 state 防止 CSRF；如果不校验，authorizeUrl的state可以不存储
		String savedState = cache.get("state");
		if (savedState == null || !savedState.equals(state)) {
			// "登录失败";
			return new LoginResp();
		}

		String userId = null;
		try {
			userId = facebookClient.login(LoginParams.builder().facebookAuthorization(code).build());
		} catch (LoginException e) {
			// "登录失败";
			return new LoginResp();
		}

		LoginResp loginResp = new LoginResp();
		if (userId == null) {
			// 用户ID为null代表未登录成功，即未获取到邮箱且未找到已绑定的Facebook账号，需要通过emailCodeBind来注册并绑定用户账号
			loginResp.setNeedBind(true);
			loginResp.setBindCode(code);
			// ->> 前端跳转至绑定邮箱页面，继续执行逻辑loginByEmailBind
			return loginResp;
		}

		loginResp.setNeedBind(false);
		String token = "generate token with userId:" + userId;
		loginResp.setToken(token);
		return loginResp;
	}

	/**
	 * 邮箱登录并绑定Facebook的信息
	 */
	@PostMapping(value = "/loginByEmailBind")
	public String loginByEmailBind(@RequestBody LoginByEmailReq loginByEmailReq) {
		String email = loginByEmailReq.getEmail();
		String code = loginByEmailReq.getCode();
		String bindCode = loginByEmailReq.getBindCode();
		String userId = null;
		try {
			userId = emailCodeBindClient.login(LoginParams.builder().emailCodeBind(email, code, bindCode).build());// 一定会返回userId
		} catch (LoginException e) {
			// "登录失败";
			return "";
		}

		String token = "generate token with userId:" + userId;
		return token;
	}
}
