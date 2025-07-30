package moredev.configinfo.smtinspection.web.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.configinfo.smtinspection.model.entity.QmSmtQcSchemeTime;
import moredev.configinfo.smtinspection.service.IQmSmtQcSchemeService;

@RestController
@RequestMapping("/webmvc/api/qmSmtQcScheme")
public class QmSmtQcSchemeController {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(QmSmtQcSchemeController.class);
	
	@Autowired
	IQmSmtQcSchemeService iQmSmtQcSchemeService;
	
	
	@PostMapping("/getFactoryCalendarInfo")
	@ResponseBody
	public Object getFactoryCalendarInfo(@RequestBody Map<String, Object> map) {
		
		String projectStep = (String) map.get("projectStep");
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		List<Map<String, Object>> resList = null;
		try {
			resList= iQmSmtQcSchemeService.getFactoryCalendarInfo(projectStep,dataAuth);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("获取工厂日历失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("获取工厂日历成功", "default_module"),HumpTurnUtil.toListCamelCase(resList));
	}
	
	@PostMapping("/getQmSmtQcSchemeTimesBySchemeId")
	@ResponseBody
	public Object getQmSmtQcSchemeTimesBySchemeId(@RequestBody Map<String, Object> map) {
		
		String schemeId = (String) map.get("schemeId");
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		List<QmSmtQcSchemeTime> resList = null;
		try {
			resList= iQmSmtQcSchemeService.getQmSmtQcSchemeTimesBySchemeId(schemeId,dataAuth);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("获取时间段失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("获取时间段成功", "default_module"),resList);
	}
	
	
}
