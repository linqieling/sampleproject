package moredev.agv.init.web.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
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
import com.more.mes.common.barcode.GetSnService;

import cn.hutool.core.convert.Convert;
import moredev.agv.agvinfo.model.entity.AgvAllocationLog;
import moredev.agv.agvinfo.model.entity.AgvHttpLog;
import moredev.agv.agvinfo.model.entity.AgvStorageInitLog;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDetail;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDoc;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotItem;

/**
 * 
 * @Title AB类库位初始化
 * @description AB类库位初始化
 * @ClassName InitAreaService.java
 * @author mkc
 * @version 1.0 developer 2023年6月19日 上午11:42:27 created
 * @see InitAreaService.java
 * @since 2023年6月19日 上午11:42:27
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
@Service
public class InitAreaService {
    private static final Logger logger = LoggerFactory.getLogger(InitAreaService.class);

	/**
     * 获取库位信息
     * @param paramMap 入参
     * @return 库位列表
     * @author mkc
     * @since 2023年6月19日 上午11:42:36
     */
	public List<Map<String, Object>> getAreaList(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		//0物料 1容器
		String type = Convert.toStr(paramMap.get("type"), "");
		//AGV库位状态 0空闲 1占用 字典AGV_WH_STATUS
		String status = Convert.toStr(paramMap.get("status"), "");
		//1仓库 2车间
		String type2 = Convert.toStr(paramMap.get("type2"), "");
		//是否手动触发的补料 0否 1是
		String isManualFill = Convert.toStr(paramMap.get("isManualFill"), "0");
		String dataAuth = "";
		if("1".equals(isManualFill)){
			dataAuth = "FA174AFF136D496A87B65443D22357E3";
		}else{
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> resList = new ArrayList<>();
		try {
			String areaSql = "";
			if("1".equals(type2)){
				//仓库
				areaSql = "SELECT DISTINCT TWA.DATA_AUTH,TWA.ID,TWA.AREA_NAME,TALS.AREA_TYPE,TASS.STATUS,CASE WHEN TASS.STATUS = '1' THEN '占用' ELSE '空闲' END AS STATUS_VAL,\n" +
						":areaIdSel AS AREA_ID_SEL,:areaNameSel AS AREA_NAME_SEL,TALS.RESERVE_STORAGE_ID,TWAR.AREA_NAME AS RESERVE_STORAGE_NAME,\n" +
						"TALS.ITEM_CODE_ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,TALS.WORKSTATION_ID,TCA.AREA_NAME AS WORKSTATION_NAME,TALS.IS_CONTAINER,TAA.FLOOR\n";
				if("0".equals(isManualFill)) {
					areaSql += ",'0' AS IS_DISPATCH\n";
				}else {
					areaSql += ",'2' AS IS_DISPATCH\n";
				}
				areaSql += "FROM T_WMS_AREA TWA\n" +
						"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA.SUPERIOR_ID\n" +
						"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = TWA2.SUPERIOR_ID\n" +
						"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n" +
						"LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n" +
						"LEFT JOIN T_WMS_AREA TWAR ON TALS.RESERVE_STORAGE_ID = TWAR.ID\n" +
						"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TALS.ITEM_CODE_ID\n" +
						"LEFT JOIN T_CO_AREA TCA ON TALS.WORKSTATION_ID = TCA.ID\n" +
						"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
						"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = TALS.ITEM_CODE_ID\n" +
						"WHERE TWA.DATA_AUTH = :dataAuth\n" +
						"AND TWA.AREA_TYPE = '3' \n" +
						"AND TALS.AREA_TYPE IN ('A','B')\n";
				if(StrKit.isNotBlank(type)){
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
				//判断areaId的类型(ORACLE和PG的递归不一样，所以使用表关联模式)
				IWrapper<WmsArea> areaWapper = WrapperBuilder.create(WmsArea.class);
				areaWapper.eq(WmsArea::getId, Convert.toStr(paramMap.get("areaIdSel"), ""));
				WmsArea areaInfo = daoSupport.queryForBean(areaWapper);
				if ("1".equals(areaInfo.getAreaType())) {
					areaSql += "AND TWA3.ID = :areaIdSel\n";
				} else if ("2".equals(areaInfo.getAreaType())) {
					areaSql += "AND TWA2.ID = :areaIdSel\n";
				} else {
					areaSql += "AND TWA.ID = :areaIdSel\n";
				}
				//排除掉AB类人工指定批次的出入库的库位
				areaSql += "AND NOT EXISTS(\n" +
						"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
						")\n";
				areaSql += "ORDER BY TWA.AREA_NAME";
			}else{
				//车间
				areaSql = "SELECT DISTINCT TWA.DATA_AUTH,TWA.ID,TWA.AREA_NAME,TALS.AREA_TYPE,TASS.STATUS,CASE WHEN TASS.STATUS = '1' THEN '占用' ELSE '空闲' END AS STATUS_VAL,\n" +
						":areaIdSel AS AREA_ID_SEL,:areaNameSel AS AREA_NAME_SEL,TALS.RESERVE_STORAGE_ID,TWAR.AREA_NAME AS RESERVE_STORAGE_NAME,\n" +
						"TALS.ITEM_CODE_ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,TALS.WORKSTATION_ID,TCA.AREA_NAME AS WORKSTATION_NAME,TALS.IS_CONTAINER,TAA.FLOOR\n" +
						"FROM T_CO_AREA TCA\n" +
						"LEFT JOIN T_CO_AREA TCA2 ON TCA2.ID = TCA.PARENT_ID\n" +
						"LEFT JOIN T_CO_AREA TCA3 ON TCA3.ID = TCA2.PARENT_ID\n" +
						"LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.WORKSTATION_ID = TCA.ID\n" +
						"LEFT JOIN T_WMS_AREA TWA ON TALS.STORAGE_ID = TWA.ID\n" +
						"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n" +
						"LEFT JOIN T_WMS_AREA TWAR ON TALS.RESERVE_STORAGE_ID = TWAR.ID\n" +
						"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TALS.ITEM_CODE_ID\n" +
						"LEFT JOIN T_CO_AREA TCA ON TALS.WORKSTATION_ID = TCA.ID\n" +
						"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
						"LEFT JOIN T_AGV_CONFIG TAC ON TAC.ITEM_CODE_ID = TALS.ITEM_CODE_ID\n" +
						"WHERE TWA.DATA_AUTH = :dataAuth\n" +
						"AND TWA.AREA_TYPE = '3' \n" +
						"AND TALS.AREA_TYPE IN ('A','B')\n";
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
				//判断areaId的类型(ORACLE和PG的递归不一样，所以使用表关联模式)
				IWrapper<CoArea> areaWapper = WrapperBuilder.create(CoArea.class);
				areaWapper.eq(CoArea::getId, Convert.toStr(paramMap.get("areaIdSel"), ""));
				CoArea areaInfo = daoSupport.queryForBean(areaWapper);
				if ("0".equals(areaInfo.getAreaType())) {
					areaSql += "AND TCA3.ID = :areaIdSel\n";
				} else if ("1".equals(areaInfo.getAreaType())) {
					areaSql += "AND TCA2.ID = :areaIdSel\n";
				} else {
					areaSql += "AND TCA.ID = :areaIdSel\n";
				}
				//排除掉AB类人工指定批次的出入库的库位
				areaSql += "AND NOT EXISTS(\n" +
						"    SELECT 1 FROM T_AGV_NIAB_STORAGE TANS WHERE TANS.STORAGE_ID = TWA.ID\n" +
						")\n";
				areaSql += "ORDER BY TCA.AREA_NAME";
			}
			resList = daoSupport.queryForMapList(areaSql,paramMap);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("获取库位信息异常",e);
		}
		return resList;
	}

	/**
	 * AB类库位初始化
	 * @param map
	 * @return
	 * @author mkc
	 * @since 2023年6月19日 下午3:45:40
	 */
	public Map<String, Object> init(Map<String, Object> paramMap) {
		Map<String,Object> resMap = new HashMap<>();
		//仓库/车间ID
		List<Map> tableList = Convert.toList(Map.class,paramMap.get("tableList"));
		//AGV库位状态 0空闲 1占用 字典AGV_WH_STATUS
		String status = Convert.toStr(paramMap.get("status"), "");
		//0物料 1容器
		String type = Convert.toStr(paramMap.get("type"), "");
		List<Map<String, Object>> snListNew = new ArrayList<>();
		Set<String> errorList = new LinkedHashSet();
 		try {
			if("1".equals(status)){
				 resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				 resMap.put("msg", "占用的库位无法配送");
				 return resMap;
			}
			if(tableList == null || tableList.isEmpty()){
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "至少添加一条库位信息");
				return resMap;
			}
			if(StrKit.isNotBlank(type)){
				tableList = tableList.stream().filter(m -> type.equals(Convert.toStr(m.get("IS_CONTAINER"),""))).collect(Collectors.toList());
			}
			if(tableList.isEmpty()) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "没有对应类型的库位");
				return resMap;
			}
			int i = 0;
			for (Map tableMap : tableList) {
				String areaType = Convert.toStr(tableMap.get("AREA_TYPE"));
				String isContainer = Convert.toStr(tableMap.get("IS_CONTAINER"));
				/**
				 * B类物料只需要调用一次
				 * 1.初始化是根据所选区域关联的线体去匹配工单物料的
				 * 2.自动调度时是根据工单去匹配物料库位的
				 */
				boolean isContainerB = "B".equals(areaType) && "0".equals(isContainer);
				if (isContainerB){
					if(i == 0){
						i++;
					}else{
						continue;
					}
				}
				resMap = getReserveSn(tableMap);
				if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
					errorList.add(Convert.toStr(resMap.get("msg")));
				} else {
					errorList.add(Convert.toStr(resMap.get("msg")));
					snListNew.addAll((List<Map<String, Object>>) resMap.get("result"));
				}
				/**
				 * B类物料只需要调用一次
				 * 1.初始化是根据所选区域关联的线体去匹配工单物料的
				 * 2.自动调度时是根据工单去匹配物料库位的
				 */
				if (isContainerB) {
					continue;
				}
				String reserveStorageId = Convert.toStr(tableMap.get("RESERVE_STORAGE_ID"));
				String reserveStorageName = Convert.toStr(tableMap.get("RESERVE_STORAGE_NAME"));
				//备库位不为空，则备库位也要补充
				if (StrKit.isNotBlank(reserveStorageId)) {
					tableMap.put("ID", reserveStorageId);
					tableMap.put("AREA_NAME", reserveStorageName);
					tableMap.put("IS_RESERVE", "1");
					//B类物料多补充的参数
					tableMap.put("backParam", resMap.get("backParam"));
					resMap = getReserveSn(tableMap);
					if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code")))) {
						errorList.add(Convert.toStr(resMap.get("msg")));
					} else {
						errorList.add(Convert.toStr(resMap.get("msg")));
						snListNew.addAll((List<Map<String, Object>>) resMap.get("result"));
					}
				}
			}
			if(!errorList.isEmpty()){
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", StringUtils.join(errorList.toArray(),"/"));
			}else{
				resMap.put("code", ResponseCode.SUCCESS.getCode());
				resMap.put("msg", "库位初始化成功！");
			}
			resMap.put("result", snListNew);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("库位初始化异常:", e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "库位初始化异常:" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * 获取配送的物料/容器SN
	 * @param tableMap
	 * @author mkc
	 * @since 2023年6月19日 下午8:09:05
	 */
	private Map<String,Object> getReserveSn(Map tableMap) {
		Map<String, Object> resMap = new HashMap<>();
		List<Map<String,Object>> snListNew = new ArrayList<>();
		try {
			String areaType = Convert.toStr(tableMap.get("AREA_TYPE"));
			String isContainer = Convert.toStr(tableMap.get("IS_CONTAINER"));
			//0初始化 1自动调度 2手动补料
			String isDispatch = Convert.toStr(tableMap.get("IS_DISPATCH"), "0");
			String dataAuth = "";
			String deptId = "";
			String userId = "";
			if ("0".equals(isDispatch)) {
				UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
				dataAuth = userPrincipal.getDataAuth();
				deptId = userPrincipal.getDeptId();
				userId = userPrincipal.getUserId();
			} else {
				//TODO 自动调度和自动补料(AGV回调的时候)不知道组织机构，先用默认机构数据
				dataAuth = "FA174AFF136D496A87B65443D22357E3";
				deptId = "5f374e50f4b14de2b43227335901bbf2";
				userId = "1";
			}
			if ("A".equals(areaType)) {
				GetContainerA ca = new GetContainerA();
				resMap = ca.getContainerA(tableMap);
			} else {
				//从排程中获取对应工单物料的容器SN
				GetContainerB cb = new GetContainerB();
				resMap = cb.getContainerB(tableMap);
			}
			if (ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(resMap.get("code"), ""))) {
				return resMap;
			}
			snListNew = (List<Map<String, Object>>) resMap.get("result");
			//调用AGV和日志记录
			Map<String,Object> logResMap = saveLog(snListNew, isContainer, isDispatch, dataAuth, deptId, userId, 1);
			//TODO 调拨单生成失败时备库位还要处理吗
			if(ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(logResMap.get("code"),""))){
				return logResMap;
			}
		} catch(Exception e){
			e.printStackTrace();
			logger.error("获取配送SN异常:", e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "获取配送SN异常:" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * 记录日志
	 * @param snListNew 容器SN列表
	 * @param isContainer 是否是容器
	 * @param isDispatch 是否自动调度
	 * @param dataAuth
	 * @param deptId
	 * @param userId
	 * @param isInit 是否初始化 0否 1是
	 * @return
	 * @throws JsonProcessingException
	 * @author mkc
	 * @since 2023年7月4日 上午9:00:03
	 */
	public Map<String, Object> saveLog(List<Map<String, Object>> snListNew, String isContainer, String isDispatch, String dataAuth, String deptId, String userId, int isInit) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		if(!snListNew.isEmpty()){
			//TODO 循环调用会不会有问题
			for (Map<String, Object> snMapNew : snListNew) {
				//TODO 发送任务到AGV
				Map<String, String> tMap = new HashMap<>();
				tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
				tMap.put("REQUESTID", IdKit.simpleUUID());
				tMap.put("DOC_NUM", null);
				tMap.put("TASKTYPE", "3");
				tMap.put("FROM", Convert.toStr(snMapNew.get("FROM_AREA_ID"), ""));
				tMap.put("TO", Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
				tMap.put("ITEM_SN", Convert.toStr(snMapNew.get("ITEM_SN"), ""));
				tMap.put("TYPE", "1".equals(isDispatch) ? "自动调度配送" : "AGV初始化库位配送");
				tMap.put("PRIORITY", "127");
				tMap.put("GROUPID", "GROUPID");
				tMap.put("DIRECTION", "Other");

				//记录接口调用日志
				AgvHttpLog agvHttpLog = new AgvHttpLog();
				agvHttpLog.setId(IdKit.simpleUUID());
				agvHttpLog.setMethod("");
				try {
					agvHttpLog.setReqdata(JsonKit.toJson(tMap));
				} catch (JsonProcessingException e) {
					agvHttpLog.setReqdata(tMap.toString());
				}
				agvHttpLog.setRes("");
				agvHttpLog.setType("1".equals(isDispatch) ? "自动调度配送" : "AGV初始化库位配送");
				agvHttpLog.setUrl("");
				agvHttpLog.setCreateUser(userId);
				agvHttpLog.setCreateTime(DateKit.currentTime());
				agvHttpLog.setDataAuth(dataAuth);
				agvHttpLog.setDeptId(deptId);
				daoSupport.insert(agvHttpLog);

				//新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
				AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
				agvStorageStatus.setId(IdKit.simpleUUID());
				agvStorageStatus.setItemSn(Convert.toStr(snMapNew.get("ITEM_SN"), ""));
				agvStorageStatus.setStatus("1");
				agvStorageStatus.setStorageId(Convert.toStr(snMapNew.get("FROM_AREA_ID"), ""));
				agvStorageStatus.setCreateUser(userId);
				agvStorageStatus.setCreateTime(DateKit.currentTime());
				agvStorageStatus.setDataAuth(dataAuth);
				agvStorageStatus.setDeptId(deptId);
				daoSupport.insert(agvStorageStatus);
				agvStorageStatus = new AgvStorageStatus();
				agvStorageStatus.setId(IdKit.simpleUUID());
				agvStorageStatus.setItemSn(Convert.toStr(snMapNew.get("ITEM_SN"), ""));
				agvStorageStatus.setStatus("1");
				agvStorageStatus.setStorageId(Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
				agvStorageStatus.setCreateUser(userId);
				agvStorageStatus.setCreateTime(DateKit.currentTime());
				agvStorageStatus.setDataAuth(dataAuth);
				agvStorageStatus.setDeptId(deptId);
				daoSupport.insert(agvStorageStatus);

				if(isInit == 1){
					//新增AB类库位初始化日志
					AgvStorageInitLog agvStorageInitLog = new AgvStorageInitLog();
					agvStorageInitLog.setId(IdKit.simpleUUID());
					agvStorageInitLog.setAreaId(Convert.toStr(snMapNew.get("AREA_ID_SEL"), ""));
					agvStorageInitLog.setStartStorageId(Convert.toStr(snMapNew.get("FROM_AREA_ID"), ""));
					agvStorageInitLog.setEndStorageId(Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
					agvStorageInitLog.setItemCodeId(Convert.toStr(snMapNew.get("ITEM_CODE_ID"), ""));
					agvStorageInitLog.setItemSn(Convert.toStr(snMapNew.get("ITEM_SN"), ""));
					agvStorageInitLog.setItemQty(Convert.toBigDecimal(snMapNew.get("ITEM_QTY"), BigDecimal.ZERO));
					agvStorageInitLog.setCreateUser(userId);
					agvStorageInitLog.setCreateTime(DateKit.currentTime());
					agvStorageInitLog.setDataAuth(dataAuth);
					agvStorageInitLog.setDeptId(deptId);
					daoSupport.insert(agvStorageInitLog);
				}

				//新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
				AgvAllocationLog agvAllocationLog = new AgvAllocationLog();
				agvAllocationLog.setId(IdKit.simpleUUID());
				agvAllocationLog.setStorageId(Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
				agvAllocationLog.setItemSn(Convert.toStr(snMapNew.get("ITEM_SN"), ""));
				agvAllocationLog.setItemCodeId(Convert.toStr(snMapNew.get("ITEM_CODE_ID"), ""));
				agvAllocationLog.setItemQty(Convert.toBigDecimal(snMapNew.get("ITEM_QTY"), BigDecimal.ZERO));
				agvAllocationLog.setWorkstationId(Convert.toStr(snMapNew.get("WORKSTATION_ID"), ""));
				agvAllocationLog.setAreaId(Convert.toStr(snMapNew.get("AREA_ID_SEL"), ""));
				agvAllocationLog.setOperator(userId);
				agvAllocationLog.setOperationTime(DateKit.currentTime());
				agvAllocationLog.setAllocationType("3");
				agvAllocationLog.setCreateUser(userId);
				agvAllocationLog.setCreateTime(DateKit.currentTime());
				agvAllocationLog.setDataAuth(dataAuth);
				agvAllocationLog.setDeptId(deptId);
				daoSupport.insert(agvAllocationLog);

				if("0".equals(isContainer)){
					//TODO 物料要生成调拨单
					GetSnService gss = new GetSnService();
					String docNo = gss.getSnForDocNum("DJ15", null, userId, dataAuth);
					if (docNo.contains("NG")) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "生成调拨单号失败！");
						return resMap;
					}
					WmsAllotDoc allotDoc = new WmsAllotDoc();
					String allotDocId = IdKit.simpleUUID();
					allotDoc.setId(allotDocId);
					allotDoc.setDocNo(docNo);
					allotDoc.setDispatchSn("");
					allotDoc.setDocStatus("3");
					allotDoc.setIsBadAllot("N");
					allotDoc.setPlanAllotDate(DateKit.currentTime());
					allotDoc.setAllotDate(DateKit.currentTime());
					allotDoc.setCloseTime(DateKit.currentTime());
					allotDoc.setCloseEmp(userId);
					allotDoc.setIsUploadErp("Y");
					allotDoc.setDocType("DJ15");
					allotDoc.setDataAuthIn(dataAuth);
					allotDoc.setFinishTime(DateKit.currentTime());
					allotDoc.setDataAuthOut(dataAuth);
					allotDoc.setLightFlag("N");
					allotDoc.setCreateUser(userId);
					allotDoc.setCreateTime(DateKit.currentTime());
					allotDoc.setDataAuth(dataAuth);
					allotDoc.setDeptId(deptId);
					daoSupport.insert(allotDoc);

					WmsAllotItem allotItem = new WmsAllotItem();
					String allotItemId = IdKit.simpleUUID();
					allotItem.setId(allotItemId);
					allotItem.setItemSeq(BigDecimal.ONE);
					allotItem.setPlanQty(Convert.toBigDecimal(snMapNew.get("ITEM_QTY"), BigDecimal.ZERO));
					allotItem.setReceiveQty(Convert.toBigDecimal(snMapNew.get("ITEM_QTY"), BigDecimal.ZERO));
					allotItem.setHandoverQty(Convert.toBigDecimal(snMapNew.get("ITEM_QTY"), BigDecimal.ZERO));
					allotItem.setUploadQty(BigDecimal.ZERO);
					allotItem.setStatus("3");
					allotItem.setFirstTime(DateKit.currentTime());
					allotItem.setFinishTime(DateKit.currentTime());
					allotItem.setDocId(allotDocId);
					allotItem.setItemCodeId(Convert.toStr(snMapNew.get("ITEM_CODE_ID"), ""));
					allotItem.setInWhId(Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
					allotItem.setOutWhId(Convert.toStr(snMapNew.get("FROM_AREA_ID"), ""));
					allotItem.setCreateUser(userId);
					allotItem.setCreateTime(DateKit.currentTime());
					allotItem.setDataAuth(dataAuth);
					allotItem.setDeptId(deptId);
					daoSupport.insert(allotItem);

					WmsAllotDetail allotDetail = new WmsAllotDetail();
					String allotDetailId = IdKit.simpleUUID();
					allotDetail.setId(allotDetailId);
					allotDetail.setDocNo(docNo);
					allotDetail.setItemId(allotItemId);
					allotDetail.setItemSn(Convert.toStr(snMapNew.get("ITEM_SN"), ""));
					allotDetail.setItemLot(Convert.toStr(snMapNew.get("ITEM_LOT"), ""));
					allotDetail.setItemCode(Convert.toStr(snMapNew.get("ITEM_CODE"), ""));
					allotDetail.setItemQty(Convert.toBigDecimal(snMapNew.get("ITEM_QTY"), BigDecimal.ZERO));
					allotDetail.setHandoverTime(DateKit.currentTime());
					allotDetail.setHandoverEmp(userId);
					allotDetail.setErpStatus("1");
					allotDetail.setErpRetryTimes(BigDecimal.ZERO);
					allotDetail.setItemCodeId(Convert.toStr(snMapNew.get("ITEM_CODE_ID"), ""));
					allotDetail.setWhId(Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
					allotDetail.setStorageId(Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
					allotDetail.setDistrictId(Convert.toStr(snMapNew.get("TO_AREA_ID"), ""));
					allotDetail.setCreateUser(userId);
					allotDetail.setCreateTime(DateKit.currentTime());
					allotDetail.setDataAuth(dataAuth);
					allotDetail.setDeptId(deptId);
					daoSupport.insert(allotDetail);
				}
			}
		}
		return resMap;
	}
}
