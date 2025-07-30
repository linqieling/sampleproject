package moredev.datacenter.production.web.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.martiansoftware.jsap.ParseException;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.production.dao.CountPrCommonDao;

@RestController
@RequestMapping("/webmvc/api/datacenter/countpr")
public class GetCountPrController {

	@PostMapping("/getCountPr")
	@ResponseBody
	public List<Map<String, Object>> getCountPr(@RequestBody Map map) throws ParseException{
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String sum = (String) map.get("sum");
		String areaSn = (String) map.get("areaSn");
		String modelCode = (String) map.get("modelCode");
		String projectNo = (String) map.get("projectNo");
		String userId = userPrincipal.getUserId();
		String flag = (String) map.get("flag");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String beginDate = "";
		String endDate = "";
		if(!map.get("startTime").equals("")&& !map.get("endTime").equals("")) {
			beginDate = sdf.format(map.get("startTime"));
			endDate = sdf.format(map.get("endTime"));
		}
		String dataAuthParam = (String) map.get("dataAuth");
		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}
		
		if (StrKit.isBlank(dataAuthParam)) {
			// 当前组织机构
			dataAuthParam = userPrincipal.getDataAuth();
		}

		List<Map<String, Object>> listPrData = CountPrCommonDao.getListPrData(dataAuthParam, userId, flag, sum, areaSn, modelCode, projectNo, beginDate, endDate);
		return listPrData;
	}
	
	
	@PostMapping("/getCountPrData")
	@ResponseBody
	public List<Map<String, Object>> getCountPrData(@RequestBody Map map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String sum = (String) map.get("sum");
		String areaSn = (String) map.get("areaSn");
		String modelCode = (String) map.get("modelCode");
		String projectNo = (String) map.get("projectNo");
		String userId = userPrincipal.getUserId();
		String flag = (String) map.get("flag");
		String statistics = (String) map.get("statistics");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String beginDate = "";
		String endDate = "";
		if(!map.get("startTime").equals("")&& !map.get("endTime").equals("")) {
			beginDate = sdf.format(map.get("startTime"));
			endDate = sdf.format(map.get("endTime"));
		}
		String dataAuthParam = (String) map.get("dataAuth");
		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}
		if (StrKit.isBlank(dataAuthParam)) {
			// 当前组织机构
			dataAuthParam = userPrincipal.getDataAuth();
		}

		List<Map<String, Object>> listPrData = CountPrCommonDao.getCountPrData(dataAuthParam, userId,statistics, flag, sum, areaSn, modelCode, projectNo, beginDate, endDate);
		return listPrData;
	}
	
	
}
