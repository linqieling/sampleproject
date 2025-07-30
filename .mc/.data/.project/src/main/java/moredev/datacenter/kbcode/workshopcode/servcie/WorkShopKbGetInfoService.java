package moredev.datacenter.kbcode.workshopcode.servcie;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface WorkShopKbGetInfoService {

	/**统计车间看板数据
	 * @param map
	 * @return
	 */
	Response getWorkShopKbGetInfo(Map<String, Object> map);

}
