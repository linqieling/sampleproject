package moredev.huayang.gatherinfo.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.huayang.gatherinfo.dao.RidPrintDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 *
 * @author 林茄玲1 
 * 2025-09-09
 */
@RestController
@RequestMapping("/webmvc/api/huayang")
public class HuayangPrintController {

	private static final Logger LOGGER = LoggerFactory.getLogger(HuayangPrintController.class);

	@Autowired
	private RidPrintDao RidPrintDao;

	/**
	 * 华阳打印日志
	 * @return
	 */
	@PostMapping("/ridprint")
	@ResponseBody
	public Object ridPrint(@RequestBody Map<String, Object> map) throws Exception {

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		Map<String, Object> resMap = RidPrintDao.saveInfo(userPrincipal, map);

		return Result.success(resMap);
	}
}
