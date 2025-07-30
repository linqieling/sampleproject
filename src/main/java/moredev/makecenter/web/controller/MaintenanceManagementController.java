package moredev.makecenter.web.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;

import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.datacenter.production.service.WipKeypInfoService;

@RestController
@RequestMapping("/webmvc/api/miantenManage")
public class MaintenanceManagementController {
	
	@Autowired
	WipKeypInfoService  wipKeypInfoService;
	
	@PostMapping("/getWipKeypInfo")
	@ResponseBody
	public Object getWipKeypInfoByproSn(@RequestBody Map<String,String> req) {
		String proSn = req.get("proSn");
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		List<WipKeypInfo> res = wipKeypInfoService.getWipKeypInfo(proSn, dataAuth);
		return Result.success(res);
	}
}
