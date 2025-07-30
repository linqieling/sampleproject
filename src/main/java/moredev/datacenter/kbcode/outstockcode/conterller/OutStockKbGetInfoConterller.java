package moredev.datacenter.kbcode.outstockcode.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;

import moredev.datacenter.kbcode.outstockcode.service.OutStockKbGetInfoService;

@RestController
@RequestMapping("/webmvc/api/outStockKbConterller")
public class OutStockKbGetInfoConterller {
	@Autowired
	OutStockKbGetInfoService outStockKbGetInfoService;

	/**
	 * 查询出库看板数据
	 * @param map
	 * @return
	 */
	@PostMapping("/getOutStockDocInfo")
	@ResponseBody
	public Response getOutStockDocInfo(@RequestBody Map<String, Object> map) {
		return outStockKbGetInfoService.getOutStockDocInfo(map);

	}
}
