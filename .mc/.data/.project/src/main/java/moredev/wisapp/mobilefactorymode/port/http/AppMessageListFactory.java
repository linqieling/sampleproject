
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
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
  * 工厂消息列表接口
 * @author 李长斌
 * 2023-08-23
 */
public class AppMessageListFactory implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		Map<String, Object> map = new HashMap<String, Object>();
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		
		String dataAuth =StrKit.toString(requestMap.get("dataAuth"));
		String loginName = StrKit.toString(requestMap.get("loginName"));
		String type = StrKit.toString(requestMap.get("type"));
		
		try {
			List<Map<String, Object>> mList = new ArrayList<Map<String, Object>>();
			mList = dataBaseUtils.selectMessageList(dataAuth, loginName);
			//筛选出系统消息
			List<Map> systemList = mList.stream().filter(x -> x.get("SENDER") == null).collect(Collectors.toList());
			//筛选出私信消息
			List<Map> privateList = mList.stream().filter(x -> x.get("SENDER") != null).collect(Collectors.toList());
	        
			Map<String, Object> systemMap = new HashMap<String, Object>();
			systemMap.put("MESSAGE_LIST", systemList);
			systemMap.put("TITLE","官方消息");
			systemMap.put("TYPE","0");
			
			Map<String, Object> privateMap = new HashMap<String, Object>();
			privateMap.put("MESSAGE_LIST", privateList);
			privateMap.put("TITLE","私信消息");
			privateMap.put("TYPE","1");
			
			List<Map> infoList = new ArrayList<Map>();
			infoList.add(systemMap);
			infoList.add(privateMap);
			map.put("infoList", infoList);
		} catch (Exception e) {
			logging.error("工厂消息列表接口异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("工厂消息列表接口")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
		return Result.success(map);
	}
}