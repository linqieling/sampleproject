package moredev.agv.areaback.web.controller;

import com.more.fw.api.result.Result;
import moredev.agv.areaback.web.service.AreaBackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 
 * @Title AB类库位人工回库配送
 * @description AB类库位人工回库配送
 * @ClassName AreaBackController.java
 * @author mkc
 * @version 1.0 developer 2023年6月21日 下午5:56:06 created
 * @see AreaBackController.java
 * @since 2023年6月21日 下午5:56:06
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@RestController
@RequestMapping("/webmvc/api/agv/areaBack")
public class AreaBackController {
	private static final Logger logger = LoggerFactory.getLogger(AreaBackController.class);
	 @Autowired
	 AreaBackService areaBackService;

	/**
	 * 获取物料SN信息
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月21日 下午5:57:30
	 */
	@PostMapping("/getAreaSnList")
	@ResponseBody
	public Object getAreaSnList(@RequestBody Map<String,Object> paramMap) {
		logger.info("获取物料SN信息方法，参数对象:{}", paramMap.toString());
		try {
			List<Map<String, Object>> resList = areaBackService.getAreaSnList(paramMap);
			return Result.success(resList);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
			return Result.fail("获取物料SN信息失败!");
		}
	}
	
	/**
	 * AB类库位人工回库配送
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月21日 下午5:57:35
	 */
	@PostMapping("/back")
	@ResponseBody
	public Object back(@RequestBody Map<String,Object> paramMap) {
		logger.info("AB类库位人工回库配送方法，参数对象:{}", paramMap.toString());
		try {
			Map<String, Object> resMap = areaBackService.back(paramMap);
			return resMap;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
			return Result.fail("AB类库位人工回库配送失败!");
		}
	}
}
