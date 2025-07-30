package moredev.datacenter.production.web.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;

import moredev.datacenter.production.service.IWipErrorService;

@RestController
@RequestMapping("/webmvc/api/smtGroupTestErrorStatistic")
public class SMTGroupTestErrorStatisticController {
	
	@Autowired
	IWipErrorService wipErrorService;
	
	@PostMapping("/getWipErrorBySome")
	public Object getWipErrorBySome(@RequestBody Map<String, String> map) {
		
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String sId = map.get("sId");
		String sCode = map.get("sCode");
		String sMoNumber = map.get("sMoNumber");
		
		List<Map<String, Object>> res =  wipErrorService.getWipErrorBySome(sId,sCode,sMoNumber,dataAuth);
		
		
		return Result.success("success",res);
	}
}
