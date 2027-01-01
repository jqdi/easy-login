package io.github.jqdi.easylogin.springbootdemo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.spring.boot.starter.LoginType;
import io.github.jqdi.easylogin.springbootdemo.req.LoginByEmailReq;
import io.github.jqdi.easylogin.springbootdemo.resp.LoginResp;

@RestController
@RequestMapping("/demo6")
@ConditionalOnProperty(prefix = "easylogin.googleIdToken", name = "clientId")
public class Demo6Controller {

    @Autowired
    @Qualifier(LoginType.GOOGLE_ID_TOKEN)
    private LoginClient googleIdTokenClient;

    @Autowired
    @Qualifier(LoginType.EMAIL_CODE_BIND)
    private LoginClient emailCodeBindClient;

    /**
     * Google ID Token登录（适用于网页One Tap/Google Identity Services、Android、iOS；能获取到邮箱时直接按邮箱查找/注册用户并绑定Google账号，获取不到邮箱且未绑定时needBind=true，走loginByEmailBind逻辑绑定邮箱）
     */
    @PostMapping(value = "/loginByIdToken")
    public LoginResp loginByIdToken(@RequestParam("idToken") String idToken) {
        String userId = null;
        try {
            userId = googleIdTokenClient.login(LoginParams.builder().googleIdToken(idToken).build());
        } catch (LoginException e) {
            // "登录失败";
            return new LoginResp();
        }

        LoginResp loginResp = new LoginResp();
        if (userId == null) {
            // 用户ID为null代表未登录成功，即未获取到邮箱且未找到已绑定的Google账号，需要通过emailCodeBind来注册并绑定用户账号
            loginResp.setNeedBind(true);
            loginResp.setBindCode(idToken);
            // ->> 前端跳转至绑定邮箱页面，继续执行逻辑loginByEmailBind
            return loginResp;
        }

        loginResp.setNeedBind(false);
        String token = "generate token with userId:" + userId;
        loginResp.setToken(token);
        return loginResp;
    }

    /**
     * 邮箱登录并绑定Google的信息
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