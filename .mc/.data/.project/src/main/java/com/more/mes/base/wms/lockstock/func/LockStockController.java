package com.more.mes.base.wms.lockstock.func;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.wms.lockstock.BussLockStock;
import com.more.mes.base.wms.lockstock.vo.LockStockAnalysisVo;

/**
 * 
 * @Title 齐套管理
 * @description 齐套管理
 * @ClassName LockStockController.java
 * @author mkc
 * @version 1.0 developer 2023年4月3日 下午2:23:55 created
 * @see LockStockController.java
 * @since 2023年4月3日 下午2:23:55
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@RestController
@RequestMapping("/webmvc/api/lockstock")
public class LockStockController {
	
	/**
	 * 获取齐套分析列表
	 * @return
	 */
	@PostMapping("/getAnalysisList")
	@ResponseBody
	public Response getAnalysisList() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		JSONArray moNumber = data.getJSONArray("moNumber");
		String setStatus = data.optString("setStatus");
		String setPriority = data.optString("setPriority");
		JSONArray whCode = data.getJSONArray("whCode");
		List<LockStockAnalysisVo> lockStockAnalysisList = new BussLockStock().getAnalysisList(dataAuth,moNumber,setStatus,setPriority,whCode);
		return Result.success(lockStockAnalysisList);
	}
	
	/**
	 * 齐套分析锁定	
	 * @return
	 */
	@PostMapping("/lock")
	@RepeatSubmit
	@ResponseBody
	public Response lock() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		JSONArray projectIds = data.getJSONArray("projectIds");
		JSONArray itemInfos = data.getJSONArray("itemInfos");
		return new BussLockStock().lock(dataAuth,userId,projectIds,itemInfos);
	}
	
	/**
	 * 齐套分析解锁	
	 * @return
	 */
	@PostMapping("/unlock")
	@RepeatSubmit
	@ResponseBody
	public Response unlock() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		JSONArray docNoStr = data.getJSONArray("docNoStr");
		JSONArray docStr = data.getJSONArray("docStr");
		JSONArray itemCodeStr = data.getJSONArray("itemCodeStr");
		return new BussLockStock().unlock(dataAuth,userId,docNoStr,docStr,itemCodeStr);
	}
}
