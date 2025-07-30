package com.more.mes.util.desutils.sign.secure.encrypt;

import java.security.NoSuchAlgorithmException;

/**
Secure工厂类
 * @author chenerzhu
 * @create 2018-08-02 10:55
 **/
public class SecureFactory {

    public static BaseSecure getSecure(SecureType type, String key) {
		BaseSecure secure = null;
		switch (type) {

		case DES:
			if (key != null && !"".equals(key)) {
				secure = new DESSecure(key);
			} else {
				try {
					secure = new DESSecure();
				} catch (NoSuchAlgorithmException e) {
					e.printStackTrace();
				}
			}
			break;

		default:
			throw new IllegalArgumentException("SecureType not be supported.");
		}
		return secure;
	}
}
