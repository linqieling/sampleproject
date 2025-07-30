
package moredev.agv.agvinfo.web.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.web.service.AGVInContainerService;
import moredev.agv.agvinfo.web.service.AGVManualSchedulingService;
import moredev.agv.agvinfo.web.service.AGVOutContainerService;
import net.bytebuddy.implementation.bind.annotation.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * @Title 人工调度配送
 * @description 人工调度配送
 * @ClassName AGVManualSchedulingIHttp.java
 * @author ningyj
 * @version 1.0 developer 2023年7月3日 上午9:16:14 created
 * @see AGVManualSchedulingService.java
 * @since 2023年7月3日 上午9:16:14
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class AGVManualSchedulingIHttp implements IHttpService<Object> {

	private final Logger log = LoggerFactory.getLogger(This.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		try {
			String paramJson = context.parseRequestBodyAsJson();
			log.error("===============人工调度配送逻辑：" + paramJson);
			Map<String,Object> paramMap = JsonKit.jsonToMap(paramJson, String.class, Object.class);
			AGVManualSchedulingService agvManualSchedulingService = new AGVManualSchedulingService();
			Object originSn = paramMap.get("originSn");
			Object from = paramMap.get("from");
			Object to = paramMap.get("to");
			Object dataAuth = paramMap.get("dataAuth");
			if (StrKit.isNotBlank(originSn) && StrKit.isNotBlank(from) && StrKit.isNotBlank(to)) {
				String fromS = String.valueOf(from);
				String toS = String.valueOf(to);
				String originS = String.valueOf(originSn);
				String dataAuthS = String.valueOf(dataAuth);
				Map<String, Object> resMap = agvManualSchedulingService.manualScheduling(fromS, toS, originS, dataAuthS);
				if(ResponseCode.SERVER_ERROR.getCode().equals(resMap.get("code"))) {
					resMap.put("msg", resMap.get("msg"));
				}
				return resMap;
			} else {
				log.error("参数异常");
				return Result.fail("人工调度配送参数异常:originSn");
			}
		}catch(Exception e) {
			return Result.fail("人工调度配送异常:" + e.getMessage());
		}
	}

}
