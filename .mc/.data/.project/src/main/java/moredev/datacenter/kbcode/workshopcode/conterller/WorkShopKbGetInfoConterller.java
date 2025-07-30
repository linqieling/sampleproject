package moredev.datacenter.kbcode.workshopcode.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;

import moredev.datacenter.kbcode.workshopcode.servcie.WorkShopKbGetInfoService;

@RestController
@RequestMapping("/webmvc/api/workShopKbConterller")
public class WorkShopKbGetInfoConterller{
	
	@Autowired
	private WorkShopKbGetInfoService workShopKbGetInfoService;
	
	/**
	 * 查询车间看板数据
	 * @param map
	 * @return
	 */
	@PostMapping("/getWorkShopKbGetInfo")
	@ResponseBody
	public Response getWorkShopKbGetInfo(@RequestBody Map<String, Object> map) {
		return workShopKbGetInfoService.getWorkShopKbGetInfo(map);

	}
}



