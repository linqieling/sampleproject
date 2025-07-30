package com.more.mes.util.resolve;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @ClassName: MapKeyToLowerCase
 * @Description: 将map对象的key转为小写
 * @author chs
 * @date 2023年4月3日
 * 
 */
public class MapKeyToUpperCase {
	/**
	 * @Description:将Map的key转为大写
	 * @param @param  orgMap
	 * @param @return 参数
	 * @return Map<String,Object> 返回类型
	 * @author chs
	 * @date 2023年4月3日
	 */
	public static Map<String, Object> upperCaseMap(Map orgMap) {

		Map<String, Object> resultMap = new HashMap<>();
		if (orgMap == null || orgMap.isEmpty()) {
			return null;
		}
		Set<Map.Entry<String, Object>> entrySet = orgMap.entrySet();
		for (Map.Entry<String, Object> entry : entrySet) {
			String key = entry.getKey();
			Object value = entry.getValue();
			resultMap.put(key.toUpperCase(), value);
		}
		return resultMap;
	}

	/**
	 * @Description: 将list<map>的key转为大写
	 * @param @param  orgMapList
	 * @param @return 参数
	 * @return List<Map<String,Object>> 返回类型
	 * @author chs
	 * @date 2023年4月3日
	 */
	public static List<Map<String, Object>> upperCaseMapList(List<Map<String, Object>> orgMapList) {
		List<Map<String, Object>> resMaps = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < orgMapList.size(); i++) {
			Map<String, Object> orgMap = orgMapList.get(i);
			Map<String, Object> resultMap = new HashMap<String, Object>();
			if (orgMap == null || orgMap.isEmpty()) {
				continue;
			}
			Set<Map.Entry<String, Object>> entrySet = orgMap.entrySet();
			for (Map.Entry<String, Object> entry : entrySet) {
				String key = entry.getKey();
				Object value = entry.getValue();
				resultMap.put(key.toUpperCase(), value);
			}
			resMaps.add(resultMap);
		}
		return resMaps;
	}
}
