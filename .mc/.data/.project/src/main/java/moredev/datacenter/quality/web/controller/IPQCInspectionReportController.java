package moredev.datacenter.quality.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.datacenter.quality.dao.InspectInfoDao;
import moredev.datacenter.quality.dao.IpqcInspectionReportDao;
import moredev.productionctrl.feederinfo.model.web.controller.StockInfoStateEdit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/webmvc/api/IPQCInspectionReport")
public class IPQCInspectionReportController {

	private static final Logger LOGGER = LoggerFactory.getLogger(IPQCInspectionReportController.class);
	@Autowired
	IpqcInspectionReportDao ipqcInspectionReportDao;
	/**
	 * 
	 * @Title: getIpqcPassRate
	 * @author nyj
	 * @date 2023年5月10日
	 * @Description:获取echart数据
	 */
	@PostMapping("/getIPQCPassRate")
	@ResponseBody
	public Response getIPQCPassRate(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		if (dataAuth == null || "".equals(dataAuth)) {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}
		String flag = (String) map.get("flag");
		String targetAccuracy = String.valueOf(map.get("targetAccuracy"));
		Map<String, String> params = (Map<String, String>) map.get("params");
		try {
			List<Map<String, Object>> ipqcPassRate = ipqcInspectionReportDao.getIpqcPassRate(dataAuth, flag, targetAccuracy, params);
			return Result.success("获取成功", ipqcPassRate);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("获取失败");
		}
	}

	/**
	 *
	 * @Title: getIpqcPassRate
	 * @author nyj
	 * @date 2023年5月10日
	 * @Description:获取echart数据
	 */
	@PostMapping("/getIPQCNotGoodData")
	@ResponseBody
	public Response getIPQCNotGoodData(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		/*if (dataAuth == null || "".equals(dataAuth)) {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}*/
		Map<String, String> params = (Map<String, String>) map.get("params");
		try {
			List<Map<String, Object>> ipqcPassRate = ipqcInspectionReportDao.getIPQCNotGoodData(dataAuth, params);
			return Result.success("获取成功", ipqcPassRate);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("获取失败");
		}
	}

	/**
	 *
	 * @Title: getIPQCNotGoodData2
	 * @author nyj
	 * @date 2023年5月10日
	 * @Description:获取echart数据
	 */
	@PostMapping("/getIPQCNotGoodData2")
	@ResponseBody
	public Response getIPQCNotGoodData2(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		/*if (dataAuth == null || "".equals(dataAuth)) {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}*/
		String targetAccuracy = String.valueOf(map.get("targetAccuracy"));
		Map<String, String> params = (Map<String, String>) map.get("params");
		try {
			List<Map<String, Object>> ipqcPassRate = ipqcInspectionReportDao.getIPQCNotGoodData2(dataAuth, targetAccuracy, params);
			return Result.success("获取成功", ipqcPassRate);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("获取失败");
		}
	}
}
