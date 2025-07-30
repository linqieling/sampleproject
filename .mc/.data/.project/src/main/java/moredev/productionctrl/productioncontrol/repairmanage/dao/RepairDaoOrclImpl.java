package moredev.productionctrl.productioncontrol.repairmanage.dao;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.OracleCondition;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.FqcBackConfigVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProductVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteControl;

@Repository
@Conditional(OracleCondition.class)
public class RepairDaoOrclImpl extends RepairDaoImpl {
	@Override
	public CoItem getMidSpotItemInfo(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T1.ID,T1.ITEM_CODE,T1.ITEM_NAME,T1.ITEM_SPEC " + "  FROM T_MID_SPOT_ITEM_INFO T "
				+ " LEFT JOIN T_CO_ITEM T1  " + "  ON T1.ID = T.ITEM_CODE_ID " + " INNER JOIN (SELECT * "
				+ " FROM (SELECT T2.DATA_AUTH, T2.ITEM_SN, T2.ACTION_TYPE " + "    FROM T_WIP_STATION_ITEM T2 "
				+ "    WHERE T2.ITEM_SN =? " + "  AND T2.DATA_AUTH = ? " + "     ORDER BY T2.CREATE_TIME DESC) "
				+ " WHERE ROWNUM = 1 " + "    AND ACTION_TYPE <> 0) T3 " + "  ON T3.DATA_AUTH = T.DATA_AUTH "
				+ "  AND T3.ITEM_SN = T.ITEM_SN ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { itemSn, dataAuth }, CoItem.class);
	}

	@Override
	public boolean isProFqcFail(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String errorSql = "SELECT count(*)\r\n" + "  FROM (SELECT *\r\n" + "          FROM (SELECT T.*\r\n"
				+ "                  FROM T_WIP_ERROR T\r\n" + "                 WHERE T.PRO_SN = ?\r\n"
				+ "                   AND T.DATA_AUTH = ?\r\n" + "                 ORDER BY T.CREATE_TIME DESC)\r\n"
				+ "         WHERE ROWNUM = 1) TA1\r\n" + " WHERE TA1.ERROR_SOURCE = '3'";
		int count = getJdbcDaoSupport().queryForInt(errorSql, new Object[] { proSn, dataAuth });
		return count > 0;
	}

	@Override
	public FqcBackConfigVo getFqcBackConfig(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT TA2.DOC_NO,TA2.SCHEME_ID,TA2.GROUP_CODE,TA3.REPAIRE_REFLOW_GROUP  " + "  FROM (SELECT *  "
				+ " FROM (SELECT T.*   " + "  FROM T_QM_INSPECT_PARENT_INFO T   " + " WHERE T.ITEM_SN = ? "
				+ " AND T.DATA_AUTH = ? " + " ORDER BY T.CREATE_TIME DESC) " + " WHERE ROWNUM = 1) TA1  "
				+ " LEFT JOIN T_QM_INSPECT_INFO TA2 " + " ON TA1.DOC_ID = TA2.ID  " + " LEFT JOIN T_QM_FQC_SCHEME TA3  "
				+ "  ON TA2.SCHEME_ID = TA3.ID  ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { proSn, dataAuth }, FqcBackConfigVo.class);
	}

	@Override
	public WipTracking getTrackIngInfoOne(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "  SELECT *  " + " FROM (SELECT  T.*  " + " FROM T_WIP_TRACKING T  "
				+ " LEFT JOIN T_WIP_DETAIL T2  " + " ON T.ID = T2.WT_ID  " + " LEFT JOIN T_CO_AREA T1  "
				+ "  ON T.WORK_STATIONID = T1.ID  " + " WHERE T.PRO_SN =?  " + "  AND T.DATA_AUTH =?   "
				+ " ORDER BY T2.CREATE_TIME DESC) A  " + "  WHERE ROWNUM = 1   ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { proSn, dataAuth }, WipTracking.class);
	}

	@Override
	public void editMidGroupScrapQty(String moNumber, String parentSn, String groupId, BigDecimal scarpNum,
			String dataAuth, String userId) {
		// TODO Auto-generated method stub
		String editSql = "UPDATE T_MID_GROUP_STATISTIC T\r\n"
				+ "   SET SCRAP_QTY = COALESCE(SCRAP_QTY, 0) + ?, EDIT_USER = ?, EDIT_TIME = ?\r\n"
				+ " WHERE ID = (SELECT T2.ID\r\n" + "               FROM (SELECT *\r\n"
				+ "                       FROM T_MID_GROUP_STATISTIC T1\r\n"
				+ "                      WHERE T1.MO_NUMBER = ?\r\n" + "                        AND T1.AREA_SN = ?\r\n"
				+ "                        AND T1.GROUP_ID = ?\r\n" + "                        AND T1.DATA_AUTH = ?\r\n"
				+ "                      ORDER BY T1.CREATE_TIME DESC) T2" + "               WHERE ROWNUM= 1) ";
		getJdbcDaoSupport().executeSQL(editSql,
				new Object[] { scarpNum, userId, DateKit.currentTime(), moNumber, parentSn, groupId, dataAuth });
	}

	@Override
	public ProductVo getProductInfoById(String dataId, String groupCode) {
//		String sql = " SELECT DISTINCT T.PRO_SN, T.MO_NUMBER, T1.ITEM_CODE, T5.AREA_SN, "
//				+ "  T.GROUP_CODE, T1.ITEM_NAME, T1.ITEM_SPEC, T5.AREA_NAME, T7.GROUP_NAME, "
//				+ "  T3.PRODUCT_SIDE, B.MODEL_VER, T4.PRO_QTY, T4.IS_SCRAP,  T3.PRODUCT_STEP, "
//				+ "  T9.ID           GROUP_ID,B.ID AS MODEL_CODE_ID " + " FROM T_WIP_TRACKING T4 "
//				+ " LEFT JOIN T_WIP_DETAIL A "
//				+ "  ON A.PRO_SN = T4.PRO_SN " + "  AND A.DATA_AUTH = T4.DATA_AUTH " + " LEFT JOIN T_WIP_ERROR T "
//				+ "  ON T.WD_ID = A.ID " + " LEFT JOIN T_PM_MO_BASE T3 " + " ON T.MO_NUMBER = T3.MO_NUMBER "
//				+ " AND T.DATA_AUTH = T3.DATA_AUTH " + " LEFT JOIN T_CO_BOM B  " + " ON B.ID =  T3.MODEL_CODE_ID "
//				+ " LEFT JOIN T_CO_ITEM T1 " + " ON T1.ID = B.ITEM_CODE_ID "
//				+ " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2 " + " ON T2.GROUP_CODE = T.GROUP_CODE "
//				+ " AND T2.DATA_AUTH = T.DATA_AUTH " + " LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T6 "
//				+ " ON T6.SOURCE_ID = T2.ID " + " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T9 " + " ON T6.TARGET_ID = T9.ID "
//				+ " AND T3.TECH_ID = T9.TECH_ID " + " LEFT JOIN T_CO_AREA T5 " + "  ON T3.AREA_ID = T5.ID "
//				+ " LEFT JOIN T_CO_GROUP T7 " + "  ON T.GROUP_CODE = T7.GROUP_CODE "
//				+ " AND T.DATA_AUTH = T7.DATA_AUTH " + " WHERE T.REPAIR_STATUS != '2' 	"
//				+ " AND T4.REPAIR_STATUS != '4' " + " AND (T.IS_MISTAKE = 'N' OR T.IS_MISTAKE IS NULL) "
//				+ " AND (T4.IS_SCRAP = 'N' OR T4.IS_SCRAP IS NULL) " + " AND T9.GROUP_CODE = ? " + " AND T4.ID = ? ";
//		return getJdbcDaoSupport().queryForBean(sql, new Object[] { groupCode, dataId }, ProductVo.class);
		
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
		return getJdbcDaoSupport().queryForBean(sql, new Object[] {dataId }, ProductVo.class);
	}

	@Override
	public Map<String, Object> getItemCodeRule(String keypSnOld, String dataAuth) {
//		String queryItemCodeRuleSqlString = "SELECT\r\n" + 
//				"	T3.ITEM_CODE ,T4.RULE_ID,T4.IS_ENABLED\r\n" + 
//				"FROM\r\n" + 
//				"	T_WIP_ERROR T\r\n" + 
//				"	LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER \r\n" + 
//				"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
//				"	LEFT JOIN T_CO_BOM T2 ON T2.ID = T1.MODEL_CODE_ID\r\n" + 
//				"	LEFT JOIN T_CO_ITEM T3 ON T3.ID = T2.ITEM_CODE_ID\r\n" + 
//				"	LEFT JOIN T_CO_TECH_ITEM_RULE T4 ON T4.ITEM_CODE_ID = T3.ID\r\n" + 
//				"WHERE\r\n" + 
//				"	T.REPAIR_STATUS != '2' \r\n" + 
//				"	AND ROWNUM < 2\r\n" + 
//				"	AND T.PRO_SN = ?\r\n" + 
//				"	AND T.DATA_AUTH = ?";
		String queryItemCodeRuleSqlString="	\r\n" + 
				"SELECT\r\n" + 
				"	DISTINCT \r\n" +
				"	T1.ITEM_CODE ,\r\n" + 
				"	T3.RULE_ID,\r\n" + 
				"	T3.IS_ENABLED\r\n" + 
				"FROM\r\n" + 
				"	T_CO_ITEM T1\r\n" + 
				"LEFT JOIN T_WIP_KEYP_INFO T2 ON\r\n" + 
				"	T2.ITEM_CODE_ID = T1.ID\r\n" + 
				"LEFT JOIN T_CO_TECH_ITEM_RULE T3 ON\r\n" + 
				"	T3.ITEM_CODE_ID = T1.ID\r\n" + 
				"WHERE\r\n" + 
				"	T3.IS_ENABLED = 'Y'\r\n" + 
				"	AND\r\n"+
				"	T2.KEYP_SN = ?\r\n" + 
				"	AND \r\n" + 
				"	T1.DATA_AUTH = ?";
		Map<String,Object> itemCodeRuleMap = getJdbcDaoSupport().queryForMap(queryItemCodeRuleSqlString, new Object[] {keypSnOld, dataAuth});
		return itemCodeRuleMap;
	}

	@Override
	public String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule) {
		// TODO Auto-generated method stub
		String proc = "P_C_CHECK_SN_RULE";
	    //序号1,3,4,5,6为入参
	    Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
	    inArgIndexValueMap.put(1,dataAuth);
	    inArgIndexValueMap.put(2, itemSn);
	    inArgIndexValueMap.put(3, checkSnRule);
	    inArgIndexValueMap.put(4, "zh_CN");

	    //序号2为出参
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
	    String res = (String) result[result.length-1]; // 结果
		return res;
	}
	
	@Override
	public CoTechnicsRouteControl getNextGroup(String techId, String groupId) {
		String sql = " SELECT T2.TARGET_ID\r\n" + "  FROM T_CO_TECHNICS_ROUTE_GROUP T\r\n"
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T2\r\n" + "    ON T.TECH_ID = T2.TECH_ID\r\n"
				+ "   AND T.ID = T2.SOURCE_ID\r\n" + " WHERE T.TECH_ID = ?\r\n"
				+ "   AND T.ID = ?\r\n AND T2.PASS_RESULT='1' AND ROWNUM = 1 ";
		return getJdbcDaoSupport().queryForBean(sql, new Object[] { techId, groupId }, CoTechnicsRouteControl.class);
	}

	@Override
	public void editTrackingRepairStatusAndErrorFlag(String status, String snRelid, String dataAuth,
			BigDecimal qcStatus) {
		String editSql = "";
		if (qcStatus.compareTo(new BigDecimal(0)) == 0) {
			editSql = "UPDATE T_WIP_TRACKING t SET REPAIR_STATUS=?,ERROR_FLAG=?,NG_QTY=0,REPAIR_QTY = NVL(REPAIR_QTY,0)+1  WHERE SN_RELID=? AND DATA_AUTH=? AND EXISTS((SELECT *\r\n"
					+ "                FROM T_WIP_ERROR T1\r\n" + "               WHERE T.PRO_SN = T1.PRO_SN\r\n"
					+ "                 AND T1.DATA_AUTH = T.DATA_AUTH)) ";

		} else {
			editSql = "UPDATE T_WIP_TRACKING t SET REPAIR_STATUS=?,ERROR_FLAG=?,REPAIR_QTY = NVL(REPAIR_QTY,0)+1 WHERE SN_RELID=? AND DATA_AUTH=? AND EXISTS((SELECT *\r\n"
					+ "                FROM T_WIP_ERROR T1\r\n" + "               WHERE T.PRO_SN = T1.PRO_SN\r\n"
					+ "                 AND T1.DATA_AUTH = T.DATA_AUTH)) ";
		}
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { status, qcStatus, snRelid, dataAuth });

	}

	@Override
	public void editGroupStatisticScarpQty(String moNumber, String groupId, String dataAuth) {
		// TODO Auto-generated method stub
		String editSql = " UPDATE T_MID_GROUP_STATISTIC SET SCRAP_QTY = NVL(SCRAP_QTY,0)+1 "
				+ " WHERE  MO_NUMBER = ? " + " AND GROUP_ID = ?  AND DATA_AUTH = ? ";

		getJdbcDaoSupport().executeSQL(editSql, new Object[] { moNumber, groupId, dataAuth });
	}

	@Override
	public void insertKeypSnInfo(String newKeypId, String dataAuth, String proSn, String keypSnOld, String keypSnNew,
			String moNumber, String userId) {

		// zy 2023.08.07 根据sn是否在产品在制表中存在来生成物料来源（ITEM_SOURCE）
		int itemSource = 0;
		String isExsitSql = "SELECT\r\n" + "	COUNT(1)\r\n" + "FROM\r\n" + "	T_WIP_TRACKING\r\n" + "WHERE\r\n"
				+ "	PRO_SN = ?";
		int count = getJdbcDaoSupport().queryForInt(isExsitSql, keypSnNew);
		if (count == 0) {
			itemSource = 1;
		} else {
			itemSource = 2;
		}

		String editSql = " INSERT INTO T_WIP_KEYP_INFO (ID,DEPT_ID,CREATE_USER,CREATE_TIME, "
				+ " DATA_AUTH,AREA_ID,MO_NUMBER,MODEL_CODE_ID,KEYP_SN,PRODUCT_SIDE, "
				+ " PRO_SN,ITEM_CODE_ID,ASSY_SEQ,KEYP_QTY,KEYP_TYPE,WORKSTATION_SN, "
				+ " GROUP_CODE,GROUP_SEQ,OPERATION_USER,KEYP_TIME,IS_VALID, "
				+ " WORKSTATION_ID,GROUP_ID,ITEM_SOURCE,ITEM_TYPE,STATUS, " + " REPLACE_ID,MEMO,PRODUCT_STEP) "
				+ " SELECT DISTINCT ?,T.DEPT_ID,?,?,?,T.AREA_ID,T.MO_NUMBER, "
				+ " T.MODEL_CODE_ID,?,T.PRODUCT_SIDE,T.PRO_SN,T.ITEM_CODE_ID, "
				+ " T.ASSY_SEQ,T.KEYP_QTY,T.KEYP_TYPE,T.WORKSTATION_SN, "
				+ " T.GROUP_CODE,T.GROUP_SEQ,T.OPERATION_USER,T.KEYP_TIME, "
				+ " 'Y',T.WORKSTATION_ID,T.GROUP_ID,?,T.ITEM_TYPE, " + " '4','',T.MEMO,T.PRODUCT_STEP "
				+ " FROM T_WIP_KEYP_INFO T " + " WHERE T.PRO_SN = ? AND T.KEYP_SN = ? "
				+ " AND T.MO_NUMBER = ? AND T.DATA_AUTH = ? AND T.IS_VALID = 'Y'";
		getJdbcDaoSupport().executeSQL(editSql, new Object[] { newKeypId, userId, DateKit.currentTime(), dataAuth,
				keypSnNew, itemSource, proSn, keypSnOld, moNumber, dataAuth });
	}

//	@Override
//	public boolean checkSnForIsValid(String keypSnNew, String dataAuth) {
//		String checkSnForIsValidSqlString="	\r\n" + 
//				"SELECT\r\n" + 
//				"	COUNT(1)\r\n" + 
//				"FROM\r\n" + 
//				"	T_WIP_KEYP_INFO\r\n" + 
//				"WHERE\r\n" + 
//				"	KEYP_SN = ?\r\n" + 
//				"	AND DATA_AUTH = ?\r\n" + 
//				"	AND IS_VALID = 'Y'";
//		int res = getJdbcDaoSupport().queryForInt(checkSnForIsValidSqlString, new Object[] {keypSnNew, dataAuth});
//		if (res > 0) {
//			return true;
//		} else {
//			return false;
//		}
//	}
}
