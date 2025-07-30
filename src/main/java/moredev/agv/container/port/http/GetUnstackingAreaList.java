package moredev.agv.container.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.container.BussContainer;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 
 * @Title 获取仓库/库区/库位/工作中心列表
 * @description 获取仓库/库区/库位/工作中心列表
 * @ClassName GetUnstackingAreaList.java
 * @author mkc
 * @version 1.0 developer 2023年6月15日 上午11:32:34 created
 * @see GetUnstackingAreaList.java
 * @since 2023年6月15日 上午11:32:34
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class GetUnstackingAreaList implements IHttpService<Object> {
	private final Logger log = LoggerFactory.getLogger(This.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
    	Map<String,Object> resMap = new HashMap<>();
		try {
			String paramJson = context.parseRequestBodyAsJson();
			log.error("===============获取仓库/库区/工作中心列表入参：" + paramJson);
			Map<String,Object> paramMap = JsonKit.jsonToMap(paramJson, String.class, Object.class);
			BussContainer bussContainer = new BussContainer();
			resMap = bussContainer.getUnstackingAreaList(paramMap);
			if(ResponseCode.SERVER_ERROR.getCode().equals(resMap.get("code"))) {
				resMap.put("msg",resMap.get("msg"));
			}
			return resMap;
		}catch(Exception e) {
			log.error("获取仓库/库区/库位/工作中心列表异常:",e);
			return Result.fail("获取仓库/库区/库位/工作中心列表异常:" + e.getMessage());
		}
	}

}
