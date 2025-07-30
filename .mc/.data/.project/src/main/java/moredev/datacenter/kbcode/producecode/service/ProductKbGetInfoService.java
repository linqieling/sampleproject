package moredev.datacenter.kbcode.producecode.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface ProductKbGetInfoService {

	/**
	 * 查找备件看板数据
	 * @param map 
	 * map 里面具体传参 kbCode
	 * @return
	 */
	Response getProductDocInfo(Map<String, Object> map);

}
