package moredev.datacenter.kbcode.inventorycode.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface InventoryKbGetInfoService {

	/**获取盘点看板数据
	 * @param map
	 * @return
	 */
	Response getInventoryKbGetInfo(Map<String, Object> map);

}
