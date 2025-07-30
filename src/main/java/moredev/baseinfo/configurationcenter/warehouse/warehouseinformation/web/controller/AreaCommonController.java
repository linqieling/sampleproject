package moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.web.controller;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.vo.WmsAreaVo;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.service.WmsAreaService;


@RestController
@RequestMapping("/webmvc/api/baseinfo/area")
public class AreaCommonController {

	/**
	 * 
	 * @Description:保存通过批量新增的库区或库位
	 * @author hqj
	 * @date 2022年9月16日 下午4:21:22
	 * @param id
	 * @return
	 */
	@PostMapping("/saveAreaBatch")
	@ResponseBody
	public Response saveAreaBatch() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject  data  = new JSONObject(requestPostData);
//		String dataAuth = userPrincipal.getDataAuth();
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			WmsAreaService wmsAreaService = new WmsAreaService();
			status = transactionManager.getTransaction();
			wmsAreaService.saveAreaBatch(data, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
		}

		return Result.success("");
	}

	@PostMapping("/getParentTreeById")
	@ResponseBody
	public Map<String, Object> getParentTreeById() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		WmsAreaService wmsAreaService = new WmsAreaService();

		String areaId = data.optString("areaId");
		Map<String, Object> result = new HashMap<String, Object>();
		if (StrKit.isBlank(areaId)) {
			result.put("code", "400");
			result.put("msg", ServiceFacade.getMessageSource().getProText("参数不能为空！", "default_module"));
			return result;
		}
		WmsAreaVo wmsAreaVo = wmsAreaService.getParentTreeById(areaId, userPrincipal);
		result.put("code", "200");
		result.put("msg", "SUCCESS");
		result.put("data", wmsAreaVo);
		return result;
	}

	@PostMapping("/lightUp")
	@ResponseBody
	public Object getWmsLightUp() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String whCode = data.optString("whCodeId");
		WmsAreaService wmsAreaService = new WmsAreaService();
		return wmsAreaService.light(userPrincipal.getDataAuth(), whCode, "1", userPrincipal.getLoginName(),
				userPrincipal.getLocale());
	}

	@PostMapping("/lightOff")
	@ResponseBody
	public Object getWmsLightOff() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String whCode = data.optString("whCodeId");
		WmsAreaService wmsAreaService = new WmsAreaService();
		return wmsAreaService.light(userPrincipal.getDataAuth(), whCode, "2", userPrincipal.getLoginName(),
				userPrincipal.getLocale());
	}

	@PostMapping("/freeLightUp")
	@ResponseBody
	public Object getWmsFreeLightUp() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String whCode = data.optString("whCodeId");
		WmsAreaService wmsAreaService = new WmsAreaService();
		return wmsAreaService.light(userPrincipal.getDataAuth(), whCode, "11", userPrincipal.getLoginName(),
				userPrincipal.getLocale());
	}

	@PostMapping("/freeLightOff")
	@ResponseBody
	public Object getWmsFreeLightOff() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String whCode = data.optString("whCodeId");
		WmsAreaService wmsAreaService = new WmsAreaService();
		return wmsAreaService.light(userPrincipal.getDataAuth(), whCode, "2", userPrincipal.getLoginName(),
				userPrincipal.getLocale());
	}

}

