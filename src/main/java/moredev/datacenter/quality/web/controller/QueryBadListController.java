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

import moredev.datacenter.quality.dao.QueryBadListDao;

@RestController
@RequestMapping("/webmvc/api/datacenter/badlist")
public class QueryBadListController {
	@PostMapping("/getBadList")
	@ResponseBody
	public List<Map<String, Object>> getBadList(@RequestBody Map map) throws ParseException {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String groupCode = (String) map.get("groupCode");
		String errorCode = (String) map.get("errorCode");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String beginDate = "";
		String endDate = "";
		if(!map.get("startTime").equals("")&& !map.get("endTime").equals("")) {
			beginDate = sdf.format(map.get("startTime"));
			endDate = sdf.format(map.get("endTime"));
		}
		String dataAuth = (String) map.get("dataAuth");
		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}
		if (StrKit.isBlank(dataAuth)) {
			// 当前组织机构
			dataAuth = userPrincipal.getDataAuth();
		}

		List<Map<String, Object>> badList = QueryBadListDao.getBadList(dataAuth, errorCode, groupCode, beginDate, endDate);
		return badList;
	}
	
	@PostMapping("/getBadDetail")
	@ResponseBody
	public List<Map<String, Object>> getBadDetail(@RequestBody Map map) throws ParseException {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String groupCode = (String) map.get("groupCode");
		String errorCode = (String) map.get("errorCode");
		String ecPoint = (String) map.get("ecPoint");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String beginDate = "";
		String endDate = "";
		if(!map.get("startTime").equals("")&& !map.get("endTime").equals("")) {
			beginDate = sdf.format(map.get("startTime"));
			endDate = sdf.format(map.get("endTime"));
		}
		String dataAuth = (String) map.get("dataAuth");
		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}
		if (StrKit.isBlank(dataAuth)) {
			// 当前组织机构
			dataAuth = userPrincipal.getDataAuth();
		}

		List<Map<String, Object>> badList = QueryBadListDao.getBadDetailList(dataAuth, errorCode, groupCode, ecPoint, beginDate, endDate);
		return badList;
	}
}
