package moredev.agv.init.web.service;

import cn.hutool.core.convert.Convert;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.container.vo.WmsPickVo;
import net.bytebuddy.asm.Advice.This;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @Title 获取B类物料/容器
 * @description 获取B类物料/容器
 * @ClassName GetContainerB.java
 * @author mkc
 * @version 1.0 developer 2023年7月11日 上午10:08:17 created
 * @see GetContainerB.java
 * @since 2023年7月11日 上午10:08:17
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@SuppressWarnings("unchecked")
public class GetContainerB {
	private final Logger log = LoggerFactory.getLogger(This.class);

	public Map<String, Object> getContainerB(Map<String, Object> tableMap) {
		String dataAuth = Convert.toStr(tableMap.get("DATA_AUTH"),"FA174AFF136D496A87B65443D22357E3");
		//是否容器 0否 1是
		int isContainer = Convert.toInt(tableMap.get("IS_CONTAINER"),0);
		//0初始化 1自动调度 2手动补料
		String isDispatch = Convert.toStr(tableMap.get("IS_DISPATCH"),"0");		
		Map<String, Object> pMap = new HashMap<>();
		Map<String, Object> backParamMap = (Map<String, Object>) tableMap.get("backParam");
		String areaId = Convert.toStr(tableMap.get("ID"));
		String areaName = Convert.toStr(tableMap.get("AREA_NAME"));
		String areaIdSel = Convert.toStr(tableMap.get("AREA_ID_SEL"));
		String areaNameSel = Convert.toStr(tableMap.get("AREA_NAME_SEL"));
		pMap.put("dataAuth", dataAuth);
		pMap.put("areaId", areaId);
		pMap.put("areaName", areaName);
		pMap.put("areaIdSel", areaIdSel);
		pMap.put("areaNameSel", areaNameSel);
		pMap.put("isContainer", isContainer);
		pMap.put("isDispatch", isDispatch);
		if (backParamMap != null) {
			pMap.putAll(backParamMap);
		}
		if(isContainer == 0) {
			if("1".equals(isDispatch)) {
				return getMaterialInfoDispatch(dataAuth);
			}else {
				return getMaterialInfo(areaIdSel,dataAuth);
			}
		}else {
			return getContainerInfo(pMap);
		}
	}


	/**
	 * 获取B类物料库位配送数据(初始化时调用)
	 * 初始化时是根据所选区域关联的线体去匹配工单物料的
	 * @param areaIdSel
	 * @param dataAuth
	 * @return
	 */
	private Map<String, Object> getMaterialInfo(String areaIdSel, String dataAuth){
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> pMap = new HashMap<>();
		try {
			if (StrKit.isBlank(areaIdSel)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "所选区域不能为空！");
				return resMap;
			}
			pMap.put("areaIdSel", areaIdSel);
			pMap.put("dataAuth", dataAuth);
			//车间/线体ID
			String lineId = "";
			//0车间 1线体
			int lineType = 0;
			//判断所选区域是仓库还是车间
			Map<String,Object> aMap = daoSupport.queryForMap("SELECT 1 AS TYPE,AREA_TYPE,AREA_NAME FROM T_WMS_AREA WHERE ID = :areaIdSel\n" +
					"UNION ALL\n" + 
					"SELECT 2 AS TYPE,AREA_TYPE,AREA_NAME FROM T_CO_AREA WHERE ID = :areaIdSel", pMap);
			int type = Convert.toInt(aMap.get("TYPE"), 1);
			pMap.put("areaNameSel", aMap.get("AREA_NAME"));
			//仓库需要获取绑定的车间信息
			if(type == 1) {
				//根据区域找线体
				String lineSql = "SELECT TALA.AREA_ID,TCA.AREA_TYPE FROM T_AGV_LINE_AREA TALA\n" + 
						"LEFT JOIN T_CO_AREA TCA ON TCA.ID = TALA.AREA_ID\n" + 
						"WHERE TALA.WH_ID = :areaIdSel OR TALA.AREA_ID = :areaIdSel";
				Map<String,Object> lineMap = daoSupport.queryForMap(lineSql, pMap);
				if(lineMap == null) {
					resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "所选区域还未配置线体对应库位信息！");
					return resMap;
				}
				lineId = Convert.toStr(lineMap.get("AREA_ID"), "");
				lineType = Convert.toInt(lineMap.get("AREA_TYPE"), 0);
			}else {
				lineId = areaIdSel;
				lineType = Convert.toInt(aMap.get("AREA_TYPE"), 0);
			}
			pMap.put("lineId", lineId);
			//根据线体找排序工单
			String projectSql = "SELECT * FROM (\n" + 
					"    SELECT DISTINCT TVOS.ID AS ORDER_SORT_ID,TPPB.ID AS PROJECT_ID,TVOS.PROJECT_NO,TPPB.PLAN_QTY,TPPB.OUTPUT_QTY,\n" + 
					"    TPPB.MODEL_CODE_ID,TVOS.SEQ,ROW_NUMBER() OVER(PARTITION BY TCA.PARENT_ID ORDER BY TVOS.SEQ) AS RN\n" + 
					"    FROM T_VPS_ORDER_SORT TVOS\n" + 
					"    JOIN T_PM_PROJECT_BASE TPPB ON TVOS.PROJECT_NO = TPPB.PROJECT_NO AND TVOS.DATA_AUTH = TPPB.DATA_AUTH\n" + 
					"    LEFT JOIN T_CO_AREA TCA ON TCA.ID = TVOS.AREA_ID\n" + 
					"    WHERE (TPPB.OUTPUT_QTY IS NULL OR TPPB.PLAN_QTY > TPPB.OUTPUT_QTY)\n";
			if(lineType == 0) {
				projectSql += "AND TCA.PARENT_ID = :lineId\n";
			}else {
				projectSql += "AND TCA.ID = :lineId\n";
			}
			projectSql += "    ORDER BY TVOS.SEQ\n" + 
					") T WHERE T.RN = 1";
			List<Map<String,Object>> projectList = daoSupport.queryForMapList(projectSql, pMap);
			if(projectList == null || projectList.isEmpty()) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "没有可以配送的工单！");
				return resMap;
			}
			projectList = MapKeyToUpperCase.upperCaseMapList(projectList);
			//库中已经分配SN的库位
			Set<String> storageIdList = new HashSet<>();
			Set<String> resMsgList = new HashSet<>();
			List<Map<String,Object>> resSnList = new ArrayList<>();
			//循环工单获取BOM物料
			for(Map<String,Object> projectMap : projectList) {
				String orderSortId = Convert.toStr(projectMap.get("ORDER_SORT_ID"),"");
				String projectId = Convert.toStr(projectMap.get("PROJECT_ID"),"");
				String projectNo = Convert.toStr(projectMap.get("PROJECT_NO"),"");
				BigDecimal planQty = Convert.toBigDecimal(projectMap.get("PLAN_QTY"), BigDecimal.ZERO);
				BigDecimal outputQty = Convert.toBigDecimal(projectMap.get("OUTPUT_QTY"), BigDecimal.ZERO);
				//根据第一条排序工单，获取配送物料(只取B类物料)
				String itemSql = "SELECT DISTINCT TPPB.MODEL_CODE_ID,TPPD.ITEM_CODE_ID,TCI.ITEM_NAME,TPPB.MODEL_VER,TPPD.ITEM_QTY,TALI.ITEM_TYPE\n" + 
						"FROM T_PM_PROJECT_BASE TPPB\n" + 
						"JOIN T_PM_PROJECT_DETAIL TPPD ON TPPD.PROJECT_ID = TPPB.ID\n" + 
						"JOIN T_CO_ITEM TCI ON TCI.ID = TPPD.ITEM_CODE_ID\n" + 
						"JOIN T_AGV_LINE_ITEM TALI ON TALI.ITEM_CODE_ID = TPPD.ITEM_CODE_ID\n" + 
						"WHERE TPPB.ID = ?\n" + 
						"AND TALI.ITEM_TYPE = 'B'\n" + 
						"ORDER BY TPPD.ITEM_CODE_ID";
				List<Map<String,Object>> itemList = daoSupport.queryForMapList(itemSql, projectId);
				if(itemList == null || itemList.isEmpty()) {
					resMsgList.add("工单:" + projectNo + "，没有可以配送的工单B类物料！");
					continue;
				}
				itemList = MapKeyToUpperCase.upperCaseMapList(itemList);
				//循环物料，获取库位
				for(Map<String,Object> itemMap : itemList) {
					String areaType = Convert.toStr(itemMap.get("ITEM_TYPE"),"");
					String itemCodeId = Convert.toStr(itemMap.get("ITEM_CODE_ID"), "");
					String itemName = Convert.toStr(itemMap.get("ITEM_NAME"), "");
					BigDecimal bomQty = Convert.toBigDecimal(itemMap.get("ITEM_QTY"), BigDecimal.ONE);
					//剩余计划量：(计划量 - 产出量) * BOM数量
					BigDecimal residuePlanQty = planQty.subtract(outputQty).multiply(bomQty);
					pMap.put("itemCodeId", itemCodeId);
					//根据物料找关键物料配置的工序(可能多条)，再根据工序找到工作中心，再根据工作中心找库位(可能多条,包含主备库位) 排除掉AB类人工指定批次的出入库的库位
					String storageSql = "SELECT DISTINCT TALS.STORAGE_ID,TALS.RESERVE_STORAGE_ID,TWAR.AREA_NAME AS RESERVE_STORAGE_NAME,TWA.AREA_NAME,TAA.FLOOR,TAA.AREA_TYPE AS STORAGE_TYPE,TASS.STATUS,\n" +
							"SDV.VALUE AS STORAGE_TYPE_NAME,TALS.VOLUME,TWSI.CONTAINER_COUNT,TCA.ID AS WORKSTATION_ID,TCA.AREA_NAME AS WORKSTATION_NAME\n" + 
							"FROM T_CO_TECH_ITEM_SUB TCTIS\n" + 
							"LEFT JOIN T_CO_TECH_ITEM TCTI ON TCTI.ID = TCTIS.TI_ID\n" + 
							"LEFT JOIN T_CO_GROUP TCG ON TCG.ID = TCTI.GROUP_ID\n" + 
							"LEFT JOIN T_CO_AREA TCA ON TCA.GROUP_CODE = TCG.GROUP_CODE AND TCA.DATA_AUTH = TCG.DATA_AUTH\n" + 
							"LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.WORKSTATION_ID = TCA.ID\n" + 
							"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TALS.STORAGE_ID\n" + 
							"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TALS.STORAGE_ID\n" + 
							"LEFT JOIN T_WMS_AREA TWAR ON TWAR.ID = TALS.RESERVE_STORAGE_ID\n" + 
							"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" + 
							"LEFT JOIN (\n" + 
							"    SELECT COUNT(TWSI.ITEM_CODE_ID) AS CONTAINER_COUNT,TWSI.STORAGE_ID\n" + 
							"    FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" + 
							") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" + 
							"LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'FIRST_STORAGE_TYPE' AND SDV.CODE = TAA.AREA_TYPE\n" + 
							"WHERE TCA.AREA_TYPE = '2'\n" + 
							"AND TWA.AREA_TYPE = '3'\n" + 
							"AND TALS.AREA_TYPE = 'B'\n" + 
							"AND TALS.IS_CONTAINER = '0'\n" +
							"AND TCTIS.ITEM_CODE_ID = :itemCodeId\n" +
							"AND NOT EXISTS(\n" +
							"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
							")\n";
					List<Map<String,Object>> storageList = daoSupport.queryForMapList(storageSql, pMap);
					if(storageList == null || storageList.isEmpty()) {
						resMsgList.add("物料：" + itemName + "无可配送库位！");
						continue;
					}
					//循环库位进行配送容器SN的获取
					for(Map<String,Object> storageMap : storageList) {
						String status = Convert.toStr(storageMap.get("STATUS"),"");
						String areaId = Convert.toStr(storageMap.get("STORAGE_ID"),"");
						String areaName = Convert.toStr(storageMap.get("AREA_NAME"),"");
						String reserveAreaId = Convert.toStr(storageMap.get("RESERVE_STORAGE_ID"),"");
						String reserveAreaName = Convert.toStr(storageMap.get("RESERVE_STORAGE_NAME"),"");
						String workstationId = Convert.toStr(storageMap.get("WORKSTATION_ID"),"");
						String workstationName = Convert.toStr(storageMap.get("WORKSTATION_NAME"),"");
						String floor = Convert.toStr(storageMap.get("FLOOR"), "");
						//库位容量，只有1和2(堆垛除外)
						BigDecimal storageVolume = Convert.toBigDecimal(storageMap.get("VOLUME"), BigDecimal.ZERO);
						//库位已存放的容器数量
						BigDecimal containerCount = Convert.toBigDecimal(storageMap.get("CONTAINER_COUNT"), BigDecimal.ZERO);
						//B类库位包含多个主备，所以如果主库位配送过，但是备库位没配送的也要配送
						if (storageIdList.contains(areaId)) {
							status = "1";
						}
						//主库位状态为占用，再判断备库位状态
						if("1".equals(status)) {
							if(StrKit.isNotBlank(reserveAreaId) && !storageIdList.contains(reserveAreaId)) {
								//排除掉AB类人工指定批次的出入库的库位
								Map<String,Object> reserveStorageMap = daoSupport.queryForMap("SELECT DISTINCT TALS.RESERVE_STORAGE_ID AS STORAGE_ID,TWA.AREA_NAME,TAA.FLOOR,TAA.AREA_TYPE AS STORAGE_TYPE,TASS.STATUS,\n" +
										"SDV.VALUE AS STORAGE_TYPE_NAME,TALS.VOLUME,TWSI.CONTAINER_COUNT\n" + 
										"FROM T_AGV_LINE_STORAGE TALS\n" + 
										"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" + 
										"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TALS.RESERVE_STORAGE_ID\n" + 
										"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" + 
										"LEFT JOIN (\n" + 
										"    SELECT COUNT(DISTINCT TWSI.AGV_CONTAINER_ID) AS CONTAINER_COUNT,TWSI.STORAGE_ID\n" + 
										"    FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" + 
										") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" + 
										"LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'FIRST_STORAGE_TYPE' AND SDV.CODE = TAA.AREA_TYPE\n" + 
										"WHERE TALS.RESERVE_STORAGE_ID = ?" +
										"AND NOT EXISTS(\n" +
										"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
										")", reserveAreaId);
								status = Convert.toStr(reserveStorageMap.get("STATUS"),"");
								areaId = Convert.toStr(reserveStorageMap.get("STORAGE_ID"),"");
								areaName = Convert.toStr(reserveStorageMap.get("AREA_NAME"),"");
								reserveAreaId = "";
								//库位已存放的容器数量
								containerCount = Convert.toBigDecimal(reserveStorageMap.get("CONTAINER_COUNT"), BigDecimal.ZERO);
								storageMap.putAll(reserveStorageMap);
							}else {
								continue;
							}
						}
						
						if (storageVolume.compareTo(BigDecimal.ZERO) <= 0) {
							resMsgList.add("库位：" + areaName + "还未配置库容！");
							continue;
						}
						if (storageVolume.compareTo(containerCount) <= 0) {
							resMsgList.add("库位：" + areaName + "已达库容，无需补料！");
							continue;
						}
						if("1".equals(status)) {
							resMsgList.add("库位：" + areaName + "已被占用！");
							continue;
						}
						storageVolume = storageVolume.subtract(containerCount);
						pMap.put("areaType", areaType);
						pMap.put("floor", floor);
						pMap.put("areaId", areaId);
						pMap.put("areaName", areaName);
						pMap.put("workstationId", workstationId);
						pMap.put("workstationName", workstationName);
						pMap.put("orderSortId", orderSortId);

						//拣货策略获取规则优先顺序为：单据类型（AB类固定为调拨单：DJ15） > 物料类型
						List<WmsPickVo> areaPickList = daoSupport.queryForBeanList("SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\n" +
								"FROM T_WMS_PICK_CONFIGURE TWPC\n" +
								"LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\n" +
								"LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\n" +
								"LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\n" +
								"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\n" +
								"WHERE TWPC.PICK_TYPE = '3'\n" +
								"AND TWPT.TACTICS_USE = '2'\n" +
								"AND TWPC.PICK_VALUE = 'DJ15'\n" +
								"AND TWPC.DATA_AUTH = :dataAuth\n" +
								"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", pMap, WmsPickVo.class);
						if (areaPickList == null || areaPickList.isEmpty()) {
							areaPickList = daoSupport.queryForBeanList("SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\n" +
									"FROM T_WMS_PICK_CONFIGURE TWPC\n" +
									"LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\n" +
									"LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\n" +
									"LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\n" +
									"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\n" +
									"WHERE TWPC.PICK_TYPE = '4'\n" +
									"AND TWPT.TACTICS_USE = '2'\n" +
									"AND TWPC.PICK_VALUE = 'B'\n" +
									"AND TWPC.DATA_AUTH = :dataAuth\n" +
									"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", pMap, WmsPickVo.class);
						}
						if (areaPickList == null || areaPickList.isEmpty()) {
							resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
							resMap.put("msg", "B类物料还未配置拣货策略！");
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
							orderStr = StringUtils.join(tacticsValueList.toArray(), ",");
						}

						//根据拣货策略获取库存SN(过滤线边仓)
						String containerSnSql = "SELECT T.DATA_AUTH,SD.NAME AS DATA_AUTH_NAME,:areaId AS TO_AREA_ID,:areaName AS TO_AREA_NAME,:areaType AS AREA_TYPE,T.STORAGE_ID AS FROM_AREA_ID,TWAR.AREA_NAME AS FROM_AREA_NAME,\n" +
								"'初始化配送' AS DELIVERY_TYPE,T.ITEM_LOT,T.ITEM_SN,T.ITEM_QTY,T.ITEM_CODE_ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,\n" +
								":workstationId AS WORKSTATION_ID,:workstationName AS WORKSTATION_NAME,:areaIdSel AS AREA_ID_SEL,:areaNameSel AS AREA_NAME_SEL,\n" +
								"SU.NAME AS INSTOCK_EMP,TO_CHAR(T.INSTOCK_TIME,'yyyy-MM-dd hh24:mi:ss') AS INSTOCK_TIME,'0' AS IS_CONTAINER,\n" +
								"SUC.NAME AS CREATE_USER,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') AS CREATE_TIME,TAC.IS_SF_DELIVERY,TAA.FLOOR,TAC2.CONTAINER_SN,TACP.VOLUME,TAC2.CONTAINER_CODE_ID,T.AGV_CONTAINER_ID\n" +
								"FROM T_WMS_STOCK_INFO T\n" +
								"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = T.ITEM_CODE_ID\n" +
								"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = T.STORAGE_ID\n" +
								"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = T.ITEM_CODE_ID\n" +
								"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = T.STORAGE_ID\n" +
								"LEFT JOIN SY_USER SU ON SU.ID = T.INSTOCK_EMP\n" +
								"LEFT JOIN T_WMS_AREA TWAR ON T.STORAGE_ID = TWAR.ID\n" +
								"LEFT JOIN SY_USER SUC ON SUC.ID = T.CREATE_USER\n" +
								"LEFT JOIN SY_DEPT SD ON SD.ID = T.DATA_AUTH\n" +
								"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = T.STORAGE_ID\n" +
								"LEFT JOIN T_AGV_CONTAINER TAC2 ON TAC2.ID = T.AGV_CONTAINER_ID\n" +
								"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC2.CONTAINER_CODE_ID\n" +
								"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = T.STORAGE_ID\n" +
								"WHERE T.ITEM_CODE_ID = :itemCodeId\n" +
								"AND T.AGV_CONTAINER_ID IS NOT NULL\n" +
								"AND NOT EXISTS(\n" +
								"    SELECT 1 FROM T_AGV_LINE_STORAGE TALS WHERE TALS.STORAGE_ID = T.STORAGE_ID\n" +
								")\n";
						//过滤已经分配的库位
						if(!storageIdList.isEmpty()){
							containerSnSql += " AND T.STORAGE_ID NOT IN ('" + StringUtils.join(storageIdList, "','") + "')\n";
						}
						//同楼层库位优先
						String floorSql = "";
						if (StrKit.isNotBlank(floor)) {
							floorSql = " AND TAA.FLOOR = :floor\n";
						}
						String orderSql = "";
						if (StrKit.isNotBlank(orderStr)) {
							orderSql = " ORDER BY " + orderStr;
						} else {
							//默认按照入库时间升序
							orderSql = " ORDER BY T.INSTOCK_TIME ";
						}
						List<Map<String, Object>> containerSnList = daoSupport.queryForMapList(containerSnSql + floorSql + orderSql, pMap);
						if (containerSnList == null || containerSnList.isEmpty()) {
							floorSql = "";
							containerSnList = daoSupport.queryForMapList(containerSnSql + floorSql + orderSql, pMap);
							if (containerSnList == null || containerSnList.isEmpty()) {
								resMsgList.add("物料：" + itemName + "没有可配送的数据！");
								continue;
							}
						}
						containerSnList = MapKeyToUpperCase.upperCaseMapList(containerSnList);
						List<Map<String,Object>> containerSnListNew = new ArrayList<>(containerSnList);
						//判断当前物料是不是有多种类型，且一个容器中还存放了其他物料
						for (Map<String, Object> containerSnMap : containerSnList) {
							String itemSn = Convert.toStr(containerSnMap.get("ITEM_SN"));
							//判断当前容器中是否还存放了其他物料
							List<Map<String, Object>> cList = daoSupport.queryForMapList("SELECT DISTINCT TWSI.ITEM_CODE_ID FROM T_WMS_STOCK_INFO TWSI WHERE TWSI.AGV_CONTAINER_ID = ?", Convert.toStr(containerSnMap.get("AGV_CONTAINER_ID")));
							if(cList.size() > 1){
								containerSnListNew.remove(containerSnMap);
								resMsgList.add("当前SN：" + itemSn + "对应的容器绑定了其他物料，无法出库！");
							}
						}
						if (containerSnListNew.isEmpty()) {
							resMsgList.add("物料：" + itemName + "没有可配送的数据！");
							continue;
						}
						//库存总数
						BigDecimal allContainerSnQty = Convert.toBigDecimal(containerSnListNew.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"),0d)).sum(), BigDecimal.ZERO);
						containerSnListNew = MapKeyToUpperCase.upperCaseMapList(containerSnListNew);
						String msg1 = "";
						if (allContainerSnQty.compareTo(residuePlanQty) < 0) {
							msg1 = "库存不足！";
						} else {
							msg1 = "获取配送数据成功！";
						}
						//一个容器可以存放多个SN
						Map<String,List<Map<String,Object>>> groupMap = containerSnListNew.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("AGV_CONTAINER_ID"))));
						String agvContainerId = Convert.toStr(containerSnListNew.get(0).get("AGV_CONTAINER_ID"));
						List<Map<String, Object>> containerSnListGroup = groupMap.get(agvContainerId);
						//不管什么情况，都只取一个容器
						BigDecimal itemSnQty = Convert.toBigDecimal(containerSnListGroup.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"), 0d)).sum(), BigDecimal.ZERO);
						//剩余总共需要配送的数量
						String msg2 = "当前配送库位为：" + areaName + ",当前配送BOM物料：" + itemName + "，对应的工单为：" + projectNo + "，计划量为：" + planQty + "，已生产数量为：" + outputQty + "，剩余需求总数量为：" + residuePlanQty
								+ "，本次配送数量为：" + itemSnQty + "，还需配送数量为：";
						BigDecimal residuePlanQtyNew = residuePlanQty.compareTo(itemSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(itemSnQty);
						resSnList.addAll(containerSnListGroup);
						storageIdList.add(areaId);
						storageIdList.add(Convert.toStr(containerSnListGroup.get(0).get("FROM_AREA_ID"), ""));
						groupMap.remove(agvContainerId);
						containerSnListNew.removeAll(containerSnListGroup);

						//备库位不为空，且主库位配送物料不足计划量，则备库位也要配送 | 或者是滚动库位
						if(StrKit.isNotBlank(reserveAreaId) && residuePlanQtyNew.compareTo(BigDecimal.ZERO) > 0 && !containerSnListNew.isEmpty() && !storageIdList.contains(reserveAreaId)) {
							agvContainerId = Convert.toStr(containerSnListNew.get(0).get("AGV_CONTAINER_ID"));
							containerSnListGroup = groupMap.get(agvContainerId);
							itemSnQty = itemSnQty.add(Convert.toBigDecimal(containerSnListGroup.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"), 0d)).sum(), BigDecimal.ZERO));
							msg2 = "当前配送库位为：" + areaName + "和备库位：" + reserveAreaName + ",当前配送BOM物料：" + itemName + "，对应的工单为：" + projectNo + "，计划量为：" + planQty + "，已生产数量为：" + outputQty + "，剩余需求总数量为：" + residuePlanQty
									+ "，本次配送数量为：" + itemSnQty + "，还需配送数量为：";
							//剩余总共需要配送的数量
							residuePlanQtyNew = residuePlanQty.compareTo(itemSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(itemSnQty);
							for (Map<String, Object> csgMap : containerSnListGroup) {
								csgMap.put("TO_AREA_ID", reserveAreaId);
								csgMap.put("TO_AREA_NAME", reserveAreaName);
							}
							resSnList.addAll(containerSnListGroup);
							storageIdList.add(reserveAreaId);
							storageIdList.add(Convert.toStr(containerSnListGroup.get(0).get("FROM_AREA_ID"), ""));
						}else if(storageVolume.compareTo(BigDecimal.valueOf(2d)) == 0 && !containerSnListNew.isEmpty()) {
							//滚动库位也要取两个
							agvContainerId = Convert.toStr(containerSnListNew.get(0).get("AGV_CONTAINER_ID"));
							containerSnListGroup = groupMap.get(agvContainerId);
							itemSnQty = itemSnQty.add(Convert.toBigDecimal(containerSnListGroup.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"), 0d)).sum(), BigDecimal.ZERO));
							msg2 = "当前配送库位为：" + areaName + ",当前配送BOM物料：" + itemName + "，对应的工单为：" + projectNo + "，计划量为：" + planQty + "，已生产数量为：" + outputQty + "，剩余需求总数量为：" + residuePlanQty
									+ "，本次配送数量为：" + itemSnQty + "，还需配送数量为：";
							//剩余总共需要配送的数量
							residuePlanQtyNew = residuePlanQty.compareTo(itemSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(itemSnQty);
							resSnList.addAll(containerSnListGroup);
							storageIdList.add(Convert.toStr(containerSnListGroup.get(0).get("FROM_AREA_ID"), ""));
						}
						resMsgList.add(msg1 + msg2 + residuePlanQtyNew);
						//TODO 提示估计要改
//						residuePlanQty = residuePlanQtyNew;
					}
				}
			}
			resMap.put("msg", StringUtils.join(resMsgList.toArray(), "/"));
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("result", resSnList);
			return resMap;
		} catch (Exception e) {
			log.error("根据排序工单获取配送物料异常:", e);
			resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "根据排序工单获取配送物料异常！");
			return resMap;
		}
	}
	
	/**
	 * 获取B类物料库位配送数据(自动调度时调用)
	 * 自动调度时是根据工单去匹配物料库位的
	 * @param dataAuth
	 * @return
	 */
	private Map<String, Object> getMaterialInfoDispatch(String dataAuth){
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> pMap = new HashMap<>();
		Map<String, Object> resMap = new HashMap<>();
		try {
			pMap.put("dataAuth",dataAuth);
			/**
			 * 获取每个线体需要生产的第一条工单
			 */
			String projectSql = "SELECT * FROM (\n" + 
					"    SELECT DISTINCT TVOS.ID AS ORDER_SORT_ID,TPPB.ID AS PROJECT_ID,TVOS.PROJECT_NO,TPPB.PLAN_QTY,TPPB.OUTPUT_QTY,\n" + 
					"    TPPB.MODEL_CODE_ID,TVOS.SEQ,ROW_NUMBER() OVER(PARTITION BY TCA1.ID ORDER BY TVOS.SEQ) AS RN\n" + 
					"    FROM T_VPS_ORDER_SORT TVOS\n" + 
					"    JOIN T_PM_PROJECT_BASE TPPB ON TVOS.PROJECT_NO = TPPB.PROJECT_NO AND TVOS.DATA_AUTH = TPPB.DATA_AUTH\n" + 
					"    LEFT JOIN T_CO_AREA TCA1 ON TCA1.ID = TVOS.AREA_ID\n" + 
					"    LEFT JOIN T_CO_AREA TCA2 ON TCA2.ID = TCA1.PARENT_ID\n" + 
					"    WHERE (TPPB.OUTPUT_QTY IS NULL OR TPPB.PLAN_QTY > TPPB.OUTPUT_QTY)\n" + 
					"    ORDER BY TVOS.SEQ\n" + 
					") T WHERE T.RN = 1";
			List<Map<String,Object>> projectList = daoSupport.queryForMapList(projectSql);
			if(projectList == null || projectList.isEmpty()) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "没有可以配送的工单！");
				return resMap;
			}
			projectList = MapKeyToUpperCase.upperCaseMapList(projectList);
			Set<String> storageIdList = new HashSet<>();
			Set<String> resMsgList = new HashSet<>();
			List<Map<String,Object>> resSnList = new ArrayList<>();
			//循环工单获取BOM物料
			for(Map<String,Object> projectMap : projectList) {
				String orderSortId = Convert.toStr(projectMap.get("ORDER_SORT_ID"),"");
				String projectId = Convert.toStr(projectMap.get("PROJECT_ID"),"");
				String projectNo = Convert.toStr(projectMap.get("PROJECT_NO"),"");
				BigDecimal planQty = Convert.toBigDecimal(projectMap.get("PLAN_QTY"), BigDecimal.ZERO);
				BigDecimal outputQty = Convert.toBigDecimal(projectMap.get("OUTPUT_QTY"), BigDecimal.ZERO);
				//根据第一条排序工单，获取配送物料(只取B类物料)
				String itemSql = "SELECT DISTINCT TPPB.MODEL_CODE_ID,TPPD.ITEM_CODE_ID,TCI.ITEM_NAME,TPPB.MODEL_VER,TPPD.ITEM_QTY,TALI.ITEM_TYPE\n" + 
						"FROM T_PM_PROJECT_BASE TPPB\n" + 
						"JOIN T_PM_PROJECT_DETAIL TPPD ON TPPD.PROJECT_ID = TPPB.ID\n" + 
						"JOIN T_CO_ITEM TCI ON TCI.ID = TPPD.ITEM_CODE_ID\n" + 
						"JOIN T_AGV_LINE_ITEM TALI ON TALI.ITEM_CODE_ID = TPPD.ITEM_CODE_ID\n" + 
						"WHERE TPPB.ID = ?\n" + 
						"AND TALI.ITEM_TYPE = 'B'\n" + 
						"ORDER BY TPPD.ITEM_CODE_ID";
				List<Map<String,Object>> itemList = daoSupport.queryForMapList(itemSql, projectId);
				if(itemList == null || itemList.isEmpty()) {
					resMsgList.add("工单:" + projectNo + "，没有可以配送的工单B类物料！");
					continue;
				}
				itemList = MapKeyToUpperCase.upperCaseMapList(itemList);
				//循环物料，获取库位
				for(Map<String,Object> itemMap : itemList) {
					String areaType = Convert.toStr(itemMap.get("ITEM_TYPE"),"");
					String itemCodeId = Convert.toStr(itemMap.get("ITEM_CODE_ID"), "");
					String itemName = Convert.toStr(itemMap.get("ITEM_NAME"), "");
					BigDecimal bomQty = Convert.toBigDecimal(itemMap.get("ITEM_QTY"), BigDecimal.ONE);
					//剩余计划量：(计划量 - 产出量) * BOM数量
					BigDecimal residuePlanQty = (planQty.subtract(outputQty)).multiply(bomQty);
					pMap.put("itemCodeId", itemCodeId);
					//根据物料找关键物料配置的工序(可能多条)，再根据工序找到工作中心，再根据工作中心找库位(可能多条,包含主备库位) 排除掉AB类人工指定批次的出入库的库位
					String storageSql = "SELECT DISTINCT TALS.STORAGE_ID,TWA.AREA_NAME,TALS.RESERVE_STORAGE_ID,TWAR.AREA_NAME AS RESERVE_STORAGE_NAME,TAA.FLOOR,TAA.AREA_TYPE AS STORAGE_TYPE,TASS.STATUS,\n" +
							"SDV.VALUE AS STORAGE_TYPE_NAME,TALS.VOLUME,TWSI.CONTAINER_COUNT,TCA.ID AS WORKSTATION_ID,TCA.AREA_NAME AS WORKSTATION_NAME\n" +
							"FROM T_CO_TECH_ITEM_SUB TCTIS\n" +
							"LEFT JOIN T_CO_TECH_ITEM TCTI ON TCTI.ID = TCTIS.TI_ID\n" +
							"LEFT JOIN T_CO_GROUP TCG ON TCG.ID = TCTI.GROUP_ID\n" +
							"LEFT JOIN T_CO_AREA TCA ON TCA.GROUP_CODE = TCG.GROUP_CODE AND TCA.DATA_AUTH = TCG.DATA_AUTH\n" +
							"LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.WORKSTATION_ID = TCA.ID\n" +
							"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TALS.STORAGE_ID\n" +
							"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TALS.STORAGE_ID\n" +
							"LEFT JOIN T_WMS_AREA TWAR ON TWAR.ID = TALS.RESERVE_STORAGE_ID\n" +
							"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
							"LEFT JOIN (\n" +
							"    SELECT COUNT(TWSI.ITEM_CODE_ID) AS CONTAINER_COUNT,TWSI.STORAGE_ID\n" +
							"    FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" +
							") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" +
							"LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'FIRST_STORAGE_TYPE' AND SDV.CODE = TAA.AREA_TYPE\n" +
							"WHERE TCA.AREA_TYPE = '2'\n" +
							"AND TWA.AREA_TYPE = '3'\n" +
							"AND TALS.AREA_TYPE = 'B'\n" +
							"AND TALS.IS_CONTAINER = '0'\n" +
							"AND TCTIS.ITEM_CODE_ID = :itemCodeId\n" +
							"AND NOT EXISTS(\n" +
							"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
							")\n";
					List<Map<String,Object>> storageList = daoSupport.queryForMapList(storageSql, pMap);
					if(storageList == null || storageList.isEmpty()) {
						resMsgList.add("物料：" + itemName + "无可配送库位！");
						continue;
					}
					//循环库位进行配送容器SN的获取
					for(Map<String,Object> storageMap : storageList) {
						String status = Convert.toStr(storageMap.get("STATUS"),"");
						String areaId = Convert.toStr(storageMap.get("STORAGE_ID"),"");
						String areaName = Convert.toStr(storageMap.get("AREA_NAME"),"");
						String reserveAreaId = Convert.toStr(storageMap.get("RESERVE_STORAGE_ID"),"");
						String reserveAreaName = Convert.toStr(storageMap.get("RESERVE_STORAGE_NAME"),"");
						String workstationId = Convert.toStr(storageMap.get("WORKSTATION_ID"),"");
						String workstationName = Convert.toStr(storageMap.get("WORKSTATION_NAME"),"");
						String floor = Convert.toStr(storageMap.get("FLOOR"), "");
						//库位容量，只有1和2(堆垛除外)
						BigDecimal storageVolume = Convert.toBigDecimal(storageMap.get("VOLUME"), BigDecimal.ZERO);
						//库位已存放的容器数量
						BigDecimal containerCount = Convert.toBigDecimal(storageMap.get("CONTAINER_COUNT"), BigDecimal.ZERO);
						//B类库位包含多个主备，所以如果主库位配送过，但是备库位没配送的也要配送
						if (storageIdList.contains(areaId)) {
							status = "1";
						}
						//主库位状态为占用，再判断备库位状态(主库位满足第一个工单计划量时会用到)
						if("1".equals(status)) {
							if(StrKit.isNotBlank(reserveAreaId) && !storageIdList.contains(reserveAreaId)) {
								//排除掉AB类人工指定批次的出入库的库位
								Map<String,Object> reserveStorageMap = daoSupport.queryForMap("SELECT DISTINCT TALS.RESERVE_STORAGE_ID AS STORAGE_ID,TWA.AREA_NAME,TAA.FLOOR,TAA.AREA_TYPE AS STORAGE_TYPE,TASS.STATUS,\n" +
										"SDV.VALUE AS STORAGE_TYPE_NAME,TALS.VOLUME,TWSI.CONTAINER_COUNT\n" +
										"FROM T_AGV_LINE_STORAGE TALS\n" +
										"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" +
										"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TALS.RESERVE_STORAGE_ID\n" +
										"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
										"LEFT JOIN (\n" +
										"    SELECT COUNT(DISTINCT TWSI.AGV_CONTAINER_ID) AS CONTAINER_COUNT,TWSI.STORAGE_ID\n" +
										"    FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" +
										") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" +
										"LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'FIRST_STORAGE_TYPE' AND SDV.CODE = TAA.AREA_TYPE\n" +
										"WHERE TALS.RESERVE_STORAGE_ID = ?\n" +
										"AND NOT EXISTS(\n" +
										"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
										")", reserveAreaId);
								status = Convert.toStr(reserveStorageMap.get("STATUS"),"");
								areaId = Convert.toStr(reserveStorageMap.get("STORAGE_ID"),"");
								areaName = Convert.toStr(reserveStorageMap.get("AREA_NAME"),"");
								reserveAreaId = "";
								//库位已存放的容器数量
								containerCount = Convert.toBigDecimal(reserveStorageMap.get("CONTAINER_COUNT"), BigDecimal.ZERO);
								storageMap.putAll(reserveStorageMap);
							}else {
								continue;
							}
						}
						
						if (storageVolume.compareTo(BigDecimal.ZERO) <= 0) {
							resMsgList.add("库位：" + areaName + "还未配置库容！");
							continue;
						}
						if (storageVolume.compareTo(containerCount) <= 0) {
							resMsgList.add("库位：" + areaName + "已达库容，无需补料！");
							continue;
						}
						if("1".equals(status)) {
							resMsgList.add("库位：" + areaName + "已被占用！");
							continue;
						}
						storageVolume = storageVolume.subtract(containerCount);
						pMap.put("areaType", areaType);
						pMap.put("floor", floor);
						pMap.put("areaId", areaId);
						pMap.put("areaName", areaName);
						pMap.put("workstationId", workstationId);
						pMap.put("workstationName", workstationName);
						pMap.put("orderSortId", orderSortId);

						//拣货策略获取规则优先顺序为：单据类型（AB类固定为调拨单：DJ15） > 物料类型
						List<WmsPickVo> areaPickList = daoSupport.queryForBeanList("SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\n" +
								"FROM T_WMS_PICK_CONFIGURE TWPC\n" +
								"LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\n" +
								"LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\n" +
								"LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\n" +
								"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\n" +
								"WHERE TWPC.PICK_TYPE = '3'\n" +
								"AND TWPT.TACTICS_USE = '2'\n" +
								"AND TWPC.PICK_VALUE = 'DJ15'\n" +
								"AND TWPC.DATA_AUTH = :dataAuth\n" +
								"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", pMap, WmsPickVo.class);
						if (areaPickList == null || areaPickList.isEmpty()) {
							areaPickList = daoSupport.queryForBeanList("SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\n" +
									"FROM T_WMS_PICK_CONFIGURE TWPC\n" +
									"LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\n" +
									"LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\n" +
									"LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\n" +
									"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\n" +
									"WHERE TWPC.PICK_TYPE = '4'\n" +
									"AND TWPT.TACTICS_USE = '2'\n" +
									"AND TWPC.PICK_VALUE = 'B'\n" +
									"AND TWPC.DATA_AUTH = :dataAuth\n" +
									"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", pMap, WmsPickVo.class);
						}
						if (areaPickList == null || areaPickList.isEmpty()) {
							resMsgList.add("B类物料还未配置拣货策略！");
							continue;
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
							orderStr = StringUtils.join(tacticsValueList.toArray(), ",");
						}
						
						//根据拣货策略获取库存SN
						String containerSnSql = "SELECT T.DATA_AUTH,SD.NAME AS DATA_AUTH_NAME,:areaId AS TO_AREA_ID,:areaName AS TO_AREA_NAME,:areaType AS AREA_TYPE,T.STORAGE_ID AS FROM_AREA_ID,TWAR.AREA_NAME AS FROM_AREA_NAME,\n" +
								"'自动调度配送' AS DELIVERY_TYPE,T.ITEM_LOT,T.ITEM_SN,T.ITEM_QTY,T.ITEM_CODE_ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,\n" + 
								":workstationId AS WORKSTATION_ID,:workstationName AS WORKSTATION_NAME,:areaId AS AREA_ID_SEL,:areaName AS AREA_NAME_SEL,\n" + 
								"SU.NAME AS INSTOCK_EMP,TO_CHAR(T.INSTOCK_TIME,'yyyy-MM-dd hh24:mi:ss') AS INSTOCK_TIME,'0' AS IS_CONTAINER,\n" +
								"SUC.NAME AS CREATE_USER,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') AS CREATE_TIME,TAC.IS_SF_DELIVERY,TAA.FLOOR,TAC2.CONTAINER_SN,TACP.VOLUME,TAC2.CONTAINER_CODE_ID,T.AGV_CONTAINER_ID\n" + 
								"FROM T_WMS_STOCK_INFO T\n" + 
								"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = T.ITEM_CODE_ID\n" + 
								"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = T.STORAGE_ID\n" + 
								"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = T.ITEM_CODE_ID\n" + 
								"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = T.STORAGE_ID\n" + 
								"LEFT JOIN SY_USER SU ON SU.ID = T.INSTOCK_EMP\n" + 
								"LEFT JOIN T_WMS_AREA TWAR ON T.STORAGE_ID = TWAR.ID\n" + 
								"LEFT JOIN SY_USER SUC ON SUC.ID = T.CREATE_USER\n" +
								"LEFT JOIN SY_DEPT SD ON SD.ID = T.DATA_AUTH" +
								"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = T.STORAGE_ID\n" + 
								"LEFT JOIN T_AGV_CONTAINER TAC2 ON TAC2.ID = T.AGV_CONTAINER_ID\n" + 
								"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC2.CONTAINER_CODE_ID\n" + 
								"WHERE T.ITEM_CODE_ID = :itemCodeId\n" +
								"AND T.AGV_CONTAINER_ID IS NOT NULL\n";
						//过滤已经分配的库位
						if (!storageIdList.isEmpty()) {
							containerSnSql += " AND T.STORAGE_ID NOT IN ('" + StringUtils.join(storageIdList, "','") + "')\n";
						}
						//同楼层库位优先
						String floorSql = "";
						if (StrKit.isNotBlank(floor)) {
							floorSql = " AND TAA.FLOOR = :floor\n";
						}
						String orderSql = "";
						if (StrKit.isNotBlank(orderStr)) {
							orderSql = " ORDER BY " + orderStr;
						} else {
							//默认按照入库时间升序
							orderSql = " ORDER BY T.INSTOCK_TIME ";
						}
						List<Map<String, Object>> containerSnList = daoSupport.queryForMapList(containerSnSql + floorSql + orderSql, pMap);
						if (containerSnList == null || containerSnList.isEmpty()) {
							floorSql = "";
							containerSnList = daoSupport.queryForMapList(containerSnSql + floorSql + orderSql, pMap);
							if (containerSnList == null || containerSnList.isEmpty()) {
								resMsgList.add("物料：" + itemName + "没有可配送的数据！");
								continue;
							}
						}
						containerSnList = MapKeyToUpperCase.upperCaseMapList(containerSnList);
						List<Map<String, Object>> containerSnListNew = new ArrayList<>(containerSnList);
						//判断当前物料是不是有多种类型，且一个容器中还存放了其他物料
						for (Map<String, Object> containerSnMap : containerSnList) {
							String itemSn = Convert.toStr(containerSnMap.get("ITEM_SN"));
							//判断当前容器中是否还存放了其他物料
							List<Map<String, Object>> cList = daoSupport.queryForMapList("SELECT DISTINCT TWSI.ITEM_CODE_ID FROM T_WMS_STOCK_INFO TWSI WHERE TWSI.AGV_CONTAINER_ID = ?", Convert.toStr(containerSnMap.get("AGV_CONTAINER_ID")));
							if(cList.size() > 1){
								containerSnListNew.remove(containerSnMap);
								resMsgList.add("当前SN：" + itemSn + "对应的容器绑定了其他物料，无法出库！");
							}
						}
						if (containerSnListNew.isEmpty()) {
							resMsgList.add("物料：" + itemName + "没有可配送的数据！");
							continue;
						}
						//库存总数
						BigDecimal allContainerSnQty = Convert.toBigDecimal(containerSnListNew.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"),0d)).sum(), BigDecimal.ZERO);
						containerSnListNew = MapKeyToUpperCase.upperCaseMapList(containerSnListNew);
						String msg1 = "";
						if (allContainerSnQty.compareTo(residuePlanQty) < 0) {
							msg1 = "库存不足！";
						} else {
							msg1 = "获取配送数据成功！";
						}
						//一个容器可以存放多个SN
						Map<String,List<Map<String,Object>>> groupMap = containerSnListNew.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("AGV_CONTAINER_ID"))));
						String agvContainerId = Convert.toStr(containerSnListNew.get(0).get("AGV_CONTAINER_ID"));
						List<Map<String, Object>> containerSnListGroup = groupMap.get(agvContainerId);
						//不管什么情况，都只取一个容器
						BigDecimal itemSnQty = Convert.toBigDecimal(containerSnListGroup.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"), 0d)).sum(), BigDecimal.ZERO);
						//剩余总共需要配送的数量
						String msg2 = "当前配送库位为：" + areaName + ",当前配送BOM物料：" + itemName + "，对应的工单为：" + projectNo + "，计划量为：" + planQty + "，已生产数量为：" + outputQty + "，剩余需求总数量为：" + residuePlanQty
								+ "，本次配送数量为：" + itemSnQty + "，还需配送数量为：";
						BigDecimal residuePlanQtyNew = residuePlanQty.compareTo(itemSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(itemSnQty);
						resSnList.addAll(containerSnListGroup);
						storageIdList.add(areaId);
						storageIdList.add(Convert.toStr(containerSnListGroup.get(0).get("FROM_AREA_ID"), ""));
						groupMap.remove(agvContainerId);
						containerSnListNew.removeAll(containerSnListGroup);

						//备库位不为空，且主库位配送物料不足计划量，则备库位也要配送
						if(StrKit.isNotBlank(reserveAreaId) && residuePlanQtyNew.compareTo(BigDecimal.ZERO) > 0 && !containerSnListNew.isEmpty() && !storageIdList.contains(reserveAreaId)) {
							agvContainerId = Convert.toStr(containerSnListNew.get(0).get("AGV_CONTAINER_ID"));
							containerSnListGroup = groupMap.get(agvContainerId);
							itemSnQty = itemSnQty.add(Convert.toBigDecimal(containerSnListGroup.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"), 0d)).sum(), BigDecimal.ZERO));
							msg2 = "当前配送库位为：" + areaName + "和备库位：" + reserveAreaName + ",当前配送BOM物料：" + itemName + "，对应的工单为：" + projectNo + "，计划量为：" + planQty + "，已生产数量为：" + outputQty + "，剩余需求总数量为：" + residuePlanQty
									+ "，本次配送数量为：" + itemSnQty + "，还需配送数量为：";
							//剩余总共需要配送的数量
							residuePlanQtyNew = residuePlanQty.compareTo(itemSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(itemSnQty);
							resSnList.addAll(containerSnListGroup);
							storageIdList.add(reserveAreaId);
							storageIdList.add(Convert.toStr(containerSnListGroup.get(0).get("FROM_AREA_ID"), ""));
						}else if(storageVolume.compareTo(BigDecimal.valueOf(2d)) == 0 && !containerSnListNew.isEmpty()) {
							//滚动库位也要取两个
							agvContainerId = Convert.toStr(containerSnListNew.get(0).get("AGV_CONTAINER_ID"));
							containerSnListGroup = groupMap.get(agvContainerId);
							itemSnQty = itemSnQty.add(Convert.toBigDecimal(containerSnListGroup.stream().mapToDouble(m -> Convert.toDouble(m.get("ITEM_QTY"), 0d)).sum(), BigDecimal.ZERO));
							msg2 = "当前配送库位为：" + areaName + ",当前配送BOM物料：" + itemName + "，对应的工单为：" + projectNo + "，计划量为：" + planQty + "，已生产数量为：" + outputQty + "，剩余需求总数量为：" + residuePlanQty
									+ "，本次配送数量为：" + itemSnQty + "，还需配送数量为：";
							//剩余总共需要配送的数量
							residuePlanQtyNew = residuePlanQty.compareTo(itemSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(itemSnQty);
							resSnList.addAll(containerSnListGroup);
							storageIdList.add(Convert.toStr(containerSnListGroup.get(0).get("FROM_AREA_ID"), ""));
						}
						resMsgList.add(msg1 + msg2 + residuePlanQtyNew);
						//TODO 提示估计要改
//						residuePlanQty = residuePlanQtyNew;
					}
				}
			}
			resMap.put("msg", StringUtils.join(resMsgList.toArray(), "/"));
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("result", resSnList);
			return resMap;
		} catch (Exception e) {
			log.error("根据排序工单获取配送物料异常:", e);
			resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "根据排序工单获取配送物料异常！");
			return resMap;
		}
	}
	
	/**
	 * 获取B类容器库位配送数据
	 * 是根据容器库位对应的工作中心获取排程工单物料所需的容器
	 * @param pMap
	 * @return
	 */
	private Map<String, Object> getContainerInfo(Map<String, Object> pMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		try {
			//是否自动调度任务 0否 1是
			String isDispatch = Convert.toStr(pMap.get("isDispatch"),"0");
			//是否备库位补料 0否 1是
			String isReserve = Convert.toStr(pMap.get("isReserve"),"0");
			String areaId = Convert.toStr(pMap.get("areaId"));
			//主库位分配后的工单ID 备库位时会传
			String fromAreaId = Convert.toStr(pMap.get("fromAreaId"), "");
			//主库位分配后的工单ID 备库位时会传
			String productId = Convert.toStr(pMap.get("productId"), "");
			//主库位分配后剩余的工单剩余计划量 备库位时会传
			BigDecimal residuePlanQty = Convert.toBigDecimal(pMap.get("residuePlanQty"), BigDecimal.ZERO);
			//主库位分配后剩余的工单计划量 备库位时会传
			BigDecimal planQty = Convert.toBigDecimal(pMap.get("planQty"), BigDecimal.ZERO);
			//主库位分配后剩余的工单已产出量 备库位时会传
			BigDecimal outputQty = Convert.toBigDecimal(pMap.get("outputQty"), BigDecimal.ZERO);
			//主库位分配后剩余的工单BOM数量 备库位时会传
			BigDecimal bomQty = Convert.toBigDecimal(pMap.get("bomQty"), BigDecimal.ONE);
			String containerCodeId = "";
			if (StrKit.isBlank(areaId)) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位不能为空！");
				return resMap;
			}
			//获取库位信息
			String storageSql = "SELECT DISTINCT TWA.ID,TWA.AREA_NAME,TASS.STATUS,TAA.IS_AGV,TAA.FLOOR,TALS.AREA_TYPE,TALS.WORKSTATION_ID,TCA.AREA_NAME AS WORKSTATION_NAME,\n" +
					"TAA.AREA_TYPE AS STORAGE_TYPE,SDV.VALUE AS STORAGE_TYPE_NAME,TALS.VOLUME,TWSI.CONTAINER_COUNT \n" + 
					"FROM T_WMS_AREA TWA \n" + 
					"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n";
			if("0".equals(isReserve)) {
				storageSql += "LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n" +
							"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n";
			}else {
				storageSql += "LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.RESERVE_STORAGE_ID = TWA.ID\n" + 
							"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TALS.STORAGE_ID\n";
			}
			storageSql += "LEFT JOIN (\n" + 
					"    SELECT COUNT(TWSI.ITEM_CODE_ID) AS CONTAINER_COUNT,TWSI.STORAGE_ID\n" + 
					"    FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" + 
					") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" + 
					"LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'FIRST_STORAGE_TYPE' AND SDV.CODE = TAA.AREA_TYPE\n" + 
					"LEFT JOIN T_CO_AREA TCA ON TCA.ID = TALS.WORKSTATION_ID\n" + 
					"WHERE TWA.AREA_TYPE = '3'\n" + 
					"AND TWA.ID = ?";
			Map<String, Object> storageMap = daoSupport.queryForMap(storageSql, areaId);
			storageMap = MapKeyToUpperCase.upperCaseMap(storageMap);
			String areaName = Convert.toStr(storageMap.get("AREA_NAME"), "");
			String workstationId = Convert.toStr(storageMap.get("WORKSTATION_ID"), "");
			String workstationName = Convert.toStr(storageMap.get("WORKSTATION_NAME"), "");
			String status = Convert.toStr(storageMap.get("STATUS"), "");
			String floor = Convert.toStr(storageMap.get("FLOOR"), "");
			String areaType = Convert.toStr(storageMap.get("AREA_TYPE"), "");
			//库位类型(优先级类型)
			String storageType = Convert.toStr(storageMap.get("STORAGE_TYPE"), "");
			//库位容量，只有1和2(堆垛除外)
			BigDecimal storageVolume = Convert.toBigDecimal(storageMap.get("VOLUME"), BigDecimal.ZERO);
			//库位已存放的容器数量
			BigDecimal containerCount = Convert.toBigDecimal(storageMap.get("CONTAINER_COUNT"), BigDecimal.ZERO);
			if ("1".equals(status)) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位：" + areaName + "已被占用！");
				return resMap;
			}
			if (storageVolume.compareTo(BigDecimal.ZERO) <= 0) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位：" + areaName + "还未配置库容！");
				return resMap;
			}
			if (storageVolume.compareTo(containerCount) <= 0) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位：" + areaName + "已达库容，无需补料！");
				return resMap;
			}
			if (StrKit.isBlank(storageType)) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位：" + areaName + "还未配置库位类型！");
				return resMap;
			}
			if(StrKit.isBlank(Convert.toStr(pMap.get("areaIdSel"), ""))) {
				pMap.put("areaIdSel", areaId);
				pMap.put("areaNameSel", areaName);
			}
			storageVolume = storageVolume.subtract(containerCount);
			pMap.put("areaType", areaType);
			pMap.put("floor", floor);
			pMap.put("areaId", areaId);
			pMap.put("areaName", areaName);
			pMap.put("workstationId", workstationId);
			pMap.put("workstationName", workstationName);
			pMap.put("productId", productId);
			//容器配送时，是配送工单产品料号的容器(T_VPS_PRODUCT_SCHEDULE会出现多个排序工单信息，因为排程是按照物料对应工艺工序排的)
			String projectSql = "SELECT TVPS.ID AS PRODUCT_SCHEDULE_ID,TPPB.ID AS PROJECT_ID,TPPB.PROJECT_NO,TPPB.PLAN_QTY,TPPB.OUTPUT_QTY,TCTR.START_GROUP_ID,TAC.GROUP_CONTAINER,TAC.CONTAINER_CODE_ID,TCI.ITEM_NAME,TAC.GROUP_CONTAINER_VOLUME\n" +
					"FROM T_WMS_AREA TWA\n";
			if("0".equals(isReserve)) {
				projectSql += "LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n";
			}else {
				projectSql += "LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.RESERVE_STORAGE_ID = TWA.ID\n";
			}
			projectSql += "LEFT JOIN T_CO_AREA TCA ON TCA.ID = TALS.WORKSTATION_ID\n" +
					"LEFT JOIN T_VPS_PRODUCT_SCHEDULE TVPS ON TVPS.AREA_ID = TALS.WORKSTATION_ID\n" +
					"LEFT JOIN T_PM_PROJECT_BASE TPPB ON TVPS.PROJECT_NO = TPPB.PROJECT_NO AND TVPS.DATA_AUTH = TPPB.DATA_AUTH\n" +
					"LEFT JOIN T_CO_BOM TCB ON TCB.ID = TPPB.MODEL_CODE_ID\n" +
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TCB.ITEM_CODE_ID\n" +
					"LEFT JOIN T_CO_GROUP TCG ON TCG.GROUP_CODE = TCA.GROUP_CODE AND TCG.DATA_AUTH = TCA.DATA_AUTH\n" +
					"LEFT JOIN T_CO_TECHNICS_MODEL TCTM ON TCTM.MODEL_CODE_ID = TPPB.MODEL_CODE_ID\n" +
					"LEFT JOIN T_CO_TECHNICS TCT ON TCT.ID = TCTM.TECH_ID\n" +
					"LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP TCTRG ON TCT.ID = TCTRG.TECH_ID AND TCTRG.GROUP_ID = TCG.ID\n" +
					"LEFT JOIN T_CO_TECHNICS_ROUTE TCTR ON TCTR.TECH_ID = TCTRG.TECH_ID\n" +
					"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = TCB.ITEM_CODE_ID\n" +
					"WHERE (TPPB.OUTPUT_QTY IS NULL OR TPPB.PLAN_QTY > TPPB.OUTPUT_QTY)\n" +
					"AND TWA.ID = :areaId\n";
			if(residuePlanQty.compareTo(BigDecimal.ZERO) == 0) {
				if(StrKit.isNotBlank(productId)) {
					projectSql += "AND TPPB.ID != :productId\n";
				}
			}else {
				projectSql += "AND TPPB.ID = :productId\n";
			}
			projectSql += "ORDER BY TVPS.SEQ\n";
			
			List<Map<String, Object>> projetList = daoSupport.queryForMapList(projectSql, pMap);
			if (projetList == null || projetList.isEmpty()) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位：" + areaName + "无可分配工单！");
				return resMap;
			}
			projetList = MapKeyToUpperCase.upperCaseMapList(projetList);
			Map<String, Object> projectMap = projetList.get(0);
			String itemName = Convert.toStr(projectMap.get("ITEM_NAME"), "");
			String projectNo = Convert.toStr(projectMap.get("PROJECT_NO"), "");
			productId = Convert.toStr(projectMap.get("PROJECT_ID"), "");
			String startGroupId = Convert.toStr(projectMap.get("START_GROUP_ID"), "");
			BigDecimal containerVolume = BigDecimal.ZERO;
			if (StrKit.isNotBlank(startGroupId)) {
				//首工序
				containerCodeId = Convert.toStr(projectMap.get("GROUP_CONTAINER"), "");
				containerVolume = Convert.toBigDecimal(projectMap.get("GROUP_CONTAINER_VOLUME"), BigDecimal.ZERO);
			} else {
				//不是首工序
				containerCodeId = Convert.toStr(projectMap.get("CONTAINER_CODE_ID"), "");
			}
			if (StrKit.isBlank(containerCodeId)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "物料：" + itemName + "还未配置容器信息！");
				return resMap;
			}
			pMap.put("containerCodeId", containerCodeId);
			//获取容器容量
			Map<String, Object> containerVolumeMap = daoSupport.queryForMap("SELECT TACP.VOLUME,TCI.ITEM_NAME\n"
					+ "FROM T_AGV_CONTAINER_PRIORITY TACP \n"
					+ "LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TACP.CONTAINER_CODE_ID\n"
					+ "WHERE TACP.CONTAINER_CODE_ID = :containerCodeId", pMap);
			if (containerVolumeMap == null) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "容器还未配置优先级！");
				return resMap;
			}
			//首工序容器可以配置容量，优先取那边的
			if (containerVolume.compareTo(BigDecimal.ZERO) <= 0) {
				containerVolume = Convert.toBigDecimal(containerVolumeMap.get("VOLUME"), BigDecimal.ZERO);
			}
			String containerName = Convert.toStr(containerVolumeMap.get("ITEM_NAME"), "");
			if (containerVolume.compareTo(BigDecimal.ZERO) == 0) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "容器：" + containerName + "的容量必须为大于0的数值！");
				return resMap;
			}
			//主库位配送或主库位已满足，需要备库位配送时，备库位直接取传参数据
			if (residuePlanQty.compareTo(BigDecimal.ZERO) == 0) {
				planQty = Convert.toBigDecimal(projectMap.get("PLAN_QTY"), BigDecimal.ZERO);
				outputQty = Convert.toBigDecimal(projectMap.get("OUTPUT_QTY"), BigDecimal.ZERO);
				bomQty = BigDecimal.ONE;
				//剩余计划量：(计划量 - 产出量) * BOM数量
				residuePlanQty = (planQty.subtract(outputQty)).multiply(bomQty);
			}
			//获取配送库位和入库库位，以及容器对应的库位类型优先级信息
			Map<String, Object> tmpMap = daoSupport.queryForMap("SELECT TAC.DELIVERY_WH_ID,TAC.IN_WH_ID,TAC.SECOND_IN_WH,TACP.FIRST_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.THREE_STORAGE_TYPE,\n" + 
					"TACP.FOUR_STORAGE_TYPE,TACP.FIVE_STORAGE_TYPE,TACP.SIX_STORAGE_TYPE,TACP.SEVEN_STORAGE_TYPE,TACP.EIGHT_STORAGE_TYPE,TACP.NINE_STORAGE_TYPE\n" + 
					"FROM T_AGV_CONFIG TAC\n" + 
					"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC.ITEM_CODE_ID\n" + 
					"WHERE TAC.ITEM_CODE_ID = ?",containerCodeId);
			if (tmpMap == null) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "物料：" + itemName + "还未配置AGV配送基础数据！");
				return resMap;
			}
			tmpMap = MapKeyToUpperCase.upperCaseMap(tmpMap);
			//配送库位
			String deliveryWhId = Convert.toStr(tmpMap.get("DELIVERY_WH_ID"), "");
			//入库库位
			String inWhId = Convert.toStr(tmpMap.get("IN_WH_ID"), "");
			//次优先入库库位
			String secondInWh = Convert.toStr(tmpMap.get("SECOND_IN_WH"), "");
			//出库要按照容器配置的库位优先级反着出
			Set<String> storageTypeSet = new LinkedHashSet<>();
			String firstStorageType = Convert.toStr(tmpMap.get("FIRST_STORAGE_TYPE"));
			String secondStorageType = Convert.toStr(tmpMap.get("SECOND_STORAGE_TYPE"));
			String threeStorageType = Convert.toStr(tmpMap.get("THREE_STORAGE_TYPE"));
			String fourStorageType = Convert.toStr(tmpMap.get("FOUR_STORAGE_TYPE"));
			String fiveStorageType = Convert.toStr(tmpMap.get("FIVE_STORAGE_TYPE"));
			String sixStorageType = Convert.toStr(tmpMap.get("SIX_STORAGE_TYPE"));
			String sevenStorageType = Convert.toStr(tmpMap.get("SEVEN_STORAGE_TYPE"));
			String eightStorageType = Convert.toStr(tmpMap.get("EIGHT_STORAGE_TYPE"));
			String nineStorageType = Convert.toStr(tmpMap.get("NINE_STORAGE_TYPE"));
			storageTypeSet.add(nineStorageType);
			storageTypeSet.add(eightStorageType);
			storageTypeSet.add(sevenStorageType);
			storageTypeSet.add(sixStorageType);
			storageTypeSet.add(fiveStorageType);
			storageTypeSet.add(fourStorageType);
			storageTypeSet.add(threeStorageType);
			storageTypeSet.add(secondStorageType);
			storageTypeSet.add(firstStorageType);
			
			//根据容器优先级库位类型获取库存SN
			String containerSnSql = "SELECT T.DATA_AUTH,SD.NAME AS DATA_AUTH_NAME,:areaId AS TO_AREA_ID,:areaName AS TO_AREA_NAME,:areaType AS AREA_TYPE,T.STORAGE_ID AS FROM_AREA_ID,TWAR.AREA_NAME AS FROM_AREA_NAME,\n" +
					"'" + ("0".equals(isDispatch) ? "初始化配送" : "自动调度配送") + "' AS DELIVERY_TYPE,T.ITEM_LOT,T.ITEM_SN,T.ITEM_QTY,T.ITEM_CODE_ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,\n" + 
					":workstationId AS WORKSTATION_ID,:workstationName AS WORKSTATION_NAME,:areaIdSel AS AREA_ID_SEL,:areaNameSel AS AREA_NAME_SEL,\n" +
					"SU.NAME AS INSTOCK_EMP,TO_CHAR(T.INSTOCK_TIME,'yyyy-MM-dd hh24:mi:ss') AS INSTOCK_TIME,'1' AS IS_CONTAINER,\n" +
					"SUC.NAME AS CREATE_USER,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') AS CREATE_TIME,TAC.IS_SF_DELIVERY,TAA.FLOOR,TAC2.CONTAINER_SN,TACP.VOLUME\n" +
					"FROM T_WMS_STOCK_INFO T\n" +
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = T.ITEM_CODE_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = T.STORAGE_ID\n" +
					"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = T.ITEM_CODE_ID\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = T.STORAGE_ID\n" +
					"LEFT JOIN SY_USER SU ON SU.ID = T.INSTOCK_EMP\n" +
					"LEFT JOIN SY_DEPT SD ON SD.ID = T.DATA_AUTH\n" +
					"LEFT JOIN T_WMS_AREA TWAR ON T.STORAGE_ID = TWAR.ID\n" +
					"LEFT JOIN SY_USER SUC ON SUC.ID = T.CREATE_USER\n" +
					"LEFT JOIN (\n" +
					"    SELECT MAX(TASS.STATUS) STATUS,TASS.STORAGE_ID\n" +
					"    FROM T_AGV_STORAGE_STATUS TASS\n" +
					"    GROUP BY TASS.STORAGE_ID\n" +
					") TASS ON TASS.STORAGE_ID = T.STORAGE_ID\n" +
					"LEFT JOIN T_AGV_CONTAINER TAC2 ON TAC2.CONTAINER_CODE_ID = T.ITEM_CODE_ID AND TAC2.CONTAINER_SN = T.ITEM_SN\n" +
					"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC2.CONTAINER_CODE_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA.SUPERIOR_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = TWA2.SUPERIOR_ID\n" +
					"WHERE T.ITEM_CODE_ID = :containerCodeId\n" +
					"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
					"AND TAA.AREA_TYPE = :storageType\n";
			//判断是否是堆垛容器
			String stackContainerSql = "SELECT TALSA.STORAGE_ID\n"
					+ "FROM T_AGV_LINE_STORAGE TALSA\n"
					+ "WHERE TALSA.AREA_TYPE = 'A'\n"
					+ "AND TALSA.ITEM_CODE_ID = :containerCodeId";
			List<Map<String, Object>> stackContainerList = daoSupport.queryForMapList(stackContainerSql, pMap);
			//不是初始化时堆垛容器从线边仓A类库位中获取数据
			if(!"1".contentEquals(isDispatch)) {
				if (!stackContainerList.isEmpty()) {
					//是堆垛容器，则从线边仓A类库位中获取数据
					containerSnSql += "AND EXISTS(\n"
							+ "    SELECT TALSA.STORAGE_ID\n"
							+ "    FROM T_AGV_LINE_STORAGE TALSA\n"
							+ "    WHERE TALSA.STORAGE_ID = T.STORAGE_ID\n"
							+ "    AND TALSA.AREA_TYPE = 'A'\n"
							+ "    AND TALSA.ITEM_CODE_ID = :containerCodeId\n"
							+ ")\n";
				}
			}
			//过滤主库位配送过的库存库位
			if(StrKit.isNotBlank(fromAreaId)) {
				containerSnSql += "AND T.STORAGE_ID != :fromAreaId\n";
			}
			//同楼层库位优先
			String floorSql = "";
			if (StrKit.isNotBlank(floor)) {
				floorSql = " AND TAA.FLOOR = :floor\n";
			}
			String orderSql = "";
			//堆垛容器按先进后出处理
			if (!stackContainerList.isEmpty()) {
				orderSql = " ORDER BY T.INSTOCK_TIME DESC\n";
			} else {
				//B类库位拣货策略直接使用B类物料的
				List<WmsPickVo> areaPickList = daoSupport.queryForBeanList("SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\n" +
						"FROM T_WMS_PICK_CONFIGURE TWPC\n" +
						"LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\n" +
						"LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\n" +
						"LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\n" +
						"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\n" +
						"WHERE TWPC.PICK_TYPE = '4'\n" +
						"AND TWPT.TACTICS_USE = '2'\n" +
						"AND TWPC.PICK_VALUE = 'B'\n" +
						"AND TWPC.DATA_AUTH = :dataAuth\n" +
						"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", pMap, WmsPickVo.class);
				if (areaPickList == null || areaPickList.isEmpty()) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "A类物料还未配置拣货策略！");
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
					orderStr = StringUtils.join(tacticsValueList.toArray(), ",");
				}
				if (StrKit.isNotBlank(orderStr)) {
					orderSql = " ORDER BY " + orderStr;
				} else {
					//默认按照入库时间降序
					orderSql = " ORDER BY T.INSTOCK_TIME DESC\n";
				}
			}
			List<Map<String, Object>> containerSnList = new ArrayList<>();
			List<Map<String, Object>> snList = new ArrayList<>();
			String pAreaSql = "";
			//获取数据顺序为：配送仓 》入库仓 》 次优先入库仓
			String[] areaIdArray = {deliveryWhId, inWhId, secondInWh};
			for(String aId : areaIdArray){
				if(StrKit.isBlank(aId)){
					continue;
				}
				Map<String,Object> areaInfoMap = daoSupport.queryForMap("SELECT AREA_TYPE FROM T_WMS_AREA TWA WHERE TWA.ID = ?",aId);
				String aType = Convert.toStr(areaInfoMap.get("AREA_TYPE"), "");
				pMap.put("pAreaId", aId);
				if ("1".equals(aType)) {
					pAreaSql = " AND TWA3.ID = :pAreaId\n";
				} else if ("2".equals(aType)) {
					pAreaSql = " AND TWA2.ID = :pAreaId\n";
				} else {
					pAreaSql = " AND TWA.ID = :pAreaId\n";
				}
				//获取优先级库位类型的库位(优先级从9-1反着找)
				for (String containerStorageType : storageTypeSet) {
					if (StrKit.isBlank(containerStorageType)) {
						continue;
					}
					pMap.put("storageType", containerStorageType);
					//同楼层优先
					snList = daoSupport.queryForMapList(containerSnSql + pAreaSql + floorSql + orderSql, pMap);
					if (snList == null || snList.isEmpty()) {
						snList = daoSupport.queryForMapList(containerSnSql + pAreaSql + orderSql, pMap);
						if (snList != null && !snList.isEmpty()) {
							containerSnList.addAll(snList);
						}
					}else {
						containerSnList.addAll(snList);
						//至少要获取到两个容器(滚动库位),还要保证原先排序顺序,以及同楼层优先顺序
						if(containerSnList.size() < 2) {
							snList = daoSupport.queryForMapList(containerSnSql + pAreaSql + " AND (TAA.FLOOR IS NULL OR TAA.FLOOR != :floor) \n" + orderSql, pMap);
							if (snList != null && !snList.isEmpty()) {
								containerSnList.addAll(snList);
							}
						}
					}
				}
			}
			if (containerSnList.isEmpty()) {
				resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "容器：" + itemName + "无可配送库位数据！");
				return resMap;
			}
			containerSnList = MapKeyToUpperCase.upperCaseMapList(containerSnList);
			//库存容器总个数
			int allContainerSnQty = containerSnList.size();
			String msg = "";
			//剩余总共需要配送的容器个数
			int totalNum = residuePlanQty.divide(containerVolume, 0, RoundingMode.UP).intValue();
			if (allContainerSnQty < totalNum) {
				msg = "库存不足！";
			} else {
				msg = "获取配送数据成功！";
			}
			BigDecimal containerSnQty = containerVolume;
			BigDecimal residuePlanQtyNew = BigDecimal.ZERO;
			BigDecimal residuePlanQtyContainer = BigDecimal.ZERO;
			if(storageVolume.compareTo(BigDecimal.valueOf(2d)) == 0 && containerSnList.size() > 1) {
				//滚动库位要获取两个
				containerSnList = containerSnList.subList(0, 2);
				BigDecimal subtractResiduePlanQty = residuePlanQty.subtract(containerSnQty.multiply(BigDecimal.valueOf(2d)));
				residuePlanQtyNew = residuePlanQty.compareTo(containerSnQty) < 0 ? BigDecimal.ZERO : subtractResiduePlanQty;
				residuePlanQtyContainer = residuePlanQty.compareTo(containerSnQty) < 0 ? BigDecimal.ZERO : subtractResiduePlanQty.divide(containerVolume, 0, RoundingMode.UP);
			}else {
				//不管什么情况，都只取一个容器
				containerSnList = containerSnList.subList(0, 1);
				residuePlanQtyNew = residuePlanQty.compareTo(containerSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(containerSnQty);
				residuePlanQtyContainer = residuePlanQty.compareTo(containerSnQty) < 0 ? BigDecimal.ZERO : residuePlanQty.subtract(containerSnQty).divide(containerVolume, 0, RoundingMode.UP);
			}
			msg += "库位" + areaName + "对应的工单" + projectNo + "，计划量为：" + planQty + "，已生产数量为：" + outputQty + "，需要容器为："
					+ containerName + "，剩余需求总数量为：" + totalNum + "，本次配送数量为：" + containerSnList.size() + "，还需配送数量为：" + residuePlanQtyContainer;

			Map<String,Object> backParamMap = new HashMap<>();
			fromAreaId = Convert.toStr(containerSnList.get(0).get("FROM_AREA_ID"), "");
			backParamMap.put("fromAreaId", fromAreaId);
			backParamMap.put("productId", productId);
			backParamMap.put("residuePlanQty", residuePlanQtyNew);
			backParamMap.put("planQty", planQty);
			backParamMap.put("outputQty", outputQty);
			backParamMap.put("bomQty", bomQty);
			backParamMap.put("isReserve", "1");
			resMap.put("msg", msg);
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("result", containerSnList);
			resMap.put("backParam", backParamMap);
			return resMap;
		} catch (Exception e) {
			log.error("根据库位获取配送容器异常:", e);
			resMap.put("code",ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "根据库位获取配送容器异常！");
			return resMap;
		}
	}
}
