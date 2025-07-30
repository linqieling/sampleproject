package moredev.datacenter.kbcode.receivecode.service.impl;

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
import moredev.datacenter.kbcode.receivecode.dao.ReceiveKbGetInfoDao;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocItemQty;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocPutawayInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocSlow;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocStatus;
import moredev.datacenter.kbcode.receivecode.service.ReceiveKbGetInfoService;

@Service
public class ReceiveKbGetInfoServiceImpl implements ReceiveKbGetInfoService {
	@Autowired
	private ReceiveKbGetInfoDao receiveKbGetInfoDao;
	
	
	@Override
	public Response getReceiveKbInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new  HashMap<String, Object>();
	    String kbCode = StrKit.toString(map.get("kbCode"));
	    KanbanConfig kanbanConfig = KbCommonUtil.getKanbCanConfigInfoByKbCode(kbCode);
	    List<KbReceiveDocInfo> kbReceiveDocInfos=  new ArrayList<KbReceiveDocInfo>();
	    List<KbReceiveDocStatus> kbReceiveDocStatus=  new ArrayList<KbReceiveDocStatus>();
	    List<KbReceiveDocItemQty> kbReceiveDocItemQties=  new ArrayList<KbReceiveDocItemQty>();
	    List<KbReceiveDocSlow> kbReceiveDocSlows=  new ArrayList<KbReceiveDocSlow>();
	    List<KbReceiveDocPutawayInfo> kbReceiveDocPutawayInfos=new ArrayList<KbReceiveDocPutawayInfo>();
	    if (kanbanConfig != null) {
			String areaId = kanbanConfig.getAreaId();
			String dataAuth = kanbanConfig.getDataAuth();			
			kbReceiveDocInfos =receiveKbGetInfoDao.getKbReceiveDocInfoByAreaIdAndDataAuth(areaId,dataAuth);
			kbReceiveDocStatus =receiveKbGetInfoDao.getkbReceiveDocStatuByAreaIdAndDataAuth(areaId,dataAuth);
			kbReceiveDocItemQties =receiveKbGetInfoDao.getkbReceiveDocSlowByAreaIdAndDataAuth(areaId,dataAuth);
			kbReceiveDocSlows =receiveKbGetInfoDao.getKbReceiveDocSlowsByAreaIdAndDataAuth(areaId,dataAuth);
			kbReceiveDocPutawayInfos =receiveKbGetInfoDao.getKbReceiveDocPutawayInfosByAreaIdAndDataAuth(areaId,dataAuth);
		    map2.put("kanbanTitle", kanbanConfig.getKanbanName());
		}
	    map2.put("receiveDocInfoList", kbReceiveDocInfos);// 采购入库单信息
		map2.put("receiveDocStatuList", kbReceiveDocStatus);// 当天单据的状态占比
		map2.put("receiveDocItemQtieList", kbReceiveDocItemQties);// 当日所收物料数量
		map2.put("receiveDocSlowList", kbReceiveDocSlows);// 当天待上架清单
		map2.put("receiveDocPutawayInfoList", kbReceiveDocPutawayInfos);// 当天单据收料耗时
		return Result.success(map2); 
	}

}
