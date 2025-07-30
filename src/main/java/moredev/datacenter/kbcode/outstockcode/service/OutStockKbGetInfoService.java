package moredev.datacenter.kbcode.outstockcode.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface OutStockKbGetInfoService {

	/**查找出货看板数据
	 * @param map
	 * @return
	 */
	Response getOutStockDocInfo(Map<String, Object> map);

}
