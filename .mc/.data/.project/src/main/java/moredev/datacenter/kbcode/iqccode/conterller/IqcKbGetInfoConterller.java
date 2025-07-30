package moredev.datacenter.kbcode.iqccode.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;

import moredev.datacenter.kbcode.iqccode.servcie.IqcKbGetInfoService;

@RestController
@RequestMapping("/webmvc/api/iqcKbConterller")
public class IqcKbGetInfoConterller {
	
	@Autowired
	IqcKbGetInfoService iqcKbGetInfoService;
	
	/**
	 * 查询出库看板数据
	 * @param map
	 * @return
	 */
	@PostMapping("/getIqcKbGetInfo")
	@ResponseBody
	public Response getIqcKbGetInfo(@RequestBody Map<String, Object> map) {
		return iqcKbGetInfoService.getIqcKbGetInfo(map);

	}

}
