
package moredev.agv.agvinfo.web.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.web.service.AGVOutContainerService;
import net.bytebuddy.implementation.bind.annotation.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 *
 * @Title AGV容器出库配送逻辑
 * @description AGV容器出库配送逻辑
 * @ClassName AGVOutContainerIHttp.java
 * @author ningyj
 * @version 1.0 developer 2023年7月3日 上午9:16:14 created
 * @see AGVOutContainerService.java
 * @since 2023年7月3日 上午9:16:14
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class AGVOutContainerIHttp implements IHttpService<Object> {

	private final Logger log = LoggerFactory.getLogger(This.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		try {
			String paramJson = context.parseRequestBodyAsJson();
			log.error("===============AGV容器出库配送：" + paramJson);
			Map<String,Object> paramMap = JsonKit.jsonToMap(paramJson, String.class, Object.class);
			AGVOutContainerService agvOutContainerService = new AGVOutContainerService();
			Object type = paramMap.get("type");
			Object toOutId = paramMap.get("toOutId");
			Object itemCodeId = paramMap.get("itemCodeId");
			Object num = paramMap.get("num");
			if (StrKit.isNotBlank(type) && StrKit.isNotBlank(toOutId) && StrKit.isNotBlank(itemCodeId) && StrKit.isNotBlank(num)) {
				String typeParams = String.valueOf(type);
				String toOutIdParams = String.valueOf(toOutId);
				String itemCodeIdParams = String.valueOf(itemCodeId);
				int numParams = Integer.valueOf(String.valueOf(num));
				Map<String, Object> resMap = agvOutContainerService.outDelivery(typeParams, toOutIdParams, itemCodeIdParams, numParams);
				if(ResponseCode.SERVER_ERROR.getCode().equals(resMap.get("code"))) {
					resMap.put("msg", resMap.get("msg"));
				}
				return resMap;
			} else {
				log.error("参数异常");
				return Result.fail("AGV容器出库配送参数异常:originSn");
			}
		}catch(Exception e) {
			return Result.fail("AGV容器出库配送异常:" + e.getMessage());
		}
	}

}
