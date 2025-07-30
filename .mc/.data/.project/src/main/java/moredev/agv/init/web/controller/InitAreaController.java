package moredev.agv.init.web.controller;

import com.more.fw.api.result.Result;
import moredev.agv.init.web.service.InitAreaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 
 * @Title AB类库位初始化
 * @description AB类库位初始化
 * @ClassName InitAreaController.java
 * @author mkc
 * @version 1.0 developer 2023年6月19日 上午11:35:17 created
 * @see InitAreaController.java
 * @since 2023年6月19日 上午11:35:17
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@RestController
@RequestMapping("/webmvc/api/agv/initArea")
public class InitAreaController {
	private static final Logger logger = LoggerFactory.getLogger(InitAreaController.class);
	 @Autowired
	 InitAreaService initAreaService;

	/**
	 * 获取库位信息
	 * @param map
	 * @return
	 * @author mkc
	 * @since 2023年6月19日 上午11:37:33
	 */
	@PostMapping("/getAreaList")
	@ResponseBody
	public Object getAreaList(@RequestBody Map<String,Object> paramMap) {
		logger.info("获取库位信息方法，参数对象:{}", paramMap.toString());
		try {
			List<Map<String, Object>> resList = initAreaService.getAreaList(paramMap);
			return Result.success(resList);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
			return Result.fail("获取库位信息失败!");
		}
	}
	
	/**
	 * AB类库位初始化
	 * @param map
	 * @return
	 * @author mkc
	 * @since 2023年6月19日 上午11:37:33
	 */
	@PostMapping("/init")
	@ResponseBody
	public Object init(@RequestBody Map<String,Object> paramMap) {
		logger.info("AB类库位初始化方法，参数对象:{}", paramMap.toString());
		try {
			Map<String, Object> resMap = initAreaService.init(paramMap);
			return resMap;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
			return Result.fail("AB类库位初始化失败!");
		}
	}
}
