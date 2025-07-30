package com.more.mes.util.desutils.sign.secure.sign;

import java.util.*;

public class SignUtils {

    /**
	 *
	 * 把数组所有元素排序，并按照“参数=参数值”的模式用“@param separator”字符拼接成字符串
	 * 
	 * @param parameters 参数
	 * @return 去掉空值与签名参数后的新签名，拼接后字符串
	 */
	public static String parameterText(Map parameters) {
		return parameterText(parameters, "&");

	}

	/**
	 *
	 * 把数组所有元素排序，并按照“参数=参数值”的模式用“@param separator”字符拼接成字符串
	 * 
	 * @param parameters 参数
	 * @param separator  分隔符
	 * @return 去掉空值与签名参数后的新签名，拼接后字符串
	 */
	public static String parameterText(Map parameters, String separator) {
		return parameterText(parameters, separator, "signature", "sign", "key", "sign_type");
	}

	/**
	 *
	 * 把数组所有元素排序，并按照“参数=参数值”的模式用“@param separator”字符拼接成字符串
	 * 
	 * @param parameters 参数
	 * @param separator  分隔符
	 * @param ignoreKey  需要忽略添加的key
	 * @return 去掉空值与签名参数后的新签名，拼接后字符串
	 */
	public static String parameterText(Map parameters, String separator, String... ignoreKey) {
		return parameterText(parameters, separator, true, ignoreKey);
	}

	/**
	 *
	 * 把数组所有元素排序，并按照“参数=参数值”的模式用“@param separator”字符拼接成字符串
	 * 
	 * @param parameters      参数
	 * @param separator       分隔符
	 * @param ignoreNullValue 需要忽略NULL值
	 * @param ignoreKey       需要忽略添加的key
	 * @return 去掉空值与签名参数后的新签名，拼接后字符串
	 */
	public static String parameterText(Map parameters, String separator, boolean ignoreNullValue, String... ignoreKey) {
		if (parameters == null) {
			return "";
		}
		StringBuffer sb = new StringBuffer();
		if (null != ignoreKey) {
			Arrays.sort(ignoreKey);
		}
		// TODO 已经排序好处理
		if (parameters instanceof SortedMap) {
			for (Map.Entry<String, Object> entry : (Set<Map.Entry<String, Object>>) parameters.entrySet()) {
				Object v = entry.getValue();
				if (null == v || "".equals(v.toString().trim())
						|| (null != ignoreKey && Arrays.binarySearch(ignoreKey, entry.getKey()) >= 0)) {
					continue;
				}
				sb.append(entry.getKey()).append("=").append(v.toString().trim()).append(separator);
			}
			if (sb.length() > 0 && !"".equals(separator)) {
				sb.deleteCharAt(sb.length() - 1);
			}
			return sb.toString();

		}

		// TODO 未排序须处理
		List<String> keys = new ArrayList<String>(parameters.keySet());
		// 排序
		Collections.sort(keys);
		for (String k : keys) {
			String valueStr = "";
			Object o = parameters.get(k);
			if (ignoreNullValue && null == o) {
				continue;
			}
			if (o instanceof String[]) {
				String[] values = (String[]) o;

				for (int i = 0; i < values.length; i++) {
					String value = values[i].trim();
					if ("".equals(value)) {
						continue;
					}
					valueStr += (i == values.length - 1) ? value : value + ",";
				}
			} else {
				valueStr = o.toString();
			}
			if (null == valueStr || "".equals(valueStr.toString().trim())
					|| (null != ignoreKey && Arrays.binarySearch(ignoreKey, k) >= 0)) {
				continue;
			}
			sb.append(k).append("=").append(valueStr).append(separator);
		}
		if (sb.length() > 0) {
			sb.deleteCharAt(sb.length() - 1);
		}
		return sb.toString();
	}
}
