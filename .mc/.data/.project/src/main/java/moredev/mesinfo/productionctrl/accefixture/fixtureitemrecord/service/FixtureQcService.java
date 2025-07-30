package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;


public interface FixtureQcService extends BaseService<FixtureQcInfo>{

	Object saveFixtureQcInfo(HttpServletRequest request, Map<String, Object> map);

	Object getFixtureStock(HttpServletRequest request, Map<String, Object> map);

	Object examine(HttpServletRequest request, Map<String, Object> map);

	Object saveFixtureReQcInfo(HttpServletRequest request, Map<String, Object> map);
	
	void saveFixtureQcInfoNew(List<FixtureQcInfo> fixtureQcInfoList);
	
	void editFixtureQcInfoNew(List<FixtureQcInfo> fixtureQcInfoList);

	void editFixtureQcStatus(String userId,Date date,String temSn,String dataAuth);
	
	void saveFixtureSnLogNew(FixtureSnLog fixtureSnLog);
	
	void updateIsLastRecord(String itemSn,String dataAuth);
}
