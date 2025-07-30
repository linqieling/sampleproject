package moredev.datacenter.quality.web.controller;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.martiansoftware.jsap.ParseException;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.quality.dao.FqcInspectionReportDao;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年5月15日 上午9:22:12
 * @description FQC样本不良数据分析报表
 */
@RestController
@RequestMapping("/webmvc/api/datacenter/fqcbaddata")
public class GetFqcBadDataController {
	/**
	 * 
	 * @Title: getFqcBadDataAnalysis 
	 * @author cgc
	 * @date 2023年5月15日上午9:21:40
	 * @Description:FQC样本不良数据分析报表
	 */
	@PostMapping("/getFqcBadDataAnalysis")
	@ResponseBody
	public List<Map<String, Object>> getFqcBadDataAnalysis(@RequestBody Map map) throws ParseException {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String targetAccuracy = (String) map.get("targetAccuracy");
		String itemCode = (String) map.get("itemCode");
		String itemModel = (String) map.get("itemModel");
		String areaSn = (String) map.get("areaSn");
		String custCode = (String) map.get("custCode");
		String dataAuthParam = (String) map.get("dataAuth");
		String flag = (String) map.get("flag");
		String userId = userPrincipal.getUserId();
		int offset=(Integer)map.get("offset");
		int limit=(Integer)map.get("limit");
		Pager pager = Pager.byPage(offset,limit);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String beginDate = "";
		String endDate = "";
		if(!map.get("startTime").equals("")&& !map.get("endTime").equals("")) {
			beginDate = sdf.format(map.get("startTime"));
			endDate = sdf.format(map.get("endTime"));
		}

		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}

		/*if (StrKit.isBlank(dataAuthParam)) {
			// 当前组织机构
			dataAuthParam = userPrincipal.getDataAuth();
		}*/

		List<Map<String, Object>> iqcBadDataAnalysis = FqcInspectionReportDao.getFqcBadDataAnalysis(dataAuthParam,itemCode, itemModel, areaSn, custCode, beginDate, endDate, userId,pager);
		
		return iqcBadDataAnalysis;
	}

	/**
	 *
	 * @Title: getFQCNotGoodData
	 * @author nyj
	 * @date 2023年5月10日
	 * @Description:获取echart数据
	 */
	@PostMapping("/getFQCNotGoodData")
	@ResponseBody
	public Response getFQCNotGoodData(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		/*if (dataAuth == null || "".equals(dataAuth)) {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}*/
		String flag = (String) map.get("flag");
		String targetAccuracy = String.valueOf(map.get("targetAccuracy"));
		Map<String, String> params = (Map<String, String>) map.get("params");
		try {
			List<Map<String, Object>> ipqcPassRate = FqcInspectionReportDao.getFqcBadSampleRateQuery(dataAuth, flag, targetAccuracy, params);
			return Result.success("获取成功", ipqcPassRate);
		} catch (Exception e) {
			e.printStackTrace();
			return Result.fail("获取失败");
		}
	}
}
