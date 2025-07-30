package moredev.datacenter.quality.web.controller;

import java.text.SimpleDateFormat;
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
import moredev.datacenter.quality.dao.InspectionReportDao;

@RestController
@RequestMapping("/webmvc/api/datacenter/inspectionreport")
public class InspectionReportController {
	
	@PostMapping("/getInspectEfficiency")
	@ResponseBody
	public List<Map<String, Object>> getInspectEfficiency(@RequestBody Map map) throws ParseException {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String testUser = (String) map.get("testUser");
		String testStep = (String) map.get("testStep");
		String flag = (String) map.get("flag");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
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

		 List<Map<String, Object>> inspectEfficiency = InspectionReportDao.getInspectEfficiency(dataAuthParam,flag,testUser,testStep,beginDate,endDate);
		return inspectEfficiency;
	}
}
