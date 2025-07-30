
package com.more.mes.base.label.service;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;

/**
 * @Title 新建模板--将数据转化
 * @Description 新建模板--将数据转化
 * @ClassName SimpleEncryptServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-27 yuqian 创建类
 */
public class SimpleEncryptServiceImpl
{
	private final Log log = LogFactory.getLog(this.getClass());
	static String passcode = "TB1372501";
	public static String decryptCodes(String content) {
		// content = ""
		JSONArray chars = new JSONArray(content);
		char[] decodes = new char[chars.length()];
		int passLen = passcode.length();
		for (int i = 0; i < chars.length(); i++) {
			int passOffset = i % passLen;
			int calAscii = (chars.getInt(i) - passcode.charAt(passOffset));
			decodes[i] = (char) calAscii;
		}
		return new String(decodes);
	}
	public static String encryptCodes(String content) {
		int passLen = passcode.length();
		int[] result = new int[content.length()];
		for (int i = 0; i < content.length(); i++) {
			int passOffset = i % passLen;
			int calAscii = (content.charAt(i) + passcode.charAt(passOffset));
			result[i] =calAscii;
		}
		return new JSONArray(result).toString();
	}
}
