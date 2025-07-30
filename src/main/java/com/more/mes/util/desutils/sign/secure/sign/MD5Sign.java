package com.more.mes.util.desutils.sign.secure.sign;

import java.util.Map;
/**
 * 
 * @Title MD5Sign签名
 * @description MD5Sign签名
 * @ClassName MD5Sign
 * @author linjinrun
 * @version 2020年10月28日 created
 * @see UpdateUserPwd
 * @since 2020年10月28日
 * @Copyright: Copyright (c) 2019
 * @Company: morelean
 */
public class MD5Sign implements SignType {

	/**
	 *
	 * @param content           需要签名的内容
	 * @param key               密钥
	 * @param characterEncoding 字符编码
	 * @return 签名值
	 */
	@Override
	public String createSign(String content, String key, String characterEncoding) {

		return com.more.mes.util.desutils.sign.secure.sign.encrypt.MD5.sign(content, key, characterEncoding);
	}

	/**
	 * 签名字符串
	 * 
	 * @param text              需要签名的字符串
	 * @param sign              签名结果
	 * @param key               密钥
	 * @param characterEncoding 编码格式
	 * @return 签名结果
	 */
	@Override
	public boolean verify(String text, String sign, String key, String characterEncoding) {
		return com.more.mes.util.desutils.sign.secure.sign.encrypt.MD5.verify(text, sign, key, characterEncoding);
	}

	@Override
	public String getName() {
		return "MD5";
	}

	/**
	 * 签名
	 *
	 * @param parameters        需要进行排序签名的参数
	 * @param key               密钥
	 * @param characterEncoding 编码格式
	 * @return 签名值
	 */
	@Override
	public String sign(Map parameters, String key, String characterEncoding) {

		return createSign(SignUtils.parameterText(parameters, "&"), key, characterEncoding);
	}

	/**
	 * 签名
	 * 
	 * @param parameters        需要进行排序签名的参数
	 * @param key               密钥
	 * @param separator         分隔符 默认 &amp;
	 * @param characterEncoding 编码格式
	 * @return 签名值
	 */
	@Override
	public String sign(Map parameters, String key, String separator, String characterEncoding) {

		return createSign(SignUtils.parameterText(parameters, separator), key, characterEncoding);

	}

	/**
	 * 签名字符串
	 *
	 * @param params            需要签名的字符串
	 * @param sign              签名结果
	 * @param key               密钥
	 * @param characterEncoding 编码格式
	 * @return 签名结果
	 */
	@Override
	public boolean verify(Map params, String sign, String key, String characterEncoding) {
		// 判断是否一样
		return this.verify(SignUtils.parameterText(params), sign, key, characterEncoding);
	}
}
