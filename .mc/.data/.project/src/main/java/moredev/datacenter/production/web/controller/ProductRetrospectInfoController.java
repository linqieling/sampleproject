package moredev.datacenter.production.web.controller;

import org.springframework.web.bind.annotation.GetMapping;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.PagingResultVo;

import moredev.datacenter.production.dao.MoProTraceDao;
import moredev.datacenter.production.model.entity.ViewScMoProcessInfo;
import moredev.datacenter.production.service.ProductRetrospectService;

/**
 *
 * @author 周晓梅 2023-03-07
 */
@RestController
@RequestMapping("/webmvc/api/production/web/")
public class ProductRetrospectInfoController {
	@Autowired
	private ProductRetrospectService productRetrospectService;
	/**
	 * 测试请求
	 * 
	 * @return
	 */
	@GetMapping("/getTrackingMoSnInfo1")
	public Response getTrackingMoSnInfo1() {
		return Result.success();
	}

	/**
	 * @Description: 获取同一制令单的产品信息
	 * @param @param request
	 * @param @param moNumber 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月10日
	 */
	@PostMapping("/getTrackingMoSnInfo")
	@ResponseBody
	public Map getTrackingMoSnInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sameLotSnInfoInfoPagingResultVo = new PagingResultVo<Map<String, Object>>();
		String dataAuth1 = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String proSn = (String) map.get("proSnVal");
		String moNumber = (String) map.get("moNumberVal");
		String dataAuth = (String) map.get("dataAuthVal");
		int offset = (int) map.get("tableSameLotSnoffset");
		int limit = (int) map.get("tableSameLotSnlimit");
		//List<Map<String, Object>> baseInfo = BussItemTrace.getItemBaseInfo(itemSn, dataAuth);
		/*
		 * if(baseInfo.size() == 0) { throw new
		 * ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.
		 * getMessageSource().getProText("未获取到物料基本信息和同批次物料", "default_module")); }
		 */
		Pager pager = Pager.byPage(offset, limit);
		pagingResult = MoProTraceDao.getLotSnMsg(proSn,moNumber, dataAuth, pager);
		BeanUtils.copyProperties(pagingResult, sameLotSnInfoInfoPagingResultVo);
		sameLotSnInfoInfoPagingResultVo.setTotal(pagingResult.getTotalRecord());
		resultMap.put("code", "200");
		resultMap.put("sameLotSnInfo", sameLotSnInfoInfoPagingResultVo);
		//resultMap.put("baseInfo", baseInfo.get(0));
		return resultMap;

	}
	

	/**
	 * @Description: 获取产品信息的基本信息
	 * @param @param request
	 * @param @param proSn 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月11日
	 */
	@PostMapping("/getProSnBaseInfo")
	@ResponseBody
	public Map getProSnBaseInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> tableProSnBasePagingResultVo = new PagingResultVo<Map<String, Object>>();
		String dataAuth1 = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String proSn = (String) map.get("proSnVal");
		String dataAuth = (String) map.get("snDataAuthVal");
		int offset = (int) map.get("tableProSnBaseoffset");
		int limit = (int) map.get("tableProSnBaselimit");
		List<Map<String,Object>> baseInfo = MoProTraceDao.getProSnMsg(proSn,dataAuth);
		if(baseInfo.size() == 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("未获取到产品SN的基本信息", "default_module")); 
		}else {		
			resultMap.put("code","200");
			resultMap.put("baseInfo", baseInfo.get(0));
			return resultMap;
		}
	}	
		
	/**
	 * @Description: 获取产品的--制程tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @author zxm
	 * @date 2023年3月17日
	 */
	@PostMapping("/getProcessTabInfo")
	@ResponseBody
	public Result getProcessTabInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map<String, Object>> getProcessList = MoProTraceDao.getProcessTabList(proSn,dataAuth);
		return Result.success("success", getProcessList);
	}
	
	/**
	 * @Description: 获取产品的--制程tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @author zxm
	 * @date 2023年3月30日
	 */
	@PostMapping("/getProcessTabInfo1")
	@ResponseBody
	public Result getProcessTabInfo1() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<ViewScMoProcessInfo> viewScMoProcessInfos = productRetrospectService.getProcessTabList1(proSn,dataAuth);
		return Result.success("success", viewScMoProcessInfos);
	}
	
	
	/*
	@PostMapping("/getProcessTabInfo1")
	@ResponseBody
	public Map getProcessTabInfo1(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> tableGroupPagingResultVo = new PagingResultVo<Map<String, Object>>();
		String dataAuth1 = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String proSn = (String) map.get("proSnVal");
		String dataAuth = (String) map.get("snDataAuthVal");
		int offset = (int) map.get("tableGroupoffset");
		int limit = (int) map.get("tableGrouplimit");
		
		Pager pager = Pager.byPage(offset, limit);
		pagingResult = MoProTraceDao.getProcessTab(proSn,dataAuth, pager);
		BeanUtils.copyProperties(pagingResult, tableGroupPagingResultVo);
		tableGroupPagingResultVo.setTotal(pagingResult.getTotalRecord());
		resultMap.put("code", "200");
		resultMap.put("tableGroupInfo", tableGroupPagingResultVo);
		//resultMap.put("baseInfo", baseInfo.get(0));
		return resultMap;

	}*/

	/**
	 * @Description:获取产品的--人员tab页信息数据
	 * @author zxm
	 * @date 2023年3月27日 上午10:59:50
	 * @return
	 */
	@PostMapping("/getEmpTabInfo")
	@ResponseBody
	public Result getEmpTabInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String moNumber = data.optString("moNumberVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map<String, Object>> getEmpDutyList = MoProTraceDao.getEmpDutyTabList(moNumber,dataAuth);
		return Result.success("success", getEmpDutyList);
	}
	
	/**
	 * @Description: 获取产品的--物料tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月27日
	 */
	
	@PostMapping("/getItemTabInfo")
	@ResponseBody
	public Result getItemTabInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map<String, Object>> getItemList = MoProTraceDao.getItemTabList(proSn,dataAuth);
		return Result.success("success", getItemList);
	}
	
	
	/**
	 * @Description: 获取产品的--质量tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月27日
	 */
	@PostMapping("/getInspectionTabInfo")
	@ResponseBody
	public Result getInspectionTabInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map> getInspectionList = new ArrayList<Map>();
		List<Map<String, Object>> resList = MoProTraceDao.getInspectTabList(proSn,dataAuth);
		getInspectionList.addAll(resList);
		resList = MoProTraceDao.getFAIInspectList(proSn,dataAuth);
		getInspectionList.addAll(resList);
		
		return Result.success("success", getInspectionList);
	}
	
	
	/**
	 * @Description: 获取产品的--维修tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月27日
	 */
	@PostMapping("/getRepairTabInfo")
	@ResponseBody
	public Result getRepairTabInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map<String, Object>> getRepairList = MoProTraceDao.getRepairInfo(proSn,dataAuth);
		
		return Result.success("success", getRepairList);
	}

	
	/**
	 * @Description: 获取产品的--设备tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月27日
	 */
	@PostMapping("/getDeviceInfo")
	@ResponseBody
	public Result getDeviceInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map<String, Object>> getDeviceList = MoProTraceDao.getDeviceInfo(proSn,dataAuth);
		if(getDeviceList.size() == 0) {
			getDeviceList = MoProTraceDao.getFeederInfo(proSn,dataAuth);
		}		
		return Result.success("success", getDeviceList);
	}
	
	/**
	 * @Description: 获取产品的--关键件tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月27日
	 */
	@PostMapping("/getKeypInfo")
	@ResponseBody
	public Result getKeypInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map<String, Object>> getKeypList = MoProTraceDao.getKeypInfo(proSn,dataAuth);
		return Result.success("success", getKeypList);
	}
	
	/**
	 * @Description: 获取产品的--辅料制具tab页信息数据
	 * @param @param request
	 * @param @param proSn 参数
	 * @return void 返回类型
	 * @author zxm
	 * @date 2023年3月27日
	 */
	@PostMapping("/getItemToolInfo")
	@ResponseBody
	public Result getItemToolInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String proSn = data.optString("proSnVal");
		String dataAuth = data.optString("snDataAuthVal");
		List<Map<String, Object>> getItemToolList = MoProTraceDao.getItemToolInfo(proSn,dataAuth);
		return Result.success("success", getItemToolList);
	}
	
}
