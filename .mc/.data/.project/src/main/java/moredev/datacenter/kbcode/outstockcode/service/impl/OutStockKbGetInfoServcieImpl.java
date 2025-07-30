package moredev.datacenter.kbcode.outstockcode.service.impl;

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
import moredev.datacenter.kbcode.outstockcode.dao.OutStockKbGetInfoDao;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocInfo;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocStatus;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockInventoryRate;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockItemQty;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockTodayTime;
import moredev.datacenter.kbcode.outstockcode.service.OutStockKbGetInfoService;

@Service
public class OutStockKbGetInfoServcieImpl implements OutStockKbGetInfoService {
	
	@Autowired
	OutStockKbGetInfoDao outStockKbGetInfoDao;
	
	@Override
	public Response getOutStockDocInfo(Map<String, Object> map) {
		Map<String, Object> map2=new  HashMap<String, Object>();
	    String kbCode = StrKit.toString(map.get("kbCode"));
	    KanbanConfig kanbanConfig = KbCommonUtil.getKanbCanConfigInfoByKbCode(kbCode);
	    List<KbOutStockDocInfo> kbOutStockDocInfos=  new ArrayList<KbOutStockDocInfo>();
	    List<KbOutStockDocStatus> kbOutStockDocStatus=  new ArrayList<KbOutStockDocStatus>();
	    List<KbOutStockItemQty> kbOutStockItemQties=  new ArrayList<KbOutStockItemQty>();
	    List<KbOutStockTodayTime> kbOutStockTodayTimes=  new ArrayList<KbOutStockTodayTime>();
	    List<KbOutStockInventoryRate> kbOutStockInventoryRates=  new ArrayList<KbOutStockInventoryRate>();
	    if (kanbanConfig != null) {
			String areaId = kanbanConfig.getAreaId();
			String dataAuth = kanbanConfig.getDataAuth();			
			kbOutStockDocInfos =outStockKbGetInfoDao.getKbOutStockDocInfoByAreaIdAndDataAuth(areaId,dataAuth);
			kbOutStockDocStatus =outStockKbGetInfoDao.getKbOutStockDocStatusByAreaIdAndDataAuth(areaId,dataAuth);
			kbOutStockItemQties =outStockKbGetInfoDao.getKbOutStockItemQtyByAreaIdAndDataAuth(areaId,dataAuth);
			kbOutStockTodayTimes =outStockKbGetInfoDao.getKbOutStockTodayTimeByAreaIdAndDataAuth(areaId,dataAuth);
			kbOutStockInventoryRates =outStockKbGetInfoDao.getkbOutStockInventoryRateByAreaIdAndDataAuth(areaId,dataAuth);
		}
	    map2.put("kanbanTitle", kanbanConfig.getKanbanName());
	    map2.put("outStockTableList", kbOutStockDocInfos); 
		map2.put("outStockStatusList", kbOutStockDocStatus); 
		map2.put("outStockNumList", kbOutStockItemQties);
		map2.put("outStockTimeList", kbOutStockTodayTimes);
		map2.put("outStockRateList", kbOutStockInventoryRates);
		return Result.success(map2); 
	}

}
