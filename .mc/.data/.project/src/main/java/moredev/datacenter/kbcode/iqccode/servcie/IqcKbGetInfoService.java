package moredev.datacenter.kbcode.iqccode.servcie;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface IqcKbGetInfoService {

	/**查询IQC看板数据
	 * @param map
	 * @return
	 */
	Response getIqcKbGetInfo(Map<String, Object> map);

}
