package moredev.mesinfo.productionplan.productiontasks.service;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.vo.SaveRapidOnLineVo;

public interface IMoOnlineService extends BaseService<PmMoOnline> {

	Object downLineDevice(List<String> moIdList);

	Object rapidOnLineDevices(JSONObject data);
	
	Object SaveRapidDevicesInfo(SaveRapidOnLineVo saveRapidOnLineVo);

	Map<String, Object> getAreaInfoById(String areaId);

	List<Map<String, Object>> getGanttDataInfo();

}
