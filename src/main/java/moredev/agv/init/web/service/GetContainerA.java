package moredev.agv.init.web.service;

import cn.hutool.core.convert.Convert;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.container.vo.WmsPickVo;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @Title 获取A类物料/容器
 * @description 获取A类物料/容器
 * @ClassName GetContainerA.java
 * @author mkc
 * @version 1.0 developer 2023年7月11日 上午10:08:35 created
 * @see GetContainerA.java
 * @since 2023年7月11日 上午10:08:35
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@SuppressWarnings("rawtypes")
public class GetContainerA {

	/**
	 * 获取A类物料/容器
	 * @param tableMap 初始化时是取页面上列表的数据，自动调度和自动补料时是调一次初始化获取库位列表的接口后取返回值(因为是库位，所以只会有一条)
	 * @return
	 */
	public Map<String, Object> getContainerA(Map tableMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> paramMap = new HashMap<>();
		String dataAuth = Convert.toStr(tableMap.get("DATA_AUTH"));
		String areaType = Convert.toStr(tableMap.get("AREA_TYPE"));
		String areaId = Convert.toStr(tableMap.get("ID"));
		String areaName = Convert.toStr(tableMap.get("AREA_NAME"));
		String itemCodeId = Convert.toStr(tableMap.get("ITEM_CODE_ID"));
		String itemName = Convert.toStr(tableMap.get("ITEM_NAME"));
		String workstationId = Convert.toStr(tableMap.get("WORKSTATION_ID"));
		String workstationName = Convert.toStr(tableMap.get("WORKSTATION_NAME"));
		String isContainer = Convert.toStr(tableMap.get("IS_CONTAINER"));
		String floor = Convert.toStr(tableMap.get("FLOOR"));
		String areaIdSel = Convert.toStr(tableMap.get("AREA_ID_SEL"));
		String areaNameSel = Convert.toStr(tableMap.get("AREA_NAME_SEL"));
		//0初始化 1自动调度 2手动补料
//		String isDispatch = Convert.toStr(tableMap.get("IS_DISPATCH"), "0");
		//是否备库位补料 0否 1是
		String isReserve = Convert.toStr(tableMap.get("IS_RESERVE"), "0");
		paramMap.put("dataAuth", dataAuth);
		paramMap.put("areaType", areaType);
		paramMap.put("areaId", areaId);
		paramMap.put("areaName", areaName);
		paramMap.put("itemCodeId", itemCodeId);
		paramMap.put("itemName", itemName);
		paramMap.put("workstationId", workstationId);
		paramMap.put("workstationName", workstationName);
		paramMap.put("floor", floor);
		paramMap.put("areaIdSel", areaIdSel);
		paramMap.put("areaNameSel", areaNameSel);
		paramMap.put("isContainer", isContainer);

		//获取库位信息
		String storageSql = "SELECT DISTINCT TWA.ID,TWA.AREA_NAME,TASS.STATUS,TAA.IS_AGV,TAA.FLOOR,TALS.AREA_TYPE,TAC.IS_SF_DELIVERY,\n" +
				"TAA.AREA_TYPE AS STORAGE_TYPE,SDV.VALUE AS STORAGE_TYPE_NAME,TALS.VOLUME,TWSI.CONTAINER_COUNT \n" +
				"FROM T_WMS_AREA TWA \n" +
				"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n";
		if("0".equals(isReserve)){
			storageSql += "LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n";
		}else{
			storageSql += "LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.RESERVE_STORAGE_ID = TWA.ID\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TALS.STORAGE_ID\n";
		}
		storageSql += "LEFT JOIN (\n" +
				"    SELECT COUNT(TWSI.ITEM_CODE_ID) AS CONTAINER_COUNT,TWSI.STORAGE_ID\n" +
				"    FROM T_WMS_STOCK_INFO TWSI GROUP BY TWSI.STORAGE_ID\n" +
				") TWSI ON TWSI.STORAGE_ID = TWA.ID\n" +
				"LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'FIRST_STORAGE_TYPE' AND SDV.CODE = TAA.AREA_TYPE\n" +
				"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = TALS.ITEM_CODE_ID\n" +
				"WHERE TWA.AREA_TYPE = '3' \n" +
				"AND TWA.ID = ?\n";
		Map<String, Object> storageMap = daoSupport.queryForMap(storageSql, areaId);
		storageMap = MapKeyToUpperCase.upperCaseMap(storageMap);
		//库位状态
		String status = Convert.toStr(storageMap.get("STATUS"), "");
		//库位已存放的容器数量
		BigDecimal containerCount = Convert.toBigDecimal(storageMap.get("CONTAINER_COUNT"), BigDecimal.ZERO);
		//是否同楼层优先配送
		String isSfDelivery = Convert.toStr(storageMap.get("IS_SF_DELIVERY"), "");
		//库位容量，只有1和2(堆垛除外)
		BigDecimal storageVolume = Convert.toBigDecimal(storageMap.get("VOLUME"), BigDecimal.ZERO);
		if ("1".equals(status)) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "库位：" + areaName + "已经被占用！");
			return resMap;
		}
		if ("1".equals(isContainer) && containerCount.compareTo(BigDecimal.ZERO) > 0) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "库位：" + areaName + "是堆垛库位，还有库存，无需补料！");
			return resMap;
		}
		if (storageVolume.compareTo(BigDecimal.ZERO) <= 0) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "库位：" + areaName + "还未配置库容！");
			return resMap;
		}
		if (storageVolume.compareTo(containerCount) <= 0) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "库位：" + areaName + "已达库容，无需补料！");
			return resMap;
		}
		//A类堆垛容器用不到，所以不需要特殊处理
		storageVolume = storageVolume.subtract(containerCount);

		//获取库存SN(过滤线边仓)
		String sql = "SELECT T.DATA_AUTH,SD.NAME AS DATA_AUTH_NAME,:areaId AS TO_AREA_ID,:areaName AS TO_AREA_NAME,:areaType AS AREA_TYPE,T.STORAGE_ID AS FROM_AREA_ID,TWAR.AREA_NAME AS FROM_AREA_NAME,\n" +
				"'初始化配送' AS DELIVERY_TYPE,T.ITEM_LOT,T.ITEM_SN,T.ITEM_QTY,T.ITEM_CODE_ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,\n" +
				":workstationId AS WORKSTATION_ID,:workstationName AS WORKSTATION_NAME,:areaIdSel AS AREA_ID_SEL,:areaNameSel AS AREA_NAME_SEL,\n" +
				"SU.NAME AS INSTOCK_EMP,TO_CHAR(T.INSTOCK_TIME,'yyyy-MM-dd hh24:mi:ss') AS INSTOCK_TIME,:isContainer AS IS_CONTAINER,\n" +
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
				"LEFT JOIN (\n" +
				"    SELECT MAX(TASS.STATUS) AS STATUS,TASS.STORAGE_ID \n" +
				"    FROM T_AGV_STORAGE_STATUS TASS\n" +
				"    GROUP BY TASS.STORAGE_ID\n" +
				") TASS ON TASS.STORAGE_ID = T.STORAGE_ID\n";
		if ("1".equals(isContainer)) {
			sql += "LEFT JOIN T_AGV_CONTAINER TAC2 ON TAC2.CONTAINER_CODE_ID = T.ITEM_CODE_ID AND TAC2.CONTAINER_SN = T.ITEM_SN\n";
		} else {
			sql += "LEFT JOIN T_AGV_CONTAINER TAC2 ON TAC2.ID = T.AGV_CONTAINER_ID\n";
		}
		sql += "LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC2.CONTAINER_CODE_ID\n" +
				"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = T.STORAGE_ID\n" +
				"WHERE T.ITEM_CODE_ID = :itemCodeId\n" +
				"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
				"AND NOT EXISTS(\n" +
				"    SELECT 1 FROM T_AGV_LINE_STORAGE TALS WHERE TALS.STORAGE_ID = T.STORAGE_ID\n" +
				")\n";
		String orderSql = "";
		if("0".equals(isContainer)){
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
					"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", paramMap, WmsPickVo.class);
			if (areaPickList == null || areaPickList.isEmpty()) {
				areaPickList = daoSupport.queryForBeanList("SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\n" +
						"FROM T_WMS_PICK_CONFIGURE TWPC\n" +
						"LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\n" +
						"LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\n" +
						"LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\n" +
						"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\n" +
						"WHERE TWPC.PICK_TYPE = '4'\n" +
						"AND TWPT.TACTICS_USE = '2'\n" +
						"AND TWPC.PICK_VALUE = 'A'\n" +
						"AND TWPC.DATA_AUTH = :dataAuth\n" +
						"ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\n", paramMap, WmsPickVo.class);
			}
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
				//默认按照入库时间升序
				orderSql = " ORDER BY T.INSTOCK_TIME ";
			}
		}else{
			//容器只按照入库时间升序
			orderSql = " ORDER BY T.INSTOCK_TIME ";
		}
		//同楼层配送优先
		String floorSql = "";
		if ("Y".equals(isSfDelivery) && StrKit.isNotBlank(floor)) {
			floorSql = " AND TAA.FLOOR = :floor\n";
		}
		//根据物料找到库存中的SN
		List<Map<String, Object>> containerSnList = daoSupport.queryForMapList(sql + floorSql + orderSql, paramMap);
		if (containerSnList == null || containerSnList.isEmpty()) {
			floorSql = "";
			containerSnList = daoSupport.queryForMapList(sql + floorSql + orderSql, paramMap);
			if (containerSnList == null || containerSnList.isEmpty()) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位:" + areaName + "对应的物料:" + itemName + "，库存不足");
				return resMap;
			}
		}
		containerSnList = MapKeyToUpperCase.upperCaseMapList(containerSnList);
		//循环物料SN(因为物料出库的顺序已经确定，所以无需判断所绑定的容器配送库位和入库库位)
		List<Map<String, Object>> resSnList = new ArrayList<>();
		List<Map<String, Object>> containerSnListNew = new ArrayList<>(containerSnList);
		Set<String> resMsgList = new HashSet<>();
		//判断当前物料是不是有多种类型，且一个容器中还存放了其他物料
		for (Map<String, Object> containerSnMap : containerSnList) {
			String itemSn = Convert.toStr(containerSnMap.get("ITEM_SN"));
			//判断当前容器中是否还存放了其他物料
			List<Map<String, Object>> cList = daoSupport.queryForMapList("SELECT DISTINCT TWSI.ITEM_CODE_ID FROM T_WMS_STOCK_INFO TWSI WHERE TWSI.AGV_CONTAINER_ID = ?", Convert.toStr(containerSnMap.get("AGV_CONTAINER_ID")));
			if (cList.size() > 1) {
				containerSnListNew.remove(containerSnMap);
				resMsgList.add("当前SN：" + itemSn + "对应的容器绑定了其他物料，无法出库！");
			}
		}
		if (containerSnListNew.isEmpty()) {
			resMsgList.add("物料：" + itemName + "没有可配送的数据！");
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", StringUtils.join(resMsgList.toArray(), "/"));
			return resMap;
		}
		if ("0".equals(isContainer)) {
			//过滤还未绑定容器的物料SN
			containerSnListNew = containerSnListNew.stream().filter(m -> StrKit.isNotBlank(m.get("AGV_CONTAINER_ID"))).collect(Collectors.toList());
			//一个容器可以存放多个SN
			Map<String, List<Map<String, Object>>> groupMap = containerSnListNew.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("AGV_CONTAINER_ID"))));
			String agvContainerId = "";
			List<Map<String, Object>> containerSnListGroup = new ArrayList<>();
			for(int i = 0; i < storageVolume.intValue(); i++){
				if(groupMap.size() > i){
					agvContainerId = Convert.toStr(containerSnListNew.get(i).get("AGV_CONTAINER_ID"),"");
					containerSnListGroup = groupMap.get(agvContainerId);
				}else{
					containerSnListGroup = new ArrayList<>();
					resMsgList.add("物料：" + itemName + "库存不足！");
				}
				resSnList.addAll(containerSnListGroup);
			}
		} else {
			//如果当前库位还有容器，则不需要补料(补料时堆垛容器是全部空了之后，一整个堆垛的容器一起出库的)
			int caCount = daoSupport.queryForInt("SELECT COUNT(1) FROM T_WMS_STOCK_INFO TWSI WHERE TWSI.STORAGE_ID = ?", areaId);
			if (caCount > 0) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "当前库位：" + areaName + "还有容器无需补料！");
				return resMap;
			}
			//A类容器一定堆垛容器，是同时配送多个的，且不会有滚动库位的情况（以防万一，还是把滚动库位考虑进去）
			Map<String, List<Map<String, Object>>> groupMap = containerSnListNew.stream().collect(Collectors.groupingBy(m -> Convert.toStr(m.get("FROM_AREA_ID"))));
			String faId = "";
			List<Map<String, Object>> containerSnListGroup = new ArrayList<>();
			for (int i = 0; i < storageVolume.intValue(); i++) {
				if (groupMap.size() > i) {
					//这里只根据排序后的第一个容器获取所在库位的所有容器
					faId = Convert.toStr(containerSnListNew.get(i).get("FROM_AREA_ID"),"");
					containerSnListGroup = groupMap.get(faId);
				} else {
					containerSnListGroup = new ArrayList<>();
					resMsgList.add("容器：" + itemName + "库存不足！");
				}
				resSnList.addAll(containerSnListGroup);
			}
		}
		if (resSnList.isEmpty()) {
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "物料：" + itemName + "没有剩余对应库位");
			return resMap;
		}
		resMap.put("msg", resMsgList.isEmpty() ? "获取配送SN成功！" : StringUtils.join(resMsgList.toArray(), "/"));
		resMap.put("result", resSnList);
		return resMap;
	}
}
