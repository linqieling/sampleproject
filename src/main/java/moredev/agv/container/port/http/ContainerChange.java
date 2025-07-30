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

import java.util.Map;

/**
 * 
 * @Title AGV-容器更换
 * @description AGV-容器更换
 * @ClassName ContainerChange.java
 * @author mkc
 * @version 1.0 developer 2023年6月6日 下午3:11:21 created
 * @see ContainerChange.java
 * @since 2023年6月6日 下午3:11:21
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class ContainerChange implements IHttpService<Object> {
	private final Logger log = LoggerFactory.getLogger(This.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		try {
			String paramJson = context.parseRequestBodyAsJson();
			log.error("===============容器更换入参：" + paramJson);
			Map<String,Object> paramMap = JsonKit.jsonToMap(paramJson, String.class, Object.class);
			BussContainer bussContainer = new BussContainer();
			Map<String, Object> resMap = bussContainer.bind(paramMap,1);
			if(ResponseCode.SERVER_ERROR.getCode().equals(resMap.get("code"))) {
				resMap.put("msg",resMap.get("msg"));
			}
			return resMap;
		}catch(Exception e) {
			log.error("容器更换异常:",e);
			return Result.fail("容器更换异常:" + e.getMessage());
		}
	}
}
