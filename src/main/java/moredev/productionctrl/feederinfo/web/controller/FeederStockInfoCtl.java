package moredev.productionctrl.feederinfo.web.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;

import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.model.entity.form.MaintenanceInfoDTO;
import moredev.productionctrl.feederinfo.service.IFeederStockInfoService;

/**
 * 
 * @ClassName: FeederStockInfoCtl
 * @Author: lcz
 * @Date: 2023年3月14日 下午4:04:56
 * @Version: v1.0.0
 * @Description: TODO
 * 
 */
@RestController
@RequestMapping("/webmvc/api/FeederStockInfoCtl")
public class FeederStockInfoCtl {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(FeederStockInfoCtl.class);

	@Autowired
	private IFeederStockInfoService feederStockInfoService;

	@GetMapping("/getList")
	public Response getList() {
		//List<FeederStockInfo> dataList = feederStockInfoService.findAll();
		List<FeederStockInfo> dataList = feederStockInfoService.getList();
		return Result.success("查询成功！",dataList);
	}
	
	@GetMapping("/getMainById/{id}")
	public Response getMainById(@PathVariable String id) {
		LOGGER.info(id);
		
	    MaintenanceInfoDTO maintenanceInfoDTO = feederStockInfoService.getMaintenanceInfoDTO(id);
		
		return Result.success("查询成功！",maintenanceInfoDTO);
	}
	
	@PostMapping("/scrapFeederInfo")
	public  Response scrapFeederInfo(@RequestBody Map<String,Object> map ) {
		
		return feederStockInfoService.scrapFeederInfo(map);
	}
	
	@PostMapping("/getFeederStockInfoById")
	public  Response getFeederStockInfoById(@RequestBody Map<String,Object> map ) {
		return feederStockInfoService.getFeederStockInfoById(map);
		
	}
	
	
	@PostMapping("/addfeederReport")
	public  Response AddfeederReport(@RequestBody Map<String,Object> map ) {
		return feederStockInfoService.addfeederReport(map);
		
	}


	/**
	 * 保存FEEDER库存信息
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/addFeederInfo")
//	@RepeatSubmit
	public Map<String,Object> addFeederInfo(@RequestBody Map<String, Object> paramMap) {
		Map<String,Object> resMap = new HashMap<>();
		try {
			return feederStockInfoService.addFeederInfo(paramMap);
		} catch (Exception e) {
			LOGGER.error("保存异常:", e);
			resMap.put("msg", "保存异常:" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			return resMap;
		}
	}

	/**
	 * 修改FEEDER库存信息
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/editFeederInfo")
//	@RepeatSubmit
	public Map<String,Object> editFeederInfo(@RequestBody Map<String, Object> paramMap) {
		Map<String,Object> resMap = new HashMap<>();
		try {
			return feederStockInfoService.editFeederInfo(paramMap);
		} catch (Exception e) {
			LOGGER.error("修改异常:", e);
			resMap.put("msg", "修改异常:" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			return resMap;
		}
	}

	/**
	 * 获取FEEDER维修确认信息
	 *
	 * @param paramMap
	 * @return
	 */
	@PostMapping("/getFeederRepairMap")
	public Map<String, Object> getFeederRepairMap(@RequestBody Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		try {
			return feederStockInfoService.getFeederRepairMap(paramMap);
		} catch (Exception e) {
			LOGGER.error("获取FEEDER维修确认信息异常:", e);
			resMap.put("msg", "获取FEEDER维修确认信息异常:" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			return resMap;
		}
	}
}
