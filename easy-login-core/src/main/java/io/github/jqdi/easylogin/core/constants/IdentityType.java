package io.github.jqdi.easylogin.core.constants;

/**
 * 认证类型
 */
public interface IdentityType {

	String EMAIL = "email";// 邮箱 国外一般会以邮箱作为基准
	String MOBILE = "mobile";// 手机号 国内一般会以手机号作为基准

	String USERNAME = "username";// 用户名

	// 微信授权登录
	String WX_UNIONID = "wx-unionid";// 微信unionid
	String WX_OPENID_MINIAPP = "wx-openid-miniapp";// 微信小程序openid
	String WX_OPENID_MP = "wx-openid-mp";// 微信公众号/APP/网站应用openid

	// 支付宝授权登录
	String ALI_USERID_MINIAPP = "ali-userid-miniapp";// 支付宝小程序userId

	// QQ
	String QQ_OPENID = "qq-openid";// QQ openid

    // 新浪微博授权登录
    String WEIBO_UID = "weibo-uid";// 微博用户唯一标识uid

	// Google授权登录
	String GOOGLE_SUB = "google-sub";// Google用户唯一标识sub

	// Apple授权登录
	String APPLE_SUB = "apple-sub";// Apple用户唯一标识sub
	// Facebook授权登录
	String FACEBOOK_SUB = "facebook-sub";// Facebook用户唯一标识sub
}
