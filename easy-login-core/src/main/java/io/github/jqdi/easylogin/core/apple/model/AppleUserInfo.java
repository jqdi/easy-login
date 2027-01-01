package io.github.jqdi.easylogin.core.apple.model;

import lombok.Data;

/**
 * Apple用户信息
 * 
 * @author JQ棣
 */
@Data
public class AppleUserInfo {
	/**
	 * Apple用户唯一标识（对应其他平台的openid）
	 */
	private String sub;
	/**
	 * 邮箱
	 */
	private String email;
	/**
	 * 邮箱是否已验证
	 */
	private Boolean emailVerified;
	/**
	 * 是否为Apple中继邮箱
	 */
	private Boolean isPrivateEmail;
}
