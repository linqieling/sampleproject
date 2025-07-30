package moredev.productionctrl.feederinfo.web.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import cn.hutool.core.convert.Convert;
import moredev.productionctrl.feederinfo.service.MaintenanceInfoService;

/**
 * 
 * @ClassName: MaintenanceInfo
 * @Author: lcz
 * @Date: 2023年3月13日 上午9:38:49
 * @Version: v1.0.0
 * @Description: 保养信息记录
 * 
 */
@RestController
@RequestMapping("/webmvc/api/maintenanceInfo")
public class MaintenanceInfoController {
	private static final Logger LOGGER = LoggerFactory.getLogger(MaintenanceInfoController.class);

	@Autowired
	private MaintenanceInfoService maintenanceInfoService;

	/**
	 * 获取需要维保信息列表
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/getFeederRepairList")
	public Map<String, Object> getFeederRepairList(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.getFeederRepairList(paramMap);
	}

	/**
	 * 获取维修履历列表
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/getRepairLogList")
	public Map<String, Object> getRepairLogList(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.getRepairLogList(paramMap);
	}

	/**
	 * 获取保养履历列表
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/getMaintainLogList")
	public Map<String, Object> getMaintainLogList(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.getMaintainLogList(paramMap);
	}

	/**
	 * 获取保养项目列表
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/getMainTainItemList")
	public Response getMainTainItemList(@RequestBody Map<String, Object> paramMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		try {
			List<Map<String, Object>> mainTainItemList = maintenanceInfoService.getMainTainItemList(dataAuth);
			return Result.success(mainTainItemList);
		} catch (Exception e) {
			LOGGER.error("获取FEEDER信息异常:", e);
			return Result.fail("获取FEEDER信息异常:" + e.getMessage());
		}
	}

	/**
	 * 获取FEEDER信息
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/getFeederSnList")
	public Response getFeederSnList(@RequestBody Map<String, Object> paramMap) {
		String feederSnStr = Convert.toStr(paramMap.get("feederSn"));
		if(StrKit.isBlank(feederSnStr)){
			return Result.fail("FEEDER_SN不能为空!");
		}
		try {
			List<Map<String, Object>> feederList = maintenanceInfoService.getFeederSnList(paramMap);
			return Result.success(feederList);
		} catch (Exception e) {
			LOGGER.error("获取FEEDER信息异常:", e);
			return Result.fail("获取FEEDER信息异常:" + e.getMessage());
		}
	}

	/**
	 * 保存保养信息
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/addMainTainInfo")
	@RepeatSubmit
	public Map<String, Object> addMainTainInfo(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.addMainTainInfo(paramMap);
	}


	/**
	 * 保存报修信息
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/addFeederReport")
	@RepeatSubmit
	public Map<String,Object> addFeederReport(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.addFeederReport(paramMap);
	}
	
	/**
	 * 保存维修信息
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/addFeederRepair")
//	@RepeatSubmit
	public Map<String,Object> addFeederRepair(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.addFeederRepair(paramMap);
	}
	
	/**
	 * 保存维修确认信息
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/addRepairSure")
//	@RepeatSubmit
	public Map<String,Object> addRepairSure(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.addRepairSure(paramMap);
	}
	
	
	/**
	 * 新增或者更新FEEDER台账 保养项目
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/addOrUpdateMaintainItemDetail")
	public Response addOrUpdateMaintainItemDetail(@RequestBody Map<String, Object> paramMap) {
		return maintenanceInfoService.addOrUpdateMaintainItemDetail(paramMap);
	}
}
