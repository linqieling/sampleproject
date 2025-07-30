package moredev.datacenter.kbcode.linecode.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface LineKbGetInfoServcie {

	/**
	 * 统计线条看板数据
	 * @param map
	 * @return
	 */
	Response getLineKbGetInfo(Map<String, Object> map);

}
