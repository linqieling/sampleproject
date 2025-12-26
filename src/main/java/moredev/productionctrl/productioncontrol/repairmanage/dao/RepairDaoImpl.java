package moredev.productionctrl.productioncontrol.repairmanage.dao;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.badcode.CoErrorCode;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.db.EnumDbType;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.mesinfo.productionplan.productiontasks.model.entity.MidGroupStatisticTemp;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.ViewRepairWorkstation;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipKeypScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipRepair;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnMisjudgeInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnScarpInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.DetailErrorVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ErrorInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.MaterialTableVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProSnInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProductVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProjectBomVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.RepairInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.TechItemVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.TrackingVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.WipKeypInfoVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteControl;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;
import org.springframework.stereotype.Repository;

@Repository  
public abstract class RepairDaoImpl extends BaseDaoImpl<WipTracking> implements IRepairDao {

	private static final Logger logger = LoggerFactory.getLogger(RepairDaoImpl.class);

	@Override
	public ProductVo getProductInfoById(String dataId, String groupCode) {
		// String sql = " SELECT DISTINCT T.PRO_SN, T.MO_NUMBER, T1.ITEM_CODE,
		// T5.AREA_SN, "
		// + " T.GROUP_CODE, T1.ITEM_NAME, T1.ITEM_SPEC, T5.AREA_NAME, T7.GROUP_NAME, "
		// + " T3.PRODUCT_SIDE, B.MODEL_VER, T4.PRO_QTY, T4.IS_SCRAP, T3.PRODUCT_STEP, "
		// + " T9.ID GROUP_ID,B.ID AS MODEL_CODE_ID " + " FROM T_WIP_TRACKING T4 "
		// + " LEFT JOIN T_WIP_DETAIL A "
		// + " ON A.PRO_SN = T4.PRO_SN " + " AND A.DATA_AUTH = T4.DATA_AUTH " + " LEFT
		// JOIN T_WIP_ERROR T "
		// + " ON T.WD_ID = A.ID " + " LEFT JOIN T_PM_MO_BASE T3 " + " ON T.MO_NUMBER =
		// T3.MO_NUMBER "
		// + " AND T.DATA_AUTH = T3.DATA_AUTH " + " LEFT JOIN T_CO_BOM B " + " ON B.ID =
		// T3.MODEL_CODE_ID "
		// + " LEFT JOIN T_CO_ITEM T1 " + " ON T1.ID = B.ITEM_CODE_ID "
		// + " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2 " + " ON T2.GROUP_CODE =
		// T.GROUP_CODE "
		// + " AND T2.DATA_AUTH = T.DATA_AUTH " + " LEFT JOIN
		// T_CO_TECHNICS_ROUTE_CONTROL T6 "
		// + " ON T6.SOURCE_ID = T2.ID " + " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T9 " +
		// " ON T6.TARGET_ID = T9.ID "
		// + " AND T3.TECH_ID = T9.TECH_ID " + " LEFT JOIN T_CO_AREA T5 " + " ON
		// T3.AREA_ID = T5.ID "
		// + " LEFT JOIN T_CO_GROUP T7 " + " ON T.GROUP_CODE = T7.GROUP_CODE "
		// + " AND T.DATA_AUTH = T7.DATA_AUTH " + " WHERE T.REPAIR_STATUS != '2' "
		// + " AND T4.REPAIR_STATUS != '4' " + " AND (T.IS_MISTAKE = 'N' OR T.IS_MISTAKE
		// IS NULL) "
		// + " AND (T4.IS_SCRAP = 'N' OR T4.IS_SCRAP IS NULL) " + " AND T9.GROUP_CODE =
		// ? " + " AND T4.ID = ? ";
		// return getJdbcDaoSupport().queryForBean(sql, new Object[] { groupCode, dataId
		// }, ProductVo.class);

		String sql = " SELECT DISTINCT T.PRO_SN, T.MO_NUMBER, T1.ITEM_CODE MODEL_CODE, T5.AREA_SN, \r\n" +
				"  T.GROUP_CODE, T1.ITEM_NAME, T1.ITEM_SPEC, T5.AREA_NAME, T7.GROUP_NAME, \r\n" +
				"  T3.PRODUCT_SIDE, B.MODEL_VER, T4.PRO_QTY, T4.IS_SCRAP,  T3.PRODUCT_STEP, \r\n" +
				"  T9.ID           GROUP_ID,B.ID AS MODEL_CODE_ID  FROM T_WIP_TRACKING T4 \r\n" +
				" LEFT JOIN T_WIP_DETAIL A \r\n" +
				"  ON A.PRO_SN = T4.PRO_SN   AND A.DATA_AUTH = T4.DATA_AUTH  LEFT JOIN T_WIP_ERROR T \r\n" +
				"  ON T.WD_ID = A.ID  LEFT JOIN T_PM_MO_BASE T3  ON T.MO_NUMBER = T3.MO_NUMBER \r\n" +
				" AND T.DATA_AUTH = T3.DATA_AUTH  LEFT JOIN T_CO_BOM B   ON B.ID =  T3.MODEL_CODE_ID \r\n" +
				" LEFT JOIN T_CO_ITEM T1  ON T1.ID = B.ITEM_CODE_ID \r\n" +
				" LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2  ON T2.GROUP_CODE = T.GROUP_CODE \r\n" +
				" AND T2.DATA_AUTH = T.DATA_AUTH  LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T6 \r\n" +
				" ON T6.SOURCE_ID = T2.ID  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T9  ON T6.TARGET_ID = T9.ID \r\n" +
				" AND T3.TECH_ID = T9.TECH_ID  LEFT JOIN T_CO_AREA T5   ON T3.AREA_ID = T5.ID \r\n" +
				" LEFT JOIN T_CO_GROUP T7   ON T.GROUP_CODE = T7.GROUP_CODE \r\n" +
				" AND T.DATA_AUTH = T7.DATA_AUTH  WHERE T.REPAIR_STATUS != '2' 	\r\n" +
				" AND T4.REPAIR_STATUS != '4'  AND (T.IS_MISTAKE = 'N' OR T.IS_MISTAKE IS NULL) \r\n" +
				" AND (T4.IS_SCRAP = 'N' OR T4.IS_SCRAP IS NULL)  AND T9.ID IS NOT NULL AND T6.PASS_RESULT = '0' AND T4.ID = ?";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { dataId }, ProductVo.class);
	}

	@Override
	public int getQtyOfKeyp(String proSn, String keypSn, String dataAuth) {
		String sql = "SELECT\r\n" +
				"    KEYP_QTY\r\n" +
				"FROM\r\n" +
				"    V_SC_MO_KEYP_INFO\r\n" +
				"WHERE\r\n" +
				"    PRO_SN = :PRO_SN\r\n" +
				"    AND KEYP_SN = :KEYP_SN";
		Map<String, String> paramMap = new HashMap<String, String>();
		paramMap.put("PRO_SN", proSn);
		paramMap.put("KEYP_SN", keypSn);
		Map<String, Object> resMap = ServiceFacade.getDaoSupport().queryForMap(sql, paramMap);
		String keypQty = StrKit.toString(resMap.get("KEYP_QTY"));
		if (StrKit.isBlank(keypQty)) {
			keypQty = "1";
		}
		return Integer.valueOf(keypQty);
	}

	@Override
	public int getRepairTime(String proSn, String modelCodeId) {
		// String sql = " SELECT COUNT(*) L_COUNT\r\n" + " FROM T_WIP_REPAIR T\r\n" + "
		// LEFT JOIN T_WIP_ERROR T2\r\n"
		// + " ON T.WR_ID = T2.ID\r\n" + " WHERE T2.PRO_SN = ?\r\n" + " and T.DATA_AUTH
		// = ?\r\n";
		String sql = "SELECT\r\n" +
				"	T.REPAIR_TIME \r\n" +
				"FROM\r\n" +
				"	T_CO_MODEL_INFO T\r\n" +
				"	LEFT JOIN T_WIP_TRACKING T2 ON T.MODEL_ID = T2.MODEL_CODE_ID \r\n" +
				"WHERE\r\n" +
				"	T2.PRO_SN = ? \r\n" +
				"	AND T2.MODEL_CODE_ID = ?";
		return getJdbcDaoSupport().queryForInt(sql, new Object[] { proSn, modelCodeId });

	}

	@Override
	public WipTracking getTrackIngInfo(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<WipTracking> qWrapper = WrapperBuilder.create(WipTracking.class);
		qWrapper.eq(WipTracking::getProSn, proSn).eq(WipTracking::getDataAuth, dataAuth);
		return getJdbcDaoSupport().queryForBean(qWrapper);
	}

	@Override
	public PmMoBase getMoInfoByNo(String moNumber, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<PmMoBase> qWrapper = WrapperBuilder.create(PmMoBase.class);
		qWrapper.eq(PmMoBase::getMoNumber, moNumber).eq(PmMoBase::getDataAuth, dataAuth);
		return getJdbcDaoSupport().queryForBean(qWrapper);
	}

	@Override
	public int getRepairCount(String proSn, String dataAuth) {
		String sql = " SELECT COUNT(*) L_COUNT\r\n" + "  FROM T_WIP_REPAIR T\r\n" + "  LEFT JOIN T_WIP_ERROR T2\r\n"
				+ "    ON T.WR_ID = T2.ID\r\n" + " WHERE T2.PRO_SN = ?\r\n" + "   and T.DATA_AUTH = ?\r\n";
		return getJdbcDaoSupport().queryForInt(sql, new Object[] { proSn, dataAuth });

	}

	@Override
	public List<ErrorInfoVo> getErrorInfo(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql=" SELECT T.ID, T.ERROR_CODE,A.ERROR_DESC,T.EC_POINT,T.GROUP_CODE,B.GROUP_NAME, T.KEYP_SN, \r\n" + 
				" T.WORK_STATIONID AS WORK_STATION_ID,C.AREA_SN WORK_STATION_SN  ,C.AREA_NAME,T.REPAIR_STATUS, \r\n" + 
				" E.VALUE REPAIR_STATUS_NAME,F.REPAIR_RESULT REPAIR_RESULT,G.VALUE REPAIR_RESULT_NAME, "
				+ " TO_CHAR(T.TEST_TIME, 'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME, "
				+ " T.TEST_USER,D.NAME TEST_USER_NAME,T.ERROR_SOURCE,T.ERROR_PHOTO \r\n"
				+ 
				" FROM T_WIP_ERROR T  LEFT JOIN T_CO_ERROR_CODE A  ON A.ERROR_CODE = T.ERROR_CODE \r\n" + 
				" AND A.DATA_AUTH = T.DATA_AUTH  LEFT JOIN T_CO_GROUP B  ON B.GROUP_CODE = T.GROUP_CODE \r\n" + 
				" AND B.DATA_AUTH = T.DATA_AUTH  LEFT JOIN T_CO_AREA C  ON C.ID = T.WORK_STATIONID \r\n" + 
				" LEFT JOIN SY_USER D  ON D.ID = T.TEST_USER  LEFT JOIN SY_DICT_VAL E \r\n" + 
				" ON T.REPAIR_STATUS = E.CODE  AND E.DICT_CODE = 'REPAIR_STATUS'  LEFT JOIN T_WIP_REPAIR F \r\n" + 
				" ON T.ID = F.WR_ID  LEFT JOIN SY_DICT_VAL G  ON F.REPAIR_RESULT = G.CODE \r\n" + 
				" AND G.DICT_CODE = 'REPAIR_RESULT'  WHERE T.PRO_SN = ?  AND T.DATA_AUTH =? \r\n" + 
				" ORDER BY T.REPAIR_STATUS ASC, TEST_TIME DESC ";

		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth }, ErrorInfoVo.class);
	}

	@Override
	public CoErrorCode getErrorInfoByCode(String errorCode, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoErrorCode> qWrapper = WrapperBuilder.create(CoErrorCode.class);
		qWrapper.eq(CoErrorCode::getErrorCode, errorCode).eq(CoErrorCode::getDataAuth, dataAuth);
		return getJdbcDaoSupport().queryForBean(qWrapper);
	}

	@Override
	public Map<String, Object> checkGetPeriod(String dataAuth, String workStationId, String workStationSn,
			String locale) {
		// TODO Auto-generated method stub
		String proc = "P_C_GET_PERIOD_WX";
		// 存储过程前5个为入参
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_DATE", new java.sql.Timestamp(DateKit.currentTime().getTime()));
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_LANG", locale);
		Map<String, Object> result = getJdbcDaoSupport().executeProcedure("P_C_GET_PERIOD_WX", params);
		return result;
	}

	@Override
	public void updateUploadFile(List<Object[]> whereList) {
		// TODO Auto-generated method stub
		String sql = " UPDATE ms_upload_file SET GROUP_ID =? WHERE ID = ? ";
		getJdbcDaoSupport().executeBatch(sql, whereList);
	}

	@Override
	public void saveWipError(WipError error) {
		// TODO Auto-generated method stub
		getJdbcDaoSupport().insert(error);
	}

	@Override
	public List<RepairInfoVo> getRepairInfoList(String dataId) {
		// TODO Auto-generated method stub
		String sql = " SELECT T.ID,T.ERROR_REASON,T6.REASON_NAME ERROR_REASON_NAME,T.REASON_DESC, "
				+ " T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC,T.REPAIR_RESULT,T7.VALUE REPAIR_RESULT_NAME, "
				+ " T.WORKSTATION_SN,T3.AREA_NAME,T.DUTY_DEPT,T4.NAME DUTY_DEPT_NAME,T.REPAIR_WAY, "
				+ " T8.VALUE REPAIR_WAY_NAME,T.REPAIR_TIME,T.REPAIR_USER,T5.NAME REPAIR_USER_NAME "
				+ " FROM T_WIP_REPAIR T " + " LEFT JOIN T_CO_ITEM T2 " + " ON T.ERROR_ITEM_ID = T2.ID "
				+ " LEFT JOIN T_CO_AREA T3 " + " ON T.WORKSTATION_ID = T3.ID " + " LEFT JOIN SY_DEPT T4 "
				+ " ON T.DUTY_DEPT = T4.ID " + " LEFT JOIN SY_USER T5 " + " ON T.REPAIR_USER = T5.ID "
				+ " LEFT JOIN T_CO_ERROR_REASON T6 " + " ON T.ERROR_REASON = T6.REASON_CODE "
				+ " AND T6.DATA_AUTH = T.DATA_AUTH " + " LEFT JOIN SY_DICT_VAL T7 " + " ON T.REPAIR_RESULT = T7.CODE "
				+ " AND T7.DICT_CODE = 'REPAIR_RESULT' " + " LEFT JOIN SY_DICT_VAL T8 " + " ON T.REPAIR_WAY = T8.CODE "
				+ " AND T8.DICT_CODE = 'REPAIR_WAY' " + " WHERE T.WR_ID = ? ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { dataId }, RepairInfoVo.class);
	}

	@Override
	public void delErrorConfirm(String[] id) {
		// TODO Auto-generated method stub
		getJdbcDaoSupport().delete(WipError.class, id);
	}

	@Override
	public List<TechItemVo> getTechItemInfo(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T.KEYP_SN, T2.ITEM_CODE, T2.ITEM_NAME,T2.ITEM_SPEC,T3.ITEM_GENRE, "
				+ " T8.VALUE         ITEM_GENRE_NAME, T.ITEM_SOURCE,T6.VALUE         ITEM_SOURCE_NAME, "
				+ " T.ITEM_TYPE,T7.VALUE         ITEM_TYPE_NAME, T.WORKSTATION_ID,T4.AREA_NAME, "
				+ " T.GROUP_ID,T5.GROUP_NAME, T.ASSY_SEQ,T.KEYP_QTY,T.IS_VALID " + " FROM T_WIP_KEYP_INFO T "
				+ " LEFT JOIN T_CO_BOM T1 " + " ON T.MODEL_CODE_ID = T1.ID " + " LEFT JOIN T_CO_ITEM T2 "
				+ "  ON T1.ITEM_CODE_ID = T2.ID " + " LEFT JOIN T_CO_ITEM_EXTEND T3  " + "  ON T3.ITEM_ID = T2.ID  "
				+ " LEFT JOIN T_CO_AREA T4 " + "   ON T.WORKSTATION_ID = T4.ID " + " LEFT JOIN T_CO_GROUP T5 "
				+ "  ON T.GROUP_ID = T5.ID " + " LEFT JOIN SY_DICT_VAL T6 " + " ON T.ITEM_SOURCE = T6.CODE "
				+ "  AND T6.DICT_CODE = 'ITEM_SOURCE' " + " LEFT JOIN SY_DICT_VAL T7 " + "  ON T.ITEM_TYPE = T7.CODE "
				+ "  AND T7.DICT_CODE = 'TCEI_ITEM_TYPE' " + " LEFT JOIN SY_DICT_VAL T8 "
				+ "  ON T3.ITEM_GENRE = T8.CODE " + " AND T8.DICT_CODE = 'ITEM_GENRE' " + " WHERE T.PRO_SN = ? "
				+ "  AND T.DATA_AUTH = ? " + " AND T.IS_VALID = 'Y' ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth }, TechItemVo.class);
	}

	@Override
	public List<ProjectBomVo> getProjectBom(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T4.PRODUCT_STEP,E.VALUE           AS PRODUCT_STEP_NAME, "
				+ " T5.ITEM_CODE,T5.ITEM_NAME,T5.ITEM_SPEC,T4.ITEM_UNIT      AS UNIT, "
				+ " T4.ITEM_QTY,T4.POINT_LOCATION " + " FROM T_WIP_TRACKING T1 " + " LEFT JOIN T_PM_MO_BASE T2 "
				+ " ON T2.MO_NUMBER = T1.MO_NUMBER " + " AND T2.DATA_AUTH = T1.DATA_AUTH "
				+ " LEFT JOIN T_PM_PROJECT_BASE T3 " + " ON T3.ID = T2.PROJECT_ID "
				+ " AND T3.DATA_AUTH = T2.DATA_AUTH " + " LEFT JOIN T_PM_PROJECT_DETAIL T4 "
				+ "  ON T3.ID = T4.PROJECT_ID " + " LEFT JOIN T_CO_ITEM T5 " + " ON T5.ID = T4.ITEM_CODE_ID "
				+ " LEFT JOIN SY_DICT_VAL E " + "  ON T4.PRODUCT_STEP = E.CODE " + " AND E.DICT_CODE = 'PRODUCT_STEP' "
				+ "  WHERE T1.PRO_SN = ? " + " AND T1.DATA_AUTH = ? ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth }, ProjectBomVo.class);
	}

	@Override
	public List<MaterialTableVo> getMaterialTable(String moNumber, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T2.AREA_SN,T2.AREA_NAME,T1.DEVICE_SEQ,T1.TABLE_NO,T1.LOADPOINT, "
				+ " T1.TRACK_TYPE,T6.VALUE          AS TRACK_TYPE_NAME,T1.CHANEL_SN, "
				+ " B.ITEM_CODE, B.ITEM_NAME, B.ITEM_SPEC,T1.POINT_QTY, T1.POINT_LOCATION,T1.IS_LOAD, "
				+ "  T3.VALUE          AS IS_LOAD_NAME,T1.IS_SKIP, T4.VALUE          AS IS_SKIP_NAME, "
				+ " T1.IS_TRAY, T5.VALUE          AS IS_TRAY_NAME,T1.GROUP_SN " + " FROM T_CO_MATERIAL_ONLINE T1 "
				+ "  LEFT JOIN T_CO_ITEM B " + " ON B.ID = T1.ITEM_CODE_ID " + "  LEFT JOIN T_CO_AREA T2 "
				+ " ON T2.ID = T1.AREA_ID "
				+ " LEFT JOIN SY_DICT_VAL T3 " + "  ON T3.CODE = T1.IS_LOAD " + "  AND T3.DICT_CODE = 'YOrN' "
				+ " LEFT JOIN SY_DICT_VAL T4 " + " ON T4.CODE = T1.IS_SKIP " + "  AND T4.DICT_CODE = 'YOrN' "
				+ "  LEFT JOIN SY_DICT_VAL T5 " + " ON T5.CODE = T1.IS_TRAY " + "  AND T5.DICT_CODE = 'YOrN' "
				+ "  LEFT JOIN SY_DICT_VAL T6 " + "  ON T6.CODE = T1.TRACK_TYPE " + "  AND T6.DICT_CODE = 'TRACK_TYPE' "
				+ " WHERE T1.MO_NUMBER = ? " + "  AND T1.DATA_AUTH = ? ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { moNumber, dataAuth }, MaterialTableVo.class);
	}

	@Override
	public void saveMisjudgeInfo(WipSnMisjudgeInfo judgeInfo) {
		// TODO Auto-generated method stub
		getJdbcDaoSupport().insert(judgeInfo);
	}

	@Override
	public void editErrorMistake(WipError wipError) {
		getJdbcDaoSupport().update(wipError);
	}

	@Override
	public void delWipRepair(String wrId) {
		// TODO Auto-generated method stub
		String delSql = "DELETE FROM T_WIP_REPAIR WHERE WR_ID = ? ";
		getJdbcDaoSupport().executeSQL(delSql, new Object[] { wrId });
	}

	@Override
	public void editTrackingRepairStatus(String status, String userId, String proSn, String dataAuth) {
		String editSql = "UPDATE T_WIP_TRACKING SET REPAIR_STATUS=?,EDIT_USER  = ?,EDIT_TIME  = ? WHERE PRO_SN=? AND DATA_AUTH=?";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { status, userId, DateKit.currentTime(), proSn, dataAuth });
	}

	@Override
	public void editRepairResult(String wrId, String repairResult, String userId, Date time) {
		String editSql = "UPDATE T_WIP_REPAIR SET REPAIR_RESULT=?,EDIT_USER=?,EDIT_TIME=? WHERE WR_ID=? ";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { repairResult, userId, time, wrId });
	}

	@Override
	public List<WipKeypInfoVo> queryKeypList(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT 	T.WORKSTATION_ID,	G.ID AS AREA_ID,	T.ID KEYP_ID,	T.KEYP_SN,\r\n" +
				"	A.ITEM_CODE,	A.ITEM_NAME, A.ITEM_SPEC,  T.KEYP_QTY,	T.STATUS,	\r\n" +
				"	C.VALUE	STATUS_NAME,	B.GROUP_CODE,	B.GROUP_NAME,	\r\n" +
				"	T.ITEM_SOURCE,	D.VALUE	ITEM_SOURCE_NAME,	T.IS_VALID,\r\n" +
				"	T.PRODUCT_STEP,		G.PRODUCT_STEP PRODUCT_STEP_PRO \r\n" +
				"FROM\r\n" +
				"	T_WIP_KEYP_INFO\r\n" + 
				"	T LEFT JOIN T_CO_ITEM A ON A.ID = T.ITEM_CODE_ID\r\n" +
				"	LEFT JOIN T_CO_GROUP B ON T.GROUP_ID = B.ID\r\n" +
				"	AND T.DATA_AUTH = B.DATA_AUTH\r\n" +
				"	LEFT JOIN SY_DICT_VAL C ON T.STATUS = C.CODE \r\n" +
				"	AND C.DICT_CODE = 'KEYP_STATUS'\r\n" +
				"	LEFT JOIN SY_DICT_VAL D ON T.ITEM_SOURCE = D.CODE \r\n" +
				"	AND D.DICT_CODE = 'ITEM_SOURCE'\r\n" +
//				"	LEFT JOIN T_WIP_KEYP_SCARP_RECORD E ON T.PRO_SN = E.PRO_SN \r\n" +
//				"	AND T.KEYP_SN = E.KEYP_SN \r\n" +     //去除 E.HANDLE_TYPE的查询
//				"	AND T.MO_NUMBER = E.MO_NUMBER \r\n" +
//				"	AND T.DATA_AUTH = E.DATA_AUTH\r\n" +
				"	LEFT JOIN T_WIP_TRACKING F ON T.KEYP_SN = F.PRO_SN \r\n" +
				"	AND T.MO_NUMBER = F.MO_NUMBER \r\n" +
				"	AND T.DATA_AUTH = F.DATA_AUTH\r\n" +
				"	LEFT JOIN T_CO_AREA G ON T.WORKSTATION_ID = G.ID  WHERE T.PRO_SN = ? \r\n"
				+ "   AND T.DATA_AUTH = ? \r\n"
				+ "   AND T.STATUS IN ('2', '4')\r\n";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth }, WipKeypInfoVo.class);
	}

	@Override
	public WipSnScarpRecord getProductScarpRecord(String proSn, String moNumber, String workStationId,
			String dataAuth) {
		IWrapper<WipSnScarpRecord> qWrapper = WrapperBuilder.create(WipSnScarpRecord.class);
		qWrapper.eq(WipSnScarpRecord::getMoNumber, moNumber).eq(WipSnScarpRecord::getDataAuth, dataAuth)
				.eq(StrKit.isNotBlank(workStationId), WipSnScarpRecord::getWorkstationId, workStationId)
				.eq(WipSnScarpRecord::getProSn, proSn);
		return getJdbcDaoSupport().queryForBean(qWrapper);
	}

	@Override
	public PmProjectBase getScrapQty(String moNumber, String dataAuth) {
		String sql = " SELECT T.ID, T.PROJECT_NO, T.SCRAP_QTY\r\n" + "  FROM T_PM_PROJECT_BASE T\r\n"
				+ "  LEFT JOIN T_PM_MO_BASE T2\r\n" + "    ON T.ID = T2.PROJECT_ID\r\n" + " WHERE T2.MO_NUMBER = ?\r\n"
				+ "   AND T.DATA_AUTH = ?\r\n";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { moNumber, dataAuth }, PmProjectBase.class);
	}

	@Override
	public void delProductScarpRecord(String proSn, String moNumber, String workStationId, String dataAuth) {

		String delSql = " DELETE FROM T_WIP_SN_SCARP_RECORD WHERE  PRO_SN=? AND MO_NUMBER=? AND DATA_AUTH=? AND WORKSTATION_ID=?  ";

		getJdbcDaoSupport().executeSQL(delSql, new Object[] { proSn, moNumber, dataAuth, workStationId });
	}

	@Override
	public void delKeypScarpRecord(String proSn, String moNumber, String workStationId, String dataAuth) {

		String delSql = " DELETE FROM T_WIP_KEYP_SCARP_RECORD WHERE  PRO_SN=? AND MO_NUMBER=? AND DATA_AUTH=? AND WORKSTATION_ID=?  ";

		getJdbcDaoSupport().executeSQL(delSql, new Object[] { proSn, moNumber, dataAuth, workStationId });
	}

	@Override
	public void saveProductScarpRecord(WipSnScarpRecord snScarpRecord) {
		getJdbcDaoSupport().insert(snScarpRecord);
	}

	@Override
	public void saveKeypScarpRecord(WipKeypScarpRecord keypScarpRecord) {
		// TODO Auto-generated method stub
		getJdbcDaoSupport().insert(keypScarpRecord);
	}

	@Override
	public void editKeypIsValid(String proSn, String keypSn, String moNumber, String dataAuth,
			String userId) {
		String editSql = "UPDATE T_WIP_KEYP_INFO\r\n" + "   SET IS_VALID = 'N', EDIT_USER = ?, EDIT_TIME = ?\r\n"
				+ " WHERE PRO_SN = ?\r\n" + "   AND MO_NUMBER = ?\r\n"
				+ "   AND DATA_AUTH = ?\r\n";

		List<Object> list = new ArrayList<Object>();
		list.add(userId);
		list.add(DateKit.currentTime());
		list.add(proSn);
		list.add(moNumber);
		list.add(dataAuth);
		if (StrKit.isNotBlank(keypSn)) {
			editSql += "   AND KEYP_SN = ?\r\n";
			list.add(keypSn);
		}
		getJdbcDaoSupport().executeSQL(editSql, list.toArray());
	}

	@Override
	public CoItem getMidSpotItemInfo(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "";
		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {

			sql = " SELECT T1.ID,T1.ITEM_CODE,T1.ITEM_NAME,T1.ITEM_SPEC "
					+ "  FROM T_MID_SPOT_ITEM_INFO T "
					+ " LEFT JOIN T_CO_ITEM T1  "
					+ "  ON T1.ID = T.ITEM_CODE_ID "
					+ " INNER JOIN (SELECT * "
					+ " FROM (SELECT T2.DATA_AUTH, T2.ITEM_SN, T2.ACTION_TYPE "
					+ "    FROM T_WIP_STATION_ITEM T2 "
					+ "    WHERE T2.ITEM_SN =? "
					+ "  AND T2.DATA_AUTH = ? "
					+ "     ORDER BY T2.CREATE_TIME DESC) "
					+ " WHERE ROWNUM = 1 "
					+ "    AND ACTION_TYPE <> 0) T3 "
					+ "  ON T3.DATA_AUTH = T.DATA_AUTH "
					+ "  AND T3.ITEM_SN = T.ITEM_SN ";
		} else {
			sql = " SELECT T1.ID, T1.ITEM_CODE, T1.ITEM_NAME, T1.ITEM_SPEC\r\n" +
					"  FROM T_MID_SPOT_ITEM_INFO T\r\n" +
					"  LEFT JOIN T_CO_ITEM T1\r\n" +
					"    ON T1.ID = T.ITEM_CODE_ID\r\n" +
					" INNER JOIN (SELECT *\r\n" +
					"               FROM (SELECT T2.DATA_AUTH, T2.ITEM_SN, T2.ACTION_TYPE\r\n" +
					"                       FROM T_WIP_STATION_ITEM T2\r\n" +
					"                      WHERE T2.ITEM_SN = ? \r\n" +
					"                        AND T2.DATA_AUTH = ? \r\n" +
					"                      ORDER BY T2.CREATE_TIME DESC) A\r\n" +
					"              WHERE ACTION_TYPE <>'0'\r\n" +
					"                 LIMIT 1 ) T3\r\n" +
					"    ON T3.DATA_AUTH = T.DATA_AUTH\r\n" +
					"   AND T3.ITEM_SN = T.ITEM_SN ";
		}

		return getJdbcDaoSupport().queryForBean(sql, new Object[] { itemSn, dataAuth }, CoItem.class);
	}

	@Override
	public void editErrorFlag(String proSn, String errorFlag, String userId, Date currentTime, String dataAuth) {
		// TODO Auto-generated method stub
		String editSql = "UPDATE T_WIP_TRACKING\r\n" + "   SET ERROR_FLAG = ?,\r\n" + "       EDIT_USER  = ?,\r\n"
				+ "       EDIT_TIME  = ?\r\n" + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ?\r\n";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { Integer.valueOf(errorFlag), userId, currentTime, proSn, dataAuth });
	}

	@Override
	public CoItem getErrorItem(String errorPoint, String modelCodeId) {
		// TODO Auto-generated method stub
		String sql = "  SELECT T3.ITEM_CODE, T3.ITEM_NAME, T3.ITEM_SPEC, T2.POINT_LOCATION "
				+ "  FROM T_CO_BOM T "
				+ "  LEFT JOIN T_CO_BOM_DETAIL T2    "
				+ "  ON T.ID = T2.BOM_ID  "
				+ "  LEFT JOIN T_CO_ITEM T3 "
				+ "  ON T.ITEM_CODE_ID = T3.ID   "
				+ "  WHERE INSTR(T2.POINT_LOCATION, ?, 1, 1) > 0  "
				+ "  AND T.ID= ? ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { errorPoint, modelCodeId }, CoItem.class);
	}

	@Override
	public WipRepair getRepairMap(String wrId) {
		// TODO Auto-generated method stub
		IWrapper<WipRepair> qWrapper = WrapperBuilder.create(WipRepair.class);
		qWrapper.eq(WipRepair::getWrId, wrId);
		return getJdbcDaoSupport().queryForBean(qWrapper);
	}

	@Override
	public void insertProductRepair(WipRepair repair) {
		getJdbcDaoSupport().insert(repair);
	}

	@Override
	public void updateProductRepair(WipRepair repair) {
		getJdbcDaoSupport().update(repair);
	}

	@Override
	public void updateWipError(WipError wipError) {
		// TODO Auto-generated method stub
		getJdbcDaoSupport().update(wipError);
	}

	@Override
	public int checkReplaceKeyp(String wrId, String proSn, String moNumber, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT COUNT(*) L_COUNT FROM T_WIP_ERROR_KEYP_INFO T WHERE T.WR_ID=? AND T.PRO_SN=? AND T.MO_NUMBER=? AND T.DATA_AUTH=?";
		return getJdbcDaoSupport().queryForInt(sql, new Object[] { wrId, proSn, moNumber, dataAuth });
	}

	@Override
	public void insertItemTraceInfo(String dataAuth, String proSn, String moNumber, String userId) {
		// TODO Auto-generated method stub
		String sql = "  INSERT INTO T_WIP_ITEM_TRACE_LOG "
				+ "  (ID, "
				+ " DEPT_ID, "
				+ " CREATE_USER, "
				+ "  CREATE_TIME,"
				+ "  DATA_AUTH, "
				+ "  MO_NUMBER, "
				+ "  PRO_SN,"
				+ " ITEM_SN, "
				+ " ITEM_CODE_ID, "
				+ " WSI_ID, "
				+ " AREA_SN, "
				+ "  WORKSTATION_ID, "
				+ " PRO_LOT, "
				+ " ITEM_TYPE, "
				+ " IN_TIME, "
				+ " WORK_CLASS, "
				+ " WORK_TIME, "
				+ " WORK_DATE, "
				+ "  REPLACE_FLAG) "
				+ "  SELECT F_C_GETNEWID(), "
				+ "  T.DEPT_ID, "
				+ " ?,"
				+ " ?, "
				+ " ?, "
				+ "  T.MO_NUMBER, "
				+ " T.PRO_SN, "
				+ "  T.ITEM_SN, "
				+ "  T.ITEM_CODE_ID, "
				+ "  T.WSI_ID, "
				+ "  T.AREA_SN, "
				+ " T.WORKSTATION_ID, "
				+ "  T.PRO_LOT, "
				+ " T.ITEM_TYPE,  "
				+ " T.IN_TIME, "
				+ " T.WORK_CLASS,  "
				+ " T.WORK_TIME, "
				+ " T.WORK_DATE, "
				+ " T.REPLACE_FLAG "
				+ " FROM T_WIP_ITEM_TRACE_INFO T "
				+ "  WHERE T.PRO_SN = ? "
				+ " AND T.MO_NUMBER = ? "
				+ "  AND T.DATA_AUTH = ? ";
		getJdbcDaoSupport().executeSQL(sql, new Object[] { userId, DateKit.currentTime(), dataAuth,
				proSn, moNumber, dataAuth });
	}

	@Override
	public void editWipTrackeItem(String newSn, String itemCodeId, String proSn, String moNumber, String dataAuth,
			String userId) {
		String editSql = "UPDATE T_WIP_ITEM_TRACE_INFO SET ITEM_SN=?,ITEM_CODE_ID=?,REPLACE_FLAG='Y',EDIT_USER=?,EDIT_TIME=? WHERE PRO_SN=? "
				+ " AND MO_NUMBER=? AND DATA_AUTH=?";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { newSn, itemCodeId, userId,
				DateKit.currentTime(), proSn, moNumber, dataAuth });
	}

	@Override
	public void editKeypIsValid(String newKeypId, String proSn, String keypSn, String moNumber, String dataAuth,
			String userId) {
		String qqq = "";
		String editSql = "UPDATE T_WIP_KEYP_INFO\r\n"
				+ "   SET REPLACE_ID = ?, IS_VALID = 'N', EDIT_USER = ?, EDIT_TIME = ?\r\n" + " WHERE PRO_SN = ?\r\n"
				+ "   AND KEYP_SN = ?\r\n" + "   AND MO_NUMBER = ?\r\n" + "   AND DATA_AUTH = ?\r\n" + "   AND IS_VALID = 'Y'\r\n";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { newKeypId, userId,
				DateKit.currentTime(), proSn, keypSn, moNumber, dataAuth });
	}



	@Override
	public void insertKeypSnLogInfo(String newKeypId, String dataAuth, String proSn, String keypSnOld,
			String keypSnNew, String moNumber, String userId) {

		String editSql = " INSERT INTO T_WIP_KEYP_INFO_LOG "
				+ "   (ID, DATA_AUTH,DEPT_ID,CREATE_USER, CREATE_TIME,PRO_SN,WORKSTATION_ID,WORKSTATION_SN, "
				+ " MO_NUMBER,PRODUCT_SIDE,MODEL_CODE_ID,KEYP_SN,ASSY_SEQ,ITEM_CODE_ID, KEYP_QTY, "
				+ " GROUP_CODE,GROUP_SEQ,GROUP_ID,ITEM_SOURCE,ITEM_TYPE,OPERATION_USER,KEYP_TIME, "
				+ " OPERATION_TYPE,MEMO, PRODUCT_STEP) "
				+ " SELECT F_C_GETNEWID(),?, T.DEPT_ID,?, ?,?,T.WORKSTATION_SN,T.WORKSTATION_ID, "
				+ " T.MO_NUMBER,T.PRODUCT_SIDE,T.MODEL_CODE_ID,?,T.ASSY_SEQ,T.ITEM_CODE_ID, "
				+ " T.KEYP_QTY,T.GROUP_CODE,T.GROUP_SEQ,T.GROUP_ID,T.ITEM_SOURCE,T.ITEM_TYPE, "
				+ "  ?,?,'4','', T.PRODUCT_STEP "
				+ "  FROM T_WIP_KEYP_INFO T "
				+ " WHERE T.PRO_SN = ? AND T.KEYP_SN = ? "
				+ "  AND T.MO_NUMBER = ?  AND T.DATA_AUTH = ? ";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { dataAuth, userId, DateKit.currentTime(), proSn, keypSnNew,
						userId, DateKit.currentTime(), proSn, keypSnOld, moNumber,
						dataAuth });
	}

	@Override
	public WipKeypInfo getKeypOldInfo(String proSn, String keypSn, String dataAuth) {
		IWrapper<WipKeypInfo> qWrapper = WrapperBuilder.create(WipKeypInfo.class);
		qWrapper.eq(WipKeypInfo::getProSn, proSn).eq(WipKeypInfo::getKeypSn, keypSn)
				.eq(WipKeypInfo::getDataAuth, dataAuth).eq(WipKeypInfo::getIsValid, "Y");
		return getJdbcDaoSupport().queryForBean(qWrapper);
	}

	@Override
	public Map<String, Object> checkKeypByPf(String dataAuth, String proSn, String keypSn, String workStationId,
			String workStationSn, String moNumber, String itemCode, String itemCodeId, String locale) {
		// 存储过程前5个为入参
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_KEYP_SN", keypSn);
		params.put("M_SN", proSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_LANG", locale);
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_ITEM_CODE", itemCode);
		params.put("M_ITEM_CODE_ID", itemCodeId);
		logger.info("SN检查存储过程", params); 
		Map<String, Object> result = getJdbcDaoSupport().executeProcedure("P_ASSY_CHECK_KEYP", params);
		logger.info("SN检查存储过程:"+StrKit.toString(result.get("RES")));
		return result;
	}

	@Override
	public void saveWipKeypScarpRecord(WipKeypScarpRecord keypScarpRecord) {
		getJdbcDaoSupport().insert(keypScarpRecord);
	}

	@Override
	public boolean isProFaiFail(String proSn, String dataAuth) {
		// zy 2023.08.09
		String sql = " SELECT COUNT(1)  " + "         FROM T_QM_FAI_SN_INFO T1 "
				+ "          JOIN T_QM_FAI_DOC_INFO T2 "
				+ "  ON T1.DOC_ID = T2.ID " + "  AND T2.DOC_STATUS = '4' " + " JOIN T_WIP_TRACKING T3 "
				+ " ON T3.PRO_SN = T1.PRO_SN " + " AND T1.DATA_AUTH = T3.DATA_AUTH  "
				+ " JOIN T_CO_TECHNICS_ROUTE_GROUP T4 " + " ON T4.ID =T3.GROUP_ID  " + " AND T2.QC_GROUP = T4.GROUP_ID "
				+ "  WHERE T1.PRO_SN = ?  " + "  AND T1.DATA_AUTH = ? " + " AND COALESCE(T1.IS_REPAIRED, 'N') <> 'Y' ";
		int count = getJdbcDaoSupport().queryForInt(sql, new Object[] { proSn, dataAuth });
		return count > 0;
	}

	@Override
	public CoTechnicsRouteGroup getRouteGroup(String techId, String repaireReflowGroup) {
		IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
		qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId).eq(CoTechnicsRouteGroup::getGroupId, repaireReflowGroup);
		return getJdbcDaoSupport().queryForBean(qWrapper);

	}

	@Override
	public CoTechnicsRouteGroup getRouteGroupByGroupCode(String techId, String groupCode) {
		IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
		qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId)
		.eq(CoTechnicsRouteGroup::getGroupCode, groupCode);
		List<CoTechnicsRouteGroup> routeGroups = getJdbcDaoSupport().queryForBeanList(qWrapper);
		
		return CollKit.isNotEmpty(routeGroups)? routeGroups.get(0):null;

	}

	@Override
	public List<CoTechnicsRouteGroup> getRefluxGroup(String proSn, String dataAuth) {

		String sql = " SELECT T5.ID ,T5.GROUP_CODE,T5.TECH_ID,T5.GROUP_SEQ,T5.GROUP_ID " + "  FROM T_QM_FAI_SN_INFO T1 "
				+ "  JOIN T_QM_FAI_DOC_INFO T2 " + "   ON T1.DOC_ID = T2.ID " + "  JOIN T_QM_FAI_SCHEME T3 "
				+ " ON T2.SCHEME_ID = T3.ID " + " JOIN T_WIP_TRACKING T4 " + " ON T1.PRO_SN = T4.PRO_SN "
				+ " AND T1.DATA_AUTH = T4.DATA_AUTH " + " JOIN T_CO_TECHNICS_ROUTE_GROUP T5 "
				+ " ON T5.TECH_ID = T4.TECH_ID " + " AND T5.GROUP_ID = T3.REPAIRE_REFLOW_GROUP "
				+ " WHERE T1.PRO_SN = ? " + " AND T1.IS_REPAIRED = 'N' " + "  AND T1.DATA_AUTH = ?   ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth }, CoTechnicsRouteGroup.class);
	}

	@Override
	public List<CoTechnicsRouteGroup> getRefluxGroup(String groupId, String proSn, String dataAuth) {
		String sql = " SELECT T2.SOURCE_ID AS ID,T4.GROUP_ID, T4.GROUP_CODE, T4.GROUP_SEQ,T3.TECH_ID "
				+ " FROM T_CO_TECHNICS_ROUTE_GROUP T3  " + "  LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T2 "
				+ " ON T2.TECH_ID = T3.TECH_ID " + " AND T2.SOURCE_ID = T3.ID "
				+ " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4 " + " ON T2.TECH_ID = T4.TECH_ID "
				+ "  AND T2.TARGET_ID = T4.ID " + "  WHERE T3.ID = ? " + "  AND T3.DATA_AUTH = ? ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { groupId, dataAuth },
				CoTechnicsRouteGroup.class);

	}

	@Override
	public List<CoTechnicsRouteGroup> getNextGroupByFai(String proSn, String groupCode, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T2.SOURCE_ID AS ID, T4.GROUP_ID,T4.GROUP_CODE,T4.GROUP_SEQ,T3.TECH_ID "
				+ " FROM T_CO_TECHNICS_ROUTE_GROUP T3 " + " LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T2 "
				+ " ON T2.TECH_ID = T3.TECH_ID " + "  AND T2.SOURCE_ID = T3.ID "
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4 " + " ON T2.TECH_ID = T4.TECH_ID "
				+ " AND T2.TARGET_ID = T4.ID " + " LEFT JOIN T_WIP_TRACKING T5 " + "  ON T3.ID = T5.GROUP_ID "
				+ " AND T3.TECH_ID = T5.TECH_ID " + " WHERE  " + " T5.PRO_SN = ? AND T2.PASS_RESULT = '0' "
				+ " AND T3.DATA_AUTH =?  ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth },
				CoTechnicsRouteGroup.class);
	}

	@Override
	public List<CoTechnicsRouteGroup> getFaiNextGroupByDefault(String proSn, String dataAuth) {
		String sql = " SELECT T2.SOURCE_ID AS ID, T4.GROUP_ID,T4.GROUP_CODE,T4.GROUP_SEQ,T3.TECH_ID "
				+ " FROM T_CO_TECHNICS_ROUTE_GROUP T3 " + " LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T2 "
				+ " ON T2.TECH_ID = T3.TECH_ID " + "  AND T2.SOURCE_ID = T3.ID "
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4 " + " ON T2.TECH_ID = T4.TECH_ID "
				+ " AND T2.TARGET_ID = T4.ID " + " LEFT JOIN T_WIP_TRACKING T5 " + "  ON T3.ID = T5.GROUP_ID "
				+ " AND T3.TECH_ID = T5.TECH_ID " + " WHERE  " + " T5.PRO_SN = ? " + " AND T3.DATA_AUTH =?  ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth }, CoTechnicsRouteGroup.class);
	}

	@Override
	public CoTechnicsRouteControl getNextGroupByRouteGroup(String techId, String groupId) {
		String sql = "   SELECT T2.TARGET_ID    FROM T_CO_TECHNICS_ROUTE_GROUP T "
				+ " LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T2      ON T.TECH_ID = T2.TECH_ID "
				+ " AND T.ID = T2.SOURCE_ID   WHERE T.TECH_ID = ? "
				+ "  AND T.ID = (SELECT T2.TARGET_ID    FROM T_CO_TECHNICS_ROUTE_GROUP T "
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T2      ON T.TECH_ID = T2.TECH_ID "
				+ " AND T.ID = T2.SOURCE_ID   WHERE T.TECH_ID = ?    AND T.ID =? "
				+ " AND T2.PASS_RESULT = '0')     AND T2.PASS_RESULT =? ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { techId, techId, groupId },
				CoTechnicsRouteControl.class);
	}

	@Override
	public CoArea getWorkStationGroup(String workStationId) {
		return getJdbcDaoSupport().find(workStationId, CoArea.class);

	}

	@Override
	public int checkFinishRepair(String snRelid, String dataAuth) {
		String sql = "";
		sql = "SELECT count(T.ID)\r\n" + "  FROM T_WIP_ERROR T\r\n" + "  LEFT JOIN T_WIP_TRACKING A\r\n"
				+ "    ON T.PRO_SN = A.PRO_SN\r\n" + "   AND T.DATA_AUTH = A.DATA_AUTH\r\n"
				+ " WHERE A.SN_RELID = ?\r\n" + "   AND T.DATA_AUTH = ?\r\n" + "   AND T.REPAIR_STATUS = '0'";
		return getJdbcDaoSupport().queryForInt(sql, new Object[] { snRelid, dataAuth });

	}

	@Override
	public void editFinishRepair(String snRelid, String userId, String dataAuth) {
		String editSql = " UPDATE T_WIP_ERROR\r\n" + "   SET REPAIR_STATUS = '2', EDIT_USER = ?, EDIT_TIME = ?\r\n"
				+ " WHERE PRO_SN IN\r\n" + "       (SELECT T.PRO_SN FROM T_WIP_TRACKING T WHERE T.SN_RELID = ?)\r\n"
				+ "   AND DATA_AUTH = ? ";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { userId, DateKit.currentTime(), snRelid, dataAuth });
	}

	@Override
	public void editScrapFlag(String snRelid, String userId) {
		String editSql = "UPDATE T_WIP_SN_SCARP_INFO SET SCARP_FLAG = '1', EDIT_USER = ?, EDIT_TIME = ?  \r\n"
				+ " WHERE EXISTS (SELECT 1 " + "          FROM T_WIP_TRACKING A\r\n"
				+ "         WHERE PRO_SN = A.PRO_SN\r\n" + "           AND DATA_AUTH = A.DATA_AUTH\r\n"
				+ "           AND A.SN_RELID = ?)";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { userId, DateKit.currentTime(), snRelid });
	}

	@Override
	public Map<String, Object> scSaveSnByProcedure(String dataAuth, String workStationId, String workStationSn,
			String proSn, String loginName, String moNumber, String sourceGroupId, String isInput, String local) {
		// 构建参数
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_SN", proSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_EMP", loginName);
		params.put("M_LANG", local);
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_IS_INPUT", isInput);
		params.put("M_NEXT_GROUP_ID", sourceGroupId);
		params.put("M_CUR_CMD_CODE", "SC001");
		try {
			logger.info("params::"+JsonKit.toJson(params));
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Map<String, Object> result = getJdbcDaoSupport().executeProcedure("P_SC_SAVE_SN_ACT", params);
		return result;
	}

	@Override
	public void editTrackingNextGroup(String snRelId, String dataAuth, String nextGroupCode, BigDecimal nextGroupSeq,
			String userId) {

		String editSql = "UPDATE T_WIP_TRACKING\r\n"
				+ "   SET NEXT_GROUP_CODE = ?, NEXT_GROUP_SEQ=?, EDIT_USER = ?, EDIT_TIME = ?\r\n"
				+ " WHERE SN_RELID  = ?\r\n";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { nextGroupCode, nextGroupSeq, userId, DateKit.currentTime(), snRelId });

	}

	@Override
	public int getNgQtyOfError(String proSn, String dataAuth) {
		String sql = "select t2.ID\r\n" + "  from t_wip_error t1\r\n" + "  left join t_wip_repair t2\r\n"
				+ "    on t1.id = t2.wr_id\r\n" + " where t1.pro_sn = ?\r\n" + "   and t2.data_auth = ?\r\n"
				+ "	 and t2.Repair_Result='0'";

		int count = getJdbcDaoSupport().queryForInt(sql, new Object[] { proSn, dataAuth });
		return count;

	}



	@Override
	public List<WipError> getStatusBeforeRepair(String proSn, String moNumber, String dataAuth, String repairStatus) {
		IWrapper<WipError> qWrapper = WrapperBuilder.create(WipError.class);
		qWrapper.eq(WipError::getMoNumber, moNumber).eq(WipError::getDataAuth, dataAuth)
				.eq(StrKit.isNotEmpty(repairStatus), WipError::getRepairStatus, repairStatus)
				.eq(WipError::getProSn, proSn);
		return getJdbcDaoSupport().queryForBeanList(qWrapper);
	}

	@Override
	public WipSnScarpInfo getWipSnScarpInfoInfo(String proSn, String dataAuth) {
		IWrapper<WipSnScarpInfo> qWrapper = WrapperBuilder.create(WipSnScarpInfo.class);
		qWrapper.eq(WipSnScarpInfo::getDataAuth, dataAuth).eq(WipSnScarpInfo::getProSn, proSn);
		return getJdbcDaoSupport().queryForBean(qWrapper);

	}

	@Override
	public void editRepairStatus(String proSn, String status, String dataAuth, String userId) {
		String editSql = "UPDATE T_WIP_TRACKING\r\n" + "   SET REPAIR_STATUS = ?,\r\n" + "       EDIT_USER  = ?,\r\n"
				+ "       EDIT_TIME  = ?\r\n" + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ?\r\n";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { status, userId, DateKit.currentTime(), proSn, dataAuth });
	}

	@Override
	public void editKeypIsValidStatus(String proSn, String moNumber, String status, String dataAuth, String userId) {
		String editSql = "UPDATE T_WIP_KEYP_INFO\r\n" + "   SET IS_VALID = 'Y', EDIT_USER = ?, EDIT_TIME = ?\r\n"
				+ " WHERE STATUS = ?\r\n" + "   AND PRO_SN = ?\r\n" + "   AND MO_NUMBER = ?\r\n"
				+ "   AND DATA_AUTH = ?\r\n";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { userId, DateKit.currentTime(), status, proSn, moNumber, dataAuth });

	}

	@Override
	public TrackingVo getTrackingVoInfo(String proSn, String dataAuth) {
		String sql = " SELECT T.*, T1.PARENT_SN\r\n" + "  FROM T_WIP_TRACKING T\r\n" + "  LEFT JOIN T_CO_AREA T1\r\n"
				+ "    ON T.WORK_STATIONID = T1.ID\r\n" + " WHERE T.PRO_SN = ?\r\n" + "   AND T.DATA_AUTH = ? ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { proSn, dataAuth }, TrackingVo.class);
	}

	@Override
	public void editProjectScrapQty(String id, BigDecimal scarpNum, String userId) {
		PmProjectBase projectBase = new PmProjectBase();
		projectBase.setId(id);
		projectBase.setEditTime(DateKit.currentTime());
		projectBase.setEditUser(userId);
		projectBase.setScrapQty(scarpNum);
		getJdbcDaoSupport().update(projectBase);
	}

	@Override
	public void editMoScrapQty(String moNumber, BigDecimal scarpNum, String dataAuth, String userId) {
		String editSql = "UPDATE T_PM_MO_BASE SET SCRAP_QTY =COALESCE(SCRAP_QTY,0)+?,EDIT_USER=?,EDIT_TIME=? WHERE MO_NUMBER =? AND DATA_AUTH=?  ";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { scarpNum, userId, DateKit.currentTime(),
						moNumber, dataAuth });

	}

	@Override
	public void editScrapFlag(String proSn, BigDecimal scarpNum, String dataAuth, String userId) {

		String editSql = "UPDATE T_WIP_TRACKING\r\n" + "   SET SCRAP_QTY  = ?,\r\n" + "       ERROR_FLAG = 3,\r\n"
				+ "       IS_SCRAP   = ? , REPAIR_STATUS = ?,\r\n" + "       EDIT_USER  = ?,\r\n"
				+ "       EDIT_TIME  = ?\r\n" + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ?\r\n";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { scarpNum, "Y", "3", userId, DateKit.currentTime(), proSn, dataAuth });
	}

	@Override
	public void editErrorStatusScarp(String status, String proSn, String dataAuth, String userId) {
		String editSql = "UPDATE T_WIP_ERROR SET REPAIR_STATUS=?,TEST_USER=?,TEST_TIME=?,EDIT_USER=?,EDIT_TIME=? WHERE PRO_SN=? AND DATA_AUTH=?";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { status, userId, DateKit.currentTime(), userId,
				DateKit.currentTime(), proSn, dataAuth });
	}

	@Override
	public void saveScarpInfo(WipSnScarpInfo scarpInfo) {
		getJdbcDaoSupport().insert(scarpInfo);
	}

	@Override
	public List<WipKeypScarpRecord> getWipKeypScarpRecord(String proSn, String moNumber, String dataAuth) {

		IWrapper<WipKeypScarpRecord> qWrapper = WrapperBuilder.create(WipKeypScarpRecord.class);
		qWrapper.eq(WipKeypScarpRecord::getDataAuth, dataAuth).eq(WipKeypScarpRecord::getProSn, proSn)
				.eq(WipKeypScarpRecord::getMoNumber, moNumber);
		return getJdbcDaoSupport().queryForBeanList(qWrapper);
	}

	@Override
	public void editKeypScarpInfo(List<Object[]> whereList) {
		String editSql = "UPDATE T_WIP_KEYP_INFO\r\n" + "     SET STATUS = ?, EDIT_USER = ?, EDIT_TIME = ?\r\n"
				+ "   WHERE KEYP_SN = ?\r\n" + "     AND PRO_SN = ?\r\n" + "     AND MO_NUMBER = ?\r\n"
				+ "     AND DATA_AUTH = ?";
		getJdbcDaoSupport().executeBatch(editSql, whereList);
	}

	@Override
	public List<MidGroupStatisticTemp> getGroupStatisticTemp(String snRelid) {
		IWrapper<MidGroupStatisticTemp> qWrapper = WrapperBuilder.create(MidGroupStatisticTemp.class);
		qWrapper.eq(MidGroupStatisticTemp::getSnRelid, snRelid);
		return getJdbcDaoSupport().queryForBeanList(qWrapper);
	}

	@Override
	public void editGroupScrapBySnRelid(String snRelid, BigDecimal scarpNum, String userId) {
		String editSql = " UPDATE T_MID_GROUP_STATISTIC_TEMP\r\n" + "             SET STATUS = 0,"
				+ "               SCRAP_QTY=COALESCE(SCRAP_QTY, 0) + ?, EDIT_USER = ?, EDIT_TIME = ? \r\n"
				+ "           WHERE  SN_RELID = ?";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { scarpNum, userId, DateKit.currentTime(), snRelid });
	}

	@Override
	public List<DetailErrorVo> getDetailErrorInfo(String id) {
		String sql = " SELECT T4.AREA_NAME,  T3.ERROR_REASON,T3.REASON_DESC,T5.VALUE REPAIR_WAY_NAME, "
				+ " T6.NAME DUTY_DEPT_NAME, CASE WHEN T3.REPAIR_RESULT = '1' THEN "
				+ " 'OK' WHEN T3.REPAIR_RESULT = '0' THEN 'NG' ELSE '' END REPAIR_RESULT_NAME, "
				+ " T7.ITEM_CODE ERROR_ITEM, T7.ITEM_NAME, T7.ITEM_SPEC,T3.MEMO,T3.ERROR_DUTY " + " FROM T_WIP_ERROR T2  "
				+ " LEFT JOIN T_WIP_REPAIR T3 " + " ON T3.WR_ID = T2.ID " + "  LEFT JOIN T_CO_AREA T4 "
				+ " ON T4.ID = T2.WORK_STATIONID " + " LEFT JOIN SY_DICT_VAL T5 " + " ON T5.DICT_CODE = 'REPAIR_WAY' "
				+ " AND T5.CODE = T3.REPAIR_WAY " + " LEFT JOIN SY_DEPT T6 " + " ON T6.ID = T3.DUTY_DEPT "
				+ " LEFT JOIN T_CO_ITEM T7 " + " ON T7.ID = T3.ERROR_ITEM_ID " + " WHERE T2.ID = ?  ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { id }, DetailErrorVo.class);
	}

	@Override
	public String checkRouteByProcedure(String dataAuth, String proSn, String workStationSn, String workStationId,
			String loginName, String locale) {
		// TODO Auto-generated method stub
		// 构建参数
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_SN", proSn);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_WORK_STATIONID", workStationId);
		// INOUT参数类型
		params.put("M_EMP", loginName);
		params.put("M_LANG", locale);
		Map<String, Object> result = getJdbcDaoSupport().executeProcedure("P_SC_CHECK_ROUTE", params);
		// 获取结果
		String res = String.valueOf(result.get("RES"));
		return res;
	}

	@Override
	public ProSnInfoVo getProSnInfo(String dataAuth, String proSn) {
		// TODO Auto-generated method stub
		String sql = " SELECT DISTINCT T.PRO_SN        AS MKEY, "
				+ " T.PRO_SN        AS VAL, T.MO_NUMBER,T1.ITEM_CODE AS MODEL_CODE, "
				+ " T5.AREA_SN,T.GROUP_CODE,T1.ITEM_NAME,T1.ITEM_SPEC,T5.AREA_NAME, "
				+ " T7.GROUP_NAME, T3.PRODUCT_SIDE,T8.MODEL_VER,T4.PRO_QTY,T3.MODEL_CODE_ID, "
				+ " T4.IS_SCRAP,T3.PRODUCT_STEP, T9.ID           NEXT_GROUP_ID, " + " T9.GROUP_CODE   NEXT_GROUP_CODE "
				+ " FROM T_WIP_TRACKING T4 " + " LEFT JOIN T_WIP_DETAIL A " + " ON A.PRO_SN = T4.PRO_SN "
				+ " AND A.DATA_AUTH = T4.DATA_AUTH " + " LEFT JOIN T_WIP_ERROR T " + " ON T.WD_ID = A.ID "
				+ " LEFT JOIN T_PM_MO_BASE T3  " + " ON T.MO_NUMBER = T3.MO_NUMBER "
				+ " AND T.DATA_AUTH = T3.DATA_AUTH  " + " LEFT JOIN T_CO_BOM T8 " + " ON T8.ID = T3.MODEL_CODE_ID "
				+ " LEFT JOIN T_CO_ITEM T1 " + " ON T1.ID = T8.ITEM_CODE_ID "
				+ " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2 " + " ON T2.GROUP_CODE = T.GROUP_CODE "
				+ " AND T2.TECH_ID = T4.TECH_ID " + " AND T2.DATA_AUTH = T.DATA_AUTH "
				+ " LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T6 " + " ON T6.SOURCE_ID = T2.ID "
				+ " AND T6.PASS_RESULT = '0' " + " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T9 "
				+ " ON T6.TARGET_ID = T9.ID " + " LEFT JOIN T_CO_AREA T5 " + " ON T3.AREA_ID = T5.ID "
				+ " LEFT JOIN T_CO_GROUP T7 " + " ON T.GROUP_CODE = T7.GROUP_CODE " + " AND T.DATA_AUTH = T7.DATA_AUTH "
				+ " WHERE T.PRO_SN = ? " + " AND T.DATA_AUTH = ? " + " AND T.REPAIR_STATUS<>'2' ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { proSn, dataAuth }, ProSnInfoVo.class);
	}

	public String getRuleIdByItemCode(String itemCode, String dataAuth) {

		String sql = "SELECT RULE_ID FROM T_CO_TECH_ITEM_RULE WHERE  ITEM_CODE_ID = (SELECT ID FROM  T_CO_ITEM WHERE ITEM_CODE = ? AND DATA_AUTH = ?)";
		String RuleId = ServiceFacade.getDaoSupport().queryForObject(sql, new Object[] { itemCode, dataAuth },
				String.class);
		return RuleId;
	}

	@Override
	public List<ViewRepairWorkstation> getViewRepWorkInfoByUserIdAndDataAuth(String dataAuth, String userId) {
		String sql = "SELECT  \"viewRepairWorkstation\".MKEY AS MKEY,\"viewRepairWorkstation\".VAL AS VAL,\"viewRepairWorkstation\".AREA_SN AS AREASN,\"viewRepairWorkstation\".PARENT_SN AS PARENTSN,\"viewRepairWorkstation\".AREA_NAME AS AREANAME,\"viewRepairWorkstation\".GROUP_CODE AS GROUPCODE,\"viewRepairWorkstation\".GROUP_NAME AS GROUPNAME,\"viewRepairWorkstation\".DATA_AUTH AS DATAAUTH FROM (SELECT T.ID          AS MKEY,\r\n"
				+
				"       T.AREA_NAME   AS VAL,\r\n" +
				"       T.AREA_SN,\r\n" +
				"       T.PARENT_SN,\r\n" +
				"       T2.AREA_NAME,\r\n" +
				"       T.GROUP_CODE,\r\n" +
				"       T1.GROUP_NAME，\r\n" +
				"       T.DATA_AUTH\r\n" +
				"  FROM T_CO_AREA T\r\n" +
				"  LEFT JOIN T_CO_GROUP T1\r\n" +
				"    ON T.GROUP_CODE = T1.GROUP_CODE\r\n" +
				"   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
				"  LEFT JOIN T_CO_AREA T2\r\n" +
				"    ON T.PARENT_SN = T2.AREA_SN\r\n" +
				"   AND T2.AREA_TYPE = '1'\r\n" +
				"   AND T2.DATA_AUTH = T.DATA_AUTH\r\n" +
				" INNER JOIN T_CO_USER_WORK T3\r\n" +
				"    ON T3.WORK_CODE = T.AREA_SN\r\n" +
				"   AND T3.DATA_AUTH = T.DATA_AUTH\r\n" +
				" INNER JOIN T_CO_USER_COMPETENCE T4\r\n" +
				"    ON T4.ID = T3.COMPETENCE_ID\r\n" +
				"   AND T4.PERMISSION_TYPE = '1'\r\n" +
				"   AND T4.DATA_AUTH = T.DATA_AUTH\r\n" +
				" INNER JOIN SY_USER T5\r\n" +
				"    ON T5.ID = T4.USER_ID\r\n" +
				" WHERE T.AREA_TYPE = '2'\r\n" +
				"   AND T.IS_VALID = 'Y'\r\n" +
				"   AND T1.GROUP_TYPE = '3'\r\n" +
				"   AND (SELECT COUNT(T6.ID)\r\n" +
				"          FROM T_CO_USER_WORK T6\r\n" +
				"         INNER JOIN T_CO_USER_COMPETENCE T7\r\n" +
				"            ON T7.ID = T6.COMPETENCE_ID\r\n" +
				"           AND T7.DATA_AUTH = T.DATA_AUTH\r\n" +
				"           AND T7.PERMISSION_TYPE = '1'\r\n" +
				"         WHERE T6.WORK_CODE = T.AREA_SN\r\n" +
				"           AND T6.DATA_AUTH = T.DATA_AUTH) > 0\r\n" +
				"   AND T5.ID = ? \r\n" +
				"UNION\r\n" +
				"SELECT T.ID          AS MKEY,\r\n" +
				"       T.AREA_NAME   AS VAL,\r\n" +
				"       T.AREA_SN,\r\n" +
				"       T.PARENT_SN,\r\n" +
				"       T2.AREA_NAME,\r\n" +
				"       T.GROUP_CODE,\r\n" +
				"       T1.GROUP_NAME,\r\n" +
				"       T.DATA_AUTH\r\n" +
				"  FROM T_CO_AREA T\r\n" +
				"  LEFT JOIN T_CO_GROUP T1\r\n" +
				"    ON T.GROUP_CODE = T1.GROUP_CODE\r\n" +
				"   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
				"  LEFT JOIN T_CO_AREA T2\r\n" +
				"    ON T.PARENT_SN = T2.AREA_SN\r\n" +
				"   AND T2.AREA_TYPE = '1'\r\n" +
				"   AND T2.DATA_AUTH = T.DATA_AUTH\r\n" +
				" WHERE T.AREA_TYPE = '2'\r\n" +
				"   AND T.IS_VALID = 'Y'\r\n" +
				"   AND T1.GROUP_TYPE = '3'\r\n" +
				"   AND (SELECT COUNT(T6.ID)\r\n" +
				"          FROM T_CO_USER_WORK T6\r\n" +
				"         INNER JOIN T_CO_USER_COMPETENCE T7\r\n" +
				"            ON T7.ID = T6.COMPETENCE_ID\r\n" +
				"           AND T7.DATA_AUTH = T.DATA_AUTH\r\n" +
				"           AND T7.PERMISSION_TYPE = '1'\r\n" +
				"         WHERE T6.WORK_CODE = T.AREA_SN\r\n" +
				"           AND T6.DATA_AUTH = T.DATA_AUTH) = 0\r\n" +
				") \"viewRepairWorkstation\" WHERE \"viewRepairWorkstation\".DATA_AUTH = ?";
		List<ViewRepairWorkstation> resList = ServiceFacade.getDaoSupport().queryForBeanList(sql,
				new Object[] { userId, dataAuth }, ViewRepairWorkstation.class);
		return resList;
	}

	@Override
	public CoArea getParentSnById(String workStationId, String dataAuth) {
		// TODO Auto-generated method stub
		CoArea res = ServiceFacade.getDaoSupport().queryForBean(WrapperBuilder.create(CoArea.class)
				.eq(CoArea::getId, workStationId)
				.eq(CoArea::getDataAuth, dataAuth));

		return res;
	}

	@Override
	public Map<String, Object> getItemCodeRule(String proSn, String dataAuth) {
		String queryItemCodeRuleSqlString = "SELECT\r\n" +
				"	T3.ITEM_CODE ,T4.RULE_ID,T4.IS_ENABLED\r\n" +
				"FROM\r\n" +
				"	T_WIP_ERROR T\r\n" +
				"	LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER \r\n" +
				"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
				"	LEFT JOIN T_CO_BOM T2 ON T2.ID = T1.MODEL_CODE_ID\r\n" +
				"	LEFT JOIN T_CO_ITEM T3 ON T3.ID = T2.ITEM_CODE_ID\r\n" +
				"	LEFT JOIN T_CO_TECH_ITEM_RULE T4 ON T4.ITEM_CODE_ID = T3.ID\r\n" +
				"WHERE\r\n" +
				"	T.REPAIR_STATUS != '2' \r\n" +
				"	AND ROWNUM < 2\r\n" +
				"	AND T.PRO_SN = ?\r\n" +
				"	AND T.DATA_AUTH = ?";
		Map<String, Object> itemCodeRuleMap = getJdbcDaoSupport().queryForMap(queryItemCodeRuleSqlString,
				new Object[] { proSn, dataAuth });
		return itemCodeRuleMap;
	}

	@Override
	public String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule) {
		// TODO Auto-generated method stub
		String proc = "P_C_CHECK_SN_RULE";
		// 序号1,3,4,5,6为入参
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, dataAuth);
		inArgIndexValueMap.put(2, itemSn);
		inArgIndexValueMap.put(3, checkSnRule);
		inArgIndexValueMap.put(4, "zh_CN");

		// 序号2为出参
		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
		outIndexTypeMap.put(5, Types.VARCHAR);
		outIndexTypeMap.put(6, Types.VARCHAR);
		outIndexTypeMap.put(7, Types.VARCHAR);
		outIndexTypeMap.put(8, Types.VARCHAR);
		outIndexTypeMap.put(9, Types.VARCHAR);
		outIndexTypeMap.put(10, Types.VARCHAR);
		outIndexTypeMap.put(11, Types.VARCHAR);
		outIndexTypeMap.put(12, Types.VARCHAR);
		outIndexTypeMap.put(13, Types.VARCHAR);
		outIndexTypeMap.put(14, Types.VARCHAR);
		outIndexTypeMap.put(15, Types.VARCHAR);
		outIndexTypeMap.put(16, Types.VARCHAR);
		outIndexTypeMap.put(17, Types.VARCHAR);
		Object[] result = ServiceFacade.getDaoSupport().executeProcedure(proc, inArgIndexValueMap, outIndexTypeMap);
		String res = (String) result[result.length - 1]; // 结果
		return res;
	}

	@Override
	public boolean checkSnForIsValid(String keypSnNew, String dataAuth) {
		// return false;
		String checkSnForIsValidSqlString = "	\r\n" +
				"SELECT\r\n" +
				"	COUNT(1)\r\n" +
				"FROM\r\n" +
				"	T_WIP_KEYP_INFO\r\n" +
				"WHERE\r\n" +
				"	KEYP_SN = ?\r\n" +
				"	AND DATA_AUTH = ?\r\n" +
				"	AND IS_VALID = 'Y'";
		int res = getJdbcDaoSupport().queryForInt(checkSnForIsValidSqlString, new Object[] { keypSnNew, dataAuth });
		if (res > 0) {
			return true;
		} else {
			return false;
		}
	}
	@Override
	public CoArea getCoAreaByWorkStationSn(String workStationSn, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoArea> wrapper = WrapperBuilder.create(CoArea.class);
		wrapper.eq(CoArea::getAreaSn, workStationSn).eq(CoArea::getDataAuth, dataAuth);
		CoArea coArea = ServiceFacade.getDaoSupport().queryForBean(wrapper);
		return coArea;
	}
	
	@Override
	public void editRepairStatusAndErrorFlag(String proSn, String status, String dataAuth, String userId,
			String errorFlag) {
		// TODO Auto-generated method stub
		String editSql = "UPDATE T_WIP_TRACKING\r\n" + "   SET REPAIR_STATUS = ?, EDIT_USER  = ?,\r\n"
				+ "       EDIT_TIME  = ?,ERROR_FLAG=? \r\n" + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ?\r\n";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { status, userId, DateKit.currentTime(), errorFlag, proSn, dataAuth });
		
	}
	
	@Override
	public ProductVo getWipWipTrackingById(String dataId) {
		// TODO Auto-generated method stub
		String sql="SELECT T3.ITEM_CODE    MODEL_CODE,\r\n" + 
				"       T3.ITEM_NAME,\r\n" + 
				"       T3.ITEM_SPEC,\r\n" + 
				"       T4.GROUP_NAME,T4.GROUP_CODE,T7.AREA_NAME\r\n" + 
				"FROM T_WIP_TRACKING T1\r\n" + 
				"LEFT JOIN T_CO_BOM T2\r\n" + 
				"  ON T1.MODEL_CODE_ID =T2.ID\r\n" + 
				"LEFT JOIN T_CO_ITEM T3 \r\n" + 
				"  ON T2.ITEM_CODE_ID=T3.ID\r\n" + 
				"LEFT JOIN T_CO_GROUP T4\r\n" + 
				"  ON T1.GROUP_CODE=T4.GROUP_CODE\r\n" + 
				"  AND T1.DATA_AUTH=T4.DATA_AUTH\r\n" + 
				"LEFT JOIN T_PM_MO_BASE T5\r\n" + 
				"  ON T1.MO_NUMBER= T5.MO_NUMBER\r\n" + 
				"  AND T1.DATA_AUTH=T5.DATA_AUTH\r\n" + 
				"LEFT JOIN T_CO_AREA T7\r\n" + 
				"   ON T5.AREA_ID=T7.ID\r\n" + 
				"WHERE T1.ID= ? AND T7.Area_Name is not null ";
		List<ProductVo> productVos = getJdbcDaoSupport().queryForBeanList(sql, new Object[] { dataId }, ProductVo.class);
		return productVos.get(0);
	}

	@Override
	public List<CoTechnicsRouteGroup> getFaiNextGroupByTricking(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T7.GROUP_CODE,T7.GROUP_SEQ,T7.ID,T7.GROUP_ID " + " FROM T_CO_TECHNICS_ROUTE_GROUP T3 "
				+ " LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T2 " + " ON T2.TECH_ID = T3.TECH_ID AND T2.SOURCE_ID = T3.ID "
				+ " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4 " + " ON T2.TECH_ID = T4.TECH_ID AND T2.TARGET_ID = T4.ID "
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T6 "
				+ " ON T4.TECH_ID = T6.TECH_ID AND T6.SOURCE_ID = T4.ID " + " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T7 "
				+ " ON T6.TECH_ID = T7.TECH_ID AND T6.TARGET_ID = T7.ID " + " LEFT JOIN T_WIP_TRACKING T5 "
				+ " ON T3.ID = T5.GROUP_ID  AND T3.TECH_ID = T5.TECH_ID "
				+ " WHERE T5.PRO_SN = ?  AND T2.PASS_RESULT = '0' " + " AND T3.DATA_AUTH = ? ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { proSn, dataAuth }, CoTechnicsRouteGroup.class);
	}


}
