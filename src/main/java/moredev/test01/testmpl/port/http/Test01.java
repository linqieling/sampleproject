
package moredev.test01.testmpl.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import java.util.HashMap;
import java.util.Map;

import com.more.fw.api.exception.CustomHttpResponseException;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 林桂辉
 * 2024-01-16
 */
public class Test01 implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String jsonStr = context.parseRequestBodyAsJson();
		Map paramMap = JsonKit.jsonToMap(jsonStr, String.class, Object.class);
		String dataAuth = StrKit.toString(paramMap.get("dataAuth")); 
		try {
			int a=1/0;
		} catch (Exception e) {
			// TODO: handle exception
			Map resMap = new HashMap();
			resMap.put("code", "500");
			resMap.put("result", "NG");
			resMap.put("msg", e.getMessage());
			resMap.put("data", null);
			throw new CustomHttpResponseException(resMap);
		}
		return null;
	}

}
