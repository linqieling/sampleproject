package com.more.mes.util.desutils.sign.secure.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.json.JSONObject;

import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.util.desutils.sign.secure.encrypt.DESUtil;
import com.more.mes.util.desutils.sign.secure.sign.MD5Sign;
import com.more.mes.util.desutils.sign.secure.sign.SignType;
import com.more.mes.util.desutils.sign.secure.sign.SignUtils;

import moredev.common.cls.scm.ScmSyncUtil;

public class EncryAndDesUtil {

	/**
	 * @description 参数加密
	 * @param Map
	 * @return Map
	 * @throws Exception
	 */
	public static Map encry(Map params) throws Exception {

		String n2DataAuth = (String)params.get("n2DataAuth");
		String keyPrivate = ScmSyncUtil.getScmAppKey(n2DataAuth);
		Map<String, Object> paramBody = new HashMap<>();

		String nonceStr = UUID.randomUUID().toString();
		String timestamp = System.currentTimeMillis() + "";

		paramBody.put("nonce", nonceStr);
		paramBody.put("timestamp", timestamp);
		paramBody.put("app_id",  ScmSyncUtil.getScmAppId(n2DataAuth));
		if (params.containsKey("body")) {
			String bodyString = JsonKit.toJson(params.get("body"));
			// 加密body
			String encrptBody = DESUtil.encrptString(bodyString, keyPrivate);
			paramBody.put("body", encrptBody);

		}

		SignType signUtils = new MD5Sign();

		String content = SignUtils.parameterText(paramBody, "&", "sign") + "&key=" + keyPrivate;

		String sign = signUtils.createSign(content, keyPrivate, "utf-8");

		paramBody.put("sign", sign);
		Iterator<Map.Entry<String, Object>> iterator = paramBody.entrySet().iterator();// 返回所有的entry实体
		StringBuilder stringBuilder = new StringBuilder();
		while (iterator.hasNext()) {
			Map.Entry<String, Object> next1 = iterator.next();
			String key = next1.getKey();
			String value = (String) next1.getValue();
			stringBuilder.append(key + "=" + value + "&");

		}
		stringBuilder.deleteCharAt(stringBuilder.lastIndexOf("&"));

		return paramBody;
	}

	/**
	 * @description 参数解密
	 * @param Map
	 * @return Map
	 * @throws Exception
	 */
	public static Map<String, Object> decByName(Map params) throws Exception {
		String n2DataAuth = (String)params.get("n2DataAuth");
		String appKey = ScmSyncUtil.getScmAppKey(n2DataAuth);

		Map<String, Object> paramBody = new HashMap<>();

		JSONObject newJsonObject;
		// 解密body
		if (params.containsKey("body")) {
			String body = String.valueOf(params.get("body"));// JSON.toJSONString(params.get("body"));
			if (!StrKit.isEmpty(body)) {
				try {
					String decryptBody = DESUtil.decryptString(body, appKey);
					paramBody.put("param", decryptBody);
				} catch (Exception e) {
					// sendFail(response, "body解析失败！");
					e.printStackTrace();
					paramBody.put("err", e.getMessage());
				}
			}
		}

		return paramBody;
	}

	/**
	 * @description 参数解密通过AppId
	 * @param Map
	 * @return Map
	 * @throws Exception
	 */
//	public static Map<String, Object> decByAppId(Map params) throws Exception {
//
//		Map<String, Object> paramBody = new HashMap<>();
//		String appId = String.valueOf(params.get("appId"));
//
//		String appKey = MCConstants.SCM_APPKEY;
//		String name = "公司名称";
//		String mrName = "编码";
//
//		JSONObject newJsonObject;
//		// 解密body
//		if (params.containsKey("body")) {
//			String body = String.valueOf(params.get("body"));// JSON.toJSONString(params.get("body"));
//			if (!StringUtils.isEmpty(body)) {
//				try {
//					String decryptBody = DESUtil.decryptString(body, appKey);
//					paramBody.put("param", decryptBody);
//					paramBody.put("mrName", mrName);
//					paramBody.put("code", ScmConstant.SUC_CODE);
//				} catch (Exception e) {
//					// sendFail(response, "body解析失败！");
//					e.printStackTrace();
//					paramBody.put("err", e.getMessage());
//
//				}
//			}
//		}
//
//		return paramBody;
//	}
}
