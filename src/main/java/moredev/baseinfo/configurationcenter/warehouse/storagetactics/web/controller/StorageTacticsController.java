package moredev.baseinfo.configurationcenter.warehouse.storagetactics.web.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.warehouse.storagetactics.service.BussStorageTactics;
import moredev.baseinfo.configurationcenter.warehouse.storagetactics.service.StorageTacticsService;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;






@RestController
@RequestMapping("/webmvc/api/configurationCenter/storagetatics")
public class StorageTacticsController {

	/**
	 * 
	 * @Description:校验是否存在有效的相同
	 * @author hqj
	 * @date 2022年10月12日 上午11:54:24
	 * @return
	 */
	@PostMapping("/isExist")
	@ResponseBody
	public Result<Boolean> isExist() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		StorageTacticsService storageTacticsService = new StorageTacticsService();
		JSONObject data = new JSONObject(requestPostData);
		String controlType = data.optString("controlType"); // 管控类型
		String areaId = data.optString("areaId"); // 存储位置（仓库编码）
		boolean isExist = storageTacticsService.isStorageTacticsExist(controlType, areaId, dataAuth);

		return Result.success(isExist);
	}

	/**
	 * 
	 * @Description:校验是否存在有效的相同
	 * @author hqj
	 * @date 2022年10月12日 上午11:54:24
	 * @return
	 */
	@PostMapping("/getChildrendIds")
	@ResponseBody
	public Result<List<Object>> getChildrendIds() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		StorageTacticsService storageTacticsService = new StorageTacticsService();
		JSONObject data = new JSONObject(requestPostData);
		String areaId = data.optString("areaId");
		List<Object> tmpAreaId = new ArrayList<Object>();
		tmpAreaId.add(areaId);
		// 存储位置（仓库Id）
		List<Object> idList = storageTacticsService.getIdListByParentId(tmpAreaId);
		if (!idList.contains((Object) areaId)) {
			idList.add(areaId);
		}
		return Result.success(idList);
	}

	/**
	 * 
	 * @Description:校验除指定数据之外是否存在有效的相同
	 * @author hqj
	 * @date 2022年10月12日 上午11:54:24
	 * @return
	 */
	@PostMapping("/isElseExist")
	@ResponseBody
	public Result<Boolean> isElseExist() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		StorageTacticsService storageTacticsService = new StorageTacticsService();
		JSONObject data = new JSONObject(requestPostData);
		String controlType = data.optString("controlType"); // 管控类型
		String areaSn = data.optString("areaSn"); // 存储位置 （仓库编码）
		String storageTacticsId = data.optString("storageTacticsId"); // 仓库存储策略ID
		boolean isExist = storageTacticsService.isStorageTacticsExist(controlType, areaSn, storageTacticsId, dataAuth);

		return Result.success(isExist);
	}
	@PostMapping("/isLegal")
	@ResponseBody
	public Object isLegal(@RequestBody Map<String, Object> map) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		
		
		String controlType = (String) map.get("controlType");// 管控类型
		// 存储位置 （仓库编码）
		String areaId = (String) map.get("areaId");
		List controlValues =(List)map.get("controlValue");
		List itemLots =(List)map.get("itemLot");
		Object [] copyValues=controlValues.stream().map(String::valueOf).toArray(String[]::new);
		Object [] copyLots=controlValues.stream().map(String::valueOf).toArray(String[]::new);
		String[]controlValue=Arrays.copyOf(copyValues, copyValues.length, String[].class);
		String[]itemLot=Arrays.copyOf(copyLots, copyLots.length, String[].class);
		
		
		Map<String, Object> resultMap = new HashMap();
		
		String sql="  SELECT AREA_SN FROM T_WMS_AREA WHERE ID=?";
		WmsArea wmsArea = daoSupport.queryForBean(sql,new Object[] {areaId},WmsArea.class);
		if(wmsArea.getAreaType()!=null && "3".equals(wmsArea.getAreaType())) {
			 resultMap = BussStorageTactics.verifyParentType(wmsArea.getAreaSn(),controlType, dataAuth,controlValue,itemLot);
			if(resultMap.get("isFlag").toString().equals("false") ) {
				return Result.fail(resultMap.get("msg").toString());
			
		}
		
		}
		
		else if(wmsArea.getAreaType()!=null && "2".equals(wmsArea.getAreaType())) {
			resultMap = BussStorageTactics.verifyParentType(wmsArea.getAreaSn(),controlType, dataAuth,controlValue,itemLot);
			if(!(Boolean) resultMap.get("isFlag")) {
				return Result.fail(resultMap.get("msg").toString());
			
		}
			else {
				resultMap= BussStorageTactics.verifysubType(wmsArea.getAreaSn(),"3", controlType, dataAuth, controlValue, itemLot);
				if(!(Boolean) resultMap.get("isFlag")) {
					return Result.fail(resultMap.get("msg").toString());
				
			}
			
		}
		}
		else {
			
				
		 resultMap= BussStorageTactics.verifysubType(wmsArea.getAreaSn(),"3", controlType, dataAuth, controlValue, itemLot);
			if(resultMap.get("isFlag")!=null &&!(Boolean) resultMap.get("isFlag")) {
				return Result.fail(resultMap.get("msg").toString());
				
			
		}
		
	
		}
		
		return Result.success(resultMap);
	

}
		
}

