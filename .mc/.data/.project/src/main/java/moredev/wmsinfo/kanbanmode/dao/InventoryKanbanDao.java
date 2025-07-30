package moredev.wmsinfo.kanbanmode.dao;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryKanbanDao {
	static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private Logger logging = LoggerFactory.getLogger(InventoryKanbanDao.class);
	/**
	 * 看板配置
	 * 
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> getKanBanInfo(String kbCode) {
		String sql = "select T.AREA_ID,t.AREA_SN,t.KB_DATA_AUTH,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE = ?";
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sql, new Object[] { kbCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	/**
	 * 线体看板--盘点单信息
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryInfo(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
				 sql = "SELECT T.DOC_NO,\r\n" + 
				 		"       MAX(T4.VALUE) AS VALUE,\r\n" + 
				 		"       MAX(COALESCE(TO_CHAR(T.INV_DATE, 'yyyy-MM-dd'), '暂无时间')) INV_DATE,\r\n" + 
				 		"       MAX(T5.AREA_NAME)AREA_NAME,\r\n" + 
				 		"       T2.ITEM_CODE,\r\n" + 
				 		"       MAX(T2.ITEM_NAME)ITEM_NAME,\r\n" + 
				 		"       MAX(T2.ITEM_SPEC)ITEM_SPEC,\r\n" + 
				 		"       SUM(COALESCE(TO_NUMBER(T3.STOCK_QTY),0))STOCK_QTY,\r\n" + 
				 		"       SUM(COALESCE(TO_NUMBER(T3.INV_QTY),0))INV_QTY,\r\n" + 
				 		"       SUM(COALESCE(TO_NUMBER(T3.PROFIT_QTY),0)) PROFIT_QTY,\r\n" + 
				 		"       MAX(T.IS_URGENT)IS_URGENT,\r\n" + 
				 		"       ROUND( TO_NUMBER(COUNT(CASE WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3' THEN T3.INV_STATUS END)) /TO_NUMBER(COUNT (T3.INV_STATUS)),2)*100 AS INV_PLAN   \r\n" + 
				 		"  FROM T_WMS_INVENTORY_DOC T\r\n" + 
				 		"  LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
				 		"    ON T.ID = T1.DOC_ID\r\n" + 
				 		"   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				 		"  LEFT JOIN T_CO_ITEM T2\r\n" + 
				 		"    ON T1.ITEM_CODE_ID = T2.ID\r\n" + 
				 		"   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				 		"  LEFT JOIN T_WMS_INVENTORY_DETAIL T3\r\n" + 
				 		"    ON T1.ID = T3.ITEM_ID\r\n" + 
				 		"   AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
				 		"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
				 		"    ON T4.CODE = T.INV_DOC_STATUS\r\n" + 
				 		"   AND T4.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
				 		"  LEFT JOIN T_WMS_AREA T5\r\n" + 
				 		"    ON T5.ID = T1.WH_ID\r\n" + 
				 		"   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
				 		" WHERE 1 = 1\r\n" + 
				 		"   AND T.INV_DOC_STATUS NOT IN ('6', '8', '9')\r\n" + 
				 		"   AND T.DATA_AUTH = ?\r\n" + 
				 		"   AND T5.AREA_SN = ?\r\n" + 
				 		"   AND T5.ID IS NOT NULL\r\n" + 
				 		"   AND T2.ID IS NOT NULL\r\n" + 
				 		" GROUP BY T.DOC_NO,T2.ITEM_CODE\r\n" + 
				 		" ORDER BY INV_DATE";
		  }else {
			  sql="SELECT T.DOC_NO,\r\n" + 
			  		"       MAX(T4.VALUE) AS VALUE,\r\n" + 
			  		"       MAX(COALESCE(TO_CHAR(T.INV_DATE, 'yyyy-MM-dd'), '暂无时间')) INV_DATE,\r\n" + 
			  		"       MAX(T5.AREA_NAME)AREA_NAME,\r\n" + 
			  		"       T2.ITEM_CODE,\r\n" + 
			  		"       MAX(T2.ITEM_NAME)ITEM_NAME,\r\n" + 
			  		"       MAX(T2.ITEM_SPEC)ITEM_SPEC,\r\n" + 
			  		"       SUM(COALESCE(T3.STOCK_QTY::NUMERIC,0))STOCK_QTY,\r\n" + 
			  		"			 SUM(COALESCE(T3.INV_QTY::NUMERIC,0))INV_QTY,\r\n" + 
			  		"			 SUM(COALESCE(T3.PROFIT_QTY::NUMERIC,0)) PROFIT_QTY,\r\n" + 
			  		"       MAX(T.IS_URGENT)IS_URGENT,\r\n" + 
			  		"			 ROUND(COUNT(CASE WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3' THEN T3.INV_STATUS END)::NUMERIC /COUNT (T3.INV_STATUS)::NUMERIC,2)*100 AS INV_PLAN		\r\n" + 
			  		"  FROM T_WMS_INVENTORY_DOC T\r\n" + 
			  		"  LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
			  		"    ON T.ID = T1.DOC_ID\r\n" + 
			  		"   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
			  		"  LEFT JOIN T_CO_ITEM T2\r\n" + 
			  		"    ON T1.ITEM_CODE_ID = T2.ID\r\n" + 
			  		"   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
			  		"  LEFT JOIN T_WMS_INVENTORY_DETAIL T3\r\n" + 
			  		"    ON T1.ID = T3.ITEM_ID\r\n" + 
			  		"   AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
			  		"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
			  		"    ON T4.CODE = T.INV_DOC_STATUS\r\n" + 
			  		"   AND T4.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
			  		"  LEFT JOIN T_WMS_AREA T5\r\n" + 
			  		"    ON T5.ID = T1.WH_ID\r\n" + 
			  		"   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
			  		" WHERE 1 = 1\r\n" + 
			  		"   AND T.INV_DOC_STATUS NOT IN ('6', '8', '9')\r\n" + 
			  		"   AND T.DATA_AUTH =?\r\n" + 
			  		"	 AND T5.AREA_SN = ?\r\n" + 
			  		"   AND T5.ID IS NOT NULL\r\n" + 
			  		"   AND T2.ID IS NOT NULL\r\n" + 
			  		" GROUP BY T.DOC_NO,T2.ITEM_CODE\r\n" + 
			  		" ORDER BY INV_DATE";
		  }
		List<Map<String, Object>> list = null;
		list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth,whCode);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板--盘盈信息
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryProfitInfo(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
			 sql = "SELECT T5.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, T2.ITEM_SPEC, SUM(T3.PROFIT_QTY) AS PROFIT"
					+ "  FROM T_WMS_INVENTORY_DOC T" + "  LEFT JOIN T_WMS_INVENTORY_ITEM T1"
					+ "    ON T.ID = T1.DOC_ID " + "   AND T.DATA_AUTH = T1.DATA_AUTH" + "  LEFT JOIN T_CO_ITEM T2"
					+ "    ON T1.ITEM_CODE_ID = T2.ID " + "   AND T1.DATA_AUTH = T2.DATA_AUTH"
					+ "  LEFT JOIN T_WMS_INVENTORY_DETAIL T3" + "    ON T1.ID = T3.ITEM_ID "
					+ "   AND T1.DATA_AUTH = T3.DATA_AUTH" + "   LEFT JOIN T_WMS_AREA T5"
					+ "    ON T5.ID = T1.WH_ID " + "   AND T5.DATA_AUTH = T.DATA_AUTH"
					+ " WHERE (T3.INV_RESULT = '1' OR T3.INV_RESULT = '4')"
					+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') < TO_CHAR(SYSDATE + 1, 'yyyy-mm-dd')"
					+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') >= TO_CHAR(SYSDATE, 'yyyy-mm-dd')"
					+ "   AND T3.INV_STATUS = '3'" + "   AND T.DATA_AUTH = ?" + "";
				if (StrKit.isNotBlank(whCode)) {
					sql += "   AND T5.AREA_SN = ?";
				}
			}else {
				sql="SELECT\r\n" + 
						"	T5.AREA_NAME,\r\n" + 
						"	T2.ITEM_CODE,\r\n" + 
						"	T2.ITEM_NAME,\r\n" + 
						"	T2.ITEM_SPEC,\r\n" + 
						"	SUM(T3.PROFIT_QTY) AS PROFIT\r\n" + 
						"FROM\r\n" + 
						"	T_WMS_INVENTORY_DOC T\r\n" + 
						"	LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ID = T1.DOC_ID\r\n" + 
						"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
						"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID\r\n" + 
						"	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
						"	LEFT JOIN T_WMS_INVENTORY_DETAIL T3 ON T1.ID = T3.ITEM_ID\r\n" + 
						"	AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
						"	LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID\r\n" + 
						"	AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
						"WHERE\r\n" + 
						"	(\r\n" + 
						"		T3.INV_RESULT = '1'\r\n" + 
						"		OR T3.INV_RESULT = '4'\r\n" + 
						"	)\r\n" + 
						"	AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') < TO_CHAR(NOW() + INTERVAL '1DAY', 'yyyy-mm-dd')\r\n" + 
						"	AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') >= TO_CHAR(NOW(), 'yyyy-mm-dd')\r\n" + 
						"	AND T3.INV_STATUS = '3'\r\n" + 
						"	AND T.DATA_AUTH = ?";
				if (StrKit.isNotBlank(whCode)) {
					sql += "   AND T5.AREA_SN = ?";
				}
			}
		sql += "\r\n     GROUP BY T5.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, T2.ITEM_SPEC";
		List<Map<String, Object>> list = null;
		if (StrKit.isNotBlank(whCode)) {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
		}else {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板--盘亏信息
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryLossesInfo(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
		// zy 2023.10.11 盘亏信息 同仓同料合并展示 (盘盈信息同步更改)
		// zy 修改筛选条件，T3.INV_STATUS <> '3' ->T3.INV_STATUS = '3'
		 sql = "  SELECT T5.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, T2.ITEM_SPEC, SUM(T3.PROFIT_QTY) AS PROFIT"
				+ "    FROM T_WMS_INVENTORY_DOC T" + "    LEFT JOIN T_WMS_INVENTORY_ITEM T1"
				+ "      ON T.ID = T1.DOC_ID " + "     AND T.DATA_AUTH = T1.DATA_AUTH"
				+ "    LEFT JOIN T_CO_ITEM T2" + "      ON T1.ITEM_CODE_ID = T2.ID "
				+ "     AND T1.DATA_AUTH = T2.DATA_AUTH" + "    LEFT JOIN T_WMS_INVENTORY_DETAIL T3"
				+ "      ON T1.ID = T3.ITEM_ID " + "     AND T1.DATA_AUTH = T3.DATA_AUTH"
				+ "    LEFT JOIN T_WMS_AREA T5" + "      ON T5.ID = T1.WH_ID " 
				+ "     AND T5.DATA_AUTH = T.DATA_AUTH" + "   WHERE T3.INV_RESULT = '2'" 
				+ "     AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') < TO_CHAR(SYSDATE + 1, 'yyyy-mm-dd')"
				+ "     AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') >= TO_CHAR(SYSDATE, 'yyyy-mm-dd')"
				+ "     AND T3.INV_STATUS = '3'" + "     AND T.DATA_AUTH = ?" + "";
			if (StrKit.isNotBlank(whCode)) {
				sql += "   AND T5.AREA_SN = ?";
			}
		}else {
			sql="SELECT\r\n" + 
					"	T5.AREA_NAME,\r\n" + 
					"	T2.ITEM_CODE,\r\n" + 
					"	T2.ITEM_NAME,\r\n" + 
					"	T2.ITEM_SPEC,\r\n" + 
					"	SUM(T3.PROFIT_QTY) AS PROFIT \r\n" + 
					"FROM\r\n" + 
					"	T_WMS_INVENTORY_DOC\r\n" + 
					"	T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ID = T1.DOC_ID \r\n" + 
					"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID \r\n" + 
					"	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_WMS_INVENTORY_DETAIL T3 ON T1.ID = T3.ITEM_ID  \r\n" + 
					"	AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID \r\n" + 
					"	AND T5.DATA_AUTH = T.DATA_AUTH \r\n" + 
					"WHERE\r\n" + 
					"	T3.INV_RESULT = '2' \r\n" + 
					"	AND TO_CHAR( T3.INV_TIME, 'yyyy-mm-dd' ) < TO_CHAR( NOW() + INTERVAL '1DAY', 'yyyy-mm-dd' ) \r\n" + 
					"	AND TO_CHAR( T3.INV_TIME, 'yyyy-mm-dd' ) >= TO_CHAR(  NOW(), 'yyyy-mm-dd' ) \r\n" + 
					"	AND T3.INV_STATUS = '3' \r\n" + 
					"	AND T.DATA_AUTH = ?";
			if (StrKit.isNotBlank(whCode)) {
				sql += "   AND T5.AREA_SN = ?";
			}
		}
		sql += "\r\n     GROUP BY T5.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, T2.ITEM_SPEC";
		List<Map<String, Object>> list = null;
		if (StrKit.isNotBlank(whCode)) {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
		}else {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板--盘点准确率
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryPrecision(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
//		String sql="";
		String sqlTotal = "";
		HashMap<String, Object> paramMap = MapKit.newHashMap();
		paramMap.put("DATA_AUTH", dataAuth);
		if ("oracle".equals(type) || "dm".equals(type)) {
			sqlTotal ="SELECT T_DATE.DATE_TIME AS INV_DATE,\r\n" + 
					"       COALESCE(DECODE(to_number(T_TOTAL.TOTAL),0,0,ROUND(to_number(T_ACO.ACO)/to_number(T_TOTAL.TOTAL),4)),0)*100 AS ZHUNQUE,\r\n" + 
					"       T_ACO.ACO,T_TOTAL.TOTAL\r\n" + 
					"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'MM-DD') AS DATE_TIME\r\n" + 
					"          FROM DUAL\r\n" + 
					"        CONNECT BY LEVEL <= 7) T_DATE\r\n" + 
					"  LEFT JOIN (       \r\n" + 
					"             SELECT COUNT(1) AS TOTAL, TO_CHAR(T2.AUDIT_TIME, 'MM-DD') AS INV_DATE\r\n" + 
					"               FROM T_WMS_INVENTORY_DETAIL T\r\n" + 
					"               LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"                 ON T.ITEM_ID = T1.ID\r\n" + 
					"                AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"               LEFT JOIN T_WMS_INVENTORY_DOC T2\r\n" + 
					"                 ON T1.DOC_ID = T2.ID\r\n" + 
					"                AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"               LEFT JOIN T_WMS_AREA T3\r\n" + 
					"                 ON T1.WH_ID = T3.ID\r\n" + 
					"                AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"              WHERE 1 = 1\r\n" + 
					"                 AND T.INV_STATUS = '3'\r\n" + 
					"                AND T2.INV_DOC_STATUS = '8'\r\n" + 
					"                AND T.DATA_AUTH = ?\r\n" + 
					"                AND TO_CHAR(T2.AUDIT_TIME, 'MM-DD') BETWEEN TO_CHAR(SYSDATE - 6, 'MM-DD') AND\r\n" + 
					"                    TO_CHAR(SYSDATE, 'MM-DD')\r\n" + 
					"                AND T3.AREA_SN = ?\r\n" + 
					"              GROUP BY TO_CHAR(T2.AUDIT_TIME, 'MM-DD')) T_TOTAL\r\n" + 
					"    ON T_TOTAL.INV_DATE = T_DATE.DATE_TIME\r\n" + 
					"  LEFT JOIN (\r\n" + 
					"             \r\n" + 
					"             SELECT COUNT(1) AS ACO, TO_CHAR(T2.AUDIT_TIME, 'MM-DD') AS INV_DATE\r\n" + 
					"               FROM T_WMS_INVENTORY_DETAIL T\r\n" + 
					"               LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"                 ON T.ITEM_ID = T1.ID\r\n" + 
					"                AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"               LEFT JOIN T_WMS_INVENTORY_DOC T2\r\n" + 
					"                 ON T1.DOC_ID = T2.ID\r\n" + 
					"                AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"               LEFT JOIN T_WMS_AREA T3\r\n" + 
					"                 ON T1.WH_ID = T3.ID\r\n" + 
					"                AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"              WHERE 1 = 1\r\n" + 
					"                AND T.INV_RESULT='5'\r\n" + 
					"                 AND T.INV_STATUS = '3'\r\n" + 
					"                AND T2.INV_DOC_STATUS = '8'\r\n" + 
					"                AND T.DATA_AUTH = ?\r\n" + 
					"                AND TO_CHAR(T2.AUDIT_TIME, 'MM-DD') BETWEEN TO_CHAR(SYSDATE - 6, 'MM-DD') AND\r\n" + 
					"                    TO_CHAR(SYSDATE, 'MM-DD')\r\n" + 
					"                AND T3.AREA_SN = ?\r\n" + 
					"              GROUP BY TO_CHAR(T2.AUDIT_TIME, 'MM-DD')) T_ACO\r\n" + 
					"    ON T_TOTAL.INV_DATE = T_ACO.INV_DATE\r\n" + 
					" ORDER BY INV_DATE\r\n" + 
					"";
		}else {
		   sqlTotal="SELECT\r\n" + 
		   		"	T_DATE.DATE_TIME AS INV_DATE,\r\n" + 
		   		"	ROUND(COALESCE(CASE WHEN T_TOTAL.TOTAL = 0 THEN 0 ELSE  T_ACO.ACO::NUMERIC / T_TOTAL.TOTAL::NUMERIC END, 0) * 100, 2) AS ZHUNQUE\r\n" + 
		   		"FROM\r\n" + 
		   		"	( SELECT TO_CHAR( DATE ( T ), 'MM-DD' ) AS DATE_TIME FROM GENERATE_SERIES ( CURRENT_DATE - INTERVAL '6 DAYS', CURRENT_DATE, '1 DAY' ) T ) T_DATE\r\n" + 
		   		"	LEFT JOIN (\r\n" + 
		   		"	SELECT COUNT\r\n" + 
		   		"		( 1 ) AS TOTAL,\r\n" + 
		   		"		TO_CHAR( T2.AUDIT_TIME, 'MM-DD' ) AS INV_DATE \r\n" + 
		   		"	FROM\r\n" + 
		   		"		T_WMS_INVENTORY_DETAIL\r\n" + 
		   		"		T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID \r\n" + 
		   		"		AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
		   		"		LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_ID = T2.ID \r\n" + 
		   		"		AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
		   		"		LEFT JOIN T_WMS_AREA T3 ON T1.WH_ID = T3.ID \r\n" + 
		   		"		AND T3.DATA_AUTH = T.DATA_AUTH \r\n" + 
		   		"	WHERE\r\n" + 
		   		"		T.INV_STATUS = '3'\r\n" + 
		   		"		AND T2.INV_DOC_STATUS = '8' 	\r\n" + 
		   		"		AND TO_CHAR( T2.AUDIT_TIME, 'MM-DD' ) BETWEEN TO_CHAR( NOW( ) - INTERVAL '6DAY', 'MM-DD' ) \r\n" + 
		   		"		AND TO_CHAR( NOW( ), 'MM-DD' ) \r\n" + 
		   		"		AND T.DATA_AUTH =?\r\n" + 
		   		"		AND T3.AREA_SN =?\r\n" + 
		   		"	GROUP BY\r\n" + 
		   		"		TO_CHAR( T2.AUDIT_TIME, 'MM-DD' ) \r\n" + 
		   		"	) T_TOTAL ON T_TOTAL.INV_DATE = T_DATE.DATE_TIME\r\n" + 
		   		"	LEFT JOIN (\r\n" + 
		   		"	SELECT COUNT ( 1 ) AS ACO,\r\n" + 
		   		"		TO_CHAR( T2.AUDIT_TIME, 'MM-DD' ) AS INV_DATE \r\n" + 
		   		"	FROM\r\n" + 
		   		"		T_WMS_INVENTORY_DETAIL\r\n" + 
		   		"		T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID \r\n" + 
		   		"		AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
		   		"		LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_ID = T2.ID \r\n" + 
		   		"		AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
		   		"		LEFT JOIN T_WMS_AREA T3 ON T1.WH_ID = T3.ID \r\n" + 
		   		"		AND T3.DATA_AUTH = T.DATA_AUTH \r\n" + 
		   		"	WHERE T.INV_STATUS = '3'\r\n" + 
		   		"		AND T2.INV_DOC_STATUS = '8' \r\n" + 
		   		"		AND T.INV_RESULT='5'\r\n" + 
		   		"		AND TO_CHAR( T2.AUDIT_TIME, 'MM-DD' ) BETWEEN TO_CHAR( NOW( ) - INTERVAL '6DAY', 'MM-DD' ) \r\n" + 
		   		"		AND TO_CHAR( NOW( ), 'MM-DD' ) \r\n" + 
		   		"		AND T.DATA_AUTH = ?\r\n" + 
		   		"		AND T3.AREA_SN =?\r\n" + 
		   		"	GROUP BY\r\n" + 
		   		"		TO_CHAR( T2.AUDIT_TIME, 'MM-DD' ) \r\n" + 
		   		"	) T_ACO ON T_TOTAL.INV_DATE = T_ACO.INV_DATE \r\n" + 
		   		"ORDER BY\r\n" + 
		   		"	INV_DATE";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sqlTotal,dataAuth,whCode,dataAuth,whCode);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
//		if ("oracle".equals(type) || "dm".equals(type)) {
//		 sql = "SELECT ROUND((CASE" + "                 WHEN COUNT(T1.PROFIT_QTY) = '0' THEN"
//				+ "                  0" + "                 ELSE" + "                  (COUNT(CASE"
//				+ "                             WHEN T1.PROFIT_QTY = '0' THEN"
//				+ "                              T1.PROFIT_QTY"
//				+ "                         END) / COUNT(T1.PROFIT_QTY))" + "             END),"
//				+ "             4) * 100 AS ZHUNQUE,"
//				+ "       NVL(TO_CHAR(T3.INV_TIME, 'yyyy-MM-dd'), '暂无时间') INV_DATE" + "  FROM T_WMS_INVENTORY_DOC T"
//				+ "  LEFT JOIN T_WMS_INVENTORY_ITEM T1" + "    ON T.ID = T1.DOC_ID "
//				+ "   AND T.DATA_AUTH = T1.DATA_AUTH" + "  LEFT JOIN T_CO_ITEM T2"
//				+ "    ON T1.ITEM_CODE_ID = T2.ID " + "   AND T1.DATA_AUTH = T2.DATA_AUTH"
//				+ "  LEFT JOIN T_WMS_INVENTORY_DETAIL T3" + "    ON T1.ID = T3.ITEM_ID "
//				+ "   AND T1.DATA_AUTH = T3.DATA_AUTH" + " LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID\r\n" 
//				+ "  AND T5.DATA_AUTH = T.DATA_AUTH"
////				+ " WHERE (T.INV_DOC_STATUS = '5' OR T.INV_DOC_STATUS = '6')"
//				+ " WHERE T.INV_DOC_STATUS = '8'"
//				+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') >= TO_CHAR(SYSDATE - 6, 'yyyy-mm-dd')"
//				+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') < TO_CHAR(SYSDATE + 1, 'yyyy-mm-dd')"
//				+ "   AND T.DATA_AUTH = ?" ;
//				if (StrKit.isNotBlank(whCode)) {
//					sql += "   AND T5.AREA_SN = ?";
//				}
//				sql += " GROUP BY TO_CHAR(T3.INV_TIME , 'yyyy-MM-dd')" + " ORDER BY TO_CHAR(T3.INV_TIME , 'yyyy-MM-dd')" + "  ";
//		}else {
//			sql="SELECT\r\n" + 
//					"	ROUND(\r\n" + 
//					"		(\r\n" + 
//					"		CASE\r\n" + 
//					"				\r\n" + 
//					"				WHEN COUNT ( T1.PROFIT_QTY ) = '0' THEN\r\n" + 
//					"			0 ELSE ( COUNT ( CASE WHEN T1.PROFIT_QTY = '0' THEN T1.PROFIT_QTY END ) / COUNT ( T1.PROFIT_QTY ) ) \r\n" + 
//					"		END \r\n" + 
//					"		),\r\n" + 
//					"		4 \r\n" + 
//					"	) * 100 AS ZHUNQUE,\r\n" + 
//					"	COALESCE ( TO_CHAR( T.INV_DATE, 'yyyy-MM-dd' ), '暂无时间' ) INV_DATE \r\n" + 
//					"FROM\r\n" + 
//					"	T_WMS_INVENTORY_DOC\r\n" + 
//					"	T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ID = T1.DOC_ID \r\n" + 
//					"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
//					"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID  \r\n" + 
//					"	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
//					"	LEFT JOIN T_WMS_INVENTORY_DETAIL T3 ON T1.ID = T3.ITEM_ID  \r\n" + 
//					"	AND T1.DATA_AUTH = T3.DATA_AUTH \r\n" +
//					"	LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID\r\n" +
//					"  	AND T5.DATA_AUTH = T.DATA_AUTH" +
//					"WHERE\r\n" + 
////					"	( T.INV_DOC_STATUS = '5' OR T.INV_DOC_STATUS = '6' ) \r\n" + 
//					"T.INV_DOC_STATUS = '8'" +
//					"	AND TO_CHAR( T.INV_DATE, 'yyyy-mm-dd' ) >= TO_CHAR( NOW() - INTERVAL '6DAY', 'yyyy-mm-dd' ) \r\n" + 
//					"	AND TO_CHAR( T.INV_DATE, 'yyyy-mm-dd' ) < TO_CHAR( NOW() + INTERVAL '1DAY', 'yyyy-mm-dd' ) \r\n" + 
//					"	AND T.DATA_AUTH =? \r\n" ;
//					if (StrKit.isNotBlank(whCode)) {
//						sql += "   AND T5.AREA_SN = ?";
//					}
//					sql += 
//					"GROUP BY\r\n" + 
//					"	T.INV_DATE \r\n" + 
//					"ORDER BY\r\n" + 
//					"	T.INV_DATE";
//		}
//		List<Map<String, Object>> list = null;
//		if (StrKit.isNotBlank(whCode)) {
//			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
//		}else {
//			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
//		}
//		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
//		return list;
	}

	/**
	 * 线体看板--盘点单分布
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryDistribution(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT\r\n" + 
					"    T2.VALUE STATUS,\r\n" + 
					"    COUNT(1) AS COUNT\r\n" + 
					"FROM\r\n" + 
					"    T_WMS_INVENTORY_DOC T\r\n" + 
					"    LEFT JOIN SY_DICT_VAL T2 ON T.INV_DOC_STATUS = T2.CODE\r\n" + 
					"    AND T2.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
					"WHERE\r\n" + 
					"    TO_CHAR(T.INV_DATE, 'YYYY-MM-DD') BETWEEN TO_CHAR(SYSDATE, 'YYYY-MM-DD')\r\n" + 
					"    AND TO_CHAR(SYSDATE, 'YYYY-MM-DD')\r\n" + 
					"    AND T.DATA_AUTH = :DATA_AUTH\r\n" + 
					"   AND T.ID IN (SELECT DISTINCT DOC_ID FROM T_WMS_INVENTORY_ITEM T3 LEFT JOIN T_WMS_AREA T4 ON T3.WH_ID = T4.ID\r\n" + 
					"                        WHERE T4.AREA_SN=:AREA_SN ) \r\n"+
					"GROUP BY\r\n" + 
					"    T2.VALUE\r\n" + 
					"ORDER BY\r\n" + 
					"    COUNT DESC";
		}else {
			sql = "SELECT\r\n" + 
					"    T2.VALUE STATUS,\r\n" + 
					"    COUNT(1) AS COUNT\r\n" + 
					"FROM\r\n" + 
					"    T_WMS_INVENTORY_DOC T\r\n" + 
					"    LEFT JOIN SY_DICT_VAL T2 ON T.INV_DOC_STATUS = T2.CODE\r\n" + 
					"    AND T2.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
					"WHERE\r\n" + 
					"    TO_CHAR(T.INV_DATE, 'YYYY-MM-DD') BETWEEN TO_CHAR(NOW(), 'YYYY-MM-DD')\r\n" + 
					"    AND TO_CHAR(NOW(), 'YYYY-MM-DD')\r\n" + 
					"    AND T.DATA_AUTH = :DATA_AUTH\r\n" + 
					"   AND T.ID IN (SELECT DISTINCT DOC_ID FROM T_WMS_INVENTORY_ITEM T3 LEFT JOIN T_WMS_AREA T4 ON T3.WH_ID = T4.ID\r\n" + 
					"                        WHERE T4.AREA_SN=:AREA_SN ) \r\n"+
					"GROUP BY\r\n" + 
					"    T2.VALUE\r\n" + 
					"ORDER BY\r\n" + 
					"    COUNT DESC";
		}	
				List<Map<String, Object>> list = null;
				HashMap<String, Object> paramMap = MapKit.newHashMap();
			    paramMap.put("DATA_AUTH", dataAuth);
			    paramMap.put("AREA_SN", whCode);
				list = ServiceFacade.getDaoSupport().queryForMapList(sql, paramMap);
				list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
				return list;
	}
}
