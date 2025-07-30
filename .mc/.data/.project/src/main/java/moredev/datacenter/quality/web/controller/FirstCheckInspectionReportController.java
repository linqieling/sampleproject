package moredev.datacenter.quality.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.datacenter.quality.dao.FirstCheckInspectionReportDao;
import moredev.datacenter.quality.dao.IpqcInspectionReportDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/webmvc/api/FirstCheckInspectionReport")
public class FirstCheckInspectionReportController {

	private static final Logger LOGGER = LoggerFactory.getLogger(FirstCheckInspectionReportController.class);
	@Autowired
	FirstCheckInspectionReportDao firstCheckInspectionReportDao;
	/**
	 * 
	 * @Title: getFirstCheckNotGoodData
	 * @author nyj
	 * @date 2023年5月24日
	 * @Description:获取echart数据
	 */
	@PostMapping("/getFirstCheckNotGoodData")
	@ResponseBody
	public Response getFirstCheckNotGoodData(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		/*if (dataAuth == null || "".equals(dataAuth)) {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}*/
		String flag = (String) map.get("flag");
		String targetAccuracy = String.valueOf(map.get("targetAccuracy"));
		Map<String, String> params = (Map<String, String>) map.get("params");
		try {
			List<Map<String, Object>> ipqcPassRate = firstCheckInspectionReportDao.getFirstCheckNotGoodData(dataAuth, flag, targetAccuracy, params);
			return Result.success("获取成功", ipqcPassRate);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("获取失败");
		}
	}

	/**
	 *
	 * @Title: getFirstCheckNotGoodDataAna
	 * @author nyj
	 * @date 2023年5月24日
	 * @Description:获取echart数据
	 */
	@PostMapping("/getFirstCheckNotGoodDataAna")
	@ResponseBody
	public Response getFirstCheckNotGoodDataAna(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		/*if (dataAuth == null || "".equals(dataAuth)) {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}*/
		String flag = (String) map.get("flag");
		String targetAccuracy = String.valueOf(map.get("targetAccuracy"));
		Map<String, String> params = (Map<String, String>) map.get("params");
		try {
			List<Map<String, Object>> ipqcPassRate = firstCheckInspectionReportDao.getFaiBadDataAnalysis(dataAuth, flag, targetAccuracy, params);
			return Result.success("获取成功", ipqcPassRate);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("获取失败");
		}
	}

}
