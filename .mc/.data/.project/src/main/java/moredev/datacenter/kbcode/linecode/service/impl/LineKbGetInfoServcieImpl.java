package moredev.datacenter.kbcode.linecode.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.buss.db.kanban.KanbanConfig;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;

import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.linecode.dao.LineKbGetInfoDao;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineDocBasicInfo;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineLowWarning;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineMassPassRate;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTimeProduction;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTopFiveBadRate;
import moredev.datacenter.kbcode.linecode.service.LineKbGetInfoServcie;

@Service
public class LineKbGetInfoServcieImpl implements LineKbGetInfoServcie {
	@Autowired
	private LineKbGetInfoDao lineKbGetInfoDao;

	/**
	 *
	 */
	@Override
	public Response getLineKbGetInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2 = new HashMap<String, Object>();
		String kbCode = StrKit.toString(map.get("kbCode"));
		KanbanConfig kanbanConfig = KbCommonUtil.getKanbCanConfigInfoByKbCode(kbCode);

		List<KbLineDocBasicInfo> kbLineDocBasicInfos = new ArrayList<KbLineDocBasicInfo>();
		List<KbLineLowWarning> kbLineLowWarnings = new ArrayList<KbLineLowWarning>();
		List<KbLineTimeProduction> lbLineTimeProductions = new ArrayList<KbLineTimeProduction>();
		List<KbLineTopFiveBadRate> kbLineTopFiveBadRates = new ArrayList<KbLineTopFiveBadRate>();
		List<KbLineMassPassRate> kbLineMassPassRates = new ArrayList<KbLineMassPassRate>();

		// 车间基本信息
		List<Map<String, Object>> lineWorkShopBasicInfoList = new ArrayList<Map<String, Object>>();
		// 制令单信息
		List<Map<String, Object>> lineBasicInfoList = new ArrayList<Map<String, Object>>();
		// 制令单达成率
		List<Map<String, Object>> lineOrderRateList = new ArrayList<Map<String, Object>>();
		// 工单达成率
		List<Map<String, Object>> lineWorkOrderList = new ArrayList<Map<String, Object>>();
		// 生产数
		List<Map<String, Object>> lineAchieveRateList = new ArrayList<Map<String, Object>>();
		//List<Map<String, Object>> lineLowExtendList=new ArrayList<Map<String,Object>>();
		//低位预警
		Map<String , Object> lineLowExtendMap=new HashMap<String, Object>();
		if (kanbanConfig != null) {
			String areaId = kanbanConfig.getAreaId();
			String dataAuth = kanbanConfig.getDataAuth();
			kbLineDocBasicInfos = lineKbGetInfoDao.getKbLineDocBasicInfoByAreaIdAndDataAuth(areaId, dataAuth);
			kbLineLowWarnings = lineKbGetInfoDao.getkbLineLowWarningsByAreaIdAndDataAuth(areaId, dataAuth);
			lbLineTimeProductions = lineKbGetInfoDao.getlbLineTimeProductionsByAreaIdAndDataAuth(areaId, dataAuth);
			kbLineTopFiveBadRates = lineKbGetInfoDao.getkbLineTopFiveBadRatesByAreaIdAndDataAuth(areaId, dataAuth);
			kbLineMassPassRates = lineKbGetInfoDao.getkbLineMassPassRateByAreaIdAndDataAuth(areaId, dataAuth);

			KbLineDocBasicInfo kbLineDocBasicInfo = kbLineDocBasicInfos.get(0);
			// 基础信息
			List<Map<String, Object>> basicInfoList = new ArrayList<Map<String, Object>>();
			Map<String, Object> basicInfoMap = new HashMap<String, Object>();
			basicInfoMap.put("dataName", "生产情况");
			basicInfoMap.put("dataValue", kbLineDocBasicInfo.getProductionStatus());
			basicInfoList.add(basicInfoMap);
			Map<String, Object> basicInfoMap1 = new HashMap<String, Object>();
			basicInfoMap1.put("dataName", "实际UPH");
			basicInfoMap1.put("dataValue", kbLineDocBasicInfo.getUphValue());
			basicInfoList.add(basicInfoMap1);
			Map<String, Object> workShopMap = new HashMap<String, Object>();
			String peopleImg = kbLineDocBasicInfo.getPeopleImg();
			workShopMap.put("peopleImg", StrKit.isNotEmpty(peopleImg) ? "/dfs/admin-public/"+peopleImg : "");
			workShopMap.put("peopleName", kbLineDocBasicInfo.getPeopleName());
			workShopMap.put("basicInfoList", basicInfoList);
			lineWorkShopBasicInfoList.add(workShopMap);
			// 制令单信息
			Map<String, Object> lineBasicInfoMap1 = new HashMap<String, Object>();
			lineBasicInfoMap1.put("dataName", "制令单信息");
			lineBasicInfoMap1.put("dataValue", kbLineDocBasicInfo.getMoNumber());
			lineBasicInfoList.add(lineBasicInfoMap1);
			Map<String, Object> lineBasicInfoMap2 = new HashMap<String, Object>();
			lineBasicInfoMap2.put("dataName", "加工面");
			lineBasicInfoMap2.put("dataValue", kbLineDocBasicInfo.getProductSide());
			lineBasicInfoList.add(lineBasicInfoMap2);
			Map<String, Object> lineBasicInfoMap3 = new HashMap<String, Object>();
			lineBasicInfoMap3.put("dataName", "机种");
			lineBasicInfoMap3.put("dataValue", kbLineDocBasicInfo.getModelCode());
			lineBasicInfoList.add(lineBasicInfoMap3);
			// 制令单达成率
			Map<String, Object> lineOrderRateMap = new HashMap<String, Object>();
			lineOrderRateMap.put("dataName", "制令单达成率");
			lineOrderRateMap.put("dataValue", kbLineDocBasicInfo.getMoNumberRate());
			lineOrderRateList.add(lineOrderRateMap);
			// 工单达成率
			Map<String, Object> lineWorkOrderMap = new HashMap<String, Object>();
			lineWorkOrderMap.put("dataName", "工单达成率");
			lineWorkOrderMap.put("dataValue", kbLineDocBasicInfo.getProjectRate());
			lineWorkOrderList.add(lineWorkOrderMap);
			// 生产数
			Map<String, Object> numMap = new HashMap<String, Object>();
			numMap.put("unProductNum", kbLineDocBasicInfo.getUnProductNum());
			numMap.put("workProcess", kbLineDocBasicInfo.getWorkProcessNum());
			numMap.put("outputNum", kbLineDocBasicInfo.getOutPutNum());
			lineAchieveRateList.add(numMap);
			if(kbLineLowWarnings.size()>0) {
				KbLineLowWarning kbLineLowWarning = kbLineLowWarnings.get(0);
				lineLowExtendMap.put("warnLine",kbLineLowWarning.getWarnLine());
			}
			lineLowExtendMap.put("proInfoList",kbLineLowWarnings);
			//lineLowExtendList.add(lineLowExtendMap);
		    map2.put("kanbanTitle", kanbanConfig.getKanbanName());
			
		}
		if (MapKit.isEmpty(lineLowExtendMap)) {
			lineLowExtendMap.put("warnLine","");
			lineLowExtendMap.put("proInfoList",new ArrayList());
		}
		map2.put("lineWorkShopBasicInfoList", lineWorkShopBasicInfoList);
		map2.put("lineBasicInfoList", lineBasicInfoList);
		map2.put("lineOrderRateList", lineOrderRateList);
		map2.put("lineWorkOrderList", lineWorkOrderList);
		map2.put("lineAchieveRateList", lineAchieveRateList);
		map2.put("lineTimeProductionList", lbLineTimeProductions);
		map2.put("lineTopFiveBadRateList", kbLineTopFiveBadRates);
		map2.put("lineProductionInfoList", lineLowExtendMap);
		map2.put("lineMassPassRateList", kbLineMassPassRates);
		return Result.success(map2);
	}

}
