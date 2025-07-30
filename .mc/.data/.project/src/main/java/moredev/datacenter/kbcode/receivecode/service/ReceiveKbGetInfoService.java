package moredev.datacenter.kbcode.receivecode.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface ReceiveKbGetInfoService {

	/**
	 * 获取收料看板_采购入库信息数据
	 * @param map
	 * @return 
	 */
	Response getReceiveKbInfo(Map<String, Object> map);

	
	
}
