package com.more.mes.base.kanbanconfig.func;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


import org.json.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.kanban.KanbanConfig;
import com.more.buss.db.kanban.KanbanConfigDetail;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.base.kanbanconfig.BussKanBanConfig;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.configinfo.applicationconfiguration.kanbanconfig.model.vo.HeadUser;


/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月16日 上午9:20:20
 * @description 
 */
@RestController
@RequestMapping("/webmvc/api/kanbanconfig")
public class KanBanConfigController {
	
	/**  
	* @Title: queryArealistByItem  
	* @Description: 获取区域编码的下拉框
	* @param @param areaType
	* @param @param dataAuth
	* @param @return    参数  
	* @return SelectorDataSourceVo    返回类型  
	* @throws  
	*/  
	@PostMapping("/arealist")
	@ResponseBody
    public List<SelectorDataSourceVo> queryArealistByItem() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();

		String areaType = data.optString("areaType");
		BussKanBanConfig buss = new BussKanBanConfig();
		List<SelectorDataSourceVo> selectorDataSourceVos = buss.queryArealistByItem(areaType, dataAuth);
		return selectorDataSourceVos;
	}
	
	/**  
	* @Title: queryWmsArealistByItem  
	* @Description: 获取区域编码的下拉框
	* @param @param dataAuth
	* @param @return    参数  
	* @return SelectorDataSourceVo    返回类型  
	* @throws  
	*/  
	@PostMapping("/wmslist")
	@ResponseBody
    public List<SelectorDataSourceVo> queryWmsArealistByItem() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		BussKanBanConfig buss = new BussKanBanConfig();
		List<SelectorDataSourceVo> selectorDataSourceVos = buss.queryWmsArealistByItem(dataAuth);
		return selectorDataSourceVos;
	}
	
	/**
	 * 
	 * @Title: kanbanConfigInfo 
	 * @author cgc
	 * @date 2022年10月31日下午8:11:55
	 * @Description:根据ID查询看板配置信息
	 */
	@GetMapping("/info/{exemId}")
	@ResponseBody
    public KanbanConfig kanbanConfigInfo(@PathVariable("exemId") String exemId) {
        return BussKanBanConfig.queryKanbanConfigInfoById(exemId);
	}
	
	/**
	 * 
	 * @Title: getKanbanConfigDetail 
	 * @author cgc
	 * @date 2022年10月31日下午8:08:47
	 * @Description: 根据看板配置code查找看板配置明细
	 */
	@PostMapping("/detailinfo")
	@ResponseBody
	public List<KanbanConfigDetail> getKanbanConfigDetail() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String exemId = data.optString("exemId");
		List<KanbanConfigDetail> kanbanConfigDetails = BussKanBanConfig.queryKanbanConfigDetailById(exemId);
		return kanbanConfigDetails;
	}
	
	/**
	 * 
	 * @Description:根据传入类型及ID获取车间名称或仓库名称
	 * @author hqj
	 * @date 2023年1月9日 上午10:10:11
	 * @return
	 */
	@PostMapping("/getAreaName")
	@ResponseBody
	public Map<String, String> getAreaName() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String areaType = data.optString("areaType");
//		JSONArray areaTypeJa = data.optJSONArray("areaType");
//		String areaType = "";
//		if (null != areaTypeJa) {
//			areaType = areaTypeJa.getString(0);
//		}
		String areaId = data.optString("areaId");
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> result = new HashMap<String, String>();
		if ("3".equals(areaType)) {
			WmsArea wmsArea = daoSupport.find(areaId, WmsArea.class);
			result.put("areaName", wmsArea.getAreaName());
		} else {
			CoArea coArea = daoSupport.find(areaId, CoArea.class);
			result.put("areaName", coArea.getAreaName());
		}

		return result;
	}

	/**
	 * 
	 * @Title: headUserInfo 
	 * @author cgc
	 * @date 2022年10月31日下午8:05:07
	 * @Description: 根据用户名查找系统用户信息
	 */
	@GetMapping("/headuser/{nameUserVal}")
	@ResponseBody
    public HeadUser headUserInfo(@PathVariable("nameUserVal") String nameUserVal) {
        return BussKanBanConfig.queryHeadUserByName(nameUserVal);
	}
}
