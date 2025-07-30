package moredev.datacenter.production.dao;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.druid.util.StringUtils;
import com.martiansoftware.jsap.ParseException;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.MapKit;
import com.more.fw.sdk.ServiceFacade;



public class CountPrCommonDao {
	private static final Logger log = LoggerFactory.getLogger(CountPrCommonDao.class);
	public static List<Map<String, Object>> getListPrData(String dataAuthParam,String userId,String flag,String sum,String areaSn,String modelCode,String projectNo, String beginDate, String endDate) throws ParseException{
		String groupSql = "";
		String sql = "";
		if ("1".equals(sum)) {
			sql = "SELECT\r\n" + 
					"	TO_CHAR(MAX(BEGIN_TIME), 'YYYY-MM-DD HH24:MI:SS') AS BEGIN_TIME,\r\n" + 
					"	SUM_CHECK,\r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
					"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
					"	T3.GROUP_CODE\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
					"FROM\r\n" + 
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		A.BEGIN_TIME,\r\n" + 
					"		A.SUM_CHECK,\r\n" + 
					"		A.AREA_SN,\r\n" + 
					"		A.MO_NUMBER,\r\n" + 
					"		A.PRO_SN,\r\n" + 
					"		B.PRO_QTY,\r\n" + 
					"		B.GROUP_CODE,\r\n" + 
					"		B.IS_SCRAP,\r\n" + 
					"		B.ERROR_FLAG\r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT \r\n" + 
					"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					"			MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
					"			T3.AREA_SN,\r\n" + 
					"			T1.MO_NUMBER,\r\n" + 
					"			T1.PRO_SN,\r\n" + 
					"			T1.ID\r\n" + 
					"		FROM T_WIP_DETAIL T1\r\n" + 
					"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
					"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
					"			T2.AREA_ID = T3.ID\r\n" + 
					"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
					"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
					"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
					"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
					"		WHERE\r\n" + 
					"			1 = 1";
			groupSql = "GROUP BY\r\n" + 
					"			T3.AREA_SN,\r\n" + 
					"			T1.MO_NUMBER,\r\n" + 
					"			T1.PRO_SN,\r\n" + 
					"			T1.ID,\r\n" + 
					"			T1.IN_TIME) A\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"		SELECT\r\n" + 
					"			T.ID,\r\n" + 
					"			       T.PRO_SN,\r\n" + 
					"			       T.PRO_QTY,\r\n" + 
					"			       T.GROUP_CODE,\r\n" + 
					"			       T.MO_NUMBER,\r\n" + 
					"			       T.ERROR_FLAG,\r\n" + 
					"			       TWT.IS_SCRAP,\r\n" + 
					"			       T10.PROJECT_NO,\r\n" + 
					"			       T.IN_TIME\r\n" + 
					"		FROM\r\n" + 
					"			T_WIP_DETAIL T\r\n" + 
					"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
					"				ON\r\n" + 
					"			T10.ID = T.PROJECT_ID "+ 
					"LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
					"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
					"		B.ID = A.ID ) C GROUP BY AREA_SN,MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK) WIP\r\n" + 
					"WHERE GROUP_CODE IS NOT NULL \r\n" + 
					"GROUP BY\r\n" + 
					"	SUM_CHECK, AREA_SN";
		} else if ("2".equals(sum)) {
			sql = "SELECT\r\n" + 
					"	TO_CHAR(MAX(BEGIN_TIME), 'YYYY-MM-DD HH24:MI:SS') AS BEGIN_TIME,\r\n" + 
					"	SUM_CHECK,\r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
					"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
					"	T3.GROUP_CODE\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
					"FROM\r\n" + 
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		A.BEGIN_TIME,\r\n" + 
					"		A.SUM_CHECK,\r\n" + 
					"		A.MO_NUMBER,\r\n" + 
					"		A.PRO_SN,\r\n" + 
					"		B.PRO_QTY,\r\n" + 
					"		B.GROUP_CODE,\r\n" + 
					"		B.IS_SCRAP,\r\n" +
					"		B.ERROR_FLAG\r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT \r\n" + 
					"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					"			T4.ITEM_CODE AS SUM_CHECK,\r\n" + 
					"			T1.MO_NUMBER,\r\n" + 
					"			T1.PRO_SN,\r\n" + 
					"			T1.ID\r\n" + 
					"		FROM T_WIP_DETAIL T1\r\n" + 
					"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
					"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
					"			T2.AREA_ID = T3.ID\r\n" + 
					"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
					"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
					"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
					"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
					"		WHERE\r\n" + 
					"    		1 = 1";
			groupSql = "GROUP BY\r\n" + 
					"			T4.ITEM_CODE,\r\n" + 
					"			T1.MO_NUMBER,\r\n" + 
					"			T1.PRO_SN,\r\n" + 
					"			T1.ID,\r\n" + 
					"			T1.IN_TIME) A\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"		SELECT\r\n" + 
					"			T.ID,\r\n" + 
					"			       T.PRO_SN,\r\n" + 
					"			       T.PRO_QTY,\r\n" + 
					"			       T.GROUP_CODE,\r\n" + 
					"			       T.MO_NUMBER,\r\n" + 
					"			       T.ERROR_FLAG,\r\n" + 
					"			       TWT.IS_SCRAP,\r\n" + 
					"			       T10.PROJECT_NO,\r\n" + 
					"			       T.IN_TIME\r\n" + 
					"		FROM\r\n" + 
					"			T_WIP_DETAIL T\r\n" + 
					"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
					"				ON\r\n" + 
					"			T10.ID = T.PROJECT_ID "
					+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
					"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
					"		B.ID = A.ID ) C  GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK) WIP\r\n" + 
					"WHERE GROUP_CODE IS NOT NULL \r\n" + 
					"GROUP BY\r\n" + 
					"	SUM_CHECK";
		} else if ("3".equals(sum)) {
			sql = "SELECT\r\n" + 
					"	TO_CHAR(MAX(BEGIN_TIME), 'YYYY-MM-DD HH24:MI:SS') AS BEGIN_TIME,\r\n" + 
					"	SUM_CHECK,\r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
					"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
					"	T3.GROUP_CODE\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
					"FROM\r\n" + 
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		A.BEGIN_TIME,\r\n" + 
					"		A.SUM_CHECK,\r\n" + 
					"		A.MO_NUMBER,\r\n" + 
					"		A.PRO_SN,\r\n" + 
					"		B.PRO_QTY,\r\n" + 
					"		B.GROUP_CODE,\r\n" + 
					"		B.IS_SCRAP,\r\n" +
					"		B.ERROR_FLAG\r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT \r\n" + 
					"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					"			TPB.PROJECT_NO  AS SUM_CHECK,\r\n" + 
					"			T1.MO_NUMBER,\r\n" + 
					"			T1.PRO_SN,\r\n" + 
					"			T1.ID\r\n" + 
					"		FROM T_WIP_DETAIL T1\r\n" + 
					"		LEFT JOIN T_PM_PROJECT_BASE TPB ON \r\n" + 
					"					TPB.ID = T1.PROJECT_ID\r\n" + 
					"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
					"					TPB.ID  = T2.PROJECT_ID\r\n" + 
					"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
					"			T2.AREA_ID = T3.ID\r\n" + 
					"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
					"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
					"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
					"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
					"		WHERE\r\n" + 
					"			1 = 1";
			groupSql = "GROUP BY\r\n" + 
					"			TPB.PROJECT_NO,\r\n" + 
					"			T1.MO_NUMBER,\r\n" + 
					"			T1.PRO_SN,\r\n" + 
					"			T1.ID,\r\n" + 
					"			T1.IN_TIME) A\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"		SELECT\r\n" + 
					"			T.ID,\r\n" + 
					"			       T.PRO_SN,\r\n" + 
					"			       T.PRO_QTY,\r\n" + 
					"			       T.GROUP_CODE,\r\n" + 
					"			       T.MO_NUMBER,\r\n" + 
					"			       T.ERROR_FLAG,\r\n" + 
					"			       TWT.IS_SCRAP,\r\n" + 
					"			       T10.PROJECT_NO,\r\n" + 
					"			       T.IN_TIME\r\n" + 
					"		FROM\r\n" + 
					"			T_WIP_DETAIL T\r\n" + 
					"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
					"				ON\r\n" + 
					"			T10.ID = T.PROJECT_ID "
					+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
					"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
					"		B.ID = A.ID ) C GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK) WIP\r\n" + 
					"WHERE GROUP_CODE IS NOT NULL \r\n" + 
					"GROUP BY\r\n" + 
					"	SUM_CHECK";
		}
		if (!StringUtils.isEmpty(dataAuthParam) && !"null".equals(dataAuthParam)) {
			sql += " AND t1.DATA_AUTH = '"+ dataAuthParam + "'";
		} else {
			sql += " AND t1.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '" + userId +"') ";
		}
		if (beginDate != null && endDate != null) {
			sql += " AND TO_DATE(to_char(T1.IN_TIME,  'yyyy-MM-dd HH24:mi:ss'), 'yyyy-MM-dd HH24:mi:ss') BETWEEN TO_DATE('" + beginDate +"','yyyy-MM-dd HH24:mi:ss') AND TO_DATE('" + endDate + "','yyyy-MM-dd HH24:mi:ss') ";
		}
		if (!StringUtils.isEmpty(projectNo) && !"null".equals(projectNo)) {
			sql += " AND TPB.PROJECT_NO = '" + projectNo + "' ";
		}
		if (!StringUtils.isEmpty(areaSn) && !"null".equals(areaSn)) {
			sql += " AND t3.ID = '" + areaSn + "' ";
		}
		if (!StringUtils.isEmpty(modelCode) && !"null".equals(modelCode)) {
			sql += " AND t4.ITEM_CODE = '" + modelCode + "' ";
		}
		List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(sql + groupSql);
		dataList.stream().forEach(item -> MapKit.convertMapKey(item, MapKeyCaseEnum.UPPER));
		return dataList;
	}
	
	
	public static List<Map<String, Object>> getCountPrData(String dataAuthParam,String userId,String statistics,String flag,String sum,String areaSn,String modelCode,String projectNo, String beginDate, String endDate) throws ParseException, Exception {
		String groupSql = "";
		String sql = "";
		if ("1".equals(sum)) {
			if ("1".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	BEGIN_TIME AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'YYYYMMDDHH24') AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.AREA_SN,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
						"			T3.AREA_SN,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			T3.AREA_SN,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY AREA_SN,MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, AREA_SN, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			} else if ("2".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	BEGIN_TIME AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'YYYYMMDD') AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.AREA_SN,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
						"			T3.AREA_SN,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			T3.AREA_SN,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY AREA_SN,MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, AREA_SN, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			} else if ("3".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	(CAST(BEGIN_TIME AS NUMERIC(3,0)) ) AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'IW') AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.AREA_SN,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
						"			T3.AREA_SN,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			T3.AREA_SN,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY AREA_SN,MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, AREA_SN, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			}
		} else if ("2".equals(sum)) {
			if ("1".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	BEGIN_TIME AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'YYYYMMDDHH24') AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			T4.ITEM_CODE AS SUM_CHECK,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			T4.ITEM_CODE,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			} else if ("2".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	BEGIN_TIME AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'YYYYMMDD') AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			T4.ITEM_CODE AS SUM_CHECK,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			T4.ITEM_CODE,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			} else if ("3".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	(CAST(BEGIN_TIME AS NUMERIC(3,0)) + 1) AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'IW') AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			T4.ITEM_CODE AS SUM_CHECK,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			T4.ITEM_CODE,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			}
		} else if ("3".equals(sum)) {
			if ("1".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	BEGIN_TIME AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'YYYYMMDDHH24') AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			TPB.PROJECT_NO AS SUM_CHECK,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE TPB ON \r\n" + 
						"					TPB.ID = T1.PROJECT_ID\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					TPB.ID  = T2.PROJECT_ID\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			TPB.PROJECT_NO,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			} else if ("2".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	BEGIN_TIME AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'YYYYMMDD') AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			TPB.PROJECT_NO AS SUM_CHECK,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE TPB ON \r\n" + 
						"					TPB.ID = T1.PROJECT_ID\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					TPB.ID  = T2.PROJECT_ID\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			TPB.PROJECT_NO,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			} else if ("3".equals(statistics)) {
				sql = "SELECT\r\n" + 
						"	(CAST(BEGIN_TIME AS NUMERIC(3,0)) + 1) AS TIME,\r\n" + 
						"	SUM_CHECK AS NAME,\r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
						"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
						"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
						"	T3.GROUP_CODE\r\n" + 
						"FROM\r\n" + 
						"	T_CO_TECHNICS T1\r\n" + 
						"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
						"	T2.TECH_ID = T1.ID\r\n" + 
						"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
						"WHERE\r\n" + 
						"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
						"	SUM(CASE WHEN ERROR_FLAG = '1' AND IS_SCRAP = 'Y' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
						"FROM\r\n" + 
						"	(SELECT TO_CHAR(BEGIN_TIME, 'IW') AS BEGIN_TIME, SUM_CHECK, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG, MAX(IS_SCRAP) AS IS_SCRAP FROM \r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		A.BEGIN_TIME,\r\n" + 
						"		A.SUM_CHECK,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		A.PRO_SN,\r\n" + 
						"		B.PRO_QTY,\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		B.IS_SCRAP,\r\n" +
						"		B.ERROR_FLAG\r\n" + 
						"	FROM\r\n" + 
						"		(\r\n" + 
						"		SELECT \r\n" + 
						"			T1.IN_TIME AS BEGIN_TIME,\r\n" + 
						"			TPB.PROJECT_NO AS SUM_CHECK,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID\r\n" + 
						"		FROM T_WIP_DETAIL T1\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE TPB ON \r\n" + 
						"					TPB.ID = T1.PROJECT_ID\r\n" + 
						"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
						"					TPB.ID  = T2.PROJECT_ID\r\n" + 
						"		LEFT JOIN T_CO_AREA T3 ON\r\n" + 
						"			T2.AREA_ID = T3.ID\r\n" + 
						"		LEFT JOIN T_CO_BOM T5 ON\r\n" + 
						"			T2.MODEL_CODE_ID = T5.ID\r\n" + 
						"		LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
						"			T5.ITEM_CODE_ID = T4.ID\r\n" + 
						"		WHERE\r\n" + 
						"			1 = 1";
				groupSql = "GROUP BY\r\n" + 
						"			TPB.PROJECT_NO,\r\n" + 
						"			T1.MO_NUMBER,\r\n" + 
						"			T1.PRO_SN,\r\n" + 
						"			T1.ID,\r\n" + 
						"			T1.IN_TIME) A\r\n" + 
						"	LEFT JOIN (\r\n" + 
						"		SELECT\r\n" + 
						"			T.ID,\r\n" + 
						"			       T.PRO_SN,\r\n" + 
						"			       T.PRO_QTY,\r\n" + 
						"			       T.GROUP_CODE,\r\n" + 
						"			       T.MO_NUMBER,\r\n" + 
						"			       T.ERROR_FLAG,\r\n" + 
						"			       TWT.IS_SCRAP,\r\n" + 
						"			       T10.PROJECT_NO,\r\n" + 
						"			       T.IN_TIME\r\n" + 
						"		FROM\r\n" + 
						"			T_WIP_DETAIL T\r\n" + 
						"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
						"				ON\r\n" + 
						"			T10.ID = T.PROJECT_ID "
						+ "LEFT JOIN T_WIP_TRACKING TWT ON \r\n" + 
						"			TWT.PRO_SN = T.PRO_SN) B ON\r\n" + 
						"		B.ID = A.ID ) C GROUP BY MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK, BEGIN_TIME) WIP\r\n" + 
						"WHERE GROUP_CODE IS NOT NULL \r\n" + 
						"GROUP BY\r\n" + 
						"	SUM_CHECK, BEGIN_TIME\r\n" + 
						"ORDER BY WIP.BEGIN_TIME";
			}
		}
		if (!StringUtils.isEmpty(dataAuthParam) && !"null".equals(dataAuthParam)) {
			sql += " AND t1.DATA_AUTH = '"+ dataAuthParam + "'";
		} else {
			sql += " AND t1.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '" + userId +"') ";
		}
		if (beginDate != null && endDate != null) {
			sql += " AND TO_DATE(to_char(T1.IN_TIME,  'yyyy-MM-dd HH24:mi:ss'), 'yyyy-MM-dd HH24:mi:ss') BETWEEN TO_DATE('"+ beginDate + "','yyyy-MM-dd HH24:mi:ss') AND TO_DATE('" + endDate + "','yyyy-MM-dd HH24:mi:ss') ";
		}
		if (!StringUtils.isEmpty(projectNo) && !"null".equals(projectNo)) {
			sql += " AND TPB.PROJECT_NO = '" + projectNo + "' ";
		}
		if (!StringUtils.isEmpty(areaSn) && !"null".equals(areaSn)) {
			sql += " AND T3.ID = '" + areaSn + "' ";
		}
		if (!StringUtils.isEmpty(modelCode) && !"null".equals(modelCode)) {
			sql += " AND t4.ITEM_CODE = '" + modelCode + "' ";
		}
		
		List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(sql + groupSql);
		dataList.stream().forEach(item -> MapKit.convertMapKey(item, MapKeyCaseEnum.UPPER));
		Map<String,List<String>> dayTimeNoYearMap = getDayTimeNoYear(statistics, beginDate, endDate);
		List<String> dayTimeNoYear = dayTimeNoYearMap.get("dayTimeNoYear");
		List<String> dayTime = dayTimeNoYearMap.get("dayTime");
		List<Map> aaList = new ArrayList<Map>();
		if (dataList != null && dataList.size() > 0) {
			Map<Object, List<Map<String, Object>>> resultList = dataList.stream().collect(Collectors.groupingBy(e -> e.get("NAME") == null ? "" : getStr(e.get("NAME"))));
			Map cMap = null;
			boolean isFill = true;
			for (Object key : resultList.keySet()) {
				List<String> dList = new ArrayList<String>();
				cMap = new HashMap<>();
				dataList = resultList.get(key);
				for (String time : dayTime) {
					
					isFill = true;
					for (int j = 0; j < dataList.size(); j++) {
						if (time.equals(String.valueOf(dataList.get(j).get("time")))) {
							isFill = false;
							if ("inputTrend".equals(flag)) {
								// 投入量
								dList.add( String.valueOf(dataList.get(j).get("PM_INPUT")));
							} else if ("outputTrend".equals(flag)) {
								// 产出量
								dList.add( String.valueOf(dataList.get(j).get("PM_OUTPUT")));
							} else if ("undesirableTrend".equals(flag)) {
								// 不良
								dList.add( String.valueOf(dataList.get(j).get("NG_QTY")));
							} else if ("scrapTrend".equals(flag)) {
								// 报废
								dList.add( String.valueOf(dataList.get(j).get("SCRAP_QTY")));
							}
						}
					}
					if (isFill) {
						dList.add("0");
					}
				}
				cMap.put("name", getStr(key));
				cMap.put("type", "line");
				cMap.put("data", dList);
				aaList.add(cMap);
			}
		}
		List list = new ArrayList<>();
		Map map = new HashMap<>();
		map.put("echartsXaxis", dayTimeNoYear);
		map.put("seriesData", aaList);
		list.add(map);
		return list;
	}
	
	
	
	private static Map<String,List<String>> getDayTimeNoYear(String statistics,String start,String end) throws java.text.ParseException{
		Map<String,List<String>> map = new HashMap<String, List<String>>();
		// X轴数据
		List<String> dayTimeNoYear = new ArrayList<String>();
		// 数据库对应数据
		List<String> dayTime = new ArrayList<String>();
		try {
			SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			Date startTime = sf.parse(start);
			Date endTime = sf.parse(end);
			if ("1".equals(statistics)) {
				SimpleDateFormat sf1 = new SimpleDateFormat("yyyy-MM-dd HH");
				SimpleDateFormat sf2 = new SimpleDateFormat("yyyyMMddHH");
				Calendar cal = null;
				while (startTime.getTime() <= endTime.getTime()) {
					dayTimeNoYear.add(sf1.format(startTime) + ":00");
					dayTime.add(sf2.format(startTime));
					cal = Calendar.getInstance();
			        cal.setTime(startTime);
			        cal.add(Calendar.HOUR_OF_DAY, 1);
			        startTime = cal.getTime();
				}
			} else if ("2".equals(statistics)) {
				SimpleDateFormat sf1 = new SimpleDateFormat("yyyy-MM-dd");
				SimpleDateFormat sf2 = new SimpleDateFormat("yyyyMMdd");
				Calendar cal = null;
				while (startTime.getTime() <= endTime.getTime()) {
					dayTimeNoYear.add(sf1.format(startTime));
					dayTime.add(sf2.format(startTime));
					cal = Calendar.getInstance();
			        cal.setTime(startTime);
			        cal.add(Calendar.DAY_OF_MONTH, 1);
			        startTime = cal.getTime();
				}
			} else if ("3".equals(statistics)) {
				return doDateType(start, end);
			}
			
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		map.put("dayTime", dayTime);
		map.put("dayTimeNoYear", dayTimeNoYear);
		return map;
	}
	
	private static String getStr(Object obj) {
		return obj == null ? "" : String.valueOf(obj);
	}
	
	public static void main(String[] args) throws ParseException, java.text.ParseException {
		System.out.println(doDateType("2022-06-01 00:00:00", "2022-06-30 23:59:59"));
	}
	
	public static Map<String,List<String>> doDateType(String startDate, String endDate) throws ParseException, java.text.ParseException {
		Map<String,List<String>> map = new HashMap<String, List<String>>();
		// X轴数据
		List<String> dayTimeNoYear = new ArrayList<String>();
		// 数据库对应数据
		List<String> dayTime = new ArrayList<String>();
		List<String> listWeekOrMonth = new ArrayList<String>();
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		DateFormat dateFormat1 = new SimpleDateFormat("MM/dd");
		Date sDate = dateFormat.parse(startDate);
		Calendar sCalendar = Calendar.getInstance();
		sCalendar.setFirstDayOfWeek(Calendar.MONDAY);
		sCalendar.setMinimalDaysInFirstWeek(4);
		sCalendar.setTime(sDate);
		Date eDate = dateFormat.parse(endDate);
		Calendar eCalendar = Calendar.getInstance();
		eCalendar.setFirstDayOfWeek(Calendar.MONDAY);
		eCalendar.setMinimalDaysInFirstWeek(4);
		eCalendar.setTime(eDate);
		boolean bool = true;
		while (sCalendar.getTime().getTime() < eCalendar.getTime().getTime()) {
			int week1 = sCalendar.get(Calendar.DAY_OF_WEEK) - 1;// 周几
			if (bool || week1 == 0 || week1 == 1) {
				if (week1 == 0) {// 周日
					sCalendar.set(Calendar.HOUR_OF_DAY, 23);
					sCalendar.set(Calendar.MINUTE, 59);
					sCalendar.set(Calendar.SECOND, 59);
					String time = dateFormat.format(sCalendar.getTime());
					listWeekOrMonth.add(time);
				} else {
					sCalendar.set(Calendar.HOUR_OF_DAY, 0);
					sCalendar.set(Calendar.MINUTE, 0);
					sCalendar.set(Calendar.SECOND, 0);
					String time = dateFormat.format(sCalendar.getTime());
					listWeekOrMonth.add(time);
				}
				bool = false;
			}
			sCalendar.add(Calendar.DAY_OF_MONTH, 1);// 加一天
		}
		Calendar newCalendar = eCalendar;
		listWeekOrMonth.add(dateFormat.format(newCalendar.getTime()));
		if (listWeekOrMonth.size() % 2 != 0) {
			listWeekOrMonth.add(dateFormat.format(eCalendar.getTime()));
		}
		for (int g = 0; g < listWeekOrMonth.size(); g += 2) {
			String startTime = listWeekOrMonth.get(g);
			String endTime = listWeekOrMonth.get(g + 1);
			String time = dateFormat1.format(dateFormat.parse(startTime)) + "~" + dateFormat1.format(dateFormat.parse(endTime));
			dayTimeNoYear.add(time);
			
			sCalendar.setTimeInMillis(dateFormat.parse(endTime).getTime());
			dayTime.add(String.valueOf(sCalendar.get(Calendar.WEEK_OF_YEAR)));
		}
		map.put("dayTime", dayTime);
		map.put("dayTimeNoYear", dayTimeNoYear);
		return map;
	}

}
