
package moredev.wisapp.mobilefactorymode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
  * 获取用户基本信息
 * @author 李长斌
 * 2023-08-23
 */
public class AppFactory implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		Map<String, Object> map = new HashMap<String, Object>();
		String dataAuth =StrKit.toString(requestMap.get("dataAuth"));
		String id = StrKit.toString(requestMap.get("userId"));
		try {
			List<Map<String, Object>> listMaps = new ArrayList<Map<String, Object>>();
			listMaps = dataBaseUtils.selectAllAppFactory(dataAuth, id);
			map.put("portraitList", listMaps);
		} catch (Exception e) {
			logging.error("获取用户基本信息接口异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取用户基本信息")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
		
		return Result.success(map);
	}

}
