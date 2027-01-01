package io.github.jqdi.easylogin.spring.boot.starter;

public interface LoginType {
	String USERNAME_PASSWORD = "usernamePassword";// 用户名+密码
	String MOBILE_PASSWORD = "mobilePassword";// 手机号+密码
	String EMAIL_PASSWORD = "emailPassword";// 邮箱+密码

	String USERNAME_PASSWORD_CODE = "usernamePasswordCode";// 用户名+密码+验证码
	String MOBILE_PASSWORD_CODE = "mobilePasswordCode";// 手机号+密码+验证码
	String EMAIL_PASSWORD_CODE = "emailPasswordCode";// 邮箱+密码+验证码

	String LOCAL_MOBILE = "localMobile";// 本地手机号
	String MOBILE_CODE = "mobileCode";// 手机号+验证码
	String MOBILE_CODE_BIND = "mobileCodeBind";// 手机号+验证码+绑定前置步骤信息

	String EMAIL_CODE = "emailCode";// 邮箱+验证码
	String EMAIL_CODE_BIND = "emailCodeBind";// 邮箱+验证码+绑定前置步骤信息

	String WEIXIN_MINIAPP = "weixinMiniapp";// 微信小程序授权登录，方式一
	String WEIXIN_MINIAPP_MOBILE = "weixinMiniappMobile";// 微信小程序授权登录，方式二
	String WEIXIN_MP = "weixinMp";// 微信公众号/APP/网站应用授权登录

	String ALIPAY_MINIAPP = "alipayMiniapp";// 支付宝小程序授权登录，方式一
	String ALIPAY_MINIAPP_MOBILE = "alipayMiniappMobile";// 支付宝小程序授权登录，方式二

	String QQ = "qq";// QQ授权登录

    String WEIBO_AUTHORIZATION = "weiboAuthorization";// 新浪微博授权登录（授权码模式）
    String WEIBO_ACCESS_TOKEN = "weiboAccessToken";// 新浪微博授权登录（accessToken模式，客户端SDK/implicit）

	String GOOGLE_AUTHORIZATION = "googleAuthorization";// Google授权登录（授权码模式）
	String GOOGLE_ID_TOKEN = "googleIdToken";// Google授权登录（ID Token模式）

	String APPLE_AUTHORIZATION = "appleAuthorization";// Apple授权登录（授权码模式）
	String APPLE_ID_TOKEN = "appleIdToken";// Apple授权登录（ID Token模式）

	String FACEBOOK_AUTHORIZATION = "facebookAuthorization";// Facebook授权登录（授权码模式）
	String FACEBOOK_ID_TOKEN = "facebookIdToken";// Facebook授权登录（ID Token模式）
}
