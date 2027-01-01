package io.github.jqdi.easylogin.core.weibo.model;

import lombok.Data;

/**
 * 新浪微博用户信息
 *
 * @author JQ棣
 */
@Data
public class WeiboUserInfo {
	/**
	 * 微博用户唯一标识（uid，对应其他平台的openid/sub）
	 */
	private String uid;
	/**
	 * 微博昵称（screen_name）
	 */
	private String name;
	/**
	 * 头像地址
	 */
	private String avatar;
	/**
	 * 所在地
	 */
	private String location;
	/**
	 * 个人简介
	 */
	private String description;
	/**
	 * 性别
	 */
	private String gender;
	/**
	 * 博客/主页地址
	 */
	private String blog;
}
