package moredev.datacenter.kbcode.linecode.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;
import moredev.datacenter.kbcode.linecode.service.LineKbGetInfoServcie;

@RestController
@RequestMapping("/webmvc/api/lineKbConterller")
public class LineKbGetInfoConterller {

	@Autowired
	private LineKbGetInfoServcie lineKbGetInfoServcie;
	
	
	/**
	 * 查询盘点看板数据
	 * @param map
	 * @return
	 */
	@PostMapping("/getLineKbGetInfo")
	@ResponseBody
	public Response getLineKbGetInfo(@RequestBody Map<String, Object> map) {
		return lineKbGetInfoServcie.getLineKbGetInfo(map);

	}
}
