package moredev.datacenter.kbcode.inventorycode.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;

import moredev.datacenter.kbcode.inventorycode.service.InventoryKbGetInfoService;


@RestController
@RequestMapping("/webmvc/api/inventoryKbConterller")
public class InventoryKbGetInfoConterller {

	@Autowired
	private InventoryKbGetInfoService inventoryKbGetInfoService;

	
	
	/**
	 * 查询盘点看板数据
	 * @param map
	 * @return
	 */
	@PostMapping("/getInventoryKbGetInfo")
	@ResponseBody
	public Response getInventoryKbGetInfo(@RequestBody Map<String, Object> map) {
		return inventoryKbGetInfoService.getInventoryKbGetInfo(map);

	}
}