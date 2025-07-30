package moredev.productionctrl.technology.ecnchangemanage.web.controller;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;

import moredev.productionctrl.technology.ecnchangemanage.service.ECNChangeManagSreviceImpl;
/**
 *
 * @author 黄俣昇
 * 2023-03-03
 */
@RestController
@RequestMapping("/webmvc/api/ecnchangemanage")
public class ECNChangeManageController {
	@Autowired
	private ECNChangeManagSreviceImpl ECNChangeManagSreviceImpl;
	/**
	 * 
	 * @return
	 */
	@PostMapping("/getProjectDetails")
	public Object getProjectDetails() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(ECNChangeManagSreviceImpl.getProjectDetails(data));
	}
	
	@PostMapping("/saveEcnInfo")
	@ResponseBody
	public Object saveEcnInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return ECNChangeManagSreviceImpl.saveEcnInfo(data);
	}
	
	@PostMapping("/getEcnItem")
	@ResponseBody
	public Object getEcnItem() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(ECNChangeManagSreviceImpl.getECNItem(data));
	}
	
	@PostMapping("/editEcnInfo")
	@ResponseBody
	public Object editEcnInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return ECNChangeManagSreviceImpl.editECNInfo(data);
	}
	
	@PostMapping("/deleteEcnInfo")
	@ResponseBody
	public Object deleteEcnInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return ECNChangeManagSreviceImpl.deleteECNInfo(data);
	}
	
	@PostMapping("/submitExamine")
	@ResponseBody
	public Object submitExamine() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return ECNChangeManagSreviceImpl.submitExamine(data);
	}
	
	@PostMapping("/examine")
	@ResponseBody
	public Object examine() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return ECNChangeManagSreviceImpl.examine(data);
	}
	
	@PostMapping("/productQuantityStatistics")
	@ResponseBody
	public Object getProQty(@RequestBody Map<String,String> map) {
		String modelCode = map.get("modelCode");
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		int proQty = (int)ECNChangeManagSreviceImpl.getProQty(modelCode,dataAuth);
		int itemQty = (int)ECNChangeManagSreviceImpl.getStockInfo(modelCode,dataAuth);
		int outQty = (int)ECNChangeManagSreviceImpl.getOutInfo(modelCode,dataAuth);
		HashMap<String, Integer> res = MapKit.newHashMap();
		res.put("proQty", proQty);
		res.put("itemQty", itemQty);
		res.put("outQty", outQty);
		return Result.success(res);
	}
	
	
	
	
}
