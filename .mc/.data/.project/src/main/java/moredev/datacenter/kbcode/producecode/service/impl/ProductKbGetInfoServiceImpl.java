package moredev.datacenter.kbcode.producecode.service.impl;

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
import moredev.datacenter.kbcode.producecode.dao.ProductKbGetInfoDao;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceDocInfo;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayItemNum;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayStatus;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayTime;
import moredev.datacenter.kbcode.producecode.service.ProductKbGetInfoService;

@Service
public class ProductKbGetInfoServiceImpl implements ProductKbGetInfoService{
	
	@Autowired
	ProductKbGetInfoDao productKbGetInfoDao;

	@Override
	public Response getProductDocInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new  HashMap<String, Object>();
	    String kbCode = StrKit.toString(map.get("kbCode"));
	    KanbanConfig kanbanConfig = KbCommonUtil.getKanbCanConfigInfoByKbCode(kbCode);
	    List<KbProduceDocInfo> kbProduceDocInfos=  new ArrayList<KbProduceDocInfo>();
	    List<KbProduceTodayStatus> kbProduceTodayStatus=  new ArrayList<KbProduceTodayStatus>();
	    List<KbProduceTodayItemNum> kbProduceTodayItemNums=  new ArrayList<KbProduceTodayItemNum>();
	    List<KbProduceTodayTime> kbProduceTodayTimes=  new ArrayList<KbProduceTodayTime>();
	    if (kanbanConfig != null) {
			String areaId = kanbanConfig.getAreaId();
			String dataAuth = kanbanConfig.getDataAuth();			
			kbProduceDocInfos =productKbGetInfoDao.getKbProduceDocInfoByAreaIdAndDataAuth(areaId,dataAuth);
			kbProduceTodayStatus =productKbGetInfoDao.getKbProduceTodayStatusByAreaIdAndDataAuth(areaId,dataAuth);
			kbProduceTodayItemNums =productKbGetInfoDao.getKbProduceTodayItemNumByAreaIdAndDataAuth(areaId,dataAuth);
			kbProduceTodayTimes =productKbGetInfoDao.getKbProduceTodayTimeByAreaIdAndDataAuth(areaId,dataAuth);
		    map2.put("kanbanTitle", kanbanConfig.getKanbanName());
		}
	    map2.put("proTableList", kbProduceDocInfos); 
		map2.put("proTodayStatusList", kbProduceTodayStatus); 
		map2.put("proTodayNumList", kbProduceTodayItemNums);
		map2.put("proTodayTimeList", kbProduceTodayTimes);
		return Result.success(map2); 
	}

}
