package com.more.mes.util.desutils.sign.secure.encrypt;

import java.util.Random;

public class DESUtil {
	
	public static final String bm = "utf-8";

	/**
	 * 加密
	 * 
	 * @param source   源字符串
	 * @param password 密码
	 *
	 */
	public static String encrptString(String source, String password) throws Exception {
		byte[] data = source.getBytes(bm);
		DESSecure codecA = (DESSecure) SecureFactory.getSecure(SecureType.DES, password);
		String result = codecA.getEncrypt2Base64(data);
		return result;
	}

	/**
	 * 解密
	 * 
	 * @param content  目标字符串
	 * @param password 密码
	 *
	 * @throws Exception
	 */
	public static String decryptString(String content, String password) throws Exception {
		byte[] data = content.getBytes();
		DESSecure codecA = (DESSecure) SecureFactory.getSecure(SecureType.DES, password);
		String secretKey = codecA.getSecretKey();
		DESSecure codecB = (DESSecure) SecureFactory.getSecure(SecureType.DES, secretKey);

		String result = codecB.getDecrypt2Base64(data);
		return result;
	}

	/**
	 * 生成随即密码
	 * 
	 * @param pwd_len 生成的密码的总长度 密码的字符串
	 */
	public static String genRandomNum(int pwd_len) {
		// 35是因为数组是从0开始的，26个字母+10个数字
		final int maxNum = 36;
		int i; // 生成的随机数
		int count = 0; // 生成的密码的长度
		char[] str = { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's',
				't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' };

		StringBuffer pwd = new StringBuffer("");
		Random r = new Random();
		while (count < pwd_len) {
			// 生成随机数，取绝对值，防止生成负数，
			i = Math.abs(r.nextInt(maxNum)); // 生成的数最大为36-1
			if (i >= 0 && i < str.length) {
				pwd.append(str[i]);
				count++;
			}
		}

		return pwd.toString();
	}
}
