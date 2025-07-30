package com.more.mes.base.wms.outmoinfo.func;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.wms.outmoinfo.BussSeqInfo;
import com.more.mes.base.wms.outmoinfo.vo.PrepareIntervalVo;

import moredev.configinfo.outmoinfo.model.entity.WmsOutMoInfo;

/**
 * 
 * @Title 时序备料
 * @description 时序备料
 * @ClassName OutMoInfoController.java
 * @author mkc
 * @version 1.0 developer 2023年4月11日 上午11:16:43 created
 * @see OutMoInfoController.java
 * @since 2023年4月11日 上午11:16:43
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@RestController
@RequestMapping("/webmvc/api/outmoinfo")
public class OutMoInfoController {
	
	/**
	 * 获取时序备料物料间隔
	 * @return
	 */
	@PostMapping("/getPrepareInterval")
	@ResponseBody
	public Response getPrepareInterval() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String modelCode = data.optString("modelCode");
		String planQty = data.optString("planQty");
		String stepCode = data.optString("stepCode");
		String totalQty = data.optString("totalQty");
		PrepareIntervalVo prepareInterval = new BussSeqInfo().getPrepareInterval(modelCode,planQty,totalQty,stepCode,dataAuth);
		return Result.success(prepareInterval);
	}
	
	/**
	 * 保存时序备料
	 * @return
	 */
	@PostMapping("/savePrepareInterval")
	@RepeatSubmit
	@ResponseBody
	public Response savePrepareInterval(@RequestBody WmsOutMoInfo wmsOutMoInfo) {
		return new BussSeqInfo().savePrepareInterval(wmsOutMoInfo);
	}
	
	
	/**
	 * 维护时序备料信息(1启用,2暂停,3关结)
	 * @return
	 */
	@PostMapping("/optPrepareInterval")
	@RepeatSubmit
	@ResponseBody
	public Response optPrepareInterval() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		JSONArray arryIds = data.getJSONArray("arryIds");
		String opType = data.optString("opType");
		return new BussSeqInfo().optPrepareInterval(arryIds,opType);
	}
}
