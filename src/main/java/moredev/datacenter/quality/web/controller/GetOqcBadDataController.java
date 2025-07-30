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
import moredev.datacenter.quality.dao.OqcInspectionReportDao;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年5月16日 下午3:57:58
 * @description 获取OQC不良数据分布分析报表数据
 */
@RestController
@RequestMapping("/webmvc/api/datacenter/oqcbaddata")
public class GetOqcBadDataController {

	/**
	 * 
	 * @Title: getOqcBadDataAnalysis 
	 * @author cgc
	 * @date 2023年5月16日下午3:58:05
	 * @Description:获取OQC不良数据分布分析报表数据
	 */
	@PostMapping("/getOqcBadDataAnalysis")
	@ResponseBody
	public List<Map<String, Object>> getOqcBadDataAnalysis(@RequestBody Map map) throws ParseException {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String itemCode = (String) map.get("itemCode");
		String itemModel = (String) map.get("itemModel");
		String custCode = (String) map.get("custCode");
		String dataAuthParam = (String) map.get("dataAuth");
		String userId = userPrincipal.getUserId();
		//zy 2023.10.10 增加分页器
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

		List<Map<String, Object>> oqcBadDataAnalysis = OqcInspectionReportDao.getOqcBadDataAnalysis(dataAuthParam, itemCode, itemModel, custCode, beginDate, endDate, userId, pager);
		return oqcBadDataAnalysis;
	}

	/**
	 *
	 * @Title: getFirstCheckNotGoodDataAna
	 * @author nyj
	 * @date 2023年5月24日
	 * @Description:获取echart数据
	 */
	@PostMapping("/getOQCNotGoodDataAna")
	@ResponseBody
	public Response getOQCNotGoodDataAna(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		/*if (dataAuth == null || "".equals(dataAuth)) {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}*/
		String flag = (String) map.get("flag");
		String targetAccuracy = String.valueOf(map.get("targetAccuracy"));
		Map<String, String> params = (Map<String, String>) map.get("params");
		try {
			List<Map<String, Object>> ipqcPassRate = OqcInspectionReportDao.getOQCNotGoodDataAna(dataAuth, flag, targetAccuracy, params);
			return Result.success("获取成功", ipqcPassRate);
		} catch (Exception e) {
			e.printStackTrace();
			return Result.fail("获取失败");
		}
	}
}
