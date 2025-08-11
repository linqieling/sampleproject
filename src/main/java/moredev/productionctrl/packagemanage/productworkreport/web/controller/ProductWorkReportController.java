package moredev.productionctrl.packagemanage.productworkreport.web.controller;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.customer.func.CustomerInsertHandler;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.mesinfo.productionplan.productiontasks.model.vo.PmProjectDetailVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.ProcessPassVo;
import moredev.mjlife.mjinfo.model.entity.MjInfo;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItemSub;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.FeedInfoVo;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.MoInfoVo;
import moredev.productionctrl.packagemanage.productworkreport.service.ProductWorkReportServiceImpl;
import moredev.suhclass.equipment.model.entity.CoMoldOnlin;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author 黄俣昇 2023-03-21
 */
@RestController
@RequestMapping("/webmvc/api/productworkreport")
public class ProductWorkReportController {
	@Autowired
	private ProductWorkReportServiceImpl productWorkReportServiceImpl;

	@PostMapping("/getGroupInfo")
	public Object getGroupInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.getGroupInfo(data);
	}

	@PostMapping("/getUserWork")
	public Object getUserWork() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.getUserWork(data);
	}

	/**
	 * 
	 * @MethodName: doInsertTrackingLot
	 * @Description: 新增产品报工批次信息
	 * @author csj
	 * @return Object
	 * @date 2023-03-27
	 */
	@PostMapping("/doInsertTrackingLot")
	@ResponseBody
	public Object doInsertTrackingLot(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return productWorkReportServiceImpl.saveTrackingLot(userPrincipal, map);
	}

	/**
	 * 
	 * @MethodName: wipStationItemList
	 * @Description: 获取物料作业信息
	 * @author csj
	 * @return Object
	 * @date 2023-03-27
	 */

	@PostMapping("/getWipStationItemList")
	public Object getWipStationItemList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<Map<String, Object>> wipStationItemList = productWorkReportServiceImpl.getWipStationItemList(data);
		return Result.success("success", wipStationItemList);
	}

	@PostMapping("/getWipStationItemListNoLog")
	public Object getWipStationItemListNoLog() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<Map<String, Object>> wipStationItemList = productWorkReportServiceImpl.getWipStationItemListNoLog(data);
		return Result.success("success", wipStationItemList);
	}

	@PostMapping("/getKeypSnInfoList")
	public Object getKeypSnInfoList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<Map<String, Object>> keypSnInfoList = productWorkReportServiceImpl.getKeypSnInfoList(data);
		return Result.success("success", keypSnInfoList);
	}

	/**
	 * @Description: 保存下料信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	@PostMapping("/saveBlankingInfo")
	@ResponseBody
	public Object saveBlankingInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.saveBlankingInfo(data);
	}

	/**
	 * @Description: 保存下料信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	@PostMapping("/saveBlankingList")
	@ResponseBody
	public Object saveBlankingList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.saveBlankingList(data);
	}

	/**
	 * @Description: 保存投料信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	@PostMapping("/saveReleaseInfo")
	@ResponseBody
	@RepeatSubmit
	public Object saveReleaseInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.saveReleaseInfo(data);
	}

	/**
	 * @Description: 保存投料信息(新)
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: ljl
	 * @ChangeLog: 2025-8-10 ljl 创建方法
	 */
	@PostMapping("/saveFeedingInfo")
	@ResponseBody
	@RepeatSubmit
	public Object saveFeedingInfo() {
		LOGGER.info("bb11111111111111111111111111111111111111");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.saveFeedingInfo(data);
	}

	/**
	 * 
	 * @Description:根据制令单ID获取工单bom信息 
	 * @author csj
	 * @date 2023年3月29日 上午9:59:50
	 * @return
	 */
	@PostMapping("/getBomList")
	@ResponseBody
	public Result getBomList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<PmProjectDetailVo> pmProjectDetailVos = productWorkReportServiceImpl.getBomList(data);
		return Result.success("success", pmProjectDetailVos);
	}

	/**
	 *模具下线
	 * @return
	 */
	@PostMapping("/moldOffline")
	@ResponseBody
	public Object moldOffline(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.moldOffline(data);
	}

	/**
	 *保存模具上线信息
	 * @return
	 */
	@PostMapping("/saveMoldInfo")
	@ResponseBody
	public Object saveMoldInfo(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.saveMoldInfo(data);
	}

	/**
	 * 根据叫料信息生成调拨单
	 * @return
	 */
	@PostMapping("/saveItemCreateAllot")
	@ResponseBody
	public Object saveItemCreateAllot(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.saveItemCreateAllot(data);
	}


	/**
	 *根据模具编号获取模具
	 * @return
	 */
	@PostMapping("/getMoldInfo")
	@ResponseBody
	public Result getMoldInfo(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<MjInfo> moldList = productWorkReportServiceImpl.getMjList(data);
		return Result.success("success", moldList);
	}

	/**
	 *根据物料料号或者SN获取物料信息
	 * @return
	 */
	@PostMapping("/getItemInfo")
	@ResponseBody
	public Result getItemInfo(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<CoItem> itemList = productWorkReportServiceImpl.getItemList(data);
		return Result.success("success", itemList);
	}

	/**
	 *
	 * @Description:根据制令单ID获取产品工艺参数
	 * @author suh
	 * @date 2025年4月22日 上午11:07:20
	 * @return
	 */
	@PostMapping("/getCraftParam")
	@ResponseBody
	public Result getCraftParam(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<CoTechDcItemSub> pmProjectDetailVos = productWorkReportServiceImpl.getCraftParamList(data);
		return Result.success("success", pmProjectDetailVos);
	}

	/**
	 *
	 * @Description:获取模具上线信息
	 * @author suh
	 * @date 2025年6月3日 上午10:07:20
	 * @return
	 */
	@PostMapping("/getMoldOnLine")
	@ResponseBody
	public Result getMoldOnLine(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<CoMoldOnlin> moldOnlinList = productWorkReportServiceImpl.getMoldOnLineList(data);
		return Result.success("success", moldOnlinList);
	}

	/**
	 *
	 * @Description:获取产品绑定模具
	 * @author suh
	 * @date 2025年7月3日 上午14:05:00
	 * @return
	 */
	@PostMapping("/getProductMold")
	@ResponseBody
	public Result getProductMold(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<MjInfo> productMold = productWorkReportServiceImpl.getProductMold(data);
		return Result.success("success", productMold);
	}


	/**
	 * 
	 * @Description:根据制令单ID获取ESOP信息
	 * @author csj
	 * @date 2023年3月29日 上午9:59:50
	 * @return
	 */
	@PostMapping("/getEsopInfoList")
	@ResponseBody
	public Object getEsopInfoList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.getEsopInfoList(data);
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
		Map<String, Object> techPhoto = productWorkReportServiceImpl.getTechPhotoInit(data);
		return Result.success("success", techPhoto);
	}

	/**
	 * 
	 * @Description:投料获取物料数量
	 * @author csj
	 * @date 2023年3月29日 上午9:59:50
	 * @return
	 */
	@PostMapping("/getItemQty")
	@ResponseBody
	public Result getItemQty() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		Map<String, Object> techPhoto = productWorkReportServiceImpl.getItemQty(data);
		return Result.success("success", techPhoto);
	}

	/**
	 * @Description: 修改是否使用标志
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	@PostMapping("/editIsScUseFlag")
	@ResponseBody
	public Object editIsScUseFlag() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWorkReportServiceImpl.editIsScUseFlag(data);
	}

	/**
	 * 
	 * @Description:根据传入的线体Id获取在线制令单信息
	 * @author hqj
	 * @date 2023年10月23日 下午5:27:27
	 * @return
	 */
	@PostMapping("/getMoInfoByAreaId")
	@ResponseBody
	public Object getMoInfoByAreaId() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		MoInfoVo moInfoVo = productWorkReportServiceImpl.getMoInfoByAreaId(data);
		if (null == moInfoVo) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("当前线别不存在在线的制令单, 请重新选择", "default_module"));
		} else {
			return Result.success(moInfoVo);
		}
	}

	/**
	 * 
	 * @Description: 获取投料的信息
	 * @author hqj
	 * @date 2024年1月5日 下午2:12:22
	 * @return
	 */
	@PostMapping("/getFeedInfo")
	@ResponseBody
	public Object getFeedInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String workStationId = data.optString("workStationId");
		String moId = data.optString("moId");
		List<FeedInfoVo> feedInfoVos = productWorkReportServiceImpl.getFeedInfo(workStationId, moId);
		return Result.success(feedInfoVos);
	}


	private static final Logger LOGGER = LoggerFactory.getLogger(CustomerInsertHandler.class);

	/**
	 *
	 * @Description: 获取投料的信息
	 * @author hqj
	 * @date 2025年8月8日 下午2:12:22
	 * @return 
	 */
	@PostMapping("/getFeedInfoNew")
	@ResponseBody
	public Object getFeedInfoNew() {
		LOGGER.info("AA11111111111111111111111111111111111111");
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String workStationId = data.optString("workStationId");
		String moId = data.optString("moId");
		List<FeedInfoVo> feedInfoVos = productWorkReportServiceImpl.getFeedInfoNew(workStationId, moId);
		return Result.success(feedInfoVos);
	}




	/**
	 *
	 * @Description: 获取当前工序列表
	 * @author lql
	 * @date 2025年6月13日 下午20:40:22
	 * @return
	 */
     @PostMapping("/getProcessPass")
     @ResponseBody
     public Object getProcessPass() {
        String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject data = new JSONObject(requestPostData);
        List<ProcessPassVo> processPassVos = productWorkReportServiceImpl.getProcessPass(data);

		 return Result.success("success", processPassVos);
     }

}
