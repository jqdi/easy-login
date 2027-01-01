package io.github.jqdi.easylogin.springbootdemo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.spring.boot.starter.LoginType;
import io.github.jqdi.easylogin.springbootdemo.req.LoginByMobileReq;
import io.github.jqdi.easylogin.springbootdemo.resp.LoginResp;

@RestController
@RequestMapping("/demo12")
@ConditionalOnProperty(prefix = "easylogin.weiboAccessToken", name = "appKey")
public class Demo12Controller {

	@Autowired
	@Qualifier(LoginType.WEIBO_ACCESS_TOKEN)
	private LoginClient weiboAccessTokenClient;

	@Autowired
	@Qualifier(LoginType.MOBILE_CODE_BIND)
	private LoginClient mobileCodeBindClient;

	/**
	 * 微博accessToken登录（适用于微博客户端SDK/implicit授权直接返回access_token；服务端会校验令牌归属并拉取用户信息；微博为国内登录场景不以邮箱注册，未绑定账号时needBind=true，走loginByMobileBind逻辑绑定手机号）
	 */
	@PostMapping(value = "/loginByAccessToken")
	public LoginResp loginByAccessToken(@RequestParam("accessToken") String accessToken) {
		String userId = null;
		try {
			userId = weiboAccessTokenClient.login(LoginParams.builder().weiboAccessToken(accessToken).build());
		} catch (LoginException e) {
			// "登录失败";
			return new LoginResp();
		}

		LoginResp loginResp = new LoginResp();
		if (userId == null) {
			// 用户ID为null代表未登录成功，即未找到已绑定的微博账号，需要通过mobileCodeBind来注册并绑定用户账号
			loginResp.setNeedBind(true);
			loginResp.setBindCode(accessToken);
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
