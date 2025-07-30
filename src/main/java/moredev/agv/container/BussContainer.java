package moredev.agv.container;

import cn.hutool.core.convert.Convert;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvinfo.model.entity.AgvAllocationLog;
import moredev.agv.agvinfo.model.entity.AgvHttpLog;
import moredev.agv.agvinfo.model.entity.AgvLineItem;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.agv.container.vo.AgvContainerVo;
import moredev.agv.container.vo.ContainerSnVo;
import moredev.agv.container.vo.ContainerStockVo;
import moredev.agv.container.vo.WmsAreaAgvVo;
import moredev.agv.init.web.service.InitAreaService;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.common.cls.commonmode.PagingUtils;
import net.bytebuddy.asm.Advice.This;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @Title 容器操作公共类 
 * @description 容器操作公共类
 * @ClassName BussContainer.java
 * @author mkc
 * @version 1.0 developer 2023年6月5日 下午5:30:04 created
 * @see BussContainer.java
 * @since 2023年6月5日 下午5:30:04
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class BussContainer {
	public final Logger log = LoggerFactory.getLogger(This.class);

	/**
	 * 容器绑定/更换/解绑
	 * @param paramMap
	 * @param type 0绑定 1更换 2解绑
	 * @return
	 * @author mkc
	 * @since 2023年6月26日 上午9:35:02
	 */
	public Map<String, Object> bind(Map<String, Object> paramMap,int type) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		String dataAuth = Convert.toStr(paramMap.get("dataAuth"));
		String sn = Convert.toStr(paramMap.get("sn"));
		String msg = type == 0 ? "绑定" : (type == 1 ? "更换" : "解绑");
		try {
			List<ContainerSnVo> snList = JsonKit.parseJsonI18n(JsonKit.toJson(paramMap.get("snList")), ContainerSnVo.class);
			if(StrKit.isBlank(sn)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "SN不能为空！");
				return resMap;
			}
			//判断SN是物料还是容器
			ContainerSnVo containerSnVo = daoSupport.queryForBean("SELECT TWSI.ID,TWSI.ITEM_CODE_ID,TWSI.ITEM_SN,TCI.ITEM_CODE,TWSI.IN_DOC,TWDT.TYPE_NAME,\n" +
					"TWA.AREA_NAME AS AREA_NAME1,TWA2.AREA_NAME AS AREA_NAME2,TWA3.AREA_NAME AS AREA_NAME3,\n" +
					"TWSI.ITEM_QTY,TWSI.ITEM_LOT,TCI2.ITEM_NAME AS CONTAINER_NAME,TWRI.CONNECT_DOC,TWSI.AGV_CONTAINER_ID\n" +
					"FROM T_WMS_STOCK_INFO TWSI\n" +
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TWSI.ITEM_CODE_ID\n" +
					"LEFT JOIN T_WMS_RECEIVE_DOC TWRD ON TWRD.DOC_NO = TWSI.IN_DOC AND TWSI.DATA_AUTH = TWSI.DATA_AUTH\n" +
					"LEFT JOIN T_WMS_DOC_TYPE TWDT ON TWDT.TYPE_SN = TWRD.DOC_TYPE AND TWDT.DATA_AUTH = TWSI.DATA_AUTH\n" +
					"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWSI.WH_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWSI.DISTRICT_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = TWSI.STORAGE_ID\n" +
					"LEFT JOIN T_AGV_CONTAINER TAC ON TAC.ID = TWSI.AGV_CONTAINER_ID\n" +
					"LEFT JOIN T_CO_ITEM TCI2 ON TCI2.ID = TAC.CONTAINER_CODE_ID\n" +
					"LEFT JOIN T_WMS_RECEIVE_DETAIL TWRDL ON TWRDL.ITEM_SN = TWSI.ITEM_SN AND TWRDL.DOC_NO = TWRD.DOC_NO AND TWRDL.DATA_AUTH = TWRD.DATA_AUTH\n" +
					"LEFT JOIN T_WMS_RECEIVE_ITEM TWRI ON TWRI.ID = TWRDL.ITEM_ID\n" +
					"WHERE TWSI.ITEM_SN = ? AND TWSI.DATA_AUTH = ?\n" +
					"AND NOT EXISTS(\n" +
					"    SELECT 1 FROM T_AGV_CONTAINER TAC2 WHERE TAC2.CONTAINER_CODE_ID = TWSI.ITEM_CODE_ID\n" +
					")", new Object[] { sn, dataAuth }, ContainerSnVo.class);
			if(containerSnVo != null) {
				//一个物料在不同的线体，类型是不同的
				List<AgvLineItem> lineItemList = daoSupport.queryForBeanList("SELECT TALI.ITEM_TYPE FROM T_AGV_LINE_ITEM TALI WHERE TALI.ITEM_CODE_ID = ?", new Object[]{containerSnVo.getItemCodeId()}, AgvLineItem.class);
				if(lineItemList == null || lineItemList.isEmpty()) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "物料类型不能为空！");
					return resMap;
				}
				String itemTypes = StringUtils.join(lineItemList.stream().map(AgvLineItem::getItemType).collect(Collectors.toList()), ",");
				containerSnVo.setItemType(itemTypes);
				if(type == 0) {
					if(StrKit.isNotBlank(containerSnVo.getAgvContainerId())) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "该物料SN已绑定容器，请先进行容器解绑，或容器更换操作！");
						return resMap;
					}
				}else{
					if(StrKit.isBlank(containerSnVo.getAgvContainerId())) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "该物料SN还未绑定容器，无需" + msg + "！");
						return resMap;
					}
				}
				if(snList != null && !snList.isEmpty()) {
					//获取系统配置：是否允许容器绑定多个物料SN
					IWrapper<SysParameterIni> sysWrapper = WrapperBuilder.create(SysParameterIni.class);
					sysWrapper.eq(SysParameterIni::getVrClass, "AGV003").eq(SysParameterIni::getDataAuth, dataAuth);
					SysParameterIni sysParameterIni = daoSupport.queryForBean(sysWrapper);
					if (sysParameterIni == null) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "还未配置系统参数：是否允许容器绑定多个物料SN！");
						return resMap;
					}
					//不允许的时候需要管控
					if ("0".equals(sysParameterIni.getVrValue())) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "一个容器SN只能绑定一个物料SN！");
						return resMap;
					}
					if(containerSnVo.getItemType().contains("A") || containerSnVo.getItemType().contains("B")
						|| snList.get(0).getItemType().contains("A") || snList.get(0).getItemType().contains("B")){
						if(!containerSnVo.getItemCodeId().equals(snList.get(0).getItemCodeId())){
							resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
							resMap.put("msg", "物料类型包含AB类时，不允许不同物料放入同一个容器！");
							return resMap;
						}
					}
					if(type == 2 && !containerSnVo.getAgvContainerId().equals(snList.get(0).getAgvContainerId())) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "该物料SN与已扫描的物料SN所属容器不一致！");
						return resMap;
					}
				}
				
				//返回物料SN信息
				resMap.put("code", ResponseCode.SUCCESS.getCode());
				resMap.put("type", "0");
				resMap.put("msg", "获取物料SN数据成功");
				resMap.put("result", containerSnVo);
				return resMap;
			}
			//判断是否是容器
			AgvContainerVo agvContainerVo = daoSupport.queryForBean("SELECT TAC.ID,TAC.CONTAINER_SN,TACP.VOLUME,TCI.ITEM_NAME AS CONTAINER_NAME\r\n" +
					"FROM T_AGV_CONTAINER TAC \r\n" + 
					"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC.CONTAINER_CODE_ID\r\n" + 
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TAC.CONTAINER_CODE_ID\r\n" +
					"WHERE TAC.CONTAINER_SN = ? AND TAC.DATA_AUTH = ?", new Object[] { sn,dataAuth }, AgvContainerVo.class);
			if(agvContainerVo == null) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "SN在库中不存在！");
				return resMap;
			}
			//是容器时，SN列表不能为空
			if(snList == null || snList.isEmpty()) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "SN列表不能为空！");
				return resMap;
			}
			//解绑则判断当前容器是否是已扫描的物料SN对应的容器
			if(type == 2){
				if(!agvContainerVo.getId().equals(snList.get(0).getAgvContainerId())) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "当前容器不是已扫描的物料SN对应的容器！");
					return resMap;
				}
			}else {
				//判断容器是否已经被绑定
				IWrapper<WmsStockInfo> countWrapper = WrapperBuilder.create(WmsStockInfo.class);
				countWrapper.eq(WmsStockInfo::getAgvContainerId, agvContainerVo.getId());
				if(daoSupport.count(countWrapper) > 0) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "该容器已被绑定！");
					return resMap;
				}
				//获取系统配置：是否允许超出容器容量
				IWrapper<SysParameterIni> sysWrapper = WrapperBuilder.create(SysParameterIni.class);
				sysWrapper.eq(SysParameterIni::getVrClass, "AGV001").eq(SysParameterIni::getDataAuth, dataAuth);
				SysParameterIni sysParameterIni = daoSupport.queryForBean(sysWrapper);
				if(sysParameterIni == null) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "还未配置系统参数：是否允许超出容器容量！");
					return resMap;
				}
				//不允许的时候需要管控数量
				if("0".equals(sysParameterIni.getVrValue())) {
					BigDecimal containerNum = agvContainerVo.getVolume();
					BigDecimal totalSnNum = BigDecimal.valueOf(snList.stream().mapToDouble(m -> Convert.toDouble(m.getItemQty(), 0d)).sum());
					if(containerNum == null) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "容器容量还未配置！");
						return resMap;
					}
					if(totalSnNum.compareTo(containerNum) > 0) {
						resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						resMap.put("msg", "SN数量不允许超出容器容量！");
						return resMap;
					}
				}
			}
			
			//容器绑定、更换、解绑SN
			for(ContainerSnVo csVo : snList) {
				if(type == 2) {
					daoSupport.executeSQL("UPDATE T_WMS_STOCK_INFO SET AGV_CONTAINER_ID = null WHERE ID = ?", csVo.getId());
				}else {
					daoSupport.executeSQL("UPDATE T_WMS_STOCK_INFO SET AGV_CONTAINER_ID = ? WHERE ID = ?", agvContainerVo.getId(), csVo.getId());
				}
			}
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("type", "1");
			resMap.put("msg", msg + "成功");
			resMap.put("result", agvContainerVo);
		}catch(Exception e) {
			log.error("容器" + msg + "异常:",e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "容器" + msg + "异常");
		}
		return resMap;
	}

	/**
	 * 堆垛容器扫码
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月26日 上午9:35:26
	 */
	public Map<String, Object> stackScan(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		try {
			String dataAuth = Convert.toStr(paramMap.get("dataAuth"));
			String userId = Convert.toStr(paramMap.get("userId"));
			String deptId = Convert.toStr(paramMap.get("deptId"));
			String sn = Convert.toStr(paramMap.get("sn"));
			AgvContainerVo agvContainerInfo = JsonKit.fromJsonI18n(JsonKit.toJson(paramMap.get("agvContainerInfo")), AgvContainerVo.class);
			if(StrKit.isBlank(sn)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "SN不能为空！");
				return resMap;
			}
			//判断是容器还是库位
			String containerSql = "SELECT TAC.ID,TAC.CONTAINER_SN,TACP.VOLUME,TCI.ITEM_NAME AS CONTAINER_NAME,TCI.ITEM_CODE AS CONTAINER_CODE,\r\n" +
					"TCI.ITEM_SPEC AS CONTAINER_SPEC,TWSI.ID AS STOCK_ID,TACP.FIRST_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.THREE_STORAGE_TYPE,TACP.FOUR_STORAGE_TYPE,TACP.FIVE_STORAGE_TYPE,\r\n" +
					"TACP.SIX_STORAGE_TYPE,TACP.SEVEN_STORAGE_TYPE,TACP.EIGHT_STORAGE_TYPE,TACP.NINE_STORAGE_TYPE,\r\n" +
					"TACO.IS_SF_DELIVERY,TACO.STACKING_AREA,TACO.IN_WH_ID,TACO.SECOND_IN_WH,TACO.DELIVERY_WH_ID,TACO.STACKING_AREA_VOLUME,TAC.CONTAINER_CODE_ID\r\n" +
					"FROM T_AGV_CONTAINER TAC \r\n" +
					"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC.CONTAINER_CODE_ID\r\n" +
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TAC.CONTAINER_CODE_ID\r\n" +
					"LEFT JOIN T_WMS_STOCK_INFO TWSI ON TWSI.ITEM_SN = TAC.CONTAINER_SN AND TWSI.DATA_AUTH = TAC.DATA_AUTH\r\n" +
					"LEFT JOIN T_AGV_CONFIG TACO ON TACO.ITEM_CODE_ID = TAC.CONTAINER_CODE_ID\r\n" +
					"WHERE TAC.CONTAINER_SN = ? AND TAC.DATA_AUTH = ?";
			AgvContainerVo agvContainerVo = daoSupport.queryForBean(containerSql, new Object[] { sn,dataAuth }, AgvContainerVo.class);
			if(agvContainerVo != null) {
				if(agvContainerInfo != null) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "不能多个容器同时入库！");
					return resMap;
				}
				
				//判断是否有绑定物料
				IWrapper<WmsStockInfo> stockWrapper = WrapperBuilder.create(WmsStockInfo.class);
				stockWrapper.eq(WmsStockInfo::getAgvContainerId, agvContainerVo.getId());
				List<WmsStockInfo> stockList = daoSupport.queryForBeanList(stockWrapper);
				if(stockList != null && !stockList.isEmpty()) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "容器已有绑定物料，需先解绑并将物料移至新容器！");
					return resMap;
				}				
				resMap.put("code", ResponseCode.SUCCESS.getCode());
				resMap.put("type", "0");
				resMap.put("msg", "获取容器SN数据成功");
				resMap.put("result", agvContainerVo);
				return resMap;
			}
			//获取当前绑定的库位点信息
			ContainerStockVo containerStockVo = daoSupport.queryForBean("SELECT DISTINCT TWA.ID,TASS.STATUS,TAA.IS_AGV,TAA.IS_AGV_OPERATE,TAA.FLOOR,TAA.AREA_TYPE \r\n" +
					"FROM T_WMS_AREA TWA \r\n" + 
					"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\r\n" + 
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\r\n" + 
					"WHERE TWA.AREA_TYPE = '3' \r\n" + 
					"AND TWA.AREA_SN = ? \r\n" + 
					"AND TWA.DATA_AUTH = ?", new Object[] { sn,dataAuth }, ContainerStockVo.class);
			if(containerStockVo == null) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "SN在库中不存在！");
				return resMap;
			}
			//是库位时，SN列表不能为空
			if(agvContainerInfo == null) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "容器信息不能为空！");
				return resMap;
			}
			//校验库位是否是空闲状态
			if(StrKit.isNotBlank(containerStockVo.getStatus()) && "1".equals(containerStockVo.getStatus())) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "库位不是空闲状态！");
				return resMap;
			}
			//校验库位是否是AGV库位
			if(StrKit.isBlank(containerStockVo.getIsAgv())) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该库位还未配置AGV属性！");
				return resMap;
			}
			if("0".equals(containerStockVo.getIsAgv())) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该库位不是AGV库位！");
				return resMap;
			}
			//校验库位是否是AGV操作点
			if("0".equals(containerStockVo.getIsAgvOperate())) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该库位不是AGV操作点！");
				return resMap;
			}
			//校验判断库存是否有该容器信息，若没有则新增容器SN的库存信息，库位为输入的AGV库位，若有则修改容器库位为输入的AGV库位。
			agvContainerVo = daoSupport.queryForBean(containerSql, new Object[]{ agvContainerInfo.getContainerSn(), dataAuth }, AgvContainerVo.class);
			WmsStockInfo stockInfo = new WmsStockInfo();
			if(StrKit.isBlank(agvContainerVo.getStockId())) {
				//新增
				stockInfo.setId(IdKit.simpleUUID());
				stockInfo.setItemCodeId(agvContainerInfo.getContainerCodeId());
				stockInfo.setItemCode(agvContainerInfo.getContainerCode());
				stockInfo.setItemSn(agvContainerInfo.getContainerSn());
				stockInfo.setItemQty(BigDecimal.valueOf(1));
				stockInfo.setStorageId(containerStockVo.getId());
				stockInfo.setInstockEmp(userId);
				stockInfo.setInstockTime(DateKit.currentTime());
				stockInfo.setCreateUser(userId);
				stockInfo.setCreateTime(DateKit.currentTime());
				stockInfo.setDataAuth(dataAuth);
				stockInfo.setDeptId(deptId);
				daoSupport.insert(stockInfo);
			}else {
				//修改
				stockInfo.setId(agvContainerInfo.getStockId());
				stockInfo.setStorageId(containerStockVo.getId());
				stockInfo.setInstockEmp(userId);
				stockInfo.setInstockTime(DateKit.currentTime());
				stockInfo.setEditTime(DateKit.currentTime());
				stockInfo.setEditUser(userId);
				daoSupport.update(stockInfo);
			}
			
			//根据入库仓库，获取适合的入库库位
			Map<String,Object> rMap = getAreaId(dataAuth,0,agvContainerInfo,sn);
			if(ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(rMap.get("code"),""))) {
				return rMap;
			}
			String areaId = Convert.toStr(rMap.get("areaId"),"");
			String areaName = Convert.toStr(rMap.get("areaName"),"");
			containerStockVo.setAreaId(areaId);
			containerStockVo.setAreaName(areaName);
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("type", "1");
			resMap.put("msg", "获取库位SN数据成功");
			resMap.put("result", containerStockVo);
		}catch(Exception e) {
			log.error("堆垛容器扫码异常:",e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "堆垛容器扫码异常");
		}
		return resMap;
	}

	/**
	 * 堆垛容器入库
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月7日 下午2:54:17
	 */
	public Map<String, Object> stackIn(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		try {
			String dataAuth = Convert.toStr(paramMap.get("dataAuth"));
			String userId = Convert.toStr(paramMap.get("userId"));
			String deptId = Convert.toStr(paramMap.get("deptId"));
			//是否要先配送到堆垛区 0否 1是
			int type = StrKit.toInt(Convert.toStr(paramMap.get("type")), 0);
			AgvContainerVo agvContainerInfo = JsonKit.fromJsonI18n(JsonKit.toJson(paramMap.get("agvContainerInfo")), AgvContainerVo.class);
			if(agvContainerInfo == null) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "数据不能为空！");
				return resMap;
			}
			//绑定库位(入库点)
			String fromAreaId = agvContainerInfo.getStorageId();
			String areaId = agvContainerInfo.getAreaId();
			if(type == 1) {
				//获取堆垛库位
				Map<String,Object> rMap = getAreaId(dataAuth,1,agvContainerInfo,"");
				if(ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(rMap.get("code"),""))) {
					return rMap;
				}
				areaId = Convert.toStr(rMap.get("areaId"),"");
			}
			
			//TODO 发送任务到AGV
			Map<String,String> tMap = new HashMap<>();
			tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
			tMap.put("REQUESTID", IdKit.simpleUUID());
			tMap.put("DOC_NUM", null);
			tMap.put("TASKTYPE", type == 0 ? "0" : "1");
			tMap.put("FROM", fromAreaId);
			tMap.put("TO", areaId);
			tMap.put("ITEM_SN", agvContainerInfo.getContainerSn());
			tMap.put("TYPE", "AGV堆垛容器入库");
			tMap.put("PRIORITY", "127");
			tMap.put("GROUPID", "GROUPID");
			tMap.put("DIRECTION", "In");
			
			//记录接口调用日志
			AgvHttpLog agvHttpLog = new AgvHttpLog();
			agvHttpLog.setId(IdKit.simpleUUID());
			agvHttpLog.setMethod("");
			agvHttpLog.setReqdata(JsonKit.toJson(tMap));
			agvHttpLog.setRes("");
			agvHttpLog.setType("AGV堆垛容器入库");
			agvHttpLog.setUrl("");
			agvHttpLog.setCreateUser(userId);
			agvHttpLog.setCreateTime(DateKit.currentTime());
			agvHttpLog.setDataAuth(dataAuth);
			agvHttpLog.setDeptId(deptId);
			daoSupport.insert(agvHttpLog);
			
			//新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
			AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
			agvStorageStatus.setId(IdKit.simpleUUID());
			agvStorageStatus.setItemSn(agvContainerInfo.getContainerSn());
			agvStorageStatus.setStatus("1");
			agvStorageStatus.setStorageId(fromAreaId);
			agvStorageStatus.setCreateUser(userId);
			agvStorageStatus.setCreateTime(DateKit.currentTime());
			agvStorageStatus.setDataAuth(dataAuth);
			agvStorageStatus.setDeptId(deptId);
			daoSupport.insert(agvStorageStatus);
			agvStorageStatus = new AgvStorageStatus();
			agvStorageStatus.setId(IdKit.simpleUUID());
			agvStorageStatus.setItemSn(agvContainerInfo.getContainerSn());
			agvStorageStatus.setStatus("1");
			agvStorageStatus.setStorageId(areaId);
			agvStorageStatus.setCreateUser(userId);
			agvStorageStatus.setCreateTime(DateKit.currentTime());
			agvStorageStatus.setDataAuth(dataAuth);
			agvStorageStatus.setDeptId(deptId);
			daoSupport.insert(agvStorageStatus);
			
			//新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
			AgvAllocationLog agvAllocationLog = new AgvAllocationLog();
			agvAllocationLog.setId(IdKit.simpleUUID());
			agvAllocationLog.setAllocationType(type == 0 ? "0" : "1");
			agvAllocationLog.setItemQty(BigDecimal.valueOf(1));
			agvAllocationLog.setItemSn(agvContainerInfo.getContainerSn());
			agvAllocationLog.setOperationTime(DateKit.currentTime());
			agvAllocationLog.setOperator(userId);
			agvAllocationLog.setStorageId(areaId);
			agvAllocationLog.setCreateUser(userId);
			agvAllocationLog.setCreateTime(DateKit.currentTime());
			agvAllocationLog.setDataAuth(dataAuth);
			agvAllocationLog.setDeptId(deptId);
			daoSupport.insert(agvAllocationLog);
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("msg", "堆垛容器入库成功");
		}catch(Exception e) {
			log.error("堆垛容器扫码堆垛容器扫码异常:",e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "堆垛容器扫码异常");
		}
		return resMap;
	}
	
	/**
	 * 获取容器入库库位
	 * @param dataAuth
	 * @param type 是否要先配送到堆垛区 0否 1是
	 * @param agvContainerInfo
	 * @param sn 
	 * @return
	 * @author mkc
	 * @since 2023年6月12日 下午8:29:05
	 */
	public Map<String,Object> getAreaId(String dataAuth, int type, AgvContainerVo agvContainerInfo, String sn){
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> paramMap = new HashMap<>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		try {
			String areaId = "";
			String secondInWh = "";
			String areaName = "";
			if(type == 0) {
				areaId = agvContainerInfo.getInWhId();
				secondInWh = agvContainerInfo.getSecondInWh();
			}else {
				areaId = agvContainerInfo.getStackingArea();
			}
			if(StrKit.isBlank(areaId)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", type == 0 ? "该容器还未配置入库仓库！" : "该容器还未配置待转区（堆垛区）！");
				return resMap;
			}
			paramMap.put("areaId", areaId);
			paramMap.put("dataAuth", dataAuth);

			//根据待转区/入库区，获取适合的入库库位
			String sql = "SELECT TWA.ID,TWA.AREA_NAME,TAA.FLOOR\n" +
					"FROM T_WMS_AREA TWA\n" +
					"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA.SUPERIOR_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = TWA2.SUPERIOR_ID\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
					"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n" +
					"WHERE TWA.AREA_TYPE = '3'\n" +
					"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
					"AND TWA.DATA_AUTH = :dataAuth\n";
			//判断areaId的类型(ORACLE和PG的递归不一样，所以使用表关联模式)
			IWrapper<WmsArea> areaWapper = WrapperBuilder.create(WmsArea.class);
			areaWapper.eq(WmsArea::getId, areaId);
			WmsArea areaInfo = daoSupport.queryForBean(areaWapper);
			if("1".equals(areaInfo.getAreaType())){
				sql += "AND TWA3.ID = :areaId\r\n";
			}else if ("2".equals(areaInfo.getAreaType())) {
				sql += "AND TWA2.ID = :areaId\r\n";
			}else{
				sql += "AND TWA.ID = :areaId\r\n";
			}
			//入库时不用限制类型
			int areaCount = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + sql + ") T ", paramMap, Integer.class);
			if (areaCount == 0 && StrKit.isNotBlank(secondInWh)) {
				paramMap.put("areaId", secondInWh);
				areaCount = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + sql + ") T ", paramMap, Integer.class);
				if (areaCount == 0){
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "该容器没有剩余对应库位！");
					return resMap;
				}
			}
			sql += "AND TAA.AREA_TYPE = :storageType\r\n";
			Set<String> storageTypeSet = new LinkedHashSet<>();
			String firstStorageType = agvContainerInfo.getFirstStorageType();
			String secondStorageType = agvContainerInfo.getSecondStorageType();
			String threeStorageType = agvContainerInfo.getThreeStorageType();
			String fourStorageType = agvContainerInfo.getFourStorageType();
			String fiveStorageType = agvContainerInfo.getFiveStorageType();
			String sixStorageType = agvContainerInfo.getSixStorageType();
			String sevenStorageType = agvContainerInfo.getSevenStorageType();
			String eightStorageType = agvContainerInfo.getEightStorageType();
			String nineStorageType = agvContainerInfo.getNineStorageType();
			storageTypeSet.add(firstStorageType);
			storageTypeSet.add(secondStorageType);
			storageTypeSet.add(threeStorageType);
			storageTypeSet.add(fourStorageType);
			storageTypeSet.add(fiveStorageType);
			storageTypeSet.add(sixStorageType);
			storageTypeSet.add(sevenStorageType);
			storageTypeSet.add(eightStorageType);
			storageTypeSet.add(nineStorageType);

			String isSfDelivery = agvContainerInfo.getIsSfDelivery();
			String floor = agvContainerInfo.getFloor();
			String storageId = agvContainerInfo.getStorageId();
			if(StrKit.isNotBlank(sn)) {
				sql += " AND TWA.AREA_SN != :sn ";
			}
			if(StrKit.isNotBlank(storageId)) {
				sql += " AND TWA.ID != :storageId ";
			}
			if(StrKit.isBlank(firstStorageType)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该容器未配置容器与库位类型优先级配置！");
				return resMap;
			}

			paramMap.put("sn", sn);
			paramMap.put("storageId", storageId);
			//获取优先级库位类型的库位
			for (String storageType : storageTypeSet) {
				paramMap.put("storageType", storageType);
				areaCount = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + sql + ") T ", paramMap, Integer.class);
				if (areaCount > 0) {
					break;
				}
			}
			if (areaCount == 0) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该容器没有剩余对应库位！");
				return resMap;
			}

			//同楼层配送优先
			String floorSql = "";
			if ("Y".equals(isSfDelivery) && StrKit.isNotBlank(floor)) {
				floorSql = " AND TAA.FLOOR = :floor ";
				areaCount = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + sql + floorSql + ") T ", paramMap, Integer.class);
				if (areaCount == 0) {
					floorSql = "";
				}
			}
			//获取最终库入库的库位
			List<WmsAreaAgvVo> areaPriorityList = daoSupport.queryForBeanList(sql + floorSql, paramMap, WmsAreaAgvVo.class);
			areaId = areaPriorityList.get(0).getId();
			areaName = areaPriorityList.get(0).getAreaName();
			//待转区需要判断库容
			if(type == 1) {
				if(agvContainerInfo.getStackingAreaVolume() == null) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "待转区（堆垛区）的库容还未配置！");
					return resMap;
				}
				//判断堆垛数量是否到达容量
				BigDecimal sumItemQty = BigDecimal.valueOf(daoSupport.queryForInt("SELECT SUM(ITEM_QTY) AS SUM_ITEM_QTY FROM T_WMS_STOCK_INFO WHERE STORAGE_ID = ?", areaId));
				if(sumItemQty.compareTo(BigDecimal.valueOf(0)) > 0 && sumItemQty.compareTo(agvContainerInfo.getStackingAreaVolume()) == 0) {
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					resMap.put("msg", "待转区（堆垛区）的容器数量已到达库存容量，不允许配送！");
					return resMap;
				}
			}
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("msg", "获取容器配送库位成功");
			resMap.put("areaId", areaId);
			resMap.put("areaName", areaName);
		}catch(Exception e) {
			log.error("获取容器配送库位异常：",e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "获取容器配送库位异常:" + e.getMessage());
		}
		return resMap;
	} 
	
	/**
	 * 获取容器信息
	 * @param itemSn 容器SN
	 * @param dataAuth
	 * @return
	 * @author mkc
	 * @since 2023年6月12日 上午10:29:09
	 */
	public AgvContainerVo getAgvContainerVo(String itemSn,String dataAuth) {
		AgvContainerVo agvContainerVo = ServiceFacade.getDaoSupport().queryForBean("SELECT TAC.ID,TAC.CONTAINER_SN,TACP.VOLUME,TCI.ITEM_NAME AS CONTAINER_NAME,TCI.ITEM_CODE AS CONTAINER_CODE,\r\n" +
				"TCI.ITEM_SPEC AS CONTAINER_SPEC,TWSI.ID AS STOCK_ID,TACP.FIRST_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.THREE_STORAGE_TYPE,TACP.FOUR_STORAGE_TYPE,TACP.FIVE_STORAGE_TYPE,\r\n" + 
				"TACP.SIX_STORAGE_TYPE,TACP.SEVEN_STORAGE_TYPE,TACP.EIGHT_STORAGE_TYPE,TACP.NINE_STORAGE_TYPE,\r\n" +
				"TACO.IS_SF_DELIVERY,TACO.STACKING_AREA,TACO.IN_WH_ID,TACO.DELIVERY_WH_ID\r\n" + 
				"FROM T_AGV_CONTAINER TAC \r\n" + 
				"LEFT JOIN T_AGV_CONTAINER_PRIORITY TACP ON TACP.CONTAINER_CODE_ID = TAC.CONTAINER_CODE_ID\r\n" + 
				"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TAC.CONTAINER_CODE_ID\r\n" +
				"LEFT JOIN T_WMS_STOCK_INFO TWSI ON TWSI.ITEM_SN = TAC.CONTAINER_SN AND TWSI.DATA_AUTH = TAC.DATA_AUTH\r\n" + 
				"LEFT JOIN T_AGV_CONFIG TACO ON TACO.ITEM_CODE_ID = TAC.CONTAINER_CODE_ID\r\n" + 
				"WHERE TAC.CONTAINER_SN = ? AND TAC.DATA_AUTH = ?", new Object[] { itemSn,dataAuth }, AgvContainerVo.class);
		return agvContainerVo;
	}

	/**
	 * 容器入库前的操作
	 * @param agvContainerId 容器ID
	 * @param fromAreaId 绑定库位ID
	 * @param areaId 入库库位ID
	 * @param itemSn 容器SN
	 * @param dataAuth
	 * @author mkc
	 * @since 2023年6月12日 下午8:32:46
	 */
	public void containerPreOpt(AgvContainerVo agvContainerInfo, String fromAreaId, String areaId, String itemSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		//在容器入库时，系统自动对物料与容器进行解绑
		daoSupport.executeSQL("UPDATE T_WMS_STOCK_INFO SET AGV_CONTAINER_ID = null WHERE AGV_CONTAINER_ID = ?", agvContainerInfo.getId());

		//TODO 自动调度和自动补料(AGV回调的时候)不知道组织机构，先用默认机构数据
		String deptId = "5f374e50f4b14de2b43227335901bbf2";
		String userId = "1";
		//校验判断库存是否有该容器信息，若没有则新增容器SN的库存信息，库位为输入的AGV库位，若有则修改容器库位为输入的AGV库位。
		int count = daoSupport.queryForInt("SELECT COUNT(1) FROM T_WMS_STOCK_INFO TWSI WHERE TWSI.ITEM_SN = ? AND TWSI.DATA_AUTH = ?", itemSn, dataAuth);
		WmsStockInfo stockInfo = new WmsStockInfo();
		if (count == 0) {
			stockInfo.setId(IdKit.simpleUUID());
			stockInfo.setItemCodeId(agvContainerInfo.getContainerCodeId());
			stockInfo.setItemCode(agvContainerInfo.getContainerCode());
			stockInfo.setItemSn(agvContainerInfo.getContainerSn());
			stockInfo.setItemQty(BigDecimal.valueOf(1));
			stockInfo.setStorageId(areaId);
			stockInfo.setInstockEmp(userId);
			stockInfo.setInstockTime(DateKit.currentTime());
			stockInfo.setCreateUser(userId);
			stockInfo.setCreateTime(DateKit.currentTime());
			stockInfo.setDataAuth(dataAuth);
			stockInfo.setDeptId(deptId);
			daoSupport.insert(stockInfo);
		}else{
			daoSupport.executeSQL("UPDATE T_WMS_STOCK_INFO SET STORAGE_ID = ?,INSTOCK_TIME = SYSDATE,INSTOCK_EMP = ? WHERE ITEM_SN = ? AND DATA_AUTH = ?", areaId, userId, itemSn, dataAuth);
		}
		//修改容器SN的库位修改为分配库位
		//TODO 堆垛容器入库没有单据号，无法确定唯一，是不是要加一个dataAuth
		//daoSupport.executeSQL("UPDATE T_WMS_STOCK_INFO SET STORAGE_ID = ?,INSTOCK_TIME = SYSDATE,INSTOCK_EMP = null WHERE ITEM_SN = ? AND DATA_AUTH = ?", areaId, itemSn, dataAuth);
		//删除表T_AGV_STORAGE_STATUS的库位信息
		daoSupport.executeSQL("DELETE FROM T_AGV_STORAGE_STATUS WHERE STORAGE_ID IN (?,?) ", fromAreaId, areaId);
	}
	
	/**
	 * AGV任务完成回调-容器不放入堆垛区
	 * @param paramMap
	 * @author mkc
	 * @since 2023年6月12日 上午10:13:02
	 */
	public Map<String, String> containerIn(Map<String, Object> paramMap) {
		Map<String, String> resMap = new HashMap<>();
		try {
			String fromAreaId = Convert.toStr(paramMap.get("FROM"),"");
			String areaId = Convert.toStr(paramMap.get("TO"),"");
			String itemSn = Convert.toStr(paramMap.get("ITEM_SN"),"");
			String dataAuth = Convert.toStr(paramMap.get("DATA_AUTH"),"");
			//获取容器信息
			AgvContainerVo agvContainerVo = getAgvContainerVo(itemSn,dataAuth);
			//处理数据
			containerPreOpt(agvContainerVo, fromAreaId, areaId,itemSn,dataAuth);
			//备库位物料移至主库位
			backToMain(fromAreaId);
			resMap.put("RESULT", "OK");
			resMap.put("MSG", "AGV任务完成回调-容器不放入堆垛区调用成功！");
		}catch(Exception e) {
			log.error("AGV任务完成回调-容器不放入堆垛区调用异常:",e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "AGV任务完成回调-容器不放入堆垛区调用异常！" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * AGV任务完成回调-容器放入堆垛区
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月12日 上午10:26:46
	 */
	public Map<String, String> containerInStacking(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> resMap = new HashMap<>();
		try {
			String fromAreaId = Convert.toStr(paramMap.get("FROM"),"");
			String areaId = Convert.toStr(paramMap.get("TO"),"");
			String itemSn = Convert.toStr(paramMap.get("ITEM_SN"),"");
			String dataAuth = Convert.toStr(paramMap.get("DATA_AUTH"),"");
			//获取容器信息
			AgvContainerVo agvContainerVo = getAgvContainerVo(itemSn,dataAuth);
			//处理数据
			containerPreOpt(agvContainerVo,fromAreaId,areaId,itemSn,dataAuth);
			//备库位物料移至主库位
			backToMain(fromAreaId);
			//如果堆垛区的容器已达到库存容量，则自动生成堆垛容器入库任务
			//获取堆垛区的库容
			Map<String,Object> areaMap = daoSupport.queryForMap("SELECT TAC.STACKING_AREA_VOLUME,TWA.STORAGE_CAPACITY \r\n" + 
					"FROM T_AGV_CONFIG TAC\r\n" + 
					"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TAC.STACKING_AREA\r\n" + 
					"LEFT JOIN T_AGV_CONTAINER TAC2 ON TAC2.CONTAINER_CODE_ID = TAC.ITEM_CODE_ID\r\n" + 
					"WHERE TAC2.CONTAINER_SN = ? AND TAC.DATA_AUTH = ?", itemSn, dataAuth);
			if(areaMap == null || Convert.toBigDecimal(areaMap.get("STACKING_AREA_VOLUME"), BigDecimal.ZERO).compareTo(BigDecimal.ZERO) <= 0) {
				resMap.put("RESULT", "NG");
				resMap.put("MSG", "待转区（堆垛区）还未配置库存容量！");
				return resMap;
			}
			//判断堆垛数量是否到达容量，可能会把堆垛区的所有容器SN都送给AGV，所以直接使用List<Map<String,Object>>接收
			List<Map<String,Object>> containerStockList = daoSupport.queryForMapList("SELECT ITEM_SN,ITEM_QTY FROM T_WMS_STOCK_INFO WHERE STORAGE_ID = ? ORDER BY INSTOCK_TIME", areaId);
			containerStockList = MapKeyToUpperCase.upperCaseMapList(containerStockList);
			BigDecimal sumItemQty = BigDecimal.ZERO;
			if(!containerStockList.isEmpty()) {
				sumItemQty = BigDecimal.valueOf(containerStockList.stream().mapToDouble(m -> Convert.toDouble(Convert.toStr(m.get("ITEM_QTY")), 0d)).sum());
			}
			if(sumItemQty.compareTo(Convert.toBigDecimal(areaMap.get("STACKING_AREA_VOLUME"), BigDecimal.ZERO)) == 0) {
				//TODO 堆垛容器自动配送时，是同时配送多个容器吗
				Map<String,Object> rMap = getAreaId(dataAuth,0,agvContainerVo,itemSn);
				if(ResponseCode.SERVER_ERROR.getCode().equals(Convert.toStr(rMap.get("code"),""))) {
					resMap.put("RESULT", "NG");
					resMap.put("MSG", Convert.toStr(rMap.get("MSG"),""));
					return resMap;
				}
				String fromAreaIdNew = areaId;
				String areaIdNew = Convert.toStr(rMap.get("areaId"),"");

				//获取当前堆垛区所有容器SN
				/*List<Map<String,Object>> containerSnList = daoSupport.queryForMapList("SELECT ITEM_SN FROM T_WMS_STOCK_INFO WHERE STORAGE_ID = ?", areaId);
				for(Map<String,Object> containerSnMap : containerSnList){

				}*/

				//TODO 发送任务到AGV
				Map<String,String> tMap = new HashMap<>();
				tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
				tMap.put("REQUESTID", IdKit.simpleUUID());
				tMap.put("DOC_NUM", null);
				tMap.put("TASKTYPE", "2");
				tMap.put("FROM", fromAreaIdNew);
				tMap.put("TO", areaIdNew);
				tMap.put("ITEM_SN", itemSn);
				tMap.put("TYPE", "AGV堆垛区的容器入库");
				tMap.put("PRIORITY", "127");
				tMap.put("GROUPID", "GROUPID");
				tMap.put("DIRECTION", "In");
				
				//记录接口调用日志
				AgvHttpLog agvHttpLog = new AgvHttpLog();
				agvHttpLog.setId(IdKit.simpleUUID());
				agvHttpLog.setCreateTime(DateKit.currentTime());
				agvHttpLog.setDataAuth(dataAuth);
				agvHttpLog.setMethod("");
				agvHttpLog.setReqdata(JsonKit.toJson(tMap));
				agvHttpLog.setRes("");
				agvHttpLog.setType("AGV堆垛区的容器入库");
				agvHttpLog.setUrl("");
				daoSupport.insert(agvHttpLog);
				
				//TODO 新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
				AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
				agvStorageStatus.setId(IdKit.simpleUUID());
				agvStorageStatus.setItemSn(itemSn);
				agvStorageStatus.setStatus("1");
				agvStorageStatus.setStorageId(fromAreaIdNew);
				agvStorageStatus.setCreateTime(DateKit.currentTime());
				agvStorageStatus.setDataAuth(dataAuth);
				daoSupport.insert(agvStorageStatus);
				agvStorageStatus = new AgvStorageStatus();
				agvStorageStatus.setId(IdKit.simpleUUID());
				agvStorageStatus.setItemSn(itemSn);
				agvStorageStatus.setStatus("1");
				agvStorageStatus.setStorageId(areaIdNew);
				agvStorageStatus.setCreateTime(DateKit.currentTime());
				agvStorageStatus.setDataAuth(dataAuth);
				daoSupport.insert(agvStorageStatus);
			}	
			resMap.put("RESULT", "OK");
			resMap.put("MSG", "AGV任务完成回调-容器放入堆垛区调用成功");
		}catch(Exception e) {
			log.error("AGV容器配送完成回调异常:",e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "AGV任务完成回调-容器放入堆垛区调用异常：" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * AGV任务完成回调-容器从堆垛区入库
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月12日 上午10:57:03
	 */
	public Map<String, String> containerStackingIn(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> resMap = new HashMap<>();
		try {
			String fromAreaId = Convert.toStr(paramMap.get("FROM"),"");
			String areaId = Convert.toStr(paramMap.get("TO"),"");
			String itemSn = Convert.toStr(paramMap.get("ITEM_SN"),"");
			String dataAuth = Convert.toStr(paramMap.get("DATA_AUTH"),"");
			//获取容器信息
			AgvContainerVo agvContainerVo = getAgvContainerVo(itemSn,dataAuth);
			//处理数据
			containerPreOpt(agvContainerVo,fromAreaId,areaId,itemSn,dataAuth);
			
			//TODO 发送任务到AGV 堆垛区多个容器怎么入库
			Map<String,String> tMap = new HashMap<>();
			tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
			tMap.put("REQUESTID", IdKit.simpleUUID());
			tMap.put("DOC_NUM", null);
			tMap.put("TASKTYPE", "2");
			tMap.put("FROM", fromAreaId);
			tMap.put("TO", areaId);
			tMap.put("ITEM_SN", itemSn);
			tMap.put("TYPE", "容器从堆垛区入库");
			tMap.put("PRIORITY", "127");
			tMap.put("GROUPID", "GROUPID");
			tMap.put("DIRECTION", "In");
			
			//记录接口调用日志
			AgvHttpLog agvHttpLog = new AgvHttpLog();
			agvHttpLog.setId(IdKit.simpleUUID());
			agvHttpLog.setCreateTime(DateKit.currentTime());
			agvHttpLog.setDataAuth(dataAuth);
			agvHttpLog.setMethod("");
			agvHttpLog.setReqdata(JsonKit.toJson(tMap));
			agvHttpLog.setRes("");
			agvHttpLog.setType("容器从堆垛区入库");
			agvHttpLog.setUrl("");
			daoSupport.insert(agvHttpLog);
			
			//TODO 新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
			AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
			agvStorageStatus.setId(IdKit.simpleUUID());
			agvStorageStatus.setItemSn(itemSn);
			agvStorageStatus.setStatus("1");
			agvStorageStatus.setStorageId(fromAreaId);
			agvStorageStatus.setCreateTime(DateKit.currentTime());
			agvStorageStatus.setDataAuth(dataAuth);
			daoSupport.insert(agvStorageStatus);
			agvStorageStatus = new AgvStorageStatus();
			agvStorageStatus.setId(IdKit.simpleUUID());
			agvStorageStatus.setItemSn(itemSn);
			agvStorageStatus.setStatus("1");
			agvStorageStatus.setStorageId(areaId);
			agvStorageStatus.setCreateTime(DateKit.currentTime());
			agvStorageStatus.setDataAuth(dataAuth);
			daoSupport.insert(agvStorageStatus);
			
			resMap.put("RESULT", "OK");
			resMap.put("MSG", "AGV任务完成回调-容器从堆垛区入库调用成功！");
		}catch(Exception e) {
			log.error("AGV任务完成回调-容器从堆垛区入库调用异常:",e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "AGV任务完成回调-容器从堆垛区入库调用异常:" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * AGV任务完成回调-容器调拨任务完成回调
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月12日 上午10:56:43
	 */
	public Map<String, String> containerTransfer(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> resMap = new HashMap<>();
		try {
			String fromAreaId = Convert.toStr(paramMap.get("FROM"),"");
			String areaId = Convert.toStr(paramMap.get("TO"),"");
			String itemSn = Convert.toStr(paramMap.get("ITEM_SN"),"");
			String dataAuth = Convert.toStr(paramMap.get("DATA_AUTH"),"");
			//获取容器信息
			AgvContainerVo agvContainerVo = getAgvContainerVo(itemSn,dataAuth);
			//处理数据
			containerPreOpt(agvContainerVo,fromAreaId,areaId,itemSn,dataAuth);
			
			//TODO 直接修改容器对应库位 会有多容器情况吗？
			daoSupport.executeSQL("UPDATE T_WMS_STOCK_INFO SET STORAGE_ID = ? WHERE STORAGE_ID = ?", areaId, fromAreaId);
			//自动补充容器（直接调用初始化的方法好像就行）
			Map<String, Object> pMap = new HashMap<>();
			pMap.put("type", "1");
			pMap.put("status", "0");
			pMap.put("type2", "1");
			pMap.put("areaIdSel", fromAreaId);
			pMap.put("areaNameSel", "");
			pMap.put("isManualFill", "1");
			InitAreaService initAreaService = new InitAreaService();
			List<Map<String, Object>> areaList = initAreaService.getAreaList(pMap);
			if (areaList != null && !areaList.isEmpty()) {
				pMap.put("tableList", JsonKit.toJsonI18n(areaList));
				initAreaService.init(pMap);
			}
			resMap.put("RESULT", "OK");
			resMap.put("MSG", "AGV任务完成回调-容器调拨任务完成回调调用成功！");
		}catch(Exception e) {
			log.error("AGV容器配送完成回调异常:",e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "AGV任务完成回调-容器调拨任务完成回调调用异常：" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * AGV任务完成回调-备库位物料移至主库位
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月14日 下午2:53:28
	 */
	public Map<String, String> containerBackToMain(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> resMap = new HashMap<>();
		try {
			String fromAreaId = Convert.toStr(paramMap.get("FROM"), "");
			String areaId = Convert.toStr(paramMap.get("TO"), "");
			String itemSn = Convert.toStr(paramMap.get("ITEM_SN"), "");
			String dataAuth = Convert.toStr(paramMap.get("DATA_AUTH"), "");
			//获取容器信息
			AgvContainerVo agvContainerVo = getAgvContainerVo(itemSn, dataAuth);
			//处理数据
			containerPreOpt(agvContainerVo, fromAreaId, areaId, itemSn, dataAuth);

			//TODO 直接修改容器对应库位 会有多容器情况吗？
			daoSupport.executeSQL("UPDATE T_WMS_STOCK_INFO SET STORAGE_ID = ? WHERE STORAGE_ID = ?", areaId, fromAreaId);
			//自动补充容器（直接调用初始化的方法好像就行）
			Map<String, Object> pMap = new HashMap<>();
			pMap.put("type", "1");
			pMap.put("status", "0");
			pMap.put("type2", "1");
			pMap.put("areaIdSel", fromAreaId);
			pMap.put("areaNameSel", "");
			pMap.put("isManualFill", "1");
			InitAreaService initAreaService = new InitAreaService();
			List<Map<String, Object>> areaList = initAreaService.getAreaList(pMap);
			if (areaList != null && !areaList.isEmpty()) {
				pMap.put("tableList", JsonKit.toJsonI18n(areaList));
				initAreaService.init(pMap);
			}
			resMap.put("RESULT", "OK");
			resMap.put("MSG", "AGV任务完成回调-备库位物料移至主库位成功！");
		}catch(Exception e) {
			log.error("AGV任务完成回调-备库位物料移至主库位异常:",e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "AGV任务完成回调-备库位物料移至主库位异常！" + e.getMessage());
		}
		return resMap;
		
	}

	/**
	 * 备库位物料移至主库位
	 * @param paramMap
	 * @return
	 */
	public Map<String, String> backToMain(String fromAreaId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> resMap = new HashMap<>();
		try {
			Map<String, Object> storageMap = daoSupport.queryForMap("SELECT TALS.AREA_TYPE,TALS.WORKSTATION_ID,TALS.IS_CONTAINER,TALS.VOLUME,TALS.RESERVE_STORAGE_ID \n" +
					"FROM T_WMS_AREA TWA\n" +
					"LEFT JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWA.ID\n" +
					"WHERE TWA.ID = ?\n", fromAreaId);
			String areaType = Convert.toStr(storageMap.get("AREA_TYPE"));
			String workstationId = Convert.toStr(storageMap.get("WORKSTATION_ID"));
			String isContainer = Convert.toStr(storageMap.get("IS_CONTAINER"), "");
			BigDecimal volume = Convert.toBigDecimal(storageMap.get("VOLUME"), BigDecimal.ONE);
			String reserveStorageId = "";
			//B类库位对应的工作中心是多个主库位和多个备库位
			if ("B".equals(areaType) && volume.compareTo(BigDecimal.ONE) == 0) {
				//根据工作中心获取所有配置的备库位上物料
				List<Map<String, Object>> itemList = daoSupport.queryForMapList("SELECT DISTINCT TALS.RESERVE_STORAGE_ID,TWSI.ITEM_CODE_ID\n" +
						"FROM T_AGV_LINE_STORAGE TALS \n" +
						"LEFT JOIN T_WMS_STOCK_INFO TWSI ON TWSI.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" +
						"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" +
						"WHERE TALS.WORKSTATION_ID = ?\n" +
						"AND TALS.IS_CONTAINER = ?\n" +
						"AND TWSI.ITEM_QTY > 0\n" +
						"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0')", workstationId, isContainer);
				//只有备库位上有物料才需要移动到主库位
				if (itemList != null && !itemList.isEmpty()) {
					if ("0".equals(isContainer)) {
						//物料
						//根据工单排序，获取需要配送的BOM物料
						List<Map<String, Object>> bomItemList = daoSupport.queryForMapList("SELECT TVPS.ITEM_ID,TVPS.ITEM_CODE,TPPB.PROJECT_NO\n" +
								"FROM T_CO_AREA TCA\n" +
								"LEFT JOIN T_VPS_PRODUCT_SCHEDULE TVPS ON TVPS.AREA_ID = TCA.ID\n" +
								"LEFT JOIN T_PM_PROJECT_BASE TPPB ON TVPS.PROJECT_NO = TPPB.PROJECT_NO AND TVPS.DATA_AUTH = TPPB.DATA_AUTH\n" +
								"WHERE (TPPB.OUTPUT_QTY IS NULL OR TPPB.PLAN_QTY > TPPB.OUTPUT_QTY)\n" +
								"AND TCA.ID = ?\n" +
								"ORDER BY TVPS.SEQ", workstationId);
						if (bomItemList != null && !bomItemList.isEmpty()) {
							//双重循环，过滤出最优先的物料
							for (Map<String, Object> bomItemMap : bomItemList) {
								for (Map<String, Object> itemMap : itemList) {
									String itemCodeId = Convert.toStr(itemMap.get("ITEM_CODE_ID"), "");
									String bomItemId = Convert.toStr(bomItemMap.get("ITEM_ID"), "");
									if (itemCodeId.equals(bomItemId)) {
										reserveStorageId = bomItemId;
										break;
									}
								}
								if (StrKit.isNotBlank(reserveStorageId)) {
									break;
								}
							}
						}
					} else {
						//容器
						//根据工单排序，获取需要配送的容器
						List<Map<String, Object>> containerList = daoSupport.queryForMapList("SELECT TVPS.ID AS PRODUCT_SCHEDULE_ID,TPPB.ID AS PROJECT_ID,TPPB.PROJECT_NO,TPPB.PLAN_QTY,TPPB.OUTPUT_QTY,TCTR.START_GROUP_ID,TAC.GROUP_CONTAINER,TAC.CONTAINER_CODE_ID\n" +
								"FROM T_CO_AREA TCA\n" +
								"LEFT JOIN T_VPS_PRODUCT_SCHEDULE TVPS ON TVPS.AREA_ID = TCA.ID\n" +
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
								"AND TCA.ID = ?\n" +
								"ORDER BY TVPS.SEQ", workstationId);
						if (containerList != null && !containerList.isEmpty()) {
							//双重循环，过滤出最优先的物料
							for (Map<String, Object> containerMap : containerList) {
								String containerCodeId = "";
								String startGroupId = Convert.toStr(containerMap.get("START_GROUP_ID"), "");
								if (StrKit.isNotBlank(startGroupId)) {
									//首工序
									containerCodeId = Convert.toStr(containerMap.get("GROUP_CONTAINER"), "");
								} else {
									//不是首工序
									containerCodeId = Convert.toStr(containerMap.get("CONTAINER_CODE_ID"), "");
								}
								for (Map<String, Object> itemMap : itemList) {
									String itemCodeId = Convert.toStr(itemMap.get("ITEM_CODE_ID"), "");
									if (itemCodeId.equals(containerCodeId)) {
										reserveStorageId = containerCodeId;
										break;
									}
								}
								if (StrKit.isNotBlank(reserveStorageId)) {
									break;
								}
							}
						}
					}
				}
			} else {
				reserveStorageId = Convert.toStr(storageMap.get("RESERVE_STORAGE_ID"), "");
				//判断备库位有无物料，且是否空闲
				List<Map<String, Object>> itemList = daoSupport.queryForMapList("SELECT DISTINCT TALS.RESERVE_STORAGE_ID,TWSI.ITEM_CODE_ID\n" +
						"FROM T_AGV_LINE_STORAGE TALS \n" +
						"LEFT JOIN T_WMS_STOCK_INFO TWSI ON TWSI.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" +
						"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TALS.RESERVE_STORAGE_ID\n" +
						"WHERE TALS.RESERVE_STORAGE_ID = ?\n" +
						"AND TWSI.ITEM_QTY > 0\n" +
						"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0')", reserveStorageId);
				if (itemList == null || itemList.isEmpty()) {
					reserveStorageId = "";
				}
			}
			if (StrKit.isNotBlank(reserveStorageId)) {
				//TODO 自动调度不知道组织机构，先用默认机构数据
				String dataAuth = "FA174AFF136D496A87B65443D22357E3";
				String deptId = "5f374e50f4b14de2b43227335901bbf2";
				String userId = "1";
				//TODO 发送任务到AGV
				Map<String, String> tMap = new HashMap<>();
				tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
				tMap.put("REQUESTID", IdKit.simpleUUID());
				tMap.put("DOC_NUM", null);
				tMap.put("TASKTYPE", "4");
				tMap.put("FROM", reserveStorageId);
				tMap.put("TO", fromAreaId);
				tMap.put("ITEM_SN", "");
				tMap.put("TYPE", "AGV备库位物料移至主库位");
				tMap.put("PRIORITY", "127");
				tMap.put("GROUPID", "GROUPID");
				tMap.put("DIRECTION", "In");

				//记录接口调用日志
				AgvHttpLog agvHttpLog = new AgvHttpLog();
				agvHttpLog.setId(IdKit.simpleUUID());
				agvHttpLog.setMethod("");
				agvHttpLog.setReqdata(JsonKit.toJson(tMap));
				agvHttpLog.setRes("");
				agvHttpLog.setType("AGV备库位物料移至主库位");
				agvHttpLog.setUrl("");
				agvHttpLog.setCreateUser(userId);
				agvHttpLog.setCreateTime(DateKit.currentTime());
				agvHttpLog.setDataAuth(dataAuth);
				agvHttpLog.setDeptId(deptId);
				daoSupport.insert(agvHttpLog);

				//新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
				AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
				agvStorageStatus.setId(IdKit.simpleUUID());
				agvStorageStatus.setItemSn("");
				agvStorageStatus.setStatus("1");
				agvStorageStatus.setStorageId(reserveStorageId);
				agvStorageStatus.setCreateUser(userId);
				agvStorageStatus.setCreateTime(DateKit.currentTime());
				agvStorageStatus.setDataAuth(dataAuth);
				agvStorageStatus.setDeptId(deptId);
				daoSupport.insert(agvStorageStatus);
				agvStorageStatus = new AgvStorageStatus();
				agvStorageStatus.setId(IdKit.simpleUUID());
				agvStorageStatus.setItemSn("");
				agvStorageStatus.setStatus("1");
				agvStorageStatus.setStorageId(fromAreaId);
				agvStorageStatus.setCreateUser(userId);
				agvStorageStatus.setCreateTime(DateKit.currentTime());
				agvStorageStatus.setDataAuth(dataAuth);
				agvStorageStatus.setDeptId(deptId);
				daoSupport.insert(agvStorageStatus);

				//新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
				AgvAllocationLog agvAllocationLog = new AgvAllocationLog();
				agvAllocationLog.setId(IdKit.simpleUUID());
				agvAllocationLog.setAllocationType("3");
				agvAllocationLog.setItemQty(BigDecimal.valueOf(1));
				agvAllocationLog.setItemSn("");
				agvAllocationLog.setOperationTime(DateKit.currentTime());
				agvAllocationLog.setOperator(userId);
				agvAllocationLog.setStorageId(fromAreaId);
				agvAllocationLog.setCreateUser(userId);
				agvAllocationLog.setCreateTime(DateKit.currentTime());
				agvAllocationLog.setDataAuth(dataAuth);
				agvAllocationLog.setDeptId(deptId);
				daoSupport.insert(agvAllocationLog);
			}
			resMap.put("RESULT", "OK");
			resMap.put("MSG", "触发备库位物料移至主库位成功！");
		} catch (Exception e) {
			log.error("触发备库位物料移至主库位异常:", e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "触发备库位物料移至主库位异常！" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * 获取仓库/库区/库位/工作中心列表
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月15日 上午11:35:50
	 */
	public Map<String, Object> getUnstackingAreaList(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		try {
			String searchVal = Convert.toStr(paramMap.get("searchVal"), "");
			int pageNo = Convert.toInt(paramMap.get("index"),1);
			int pageSize = Convert.toInt(paramMap.get("pageSize"),20);
			Pager pager = new Pager();
			pager.setLimit(pageNo);
			pager.setPageNo(pageSize);
			PagingUtils queryPager = new PagingUtils();
			queryPager.setPagintaion(Convert.toStr(pageNo), Convert.toStr(pageSize));
			//过滤A类库位
			String areaSql = "SELECT DISTINCT * FROM (\n" +
					"    SELECT 1 AS TYPE,TWA.ID,TWA.AREA_SN,TWA.AREA_NAME,TWA.AREA_TYPE,SDV.VALUE AS AREA_TYPE_NAME,TAA.FLOOR\n" +
					"    FROM T_WMS_AREA TWA\n" +
					"    LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
					"    LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'WMS_TYPE' AND SDV.CODE = TWA.AREA_TYPE\n" +
					"    WHERE TWA.DATA_AUTH = :dataAuth\n" +
					"        AND TAA.IS_AGV = '1'\n" +
					"        AND TAA.IS_AGV_OPERATE = '1'\n" +
					"        AND NOT EXISTS(\n" +
					"            SELECT 1 FROM T_AGV_LINE_STORAGE TALS WHERE TALS.AREA_TYPE = 'A' AND TALS.STORAGE_ID = TWA.ID\n" +
					"        )\n" +
					"    UNION ALL\n" +
					"    SELECT 2 AS TYPE,TWA.ID,TCA.AREA_SN,TCA.AREA_NAME,TWA.AREA_TYPE,SDV.VALUE AS AREA_TYPE_NAME,TAA.FLOOR\n" +
					"    FROM T_AGV_LINE_STORAGE TALS\n" +
					"    JOIN T_CO_AREA TCA ON TCA.ID = TALS.WORKSTATION_ID\n" +
					"    JOIN T_WMS_AREA TWA ON TWA.ID = TALS.STORAGE_ID\n" +
					"    LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
					"    LEFT JOIN SY_DICT_VAL SDV ON SDV.DICT_CODE = 'AREA_TYPE' AND SDV.CODE = TCA.AREA_TYPE\n" +
					"    WHERE TALS.DATA_AUTH = :dataAuth\n" +
					"        AND TALS.AREA_TYPE != 'A'\n" +
					") T WHERE 1 = 1\r\n";
			if(StrKit.isNotBlank(searchVal)){
				areaSql += " AND (AREA_NAME LIKE '%' || :searchVal || '%' OR AREA_SN LIKE '%' || :searchVal || '%') ";
			}
			areaSql += " ORDER BY AREA_NAME ";
			
			queryPager.setSql(areaSql);
			queryPager.setParaMap(paramMap);
			List<Map<String, Object>> dataList = queryPager.queryInfoList();
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("msg", "获取仓库/库区/库位/工作中心列表成功");
			resMap.put("result", dataList);
		}catch(Exception e) {
			log.error("获取仓库/库区/库位/工作中心列表异常:",e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "获取仓库/库区/库位/工作中心列表异常:" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * 获取容器物料列表
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月16日 上午9:10:28
	 */
	public Map<String, Object> getContainerItemList(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		try {
			String searchVal = Convert.toStr(paramMap.get("searchVal"), "");
			int type = Convert.toInt(paramMap.get("type"), -1);
			int pageNo = Convert.toInt(paramMap.get("index"), 1);
			int pageSize = Convert.toInt(paramMap.get("pageSize"), 20);
			Pager pager = new Pager();
			pager.setLimit(pageNo);
			pager.setPageNo(pageSize);
			PagingUtils queryPager = new PagingUtils();
			queryPager.setPagintaion(Convert.toStr(pageNo), Convert.toStr(pageSize));
			if(type == -1){
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "请先选择仓库/库区/库位/工作中心！");
				return resMap;
			}
			//拆垛容器一定是A类库位，所以一定是A类物料
			String areaSql = "SELECT DISTINCT TCI.ID,TCI.ITEM_CODE,TCI.ITEM_NAME,TCI.ITEM_SPEC,TALI.ITEM_TYPE,TAC2.IS_SF_DELIVERY\n" +
					"FROM T_CO_ITEM TCI\n" +
					"JOIN T_AGV_CONTAINER TAC ON TAC.CONTAINER_CODE_ID = TCI.ID\n" +
					"JOIN T_AGV_LINE_ITEM TALI ON TALI.ITEM_CODE_ID = TCI.ID\n" +
					"LEFT JOIN T_AGV_CONFIG TAC2 ON TAC2.ITEM_CODE_ID = TAC.CONTAINER_CODE_ID\n" +
					"WHERE TCI.DATA_AUTH = :dataAuth\n" +
					"AND TALI.ITEM_TYPE = 'A'";
			if (StrKit.isNotBlank(searchVal)) {
				areaSql += " AND (TCI.ITEM_NAME LIKE '%' || :searchVal || '%' OR TCI.ITEM_CODE LIKE '%' || :searchVal || '%') ";
			}
			areaSql += " ORDER BY TCI.ITEM_NAME ";
			queryPager.setSql(areaSql);
			queryPager.setParaMap(paramMap);
			List<Map<String, Object>> dataList = queryPager.queryInfoList();
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("msg", "获取容器物料列表成功");
			resMap.put("result", dataList);
		} catch (Exception e) {
			log.error("获取容器物料列表异常:", e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "获取容器物料列表异常:" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * 拆垛容器叫料_获取配送容器
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月16日 上午10:21:14
	 */
	public Map<String, Object> getUnstackingContainer(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		Map<String, Object> snMap = new HashMap<>();
		try {
			String floor = Convert.toStr(paramMap.get("floor"), "");
			String isSfDelivery = Convert.toStr(paramMap.get("isSfDelivery"), "");
			String areaId = Convert.toStr(paramMap.get("areaId"), "");
			String containerCodeId = Convert.toStr(paramMap.get("containerCodeId"), "");
			if (StrKit.isBlank(areaId)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "仓库/库区/工作中心不能为空！");
				return resMap;
			}
			if (StrKit.isBlank(containerCodeId)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "容器料号不能为空！");
				return resMap;
			}
			//容器没有AB类之分，所以这边容器叫料的逻辑是一样，自动叫料才会不同
			//根据容器料号获取库内所有容器(A类库位下的容器信息)
			String containerSql = "SELECT TWSI.STORAGE_ID,TWA.AREA_NAME,TWSI.ITEM_SN,TWSI.ITEM_QTY,TAC.CONTAINER_CODE_ID,TAA.AREA_TYPE,TAA.FLOOR,\n" +
					"TCI.ITEM_NAME,TCI.ITEM_CODE,TCI.ITEM_SPEC\n" +
					"FROM T_AGV_CONTAINER TAC\n" +
					"JOIN T_WMS_STOCK_INFO TWSI ON TWSI.ITEM_SN = TAC.CONTAINER_SN AND TWSI.DATA_AUTH = TAC.DATA_AUTH\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWSI.STORAGE_ID\n" +
					"JOIN T_AGV_LINE_STORAGE TALS ON TALS.STORAGE_ID = TWSI.STORAGE_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWSI.STORAGE_ID\n" +
					"LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TAC.CONTAINER_CODE_ID\n" +
					"WHERE TAC.CONTAINER_CODE_ID = :containerCodeId\n" +
					"AND TALS.AREA_TYPE = 'A'\n";
			String orderSql = " ORDER BY TWSI.INSTOCK_TIME DESC ";

			//同楼层配送优先
			String floorSql = "";
			int containerCount = 0;
			if ("Y".equals(isSfDelivery) && StrKit.isNotBlank(floor)) {
				floorSql = " AND TAA.FLOOR = :floor ";
				containerCount = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + containerSql + floorSql + orderSql + ") T ", paramMap, Integer.class);
				if (containerCount == 0) {
					floorSql = "";
				}
			}
			List<Map<String,Object>> containerSnList = daoSupport.queryForMapList(containerSql + floorSql + orderSql, paramMap);
			if(containerSnList == null || containerSnList.isEmpty()){
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该容器料号没有可分配容器！");
				return resMap;
			}

			containerSnList = MapKeyToUpperCase.upperCaseMapList(containerSnList);
			//根据入库时间，获取最后入库的一个容器
			Map<String, Object> containerSnMap = containerSnList.get(0);
			floor = Convert.toStr(containerSnMap.get("FLOOR"),"");
			if(StrKit.isBlank(floor)){
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该容器料号对应的容器库位，还未设置楼层！");
				return resMap;
			}
			//根据容器料号获取容器优先级配置
			AgvContainerVo agvContainerVo = daoSupport.queryForBean("SELECT TACP.ID,TACP.VOLUME,TACP.FIRST_STORAGE_TYPE,TACP.SECOND_STORAGE_TYPE,TACP.THREE_STORAGE_TYPE,\n" +
					"TACP.FOUR_STORAGE_TYPE,TACP.FIVE_STORAGE_TYPE,TACP.SIX_STORAGE_TYPE,TACP.SEVEN_STORAGE_TYPE,TACP.EIGHT_STORAGE_TYPE,TACP.NINE_STORAGE_TYPE,TACO.IS_SF_DELIVERY,TACO.DELIVERY_WH_ID\n" +
					"FROM T_AGV_CONTAINER_PRIORITY TACP\n" +
					"LEFT JOIN T_AGV_CONFIG TACO ON TACO.ITEM_CODE_ID = TACP.CONTAINER_CODE_ID\n" +
					"WHERE TACP.CONTAINER_CODE_ID = ?", new Object[]{ containerCodeId }, AgvContainerVo.class);
			Set<String> storageTypeSet = new LinkedHashSet<>();
			String firstStorageType = agvContainerVo.getFirstStorageType();
			String secondStorageType = agvContainerVo.getSecondStorageType();
			String threeStorageType = agvContainerVo.getThreeStorageType();
			String fourStorageType = agvContainerVo.getFourStorageType();
			String fiveStorageType = agvContainerVo.getFiveStorageType();
			String sixStorageType = agvContainerVo.getSixStorageType();
			String sevenStorageType = agvContainerVo.getSevenStorageType();
			String eightStorageType = agvContainerVo.getEightStorageType();
			String nineStorageType = agvContainerVo.getNineStorageType();
			storageTypeSet.add(firstStorageType);
			storageTypeSet.add(secondStorageType);
			storageTypeSet.add(threeStorageType);
			storageTypeSet.add(fourStorageType);
			storageTypeSet.add(fiveStorageType);
			storageTypeSet.add(sixStorageType);
			storageTypeSet.add(sevenStorageType);
			storageTypeSet.add(eightStorageType);
			storageTypeSet.add(nineStorageType);
			if (StrKit.isBlank(firstStorageType)) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该容器未配置容器与库位类型优先级配置！");
				return resMap;
			}
			//根据容器优先级库位类型，匹配选择的库位
			String areaSql = "SELECT DISTINCT TWA.ID,TWA.AREA_NAME,TWA.AREA_SN\n" +
					"FROM T_WMS_AREA TWA\n" +
					"LEFT JOIN T_WMS_AREA TWA2 ON TWA2.ID = TWA.SUPERIOR_ID\n" +
					"LEFT JOIN T_WMS_AREA TWA3 ON TWA3.ID = TWA2.SUPERIOR_ID\n" +
					"LEFT JOIN T_AGV_ATTR TAA ON TAA.WH_ID = TWA.ID\n" +
					"LEFT JOIN T_AGV_STORAGE_STATUS TASS ON TASS.STORAGE_ID = TWA.ID\n" +
					"WHERE TWA.AREA_TYPE = '3'\n" +
					"AND (TASS.STATUS IS NULL OR TASS.STATUS = '0')\n" +
					"AND TAA.AREA_TYPE = :storageType\n";
			//判断areaId的类型(ORACLE和PG的递归不一样，所以使用表关联模式)
			IWrapper<WmsArea> areaWapper = WrapperBuilder.create(WmsArea.class);
			areaWapper.eq(WmsArea::getId, areaId);
			WmsArea areaInfo = daoSupport.queryForBean(areaWapper);
			if ("1".equals(areaInfo.getAreaType())) {
				areaSql += "AND TWA3.ID = :areaId\r\n";
			} else if ("2".equals(areaInfo.getAreaType())) {
				areaSql += "AND TWA2.ID = :areaId\r\n";
			} else {
				areaSql += "AND TWA.ID = :areaId\r\n";
			}
			int areaCount = 0;
			for (String storageType : storageTypeSet) {
				paramMap.put("storageType", storageType);
				areaCount = daoSupport.queryForObject("SELECT COUNT(1) FROM (" + areaSql + ") T", paramMap, Integer.class);
				if (areaCount > 0) {
					break;
				}
			}
			if (areaCount == 0) {
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				resMap.put("msg", "该容器没有剩余对应库位！");
				return resMap;
			}
			//获取最终库配送的库位(在每次只出一个容器，所以就只取一个库位)
			List<Map<String,Object>> areaList = daoSupport.queryForMapList(areaSql, paramMap);
			Map<String, Object> toAreaMap = areaList.get(0);
			snMap.put("ITEM_NAME",containerSnMap.get("ITEM_NAME"));
			snMap.put("ITEM_CODE",containerSnMap.get("ITEM_CODE"));
			snMap.put("ITEM_SPEC",containerSnMap.get("ITEM_SPEC"));
			snMap.put("FROM_AREA_ID",containerSnMap.get("STORAGE_ID"));
			snMap.put("FROM_AREA_NAME", containerSnMap.get("AREA_NAME"));
			snMap.put("CONTAINER_SN",containerSnMap.get("ITEM_SN"));
			snMap.put("TO_AREA_ID", toAreaMap.get("ID"));
			snMap.put("TO_AREA_NAME", toAreaMap.get("AREA_NAME"));

			resMap.put("result", snMap);
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("msg", "获取容器物料列表成功");
		} catch (Exception e) {
			log.error("获取容器物料列表异常:", e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "获取容器物料列表异常:" + e.getMessage());
		}
		return resMap;
	}

	/**
	 * 拆垛容器叫料
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年6月16日 下午5:39:08
	 */
	public Map<String, Object> unstackingContainer(Map<String, Object> paramMap) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> resMap = new HashMap<>();
		try {
			String dataAuth = Convert.toStr(paramMap.get("dataAuth"));
			String userId = Convert.toStr(paramMap.get("userId"));
			String deptId = Convert.toStr(paramMap.get("deptId"));
			String fromAreaId = Convert.toStr(paramMap.get("FROM_AREA_ID"), "");
			String areaId = Convert.toStr(paramMap.get("TO_AREA_ID"), "");
			String itemSn = Convert.toStr(paramMap.get("CONTAINER_SN"), "");

			//TODO 发送任务到AGV
			Map<String, String> tMap = new HashMap<>();
			tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
			tMap.put("REQUESTID", IdKit.simpleUUID());
			tMap.put("DOC_NUM", null);
			tMap.put("TASKTYPE", "3");
			tMap.put("FROM", fromAreaId);
			tMap.put("TO", areaId);
			tMap.put("ITEM_SN", itemSn);
			tMap.put("TYPE", "AGV拆垛容器叫料");
			tMap.put("PRIORITY", "127");
			tMap.put("GROUPID", "GROUPID");
			tMap.put("DIRECTION", "Other");

			//记录接口调用日志
			AgvHttpLog agvHttpLog = new AgvHttpLog();
			agvHttpLog.setId(IdKit.simpleUUID());
			agvHttpLog.setMethod("");
			agvHttpLog.setReqdata(JsonKit.toJson(tMap));
			agvHttpLog.setRes("");
			agvHttpLog.setType("AGV拆垛容器叫料");
			agvHttpLog.setUrl("");
			agvHttpLog.setCreateUser(userId);
			agvHttpLog.setCreateTime(DateKit.currentTime());
			agvHttpLog.setDataAuth(dataAuth);
			agvHttpLog.setDeptId(deptId);
			daoSupport.insert(agvHttpLog);

			//TODO 新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
			AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
			agvStorageStatus.setId(IdKit.simpleUUID());
			agvStorageStatus.setItemSn(itemSn);
			agvStorageStatus.setStatus("1");
			agvStorageStatus.setStorageId(fromAreaId);
			agvStorageStatus.setCreateUser(userId);
			agvStorageStatus.setCreateTime(DateKit.currentTime());
			agvStorageStatus.setDataAuth(dataAuth);
			agvStorageStatus.setDeptId(deptId);
			daoSupport.insert(agvStorageStatus);
			agvStorageStatus = new AgvStorageStatus();
			agvStorageStatus.setId(IdKit.simpleUUID());
			agvStorageStatus.setItemSn(itemSn);
			agvStorageStatus.setStatus("1");
			agvStorageStatus.setStorageId(areaId);
			agvStorageStatus.setCreateUser(userId);
			agvStorageStatus.setCreateTime(DateKit.currentTime());
			agvStorageStatus.setDataAuth(dataAuth);
			agvStorageStatus.setDeptId(deptId);
			daoSupport.insert(agvStorageStatus);

			//新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
			AgvAllocationLog agvAllocationLog = new AgvAllocationLog();
			agvAllocationLog.setId(IdKit.simpleUUID());
			agvAllocationLog.setAllocationType("3");
			agvAllocationLog.setItemQty(BigDecimal.valueOf(1));
			agvAllocationLog.setItemSn(itemSn);
			agvAllocationLog.setOperationTime(DateKit.currentTime());
			agvAllocationLog.setOperator(userId);
			agvAllocationLog.setStorageId(areaId);
			agvAllocationLog.setCreateUser(userId);
			agvAllocationLog.setCreateTime(DateKit.currentTime());
			agvAllocationLog.setDataAuth(dataAuth);
			agvAllocationLog.setDeptId(deptId);
			daoSupport.insert(agvAllocationLog);
		} catch(Exception e){
			log.error("拆垛容器叫料异常:", e);
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			resMap.put("msg", "拆垛容器叫料异常:" + e.getMessage());
		}
		return resMap;
	}

}
