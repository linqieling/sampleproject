package moredev.test01.export;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.cache.CachingService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.execl.ExcelExportUtils;


@RestController
@RequestMapping("/webmvc/api/testExport")
public class TestExport {
	private final Log log = LogFactory.getLog(ExcelExportUtils.class);
	@PostMapping("/export")
	public Response export(@RequestBody Map<String, Object> map) throws JobExecutionException {
		Map<String, String> result = new HashMap<String, String>();
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			if (null == map || map.isEmpty()) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("传参为空", "default_module"));
			}
			if (StrKit.isBlank(StrKit.toString(map.get("pageId")))) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("pageId为空", "default_module"));
			}
			ExcelExportUtils export = new ExcelExportUtils(ServiceFacade.getMessageSource().getProText("用户信息", "default_module"),
					StrKit.toString(map.get("pageId")), true);

			Map<String, Object> paraMap = new HashMap<String, Object>();

			export.setTask("Sheet1", "select * from t_wms_stock_info where rownum < 5000 order by CREATE_TIME desc",
					paraMap);

			result = export.downLoadExcel(null, response, null);
		} catch (Exception e) {
			e.printStackTrace();
			// 往缓存写入数据
			cachingService.put("export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(),
					"export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(), "NG:导出失败");
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());
		}
		return Response.success();
	}

	@PostMapping("/readProgressBar")
	public Object readProgressBar(@RequestBody Map<String, Object> map) {

		if (null == map || map.isEmpty()) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("传参为空", "default_module"));
		}
		if (StrKit.isBlank(StrKit.toString(map.get("pageId")))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("pageId为空", "default_module"));
		}
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		CachingService cachingService = ServiceFacade.getCachingService();
		String obj = cachingService.getValue(
				"export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(),
				"export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(), String.class);
		log.info(
				"obj::" + obj);
		log.info(
				"readProgressBar::" + "export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId());
		if (StrKit.equals(obj, "OK")) {
			cachingService.remove("export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(),
					"export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId());
		}
		return Result.success(StrKit.isBlank(obj) ? "0" : obj);
	}

}
