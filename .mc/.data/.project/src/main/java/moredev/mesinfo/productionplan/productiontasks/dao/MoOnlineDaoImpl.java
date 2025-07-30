package moredev.mesinfo.productionplan.productiontasks.dao;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.buss.db.substitute.CoItemReplace;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.DbType;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.db.EnumDbType;

import cn.hutool.core.util.ArrayUtil;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmDeviceOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmDeviceOnlineLog;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnlineLog;
import moredev.mesinfo.productionplan.productiontasks.model.vo.RapidOnLineVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;

@Repository
public class MoOnlineDaoImpl extends BaseDaoImpl<PmMoOnline> implements IMoOnlineDao {

	private static final Logger log = LoggerFactory.getLogger(MoOnlineDaoImpl.class);

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public PmDeviceOnline findDeviceOnline(String moNumber, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<PmDeviceOnline> qWrapper = WrapperBuilder.create(PmDeviceOnline.class);
		qWrapper.eq(PmDeviceOnline::getMoNumber, moNumber).eq(PmDeviceOnline::getDataAuth, dataAuth);
		return daoSupport.queryForBean(qWrapper);
	}
	
	@Override
	public List<PmDeviceOnline> findDeviceOnlines(String moNumber, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<PmDeviceOnline> qWrapper = WrapperBuilder.create(PmDeviceOnline.class);
		qWrapper.eq(PmDeviceOnline::getMoNumber, moNumber).eq(PmDeviceOnline::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(qWrapper);
	}

	@Override
	public CoDevice findCoDevice(String id) {
		// TODO Auto-generated method stub
		return daoSupport.find(id, CoDevice.class);
	}

	@Override
	public CoArea findCoArea(String areaId) {
		// TODO Auto-generated method stub
		return daoSupport.find(areaId, CoArea.class);
	}

	@Override
	public CoItem findCoItem(String modelCodeId) {
		// TODO Auto-generated method stub
		String sql = " SELECT T.ID,T.ITEM_CODE FROM T_CO_ITEM T " + " LEFT JOIN T_CO_BOM T1 "
				+ " ON T1.ITEM_CODE_ID = T.ID " + " WHERE T1.ID=? ";

		return daoSupport.queryForBean(sql, new Object[] { modelCodeId }, CoItem.class);
	}

	@Override
	public String downLine(String dataAuth, String mark, String areaSn, String truckSn, String loadpointSn,
			String itemSn, String itemCode, String itemCodeId, String moNumber, String projectSide, String tableNo,
			String trackType, String userId, String locale, String workStationsn, String workStationId,
			String curCmdCode, String deviceSn, BigDecimal deviceSeq) {
		// TODO Auto-generated method stub
		String proc = "P_SMT_XL_SAVE_INFO";
		// 存储过程前5个为入参
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_MARK", mark);
		params.put("M_AREA_SN", areaSn);
		params.put("M_TRUCK_SN", truckSn);
		params.put("M_LOADPOINT_SN", loadpointSn);
		params.put("M_ITEM_SN", itemSn);
		params.put("M_ITEM_CODE", itemCode);
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_PROC_FACE", projectSide);
		params.put("M_TABLE_NO", tableNo);
		params.put("M_EMP", userId);
		params.put("M_TRACK_TYPE", trackType);
		params.put("M_LANG", locale);
		params.put("M_WORK_STATIONSN", workStationsn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_CUR_CMD_CODE", curCmdCode);
		params.put("M_DEVICE_SN", deviceSn);
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			params.put("M_DEVICE_SEQ", deviceSeq + "");
		} else {
			params.put("M_DEVICE_SEQ", deviceSeq);
		}
		Map<String, Object> result = daoSupport.executeProcedure("P_SMT_XL_SAVE_INFO", params);
		return StrKit.toString(result.get("RES"));

	}

	@Override
	public SysParameterIni getParameterInfo(String vrClass, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<SysParameterIni> qWrapper = WrapperBuilder.create(SysParameterIni.class);
		qWrapper.eq(SysParameterIni::getVrClass, vrClass).eq(SysParameterIni::getDataAuth, dataAuth);
		return daoSupport.queryForBean(qWrapper);
	}

	@Override
	public List<RapidOnLineVo> getRapidNumberBySn(String[] deviceId, String moNumber, String modelCodeId,
			String productSide, String areaId, String dataAuth, String isLoad, String isSkip) {
		// TODO Auto-generated method stub
		HashMap<String, Object> map = new HashMap<String, Object>();
		DbType dbType = daoSupport.getDbType();
		String sqlStr = "T.DEVICE_SEQ ";
		// 是pg的情况，对字段进行类型转换
		if (DbType.POSTGRESQL.getValue() == dbType.getValue()) {
			sqlStr = "T.DEVICE_SEQ ::numeric ";
		}
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT DISTINCT T3.ITEM_NAME, T3.ITEM_SPEC,T3.ITEM_CODE,T.DEVICE_SEQ,T.TABLE_NO,T.LOADPOINT,T.CHANEL_SN,"
				+ " T6.VALUE     AS CHANEL_SN_NAME, T.IS_SKIP,T.ITEM_CODE_ID,T.TRACK_TYPE, T4.VALUE     AS TRACK, "
				+ " T5.ITEM_SN,T5.ITEM_QTY,T5.ITEM_QTY AS PLAN_QTY, T5.ITEM_CODE_ID AS ITEM_SN_CODE_ID, T7.ITEM_CODE AS ITEM_SN_CODE "
				+ " FROM T_CO_MATERIAL_ONLINE T LEFT JOIN T_CO_AREA TA2 ON TA2.PARENT_ID = T.AREA_ID " + " LEFT JOIN T_CO_AREA_DEVICE T2 " + " ON TA2.ID = T2.AREA_ID "
				+ "  AND " + sqlStr + " = T2.DEVICE_SEQ " + " AND T2.DATA_AUTH = T.DATA_AUTH "
				+ " LEFT JOIN T_CO_DEVICE T1 " + " ON T1.ID = T2.DEVICE_ID " + "  AND T.DATA_AUTH = T1.DATA_AUTH "
				+ " JOIN T_CO_ITEM T3 " + "  ON T.ITEM_CODE_ID = T3.ID " + " LEFT JOIN SY_DICT_VAL T4 "
				+ " ON T4.CODE = T.TRACK_TYPE " + "  AND T4.DICT_CODE = 'TRACK_TYPE' "
				+ "  LEFT JOIN V_WIP_STATION_ITEM T5 " + " ON T5.MO_NUMBER = T.MO_NUMBER "
				+ "  AND T5.DATA_AUTH = T.DATA_AUTH " + " AND T5.DEVICE_SEQ =  " + sqlStr
				+ " AND T5.TABLE_NO = T.TABLE_NO " + "  AND T5.LOADPOINT = T.LOADPOINT "
				+ " AND T5.CHANEL_SN = T.CHANEL_SN " + "  LEFT JOIN SY_DICT_VAL T6 " + "   ON T6.CODE = T.CHANEL_SN "
				+ " AND T6.DICT_CODE = 'CHANEL_SN'  LEFT JOIN T_CO_ITEM T7 ON T7.ID = T5.ITEM_CODE_ID  " + " WHERE 1=1  ";
		if (StrKit.isNotBlank(moNumber)) {
			sql += " AND T.MO_NUMBER = ? ";
			list.add(moNumber);
		}

		if (StrKit.isNotBlank(modelCodeId)) {
			sql += " AND T.MODEL_CODE_ID = ? ";
			list.add(modelCodeId);
		}

		if (StrKit.isNotBlank(productSide)) {
			sql += " AND T.PRODUCT_SIDE = ? ";
			list.add(productSide);
		}

		if (StrKit.isNotBlank(areaId)) {
			sql += " AND T.AREA_ID = ? ";
			list.add(areaId);
		}

		if (StrKit.isNotBlank(isLoad)) {
			sql += " AND T.IS_LOAD = ? ";
			list.add(isLoad);
		}

		if (StrKit.isNotBlank(isSkip)) {
			sql += " AND T.IS_SKIP = ? ";
			list.add(isSkip);
		}

		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T.DATA_AUTH = ? ";
			list.add(dataAuth);
		}

		if (!ArrayUtil.isEmpty(deviceId)) {
			sql += " AND  T1.id  " + " IN ('" + StrKit.join("','", deviceId) + "')";
		}
//		daoSupport.queryForMapList(sql, list.toArray());
		return daoSupport.queryForBeanList(sql, list.toArray(), RapidOnLineVo.class);
	}

	@Override
	public List<RapidOnLineVo> getMaterialDetailBySn(String[] deviceId, String modelCodeId, String productSide,
			String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT distinct F.ITEM_NAME,F.ITEM_SPEC,F.ITEM_CODE,C.DEVICE_SEQ,C.TABLE_NO, "
				+ " C.LOADPOINT,C.CHANEL_SN,C.IS_SKIP,C.ITEM_CODE_ID,G.VALUE CHANEL_SN_NAME "
				+ " FROM T_CO_MATERIAL_TABLE A " + " LEFT JOIN T_CO_MATERIAL_LINE B " + " ON A.ID = B.MT_ID "
				+ " AND A.DATA_AUTH = B.DATA_AUTH " + " LEFT JOIN T_CO_MATERIAL_DETAIL C " + " ON A.ID = C.MT_ID "
				+ " AND A.DATA_AUTH = C.DATA_AUTH " + " LEFT JOIN T_CO_AREA_DEVICE D "
				+ " ON C.DEVICE_SEQ = D.DEVICE_SEQ " + " AND C.DATA_AUTH = D.DATA_AUTH " + " LEFT JOIN T_CO_DEVICE E "
				+ " ON D.DEVICE_ID = E.ID " + " AND E.DATA_AUTH = D.DATA_AUTH " + " LEFT JOIN T_CO_ITEM F "
				+ " ON C.ITEM_CODE_ID = F.ID " + " LEFT JOIN SY_DICT_VAL G " + " ON G.CODE = C.CHANEL_SN "
				+ " AND G.DICT_CODE = 'CHANEL_SN' " + " WHERE 1=1 ";
		if (StrKit.isNotBlank(modelCodeId)) {
			sql += " AND A.MODEL_CODE_ID =? ";
			list.add(modelCodeId);
		}

		if (StrKit.isNotBlank(areaId)) {
			sql += " AND B.AREA_ID =? ";
			list.add(areaId);
		}

		if (StrKit.isNotBlank(productSide)) {
			sql += " AND A.PRODUCT_SIDE =?";
			list.add(productSide);
		}

		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND A.DATA_AUTH =?";
			list.add(dataAuth);
		}

		if (!ArrayUtil.isEmpty(deviceId)) {
			sql += " AND  E.ID  " + " IN ('" + StrKit.join("','", deviceId) + "')";
		}

		return daoSupport.queryForBeanList(sql, list.toArray(), RapidOnLineVo.class);
	}

	@Override
	public long checkReplace(String mainItemId, String replaceItemId, String dataAuth) {
		// TODO Auto-generated method stub

		IWrapper<CoItemReplace> qWrapper = WrapperBuilder.create(CoItemReplace.class);
		qWrapper.eq(CoItemReplace::getMainItemId, mainItemId).eq(CoItemReplace::getReplaceItemId, replaceItemId)
				.eq(CoItemReplace::getDataAuth, dataAuth);
		return daoSupport.count(qWrapper);
	}

	@Override
	public long getNumberOnline(String dataAuth, String moNumber) {
		// TODO Auto-generated method stub
		IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
		qWrapper.eq(PmMoOnline::getMoNumber, moNumber).eq(PmMoOnline::getDataAuth, dataAuth);
		return daoSupport.count(qWrapper);
	}

	@Override
	public PmMoBase getMoBase(String dataAuth, String moNumber) {
		// TODO Auto-generated method stub
		IWrapper<PmMoBase> qWrapper = WrapperBuilder.create(PmMoBase.class);
		qWrapper.eq(PmMoBase::getMoNumber, moNumber).eq(PmMoBase::getDataAuth, dataAuth);
		return daoSupport.queryForBean(qWrapper);
	}

	@Override
	public void insertNumberOnline(String dataAuth, String projectId, String moNumber, String oldNumber, String face,
			String techId, String userId) {
		// TODO Auto-generated method stub
		String insSql = " ";

		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			insSql = "INSERT INTO T_PM_MO_ONLINE(" + " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " PROJECT_ID,MO_NUMBER,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,PRODUCT_SIDE,PCB_ITEM_CODE,"
					+ " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO," + " TECH_ID,MOUNT_MODE) "
					+ " SELECT F_C_GETNEWID(),?,?,SYSDATE,?," + " ?,?,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,?,PCB_ITEM_CODE," + " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO,"
					+ " ?,MOUNT_MODE " + " FROM T_PM_MO_ONLINE " + " WHERE MO_NUMBER=? AND DATA_AUTH=? ";
		} else {
			insSql = "INSERT INTO T_PM_MO_ONLINE(" + " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " PROJECT_ID,MO_NUMBER,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,PRODUCT_SIDE,PCB_ITEM_CODE,"
					+ " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO," + " TECH_ID,MOUNT_MODE) "
					+ " SELECT F_C_GETNEWID(),?,?,NOW(),?," + " ?,?,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,?,PCB_ITEM_CODE," + " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO,"
					+ " ?,MOUNT_MODE " + " FROM T_PM_MO_ONLINE " + " WHERE MO_NUMBER=? AND DATA_AUTH=? ";
		}
		daoSupport.executeSQL(insSql,
				new Object[] { dataAuth, userId, dataAuth, projectId, moNumber, face, techId, oldNumber, dataAuth });
	}

	/**
	 * @Description: 快速转产-替换的制令单上线日志表
	 * @Param: projectId 工单id
	 * @Param: oldNumber 原制令单号
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2021-03-16 wzy 创建方法 editStationItem
	 */
	@Override
	public void insertNumberOnlineLog(String dataAuth, String projectId, String moNumber, String oldNumber,
			String userId) {
		String insSql = " ";

		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			insSql = "INSERT INTO T_PM_MO_ONLINE_LOG(" + " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " PROJECT_ID,MO_NUMBER,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,PRODUCT_SIDE,PCB_ITEM_CODE,"
					+ " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO," + " TECH_ID,MOUNT_MODE) "
					+ " SELECT F_C_GETNEWID(),?,?,SYSDATE,?," + " ?,?,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,PRODUCT_SIDE,PCB_ITEM_CODE,"
					+ " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO," + " TECH_ID,MOUNT_MODE "
					+ " FROM T_PM_MO_ONLINE_LOG " + " WHERE MO_NUMBER=? AND DATA_AUTH=? ";
		} else {
			insSql = "INSERT INTO T_PM_MO_ONLINE_LOG(" + " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " PROJECT_ID,MO_NUMBER,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,PRODUCT_SIDE,PCB_ITEM_CODE,"
					+ " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO," + " TECH_ID,MOUNT_MODE) "
					+ " SELECT F_C_GETNEWID(),?,?,NOW(),?," + " ?,?,MODEL_CODE_ID,MODEL_VER,PRODUCT_STEP,"
					+ " AREA_ID,STATUS,PRODUCT_SIDE,PCB_ITEM_CODE,"
					+ " PLAN_QTY,TRACK_TYPE,ONLINE_TIME,ONLINE_EMP,MEMO," + " TECH_ID,MOUNT_MODE "
					+ " FROM T_PM_MO_ONLINE_LOG " + " WHERE MO_NUMBER=? AND DATA_AUTH=? ";
		}
		daoSupport.executeSQL(insSql,
				new Object[] { dataAuth, userId, dataAuth, projectId, moNumber, oldNumber, dataAuth });
	}

	@Override
	public void insertDeviceOnline(String dataAuth, String moNumber, String oldNumber, String deviceSeq,
			String userId) {
		String insSql = " ";

		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			insSql = "INSERT INTO T_PM_DEVICE_ONLINE(" + " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " DEVICE_ID,DEVICE_STATUS,TRACK_TYPE,MO_NUMBER,AREA_ID," + " DEVICE_SEQ) "
					+ " SELECT F_C_GETNEWID(),?,?,SYSDATE,?," + " DEVICE_ID,DEVICE_STATUS,TRACK_TYPE,?,AREA_ID,"
					+ " DEVICE_SEQ " + " FROM T_PM_DEVICE_ONLINE "
					+ " WHERE MO_NUMBER=? AND DATA_AUTH=? AND DEVICE_SEQ=? ";
		} else {
			insSql = "INSERT INTO T_PM_DEVICE_ONLINE(" + " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " DEVICE_ID,DEVICE_STATUS,TRACK_TYPE,MO_NUMBER,AREA_ID," + " DEVICE_SEQ) "
					+ " SELECT F_C_GETNEWID(),?,?,NOW(),?," + " DEVICE_ID,DEVICE_STATUS,TRACK_TYPE,?,AREA_ID,"
					+ " DEVICE_SEQ " + " FROM T_PM_DEVICE_ONLINE "
					+ " WHERE MO_NUMBER=? AND DATA_AUTH=? AND DEVICE_SEQ=? ";
		}

		daoSupport.executeSQL(insSql,
				new Object[] { dataAuth, userId, dataAuth, moNumber, oldNumber, dataAuth, new BigDecimal(deviceSeq) });
	}

	@Override
	public void editStationItem(String type, BigDecimal itemQty, String moNumber, String itemSn, String dataAuth) {
		String sql = "";
		String sqlSpot = "";
		if (type.equals("1")) {
			sql = "UPDATE T_WIP_STATION_ITEM SET ITEM_QTY=? ";
			sqlSpot = "UPDATE T_MID_SPOT_ITEM_INFO SET ITEM_QTY=? ";

		} else {
			sql = "UPDATE T_WIP_STATION_ITEM SET ITEM_QTY=ITEM_QTY-? ";
			sqlSpot = "UPDATE T_MID_SPOT_ITEM_INFO SET ITEM_QTY=ITEM_QTY-? ";
		}
		String sqlWhere = "  WHERE MO_NUMBER=? AND ITEM_SN=? AND DATA_AUTH=?";
		String sqlWhereSpot = "  WHERE  ITEM_SN=? AND DATA_AUTH=?";
		daoSupport.executeSQL(sql + sqlWhere, new Object[] { itemQty, moNumber, itemSn, dataAuth });
		daoSupport.executeSQL(sqlSpot + sqlWhereSpot, new Object[] { itemQty, itemSn, dataAuth });
	}

	@Override
	public void saveWmsReceiveDoc(String id, String deptId, String dataAuth, String createUser, Date createTime,
			String docType, String docNo, String docStatus, String isUploadErp) {
		WmsReceiveDoc receiveDoc = new WmsReceiveDoc();
		receiveDoc.setId(id);
		receiveDoc.setDeptId(deptId);
		receiveDoc.setDataAuth(dataAuth);
		receiveDoc.setCreateUser(createUser);
		receiveDoc.setCreateTime(createTime);
		receiveDoc.setDocType(docType);
		receiveDoc.setDocNo(docNo);
		receiveDoc.setDocStatus(docStatus);
		receiveDoc.setIsUploadErp(isUploadErp);
		daoSupport.insert(receiveDoc);
	}

	@Override
	public void insertReceiveDetail(List<Object[]> list, List<Map<String, Object>> itemList) {
		String insSql = "";
		if (itemList.size()>0) {
			insSql = " INSERT INTO t_wms_receive_item( id,dept_id,data_auth,CREATE_USER,CREATE_TIME,ITEM_SEQ, "
					+ " ITEM_CODE_ID,CONNECT_DOC,PLAN_QTY, WH_ID, STATUS) VALUES ( ?,?,?,?,?,?,?,?,?,?,?) ";

		}else {
			insSql = " INSERT INTO t_wms_receive_item( id,dept_id,data_auth,CREATE_USER,CREATE_TIME,ITEM_SEQ, "
					+ " ITEM_CODE_ID,CONNECT_DOC, STATUS) VALUES ( ?,?,?,?,?,?,?,?,?) ";
		}
		daoSupport.executeBatch(insSql, list);
	}

	@Override
	public List<Map<String, Object>> getStationItem(String itemCodeId, String moNumber, String loadpoint,
			String tableNo, String trackType, String chanelSn, String dataAuth, String itemSn) {
		// TODO Auto-generated method stub
		String sql = "SELECT T.ITEM_QTY ,T1.WH_ID " + " FROM T_WIP_STATION_ITEM T "
				+ " LEFT JOIN T_WMS_OUTSTOCK_DETAIL T1 " + " ON T1.ITEM_SN = T.ITEM_SN "
				+ " AND T.DATA_AUTH = T1.DATA_AUTH  " + " WHERE T.ITEM_CODE_ID =? " + " AND T.MO_NUMBER =? "
				+ " AND T.LOADPOINT =? " + " AND T.TABLE_NO =? " + " AND T.TRACK_TYPE =? " + "  AND T.CHANEL_SN=?  "
				+ "  AND T.DATA_AUTH =? " + " AND  T.ITEM_SN=?  ORDER BY T1.CREATE_TIME DESC ";
		List<Object> list = new ArrayList<Object>();
		list.add(itemCodeId);
		list.add(moNumber);
		list.add(loadpoint);
		list.add(tableNo);
		list.add(trackType);
		list.add(chanelSn);
		list.add(dataAuth);
		list.add(itemSn);
		return daoSupport.queryForMapList(sql, list.toArray());
	}

	@Override
	public void insertDeviceOnlineLog(String id, String dataAuth, String deptId, String createUser, Date createTime,
			String deviceId, String deviceSn, String differenceInfo, String changeReason, String treatmentType,
			String deviceStatus, String deviceModel, String deviceType, String deviceName, String moNumber,
			String trackType, String moLogId, String moNumberNew) {
		// TODO Auto-generated method stub
		PmDeviceOnlineLog deviceOnlineLog = new PmDeviceOnlineLog();
		deviceOnlineLog.setId(id);
		deviceOnlineLog.setDataAuth(dataAuth);
		deviceOnlineLog.setDeptId(deptId);
		deviceOnlineLog.setCreateUser(createUser);
		deviceOnlineLog.setCreateTime(createTime);
		deviceOnlineLog.setDeviceId(deviceId);
		deviceOnlineLog.setDeviceSn(deviceSn);
		deviceOnlineLog.setDifferenceInfo(differenceInfo);
		deviceOnlineLog.setChangeReason(changeReason);
		deviceOnlineLog.setTreatmentType(treatmentType);
		deviceOnlineLog.setDeviceStatus(deviceStatus);
		deviceOnlineLog.setDeviceModel(deviceModel);
		deviceOnlineLog.setDeviceType(deviceType);
		deviceOnlineLog.setDeviceName(deviceName);
		deviceOnlineLog.setMoNumber(moNumber);
		deviceOnlineLog.setTrackType(trackType);
		deviceOnlineLog.setMoLogId(moLogId);
		deviceOnlineLog.setMoNumberNew(moNumberNew);
		daoSupport.insert(deviceOnlineLog);

	}

	@Override
	public PmMoOnlineLog findPmMoOnlineLog(String moNumber, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<PmMoOnlineLog> qWrapper = WrapperBuilder.create(PmMoOnlineLog.class);
		qWrapper.eq(PmMoOnlineLog::getMoNumber, moNumber).eq(PmMoOnlineLog::getDataAuth, dataAuth).orderByDesc(PmMoOnlineLog::getCreateTime);
		List<PmMoOnlineLog> onlineLogsList = daoSupport.queryForBeanList(qWrapper);
		return onlineLogsList.get(0);
	}

	/**
	 * @Description: 调用制令单下线存储
	 * @Param: dataAuth 组织机构
	 * @Param: AreaSn 线别SN
	 * @Param: trackType 轨道
	 * @Author: WZY
	 * @ChangeLog: 2023-02-20 WZY 创建方法
	 */
	@Override
	public String zcSaveInfo(String dataAuth, String areaId, String workSn, String workId, String mDeviceId,
			String moNumber, String modelCodeId, String projectSide, String targetMo, String targetModel,
			String targetSide, String trackType, String mCurCmdCode, String deviceSn, String userId, String locale) {
		// TODO Auto-generated method stub
		String proc = "P_SMT_ZC_SAVE_INFO";
		// 存储过程前5个为入参
		Object[] inArgs = new Object[] { dataAuth, areaId, workSn, workId, mDeviceId, moNumber, modelCodeId,
				projectSide, targetMo, targetModel, targetSide, userId, trackType, mCurCmdCode, deviceSn, locale };
		int[] outTypes = new int[] { Types.VARCHAR, Types.VARCHAR };
		Object[] result = daoSupport.executeProcedure(proc, inArgs, outTypes);
		return StrKit.toString(result[1]);
	}

	@Override
	public List<PmMoOnline> findMoBase(List<String> list) {
		// TODO Auto-generated method stub
		IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
		qWrapper.in(PmMoOnline::getId, list);
		return daoSupport.queryForBeanList(qWrapper);
	}

	@Override
	public Map<String, Object> getWipMoInfo(String areaId, String dataAuth) {
		String sql = "SELECT t.AREA_ID,t.MO_NUMBER,t.MODEL_VER,t2.ITEM_CODE,t2.ITEM_NAME,t2.ITEM_SPEC FROM T_PM_MO_ONLINE t "
				+ " left join T_CO_BOM t1 on t.MODEL_CODE_ID = t1.id "
				+ " left join T_CO_ITEM T2 ON T2.ID = T1.ITEM_CODE_ID " + " WHERE  T.area_id = ? and T.DATA_AUTH = ?  ";
		Map<String, Object> resMap = daoSupport.queryForMap(sql, new Object[] { areaId, dataAuth });
		resMap = daoSupport.convertMapKey(resMap, MapKeyCaseType.UPPER);
		return resMap;

	}

	/**
	 * 快速转产-获取制令单信息
	 * @param deviceId 设备ID数组
	 * @param moNumber 制令单号
	 * @param replaceModelCodeId 产品料号
	 * @param areaId 线别
	 * @param dataAuth
	 * @param projectStep 
	 * @return
	 */
	@Override
	public List<RapidOnLineVo> getRapidNumberCruxItemBySn(String[] deviceId, String moNumber, String replaceModelCodeId,
			String areaId, String dataAuth, String projectStep) {
		String sql = " SELECT distinct COALESCE(T3.ITEM_NAME,T7.ITEM_NAME) AS ITEM_NAME, COALESCE(T3.ITEM_SPEC,T7.ITEM_SPEC) ITEM_SPEC, T.DEVICE_SEQ,T.TABLE_NO,T.LOADPOINT,  \r\n" + 
				"                  T.CHANEL_SN,'' AS CHANEL_SN_NAME,T.IS_SKIP,COALESCE(T3.ITEM_CODE,T7.ITEM_CODE) ITEM_CODE,T.TRACK_TYPE, t4.value as TRACK,T.ITEM_SN,t.ITEM_QTY,COALESCE(T3.ITEM_CODE,T7.ITEM_CODE) AS ITEM_SN_CODE,T.ITEM_TYPE,T.ITEM_QTY,T.ITEM_QTY AS PLAN_QTY   \r\n" + 
				"                   FROM V_WIP_STATION_ITEM T  \r\n" + 
				"                  LEFT JOIN T_CO_ITEM T3  \r\n" + 
				"                    ON T.ITEM_CODE_ID = T3.ID   \r\n" + 
				"                  LEFT JOIN SY_DICT_VAL T4   \r\n" + 
				"                 ON T4.CODE=T.TRACK_TYPE  AND T4.DICT_CODE='TRACK_TYPE'   \r\n" + 
				"                  LEFT JOIN T_ACCE_STOCK_INFO T5\r\n" + 
				"                    ON T5.ITEM_SN = T.ITEM_SN\r\n" + 
				"                   AND T5.DATA_AUTH = T.DATA_AUTH \r\n" + 
				"                  LEFT JOIN T_ACCE_ITEM T6\r\n" + 
				"                    ON T6.ID = T5.ITEM_CODE_ID\r\n" + 
				"                  LEFT JOIN T_CO_ITEM T7\r\n" + 
				"                    ON T7.ID = T6.ITEM_CODE_ID" + 
				"         WHERE T.MO_NUMBER = :MO_NUMBER\r\n" + 
				"           AND T.AREA_ID = :AREA_ID \r\n" + 
				"           AND T.DATA_AUTH = :DATA_AUTH\r\n";
		//DIP阶别不用限制制具和辅料
		if(!"2".equals(projectStep)) {
			sql += "        AND T.ITEM_TYPE IN ('1','2')";
		}
		Map<String, Object> map = new HashMap<>();
		map.put("MO_NUMBER", moNumber);
		map.put("AREA_ID", areaId);
		map.put("DATA_AUTH", dataAuth);
		return daoSupport.queryForBeanList(sql, map, RapidOnLineVo.class);
	}

	/**
	 * 快速转产-获取转产制令单信息
	 * @param moNumber 制令单号
	 * @param dataAuth
	 * @return
	 */
	@Override
	public List<RapidOnLineVo> getCruxMaterialDetailBySn(String moNumber, String dataAuth) {
		//4.0去除物料类型只限制了辅料和制具的管控，也没有面别
		String sql = "SELECT DISTINCT C.ITEM_NAME, C.ITEM_SPEC, C.ITEM_CODE\r\n" + 
				"  FROM T_CO_TECH_ITEM A\r\n" + 
				"  LEFT JOIN T_CO_TECH_ITEM_SUB B\r\n" + 
				"    ON A.ID = B.TI_ID\r\n" + 
				"   AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_ITEM C\r\n" + 
				"    ON B.ITEM_CODE_ID = C.ID\r\n" + 
				"  LEFT JOIN T_CO_GROUP TCG \r\n" + 
				"  	ON TCG.ID = A.GROUP_ID\r\n" + 
				"  LEFT JOIN T_CO_AREA D\r\n" + 
				"    ON D.GROUP_CODE = TCG.GROUP_CODE\r\n" + 
				"   AND D.DATA_AUTH = A.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_PM_MO_BASE E\r\n" + 
				"    ON E.MODEL_CODE_ID = A.MODEL_CODE_ID\r\n" + 
				"   AND E.PRODUCT_STEP = A.PRODUCT_STEP\r\n" + 
				"   AND E.AREA_ID = D.PARENT_ID\r\n" + 
				" WHERE E.MO_NUMBER = :MO_NUMBER\r\n" + 
				"   AND A.DATA_AUTH = :DATA_AUTH";
		Map<String, Object> map = new HashMap<>();
		map.put("MO_NUMBER", moNumber);
		map.put("DATA_AUTH", dataAuth);
		return daoSupport.queryForBeanList(sql, map, RapidOnLineVo.class);
	}

	@Override
	public CoTechnics getTechnicsInfo(String id, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoTechnics> qWrapper = WrapperBuilder.create(CoTechnics.class);
		qWrapper.eq(CoTechnics::getId, id).eq(CoTechnics::getDataAuth, dataAuth);
		return daoSupport.queryForBean(qWrapper);
	}

}
