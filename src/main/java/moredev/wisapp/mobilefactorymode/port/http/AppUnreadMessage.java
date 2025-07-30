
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
  * 工厂用户未读消息数接口
 * @author 李长斌
 * 2023-08-23
 */
public class AppUnreadMessage implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		Map<String, Object> map = new HashMap<String, Object>();
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		
		String dataAuth =StrKit.toString(requestMap.get("dataAuth"));
		String loginName = StrKit.toString(requestMap.get("loginName"));
		List<Map<String, Object>> listMaps = new ArrayList<Map<String, Object>>();
		try {
			
			listMaps = dataBaseUtils.getUnreadMessage(loginName, dataAuth);
			map.put("unreadMessage", listMaps);
		} catch (Exception e) {
			logging.error("工厂用户未读消息数接口异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("工厂用户未读消息数接口")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
		return Result.success(map);
	}

}
