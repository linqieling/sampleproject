package moredev.suhclass.gatherinfo.web.controller;

import moredev.suhclass.gatherinfo.dao.WumaPackBuss;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.packagemanage.productworkreport.service.ProductWorkReportServiceImpl;
import moredev.productionctrl.productioncontrol.productinput.dao.ProductInputBuss;
import moredev.suhclass.gatherinfo.dao.DetectionBuss;
import moredev.suhclass.gatherinfo.model.entity.SuhNetworkInfo;
import moredev.suhclass.gatherinfo.model.from.ElectricalMeasurementFrom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import sync.SyncBase;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Date;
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
