package moredev.datacenter.kbcode.workshopcode.servcie.impl;

import com.more.buss.db.kanban.KanbanConfig;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.workshopcode.dao.WorkShopKbDao;
import moredev.datacenter.kbcode.workshopcode.dao.WorkShopKbGetInfoDao;
import moredev.datacenter.kbcode.workshopcode.model.entity.*;
import moredev.datacenter.kbcode.workshopcode.servcie.WorkShopKbGetInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkShopKbGetInfoServiceImpl implements WorkShopKbGetInfoService {

	@Autowired
	private WorkShopKbGetInfoDao workShopKbGetInfoDao;
	
	@Autowired
	private WorkShopKbDao workShopKbDao;

	@Override
	public Response getWorkShopKbGetInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub

		Map<String, Object> map2 = new HashMap<String, Object>();
		String kbCode = StrKit.toString(map.get("kbCode"));
		KanbanConfig kanbanConfig = KbCommonUtil.getKanbCanConfigInfoByKbCode(kbCode);
		// 表数据list
		List<KbWorkShopBasicInfo> kbWorkShopBasicInfos = new ArrayList<KbWorkShopBasicInfo>();
		List<KbWorkShopMoNumberInfo> kbWorkShopMoNumberInfos = new ArrayList<KbWorkShopMoNumberInfo>();
		//List<KbWorkShopWarnInfo> kbWorkShopWarnInfos = new ArrayList<KbWorkShopWarnInfo>();
		List<Map<String,Object>> kbWorkShopGroupPassInfos = new ArrayList<>();
		List<KbWorkShopProductNum> kbWorkShopProductNums = new ArrayList<KbWorkShopProductNum>();
		List<KbWorkShopTopFiveBad> kbWorkShopTopFiveBads = new ArrayList<KbWorkShopTopFiveBad>();
		List<KbWorkShopTimeProduct> kbWorkShopTimeProducts = new ArrayList<KbWorkShopTimeProduct>();
		List<KbWorkShopQualityTrend> kbWorkShopQualityTrends = new ArrayList<KbWorkShopQualityTrend>();
		List<KbWorkShopProductCompare> kbWorkShopProductCompares = new ArrayList<KbWorkShopProductCompare>();
		List<KbWorkShopPassRate> kbWorkShopPassRates = new ArrayList<KbWorkShopPassRate>();
		// 自定义list
		List<Map<String, Object>> workShopBasicInfoList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> workShopLineProductInfoList=new ArrayList<Map<String,Object>>();
		
		if (kanbanConfig != null) {
			// 车间ID
			String workShopId = kanbanConfig.getAreaId();
			String dataAuth = kanbanConfig.getDataAuth();
			// 获取表数据
			kbWorkShopBasicInfos = workShopKbGetInfoDao.getKbWorkShopBasicInfoByAreaIdAndDataAuth(workShopId, dataAuth);
			kbWorkShopMoNumberInfos = workShopKbGetInfoDao.getKbWorkShopMoNumberInfoByAreaIdAndDataAuth(workShopId,
					dataAuth);
			kbWorkShopGroupPassInfos = workShopKbGetInfoDao.getKbWorkShopGroupPassInfoByAreaIdAndDataAuth(workShopId, dataAuth);
		//	kbWorkShopMoNumberInfos = workShopKbDao.getKbWorkShopMoNumberInfoByAreaIdAndDataAuth(workShopId,
					//dataAuth);
			//kbWorkShopWarnInfos = workShopKbGetInfoDao.getKbWorkShopWarnInfoByAreaIdAndDataAuth(workShopId, dataAuth);
			kbWorkShopProductNums = workShopKbGetInfoDao.getKbWorkShopProductNumByAreaIdAndDataAuth(workShopId,
					dataAuth);
			kbWorkShopTopFiveBads = workShopKbGetInfoDao.getKbWorkShopTopFiveBadByAreaIdAndDataAuth(workShopId,
					dataAuth);
			kbWorkShopTimeProducts = workShopKbGetInfoDao.getKbWorkShopTimeProductByAreaIdAndDataAuth(workShopId,
					dataAuth);
			kbWorkShopQualityTrends = workShopKbGetInfoDao.getKbWorkShopQualityTrendByAreaIdAndDataAuth(workShopId,
					dataAuth);
			kbWorkShopProductCompares = workShopKbGetInfoDao.getKbWorkShopProductCompareByAreaIdAndDataAuth(workShopId,
					dataAuth);
			kbWorkShopPassRates = workShopKbGetInfoDao.getKbWorkShopPassRateByAreaIdAndDataAuth(workShopId, dataAuth);

			KbWorkShopBasicInfo kbWorkShopBasicInfo = kbWorkShopBasicInfos.get(0);
			// 车间基础信息
			List<Map<String, Object>> basicPeoPleList = new ArrayList<Map<String, Object>>();
			HashMap<String, Object> basicPeoPleMap = new HashMap<String, Object>();
			basicPeoPleMap.put("dataName", "负责人");
			basicPeoPleMap.put("dataValue", kbWorkShopBasicInfo.getChargePeople());
			basicPeoPleList.add(basicPeoPleMap);

			List<Map<String, Object>> basicInfoList = new ArrayList<Map<String, Object>>();
			HashMap<String, Object> basicInfoMap = new HashMap<String, Object>();
			basicInfoMap.put("dataName", "PPM");
			basicInfoMap.put("dataValue", kbWorkShopBasicInfo.getPpmValue());
			if (StrKit.isNotBlank(kbWorkShopBasicInfo.getPpmStatus())) {
				basicInfoMap.put("status",kbWorkShopBasicInfo.getPpmStatus());
			}
			basicInfoList.add(basicInfoMap);
			HashMap<String, Object> basicInfoMap1 = new HashMap<String, Object>();
			basicInfoMap1.put("dataName", "班次");
			basicInfoMap1.put("dataValue", kbWorkShopBasicInfo.getClassType());
			basicInfoList.add(basicInfoMap1);
			Map<String, Object> workShopBasicInfoMap = new HashMap<String, Object>();
			workShopBasicInfoMap.put("peopleImg", !StrKit.isEmpty(kbWorkShopBasicInfo.getPeopleImg()) ? "/dfs/admin-public/"+kbWorkShopBasicInfo.getPeopleImg() : kbWorkShopBasicInfo.getPeopleImg());
			workShopBasicInfoMap.put("peopleName", kbWorkShopBasicInfo.getPeopleName());
			workShopBasicInfoMap.put("basicPeoPleList", basicPeoPleList);
			workShopBasicInfoMap.put("basicInfoList", basicInfoList);
			workShopBasicInfoList.add(workShopBasicInfoMap);
			workShopLineProductInfoList = kbWorkShopMoNumberInfos.stream().map(item -> {
				Map<String, Object> kbWorkShopMoNumberInfoMap = new HashMap<String, Object>();
				kbWorkShopMoNumberInfoMap.put("seriesName", item.getAreaName());
				kbWorkShopMoNumberInfoMap.put("statusName", "线体状态");
				kbWorkShopMoNumberInfoMap.put("statusValue", item.getStatusName());
				kbWorkShopMoNumberInfoMap.put("totalValue", item.getProduceCountQty());
				kbWorkShopMoNumberInfoMap.put("nowValue", item.getProductQty());
				kbWorkShopMoNumberInfoMap.put("orderName", "制令单号");
				kbWorkShopMoNumberInfoMap.put("orderNo", item.getMoNumber());
				kbWorkShopMoNumberInfoMap.put("oneName", "机种");
				kbWorkShopMoNumberInfoMap.put("oneValue", item.getModelCode());
				kbWorkShopMoNumberInfoMap.put("twoName", "PPM");
				kbWorkShopMoNumberInfoMap.put("twoValue", item.getPpmValue());
				kbWorkShopMoNumberInfoMap.put("threeName", "规格");
				kbWorkShopMoNumberInfoMap.put("threeValue", item.getItemSpec());
				kbWorkShopMoNumberInfoMap.put("fourName", "延时");

			    kbWorkShopMoNumberInfoMap.put("fourValue", item.getDelay());
				kbWorkShopMoNumberInfoMap.put("leftChartName", "FPY");
				kbWorkShopMoNumberInfoMap.put("leftChartValue", item.getFpyValue());
				kbWorkShopMoNumberInfoMap.put("rightChartName", "FPY2");
				kbWorkShopMoNumberInfoMap.put("rightChartValue", item.getFpy2Value());
				return kbWorkShopMoNumberInfoMap;
			}).collect(Collectors.toList());
		    map2.put("kanbanTitle", kanbanConfig.getKanbanName());
		}
		
		Collections.sort(kbWorkShopPassRates, new Comparator<KbWorkShopPassRate>() {
			@Override
			public int compare(KbWorkShopPassRate o1, KbWorkShopPassRate o2) {
				 Integer val1 = Integer.valueOf(StrKit.toString(o1.getDataName()));
	                Integer val2 = Integer.valueOf(StrKit.toString(o2.getDataName()));
	                return val1.compareTo(val2);
			}
        });
		kbWorkShopPassRates.stream()
	    .forEach(item -> item.setDataName(item.getDataName()+ "点"));
		map2.put("workShopBasicInfoList", workShopBasicInfoList);
		//map2.put("workShopPreWarnInfoList", kbWorkShopWarnInfos);
		map2.put("workShopPreGroupPassInfoList", kbWorkShopGroupPassInfos);
		map2.put("workShopLineProductInfoList", workShopLineProductInfoList);
		map2.put("workShopProductNumList", kbWorkShopProductNums);
		map2.put("workShopTopFiveBadList", kbWorkShopTopFiveBads);
		map2.put("workShopTimeProductList", kbWorkShopTimeProducts);
		map2.put("workShopQualityTrendList", kbWorkShopQualityTrends);
		map2.put("workShopProductCompareList", kbWorkShopProductCompares);
		map2.put("workShopPassRateList", kbWorkShopPassRates);
		return Result.success(map2);
	}

}
