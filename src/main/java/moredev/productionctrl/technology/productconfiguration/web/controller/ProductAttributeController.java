package moredev.productionctrl.technology.productconfiguration.web.controller;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.productionctrl.technology.productconfiguration.service.ProductAttributeService;
import net.bytebuddy.asm.Advice.This;
/**
 *
 * @author 黄俣昇
 * 2023-02-27
 */
@RestController
@RequestMapping("/webmvc/api/productAttribute")
public class ProductAttributeController {
	@Resource
	private ProductAttributeService productAttributeService;
	private Logger logging = LoggerFactory.getLogger(This.class);

	
	@PostMapping("/checkModelCode")
	@ResponseBody
	public Object checkModelCode() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		Map<String,Object> result = productAttributeService.checkModelCode(data, userPrincipal);
		return Result.success(result);
	}
	
	@PostMapping("/getToolingInfo")
	@ResponseBody
	public Object getToolingInfo() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		List<Object> result = productAttributeService.getToolingInfo(data, userPrincipal);
		return Result.success(result);
	}
}
