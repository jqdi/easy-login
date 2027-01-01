package io.github.jqdi.easylogin.springbootdemo.controller;

import io.github.jqdi.easylogin.core.LoginParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.spring.boot.starter.LoginType;
import io.github.jqdi.easylogin.springbootdemo.req.LoginByMobileReq;
import io.github.jqdi.easylogin.springbootdemo.req.LoginByWeixinAppReq;
import io.github.jqdi.easylogin.springbootdemo.resp.LoginResp;

@RestController
@RequestMapping("/demo3")
@ConditionalOnProperty(prefix = "easylogin.weixinMp", name = "appid")
public class Demo3Controller {

	@Autowired
	@Qualifier(LoginType.WEIXIN_MP)
	private LoginClient weixinMpClient;

	@Autowired
	@Qualifier(LoginType.MOBILE_CODE_BIND)
	private LoginClient mobileCodeBindClient;
	
	/**
	 * 微信APP授权（首次会needBind=true，然后走loginByMobileBind逻辑绑定手机号）
	 */
	@PostMapping(value = "/loginByWeixinApp")
	public LoginResp loginByWeixinApp(@RequestBody LoginByWeixinAppReq loginByWeixinAppReq) {
		String wxcode = loginByWeixinAppReq.getWxcode();

		String userId = null;
		try {
			userId = weixinMpClient.login(LoginParams.builder().weixinMp(wxcode).build());
		} catch (LoginException e) {
			// "登录失败";
			return new LoginResp();
		}
		
		LoginResp loginResp = new LoginResp();
		if (userId == null) {
			// 用户ID为null代表未登录成功，一般是指通过authcode没有找到对应的用户，需要通过mobileCodeBind来注册用户账号
			loginResp.setNeedBind(true);
			loginResp.setBindCode(wxcode);
			// ->> 前端跳转值绑定手机号/邮箱页面，继续执行逻辑loginByMobileBind
			return loginResp;
		}
		
		loginResp.setNeedBind(false);
		String token = "generate token with userId:" + userId;
		loginResp.setToken(token);
		return loginResp;
	}

	/**
	 * 手机号登录并绑定微信APP的信息
	 */
	@GetMapping(value = "/loginByMobileBind")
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

