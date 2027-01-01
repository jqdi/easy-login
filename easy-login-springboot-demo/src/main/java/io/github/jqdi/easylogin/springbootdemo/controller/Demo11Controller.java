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
import io.github.jqdi.easylogin.core.weibo.authorization.WeiboAuthorizeUrlBuilder;
import io.github.jqdi.easylogin.spring.boot.starter.LoginType;
import io.github.jqdi.easylogin.springbootdemo.req.LoginByMobileReq;
import io.github.jqdi.easylogin.springbootdemo.resp.LoginResp;

@RestController
@RequestMapping("/demo11")
@ConditionalOnProperty(prefix = "easylogin.weiboAuthorization", name = { "appKey", "appSecret", "redirectUri" })
public class Demo11Controller {

	@Autowired
	private WeiboAuthorizeUrlBuilder weiboAuthorizeUrlBuilder;

	@Autowired
	@Qualifier(LoginType.WEIBO_AUTHORIZATION)
	private LoginClient weiboClient;

	@Autowired
	@Qualifier(LoginType.MOBILE_CODE_BIND)
	private LoginClient mobileCodeBindClient;

	Map<String, String> cache = new HashMap<>();

	/**
	 * 获取微博授权登录授权地址，前端跳转该地址完成授权（授权码模式）
	 */
	@GetMapping(value = "/authorizeUrl")
	public String authorizeUrl() {
		String state = RandomStringUtils.randomAlphabetic(10);
		cache.put("state", state);
		return weiboAuthorizeUrlBuilder.buildAuthorizeUrl(state);
	}

	/**
	 * 微博授权回调登录（授权码模式；微博为国内登录场景不以邮箱注册，未绑定账号时needBind=true，走loginByMobileBind逻辑绑定手机号）
	 */
	@GetMapping(value = "/loginByWeibo")
	public LoginResp loginByWeibo(String code, String state) {
		// 可校验 state 防止 CSRF；如果不校验，authorizeUrl的state可以不存储
		String savedState = cache.get("state");
		if (savedState == null || !savedState.equals(state)) {
			// "登录失败";
			return new LoginResp();
		}

		String userId = null;
		try {
			userId = weiboClient.login(LoginParams.builder().weiboAuthorization(code).build());
		} catch (LoginException e) {
			// "登录失败";
			return new LoginResp();
		}

		LoginResp loginResp = new LoginResp();
		if (userId == null) {
			// 用户ID为null代表未登录成功，即未找到已绑定的微博账号，需要通过mobileCodeBind来注册并绑定用户账号
			loginResp.setNeedBind(true);
			loginResp.setBindCode(code);
			// ->> 前端跳转至绑定手机号页面，继续执行逻辑loginByMobileBind
			return loginResp;
		}

		loginResp.setNeedBind(false);
		String token = "generate token with userId:" + userId;
		loginResp.setToken(token);
		return loginResp;
	}

	/**
	 * 手机号登录并绑定微博的信息
	 */
	@PostMapping(value = "/loginByMobileBind")
	public String loginByMobileBind(@RequestBody LoginByMobileReq loginByMobileReq) {
		String mobile = loginByMobileReq.getMobile();
		String code = loginByMobileReq.getCode();
		String bindCode = loginByMobileReq.getBindCode();
		String userId = null;
		try {
			userId = mobileCodeBindClient.login(LoginParams.builder().mobileCodeBind(mobile, code, bindCode).build());// 一定会返回userId
		} catch (LoginException e) {
			// "登录失败";
			return "";
		}

		String token = "generate token with userId:" + userId;
		return token;
	}
}
