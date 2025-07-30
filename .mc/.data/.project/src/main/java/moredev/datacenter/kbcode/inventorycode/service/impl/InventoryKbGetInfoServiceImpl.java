package moredev.datacenter.kbcode.inventorycode.service.impl;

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
import moredev.datacenter.kbcode.inventorycode.dao.InventoryKbGetInfoDao;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocInfo;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocStatus;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryStockPercent;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayLoss;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayProfit;
import moredev.datacenter.kbcode.inventorycode.service.InventoryKbGetInfoService;


@Service
public class InventoryKbGetInfoServiceImpl implements InventoryKbGetInfoService {
	@Autowired
	private InventoryKbGetInfoDao inventoryKbGetInfoDao;
	
	@Override
	public Response getInventoryKbGetInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new  HashMap<String, Object>();
	    String kbCode = StrKit.toString(map.get("kbCode"));
	    KanbanConfig kanbanConfig = KbCommonUtil.getKanbCanConfigInfoByKbCode(kbCode);
	    List<KbInventoryDocInfo> kbInventoryDocInfos=  new ArrayList<KbInventoryDocInfo>();
	    List<KbInventoryDocStatus> kkKbInventoryDocStatus=  new ArrayList<KbInventoryDocStatus>();
	    List<KbInventoryStockPercent> kbInventoryStockPercents=  new ArrayList<KbInventoryStockPercent>();
	    List<KbInventoryTodayLoss> kbInventoryTodayLosses=  new ArrayList<KbInventoryTodayLoss>();
	    List<KbInventoryTodayProfit> kbInventoryTodayProfits=  new ArrayList<KbInventoryTodayProfit>();
	    if (kanbanConfig != null) {
			String areaId = kanbanConfig.getAreaId();
			String dataAuth = kanbanConfig.getDataAuth();			
			kbInventoryDocInfos =inventoryKbGetInfoDao.getKbInventoryDocInfoByAreaIdAndDataAuth(areaId,dataAuth);
			kkKbInventoryDocStatus =inventoryKbGetInfoDao.getKbInventoryDocStatusByAreaIdAndDataAuth(areaId,dataAuth);
			kbInventoryStockPercents =inventoryKbGetInfoDao.getKbInventoryStockPercentByAreaIdAndDataAuth(areaId,dataAuth);
			kbInventoryTodayLosses =inventoryKbGetInfoDao.getKbInventoryTodayLossByAreaIdAndDataAuth(areaId,dataAuth);
			kbInventoryTodayProfits =inventoryKbGetInfoDao.getKbInventoryTodayProfitByAreaIdAndDataAuth(areaId,dataAuth);
		    map2.put("kanbanTitle", kanbanConfig.getKanbanName());
		}
	    map2.put("inventoryTableList", kbInventoryDocInfos); 
		map2.put("inventoryStatusList", kkKbInventoryDocStatus); 
		map2.put("inventoryRateList", kbInventoryStockPercents);
		map2.put("inventoryprofitTableList", kbInventoryTodayProfits);
		map2.put("inventoryLossTableList", kbInventoryTodayLosses);
		return Result.success(map2); 
	}

}
