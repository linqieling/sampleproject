package moredev.datacenter.kbcode.iqccode.servcie.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.buss.db.kanban.KanbanConfig;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.iqccode.dao.IqcKbGetInfoDao;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcBadRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcConsumeTime;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcDocInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcErrorInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcPassRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcTodaySum;
import moredev.datacenter.kbcode.iqccode.servcie.IqcKbGetInfoService;

@Service
public class IqcKbGetInfoServiceImpl implements IqcKbGetInfoService {

	@Autowired
	IqcKbGetInfoDao iqcKbGetInfoDao;
	@Override
	public Response getIqcKbGetInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new  HashMap<String, Object>();
	    String kbCode = StrKit.toString(map.get("kbCode"));
	    KanbanConfig kanbanConfig = KbCommonUtil.getKanbCanConfigInfoByKbCode(kbCode);
	    List<KbIqcDocInfo> kbIqcDocInfos=  new ArrayList<KbIqcDocInfo>();
	    List<KbIqcConsumeTime> kbIqcConsumeTimes=  new ArrayList<KbIqcConsumeTime>();
	    List<KbIqcErrorInfo> kbIqcErrorInfos=  new ArrayList<KbIqcErrorInfo>();
	    List<KbIqcPassRate> kbIqcPassRates=  new ArrayList<KbIqcPassRate>();
	    List<KbIqcBadRate> kbIqcBadRates=  new ArrayList<KbIqcBadRate>();
	    List<KbIqcTodaySum> kbIqcTodaySums=  new ArrayList<KbIqcTodaySum>();
	    if (kanbanConfig != null) {
			String areaId = kanbanConfig.getAreaId();
			String dataAuth = kanbanConfig.getDataAuth();			
			kbIqcDocInfos =iqcKbGetInfoDao.getKbIqcDocInfoByAreaIdAndDataAuth(areaId,dataAuth);
			kbIqcConsumeTimes =iqcKbGetInfoDao.getKbIqcConsumeTimeByAreaIdAndDataAuth(areaId,dataAuth);
			kbIqcErrorInfos =iqcKbGetInfoDao.getKbIqcErrorInfoByAreaIdAndDataAuth(areaId,dataAuth);
			kbIqcPassRates =iqcKbGetInfoDao.getKbIqcPassRateByAreaIdAndDataAuth(areaId,dataAuth);
			kbIqcBadRates =iqcKbGetInfoDao.getKbIqcBadRateByAreaIdAndDataAuth(areaId,dataAuth);
			kbIqcTodaySums =iqcKbGetInfoDao.getKbIqcTodaySumByAreaIdAndDataAuth(areaId,dataAuth);
		    map2.put("kanbanTitle", kanbanConfig.getKanbanName());
		}
	    map2.put("iqcTableList", kbIqcDocInfos); 
		map2.put("iqcConsumeTimeList", kbIqcConsumeTimes); 
		map2.put("iqcTop5ErrorList", kbIqcErrorInfos);
		map2.put("iqcPassRateList", kbIqcPassRates);
		map2.put("iqcBadRateList", kbIqcBadRates);
		map2.put("iqcOrderRateList", kbIqcTodaySums);
		return Result.success(map2); 
	}

}
