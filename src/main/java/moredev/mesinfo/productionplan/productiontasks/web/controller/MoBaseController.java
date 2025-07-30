package moredev.mesinfo.productionplan.productiontasks.web.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.mesinfo.productionplan.productiontasks.model.vo.*;
import moredev.mesinfo.productionplan.productiontasks.service.MoBaseService;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRoute;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 制令单信息相关控制类
 * @version 1.0
 * @author hqj
 * @date 2023年2月2日 下午4:23:23
 */
@RestController
@RequestMapping("/webmvc/api/mo/base")
public class MoBaseController {
	
	@Autowired
	private MoBaseService moBaseService;

	/**
	 * 
	 * @Description: 根据产品Id获取物料信息
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/getCoBomInfo")
	@ResponseBody
	public Result getCoBomInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String modelCodeId = data.optString("modelCodeId");
		CoItem coItem = moBaseService.getCoItemByModelCodeId(modelCodeId);
		return Result.success("success", coItem);
	}

	/**
	 * 
	 * @Description: 根据工艺Id获取工艺信息
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/getTechnicsRouteInfo")
	@ResponseBody
	public Result getTechnicsRouteInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String techId = data.optString("techId");
		Map<String, String> resMap = moBaseService.getCoTechnicsRouteGroupStartAndEndByTechId(techId);
		return Result.success("success", resMap);
	}

	/**
	 * 
	 * @Description: 根据工艺Id获取工艺信息
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/getAreaTwoTrackFlag")
	@ResponseBody
	public Result getAreaTwoTrackFlag() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String areaId = data.optString("areaId");
		String res = moBaseService.getAreaTwoTrackFlag(areaId);
		return Result.success("success", res);
	}

	/**
	 * 
	 * @Description: 根据制令单id获取制令单相关信息
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/getMoBaseInfo")
	@ResponseBody
	public Result getMoBaseInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String docId = data.optString("docId");
		String pageType = data.optString("pageType");
		PmMoBase pmMoBase = moBaseService.getMoBaseById(docId);
		Map<String, Object> resMap = new HashMap<String, Object>();
		// 不为查看页面，根据产品id查找工艺
		if(!"3".equals(pageType)) {
			TechnicsService technicsService = new TechnicsService();
			CoTechnicsRoute technicsRoute = technicsService.getTechnicsWithProjectBase(pmMoBase.getModelCodeId(),
					pmMoBase.getProductStep(), pmMoBase.getProductSide(), pmMoBase.getDataAuth());
			if (null != technicsRoute) {
				pmMoBase.setTechId(technicsRoute.getTechId());
			} else {
				pmMoBase.setTechId("");
			}
		}
		//获取工单信息
		PmProjectBase pBase = ServiceFacade.getDaoSupport().find(pmMoBase.getProjectId(),PmProjectBase.class);
		
		String modelCodeId = pmMoBase.getModelCodeId();
		Map<String, String> routeMap = moBaseService.getCoTechnicsRouteGroupStartAndEndByTechId(pmMoBase.getTechId());
		resMap.put("routeMap", routeMap);
		CoBom coBom = moBaseService.getCoBomByModelCodeId(modelCodeId);
		CoItem coItem = moBaseService.getCoItemByModelCodeId(modelCodeId);
		resMap.put("moBase", pmMoBase);
		resMap.put("coBom", coBom);
		resMap.put("coItem", coItem);
		resMap.put("pBase", pBase);
		return Result.success("success", resMap);
	}

	/**
	 * 
	 * @Description: 根据车间Id获取生产设备相关信息
	 * @author hqj
	 * @date 2022年12月5日 上午11:45:38
	 * @return
	 */
	@PostMapping("/getCoDeviceList")
	@ResponseBody
	public Result getCoDeviceList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String areaId = data.optString("areaId");
		String productStep = data.optString("productStep");
		String techId = data.optString("techId");
		List<CoDeviceVo> coDeviceVos = moBaseService.getCoDeviceVoByAreaId(areaId, "2", "6", productStep, techId);
		return Result.success("success", coDeviceVos);
	}

	/**
	 * 
	 * @Description:根据工单ID获取工单bom信息
	 * @author hqj
	 * @date 2023年2月9日 上午9:59:50
	 * @return
	 */
	@PostMapping("/getOnlineBomList")
	@ResponseBody
	public Result getOnlineBomList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String projectId = data.optString("projectId"); // 工单ID
		String productStep = data.optString("productStep"); // 阶别 
		List<PmProjectDetailVo> pmProjectDetailVos = moBaseService.getOnlineBomListByProjectId(projectId,productStep);
		return Result.success("success", pmProjectDetailVos);
	}

	/**
	 * 
	 * @Description:获取轨道类型
	 * @author hqj
	 * @date 2023年2月9日 上午9:59:50
	 * @return
	 */
	@PostMapping("/getTrackType")
	@ResponseBody
	public Object getTrackType() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String areaId = data.optString("areaId");
		return moBaseService.getTrackType(areaId);
	}

	/**
	 * 
	 * @Description:上线日志
	 * @author hqj
	 * @date 2023年2月9日 下午8:28:01
	 * @return
	 */
	@PostMapping("/getMoOnlineLogList")
	@ResponseBody
	public Result getMoOnlineLogList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String moId = data.optString("moId");
		List<PmMoOnlineLogVo> pmMoOnlineLogVos = moBaseService.getMoOnlineLogListByMoId(moId);
		return Result.success("success", pmMoOnlineLogVos);
	}

	/**
	 * modelCodeId 产品料号Id 产品版本 productStep 阶别 productSide 面别
	 * 
	 * @Description:根据产品料号，产品版本，阶别面别获取管控物料信息
	 * @author hqj
	 * @date 2023年2月9日 上午11:59:14
	 * @param xxxx ddddd
	 * @return
	 */
	@PostMapping("/getOnlineItemList")
	@ResponseBody
	public Result getOnlineItemList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String modelCodeId = data.optString("modelCodeId");
		String productStep = data.optString("productStep");
		String productSide = data.optString("productSide");
		List<OnlineItemVo> onlineItemVos = moBaseService.getOnlineItemList(modelCodeId, productStep, productSide);
		return Result.success("success", onlineItemVos);
	}

	/**
	 * 
	 * @Description:获取工序标准工时
	 * @author hqj
	 * @date 2023年2月9日 下午5:36:24
	 * @return
	 */
	@PostMapping("/getStandTimeList")
	@ResponseBody
	public Result getStandTimeList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String moId = data.optString("moId");
		List<StandTimeVo> standTimeVos = moBaseService.getStandTimeList(moId);
		return Result.success("success", standTimeVos);
	}

	@PostMapping("/getEsopInfoList")
	@ResponseBody
	public Result getEsopInfoList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String moId = data.optString("moId");
		String techId = data.optString("techId");
		List<EsopInfoVo> esopInfoVos = moBaseService.getEsopInfoList(moId, techId);
		return Result.success("success", esopInfoVos);
	}

	/**
	 * 
	 * @Description:获取料站表信息
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/getMaterialDetailInfo")
	@ResponseBody
	public Result getMaterialDetailInfo() {
		List<MaterialDetaiVo> materialList = new ArrayList<MaterialDetaiVo>();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String modelCodeId = data.optString("modelCodeId");
		String productSide = data.optString("productSide");
		String deviceSeq = data.optString("deviceSeq");
		String trackType = data.optString("trackType");
		String dataAuth = data.optString("dataAuth");
		String areaId = data.optString("areaId");
		String[] deviceSeqs = deviceSeq.split(",");
		for (int i = 0; i < deviceSeqs.length; i++) {
			List<MaterialDetaiVo> materialDetaiVoList = moBaseService.getLoadpointList(modelCodeId, productSide,
					deviceSeqs[i], trackType, dataAuth, areaId);
			materialList.addAll(materialDetaiVoList);
		}
		return Result.success("success", materialList);
	}

	/**
	 * 
	 * @Description:校验产前确认单
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/checkPrepareDoc")
	@ResponseBody
	public Result checkPrepareDoc() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String modelCodeId = data.optString("modelCodeId");
		String dataAuth = data.optString("dataAuth");
		String res = moBaseService.getCheckRes(modelCodeId, dataAuth);
		return Result.success("success", res);
	}

	/**
	 *
	 * @Description:校验产前确认单
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/checkOnlineMo")
	@ResponseBody
	public Result checkOnlineMo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = data.optString("dataAuth");
		String projectId = data.optString("projectId");
		String areaId = data.optString("areaId");
		String trackType = data.optString("trackType");
		//增加生产阶别
		String productStep = data.optString("productStep");
		//增加设备上线列表
		String deviceVoListJson = data.optString("deviceVoList");
		JSONArray jsonArray = new JSONArray(deviceVoListJson);
		Type coDeviceVoListType = new TypeToken<ArrayList<CoDeviceVo>>() {}.getType();
		List<CoDeviceVo> coDeviceVoList = new Gson().fromJson(jsonArray.toString(), coDeviceVoListType);
		// String res = moBaseService.checkOnlineMo(projectId, areaId, trackType, dataAuth);
		String res = moBaseService.checkOnlineMo(projectId, areaId, trackType, dataAuth, productStep, coDeviceVoList);
		return Result.success("success", res);
	}

	/**
	 * 
	 * @Description:制令单上线
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/saveOnlineMo")
	@RepeatSubmit
	@ResponseBody
	public Object saveOnlineMo(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return moBaseService.saveOnlineMo(userPrincipal, map);
	}

	/**
	 * 
	 * @Description:初始化制令单
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/initMoInfo")
	@ResponseBody
	public Object initMoInfo(@RequestBody List<PmMoBase> moList) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return moBaseService.initMoInfo(userPrincipal, moList);
	}

	/**
	 * 
	 * @Description:获取连续不良信息
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/getBadInfo")
	@ResponseBody
	public Object getBadInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataId = data.optString("dataId");
		String dataAuth = data.optString("dataAuth");
		return moBaseService.getBadInfo(dataId, dataAuth);
	}

	/**
	 * 
	 * @Description:清除不良信息
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/clearGroupErrorSave")
	@ResponseBody
	public Object clearGroupErrorSave(@RequestBody List<LastErrorVo> lastErrorList) {
		return moBaseService.clearGroupErrorSave(lastErrorList);
	}

	/**
	 * 
	 * @Description:校验制令单是否可以被关结
	 * @author wzy
	 * @date 2023年2月13日 下午5:36:24
	 * @return
	 */
	@PostMapping("/checkCloseInfo")
	@ResponseBody
	public Object checkCloseInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataId = data.optString("id");
		return moBaseService.checkCloseInfo(dataId);
	}

	/**
	 * 
	 * @Title: rojectNo
	 * @author cgc
	 * @date 2023年4月17日上午10:38:45
	 * @Description:删除修改对应工单状态
	 */
	@PostMapping("/updateProjectNo")
	@ResponseBody
	public Object updateProjectNo(@RequestBody Map map) {
		String docId = (String) map.get("docId");
		String id = (String) map.get("id");
		moBaseService.updateProjectBase(docId, id);
		return Result.success();
	}

	/**
	 * 根据生产阶别获取线别
	 * 
	 * @return
	 */
	@PostMapping("/getAreaListByStep")
	@ResponseBody
	public Result getAreaListByStep() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String productStep = data.optString("productStep");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<SelectorDataSourceVo> areaList = moBaseService.getAreaListByStep(productStep, dataAuth);
		return Result.success("success", areaList);
	}
	/**
	 * 根据生产阶别获取线别
	 * 
	 * @return
	 */
	@PostMapping("/getAreaListByProductStep")
	@ResponseBody
	public Result getAreaListByProductStep() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String productStep = data.optString("productStep");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<SelectorDataSourceVo> areaList = moBaseService.getAreaListByProductStep(productStep, dataAuth);
		return Result.success("success", areaList);
	}
	/**
	 * 获取工艺参数信息
	 * 
	 * @return
	 */
	@PostMapping("/getTechnicsParam")
	@ResponseBody
	public Result getTechnicsParam() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataId = data.optString("dataId");
		List<TechnicsParamVo> technicsParamList = moBaseService.getTechnicsParam(dataId);
		return Result.success("success", technicsParamList);
	}

	/**
	 * 根据制令单号获取上线制令单信息
	 * 
	 * @return
	 */
	@PostMapping("/getOnlineMoByMoNumber")
	@ResponseBody
	public Result getOnlineMo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String moNumber = data.optString("moNumber");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		PmMoOnline pmMoOnline = moBaseService.getOnlineMoByMoNumber(moNumber, dataAuth);
		return Result.success("success", pmMoOnline);
	}

	/**
	 * 
	 * @Description:根据制令单ID获取工艺信息
	 * @author csj
	 * @date 2023年3月29日 上午9:59:50
	 * @return
	 */
	@PostMapping("/getTechPhotoInit")
	@ResponseBody
	public Result getTechPhotoInit() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		Map<String, Object> techPhoto = moBaseService.getTechPhotoInit(data);
		return Result.success("success", techPhoto);
	}
	
	
	/**
	 * 
	 * @Description: 删除制令单信息
	 * @author caojf
	 * @date 2023年06月19日 上午11:45:38
	 * @return
	 */
	@PostMapping("/delMoBaseInfo")
	@ResponseBody
	public Object delMoBaseInfo(@RequestBody Map map) {
		String moId = (String) map.get("moId");
		String pmId = (String) map.get("pmId");
		Object res = moBaseService.delMoBaseInfo(moId,pmId);
		return res;
	}
}
