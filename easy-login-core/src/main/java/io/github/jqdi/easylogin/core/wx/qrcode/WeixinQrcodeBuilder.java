package io.github.jqdi.easylogin.core.wx.qrcode;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import org.apache.commons.lang3.StringUtils;

import io.github.jqdi.easylogin.core.exception.LoginException;

/**
 * 微信扫码登录（网站应用）
 * 
 * @author JQ棣
 */
public class WeixinQrcodeBuilder {
    private final String appid;
    private final String redirectUri;

    public WeixinQrcodeBuilder(String appid, String redirectUri) {
        this.appid = appid;
        this.redirectUri = redirectUri;
    }

    /**
     * <pre>
     * 生成微信扫码登录授权地址，前端跳转该地址展示二维码
     * 官网：https://developers.weixin.qq.com/doc/oplatform/Website_App/WeChat_Login/Wechat_Login.html
     * </pre>
     * 
     * @param state 自定义参数，可选
     * @return 授权地址
     */
    public String buildQrConnectUrl(String state) {
        if (StringUtils.isBlank(appid) || StringUtils.isBlank(redirectUri)) {
            throw new LoginException("缺失参数");
        }
        try {
            return "https://open.weixin.qq.com/connect/qrconnect?appid=" + appid + "&redirect_uri="
                + URLEncoder.encode(redirectUri, "UTF-8") + "&response_type=code&scope=snsapi_login&state="
                + StringUtils.defaultString(state) + "#wechat_redirect";
        } catch (UnsupportedEncodingException e) {
            throw new LoginException(e.getMessage());
        }
    }
}
