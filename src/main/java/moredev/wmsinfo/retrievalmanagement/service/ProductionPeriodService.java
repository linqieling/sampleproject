package moredev.wmsinfo.retrievalmanagement.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface ProductionPeriodService {

	Response getWipProductionPeriodList(Map<String, Object> map);

	Response getWipProductionPeriodSubList(Map<String, Object> map);

}
