package moredev.datacenter.kbcode.producecode.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;

import moredev.datacenter.kbcode.producecode.service.ProductKbGetInfoService;

@RestController
@RequestMapping("/webmvc/api/productKbConterller")
public class ProductKbGetInfoConterller {
	
	@Autowired
	ProductKbGetInfoService productKbGetInfoService;
	
	/**
	 * 
	 * @param map
	 * @return
	 */
	@PostMapping("/getProductDocInfo")
	@ResponseBody
	public Response getProductDocInfo(@RequestBody Map<String, Object> map) {
		return productKbGetInfoService.getProductDocInfo(map);
		
	}

}
