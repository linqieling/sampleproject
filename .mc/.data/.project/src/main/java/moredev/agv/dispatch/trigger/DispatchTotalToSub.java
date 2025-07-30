package moredev.agv.dispatch.trigger;

import cn.hutool.core.convert.Convert;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvinfo.model.entity.*;
import moredev.agv.container.vo.WmsPickVo;
import moredev.agv.init.web.service.InitAreaService;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author mkc
 * @version 1.0 developer 2023年7月17日 上午11:38:51 created
 * @Title 总仓到分仓触发器
 * @description 总仓到分仓触发器
 * @ClassName DispatchTotalToSub.java
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 * @see DispatchTotalToSub.java
 * @since 2023年7月17日 上午11:38:51
 */
@SuppressWarnings("unchecked")
public class DispatchTotalToSub implements Job {
	private final Logger log = LoggerFactory.getLogger(DispatchTotalToSub.class);

	/**
	 * TODO 自动调度不知道组织机构，先用默认机构数据
	 */
	String dataAuth = "FA174AFF136D496A87B65443D22357E3";
	String deptId = "5f374e50f4b14de2b43227335901bbf2";
	String userId = "1";

	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		dispatchTotalToSub();
	}

	/**
	 * 抽出来，方便测试
	 * @throws JobExecutionException
	 */
	public void dispatchTotalToSub() throws JobExecutionException {
		InitAreaService initAreaService = new InitAreaService();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> pMap = new HashMap<>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String,Object>> snList = new ArrayList<>();
		Set<String> errorList = new LinkedHashSet<>();
		try {
			//获取系统配置：总仓到分仓的配送时间（系统设置天数）
			IWrapper<SysParameterIni> sysWrapper = WrapperBuilder.create(SysParameterIni.class);
			sysWrapper.eq(SysParameterIni::getVrClass, "AGV002").eq(SysParameterIni::getDataAuth, dataAuth);
			SysParameterIni sysParameterIni = daoSupport.queryForBean(sysWrapper);
			if (sysParameterIni == null) {
				errorList.add("还未配置系统配置：N天计划内不用的物料");
				throw new JobExecutionException("还未配置系统配置：N天计划内不用的物料");
			}
			int day = Convert.toInt(sysParameterIni.getVrValue(), 0);
			if(day <= 0){
				errorList.add("系统配置：N天计划内不用的物料的天数必须大于0");
				throw new JobExecutionException("系统配置：N天计划内不用的物料的天数必须大于0");
			}
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Calendar date = Calendar.getInstance();
			String startDateStr = sdf.format(date.getTime());
			//包含今天，所以要减1
			date.add(Calendar.DATE, day - 1);
			String endDateStr = sdf.format(date.getTime());
			pMap.put("startDate", sdf.parse(startDateStr));
			pMap.put("endDate", sdf.parse(endDateStr));
			String codeIdSelectSql = "SELECT DISTINCT TPPD.ITEM_CODE_ID\n";
			String codeIdFromSql = "FROM T_VPS_ORDER_SORT TVOS\n" +
					"LEFT JOIN T_PM_PROJECT_BASE TPPB ON TVOS.PROJECT_NO = TPPB.PROJECT_NO AND TVOS.DATA_AUTH = TPPB.DATA_AUTH\n" +
					"LEFT JOIN T_CO_BOM TCB ON TCB.ID = TPPB.MODEL_CODE_ID\n" +
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TCB.ITEM_CODE_ID\n" +
					"LEFT JOIN T_PM_PROJECT_DETAIL TPPD ON TPPD.PROJECT_ID = TPPB.ID\n" +
					"JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = TPPD.ITEM_CODE_ID\n" +
					"WHERE (TPPB.OUTPUT_QTY IS NULL OR TPPB.OUTPUT_QTY < TPPB.PLAN_QTY)\n" +
					"AND (TPPB.PLAN_START <= :endDate OR TPPB.PLAN_END_TIME >= :startDate)\n";
			//获取近N天排程的BOM物料
			List<Map<String, Object>> itemCodeList = daoSupport.queryForMapList(codeIdSelectSql + codeIdFromSql, pMap);
			if(CollKit.isEmpty(itemCodeList)){
				errorList.add("近" + day + "天计划内没有可以配送的物料");
				throw new JobExecutionException("近" + day + "天计划内没有可以配送的物料");
			}

			//一、获取近N天的不用的物料的配送基础数据配置（容器都是按照最高库存配送的，所以无需回库）
			IWrapper<AgvConfig> configWrapper = WrapperBuilder.create(AgvConfig.class);
			configWrapper.eq(AgvConfig::getDataAuth, dataAuth);
			List<AgvConfig> agvConfigList = daoSupport.queryForBeanList("SELECT * FROM T_AGV_CONFIG TAC WHERE TAC.ITEM_CODE_ID NOT IN (\n" + codeIdSelectSql + codeIdFromSql + "\nUNION ALL\n" +
					"    SELECT TAC2.CONTAINER_CODE_ID \n" +
					"    FROM T_AGV_CONTAINER TAC2)", AgvConfig.class);
			for (AgvConfig agvConfig : agvConfigList) {
				//物料从分仓返回总仓
				resMap = materialSubToTotalStorage(agvConfig);
				if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code"))) && StrKit.isNotBlank(resMap.get("msg"))) {
					errorList.add("物料从分仓返回总仓失败：" + resMap.get("msg"));
				}
				if(resMap.containsKey("result")){
					snList = (List<Map<String, Object>>) resMap.get("result");
					//发送任务到AGV
					resMap = initAreaService.saveLog(snList, "0", "1", dataAuth, deptId, userId, 0);
					if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code"), ""))) {
						errorList.add("物料从分仓返回总仓调度任务日志记录失败" + resMap.get("msg"));
					}
				}
			}

			//二、获取近N天的需要配送的物料的配送基础数据配置(物料)
			agvConfigList = daoSupport.queryForBeanList("SELECT * FROM T_AGV_CONFIG TAC WHERE TAC.ITEM_CODE_ID IN (\n" + codeIdSelectSql + codeIdFromSql + ")", AgvConfig.class);
			for (AgvConfig agvConfig : agvConfigList) {
				//物料补料
				//获取物料信息
				IWrapper<CoItem> itemWrapper = WrapperBuilder.create(CoItem.class);
				itemWrapper.eq(CoItem::getId, agvConfig.getItemCodeId());
				CoItem itemInfo = daoSupport.queryForBean(itemWrapper);

				//获取需要配送物料的总数(工单排序是排的工单主表的物料，不取工单排序表的计划数，而是取原计划的计划数量-已产出的数量，配送需要配送BOM，所以需要乘以BOM的用量)
				String residuePlanQtrSql = "SELECT SUM((PLAN_QTY - OUTPUT_QTY) * ITEM_QTY) AS RESIDUE_PLAN_QTY FROM (\n" +
						"    SELECT CASE WHEN TPPB.OUTPUT_QTY IS NULL THEN 0 ELSE TPPB.OUTPUT_QTY END AS OUTPUT_QTY,TPPB.PLAN_QTY,TPPD.ITEM_QTY\n" + codeIdFromSql +
						"    AND TPPD.ITEM_CODE_ID = :itemCodeId\n" +
						") T\n";
				pMap.put("itemCodeId", agvConfig.getItemCodeId());
				BigDecimal totalNum = Convert.toBigDecimal(daoSupport.queryForObject(residuePlanQtrSql, pMap, BigDecimal.class), BigDecimal.ZERO);
				if (totalNum.compareTo(BigDecimal.ZERO) <= 0) {
					errorList.add("物料：" + itemInfo.getItemName() + "近" + day + "天的计划量是0，请检查排程数据！");
					continue;
				}
				resMap = materialTotalToSubStorage(agvConfig, totalNum);
				if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
					errorList.add("物料从总仓配送到分仓失败：" + resMap.get("msg"));
				} else {
					errorList.add("物料从总仓配送到分仓成功：" + resMap.get("msg"));
				}
				if (resMap.containsKey("result")) {
					snList = (List<Map<String, Object>>) resMap.get("result");
					//发送任务到AGV
					resMap = initAreaService.saveLog(snList, "0", "1", dataAuth, deptId, userId, 0);
					if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code"), ""))) {
						errorList.add("物料从总仓配送到分仓调度任务日志记录失败" + resMap.get("msg"));
					}
				}
			}

			List<String> containerIdList = new ArrayList<>();
			codeIdSelectSql = "SELECT DISTINCT TCI.ID\n";
			//三、获取近N天的需要配送的物料的配送基础数据配置(容器配送)
			agvConfigList = daoSupport.queryForBeanList("SELECT * FROM T_AGV_CONFIG TAC WHERE TAC.ITEM_CODE_ID IN (\n" + codeIdSelectSql + codeIdFromSql + ")", AgvConfig.class);
			for (AgvConfig agvConfig : agvConfigList) {
				//物料配置的首工序容器和非首工序容器都需要配送
				List<String> materialContainerIdList = new ArrayList<>();
				String firstContainerId = agvConfig.getGroupContainer();
				String otherContainerId = agvConfig.getContainerCodeId();
				if (StrKit.isNotBlank(firstContainerId)) {
					materialContainerIdList.add(firstContainerId);
				}
				if (StrKit.isNotBlank(otherContainerId)) {
					materialContainerIdList.add(otherContainerId);
				}
				//循环容器，按照最高库存补
				for (String containerCodeId : materialContainerIdList) {
					if (containerIdList.contains(containerCodeId)) {
						continue;
					}
					//放入容器ID列表，防止重复配送
					containerIdList.add(containerCodeId);
					//获取容器信息
					IWrapper<CoItem> itemWrapper = WrapperBuilder.create(CoItem.class);
					itemWrapper.eq(CoItem::getId, containerCodeId);
					CoItem itemInfo = daoSupport.queryForBean(itemWrapper);
					//获取容器的配送基础数据配置
					IWrapper<AgvConfig> containerConfigWrapper = WrapperBuilder.create(AgvConfig.class);
					containerConfigWrapper.eq(AgvConfig::getItemCodeId, containerCodeId);
					AgvConfig containerConfig = daoSupport.queryForBean(containerConfigWrapper);
					if (containerConfig == null) {
						errorList.add("容器：" + itemInfo.getItemName() + "还未配置配送基础数据配置！");
					} else {
						resMap = containerTotalToSubStorage(containerConfig);
						if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
							errorList.add("容器从总仓配送到分仓失败：" + resMap.get("msg"));
						} else {
							errorList.add("容器从总仓配送到分仓成功：" + resMap.get("msg"));
						}
						if (resMap.containsKey("result")) {
							snList = (List<Map<String, Object>>) resMap.get("result");
							//发送任务到AGV
							resMap = initAreaService.saveLog(snList, "1", "1", dataAuth, deptId, userId, 0);
							if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code"), ""))) {
								errorList.add("容器从总仓配送到分仓调度任务日志记录失败" + resMap.get("msg"));
							}
						}
					}
				}
			}
			log.error("总仓到分仓触发器错误信息:{}\n", StringUtils.join(errorList, "/"));
		} catch (Exception e) {
			throw new JobExecutionException("总仓到分仓触发器异常:" + e.getMessage());
		}
	}

	/**
	 * 物料从分仓返回总仓（容器只会按照最高库存配送，所以不需要回库，除非是在工单BOM里面，但是一般不会出现这种情况）
	 * @param agvConfig
	 * @return
	 */
	public Map<String, Object> materialSubToTotalStorage(AgvConfig agvConfig) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> pMap = new HashMap<>();
		//获取物料信息
		IWrapper<CoItem> itemWrapper = WrapperBuilder.create(CoItem.class);
		itemWrapper.eq(CoItem::getId, agvConfig.getItemCodeId());
		CoItem itemInfo = daoSupport.queryForBean(itemWrapper);

		List<String> inAreaIdList = new ArrayList<>();
		List<String> configInAreaList = new ArrayList<>();
		if (StrKit.isNotBlank(agvConfig.getSecondInWh())) {
			configInAreaList.add(agvConfig.getSecondInWh());
		}
		if (StrKit.isNotBlank(agvConfig.getInWhId())) {
			configInAreaList.add(agvConfig.getInWhId());
		}
		if (configInAreaList.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "物料：" + itemInfo.getItemName() + "还未配置入库仓库！");
			return resMap;
		}
		String stockSnSql = "SELECT T.ITEM_LOT,T.ITEM_QTY,T.ITEM_SN,T.ITEM_CODE_ID,T.ITEM_CODE,T.STORAGE_ID AS FROM_AREA_ID,TAA.AREA_TYPE,T.AGV_CONTAINER_ID,\n" +
				"TACP.FIRST_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.THREE_STORAGE_TYPE,TACP.FOUR_STORAGE_TYPE,TACP.FIVE_STORAGE_TYPE,\n" +
				"TACP.SIX_STORAGE_TYPE,TACP.SEVEN_STORAGE_TYPE,TACP.EIGHT_STORAGE_TYPE,TACP.NINE_STORAGE_TYPE\n" +
				"FROM T_WMS_STOCK_INFO T\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = T.STORAGE_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = T.STORAGE_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA3.SUPERIOR_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA1 ON TWA1.ID = TWA2.SUPERIOR_ID\n" +
				"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA3.ID\n" +
				"LEFT JOIN T_AGV_CONTAINER TAC ON TAC.ID = T.AGV_CONTAINER_ID\n" +
				"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC.CONTAINER_CODE_ID\n" +
				"WHERE (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
				"AND T.ITEM_CODE_ID = :itemCodeId\n";
		pMap.put("itemCodeId",agvConfig.getItemCodeId());
		//先判断当前配置的配送仓级别
		IWrapper<WmsArea> deliveryAreaTypeWrapper = WrapperBuilder.create(WmsArea.class);
		deliveryAreaTypeWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
		WmsArea deliveryAreaTypeInfo = daoSupport.queryForBean(deliveryAreaTypeWrapper);
		if ("1".equals(deliveryAreaTypeInfo.getAreaType())) {
			stockSnSql += " AND TWA1.ID = :deliveryAreaId\n";
		} else if ("2".equals(deliveryAreaTypeInfo.getAreaType())) {
			stockSnSql += " AND TWA2.ID = :deliveryAreaId\n";
		} else {
			stockSnSql += " AND TWA3.ID = :deliveryAreaId\n";
		}
		pMap.put("deliveryAreaId", agvConfig.getDeliveryWhId());
		//获取配送仓下的库存SN
		List<Map<String, Object>> stockSnList = daoSupport.queryForMapList(stockSnSql, pMap);
		List<Map<String, Object>> snList = new ArrayList<>();
		List<String> agvContainerIdList = new ArrayList<>();
		if(!stockSnList.isEmpty()){
			//一个容器可以存放多个物料SN，所以根据容器进行分组
			Map<String,List<Map<String,Object>>> groupMap = stockSnList.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("AGV_CONTAINER_ID"), "")));
			//循环配送仓下的SN，获取入库库位
			for (Map<String, Object> stockSnMap : stockSnList) {
				String agvContainerId = Convert.toStr(stockSnMap.get("AGV_CONTAINER_ID"));
				//如果SN对应的容器已经分配过，则跳过
				if(agvContainerIdList.contains(agvContainerId)){
					continue;
				}
				agvContainerIdList.add(agvContainerId);
				//获取容器配置的优先级库位
				Set<String> storageTypeSet = new LinkedHashSet<>();
				String firstStorageType = Convert.toStr(stockSnMap.get("FIRST_STORAGE_TYPE"));
				String secondStorageType = Convert.toStr(stockSnMap.get("SECOND_STORAGE_TYPE"));
				String threeStorageType = Convert.toStr(stockSnMap.get("THREE_STORAGE_TYPE"));
				String fourStorageType = Convert.toStr(stockSnMap.get("FOUR_STORAGE_TYPE"));
				String fiveStorageType = Convert.toStr(stockSnMap.get("FIVE_STORAGE_TYPE"));
				String sixStorageType = Convert.toStr(stockSnMap.get("SIX_STORAGE_TYPE"));
				String sevenStorageType = Convert.toStr(stockSnMap.get("SEVEN_STORAGE_TYPE"));
				String eightStorageType = Convert.toStr(stockSnMap.get("EIGHT_STORAGE_TYPE"));
				String nineStorageType = Convert.toStr(stockSnMap.get("NINE_STORAGE_TYPE"));
				storageTypeSet.add(firstStorageType);
				storageTypeSet.add(secondStorageType);
				storageTypeSet.add(threeStorageType);
				storageTypeSet.add(fourStorageType);
				storageTypeSet.add(fiveStorageType);
				storageTypeSet.add(sixStorageType);
				storageTypeSet.add(sevenStorageType);
				storageTypeSet.add(eightStorageType);
				storageTypeSet.add(nineStorageType);
				//按照入库仓 》 次优先级入库仓的顺序获取入库库位
				for (String inAreaId : configInAreaList) {
					//先判断当前配置的入库仓级别
					IWrapper<WmsArea> areaTypeWrapper = WrapperBuilder.create(WmsArea.class);
					areaTypeWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
					WmsArea areaTypeInfo = daoSupport.queryForBean(areaTypeWrapper);
					String areaSql = "";
					if ("1".equals(areaTypeInfo.getAreaType())) {
						areaSql = " AND TWA1.ID = :inAreaId\n";
					} else if ("2".equals(areaTypeInfo.getAreaType())) {
						areaSql = " AND TWA2.ID = :inAreaId\n";
					} else {
						areaSql = " AND TWA3.ID = :inAreaId\n";
					}
					pMap.put("inAreaId", inAreaId);
					String inAreaSql = "SELECT TWA3.ID \n" +
							"FROM T_WMS_AREA TWA3\n" +
							"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA3.SUPERIOR_ID\n" +
							"LEFT JOIN T_WMS_AREA TWA1 ON TWA1.ID = TWA2.SUPERIOR_ID\n" +
							"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA3.ID\n" +
							"LEFT JOIN (\n" +
							"    SELECT SUM(TWSI.ITEM_QTY) ITEM_QTY,TWSI.STORAGE_ID\n" +
							"    FROM T_WMS_STOCK_INFO TWSI\n" +
							"    GROUP BY TWSI.STORAGE_ID\n" +
							") TWSI ON TWSI.STORAGE_ID = TWA3.ID\n" +
							"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA3.ID\n" +
							"WHERE (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
							"AND (TWSI.ITEM_QTY IS NULL OR TWSI.ITEM_QTY = 0)\n" +
							"AND TAA.AREA_TYPE = :storageType\n";
					//过滤已经分配的入库库位
					if(!inAreaIdList.isEmpty()){
						inAreaSql += "AND TWA3.ID NOT IN ('" + StringUtils.join(inAreaIdList, "','") + "')\n";
					}
					String orderSql = " ORDER BY TWA3.AREA_SN\n";
					String toAreaId = "";
					//循环容器的优先级库位类型
					for (String storageType : storageTypeSet) {
						pMap.put("storageType", storageType);
						//根据库位类型获取空闲的、未被使用的入库仓库位
						List<Map<String, Object>> inStorageList = daoSupport.queryForMapList(inAreaSql + areaSql + orderSql, pMap);
						if(!inStorageList.isEmpty()){
							//只获取第一个库位即可
							toAreaId = Convert.toStr(inStorageList.get(0).get("ID"));
							break;
						}
					}
					//有值，说明已经找到可以入库的库位
					if(StrKit.isNotBlank(toAreaId)){
						inAreaIdList.add(toAreaId);
						//根据SN绑定的容器，获取当前容器下的所有物料SN
						List<Map<String,Object>> groupSnList = groupMap.get(agvContainerId);
						for (Map<String, Object> groupSnMap : groupSnList) {
							groupSnMap.put("TO_AREA_ID", toAreaId);
						}
						snList.addAll(groupSnList);
						break;
					}
				}
			}
			if (snList.isEmpty()) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "物料：" + itemInfo.getItemName() + "没有可配送入库的库位！");
				return resMap;
			}
			//TODO 无法回库的物料SN怎么处理
			resMap.put("result", snList);
		}
		resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
		return resMap;
	}

	/**
	 * 物料从总仓到分仓
	 * @param agvConfig
	 * @param totalNum 剩余计划量
	 * @return
	 */
	public Map<String, Object> materialTotalToSubStorage(AgvConfig agvConfig,BigDecimal totalNum) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> pMap = new HashMap<>();
		Set<String> errorList = new LinkedHashSet<>();
		//获取物料信息
		IWrapper<CoItem> itemWrapper = WrapperBuilder.create(CoItem.class);
		itemWrapper.eq(CoItem::getId, agvConfig.getItemCodeId());
		CoItem itemInfo = daoSupport.queryForBean(itemWrapper);

		//一个物料在不同的线体，类型是不同的，AB类物料出库时不允许同一个容器中存放不同的物料
		List<AgvLineItem> lineItemList = daoSupport.queryForBeanList("SELECT TALI.ITEM_TYPE FROM T_AGV_LINE_ITEM TALI WHERE TALI.ITEM_CODE_ID = ?", new Object[]{agvConfig.getItemCodeId()}, AgvLineItem.class);
		if (lineItemList == null || lineItemList.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "当前物料：" + itemInfo.getItemName() + "还未配置物料类型！");
			return resMap;
		}
		String itemTypes = StringUtils.join(lineItemList.stream().map(AgvLineItem::getItemType).collect(Collectors.toList()), ",");
		boolean hasMoreItemType = itemTypes.contains("A") || itemTypes.contains("B");

		//物料配置的入库仓和次优先级入库仓
		List<String> inAreaList = new ArrayList<>();
		if (StrKit.isNotBlank(agvConfig.getSecondInWh())) {
			inAreaList.add(agvConfig.getSecondInWh());
		}
		if (StrKit.isNotBlank(agvConfig.getInWhId())) {
			inAreaList.add(agvConfig.getInWhId());
		}
		if (inAreaList.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "物料：" + itemInfo.getItemName() + "还未配置入库仓库！");
			return resMap;
		}

		//获取需要配送的总数
		resMap = getFillNumber(agvConfig, totalNum);
		if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
			return resMap;
		}
		BigDecimal fillNum = Convert.toBigDecimal(resMap.get("fillNum"));

		//获取总仓到分仓的拣货策略
		resMap = getPickSql();
		if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
			return resMap;
		}
		String orderStr = Convert.toStr(resMap.get("orderStr"));
		String orderSql = "";
		if (StrKit.isNotBlank(orderStr)) {
			orderSql = " ORDER BY " + orderStr;
		} else {
			//默认按照入库时间降序
			orderSql = " ORDER BY T.INSTOCK_TIME DESC\n";
		}

		List<Map<String, Object>> snList = new ArrayList<>();
		//根据次优先级入库仓 》 入库仓的顺序循环获取SN
		for (String inAreaId : inAreaList) {
			String stockSnSql = "SELECT T.ITEM_LOT,T.ITEM_QTY,T.ITEM_SN,T.ITEM_CODE_ID,T.ITEM_CODE,T.STORAGE_ID AS FROM_AREA_ID,TAA.AREA_TYPE,T.AGV_CONTAINER_ID,TWSI.ITEM_COUNT,\n" +
					"TACP.FIRST_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.THREE_STORAGE_TYPE,TACP.FOUR_STORAGE_TYPE,TACP.FIVE_STORAGE_TYPE,\n" +
					"TACP.SIX_STORAGE_TYPE,TACP.SEVEN_STORAGE_TYPE,TACP.EIGHT_STORAGE_TYPE,TACP.NINE_STORAGE_TYPE\n" +
					"FROM T_WMS_STOCK_INFO T\n" +
					"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = T.STORAGE_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = T.STORAGE_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA3.SUPERIOR_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA1 ON TWA1.ID = TWA2.SUPERIOR_ID\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA3.ID\n" +
					"LEFT JOIN T_AGV_CONTAINER TAC ON TAC.ID = T.AGV_CONTAINER_ID\n" +
					"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC.CONTAINER_CODE_ID\n" +
					"LEFT JOIN (\n" +
					"    SELECT COUNT(DISTINCT TWSI.ITEM_CODE_ID) ITEM_COUNT,TWSI.AGV_CONTAINER_ID\n" +
					"    FROM T_WMS_STOCK_INFO TWSI \n" +
					"    GROUP BY TWSI.AGV_CONTAINER_ID\n" +
					") TWSI ON TWSI.AGV_CONTAINER_ID = T.AGV_CONTAINER_ID\n" +
					"WHERE (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
					"AND T.ITEM_CODE_ID = :itemCodeId\n";
			pMap.put("itemCodeId", agvConfig.getItemCodeId());
			//先判断当前配置的入库仓级别
			IWrapper<WmsArea> areaTypeWrapper = WrapperBuilder.create(WmsArea.class);
			areaTypeWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
			WmsArea areaTypeInfo = daoSupport.queryForBean(areaTypeWrapper);
			String areaSql = "";
			if ("1".equals(areaTypeInfo.getAreaType())) {
				areaSql = " AND TWA1.ID = :inAreaId\n";
			} else if ("2".equals(areaTypeInfo.getAreaType())) {
				areaSql = " AND TWA2.ID = :inAreaId\n";
			} else {
				areaSql = " AND TWA3.ID = :inAreaId\n";
			}
			pMap.put("inAreaId", inAreaId);
			//获取总仓下的SN
			List<Map<String, Object>> stockSnList = daoSupport.queryForMapList(stockSnSql + areaSql + orderSql, pMap);
			if (stockSnList != null && !stockSnList.isEmpty()) {
				stockSnList = MapKeyToUpperCase.upperCaseMapList(stockSnList);
				List<Map<String, Object>> stockSnListNew = new ArrayList<>(stockSnList);
				//判断当前物料是不是有多种类型，如果包含AB类且一个容器中还存放了其他物料则不允许出库
				for (Map<String, Object> stockSnMap : stockSnList) {
					String itemSn = Convert.toStr(stockSnMap.get("ITEM_SN"));
					int itemCount = Convert.toInt(stockSnMap.get("ITEM_COUNT"),1);
					//判断当前容器中是否还存放了其他物料
					if (itemCount > 1 && hasMoreItemType) {
						stockSnListNew.remove(stockSnMap);
						errorList.add("SN：" + itemSn + "对应的容器绑定了其他物料，无法出库！");
					}
				}
				snList.addAll(stockSnListNew);
			}
		}
		if (snList.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg",  "物料：" + itemInfo.getItemName() + "没有可配送的数据！" + StringUtils.join(errorList, "/"));
			return resMap;
		}

		//获取空闲的配送仓信息
		String deliveryStorageSql = "SELECT TWA3.ID,TWA3.AREA_SN,TWA3.AREA_NAME,TALA.IS_EXCLUSIVE,TALA.IS_PUBLIC \n" +
				"FROM T_WMS_AREA TWA3\n" +
				"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA3.SUPERIOR_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA1 ON TWA1.ID = TWA2.SUPERIOR_ID\n" +
				"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA3.ID\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA3.ID\n" +
				"LEFT JOIN T_AGV_LINE_AREA TALA ON TALA.WH_ID = TWA3.ID\n" +
				"WHERE (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
				"AND TAA.AREA_TYPE = :deliveryStorageType\n";
		//先判断当前配置的配送仓级别
		IWrapper<WmsArea> deliveryAreaTypeWrapper = WrapperBuilder.create(WmsArea.class);
		deliveryAreaTypeWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
		WmsArea deliveryAreaTypeInfo = daoSupport.queryForBean(deliveryAreaTypeWrapper);
		if ("1".equals(deliveryAreaTypeInfo.getAreaType())) {
			deliveryStorageSql += " AND TWA1.ID = :deliveryAreaId\n";
		} else if ("2".equals(deliveryAreaTypeInfo.getAreaType())) {
			deliveryStorageSql += " AND TWA2.ID = :deliveryAreaId\n";
		} else {
			deliveryStorageSql += " AND TWA3.ID = :deliveryAreaId\n";
		}
		pMap.put("deliveryAreaId", agvConfig.getDeliveryWhId());
		List<String> toAreaIdList = new ArrayList<>();
		List<String> agvContainerIdList = new ArrayList<>();
		List<Map<String, Object>> snListNew = new ArrayList<>();
		//容器可以存放多个SN，所以根据容器ID分组，每次都是整个容器配送
		Map<String, List<Map<String, Object>>> containerGroupMap = snList.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("AGV_CONTAINER_ID"), "")));
		//循环容器SN，获取适合的配送库位
		for (Map<String, Object> snMap : snList) {
			if (fillNum.compareTo(BigDecimal.ZERO) <= 0) {
				break;
			}
			String agvContainerId = Convert.toStr(snMap.get("AGV_CONTAINER_ID"));
			if(agvContainerIdList.contains(agvContainerId)){
				continue;
			}
			//获取容器配置的优先级库位(出库时按照优先级9-1出)
			Set<String> storageTypeSet = new LinkedHashSet<>();
			String firstStorageType = Convert.toStr(snMap.get("FIRST_STORAGE_TYPE"));
			String secondStorageType = Convert.toStr(snMap.get("SECOND_STORAGE_TYPE"));
			String threeStorageType = Convert.toStr(snMap.get("THREE_STORAGE_TYPE"));
			String fourStorageType = Convert.toStr(snMap.get("FOUR_STORAGE_TYPE"));
			String fiveStorageType = Convert.toStr(snMap.get("FIVE_STORAGE_TYPE"));
			String sixStorageType = Convert.toStr(snMap.get("SIX_STORAGE_TYPE"));
			String sevenStorageType = Convert.toStr(snMap.get("SEVEN_STORAGE_TYPE"));
			String eightStorageType = Convert.toStr(snMap.get("EIGHT_STORAGE_TYPE"));
			String nineStorageType = Convert.toStr(snMap.get("NINE_STORAGE_TYPE"));
			storageTypeSet.add(nineStorageType);
			storageTypeSet.add(eightStorageType);
			storageTypeSet.add(sevenStorageType);
			storageTypeSet.add(sixStorageType);
			storageTypeSet.add(fiveStorageType);
			storageTypeSet.add(fourStorageType);
			storageTypeSet.add(threeStorageType);
			storageTypeSet.add(secondStorageType);
			storageTypeSet.add(firstStorageType);

			String deliveryStorageType = Convert.toStr(snMap.get("AREA_TYPE"), "");
			pMap.put("deliveryStorageType", deliveryStorageType);
			String toAreaIdSql = "";
			//过滤掉已经分配的库位
			if (!toAreaIdList.isEmpty()) {
				toAreaIdSql = "AND TWA3.ID NOT IN ('" + StringUtils.join(toAreaIdList, "','") + "')\n";
			}
			String deliveryStorageOrderSql = " ORDER BY TWA3.AREA_SN\n";
			String toAreaId = "";
			//循环总仓SN对应容器的库位优先级，获取配送的库位
			for (String storageType : storageTypeSet) {
				pMap.put("storageType", storageType);
				//根据库位类型获取空闲的、未被使用的配送仓下的库位
				//先获取专用库位
				String exclusivePublicSql = "AND TALA.IS_EXCLUSIVE = '1'\n";
				List<Map<String, Object>> deliveryStorageList = daoSupport.queryForMapList(deliveryStorageSql + toAreaIdSql + exclusivePublicSql + deliveryStorageOrderSql, pMap);
				if(deliveryStorageList == null || deliveryStorageList.isEmpty()){
					//获取公用库位
					exclusivePublicSql = "AND TALA.IS_PUBLIC = '1'\n";
					deliveryStorageList = daoSupport.queryForMapList(deliveryStorageSql + toAreaIdSql + exclusivePublicSql + deliveryStorageOrderSql, pMap);
					if (deliveryStorageList == null || deliveryStorageList.isEmpty()) {
						//都获取不到，则随机分配
						deliveryStorageList = daoSupport.queryForMapList(deliveryStorageSql + toAreaIdSql + deliveryStorageOrderSql, pMap);
						if (deliveryStorageList != null && !deliveryStorageList.isEmpty()) {
							//只获取第一个库位即可
							toAreaId = Convert.toStr(deliveryStorageList.get(0).get("ID"));
							break;
						}
					}
				}
			}
			//有值，说明已经找到可以入库的库位
			if (StrKit.isNotBlank(toAreaId)) {
				toAreaIdList.add(toAreaId);
				agvContainerIdList.add(agvContainerId);
				//根据SN绑定的容器，获取当前容器下的所有物料SN
				List<Map<String, Object>> groupSnList = containerGroupMap.get(agvContainerId);
				for (Map<String, Object> groupSnMap : groupSnList) {
					groupSnMap.put("TO_AREA_ID", toAreaId);
				}
				//剩余补充数量需要减去当前容器内所有物料SN的总数
				BigDecimal itemQtySum = Convert.toBigDecimal(groupSnList.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"), 0d)).sum(),BigDecimal.ZERO);
				fillNum = fillNum.subtract(itemQtySum);
				snListNew.addAll(groupSnList);
			}
		}
		if (snListNew.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "物料：" + itemInfo.getItemName() + "没有可配送的数据！" + StringUtils.join(errorList, "/"));
			return resMap;
		}
		resMap.put("result", snListNew);
		if (fillNum.compareTo(BigDecimal.ZERO) > 0) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "物料：" + itemInfo.getItemName() + "还需配送的数量：" + fillNum + "，但是库存不足或无可配送库位！" + StringUtils.join(errorList, "/"));
		}else{
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("msg", "物料：" + itemInfo.getItemName() + "获取配送数据成功！" + StringUtils.join(errorList, "/"));
		}
		return resMap;
	}

	/**
	 * 容器从总仓到分仓
	 * @param agvConfig
	 * @return
	 */
	public Map<String, Object> containerTotalToSubStorage(AgvConfig agvConfig) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> pMap = new HashMap<>();
		//获取容器信息、配送库位信息、容器对应的优先级配置
		IWrapper<CoItem> itemWrapper = WrapperBuilder.create(CoItem.class);
		itemWrapper.eq(CoItem::getId, agvConfig.getItemCodeId());
		CoItem itemInfo = daoSupport.queryForBean(itemWrapper);
		IWrapper<AgvContainerPriority> containerPriorityWrapper = WrapperBuilder.create(AgvContainerPriority.class);
		containerPriorityWrapper.eq(AgvContainerPriority::getContainerCodeId, agvConfig.getItemCodeId());
		AgvContainerPriority containerPriorityInfo = daoSupport.queryForBean(containerPriorityWrapper);
		//出库要按照容器配置的库位优先级反着出
		Set<String> storageTypeSet = new LinkedHashSet<>();
		String firstStorageType = containerPriorityInfo.getFirstStorageType();
		String secondStorageType = containerPriorityInfo.getSecondStorageType();
		String threeStorageType = containerPriorityInfo.getThreeStorageType();
		String fourStorageType = containerPriorityInfo.getFourStorageType();
		String fiveStorageType = containerPriorityInfo.getFiveStorageType();
		String sixStorageType = containerPriorityInfo.getSixStorageType();
		String sevenStorageType = containerPriorityInfo.getSevenStorageType();
		String eightStorageType = containerPriorityInfo.getEightStorageType();
		String nineStorageType = containerPriorityInfo.getNineStorageType();
		storageTypeSet.add(nineStorageType);
		storageTypeSet.add(eightStorageType);
		storageTypeSet.add(sevenStorageType);
		storageTypeSet.add(sixStorageType);
		storageTypeSet.add(fiveStorageType);
		storageTypeSet.add(fourStorageType);
		storageTypeSet.add(threeStorageType);
		storageTypeSet.add(secondStorageType);
		storageTypeSet.add(firstStorageType);

		List<String> inAreaList = new ArrayList<>();
		if (StrKit.isNotBlank(agvConfig.getSecondInWh())) {
			inAreaList.add(agvConfig.getSecondInWh());
		}
		if (StrKit.isNotBlank(agvConfig.getInWhId())) {
			inAreaList.add(agvConfig.getInWhId());
		}
		if (inAreaList.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "容器：" + itemInfo.getItemName() + "还未配置入库仓库！");
			return resMap;
		}

		//获取需要配送的总数
		resMap = getFillNumber(agvConfig, BigDecimal.ZERO);
		if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
			return resMap;
		}
		BigDecimal fillNum = Convert.toBigDecimal(resMap.get("fillNum"));

		//获取总仓到分仓的拣货策略
		resMap = getPickSql();
		if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
			return resMap;
		}
		String orderStr = Convert.toStr(resMap.get("orderStr"));
		String orderSql = "";
		if (StrKit.isNotBlank(orderStr)) {
			orderSql = " ORDER BY " + orderStr;
		} else {
			//默认按照入库时间降序
			orderSql = " ORDER BY T.INSTOCK_TIME DESC\n";
		}

		List<Map<String, Object>> snList = new ArrayList<>();
		//根据次优先级入库仓 》 入库仓的顺序循环获取SN
		for (String inAreaId : inAreaList) {
			//先判断当前配置的入库仓级别
			IWrapper<WmsArea> areaTypeWrapper = WrapperBuilder.create(WmsArea.class);
			areaTypeWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
			WmsArea areaTypeInfo = daoSupport.queryForBean(areaTypeWrapper);
			String areaSql = "";
			if ("1".equals(areaTypeInfo.getAreaType())) {
				areaSql = " AND TWA1.ID = :areaId\n";
			} else if ("2".equals(areaTypeInfo.getAreaType())) {
				areaSql = " AND TWA2.ID = :areaId\n";
			} else {
				areaSql = " AND TWA3.ID = :areaId\n";
			}
			pMap.put("areaId", inAreaId);

			String stockSnSql = "SELECT T.ITEM_LOT,T.ITEM_QTY,T.ITEM_SN,T.ITEM_CODE_ID,T.ITEM_CODE,T.STORAGE_ID AS FROM_AREA_ID,TAA.AREA_TYPE\n" +
					"FROM T_WMS_STOCK_INFO T\n" +
					"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = T.STORAGE_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = T.STORAGE_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA3.SUPERIOR_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA1 ON TWA1.ID = TWA2.SUPERIOR_ID\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA3.ID\n" +
					"WHERE (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
					"AND T.ITEM_CODE_ID = :itemCodeId\n" +
					"AND TAA.AREA_TYPE = :containerStorageType\n";
			pMap.put("itemCodeId", agvConfig.getItemCodeId());
			//根据容器优先级从9-1反着找
			for (String containerStorageType : storageTypeSet) {
				if (StrKit.isBlank(containerStorageType)) {
					continue;
				}
				pMap.put("containerStorageType", containerStorageType);
				//根据入库仓和拣货策略获取库存SN
				List<Map<String, Object>> stockSnList = daoSupport.queryForMapList(stockSnSql + areaSql + orderSql, pMap);
				if (stockSnList != null && !stockSnList.isEmpty()) {
					snList.addAll(stockSnList);
				}
			}
		}
		if(snList.isEmpty()){
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "容器：" + itemInfo.getItemName() + "没有可配送的数据！");
			return resMap;
		}

		//获取空闲的配送仓信息
		String deliveryStorageSql = "SELECT TWA3.ID,TWA3.AREA_SN,TWA3.AREA_NAME,TALA.IS_EXCLUSIVE,TALA.IS_PUBLIC \n" +
				"FROM T_WMS_AREA TWA3\n" +
				"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA3.SUPERIOR_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA1 ON TWA1.ID = TWA2.SUPERIOR_ID\n" +
				"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA3.ID\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA3.ID\n" +
				"LEFT JOIN T_AGV_LINE_AREA TALA ON TALA.WH_ID = TWA3.ID\n" +
				"WHERE (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
				"AND TAA.AREA_TYPE = :deliveryStorageType\n";
		//先判断当前配置的配送仓级别
		IWrapper<WmsArea> deliveryAreaTypeWrapper = WrapperBuilder.create(WmsArea.class);
		deliveryAreaTypeWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
		WmsArea deliveryAreaTypeInfo = daoSupport.queryForBean(deliveryAreaTypeWrapper);
		if ("1".equals(deliveryAreaTypeInfo.getAreaType())) {
			deliveryStorageSql += " AND TWA1.ID = :deliveryAreaId\n";
		} else if ("2".equals(deliveryAreaTypeInfo.getAreaType())) {
			deliveryStorageSql += " AND TWA2.ID = :deliveryAreaId\n";
		} else {
			deliveryStorageSql += " AND TWA3.ID = :deliveryAreaId\n";
		}
		pMap.put("deliveryAreaId", agvConfig.getDeliveryWhId());
		List<String> fromAreaIdList = new ArrayList<>();
		List<String> toAreaIdList = new ArrayList<>();
		List<Map<String,Object>> snListNew = new ArrayList<>();
		//可能是堆垛容器，所以根据库位分组，每次都是整个库位配送
		Map<String,List<Map<String,Object>>> storageGroupMap = snList.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("FROM_AREA_ID"), "")));
		//循环容器SN，获取适合的配送库位
		for (Map<String, Object> snMap : snList) {
			String fromAreaId = Convert.toStr(snMap.get("FROM_AREA_ID"));
			if(fillNum.compareTo(BigDecimal.ZERO) > 0 && !fromAreaIdList.contains(fromAreaId)){
				String deliveryStorageType = Convert.toStr(snMap.get("AREA_TYPE"), "");
				pMap.put("deliveryStorageType", deliveryStorageType);
				String deliveryAreaIdSql = "";
				//过滤掉已经分配的库位
				if (!toAreaIdList.isEmpty()) {
					deliveryAreaIdSql = "AND TWA3.ID NOT IN ('" + StringUtils.join(toAreaIdList, "','") + "')\n";
				}
				String deliveryStorageOrderSql = " ORDER BY TWA3.AREA_SN\n";
				//获取配送的库位
				//先获取专用库位
				String exclusivePublicSql = "AND TALA.IS_EXCLUSIVE = '1'\n";
				List<Map<String, Object>> deliveryStorageList = daoSupport.queryForMapList(deliveryStorageSql + deliveryAreaIdSql + exclusivePublicSql + deliveryStorageOrderSql, pMap);
				if (deliveryStorageList == null || deliveryStorageList.isEmpty()) {
					//获取公用库位
					exclusivePublicSql = "AND TALA.IS_PUBLIC = '1'\n";
					deliveryStorageList = daoSupport.queryForMapList(deliveryStorageSql + deliveryAreaIdSql + exclusivePublicSql + deliveryStorageOrderSql, pMap);
					if (deliveryStorageList == null || deliveryStorageList.isEmpty()) {
						//都获取不到，则随机分配
						deliveryStorageList = daoSupport.queryForMapList(deliveryStorageSql + deliveryAreaIdSql + deliveryStorageOrderSql, pMap);
						if (deliveryStorageList != null && !deliveryStorageList.isEmpty()) {
							//只获取第一个库位即可
							String toAreaId = Convert.toStr(deliveryStorageList.get(0).get("ID"));
							storageGroupMap.get(fromAreaId).forEach(m -> m.put("TO_AREA_ID", toAreaId));
							snListNew.addAll(storageGroupMap.get(fromAreaId));
							toAreaIdList.add(toAreaId);
							fromAreaIdList.add(fromAreaId);
							BigDecimal itemQtySum = Convert.toBigDecimal(storageGroupMap.get(fromAreaId).stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"),0d)).sum(), BigDecimal.ZERO);
							fillNum = fillNum.subtract(itemQtySum);
						}
					}
				}
			}
		}
		if (snListNew.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "容器：" + itemInfo.getItemName() + "没有可配送的数据！");
			return resMap;
		}
		resMap.put("result", snListNew);
		if(fillNum.compareTo(BigDecimal.ZERO) > 0){
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "容器：" + itemInfo.getItemName() + "还需配送数量：" + fillNum + "，但是库存不足或无可配送库位！");
		}else{
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("msg", "容器：" + itemInfo.getItemName() + "获取配送数据成功！");
		}
		return resMap;
	}

	/**
	 * 获取需要配送的总数
	 * @param agvConfig
	 * @param totalNum 物料时会传
	 * @return
	 */
	public Map<String, Object> getFillNumber(AgvConfig agvConfig, BigDecimal totalNum){
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> pMap = new HashMap<>();
		//获取物料信息、配送库位信息和容器信息
		IWrapper<CoItem> itemWrapper = WrapperBuilder.create(CoItem.class);
		itemWrapper.eq(CoItem::getId, agvConfig.getItemCodeId());
		CoItem itemInfo = daoSupport.queryForBean(itemWrapper);
		IWrapper<WmsArea> deliveryAreaWrapper = WrapperBuilder.create(WmsArea.class);
		deliveryAreaWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
		WmsArea deliveryArea = daoSupport.queryForBean(deliveryAreaWrapper);
		IWrapper<AgvContainer> containerWrapper = WrapperBuilder.create(AgvContainer.class);
		containerWrapper.eq(AgvContainer::getContainerCodeId, agvConfig.getItemCodeId());
		long containerCount = daoSupport.count(containerWrapper);
		//1.获取最高库存、计划量（容器应该是只有最高库存的，以防万一还是做下判断）
		if ("1".equals(agvConfig.getStoreDeliveryLogic()) || containerCount > 0) {
			//按最高库存
			IWrapper<AgvWhMaxstock> whMaxSrockWrapper = WrapperBuilder.create(AgvWhMaxstock.class);
			whMaxSrockWrapper.eq(AgvWhMaxstock::getWhId, agvConfig.getDeliveryWhId()).eq(AgvWhMaxstock::getItemCodeId, agvConfig.getItemCodeId());
			AgvWhMaxstock agvWhMaxstock = daoSupport.queryForBean(whMaxSrockWrapper);
			if (agvWhMaxstock == null) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "物料：" + itemInfo.getItemName() + ",配送仓：" + deliveryArea.getAreaName() + "还未配置最高库存！");
				return resMap;
			}
			totalNum = Convert.toBigDecimal(agvWhMaxstock.getMaxStock(), BigDecimal.ZERO);
			if (totalNum.compareTo(BigDecimal.ZERO) <= 0) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "物料：" + itemInfo.getItemName() + ",配送仓：" + deliveryArea.getAreaName() + "配置的最高库存必须大于0！");
				return resMap;
			}
		}
		//按计划,时则直接获取传递进来的totalNum

		//2.获取目前分仓下已有的库存数量
		//2-1.先判断当前配置的配送仓级别
		IWrapper<WmsArea> areaTypeWrapper = WrapperBuilder.create(WmsArea.class);
		areaTypeWrapper.eq(WmsArea::getId, agvConfig.getDeliveryWhId());
		WmsArea areaTypeInfo = daoSupport.queryForBean(areaTypeWrapper);
		String areaSql = "";
		if ("1".equals(areaTypeInfo.getAreaType())) {
			areaSql = " AND TWA1.ID = :areaId\n";
		} else if ("2".equals(areaTypeInfo.getAreaType())) {
			areaSql = " AND TWA2.ID = :areaId\n";
		} else {
			areaSql = " AND TWA3.ID = :areaId\n";
		}
		pMap.put("areaId", agvConfig.getDeliveryWhId());

		String storageNumSql = "SELECT SUM(TWSI.ITEM_QTY) AS ITEM_QTY_SUM\n" +
				"FROM T_WMS_STOCK_INFO TWSI\n" +
				"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = TWSI.STORAGE_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA3.SUPERIOR_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA1 ON TWA1.ID = TWA2.SUPERIOR_ID\n" +
				"WHERE TWSI.ITEM_CODE_ID = :itemCodeId\n";
		pMap.put("itemCodeId",agvConfig.getItemCodeId());
		//2-2.获取目前分仓下已有的库存数量
		BigDecimal subStorageNum = Convert.toBigDecimal(daoSupport.queryForObject(storageNumSql + areaSql, pMap, BigDecimal.class), BigDecimal.ZERO);
		//2-3.获取目前线边仓下已有的库存数量
		String lineAreaSql = "AND EXISTS(\n" +
				"    SELECT 1 FROM T_AGV_LINE_STORAGE TALS WHERE TALS.STORAGE_ID = TWSI.STORAGE_ID    \n" +
				")";
		BigDecimal lineStorageNum = Convert.toBigDecimal(daoSupport.queryForObject(storageNumSql + lineAreaSql, pMap, BigDecimal.class), BigDecimal.ZERO);
		BigDecimal storageNum = subStorageNum.add(lineStorageNum);

		//3.还需要配送的数量
		BigDecimal fillNum = BigDecimal.ZERO;
		if(storageNum.compareTo(totalNum) < 0){
			fillNum = totalNum.subtract(storageNum);
		}else{
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "物料：" + itemInfo.getItemName() + "分仓数量满足计划量，无需补料！");
			return resMap;
		}
		resMap.put("fillNum",fillNum);
		resMap.put("code", ResponseCode.SUCCESS.getCode());
		resMap.put("msg","获取需要配送的总数成功！");
		return resMap;
	}

	/**
	 * 获取总仓到分仓的拣货策略
	 * @return
	 */
	public Map<String,Object> getPickSql() {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		List<WmsPickVo> areaPickList = daoSupport.queryForBeanList("SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\n" +
				"FROM T_WMS_PICK_CONFIGURE TWPC\n" +
				"LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\n" +
				"LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\n" +
				"LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\n" +
				"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\n" +
				"WHERE TWPC.PICK_TYPE = '5'\n" +
				"AND TWPT.TACTICS_USE = '2'\n" +
				"AND TWPC.DATA_AUTH = ?\n" +
				"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", new Object[]{dataAuth }, WmsPickVo.class);
		if (areaPickList == null || areaPickList.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "总仓到分仓的拣货策略还未配置拣货策略！");
			return resMap;
		}
		//拼接排序顺序
		List<String> tacticsValueList = new ArrayList<>();
		for (WmsPickVo wmsPickVo : areaPickList) {
			if (StrKit.isNotBlank(wmsPickVo.getTacticsValue())) {
				tacticsValueList.add(wmsPickVo.getTacticsValue());
			}
		}
		String orderStr = "";
		if (!tacticsValueList.isEmpty()) {
			orderStr = StringUtils.join(tacticsValueList, ",");
		}
		resMap.put("orderStr", orderStr);
		resMap.put("code", ResponseCode.SUCCESS.getCode());
		resMap.put("msg", "获取总仓到分仓的拣货策略成功！");
		return resMap;
	}
}
