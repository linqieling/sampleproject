package moredev.suhclass.gatherinfo.web.controller;

import moredev.suhclass.gatherinfo.dao.WumaPackBuss;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.more.fw.api.result.Result;

import java.util.Map;

/**
 *
 * @author 林茄玲1
 * 2025-04-30
 */
@RestController
@RequestMapping("/webmvc/api/wumapack")
public class WumaPackController {

	private static final Logger LOGGER = LoggerFactory.getLogger(moredev.suhclass.gatherinfo.web.controller.WumaPackController.class);

	@Autowired
	private WumaPackBuss wumaPackBuss;

	/**
	 * 无码包装
	 * @return
	 */
	@PostMapping("/electricalMeasurement")
	@ResponseBody
	public Object electricalMeasurement(@RequestBody Map<String, Object> map) throws Exception {

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		Map<String, Object> resMap = wumaPackBuss.saveWumaPack(userPrincipal, map);

		return Result.success(resMap);
	}
}
