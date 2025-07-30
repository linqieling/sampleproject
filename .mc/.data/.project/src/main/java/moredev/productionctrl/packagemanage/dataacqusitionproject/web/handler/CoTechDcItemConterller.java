package moredev.productionctrl.packagemanage.dataacqusitionproject.web.handler;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.packagemanage.dataacqusitionproject.service.CoTechDcItemService;

@RestController
@RequestMapping("/webmvc/api/cotechdcitem")
public class CoTechDcItemConterller {
	
	@Autowired
	CoTechDcItemService coTechDcItemService;
	
	@PostMapping(value = "/duplicateCoTechDcItem")
	public  Response duplicateCoTechDcItem(@RequestBody Map<String, Object> map) {
		return coTechDcItemService.duplicateCoTechDcItem(map);
				
		
	}

}
