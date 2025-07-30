package moredev.datacenter.kbcode.linecode.service.impl;

import com.more.buss.db.kanban.KanbanConfig;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import moredev.common.cls.commonmode.CaledarTimeUtil;
import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.linecode.dao.LineKbDao;
import moredev.datacenter.kbcode.linecode.dao.impl.LineKbDaoImpl;
import moredev.datacenter.kbcode.linecode.model.entity.*;
import moredev.datacenter.kbcode.linecode.service.LineKbServcie;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LineKbServiceImpl implements LineKbServcie {
	private static final Logger LOGGER = LoggerFactory.getLogger(LineKbServiceImpl.class);
	private LineKbDao lineKbDao = new LineKbDaoImpl();

	@Override
	public void addKbLineDocBasicInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbLineDocBasicInfo> kbLineDocBasicInfoList = lineKbDao.getKbLineDocBasicInfo();
		lineKbDao.deleteKbLineDocBasicInfo(kbLineDocBasicInfoList);
		
		
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				String kanbanCode = kanbanConfig.getKanbanCode();
				String areaSn = kanbanConfig.getAreaSn();
				List<KbLineDocBasicInfo> kbLineDocBasicInfos = lineKbDao.getKbLineDocBasicInfoByAreaIdAndDataAuth(areaId, kbDataAuth);
				Map<String, Object> workClassMap = CaledarTimeUtil.getWorkClass(areaSn, kbDataAuth);
				String workClass = StrKit.toString(workClassMap.get("M_GROUP"));
				
				// 获取人员信息
				Map<String, Object> userMap = new HashMap<String, Object>();
				List<Map<String, Object>> kanbCanConfigUserInfos = KbCommonUtil.getKanbCanConfigUserInfo(kanbanCode,
						kbDataAuth,workClass);
				String userName = "";
				String photoNameUrl = "";
				if (kanbCanConfigUserInfos.size() > 0) {
					userMap = kanbCanConfigUserInfos.get(0);
					userName = StrKit.toString(userMap.get("USER_NAME"));
					photoNameUrl = StrKit.toString(userMap.get("PHOTO_NAME"));
				}
				//判断制令单是否上线
				int count = lineKbDao.getExistOnlineMoNumber(areaId, kbDataAuth);
				String status = (count > 0) ? "上线" :  "下线" ;
				//计算UPH
				Map<String, Object> uphMap=lineKbDao.getUphByAreaIdAndDataAuth(areaId,kbDataAuth);
				String proQty = StrKit.toString(uphMap.get("PRO_QTY"));
				BigDecimal uph =StrKit.isNotBlank(proQty)? new BigDecimal(proQty):new BigDecimal(0);
				if (kbLineDocBasicInfos.size() > 0) {
					for(KbLineDocBasicInfo info : kbLineDocBasicInfos) {
						info.setDataAuth(kbDataAuth);
						info.setDeptId(deptId);
						info.setCreateUser(createUser);
						info.setAreaId(areaId);
						info.setPeopleImg(photoNameUrl);
						info.setPeopleName(userName);
						info.setProductionStatus(status);
						info.setUphValue(uph);
					}
					lineKbDao.addKbLineDocBasicInfo(kbLineDocBasicInfos);
				}

			}

		}
	}

	@Override
	public void addKbLineLowWarning() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbLineLowWarning> kbLowWarningList = lineKbDao.getKbLineLowWarning();
		lineKbDao.deleteKbLineLowWarning(kbLowWarningList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				List<KbLineLowWarning> kbLineLowWarnings = lineKbDao.getKbLineLowWarningByAreaIdAndDataAuth(areaId,
						kbDataAuth);
				if (kbLineLowWarnings.size() > 0) {
					kbLineLowWarnings.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					lineKbDao.addKbLineLowWarning(kbLineLowWarnings);
				}

			}

		}
	}

	@Override
	public void addKbLineTimeProduction() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbLineTimeProduction> kbLineTimeProductionList = lineKbDao.getKbLineTimeProduction();
		lineKbDao.deleteKbLineTimeProduction(kbLineTimeProductionList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				List<KbLineTimeProduction> kbLineTimeProductions = lineKbDao
						.getKbLineTimeProductionByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbLineTimeProductions.size() > 0) {
					kbLineTimeProductions.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					lineKbDao.addKbLineTimeProduction(kbLineTimeProductions);
				}

			}

		}
	}

	@Override
	public void addKbLineTopFiveBadRate() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbLineTopFiveBadRate> kbLineFiveBadRateList = lineKbDao.getKbLineTopFiveBadRate();
		lineKbDao.deleteKbLineTopFiveBadRate(kbLineFiveBadRateList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				List<KbLineTopFiveBadRate> kbLineFiveBadRates = lineKbDao.getKbLineTopFiveBadRateByAreaIdAndDataAuth(areaId,
						kbDataAuth);
				if (kbLineFiveBadRates.size() > 0) {
					kbLineFiveBadRates.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					lineKbDao.addKbLineTopFiveBadRate(kbLineFiveBadRates);
				}

			}

		}
	}

	@Override
	public void addKbLineMassPassRate() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbLineMassPassRate> kbLineMassPassRateList = lineKbDao.getKbLineMassPassRate();
		lineKbDao.deleteKbLineMassPassRate(kbLineMassPassRateList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
//				List<KbLineMassPassRate> kbLineMassPassRates = lineKbDao
//						.getKbLineMassPassRateByAreaIdAndDataAuth(areaId, kbDataAuth);
				//计算fyp值
				List<Map<String, Object>> massPassRateList = lineKbDao.massPassRate(areaId, kbDataAuth);
				if(massPassRateList.size()>0) {

					List<String> timeNames = massPassRateList.stream()
					.map(n -> StrKit.toString(n.get("TIME_NAME"))).distinct()
					.collect(Collectors.toList());
	
					List<KbLineMassPassRate>  kbLineMassPassRates=new ArrayList<KbLineMassPassRate>();
					timeNames.stream().forEach(n -> {
						// 2024/08/09 lj #39728 更新计算公式 
//					    List<Map<String, Object>> timeNameList = massPassRateList.stream()
//					        .filter(item -> StrKit.equals(StrKit.toString(item.get("TIME_NAME")), n))
//					        .collect(Collectors.toList());
//					     //求出fyp最终的率
//					     BigDecimal fypRate = timeNameList.stream()
//					    		.map(k-> new BigDecimal(StrKit.toString(k.get("FYP_RATE"))))
//					    		.reduce(BigDecimal.ONE, BigDecimal::multiply).multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP);
						BigDecimal fypRate = massPassRateList.stream()
					        .filter(item -> StrKit.equals(StrKit.toString(item.get("TIME_NAME")), n)).findFirst()
								.map(k-> new BigDecimal(StrKit.toString(k.get("FYP_RATE")))).orElse(BigDecimal.ZERO);

						KbLineMassPassRate kbLineMassPassRate=new  KbLineMassPassRate();
					     kbLineMassPassRate.setId(IdKit.fastSimpleUUID());
					     kbLineMassPassRate.setAreaId(areaId);
					     kbLineMassPassRate.setCreateTime(DateKit.currentTime());
					     kbLineMassPassRate.setCreateUser(createUser);
					     kbLineMassPassRate.setDeptId(deptId);
					     kbLineMassPassRate.setDataAuth(kbDataAuth);
					     kbLineMassPassRate.setDataName(n+"点");
					     kbLineMassPassRate.setDataValue(fypRate);
						 kbLineMassPassRates.add(kbLineMassPassRate);

					});
					lineKbDao.addKbLineMassPassRate(kbLineMassPassRates);
				}

			}

		}
	}

}
