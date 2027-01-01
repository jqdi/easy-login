package io.github.jqdi.easylogin.core.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.apache.commons.io.IOUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HttpUtil {
	private static final int CONNECT_TIMEOUT = 5000;
	private static final int READ_TIMEOUT = 5000;

	private HttpUtil() {
	}

	public static String get(String url) {
		try {
			URLConnection connection = new URL(url).openConnection();
			connection.setConnectTimeout(CONNECT_TIMEOUT);
			connection.setReadTimeout(READ_TIMEOUT);

			try (InputStream inputStream = connection.getInputStream()) {
				String response = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
				log.debug("url:{},response:{}", url, response);
				return response;
			}
		} catch (IOException e) {
			log.error("IOException error", e);
		}
		return null;
	}

	/**
	 * 以application/x-www-form-urlencoded方式POST请求
	 *
	 * @param url
	 *            请求地址
	 * @param params
	 *            表单参数
	 * @return 响应内容（非2xx时返回错误响应内容）
	 */
	public static String postForm(String url, Map<String, String> params) {
		HttpURLConnection connection = null;
		try {
			URLConnection urlConnection = new URL(url).openConnection();
			urlConnection.setConnectTimeout(CONNECT_TIMEOUT);
			urlConnection.setReadTimeout(READ_TIMEOUT);
			urlConnection.setDoOutput(true);
			urlConnection.setDoInput(true);
			urlConnection.setUseCaches(false);
			urlConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
			connection = (HttpURLConnection) urlConnection;

			String body = buildFormBody(params);
			try (OutputStream outputStream = connection.getOutputStream()) {
				outputStream.write(body.getBytes(StandardCharsets.UTF_8));
				outputStream.flush();
			}

			int status = connection.getResponseCode();
			InputStream inputStream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
			if (inputStream == null) {
				return null;
			}
			try (InputStream stream = inputStream) {
				String response = IOUtils.toString(stream, StandardCharsets.UTF_8);
				log.debug("url:{},response:{}", url, response);
				return response;
			}
		} catch (IOException e) {
			log.error("IOException error", e);
		}
		return null;
	}

	private static String buildFormBody(Map<String, String> params) {
		if (params == null || params.isEmpty()) {
			return "";
		}
		StringBuilder builder = new StringBuilder();
		for (Map.Entry<String, String> entry : params.entrySet()) {
			if (builder.length() > 0) {
				builder.append("&");
			}
			builder.append(encode(entry.getKey())).append("=").append(encode(entry.getValue()));
		}
		return builder.toString();
	}

	private static String encode(String value) {
		try {
			return URLEncoder.encode(value == null ? "" : value, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			throw new IllegalStateException(e);
		}
	}
}

