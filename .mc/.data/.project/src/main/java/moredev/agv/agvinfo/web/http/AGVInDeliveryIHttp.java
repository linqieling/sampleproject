
package moredev.agv.agvinfo.web.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.web.service.AGVInContainerService;
import moredev.agv.agvinfo.web.service.AGVInDeliveryService;
import moredev.agv.agvinfo.web.service.AGVOutContainerService;
import net.bytebuddy.implementation.bind.annotation.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * @Title AGV入库配送逻辑
 * @description AGV入库配送逻辑
 * @ClassName AGVInDeliveryIHttp.java
 * @author ningyj
 * @version 1.0 developer 2023年7月3日 上午9:16:14 created
 * @see AGVInContainerService.java
 * @since 2023年7月3日 上午9:16:14
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class AGVInDeliveryIHttp implements IHttpService<Object> {

	private final Logger log = LoggerFactory.getLogger(This.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		try {
			String paramJson = context.parseRequestBodyAsJson();
			log.error("===============AGV入库配送逻辑：" + paramJson);
			Map<String,Object> paramMap = JsonKit.jsonToMap(paramJson, String.class, Object.class);
			AGVInDeliveryService agvInDeliveryService = new AGVInDeliveryService();
			Object originSn = paramMap.get("originSn");
			Object dataAuth = paramMap.get("dataAuth");
			List<String> snList = (ArrayList)paramMap.get("snList");
			if (StrKit.isNotBlank(originSn) && StrKit.isNotBlank(dataAuth)) {
				String s = String.valueOf(originSn);
				String dataAuthS = String.valueOf(dataAuth);
				Map<String, Object> resMap = agvInDeliveryService.inDelivery(s, snList, dataAuthS);
				if(ResponseCode.SERVER_ERROR.getCode().equals(resMap.get("code"))) {
					resMap.put("msg", resMap.get("msg"));
				}
				return resMap;
			} else {
				log.error("参数异常");
				return Result.fail("AGV入库配送参数异常:originSn");
			}
		}catch(Exception e) {
			return Result.fail("AGV入库配送异常:" + e.getMessage());
		}
	}

}
