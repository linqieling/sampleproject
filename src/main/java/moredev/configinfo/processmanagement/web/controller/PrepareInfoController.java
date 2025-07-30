package moredev.configinfo.processmanagement.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.processmanagement.service.PrepareItemSerivce;

@RestController
@RequestMapping("/webmvc/api/prepare")
public class PrepareInfoController {
	
	
	
	@Autowired
	PrepareItemSerivce prepareItemService;
	
	@PostMapping("/saveCheckOnly")
	@ResponseBody
	public Object saveCheckOnly(@RequestBody Map<Object, Object>  itemSn) {
		
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		int count = prepareItemService.getPrepareItemByItemSn((String)itemSn.get("itemSn"),dataAuth);
		
		if(count > 0) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("项目编码已存在 请重新编辑", "default_module"));
		}else {
			return Result.success("success");
		}
		
		
	}
}
