package moredev.agv.areaback.web.service;

import cn.hutool.core.convert.Convert;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.agv.agvinfo.model.entity.AgvAllocationLog;
import moredev.agv.agvinfo.model.entity.AgvHttpLog;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @Title AB类库位初始化
 * @description AB类库位初始化
 * @ClassName InitAreaService.java
 * @author mkc
 * @version 1.0 developer 2023年6月19日 上午11:42:27 created
 * @see AreaBackService.java
 * @since 2023年6月19日 上午11:42:27
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
@Service
public class AreaBackService {
    private static final Logger logger = LoggerFactory.getLogger(AreaBackService.class);

    /**
     * 获取物料SN信息
     * @param paramMap
     * @return
     * @author mkc
     * @since 2023年6月21日 下午5:58:45
     */
	public List<Map<String, Object>> getAreaSnList(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		//0物料 1容器
		String type = Convert.toStr(paramMap.get("type"), "");
		//AGV库位状态 0空闲 1占用 字典AGV_WH_STATUS
		String status = Convert.toStr(paramMap.get("status"), "");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> resList = new ArrayList<>();
		try {
			//判断当前库位是主库位还是备库位
			int isMainStorage = 1;
			Map<String,Object> storageMap = daoSupport.queryForMap("SELECT ID FROM T_AGV_LINE_STORAGE WHERE STORAGE_ID = :areaId", paramMap);
			if(storageMap == null){
				storageMap = daoSupport.queryForMap("SELECT ID FROM T_AGV_LINE_STORAGE WHERE RESERVE_STORAGE_ID = :areaId", paramMap);
				if(storageMap != null){
					isMainStorage = 0;
				}
			}
			String areaSql = "SELECT T.*,TCI.ITEM_NAME AS CONTAINER_NAME FROM (\n" +
					"    SELECT DISTINCT TWSI.DATA_AUTH,SD.NAME AS DATA_AUTH_NAME,TWA.ID AS AREA_ID,TWA.AREA_NAME,TALS.AREA_TYPE,TASS.STATUS,CASE WHEN TASS.STATUS = '1' THEN '占用' ELSE '空闲' END AS STATUS_VAL,TALS.VOLUME,\n";
			if(isMainStorage == 1){
				areaSql += "    TALS.RESERVE_STORAGE_ID,TWAR.AREA_NAME AS RESERVE_STORAGE_NAME,\n";
			}else{
				areaSql += "    '' AS RESERVE_STORAGE_ID,'' AS RESERVE_STORAGE_NAME,\n";
			}
			areaSql += "    TWSI.ITEM_SN,TWSI.ITEM_QTY,TWSI.ITEM_QTY AS BACK_QTY,TALS.WORKSTATION_ID,TCA.AREA_NAME AS WORKSTATION_NAME,\n" +
					"    TWSI.ITEM_CODE_ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,TAA.FLOOR,TALS.IS_CONTAINER,TWSI.AGV_CONTAINER_ID,\n" +
					"    CASE TALS.IS_CONTAINER WHEN '1' THEN TWSI.ITEM_CODE_ID ELSE TAC.CONTAINER_CODE_ID END AS CONTAINER_CODE_ID,\n" +
					"    CASE TALS.IS_CONTAINER WHEN '1' THEN TWSI.ITEM_SN ELSE TAC.CONTAINER_SN END AS CONTAINER_SN,\n" +
					"    TAC3.IS_SF_DELIVERY,TAC3.IN_WH_ID,TAC3.SECOND_IN_WH,TAC3.DELIVERY_WH_ID\n" +
					"    FROM T_WMS_STOCK_INFO TWSI\n" +
					"    LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWSI.STORAGE_ID\n" +
					"    LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n";
			if (isMainStorage == 1) {
				areaSql += "    LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n" +
						"    LEFT JOIN T_WMS_AREA TWAR ON TALS.RESERVE_STORAGE_ID = TWAR.ID\n";
			} else {
				areaSql += "    LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.RESERVE_STORAGE_ID = TWA.ID\n";
			}
			areaSql += "    LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TWSI.ITEM_CODE_ID\n" +
					"    LEFT JOIN T_CO_AREA TCA ON TCA.ID = TALS.WORKSTATION_ID\n" +
					"    LEFT JOIN T_AGV_CONTAINER TAC ON TAC.ID = TWSI.AGV_CONTAINER_ID\n" +
					"    LEFT JOIN T_AGV_CONTAINER TAC2 ON TAC2.CONTAINER_CODE_ID = TWSI.ITEM_CODE_ID\n" +
					"    LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWSI.STORAGE_ID\n" +
					"    LEFT JOIN SY_DEPT SD ON SD.ID = TWSI.DATA_AUTH\n" +
					"    LEFT JOIN T_AGV_CONFIG TAC3 ON TAC3.ITEM_CODE_ID = TWSI.ITEM_CODE_ID\n" +
					"    WHERE TWA.DATA_AUTH = :dataAuth\n" +
					"    AND TWSI.STORAGE_ID = :areaId \n" +
					"    AND TWA.AREA_TYPE = '3' \n" +
					"    AND TALS.AREA_TYPE IN ('A','B')\n";
			if (StrKit.isNotBlank(type)) {
				areaSql += " AND TALS.IS_CONTAINER = :type ";
			}
			//AGV库位状态
			if (StrKit.isNotBlank(status)) {
				if ("0".equals(status)) {
					//空闲
					areaSql += " AND (TASS.STATUS IS NULL OR TASS.STATUS = '0') ";
				} else if ("1".equals(status)) {
					//占用
					areaSql += " AND TASS.STATUS = '1' ";
				}
			}
			areaSql += ") T\n" +
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = T.CONTAINER_CODE_ID\n" +
					"ORDER BY T.ITEM_SN\n";
			resList = daoSupport.queryForMapList(areaSql, paramMap);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("获取物料SN信息异常", e);
		}
		return resList;
	}

	/**
	 * 物料回库
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月21日 下午5:58:51
	 */
	public Map<String, Object> back(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		//物料SN列表
		List<Map> tableList = Convert.toList(Map.class, paramMap.get("tableList"));
		//AGV库位状态 0空闲 1占用 字典AGV_WH_STATUS
		String status = Convert.toStr(paramMap.get("status"), "");
		//0物料 1容器
		String type = Convert.toStr(paramMap.get("type"), "");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<Map<String, Object>> areaListNew = new ArrayList<>();
		Set<String> errorList = new HashSet<>();
		try {
			if ("1".equals(status)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "占用的库位无法配送");
				return resMap;
			}
			if (tableList == null || tableList.isEmpty()) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "至少添加一条物料信息");
				return resMap;
			}
			if (StrKit.isNotBlank(type)) {
				tableList = tableList.stream().filter(m -> type.equals(Convert.toStr(m.get("IS_CONTAINER"), ""))).collect(Collectors.toList());
			}
			if (tableList.isEmpty()) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "没有对应类型的物料");
				return resMap;
			}
			/*
			 * 目前是直接选择到库位的，所以当前SN都是在同一个库位下，物料都是同一个容器
			 * 考虑到实用性，这边改成支持选择仓库、库区，及当前SN可以在不同的库位容器中
			 */
			Map<String,List<Map>> areaGroupMap = tableList.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("AREA_ID"))));
			for(Map.Entry<String, List<Map>> entry : areaGroupMap.entrySet()){
				String fromAreaId = entry.getKey();
				List<Map> areaSnList = entry.getValue();
				String fromAreaName = Convert.toStr(areaSnList.get(0).get("AREA_NAME"));
				String floor = Convert.toStr(areaSnList.get(0).get("FLOOR"));
				String isContainer = Convert.toStr(areaSnList.get(0).get("IS_CONTAINER"));
				String inWhId = "";
				String secondInWh = "";
				String isSfDelivery = "";
				String containerCodeId = "";
				String containerName = "";
				Map<String,Object> pMap = new HashMap<>();
				Map<String, List<Map>> containerGroupMap = null;
				if("0".equals(isContainer)){
					containerGroupMap = areaSnList.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("AGV_CONTAINER_ID"))));
				}else {
					containerGroupMap = areaSnList.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("ITEM_CODE_ID"))));
				}
				int i = 0;
				//获取入库库位
				for (Map.Entry<String, List<Map>> containerEntry : containerGroupMap.entrySet()) {
					List<Map> containerAreaSnList = containerEntry.getValue();
					if ("0".equals(isContainer)) {
						containerCodeId = Convert.toStr(containerAreaSnList.get(0).get("CONTAINER_CODE_ID"));
					} else {
						containerCodeId = containerEntry.getKey();
					}
					containerName = Convert.toStr(containerAreaSnList.get(0).get("CONTAINER_NAME"));
					inWhId = Convert.toStr(containerAreaSnList.get(0).get("IN_WH_ID"));
					secondInWh = Convert.toStr(containerAreaSnList.get(0).get("SECOND_IN_WH"));
					isSfDelivery = Convert.toStr(containerAreaSnList.get(0).get("IS_SF_DELIVERY"));
					if(StrKit.isBlank(inWhId) && StrKit.isBlank(secondInWh)){
						errorList.add("容器:" + containerName + "还未配置优先级库位类型！");
						continue;
					}
					String toAreaId = "";
					String toAreaName = "";
					pMap.put("fromAreaId", fromAreaId);
					pMap.put("fromAreaName", fromAreaName);
					pMap.put("inWhId", inWhId);
					pMap.put("secondInWh", secondInWh);
					pMap.put("isSfDelivery", isSfDelivery);
					pMap.put("floor", floor);
					pMap.put("containerCodeId", containerCodeId);
					pMap.put("containerName", containerName);
					pMap.put("dataAuth", dataAuth);
					Map<String,Object> rMap = getReserveArea(pMap,i);
					if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(rMap.get("code")))) {
						errorList.add(Convert.toStr(rMap.get("msg")));
					} else {
						toAreaId = Convert.toStr(rMap.get("toAreaId"));
						toAreaName = Convert.toStr(rMap.get("toAreaName"));
						for (Map containerAreaSnMap : containerAreaSnList) {
							containerAreaSnMap.put("TO_AREA_ID", toAreaId);
							containerAreaSnMap.put("TO_AREA_NAME", toAreaName);
							areaListNew.add(containerAreaSnMap);

							//TODO 记录日志 发送任务到AGV（需要修改库存数量，堆垛容器怎么处理） 应该是同一个GROUPID
							Map<String, String> tMap = new HashMap<>();
							tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
							tMap.put("REQUESTID", IdKit.simpleUUID());
							tMap.put("DOC_NUM", null);
							tMap.put("TASKTYPE", "3");
							tMap.put("FROM", fromAreaId);
							tMap.put("TO", toAreaId);
							tMap.put("ITEM_SN", Convert.toStr(containerAreaSnMap.get("ITEM_SN")));
							tMap.put("TYPE", "AB类库位人工回库配送");
							tMap.put("PRIORITY", "127");
							tMap.put("GROUPID", "GROUPID");
							tMap.put("DIRECTION", "Other");

							//记录接口调用日志
							AgvHttpLog agvHttpLog = new AgvHttpLog();
							agvHttpLog.setId(IdKit.simpleUUID());
							agvHttpLog.setMethod("");
							agvHttpLog.setReqdata(JsonKit.toJson(tMap));
							agvHttpLog.setRes("");
							agvHttpLog.setType("AB类库位人工回库配送");
							agvHttpLog.setUrl("");
							ServiceFacade.getAppToolService().addSysDefCol(agvHttpLog, userPrincipal);
							daoSupport.insert(agvHttpLog);

							//新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
							AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
							agvStorageStatus.setId(IdKit.simpleUUID());
							agvStorageStatus.setItemSn(Convert.toStr(containerAreaSnMap.get("ITEM_SN")));
							agvStorageStatus.setStatus("1");
							agvStorageStatus.setStorageId(fromAreaId);
							ServiceFacade.getAppToolService().addSysDefCol(agvStorageStatus, userPrincipal);
							daoSupport.insert(agvStorageStatus);
							agvStorageStatus = new AgvStorageStatus();
							agvStorageStatus.setId(IdKit.simpleUUID());
							agvStorageStatus.setItemSn(Convert.toStr(containerAreaSnMap.get("ITEM_SN")));
							agvStorageStatus.setStatus("1");
							agvStorageStatus.setStorageId(toAreaId);
							ServiceFacade.getAppToolService().addSysDefCol(agvStorageStatus, userPrincipal);
							daoSupport.insert(agvStorageStatus);

							//新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
							AgvAllocationLog agvAllocationLog = new AgvAllocationLog();
							agvAllocationLog.setId(IdKit.simpleUUID());
							agvAllocationLog.setStorageId(fromAreaId);
							agvAllocationLog.setItemSn(Convert.toStr(containerAreaSnMap.get("ITEM_SN")));
							agvAllocationLog.setItemCodeId(Convert.toStr(containerAreaSnMap.get("ITEM_CODE_ID")));
							agvAllocationLog.setItemQty(Convert.toBigDecimal(containerAreaSnMap.get("BACK_QTY"), BigDecimal.ZERO));
							agvAllocationLog.setWorkstationId(Convert.toStr(containerAreaSnMap.get("WORKSTATION_ID")));
							agvAllocationLog.setAreaId(fromAreaId);
							agvAllocationLog.setOperator(userPrincipal.getUserId());
							agvAllocationLog.setOperationTime(DateKit.currentTime());
							agvAllocationLog.setAllocationType("3");
							ServiceFacade.getAppToolService().addSysDefCol(agvAllocationLog, userPrincipal);
							daoSupport.insert(agvAllocationLog);

						}
					}
					i++;
				}
			}
			if (!errorList.isEmpty()) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", StringUtils.join(errorList.toArray(), "/"));
			} else {
				resMap.put("code", ResponseCode.SUCCESS.getCode());
				resMap.put("msg", "AB类库位人工回库配送成功！");
			}
			resMap.put("result", areaListNew);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("AB类库位人工回库配送异常:", e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "AB类库位人工回库配送异常:" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * 根据当前库位上的容器，获取合适的入库库位
	 * @param paramMap
	 * @return
	 */
	private Map<String, Object> getReserveArea(Map<String, Object> paramMap,int seq) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		String fromAreaId = Convert.toStr(paramMap.get("fromAreaId"));
		String fromAreaName = Convert.toStr(paramMap.get("fromAreaName"));
		String inWhId = Convert.toStr(paramMap.get("inWhId"));
		String secondInWh = Convert.toStr(paramMap.get("secondInWh"));
		String isSfDelivery = Convert.toStr(paramMap.get("isSfDelivery"));
		String floor = Convert.toStr(paramMap.get("floor"));
		String containerCodeId = Convert.toStr(paramMap.get("containerCodeId"));
		String containerName = Convert.toStr(paramMap.get("containerName"));
		//判断当前库位状态(滚动库位时只需要第一次判断)
		if(seq == 0){
			Map<String,Object> storageStatusMap = daoSupport.queryForMap("SELECT DISTINCT STATUS FROM T_AGV_STORAGE_STATUS TASS WHERE STORAGE_ID = ?", fromAreaId);
			if (storageStatusMap != null && "1".equals(Convert.toStr(storageStatusMap.get("STATUS"), ""))) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位：" + fromAreaName + "不是空闲状态");
				return resMap;
			}
		}
		//根据容器优先级库位类型（1-9）
		Set<String> storageTypeSet = new LinkedHashSet<>();
		Map<String,Object> storageTypeMap = daoSupport.queryForMap("SELECT DISTINCT TACP.FIRST_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.THREE_STORAGE_TYPE,TACP.FOUR_STORAGE_TYPE,\n" +
				"TACP.FIVE_STORAGE_TYPE,TACP.SIX_STORAGE_TYPE,TACP.SEVEN_STORAGE_TYPE,TACP.EIGHT_STORAGE_TYPE,TACP.NINE_STORAGE_TYPE\n" +
				"FROM T_AGV_CONTAINER TAC\n" +
				"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC.CONTAINER_CODE_ID\n" +
				"WHERE TAC.CONTAINER_CODE_ID = ?", containerCodeId);
		String firstStorageType = Convert.toStr(storageTypeMap.get("FIRST_STORAGE_TYPE"));
		String secondStorageType = Convert.toStr(storageTypeMap.get("SECOND_STORAGE_TYPE"));
		String threeStorageType = Convert.toStr(storageTypeMap.get("THREE_STORAGE_TYPE"));
		String fourStorageType = Convert.toStr(storageTypeMap.get("FOUR_STORAGE_TYPE"));
		String fiveStorageType = Convert.toStr(storageTypeMap.get("FIVE_STORAGE_TYPE"));
		String sixStorageType = Convert.toStr(storageTypeMap.get("SIX_STORAGE_TYPE"));
		String sevenStorageType = Convert.toStr(storageTypeMap.get("SEVEN_STORAGE_TYPE"));
		String eightStorageType = Convert.toStr(storageTypeMap.get("EIGHT_STORAGE_TYPE"));
		String nineStorageType = Convert.toStr(storageTypeMap.get("NINE_STORAGE_TYPE"));
		if (StrKit.isBlank(firstStorageType)) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "容器：" + containerName + "还未配置容器与库位类型优先级！");
			return resMap;
		}
		storageTypeSet.add(firstStorageType);
		storageTypeSet.add(secondStorageType);
		storageTypeSet.add(threeStorageType);
		storageTypeSet.add(fourStorageType);
		storageTypeSet.add(fiveStorageType);
		storageTypeSet.add(sixStorageType);
		storageTypeSet.add(sevenStorageType);
		storageTypeSet.add(eightStorageType);
		storageTypeSet.add(nineStorageType);

		//获取入库仓下的库位
		String sql = "SELECT TWA.ID AS TO_AREA_ID,TWA.AREA_NAME AS TO_AREA_NAME,TWA.AREA_SN\n" +
				"FROM T_WMS_AREA TWA\n" +
				"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA.SUPERIOR_ID\n" +
				"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = TWA2.SUPERIOR_ID\n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n" +
				"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
				"LEFT JOIN (\n" +
				"    SELECT SUM(TWSI.ITEM_QTY) AS ITEM_QTY,TWSI.STORAGE_ID \n" +
				"    FROM T_WMS_STOCK_INFO TWSI\n" +
				"    GROUP BY TWSI.STORAGE_ID\n" +
				") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" +
				"WHERE TWA.DATA_AUTH = :dataAuth\n" +
				"AND TWA.AREA_TYPE = '3'\n" +
				"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
				"AND (TWSI.ITEM_QTY IS NULL OR TWSI.ITEM_QTY = 0)\n";
		String inAreaSql = "";
		//判断areaId的类型(ORACLE和PG的递归不一样，所以使用表关联模式)
		IWrapper<WmsArea> areaWapper = WrapperBuilder.create(WmsArea.class);
		String[] areaIdArray = {inWhId, secondInWh};
		int count = 0;
		for (String aId : areaIdArray) {
			if (StrKit.isBlank(aId)) {
				break;
			}
			areaWapper.eq(WmsArea::getId, aId);
			WmsArea areaInfo = daoSupport.queryForBean(areaWapper);
			paramMap.put("inAreaId", aId);
			if ("1".equals(areaInfo.getAreaType())) {
				inAreaSql = " AND TWA3.ID = :inAreaId\n";
			} else if ("2".equals(areaInfo.getAreaType())) {
				inAreaSql = " AND TWA2.ID = :inAreaId\n";
			}
			count = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + sql + inAreaSql + ") T ", paramMap, Integer.class);
			if (count > 0) {
				break;
			}
		}
		if(count == 0){
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "容器：" + containerName + "没有可配送库位");
			return resMap;
		}
		sql = sql + inAreaSql;
		//过滤指定优先级库位类型的库位(有9个优先级，要做9次判断。。)
		sql += " AND TAA.AREA_TYPE = :storageType\n";
		for(String storageType : storageTypeSet){
			paramMap.put("storageType", storageType);
			count = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + sql + ") T ", paramMap, Integer.class);
			if (count > 0) {
				break;
			}
		}
		if (count == 0) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "库位" + fromAreaName + "对应的物料没有剩余可入库库位！");
			return resMap;
		}
		//同楼层配送优先
		String floorSql = "";
		if ("Y".equals(isSfDelivery) && StrKit.isNotBlank(floor)) {
			floorSql = " AND TAA.FLOOR = :floor\n";
			count = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + sql + floorSql +") T ", paramMap, Integer.class);
			if (count == 0) {
				floorSql = "";
			}
		}
		//获取最终库入库的库位
		List<Map<String,Object>> areaList = daoSupport.queryForMapList(sql + floorSql, paramMap);
		Map<String,Object> areaMap = areaList.get(0);
		String toAreaId = Convert.toStr(areaMap.get("TO_AREA_ID"));
		String toAreaName = Convert.toStr(areaMap.get("TO_AREA_NAME"));
		resMap.put("toAreaId", toAreaId);
		resMap.put("toAreaName", toAreaName);
		resMap.put("code", ResponseCode.SUCCESS.getCode());
		resMap.put("msg", "获取配送库位成功！");
		resMap.put("result", areaMap);
		return resMap;
	}

}
