
package com.more.mes.test;
 
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.redis.core.RedisTemplate;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.common.tools.ClassKit; 

/**
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * 
 * @desc 金蝶云星空调用此接口判断与SCADA连接是否成功
 */
public class KingdeeLoginInterface implements IHttpService<Map<String, Object>> {
 
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public Map<String, Object> exeFunc(IHttpServiceContext context) {
		String GET_BEAN_METHOD = "com.more.fw.core.context.ApplicationContextRegister.getBean";
		RedisTemplate<String, Object> redisTemplate = ClassKit.invoke(GET_BEAN_METHOD, new Object[] { "extRedisTemplate" });
		redisTemplate.opsForValue().set("n2base:test:token_timeout", "vvv");
		Map<String, Object> dataMap = new LinkedHashMap();
		Map<String, Object> dataMap2 = new LinkedHashMap();
		// KingdeeLogin kingdeeLogin = new KingdeeLogin();

		// try {
		//KingdeeLogin kingdeeLogin;
		String kingdeel = context.parseRequestBodyAsJson();
	//try {
	//		kingdeeLogin = JsonKit.fromJson(kingdeel, KingdeeLogin.class);
	//	} catch (IOException e) {
	///		// TODO Auto-generated catch block
	//		e.printStackTrace();
	//	}
		//KingdeeLogin kingdeeLogin1 = context.parseRequestBodyJsonAsBean(KingdeeLogin.class);
		// String xxx =context.parseRequestBodyAsJson();
		/*
		 * String Authorization = kingdeeLogin.getAuthorization(); if
		 * (StrKit.isBlank(Authorization)) { dataMap.put("Result",
		 * "Authorization 参数不能为空"); } else { dataMap2.put("Ret", 0);
		 * dataMap2.put("Tocken", "sklsdjlsf"); dataMap.put("Result", dataMap2);
		 * 
		 * }
		 */
		// } catch (Exception e) {
		// TODO: handle exception
		// dataMap.put("kingdeeLogin", kingdeeLogin);
		// dataMap.put("Result", "接口异常："+e);
		// }
		dataMap.put("Result", kingdeel);
		return dataMap;
	}

}
