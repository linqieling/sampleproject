package com.more.mes.util.resolve;

import org.json.JSONObject;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.common.tools.StrKit;

/**
 * @Description:数据解析工具类
 * @version 1.0
 * @author hqj
 * @date 2022年8月23日 下午2:00:58
 */
public class DataResolveUtil {
	/**
	 * 
	 * @Description:对Post接口数据进行获取并根据paramKey对不允许为空的数据进行非空判断
	 * 返回体中的code 为-1时，表示参数为
	 * @author hqj
	 * @date 2022年8月23日 下午2:47:43
	 * @param context
	 * @param paramKey
	 * @return
	 */
	public static JSONObject resolvePostData(ModelRequestContext context,String ...paramKey) {
		String dataJSON = context.getRequestPostData();
		JSONObject result = new JSONObject();
		JSONObject jsonObject = null;
		if(StrKit.isNotBlank(dataJSON)) {
			jsonObject = new JSONObject(dataJSON);
		}else {
			result.put("code", "-1");
			result.put("msg", "参数不能为空");
			return result;
		}
		for (int i = 0; i < paramKey.length; i++) {
			if(StrKit.isBlank(jsonObject.optString(paramKey[i]))) {
				result.put("code","-1");
				result.put("msg",paramKey[i]+"不能为空");
				return result;
			}
		}
		result.put("code","0");
		result.put("data",jsonObject);
		return result;
	}
}

