package com.more.mes.base.wms.outstock.func;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.wms.outstock.BussOutStock;

/**
 * 
 * 销售发货接口
 *
 *
 */
@RestController
@RequestMapping("/webmvc/api/wms/outstock/salesShipmentConterller")
public class SalesShipmentConterller {
	
	
	/**
	 * 查询盘点看板数据
	 * @param map
	 * @return
	 */
	@PostMapping("/getWmsDocTypeInfo")
	@ResponseBody
	public Response getLineKbGetInfo(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String docType = StrKit.toString(map.get("docType"));
		String dataAuth = userPrincipal.getDataAuth();
		return Result.success(BussOutStock.getWmsDocTypeInfo(docType, dataAuth));
	}
}
