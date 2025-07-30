package moredev.productionctrl.packmanage.productweight.web.controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;

import moredev.productionctrl.packmanage.productweight.service.ProductWeightServiceImpl;

/**
*
* @author 黄俣昇
* 2023-03-09
*/
@RestController
@RequestMapping("/webmvc/api/productweight")
public class ProductWeightController {
	@Autowired
	ProductWeightServiceImpl productWeightServiceImpl;
	
	@PostMapping("/productWeightCheck")
	public Object productWeightCheck() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWeightServiceImpl.productWeightCheck(data);
	}
	
	@PostMapping("/productWeightSave")
	public Object productWeightSave() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWeightServiceImpl.productWeightSave(data);
	}
	
	@PostMapping("/productWeightPrint")
	public Object productWeightPrint() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return productWeightServiceImpl.productWeightPrint(data);
	}
	
}
