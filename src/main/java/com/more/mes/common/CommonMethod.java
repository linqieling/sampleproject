package com.more.mes.common;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.scm.ScmSyncUtil;

/**
 * 
 * @ClassName: CommonMethod
 * @Description: N2 4.0公用方法
 * @author wangxiang
 * @date 2022-11-01 10:45:08
 */
public class CommonMethod {

	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * @Description:获取scm-URL
	 * @Param: param
	 * @return:String
	 * @throws UnsupportedEncodingException
	 * @Author: yw
	 * @ChangeLog: 2020-8-17 yyz 创建方法
	 */
	public static String getScmURL(String methodName, String modelName, String dataAuth) {
		String nonceStr = UUID.randomUUID().toString();
		String timestamp = System.currentTimeMillis() / 1000 + "";
		String appId = ScmSyncUtil.getScmAppId(dataAuth);
		Map<String, String> map = new HashMap<>();
		map.put("timestamp", timestamp);
		map.put("nonce_str", nonceStr);
		map.put("app_id", appId);
		map.put("model", modelName);
		map.put("method", methodName);
		String sign = getSignature(ScmSyncUtil.getScmAppKey(dataAuth), map);
		String link = ScmSyncUtil.getScmUrlPrefix(dataAuth) + "?model="
				+ modelName + "&method=" + methodName
				+ "&timestamp=" + timestamp + "&nonce_str=" + nonceStr + "&app_id=" + appId + "&sign=" + sign;
		return link;

	}

	/**
	 * 1、将<key, value>请求参数对按key进行字典升序排序，得到有序的参数对列表N
	 * 2、将列表N中的参数对按URL键值对的格式拼接成字符串，得到字符串T（如：key1=value1&key2=value2），URL键值拼接过程value部分需要URL编码，URL编码算法用大写字母，例如%E8，而不是小写%e8
	 * 3、将应用密钥以app_key为键名，组成URL键值拼接到字符串T末尾，得到字符串S（如：key1=value1&key2=value2&app_key=密钥)
	 * 4、对字符串S进行MD5运算，将得到的MD5值所有字符转换成大写，得到接口请求签名
	 *
	 * @param appKey
	 * @param paramMap
	 * @return
	 * @throws Exception
	 */
	public static String getSignature(String appKey, Map<String, String> paramMap) {
		Map<String, String> sortedParams = new TreeMap<>(paramMap);
		String temp = null;

		StringBuilder baseString = new StringBuilder();
		try {
			for (Entry<String, String> param : sortedParams.entrySet()) {
				temp = param.getKey().trim();
				if ("app_id".equals(temp) || "nonce_str".equals(temp) || "timestamp".equals(temp)
						|| "model".equals(temp) || "method".equals(temp)) {
					baseString.append(temp).append("=").append(URLEncoder.encode(param.getValue(), "UTF-8"))
							.append("&");

				}
			}
			if (baseString.length() > 0) {
				baseString.append("app_key=").append(appKey);
			}

			System.out.println(baseString);

			String sign = getMD5(baseString.toString());
			return sign.toUpperCase();
		} catch (Exception ex) {
			ex.printStackTrace();

			return null;
		}
	}

	// 获取MD5
	public static String getMD5(String stri) {
		char[] hexDigits = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };

		byte[] btInput = stri.getBytes();
		MessageDigest mdInst = null;
		try {
			mdInst = MessageDigest.getInstance("MD5");
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		mdInst.update(btInput);
		byte[] md = mdInst.digest();

		int j = md.length;
		char[] str = new char[j * 2];
		int k = 0;
		for (int i = 0; i < j; i++) {
			byte byte0 = md[i];
			str[(k++)] = hexDigits[(byte0 >>> 4 & 0xF)];
			str[(k++)] = hexDigits[(byte0 & 0xF)];
		}
		return new String(str);
	}
	/**
     * @Description: 获取参数编码vlaue值
     * @Param: vrClass 参数编码
     * @Param: dataAuth 组织机构
     * @Return: queryList：返回value值
     * @Author: wzy
     * @ChangeLog: 2020-2-25 wzy 创建方法
     * 2020-06-17 wzy 创建方法 saveBaseData,getBaseDataAuth
     * 
     */
    public static List<Map<String, Object>> getParameterInfo(String vrClass, String dataAuth) {
        String sql = "SELECT VR_VALUE FROM T_SYS_PARAMETER_INI WHERE 1=1 ";
        Map<String, Object> map = new HashMap<String, Object>();
        if (StringUtils.isNotBlank(vrClass)) {
            sql += " AND VR_CLASS=:vrClass ";
            map.put("vrClass", vrClass);
        }
        if (StringUtils.isNotBlank(dataAuth)) {
            sql += " AND DATA_AUTH=:dataAuth ";
            map.put("dataAuth", dataAuth);
        }
        List<Map<String, Object>> queryList = daoSupport.queryForMapList(sql, map);
        return queryList;
    }
}
