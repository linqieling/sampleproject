package moredev.qualitycenter.abnormalquality.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface WipFreezeInfoService {

	Response SaveProductFreezeInfo(Map<String, Object> map);

	Response getErrorItemSnById(Map<String, Object> map);
	
	
}
