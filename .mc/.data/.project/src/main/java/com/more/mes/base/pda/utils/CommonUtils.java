
package com.more.mes.base.pda.utils;

import java.util.Map;
import java.util.regex.Pattern;

import com.more.fw.api.webservice.IWebService;

/**
 * PDA接口公共的工具类
 * 
 * @author lcb
 * @Date 2022年9月20日
 */
public class CommonUtils {
	/**
	 * 判断传入的参数是否为数字
	 * 
	 * @param str
	 * @return
	 */
	public static boolean isNumber(String str) {
		Pattern pattern = Pattern.compile("[0-9]*");
		return pattern.matcher(str).matches();
	}

}