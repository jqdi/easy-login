package io.github.jqdi.easylogin.core.google.model;

import lombok.Data;

/**
 * Google用户信息
 * 
 * @author JQ棣
 */
@Data
public class GoogleUserInfo {
	/**
	 * Google用户唯一标识（对应其他平台的openid）
	 */
	private String sub;
	/**
	 * 用户全名
	 */
	private String name;
	/**
	 * 名字
	 */
	private String givenName;
	/**
	 * 姓氏
	 */
	private String familyName;
	/**
	 * 头像地址
	 */
	private String picture;
	/**
	 * 邮箱
	 */
	private String email;
	/**
	 * 邮箱是否已验证
	 */
	private Boolean emailVerified;
	/**
	 * 语言地区
	 */
	private String locale;
}
