package moredev.wmsinfo.kanbanmode.dao;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.factorycalendar.Calendar;
import com.more.buss.db.factorycalendar.CalendarRestTime;
import com.more.buss.db.factorycalendar.CalendarWorkTime;
import com.more.buss.db.factorycalendar.CoCalendarStopTime;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.datacenter.kbcode.common.CalendarRestTimeUtil;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;

public class WorkShopKanbanDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private static final Logger LOGGER = LoggerFactory.getLogger(WorkShopKanbanDao.class);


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
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 车间信息
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> kanbanConfigInfo(String kbCode, String dataAuth, String workClass) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "SELECT T.AREA_SN,\n" + "	T.KB_DATA_AUTH,\n" + "	T.KANBAN_NAME,\n" + "	T2.PHOTO_NAME PHOTO,\n"
				+ "	T2.NAME,\n" + "	T4.VALUE AS WORK_CLASS,\n" + "	T3.CODE\n" + "FROM\n" + "	T_CO_KANBAN_CONFIG T \n"
				+ "	LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL T3 ON T.ID = T3.CODE\n"
				+ "	LEFT JOIN SY_USER T2 ON T3.NAME_USER = T2.ID \n" + "	LEFT JOIN SY_DICT_VAL T4 \n"
				+ "	 ON T3.WORK_CLASS = T4.CODE \n" + "	AND T4.DICT_CODE = 'CALW_GROUP' \n"
				+ "WHERE  T.KANBAN_CODE = ? \n" + "	AND T.DATA_AUTH =?";
		list = daoSupport.queryForMapList(sql, kbCode, dataAuth);
		if (list.size() > 1) {
			String sql2 = "SELECT T.AREA_SN,\n" + "	T.KB_DATA_AUTH,\n" + "	T.KANBAN_NAME,\n"
					+ "	T2.PHOTO_NAME PHOTO,\n" + "	T2.NAME,\n" + "	T4.VALUE AS WORK_CLASS,\n" + "	T3.CODE\n"
					+ "FROM\n" + "	T_CO_KANBAN_CONFIG T \n"
					+ "	LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL T3 ON T.ID = T3.CODE\n"
					+ "	LEFT JOIN SY_USER T2 ON T3.NAME_USER = T2.ID \n" + "	LEFT JOIN SY_DICT_VAL T4 \n"
					+ "	 ON T3.WORK_CLASS = T4.CODE \n" + "	AND T4.DICT_CODE = 'CALW_GROUP' \n"
					+ "WHERE  T.KANBAN_CODE = ?\n" + "  AND T3.WORK_CLASS =?\n" + "	AND T.DATA_AUTH = ?";
			list = daoSupport.queryForMapList(sql2, kbCode, workClass, dataAuth);
		}
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * ppm
	 * 
	 * @param dataAuth
	 * @param whCode
	 * @return
	 */
	public List<Map<String, Object>> kanbanPPMInfo(String dataAuth, String whId,String dateStr) {
		String dbType = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(dbType) || "dm".equals(dbType)) {
			sql = "SELECT AREA_SN,AREA_ID,MO_NUMBER,WORK_STATIONID,COUNT_QTY,NG_QTY,OK_QTY,\r\n" + 
					"       CASE WHEN COUNT_QTY =0 THEN 0 ELSE ROUND(TO_NUMBER(OK_QTY)/TO_NUMBER(COUNT_QTY) *1000000,6) END PPM\r\n" + 
					"    FROM (  \r\n" + 
					"  SELECT A.PARENT_SN AREA_SN,MAX(A.PARENT_ID) AREA_ID,A.MO_NUMBER,A.WORK_STATIONID,MAX(A.WORK_STATIONNAME) WORK_STATIONNAME, \r\n" + 
					"     COUNT(1) COUNT_QTY,   \r\n" + 
					"     SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 0 ELSE 1 END) OK_QTY,\r\n" + 
					"     SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 1 ELSE 0 END) NG_QTY       FROM (\r\n" + 
					"    SELECT T2.PARENT_SN ,T2.PARENT_ID,T.MO_NUMBER,T.WORK_STATIONID,T.WORK_STATIONNAME, T.ERROR_FLAG,\r\n" + 
					"      ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T2.PARENT_ID,T.WORK_STATIONSN ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC )RN \r\n" + 
					"    FROM T_WIP_DETAIL T         LEFT JOIN T_CO_GROUP T1  \r\n" + 
					"         ON  T.GROUP_CODE =T1.GROUP_CODE \r\n" + 
					"         AND T.DATA_AUTH =T1.DATA_AUTH \r\n" + 
					"        LEFT JOIN T_CO_AREA T2            ON T.WORK_STATIONID =T2.ID \r\n" + 
					"        LEFT JOIN T_CO_AREA T3            ON T2.PARENT_ID =T3.ID \r\n" + 
					"        LEFT JOIN T_WIP_ERROR T4            ON T.ID =T4.WD_ID \r\n" + 
					"      WHERE T.IN_TIME >= to_date(?,'yyyy-MM-dd')  \r\n" + 
					"          AND  T.IN_TIME  < to_date(?,'yyyy-MM-dd') +1\r\n" + 
					"          AND T1.GROUP_TYPE ='2'            \r\n" + 
					"          AND T3.PARENT_ID =?\r\n" + 
					"          AND T.DATA_AUTH =? \r\n" + 
					"          AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y'      ) A\r\n" + 
					"      WHERE RN='1'        \r\n" + 
					"      GROUP BY A.MO_NUMBER,A.WORK_STATIONID,A.PARENT_SN   )A";
		} else {
			sql = "SELECT AREA_SN,AREA_ID,MO_NUMBER,WORK_STATIONID,COUNT_QTY,NG_QTY,OK_QTY,\r\n" + 
					"			 CASE WHEN COUNT_QTY =0 THEN 0 ELSE ROUND(OK_QTY::NUMERIC/COUNT_QTY::NUMERIC *1000000,6) END PPM\r\n" + 
					"		FROM ( 	\r\n" + 
					"	SELECT A.PARENT_SN AREA_SN,MAX(A.PARENT_ID) AREA_ID,A.MO_NUMBER,A.WORK_STATIONID,MAX(A.WORK_STATIONNAME) WORK_STATIONNAME, \r\n" + 
					"		 COUNT(1) COUNT_QTY,	 \r\n" + 
					"		 SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 0 ELSE 1 END) OK_QTY,\r\n" + 
					"		 SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 1 ELSE 0 END) NG_QTY 	  	FROM (\r\n" + 
					"		SELECT T2.PARENT_SN ,T2.PARENT_ID,T.MO_NUMBER,T.WORK_STATIONID,T.WORK_STATIONNAME, T.ERROR_FLAG,\r\n" + 
					"			ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T2.PARENT_ID,T.WORK_STATIONSN ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC )RN \r\n" + 
					"		FROM T_WIP_DETAIL T  				LEFT JOIN T_CO_GROUP T1  \r\n" + 
					"				 ON  T.GROUP_CODE =T1.GROUP_CODE \r\n" + 
					"				 AND T.DATA_AUTH =T1.DATA_AUTH \r\n" + 
					"				LEFT JOIN T_CO_AREA T2   					ON T.WORK_STATIONID =T2.ID \r\n" + 
					"				LEFT JOIN T_CO_AREA T3   					ON T2.PARENT_ID =T3.ID \r\n" + 
					"				LEFT JOIN T_WIP_ERROR T4   					ON T.ID =T4.WD_ID \r\n" + 
					"			WHERE T.IN_TIME >= to_date(?,'yyyy-MM-dd')  \r\n" + 
					"					AND  T.IN_TIME  < to_date(?,'yyyy-MM-dd') +1\r\n" + 
					"					AND T1.GROUP_TYPE ='2'   					\r\n" + 
					"					AND T3.PARENT_ID =?\r\n" + 
					"					AND T.DATA_AUTH =? \r\n" + 
					"					AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y' 			) A\r\n" + 
					"			WHERE RN='1'	  		\r\n" + 
					"			GROUP BY A.MO_NUMBER,A.WORK_STATIONID,A.PARENT_SN  	)A";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { dateStr,dateStr,whId, dataAuth });
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 工厂日历
	 * 
	 * @param whCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> kanbanCaladerInfo(String whCode, String dataAuth) {
		String sql = "";
		sql = "	SELECT\r\n" + "	T1.WORK_BEGIN,T1.WORK_END,T1.WORK_CLASS,T2.VALUE AS WORK_CLASS_NAME,t1.CROSS_DAY \r\n"
				+ "FROM\r\n" + "	T_CO_CALENDAR t \r\n"
				+ "	LEFT JOIN T_CO_CALENDAR_WORKTIME T1 ON t1.CALENDAR_ID=T.ID\r\n"
				+ "	LEFT JOIN SY_DICT_VAL T2 ON t2.DICT_CODE='CALW_GROUP' AND T2.CODE=T1.work_class\r\n" + "WHERE\r\n"
				+ "	t.AREA_SN = ? \r\n" + "	AND t.DATA_AUTH = ? ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { whCode, dataAuth });
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 产品数量
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> productNum(String workShopId, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "select T.MODEL_CODE AS PRODUCT_NAME, SUM(T.PRO_QTY)AS PRODUCT_NUM   \r\n"
					+ "  FROM T_WIP_TRACKING T \r\n" + "  LEFT JOIN T_CO_AREA T1\r\n"
					+ "    ON T.WORK_STATIONID =T1.ID \r\n" + "  LEFT JOIN T_CO_AREA T2 \r\n"
					+ "    ON T1.PARENT_ID =T2.ID\r\n" + "  WHERE T2.PARENT_ID=? \r\n" + "    AND T.DATA_AUTH =?\r\n"
					+ "    AND ROUTE_END='Y'\r\n" + "    AND T.IN_TIME >= trunc(sysdate)\r\n"
					+ "    AND T.IN_TIME < trunc(sysdate)+1\r\n" + "  GROUP BY  T.MODEL_CODE\r\n"
					+ "  ORDER BY SUM(T.PRO_QTY) DESC ";

		} else {
			sql = "select T.MODEL_CODE AS PRODUCT_NAME, SUM(T.PRO_QTY)AS PRODUCT_NUM \r\n"
					+ "	FROM T_WIP_TRACKING T \r\n" + "	LEFT JOIN T_CO_AREA T1\r\n"
					+ "	  ON T.WORK_STATIONID =T1.ID \r\n" + "	LEFT JOIN T_CO_AREA T2 \r\n"
					+ "	  ON T1.PARENT_ID =T2.ID\r\n" + "	WHERE T2.PARENT_ID=?\r\n" + "	  AND T.DATA_AUTH =? \r\n"
					+ "	  AND ROUTE_END='Y'\r\n" + "		AND T.IN_TIME >= NOW()::DATE\r\n"
					+ "		AND T.IN_TIME < NOW()::DATE  + INTERVAL '1 DAY'\r\n" + "	GROUP BY  T.MODEL_CODE\r\n"
					+ "	ORDER BY SUM(T.PRO_QTY) DESC ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, workShopId, dataAuth);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * AOP不良
	 * 
	 * @param whCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> aoiBad(String workShopId, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT B.ERROR_NAME AOI_NO, B.BAD_NUM AOIBAD_NUM\r\n"
					+ "  FROM (SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM, A.ERROR_NAME\r\n"
					+ "          FROM T_WIP_ERROR T\r\n" + "          LEFT JOIN T_CO_ERROR_CODE A\r\n"
					+ "            ON T.ERROR_CODE = A.ERROR_CODE\r\n" + "           AND T.DATA_AUTH = A.DATA_AUTH\r\n"
					+ "          LEFT JOIN T_CO_AREA T1\r\n" + "            ON T.WORK_STATIONID = T1.ID\r\n"
					+ "          LEFT JOIN T_CO_AREA T2\r\n" + "            ON T1.PARENT_ID =T2.ID\r\n"
					+ "         WHERE T.CREATE_TIME = TRUNC(SYSDATE)\r\n"
					+ "           AND T.CREATE_TIME = TRUNC(SYSDATE) + 1\r\n" + "           AND T.DATA_AUTH = ?\r\n"
					+ "           AND T2.PARENT_ID = ?\r\n"
					+ "           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) "
					+ "         GROUP BY A.ERROR_NAME\r\n" + "         ORDER BY BAD_NUM DESC) B\r\n"
					+ " WHERE ROWNUM <= 5\r\n";
		} else {
			sql = " SELECT B.ERROR_NAME AOI_NO, B.BAD_NUM AOIBAD_NUM\r\n"
					+ "  FROM (SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM, A.ERROR_NAME\r\n"
					+ "          FROM T_WIP_ERROR T\r\n" + "          LEFT JOIN T_CO_ERROR_CODE A\r\n"
					+ "            ON T.ERROR_CODE = A.ERROR_CODE\r\n" + "           AND T.DATA_AUTH = A.DATA_AUTH\r\n"
					+ "          LEFT JOIN T_CO_AREA T1\r\n" + "            ON T.WORK_STATIONID = T1.ID\r\n"
					+ "          LEFT JOIN T_CO_AREA T2\r\n" + "            ON T1.PARENT_ID =T2.ID\r\n"
					+ "         WHERE T.CREATE_TIME >= now()::date\r\n"
					+ "           AND T.CREATE_TIME <  now()::date + INTERVAL '1 day'\r\n"
					+ "           AND T.DATA_AUTH =?\r\n" + "           AND T2.PARENT_ID =?\r\n"
					+ "           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) "
					+ "         GROUP BY A.ERROR_NAME\r\n" + "         ORDER BY BAD_NUM DESC) B\r\n" + " LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, workShopId);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体直通率对比
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> linePassRate(String workShopId, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,area_id, area_sn,\r\n"
					+ "                 case when count_qty = 0 then 0 else  round(to_number(oK_qty)/ to_number(count_qty),4) END fyp_rate \r\n"
					+ "              from  \r\n" + "               ( \r\n"
					+ "                SELECT TO_CHAR(IN_TIME, 'HH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,area_id,max(area_sn)area_sn, \r\n"
					+ "                       SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty \r\n"
					+ "                      FROM ( \r\n"
					+ "                        SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,T1.parent_id area_id,T2.area_sn, \r\n"
					+ "                                   ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T1.PARENT_ID,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN  \r\n"
					+ "                              FROM T_WIP_DETAIL T  \r\n"
					+ "                              LEFT JOIN T_CO_AREA T1  \r\n"
					+ "                                ON T.WORK_STATIONID = T1.ID  \r\n"
					+ "                              LEFT JOIN T_CO_AREA T2  \r\n"
					+ "                                ON T1.PARENT_ID =t2.ID \r\n"
					+ "                   LEFT JOIN T_WIP_ERROR T4  \r\n"
					+ "                        ON T.ID =T4.WD_ID           \r\n"
					+ "                             WHERE T2.PARENT_ID = ?\r\n"
					+ "                               AND T.DATA_AUTH =?  \r\n"
					+ "                               AND T.IN_TIME >= trunc(sysdate) \r\n"
					+ "                               AND T.IN_TIME < trunc(sysdate)+1 \r\n"
					+ "                     AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y'  \r\n"
					+ "                            ) A  \r\n" + "                     WHERE RN = '1' \r\n"
					+ "                  GROUP BY TO_CHAR(IN_TIME, 'HH24'),area_id,WORK_STATIONSN \r\n"
					+ "                )B";
		} else {
			sql = "select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,area_id,\r\n"
					+ "			 				 case when count_qty = 0 then 0 else  round(oK_qty::NUMERIC/ count_qty::NUMERIC,4) END fyp_rate,\r\n"
					+ "							 area_sn\r\n" + "			 			from \r\n"
					+ "			 			 (\r\n"
					+ "			 				SELECT TO_CHAR(IN_TIME, 'FMHH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,area_id,max(area_sn)area_sn,\r\n"
					+ "			 							 SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty\r\n"
					+ "			 							FROM (\r\n"
					+ "			 								SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,T1.parent_id area_id, T2.area_sn,\r\n"
					+ "			 													 ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T1.PARENT_ID,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN \r\n"
					+ "			 											FROM T_WIP_DETAIL T \r\n"
					+ "			 											LEFT JOIN T_CO_AREA T1 \r\n"
					+ "			 												ON T.WORK_STATIONID = T1.ID \r\n"
					+ "			 											LEFT JOIN T_CO_AREA T2 \r\n"
					+ "			 											  ON T1.PARENT_ID =t2.ID\r\n"
					+ "														LEFT JOIN T_WIP_ERROR T4 \r\n"
					+ "					  				   					  ON T.ID =T4.WD_ID			 		\r\n"
					+ "			 										 WHERE T2.PARENT_ID = ?\r\n"
					+ "			 											 AND T.DATA_AUTH =? \r\n"
					+ "			 											 AND T.IN_TIME >= now()::date \r\n"
					+ "			 											 AND T.IN_TIME < now()::date+ INTERVAL '1 day'\r\n"
					+ "														 AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y' 		 		\r\n"
					+ "			 										) A \r\n"
					+ "			 						 WHERE RN = '1'\r\n"
					+ "			 					GROUP BY TO_CHAR(IN_TIME, 'FMHH24'),area_id,WORK_STATIONSN\r\n"
					+ "			 				)B";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, workShopId, dataAuth);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 时段产量
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> timeForWorkShop(String whId, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT B.TIMEPUT_NO,COALESCE(A2.TIMEPUT_NUM,B.TIMEPUT_NUM) AS  TIMEPUT_NUM FROM ( \r\n "
					+"SELECT CONCAT(TO_CHAR(IN_TIME, 'FMHH24'),'点') TIMEPUT_NO, SUM(PRO_QTY) TIMEPUT_NUM \r\n"
					+ "  FROM (SELECT T.IN_TIME, T.PRO_QTY\r\n" + "          FROM T_WIP_DETAIL T\r\n"
					+ "          LEFT JOIN T_CO_AREA T1\r\n" + "            ON T.WORK_STATIONID = T1.ID\r\n"
					+ "          LEFT JOIN T_CO_AREA T2\r\n" + "            ON T1.PARENT_ID=T2.ID\r\n"
					+ "         WHERE T2.PARENT_ID = ?\r\n" + "           AND T.DATA_AUTH = ?\r\n"
					+ "           AND T.IN_TIME >= TRUNC(SYSDATE)\r\n"
					+ "           AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n"
					+ "           AND T.ROUTE_END = 'Y' AND T.SC_END = 'N' \r\n" + "        UNION \r\n"
					+ "        SELECT IN_TIME, PRO_QTY\r\n" + "          FROM (SELECT T.IN_TIME,\r\n"
					+ "                       T.PRO_QTY,\r\n"
					+ "                       ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n"
					+ "                  FROM T_WIP_DETAIL T\r\n" + "                  LEFT JOIN T_CO_AREA T1\r\n"
					+ "                    ON T.WORK_STATIONID = T1.ID\r\n"
					+ "                  LEFT JOIN T_CO_AREA T2\r\n" + "                    ON T1.PARENT_ID=T2.ID\r\n"
					+ "                 WHERE T2.PARENT_ID =?\r\n" + "                   AND T.DATA_AUTH =?\r\n"
					+ "                   AND T.IN_TIME >= TRUNC(SYSDATE)\r\n"
					+ "                   AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n"
					+ "                   AND T.SC_END = 'Y') D\r\n" + "         WHERE RN = '1') A\r\n"
					+ " GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A2\r\n"
					+ " RIGHT JOIN  (SELECT  \r\n"  
					+ "                        CONCAT(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)/24,'FMHH24'),'点') AS TIMEPUT_NO, \r\n"  
					+ "                        CAST(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)/24,'FMHH24') AS INT) AS H, \r\n"  
					+ "                         0 AS TIMEPUT_NUM  \r\n"  
					+ "                         FROM DUAL CONNECT BY LEVEL <= COALESCE((SELECT CAST(TO_CHAR(G.WORK_END,'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C   \r\n"  
					+ "                         LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE  \r\n"  
					+ "                        LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID  \r\n"  
					+ "                        LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS    \r\n"  
					+ "                        WHERE AREA_ID =? AND ROWNUM =1 ),19) ORDER BY H) B   \r\n" 
					+ "                       ON A2.TIMEPUT_NO = B.TIMEPUT_NO where B.H >=  COALESCE((SELECT CAST(TO_CHAR(G.WORK_BEGIN,'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C   \r\n"  
					+ "                        LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE  \r\n"  
					+ "                       LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID  \r\n"  
					+ "                       LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS  \r\n"  
					+ "                        WHERE AREA_ID =? AND ROWNUM =1 ),8) ORDER BY B.H";
					
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, whId, dataAuth, whId,
					dataAuth,whId,whId);
		} else {
			sql = "SELECT B.TIMEPUT_NO,COALESCE(A2.TIMEPUT_NUM,B.TIMEPUT_NUM) AS  TIMEPUT_NUM FROM ( \r\n "
					+"SELECT CONCAT(TO_CHAR(IN_TIME, 'FMHH24'),'点') TIMEPUT_NO, SUM(PRO_QTY) TIMEPUT_NUM \r\n"
					+ "  FROM (SELECT T.IN_TIME, T.PRO_QTY\r\n" + "          FROM T_WIP_DETAIL T\r\n"
					+ "          LEFT JOIN T_CO_AREA T1\r\n" + "            ON T.WORK_STATIONID = T1.ID\r\n"
					+ "          LEFT JOIN T_CO_AREA T2\r\n" + "            ON T1.PARENT_ID=T2.ID\r\n"
					+ "         WHERE T2.PARENT_ID = ?\r\n" + "           AND T.DATA_AUTH = ?\r\n"
					+ "           AND T.IN_TIME >= now()::date\r\n"
					+ "           AND T.IN_TIME < NOW()::DATE  + INTERVAL '1 DAY'\r\n"
					+ "           AND T.ROUTE_END = 'Y' AND T.SC_END = 'N' \r\n" + "        UNION \r\n"
					+ "        SELECT IN_TIME, PRO_QTY\r\n" + "          FROM (SELECT T.IN_TIME,\r\n"
					+ "                       T.PRO_QTY,\r\n"
					+ "                       ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n"
					+ "                  FROM T_WIP_DETAIL T\r\n" + "                  LEFT JOIN T_CO_AREA T1\r\n"
					+ "                    ON T.WORK_STATIONID = T1.ID\r\n"
					+ "                  LEFT JOIN T_CO_AREA T2\r\n" + "                    ON T1.PARENT_ID=T2.ID\r\n"
					+ "                 WHERE T2.PARENT_ID = ?\r\n" + "                   AND T.DATA_AUTH = ?\r\n"
					+ "                   AND T.IN_TIME >= now()::date\r\n"
					+ "                   AND T.IN_TIME < NOW()::DATE  + INTERVAL '1 DAY'\r\n"
					+ "                   AND T.SC_END = 'Y') D \r\n" + "         WHERE RN = '1') A\r\n"
					+ " GROUP BY TO_CHAR(IN_TIME, 'FMHH24')  ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A2\r\n"
					+ " RIGHT JOIN  (SELECT CONCAT(TO_CHAR(HOUR,'FMHH24'),'点') AS TIMEPUT_NO,CAST(TO_CHAR(HOUR,'FMHH24') AS INT) H, 0 AS TIMEPUT_NUM \r\n"  
					+ "                                           FROM GENERATE_SERIES( '2024-01-01 00:00'::TIMESTAMP,'2024-01-01 23:00','1 hour') HOUR ) B \r\n"  
					+ "                                       ON A2.TIMEPUT_NO = B.TIMEPUT_NO where B.H IN (\r\n"  
					+ "                    SELECT GENERATE_SERIES(CAST(TO_CHAR(G.WORK_BEGIN,'FMHH24') AS INT),\r\n"  
					+ "                     CAST(TO_CHAR(G.WORK_END,'FMHH24') AS INT)) FROM T_CO_KANBAN_CONFIG C  \r\n"  
					+ "                                       LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n"  
					+ "                                       LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n"  
					+ "                                       LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN= G.AREA_SN AND D.work_class = G.WORK_CLASS \r\n"  
					+ "                                       WHERE AREA_ID =? )  ";
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, whId, dataAuth, whId,
					dataAuth,whId);
		}
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	public List<Map<String, Object>> timeProductionForWorkShop(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		Map<String, String> params = new HashMap<String, String>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT\r\n" + "	TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + "	SUM_CHECK,\r\n"
					+ "	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + "	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + "FROM\r\n"
					+ "	T_CO_TECHNICS T1\r\n" + "LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + "	T2.TECH_ID = T1.ID\r\n"
					+ "LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + "WHERE\r\n"
					+ "	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n"
					+ "	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + "	T3.GROUP_CODE\r\n" + "FROM\r\n"
					+ "	T_CO_TECHNICS T1\r\n" + "LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + "	T2.TECH_ID = T1.ID\r\n"
					+ "LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + "WHERE\r\n"
					+ "	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n"
					+ "	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n"
					+ "	SUM(CASE WHEN ERROR_FLAG = '3' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n"
					+ "FROM\r\n"
					+ "	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG FROM \r\n"
					+ "	(\r\n" + "	SELECT\r\n" + "		A.BEGIN_TIME,\r\n" + "		A.SUM_CHECK,\r\n"
					+ "		A.AREA_SN,\r\n" + "		A.MO_NUMBER,\r\n" + "		A.PRO_SN,\r\n" + "		B.PRO_QTY,\r\n"
					+ "		B.GROUP_CODE,\r\n" + "		B.ERROR_FLAG\r\n" + "	FROM\r\n" + "		(\r\n"
					+ "		SELECT \r\n" + "			T1.IN_TIME AS BEGIN_TIME,\r\n"
					+ "			MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + "			T3.AREA_SN,\r\n"
					+ "			T1.MO_NUMBER,\r\n" + "			T1.PRO_SN,\r\n" + "			T1.ID\r\n"
					+ "		FROM T_WIP_DETAIL T1\r\n" + "		LEFT JOIN T_PM_MO_BASE T2 ON\r\n"
					+ "					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + "		LEFT JOIN T_CO_AREA T3 ON\r\n"
					+ "			T2.AREA_ID = T3.ID\r\n" + "		LEFT JOIN T_CO_BOM T5 ON\r\n"
					+ "			T2.MODEL_CODE_ID = T5.ID\r\n" + "		LEFT JOIN T_CO_ITEM T4 ON\r\n"
					+ "			T5.ITEM_CODE_ID = T4.ID\r\n" + "		WHERE\r\n" + "			1 = 1\r\n"
					+ "			AND T1.DATA_AUTH = :DATA_AUTH\r\n"
					+ "			AND T3.ID IN (SELECT AREA.ID AS AREA_SN FROM(\r\n"
					+ "							select t.AREA_SN,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE=:KBCODE) A\r\n"
					+ "							LEFT JOIN T_CO_AREA AREA ON  AREA.PARENT_SN=A.AREA_SN)\r\n"
					+ "				AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =TO_CHAR(SYSDATE ,'yyyy-MM-dd')\r\n"
					+ "--			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n"
					+ "		GROUP BY\r\n" + "			T3.AREA_SN,\r\n" + "			T1.MO_NUMBER,\r\n"
					+ "			T1.PRO_SN,\r\n" + "			T1.ID,\r\n" + "			T1.IN_TIME) A\r\n"
					+ "	LEFT JOIN (\r\n" + "		SELECT\r\n" + "			T.ID,\r\n"
					+ "			       T.PRO_SN,\r\n" + "			       T.PRO_QTY,\r\n"
					+ "			       T.GROUP_CODE,\r\n" + "			       T.MO_NUMBER,\r\n"
					+ "			       T.ERROR_FLAG,\r\n" + "			       T10.PROJECT_NO,\r\n"
					+ "			       T.IN_TIME\r\n" + "		FROM\r\n" + "			T_WIP_DETAIL T\r\n"
					+ "		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + "				ON\r\n"
					+ "			T10.ID = T.PROJECT_ID) B ON\r\n"
					+ "		B.ID = A.ID ) GROUP BY AREA_SN,MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK) WIP\r\n"
					+ "WHERE GROUP_CODE IS NOT NULL \r\n" + "GROUP BY\r\n" + "	SUM_CHECK, AREA_SN";
		} else {
			sql = "SELECT\r\n" + "TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + "SUM_CHECK,\r\n" + "SUM(\r\n"
					+ "CASE\r\n" + "WHEN GROUP_CODE = (\r\n" + "SELECT\r\n" + "T3.GROUP_CODE AS MO_INPUT_ID\r\n"
					+ "FROM\r\n" + "T_CO_TECHNICS T1\r\n" + "LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n"
					+ "T2.TECH_ID = T1.ID\r\n" + "LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID = T3.ID\r\n"
					+ "WHERE\r\n" + "T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + ")\r\n" + "AND ERROR_FLAG = '0'\r\n"
					+ "THEN COALESCE(PRO_QTY, 0)\r\n" + "ELSE 0\r\n" + "END\r\n" + ") AS PM_INPUT,\r\n" + "SUM(\r\n"
					+ "CASE\r\n" + "WHEN GROUP_CODE = (\r\n" + "SELECT\r\n" + "T3.GROUP_CODE\r\n" + "FROM\r\n"
					+ "T_CO_TECHNICS T1\r\n" + "LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + "T2.TECH_ID = T1.ID\r\n"
					+ "LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID = T3.ID\r\n" + "WHERE\r\n"
					+ "T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + ")\r\n" + "AND ERROR_FLAG = '0'\r\n"
					+ "THEN COALESCE(PRO_QTY, 0)\r\n" + "ELSE 0\r\n" + "END\r\n" + ") AS PM_OUTPUT,\r\n" + "SUM(\r\n"
					+ "CASE\r\n" + "WHEN ERROR_FLAG = '1'\r\n" + "THEN COALESCE(PRO_QTY, 0)\r\n" + "ELSE 0\r\n"
					+ "END\r\n" + ") AS NG_QTY,\r\n" + "SUM(\r\n" + "CASE\r\n" + "WHEN ERROR_FLAG = '3'\r\n"
					+ "THEN COALESCE(PRO_QTY, 0)\r\n" + "ELSE 0\r\n" + "END\r\n" + ") AS SCRAP_QTY\r\n" + "FROM\r\n"
					+ "(\r\n" + "SELECT\r\n" + "MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n" + "SUM_CHECK,\r\n" + "AREA_SN,\r\n"
					+ "MO_NUMBER,\r\n" + "PRO_SN,\r\n" + "MAX(PRO_QTY) AS PRO_QTY,\r\n" + "GROUP_CODE,\r\n"
					+ "MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + "FROM\r\n" + "(\r\n" + "SELECT\r\n" + "A.BEGIN_TIME,\r\n"
					+ "A.SUM_CHECK,\r\n" + "A.AREA_SN,\r\n" + "A.MO_NUMBER,\r\n" + "A.PRO_SN,\r\n" + "B.PRO_QTY,\r\n"
					+ "B.GROUP_CODE,\r\n" + "B.ERROR_FLAG\r\n" + "FROM\r\n" + "(\r\n" + "SELECT\r\n"
					+ "T1.IN_TIME AS BEGIN_TIME,\r\n" + "MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + "T3.AREA_SN,\r\n"
					+ "T1.MO_NUMBER,\r\n" + "T1.PRO_SN,\r\n" + "T1.ID\r\n" + "FROM\r\n" + "T_WIP_DETAIL T1\r\n"
					+ "LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + "T1.MO_NUMBER = T2.MO_NUMBER\r\n"
					+ "LEFT JOIN T_CO_AREA T3 ON\r\n" + "T2.AREA_ID = T3.ID\r\n" + "LEFT JOIN T_CO_BOM T5 ON\r\n"
					+ "T2.MODEL_CODE_ID = T5.ID\r\n" + "LEFT JOIN T_CO_ITEM T4 ON\r\n" + "T5.ITEM_CODE_ID = T4.ID\r\n"
					+ "WHERE\r\n" + "1 = 1\r\n" + "AND T1.DATA_AUTH =:DATA_AUTH\r\n" + "AND T3.ID IN (\r\n"
					+ "SELECT\r\n" + "AREA.ID AS AREA_SN\r\n" + "FROM\r\n" + "(\r\n" + "SELECT\r\n" + "t.AREA_SN,\r\n"
					+ "T.KANBAN_NAME\r\n" + "FROM\r\n" + "T_CO_KANBAN_CONFIG t\r\n" + "WHERE\r\n" + "1 = 1\r\n"
					+ "AND T.KANBAN_CODE = :kbCode\r\n" + ") A\r\n"
					+ "LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n" + ")\r\n"
					+ "AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(CURRENT_DATE, 'yyyy-MM-dd')\r\n"
					+ "-- AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n"
					+ "GROUP BY\r\n" + "T3.AREA_SN,\r\n" + "T1.MO_NUMBER,\r\n" + "T1.PRO_SN,\r\n" + "T1.ID,\r\n"
					+ "T1.IN_TIME\r\n" + ") A\r\n" + "LEFT JOIN (\r\n" + "SELECT\r\n" + "T.ID,\r\n" + "T.PRO_SN,\r\n"
					+ "T.PRO_QTY,\r\n" + "T.GROUP_CODE,\r\n" + "T.MO_NUMBER,\r\n" + "T.ERROR_FLAG,\r\n"
					+ "T10.PROJECT_NO,\r\n" + "T.IN_TIME\r\n" + "FROM\r\n" + "T_WIP_DETAIL T\r\n"
					+ "LEFT JOIN T_PM_PROJECT_BASE T10 ON\r\n" + "T10.ID = T.PROJECT_ID\r\n" + ") B ON\r\n"
					+ "B.ID = A.ID\r\n" + ") C\r\n" + "GROUP BY\r\n" + "AREA_SN,\r\n" + "MO_NUMBER,\r\n"
					+ "GROUP_CODE,\r\n" + "PRO_SN,\r\n" + "SUM_CHECK\r\n" + ") WIP\r\n" + "WHERE\r\n"
					+ "GROUP_CODE IS NOT NULL\r\n" + "GROUP BY\r\n" + "SUM_CHECK,\r\n" + "AREA_SN";
		}
		params.put("KBCODE", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, params);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 预警信息
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> preWarnInfo(String whId, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT ROWNUM, AA.* \r\n" + "    FROM (SELECT \r\n"
					+ "       TO_CHAR( T.ALARM_TIME, 'mm/dd hh24:mi:ss' ) WARN_TIME, \r\n"
					+ "       T.CONTENT WARN_CONTENT, \r\n" + "       B.VALUE WARN_TYPE \r\n" + "      FROM \r\n"
					+ "       T_QC_WARNING_LOG T  \r\n" + "       LEFT JOIN T_CO_AREA A ON T.AREA_ID = A.ID \r\n"
					+ "       LEFT JOIN T_CO_AREA C ON C.ID=A.PARENT_ID \r\n" + "       LEFT JOIN SY_DICT_VAL B \r\n"
					+ "       ON T.ALARM_TYPE = B.CODE \r\n" + "       AND B.DICT_CODE ='QC_ALARM_TYPE' \r\n"
					+ "      WHERE T.DATA_AUTH =?\r\n" + "        AND C.ID=?\r\n"
					+ "        ORDER BY T.ALARM_TIME DESC\r\n" + "    ) AA ";
		} else {
			sql = "SELECT\r\n" + "   row_number() OVER(ORDER BY T.ALARM_TIME DESC) AS rownum,\r\n"
					+ "	TO_CHAR( T.ALARM_TIME, 'mm/dd hh24:mi:ss' ) WARN_TIME,\r\n" + "	T.CONTENT WARN_CONTENT,\r\n"
					+ "	B.VALUE WARN_TYPE\r\n" + "FROM\r\n" + "	T_QC_WARNING_LOG T \r\n"
					+ "	LEFT JOIN T_CO_AREA A ON T.AREA_ID = A.ID\r\n"
					+ "	LEFT JOIN T_CO_AREA C ON C.ID=A.PARENT_ID\r\n" + "	LEFT JOIN SY_DICT_VAL B\r\n"
					+ "	ON T.ALARM_TYPE = B.CODE\r\n" + "	AND B.DICT_CODE ='QC_ALARM_TYPE'\r\n"
					+ "WHERE T.DATA_AUTH =?\r\n" + "  AND C.ID=?";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, whId);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体对比
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> lineRateCompare(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT\r\n" + " SUM_CHECK AS COMPARE_NO,\r\n" + " SUM(CASE\r\n"
					+ "         WHEN GROUP_CODE = (SELECT T3.GROUP_CODE\r\n"
					+ "                              FROM T_CO_TECHNICS T1\r\n"
					+ "                              LEFT JOIN T_CO_TECHNICS_ROUTE T2\r\n"
					+ "                                ON T2.TECH_ID = T1.ID\r\n"
					+ "                              LEFT JOIN T_CO_GROUP T3\r\n"
					+ "                                ON T2.END_GROUP_ID = T3.ID\r\n"
					+ "                             WHERE T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN\r\n"
					+ "          COALESCE(PRO_QTY, 0)\r\n" + "         ELSE\r\n" + "          0\r\n"
					+ "     END) AS COMPARE_NUM\r\n" + "  FROM (SELECT MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n"
					+ "               SUM_CHECK,\r\n" + "               AREA_SN,\r\n" + "               MO_NUMBER,\r\n"
					+ "               PRO_SN,\r\n" + "               MAX(PRO_QTY) AS PRO_QTY,\r\n"
					+ "               GROUP_CODE,\r\n" + "               MAX(ERROR_FLAG) AS ERROR_FLAG\r\n"
					+ "          FROM (SELECT A.BEGIN_TIME,\r\n" + "                       A.SUM_CHECK,\r\n"
					+ "                       A.AREA_SN,\r\n" + "                       A.MO_NUMBER,\r\n"
					+ "                       A.PRO_SN,\r\n" + "                       B.PRO_QTY,\r\n"
					+ "                       B.GROUP_CODE,\r\n" + "                       B.ERROR_FLAG\r\n"
					+ "                  FROM (SELECT T1.IN_TIME AS BEGIN_TIME,\r\n"
					+ "                               MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n"
					+ "                               T3.AREA_SN,\r\n"
					+ "                               T1.MO_NUMBER,\r\n"
					+ "                               T1.PRO_SN,\r\n" + "                               T1.ID\r\n"
					+ "                          FROM T_WIP_DETAIL T1\r\n"
					+ "                          LEFT JOIN T_PM_MO_BASE T2\r\n"
					+ "                            ON T1.MO_NUMBER = T2.MO_NUMBER\r\n"
					+ "                          LEFT JOIN T_CO_AREA T3\r\n"
					+ "                            ON T2.AREA_ID = T3.ID\r\n"
					+ "                          LEFT JOIN T_CO_BOM T5\r\n"
					+ "                            ON T2.MODEL_CODE_ID = T5.ID\r\n"
					+ "                          LEFT JOIN T_CO_ITEM T4\r\n"
					+ "                            ON T5.ITEM_CODE_ID = T4.ID\r\n"
					+ "                         WHERE 1 = 1\r\n" + "                           AND T1.DATA_AUTH =?\r\n"
					+ "                           AND T3.ID IN (SELECT AREA.ID AS AREA_SN\r\n"
					+ "                                           FROM (SELECT T.AREA_SN, T.KANBAN_NAME\r\n"
					+ "                                                   FROM T_CO_KANBAN_CONFIG T\r\n"
					+ "                                                  WHERE 1 = 1\r\n"
					+ "                                                    AND T.KANBAN_CODE = ?) A\r\n"
					+ "                                           LEFT JOIN T_CO_AREA AREA\r\n"
					+ "                                             ON AREA.PARENT_SN = A.AREA_SN)\r\n"
					+ "                           AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =\r\n"
					+ "                               TO_CHAR(SYSDATE, 'yyyy-MM-dd')\r\n"
					+ "                         GROUP BY T3.AREA_SN, T1.MO_NUMBER, T1.PRO_SN, T1.ID, T1.IN_TIME) A\r\n"
					+ "                  LEFT JOIN (SELECT T.ID,\r\n"
					+ "                                   T.PRO_SN,\r\n"
					+ "                                   T.PRO_QTY,\r\n"
					+ "                                   T.GROUP_CODE,\r\n"
					+ "                                   T.MO_NUMBER,\r\n"
					+ "                                   T.ERROR_FLAG,\r\n"
					+ "                                   T10.PROJECT_NO,\r\n"
					+ "                                   T.IN_TIME\r\n"
					+ "                              FROM T_WIP_DETAIL T\r\n"
					+ "                              LEFT JOIN T_PM_PROJECT_BASE T10\r\n"
					+ "                                ON T10.ID = T.PROJECT_ID) B\r\n"
					+ "                    ON B.ID = A.ID)\r\n"
					+ "         GROUP BY AREA_SN, MO_NUMBER, GROUP_CODE, PRO_SN, SUM_CHECK) WIP\r\n"
					+ " WHERE GROUP_CODE IS NOT NULL\r\n" + " GROUP BY SUM_CHECK, AREA_SN\r\n" + "";
		} else {
			sql = "SELECT\r\n" + " SUM_CHECK AS COMPARE_NO,\r\n" + " SUM(CASE\r\n"
					+ "         WHEN GROUP_CODE = (SELECT T3.GROUP_CODE\r\n"
					+ "                              FROM T_CO_TECHNICS T1\r\n"
					+ "                              LEFT JOIN T_CO_TECHNICS_ROUTE T2\r\n"
					+ "                                ON T2.TECH_ID = T1.ID\r\n"
					+ "                              LEFT JOIN T_CO_GROUP T3\r\n"
					+ "                                ON T2.END_GROUP_ID = T3.ID\r\n"
					+ "                             WHERE T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN\r\n"
					+ "          COALESCE(PRO_QTY, 0)\r\n" + "         ELSE\r\n" + "          0\r\n"
					+ "     END) AS COMPARE_NUM\r\n" + "  FROM (SELECT MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n"
					+ "               SUM_CHECK,\r\n" + "               AREA_SN,\r\n" + "               MO_NUMBER,\r\n"
					+ "               PRO_SN,\r\n" + "               MAX(PRO_QTY) AS PRO_QTY,\r\n"
					+ "               GROUP_CODE,\r\n" + "               MAX(ERROR_FLAG) AS ERROR_FLAG\r\n"
					+ "          FROM (SELECT A.BEGIN_TIME,\r\n" + "                       A.SUM_CHECK,\r\n"
					+ "                       A.AREA_SN,\r\n" + "                       A.MO_NUMBER,\r\n"
					+ "                       A.PRO_SN,\r\n" + "                       B.PRO_QTY,\r\n"
					+ "                       B.GROUP_CODE,\r\n" + "                       B.ERROR_FLAG\r\n"
					+ "                  FROM (SELECT T1.IN_TIME AS BEGIN_TIME,\r\n"
					+ "                               MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n"
					+ "                               T3.AREA_SN,\r\n"
					+ "                               T1.MO_NUMBER,\r\n"
					+ "                               T1.PRO_SN,\r\n" + "                               T1.ID\r\n"
					+ "                          FROM T_WIP_DETAIL T1\r\n"
					+ "                          LEFT JOIN T_PM_MO_BASE T2\r\n"
					+ "                            ON T1.MO_NUMBER = T2.MO_NUMBER\r\n"
					+ "                          LEFT JOIN T_CO_AREA T3\r\n"
					+ "                            ON T2.AREA_ID = T3.ID\r\n"
					+ "                          LEFT JOIN T_CO_BOM T5\r\n"
					+ "                            ON T2.MODEL_CODE_ID = T5.ID\r\n"
					+ "                          LEFT JOIN T_CO_ITEM T4\r\n"
					+ "                            ON T5.ITEM_CODE_ID = T4.ID\r\n"
					+ "                         WHERE 1 = 1\r\n" + "                           AND T1.DATA_AUTH = ?\r\n"
					+ "                           AND T3.ID IN (SELECT AREA.ID AS AREA_SN\r\n"
					+ "                                           FROM (SELECT T.AREA_SN, T.KANBAN_NAME\r\n"
					+ "                                                   FROM T_CO_KANBAN_CONFIG T\r\n"
					+ "                                                  WHERE 1 = 1\r\n"
					+ "                                                    AND T.KANBAN_CODE =? ) A\r\n"
					+ "                                           LEFT JOIN T_CO_AREA AREA\r\n"
					+ "                                             ON AREA.PARENT_SN = A.AREA_SN)\r\n"
					+ "                           AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =\r\n"
					+ "                               TO_CHAR(CURRENT_DATE, 'yyyy-MM-dd')\r\n"
					+ "                         GROUP BY T3.AREA_SN, T1.MO_NUMBER, T1.PRO_SN, T1.ID, T1.IN_TIME\r\n"
					+ "												 ) A\r\n"
					+ "                  LEFT JOIN (SELECT T.ID,\r\n"
					+ "                                   T.PRO_SN,\r\n"
					+ "                                   T.PRO_QTY,\r\n"
					+ "                                   T.GROUP_CODE,\r\n"
					+ "                                   T.MO_NUMBER,\r\n"
					+ "                                   T.ERROR_FLAG,\r\n"
					+ "                                   T10.PROJECT_NO,\r\n"
					+ "                                   T.IN_TIME\r\n"
					+ "                              FROM T_WIP_DETAIL T\r\n"
					+ "                              LEFT JOIN T_PM_PROJECT_BASE T10\r\n"
					+ "                                ON T10.ID = T.PROJECT_ID) B\r\n"
					+ "                    ON B.ID = A.ID) C\r\n"
					+ "         GROUP BY AREA_SN, MO_NUMBER, GROUP_CODE, PRO_SN, SUM_CHECK) WIP\r\n"
					+ " WHERE GROUP_CODE IS NOT NULL\r\n" + " GROUP BY SUM_CHECK, AREA_SN\r\n" + "";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, kbCode);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	public List<Map<String, Object>> lineNumber(String workShopId, String dataAuth, String kbCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT   A.MO_NUMBER,AREA_NAME,COALESCE(PRODUCE_COUNT_QTY,0)PRODUCE_COUNT_QTY,COALESCE(PRODUCT_QTY,0)PRODUCT_QTY,STATUS_NAME,MODEL_CODE,ITEM_SPEC,AREA_SN\r\n"
					+ "         FROM (SELECT T.MO_NUMBER,T2.AREA_NAME,\r\n"
					+ "                      C.PLAN_QTY AS PRODUCE_COUNT_QTY,\r\n"
					+ "                      C.OUTPUT_QTY AS PRODUCT_QTY,\r\n"
					+ "                      H.VALUE AS STATUS_NAME,\r\n"
					+ "                      I.ITEM_CODE MODEL_CODE,\r\n"
					+ "                      I.ITEM_SPEC,T2.AREA_SN\r\n" + "               FROM T_PM_MO_BASE T\r\n"
					+ "               LEFT JOIN T_CO_AREA T2\r\n" + "                 ON T.AREA_ID = T2.ID\r\n"
					+ "               LEFT JOIN T_PM_PROJECT_BASE A\r\n" + "                 ON T.PROJECT_ID = A.ID\r\n"
					+ "               LEFT JOIN T_CO_CUSTOMER B\r\n" + "                 ON A.CUST_ID = B.ID\r\n"
					+ "                AND A.DATA_AUTH = B.DATA_AUTH\r\n"
					+ "               LEFT JOIN T_PM_MO_BASE C\r\n"
					+ "                 ON T.MO_NUMBER = C.MO_NUMBER\r\n"
					+ "                AND T.DATA_AUTH = C.DATA_AUTH\r\n"
					+ "               LEFT JOIN SY_DICT_VAL H ON T.STATUS = H.CODE \r\n"
					+ "                  AND H.DICT_CODE = 'MO_STATUS'\r\n" + "              LEFT JOIN T_CO_BOM G\r\n"
					+ "                 ON T.MODEL_CODE_ID = G.ID\r\n"
					+ "                AND T.DATA_AUTH = G.DATA_AUTH\r\n" + "              LEFT JOIN T_CO_ITEM I \r\n"
					+ "                 ON G.ITEM_CODE_ID =I.ID\r\n" + "              WHERE  T.DATA_AUTH = ?\r\n"
					+ "               AND  T2.PARENT_ID =? \r\n"
					+ "          AND (T.STATUS = '2' OR (CASE WHEN T.STATUS = '1' then  TO_CHAR(C.PLAN_START_TIME, 'yyyy-MM-dd') \r\n"
					+ "                 WHEN (T.STATUS ='3' OR T.STATUS = '4') THEN TO_CHAR(C.CLOSE_TIME, 'yyyy-MM-dd') END = TO_CHAR(sysdate, 'yyyy-MM-dd')))\r\n"
					+ "            ) A";
		} else {
			sql = "SELECT    A.MO_NUMBER,AREA_NAME,COALESCE(PRODUCE_COUNT_QTY,0)PRODUCE_COUNT_QTY,COALESCE(PRODUCT_QTY,0)PRODUCT_QTY,STATUS_NAME,MODEL_CODE,ITEM_SPEC,AREA_SN\r\n"
					+ "				 FROM (SELECT T.MO_NUMBER,T2.AREA_NAME,\r\n"
					+ "											C.PLAN_QTY AS PRODUCE_COUNT_QTY,\r\n"
					+ "											C.OUTPUT_QTY AS PRODUCT_QTY,\r\n"
					+ "											H.VALUE AS STATUS_NAME,\r\n"
					+ "											I.ITEM_CODE MODEL_CODE,\r\n"
					+ "											I.ITEM_SPEC,T2.AREA_SN\r\n"
					+ "							 FROM T_PM_MO_BASE T\r\n"
					+ "							 LEFT JOIN T_CO_AREA T2\r\n"
					+ "								 ON T.AREA_ID = T2.ID\r\n"
					+ "							 LEFT JOIN T_PM_PROJECT_BASE A\r\n"
					+ "								 ON T.PROJECT_ID = A.ID\r\n"
					+ "							 LEFT JOIN T_CO_CUSTOMER B\r\n"
					+ "								 ON A.CUST_ID = B.ID\r\n"
					+ "								AND A.DATA_AUTH = B.DATA_AUTH\r\n"
					+ "							 LEFT JOIN T_PM_MO_BASE C\r\n"
					+ "								 ON T.MO_NUMBER = C.MO_NUMBER\r\n"
					+ "								AND T.DATA_AUTH = C.DATA_AUTH\r\n"
					+ "							 LEFT JOIN SY_DICT_VAL H ON T.STATUS = H.CODE \r\n"
					+ "							    AND H.DICT_CODE = 'MO_STATUS'\r\n"
					+ "							LEFT JOIN T_CO_BOM G\r\n"
					+ "								 ON T.MODEL_CODE_ID = G.ID\r\n"
					+ "								AND T.DATA_AUTH = G.DATA_AUTH\r\n"
					+ "							LEFT JOIN T_CO_ITEM I \r\n"
					+ "							   ON G.ITEM_CODE_ID =I.ID\r\n"
					+ "							WHERE  T.DATA_AUTH = ?\r\n"
					+ "							 AND  T2.PARENT_ID =?\r\n"
					+ "					AND (T.STATUS = '2' OR (CASE WHEN T.STATUS = '1' then  TO_CHAR(C.PLAN_START_TIME, 'yyyy-MM-dd') \r\n"
					+ "								 WHEN (T.STATUS ='3' OR T.STATUS = '4') THEN TO_CHAR(C.CLOSE_TIME, 'yyyy-MM-dd') END = TO_CHAR(NOW(), 'yyyy-MM-dd')))\r\n"
					+ "						) A";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, workShopId);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> lineRate(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		Map<String, String> params = new HashMap<String, String>();
		if ("oracle".equals(type) || "dm".equals(type)) {
//			sql = "SELECT A.*, (B.STANDARD_TIME / 60) AS STANDARD_TIME\r\n" + "FROM (\r\n" + "\r\n" + "(SELECT\r\n"
//					+ "	--TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + "	SUM_CHECK AS COMPARE_NO,\r\n"
//					+ "	AREA_SN,\r\n" + "\r\n" + "	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + "	T3.GROUP_CODE\r\n"
//					+ "FROM\r\n" + "	T_CO_TECHNICS T1\r\n" + "LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n"
//					+ "	T2.TECH_ID = T1.ID\r\n" + "LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n"
//					+ "WHERE\r\n"
//					+ "	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS  COMPARE_NUM\r\n"
//					+ "	\r\n" + "FROM\r\n"
//					+ "	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG FROM \r\n"
//					+ "	(\r\n" + "	SELECT\r\n" + "		A.BEGIN_TIME,\r\n" + "		A.SUM_CHECK,\r\n"
//					+ "		A.AREA_SN,\r\n" + "		A.MO_NUMBER,\r\n" + "		A.PRO_SN,\r\n" + "		B.PRO_QTY,\r\n"
//					+ "		B.GROUP_CODE,\r\n" + "		B.ERROR_FLAG\r\n" + "	FROM\r\n" + "		(\r\n"
//					+ "		SELECT \r\n" + "			T1.IN_TIME AS BEGIN_TIME,\r\n"
//					+ "			MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + "			T3.AREA_SN,\r\n"
//					+ "			T1.MO_NUMBER,\r\n" + "			T1.PRO_SN,\r\n" + "			T1.ID\r\n"
//					+ "		FROM T_WIP_DETAIL T1\r\n" + "		LEFT JOIN T_PM_MO_BASE T2 ON\r\n"
//					+ "					T1.MO_NUMBER = T2.MO_NUMBER\r\n" + "		LEFT JOIN T_CO_AREA T3 ON\r\n"
//					+ "			T2.AREA_ID = T3.ID\r\n" + "		LEFT JOIN T_CO_BOM T5 ON\r\n"
//					+ "			T2.MODEL_CODE_ID = T5.ID\r\n" + "		LEFT JOIN T_CO_ITEM T4 ON\r\n"
//					+ "			T5.ITEM_CODE_ID = T4.ID\r\n" + "		WHERE\r\n" + "			1 = 1\r\n"
//					+ "			AND T1.DATA_AUTH = ? \r\n"
//					+ "			AND T3.ID IN (SELECT AREA.ID AS AREA_SN FROM(\r\n"
//					+ "							select t.AREA_SN,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE= ?) A\r\n"
//					+ "							LEFT JOIN T_CO_AREA AREA ON  AREA.PARENT_SN=A.AREA_SN)\r\n"
//					+ "				AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =TO_CHAR(SYSDATE,'yyyy-MM-dd')\r\n"
//					+ "--			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n"
//					+ "		GROUP BY\r\n" + "			T3.AREA_SN,\r\n" + "			T1.MO_NUMBER,\r\n"
//					+ "			T1.PRO_SN,\r\n" + "			T1.ID,\r\n" + "			T1.IN_TIME) A\r\n"
//					+ "	LEFT JOIN (\r\n" + "		SELECT\r\n" + "			T.ID,\r\n"
//					+ "			       T.PRO_SN,\r\n" + "			       T.PRO_QTY,\r\n"
//					+ "			       T.GROUP_CODE,\r\n" + "			       T.MO_NUMBER,\r\n"
//					+ "			       T.ERROR_FLAG,\r\n" + "			       T10.PROJECT_NO,\r\n"
//					+ "			       T.IN_TIME\r\n" + "		FROM\r\n" + "			T_WIP_DETAIL T\r\n"
//					+ "		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + "				ON\r\n"
//					+ "			T10.ID = T.PROJECT_ID) B ON\r\n"
//					+ "		B.ID = A.ID ) GROUP BY AREA_SN,MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK) WIP\r\n"
//					+ "WHERE GROUP_CODE IS NOT NULL \r\n" + "GROUP BY\r\n" + "	SUM_CHECK, AREA_SN) A\r\n"
//					+ "LEFT JOIN T_CO_STANDARD_TIME B ON A.AREA_SN = B.AREA_SN)";
			sql = "SELECT A2.AREA_SN AS OVERALL_NO, \r\n" + 
					"                           COALESCE(CASE WHEN A2.SJ_TIME = 0 THEN 0 ELSE ROUND(a1.NEED_TIME / A2.SJ_TIME, 4) * 100 END, 0) AS OVERALL_RATE \r\n" + 
					"                    FROM \r\n" + 
					"                    ( \r\n" + 
					"                        SELECT SUM(T.PRO_QTY * A.STANDARD_TIME) AS NEED_TIME,T3.AREA_SN\r\n" + 
					"                        FROM T_WIP_DETAIL t \r\n" + 
					"                        LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER AND T.DATA_AUTH = T1.DATA_AUTH \r\n" + 
					"                        LEFT JOIN T_CO_AREA t3 ON T1.AREA_ID = T3.ID \r\n" + 
					"                        left join T_CO_STANDARD_TIME A on A.MODEL_CODE_ID = T1.MODEL_CODE_ID \r\n" + 
					"                        AND A.DATA_AUTH = T.DATA_AUTH AND A.PRODUCT_SIDE = T1.PRODUCT_SIDE \r\n" + 
					"                        WHERE 1=1 \r\n" + 
					"                        AND T.IN_TIME >= SYSDATE AND T.IN_TIME < SYSDATE + 1 \r\n" + 
					"						 AND (T.SC_END = 'Y' OR (T.ROUTE_END = 'Y' AND T.SC_END = 'N'))	\r\n"+	
					"                        AND T.DATA_AUTH = ? \r\n" + 
					"                        AND T3.PARENT_ID = (SELECT AREA_ID FROM T_CO_KANBAN_CONFIG WHERE  KANBAN_CODE = ?) \r\n" + 
					"                        GROUP BY T3.AREA_SN\r\n" + 
					"                    ) A1 \r\n" + 
					"                    RIGHT JOIN \r\n" + 
					"                    ( \r\n" + 
					"                       SELECT \r\n" + 
					"                    	SUM(\r\n" + 
					"                    	((CASE WHEN WORK_BEGIN > NOW_TIME THEN 0  WHEN (NOW_TIME > WORK_BEGIN AND NOW_TIME < WORK_END)\r\n" + 
					"                    	THEN NOW_TIME -WORK_BEGIN WHEN NOW_TIME > WORK_END THEN WORK_END - WORK_BEGIN ELSE 0 END)\r\n" + 
					"                    	-(CASE WHEN NOW_TIME >= REST_END THEN REST_END -REST_BEGIN\r\n" + 
					"                    	  WHEN (NOW_TIME >= REST_BEGIN AND NOW_TIME < REST_END) THEN NOW_TIME -REST_BEGIN\r\n" + 
					"                    	  ELSE 0 END)\r\n" + 
					"                    	- (CASE WHEN  (NOW_TIME >= STOP_END AND  STOP_END > WORK_BEGIN)  THEN STOP_END -STOP_BEGIN\r\n" + 
					"                    	  WHEN (NOW_TIME >= STOP_BEGIN AND NOW_TIME < STOP_END) THEN NOW_TIME -STOP_BEGIN\r\n" + 
					"                    	  ELSE 0 END)\r\n" + 
					"                    	  )*3600*24) AS SJ_TIME,\r\n" + 
					"                    	  AREA_SN\r\n" + 
					"                    	FROM\r\n" + 
					"                    (SELECT \r\n" + 
					"                    TO_DATE(CONCAT('2024-01-01',TO_CHAR(COALESCE(F.WORK_BEGIN,F2.WORK_BEGIN),'HH24:MI:SS')),'YYYY-MM-DD HH24:MI:SS') AS WORK_BEGIN,\r\n" + 
					"                     TO_DATE(CONCAT('2024-01-01',TO_CHAR(COALESCE(F.WORK_END,F2.WORK_END),'HH24:MI:SS')),'YYYY-MM-DD HH24:MI:SS') AS WORK_END,\r\n" + 
					"                     TO_DATE(CONCAT('2024-01-01',TO_CHAR(COALESCE(G.REST_BEGIN,G2.REST_BEGIN),'HH24:MI:SS')),'YYYY-MM-DD HH24:MI:SS') AS REST_BEGIN,\r\n" + 
					"                      TO_DATE(CONCAT('2024-01-01',TO_CHAR(COALESCE(G.REST_END,G2.REST_END),'HH24:MI:SS')),'YYYY-MM-DD HH24:MI:SS') AS REST_END,\r\n" + 
					"                     TO_DATE(CONCAT('2024-01-01',TO_CHAR(COALESCE(H.START_TIME,H2.START_TIME),'HH24:MI:SS')),'YYYY-MM-DD HH24:MI:SS') AS STOP_BEGIN,\r\n" + 
					"                     TO_DATE(CONCAT('2024-01-01',TO_CHAR(COALESCE(H.END_TIME,H2.END_TIME),'HH24:MI:SS')),'YYYY-MM-DD HH24:MI:SS') AS STOP_END,\r\n" + 
					"                    E2.AREA_SN,\r\n" + 
					"                    TO_DATE(CONCAT('2024-01-01',TO_CHAR(SYSDATE,'HH24:MI:SS')),'YYYY-MM-DD HH24:MI:SS') AS NOW_TIME\r\n" + 
					"                     FROM T_CO_KANBAN_CONFIG C  \r\n" + 
					"                                       LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n" + 
					"                                       LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n" + 
					"                                       LEFT JOIN T_CO_AREA E2 ON E2.PARENT_ID = E.ID \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_WORKTIME F ON E2.AREA_SN = F.AREA_SN  \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_WORKTIME F2 ON E.AREA_SN  = F2.AREA_SN AND D.WORK_CLASS = F2.WORK_CLASS \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_RESTTIME G ON F.ID = G.WORK_ID  \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_RESTTIME G2 ON F2.ID = G2.WORK_ID  \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_STOP_TIME H ON E2.AREA_SN = H.AREA_SN  AND H.TIME_TYPE = '1'\r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_STOP_TIME H2 ON E.AREA_SN  = H2.AREA_SN AND H2.TIME_TYPE = '1'\r\n" + 
					"                                      WHERE C.DATA_AUTH = ? \r\n" + 
					"                                       		AND C.KANBAN_CODE = ? \r\n" + 
					"                                       ORDER BY E2.AREA_SN,D.WORK_CLASS) A GROUP BY  AREA_SN \r\n" + 
					"                    )  \r\n" + 
					"                    A2 ON A1.AREA_SN = A2.AREA_SN    " ;
		} else {
//			sql = " SELECT\r\n" + "    A.*,\r\n" + "    (B.STANDARD_TIME / 60) AS STANDARD_TIME\r\n" + "FROM\r\n"
//					+ "    (\r\n" + "        (\r\n" + "            SELECT\r\n"
//					+ "                SUM_CHECK AS COMPARE_NO,\r\n" + "                AREA_SN,\r\n"
//					+ "                SUM (\r\n" + "                    CASE\r\n"
//					+ "                        WHEN GROUP_CODE = (\r\n" + "                            SELECT\r\n"
//					+ "                                T3.GROUP_CODE\r\n" + "                            FROM\r\n"
//					+ "                                T_CO_TECHNICS T1\r\n"
//					+ "                                LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON T2.TECH_ID = T1.ID\r\n"
//					+ "                                LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID = T3.ID\r\n"
//					+ "                            WHERE\r\n"
//					+ "                                T1.MO_NUMBER = WIP.MO_NUMBER\r\n"
//					+ "                        )\r\n"
//					+ "                        AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0)\r\n"
//					+ "                        ELSE 0\r\n" + "                    END\r\n"
//					+ "                ) AS COMPARE_NUM\r\n" + "            FROM\r\n" + "                (\r\n"
//					+ "                    SELECT\r\n" + "                        MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n"
//					+ "                        SUM_CHECK,\r\n" + "                        AREA_SN,\r\n"
//					+ "                        MO_NUMBER,\r\n" + "                        PRO_SN,\r\n"
//					+ "                        MAX(PRO_QTY) AS PRO_QTY,\r\n" + "                        GROUP_CODE,\r\n"
//					+ "                        MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + "                    FROM\r\n"
//					+ "                        (\r\n" + "                            SELECT\r\n"
//					+ "                                A.BEGIN_TIME,\r\n"
//					+ "                                A.SUM_CHECK,\r\n"
//					+ "                                A.AREA_SN,\r\n"
//					+ "                                A.MO_NUMBER,\r\n"
//					+ "                                A.PRO_SN,\r\n" + "                                B.PRO_QTY,\r\n"
//					+ "                                B.GROUP_CODE,\r\n"
//					+ "                                B.ERROR_FLAG\r\n" + "                            FROM\r\n"
//					+ "                                (\r\n" + "                                    SELECT\r\n"
//					+ "                                        T1.IN_TIME AS BEGIN_TIME,\r\n"
//					+ "                                        MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n"
//					+ "                                        T3.AREA_SN,\r\n"
//					+ "                                        T1.MO_NUMBER,\r\n"
//					+ "                                        T1.PRO_SN,\r\n"
//					+ "                                        T1.ID\r\n"
//					+ "                                    FROM\r\n"
//					+ "                                        T_WIP_DETAIL T1\r\n"
//					+ "                                        LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n"
//					+ "                                        LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n"
//					+ "                                        LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n"
//					+ "                                        LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n"
//					+ "                                    WHERE\r\n"
//					+ "                                        1 = 1\r\n"
//					+ "                                        AND T1.DATA_AUTH = ? \r\n"
//					+ "                                        AND T3.ID IN (\r\n"
//					+ "                                            SELECT\r\n"
//					+ "                                                AREA.ID AS AREA_SN\r\n"
//					+ "                                            FROM\r\n"
//					+ "                                                (\r\n"
//					+ "                                                    SELECT\r\n"
//					+ "                                                        t.AREA_SN,\r\n"
//					+ "                                                        T.KANBAN_NAME\r\n"
//					+ "                                                    FROM\r\n"
//					+ "                                                        T_CO_KANBAN_CONFIG t\r\n"
//					+ "                                                    WHERE\r\n"
//					+ "                                                        1 = 1\r\n"
//					+ "                                                        AND T.KANBAN_CODE = ?\r\n"
//					+ "                                                ) A\r\n"
//					+ "                                                LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n"
//					+ "                                        )\r\n"
//					+ "                                        AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(current_date  , 'yyyy-MM-dd')\r\n"
//					+ "                                    GROUP BY\r\n"
//					+ "                                        T3.AREA_SN,\r\n"
//					+ "                                        T1.MO_NUMBER,\r\n"
//					+ "                                        T1.PRO_SN,\r\n"
//					+ "                                        T1.ID,\r\n"
//					+ "                                        T1.IN_TIME\r\n"
//					+ "                                ) A\r\n" + "                                LEFT JOIN (\r\n"
//					+ "                                    SELECT\r\n"
//					+ "                                        T.ID,\r\n"
//					+ "                                        T.PRO_SN,\r\n"
//					+ "                                        T.PRO_QTY,\r\n"
//					+ "                                        T.GROUP_CODE,\r\n"
//					+ "                                        T.MO_NUMBER,\r\n"
//					+ "                                        T.ERROR_FLAG,\r\n"
//					+ "                                        T10.PROJECT_NO,\r\n"
//					+ "                                        T.IN_TIME\r\n"
//					+ "                                    FROM\r\n"
//					+ "                                        T_WIP_DETAIL T\r\n"
//					+ "                                        LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n"
//					+ "                                ) B ON B.ID = A.ID\r\n" + "                        ) C\r\n"
//					+ "                    GROUP BY\r\n" + "                        AREA_SN,\r\n"
//					+ "                        MO_NUMBER,\r\n" + "                        GROUP_CODE,\r\n"
//					+ "                        PRO_SN,\r\n" + "                        SUM_CHECK\r\n"
//					+ "                ) WIP\r\n" + "            WHERE\r\n"
//					+ "                GROUP_CODE IS NOT NULL\r\n" + "            GROUP BY\r\n"
//					+ "                SUM_CHECK,\r\n" + "                AREA_SN\r\n" + "        ) A\r\n"
//					+ "        LEFT JOIN T_CO_STANDARD_TIME B ON A.AREA_SN = B.AREA_SN\r\n" + "    )";
			sql = " SELECT A2.AREA_SN AS OVERALL_NO, \r\n" + 
					"                           COALESCE(CASE WHEN A2.SJ_TIME = 0 THEN 0 ELSE ROUND(a1.NEED_TIME / A2.SJ_TIME, 4) * 100 END, 0) AS OVERALL_RATE \r\n" + 
					"                    FROM \r\n" + 
					"                    ( \r\n" + 
					"                        SELECT SUM(T.PRO_QTY * A.STANDARD_TIME) AS NEED_TIME,T3.AREA_SN\r\n" + 
					"                        FROM T_WIP_DETAIL t \r\n" + 
					"                        LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER AND T.DATA_AUTH = T1.DATA_AUTH \r\n" + 
					"                        LEFT JOIN T_CO_AREA t3 ON T1.AREA_ID = T3.ID \r\n" + 
					"                        left join T_CO_STANDARD_TIME A on A.MODEL_CODE_ID = T1.MODEL_CODE_ID \r\n" + 
					"                        AND A.DATA_AUTH = T.DATA_AUTH AND A.PRODUCT_SIDE = T1.PRODUCT_SIDE \r\n" + 
					"                        WHERE 1=1 \r\n" + 
					"                        AND T.IN_TIME >= CURRENT_DATE AND T.IN_TIME < CURRENT_DATE + INTERVAL '1 day' \r\n" + 
					"						 AND (T.SC_END = 'Y' OR (T.ROUTE_END = 'Y' AND T.SC_END = 'N'))	\r\n"+	
					"                        AND T.DATA_AUTH = ? \r\n" + 
					"                        AND T3.PARENT_ID = (SELECT AREA_ID FROM T_CO_KANBAN_CONFIG WHERE  KANBAN_CODE = ?) \r\n" + 
					"                        GROUP BY T3.AREA_SN\r\n" + 
					"                    ) A1 \r\n" + 
					"                    RIGHT JOIN \r\n" + 
					"                    ( \r\n" + 
					"                       SELECT \r\n" + 
					"                    	SUM(CAST(EXTRACT(EPOCH FROM (CASE WHEN WORK_BEGIN > NOW_TIME THEN '0'  WHEN (NOW_TIME > WORK_BEGIN AND NOW_TIME < WORK_END)\r\n" + 
					"                    	THEN NOW_TIME -WORK_BEGIN WHEN NOW_TIME > WORK_END THEN WORK_END - WORK_BEGIN ELSE '0' END)) AS INTEGER)\r\n" + 
					"                    	-CAST(EXTRACT(EPOCH FROM(CASE WHEN NOW_TIME >= REST_END THEN REST_END -REST_BEGIN\r\n" + 
					"                    	  WHEN (NOW_TIME >= REST_BEGIN AND NOW_TIME < REST_END) THEN NOW_TIME -REST_BEGIN\r\n" + 
					"                    	  ELSE '0' END)) AS INTEGER)\r\n" + 
					"                    	- CAST(EXTRACT(EPOCH FROM(CASE WHEN  (NOW_TIME >= STOP_END AND  STOP_END > WORK_BEGIN)  THEN STOP_END -STOP_BEGIN\r\n" + 
					"                    	  WHEN (NOW_TIME >= STOP_BEGIN AND NOW_TIME < STOP_END) THEN NOW_TIME -STOP_BEGIN\r\n" + 
					"                    	  ELSE '0' END)) AS INTEGER))\r\n" + 
					"                    	AS SJ_TIME,AREA_SN\r\n" + 
					"                    	FROM\r\n" + 
					"                    (SELECT \r\n" + 
					"                     TO_CHAR(COALESCE(F.WORK_BEGIN,F2.WORK_BEGIN),'2024-01-01 HH24:MI:SS')::TIMESTAMP AS WORK_BEGIN,\r\n" + 
					"                     TO_CHAR(COALESCE(F.WORK_END,F2.WORK_END),'2024-01-01 HH24:MI:SS')::TIMESTAMP AS WORK_END,\r\n" + 
					"                     TO_CHAR(COALESCE(G.REST_BEGIN,G2.REST_BEGIN),'2024-01-01 HH24:MI:SS')::TIMESTAMP AS REST_BEGIN,\r\n" + 
					"                     TO_CHAR(COALESCE(G.REST_END,G2.REST_END),'2024-01-01 HH24:MI:SS')::TIMESTAMP AS REST_END,\r\n" + 
					"                     TO_CHAR(COALESCE(H.START_TIME,H2.START_TIME),'2024-01-01 HH24:MI:SS')::TIMESTAMP AS STOP_BEGIN,\r\n" + 
					"                     TO_CHAR(COALESCE(H.END_TIME,H2.END_TIME),'2024-01-01 HH24:MI:SS')::TIMESTAMP AS STOP_END,\r\n" + 
					"                     E2.AREA_SN,\r\n" + 
					"                     TO_CHAR(NOW(),'2024-01-01 HH24:MI:SS')::TIMESTAMP AS NOW_TIME\r\n" + 
					"                     FROM T_CO_KANBAN_CONFIG C  \r\n" + 
					"                                       LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n" + 
					"                                       LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n" + 
					"                                       LEFT JOIN T_CO_AREA E2 ON E2.PARENT_ID = E.ID \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_WORKTIME F ON E2.AREA_SN = F.AREA_SN  \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_WORKTIME F2 ON E.AREA_SN  = F2.AREA_SN AND D.WORK_CLASS = F2.WORK_CLASS \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_RESTTIME G ON F.ID = G.WORK_ID  \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_RESTTIME G2 ON F2.ID = G2.WORK_ID  \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_STOP_TIME H ON E2.AREA_SN = H.AREA_SN  AND H.TIME_TYPE = '1'\r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_STOP_TIME H2 ON E.AREA_SN  = H2.AREA_SN AND H2.TIME_TYPE = '1'\r\n" + 
					"                                       WHERE C.DATA_AUTH = ? AND C.KANBAN_CODE = ? ORDER BY E2.AREA_SN,D.WORK_CLASS) A GROUP BY  AREA_SN \r\n" + 
					"                    )  \r\n" + 
					"                    A2 ON A1.AREA_SN = A2.AREA_SN    ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, kbCode, dataAuth, kbCode);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 计算延时
	 * 
	 * @param areaSn
	 * @param dataAuth
	 * @param delay
	 * @param moNumber
	 * @return
	 */
	public BigDecimal getAreaRestCountTime(String areaSn, String dataAuth, String delay, String moNumber) {
		// TODO Auto-generated method stub
		// 找出制令单的数据
//		if(StrKit.equals("TLGD0522-03001", moNumber)) {

		IWrapper<CoArea> cIWrapper = WrapperBuilder.create(CoArea.class);
		cIWrapper.eq(CoArea::getAreaSn, areaSn).eq(CoArea::getDataAuth, dataAuth);
		CoArea coArea = daoSupport.queryForBean(cIWrapper);
		String areaId = coArea.getId();
		if (coArea != null) {
			IWrapper<PmMoBase> pmIWrapper = WrapperBuilder.create(PmMoBase.class);
			pmIWrapper.eq(PmMoBase::getDataAuth, dataAuth).eq(PmMoBase::getMoNumber, moNumber);
			PmMoBase pmMoBase = daoSupport.queryForBean(pmIWrapper);
			if (pmMoBase != null) {
				Date planStartTime = pmMoBase.getPlanStartTime();
				Date planEndTime = null;
				//开立状态的制令单  预计完成时间取系统时间
				if(StrKit.equals(pmMoBase.getStatus(), "1")) {
					planEndTime=DateKit.currentTime();
				}else {
					planEndTime=pmMoBase.getActualStartTime();
				}
				BigDecimal sumRestHourBig = new BigDecimal(0);
				SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				if (planStartTime != null && planEndTime != null) {
					String planStartTimeStr1 = sdf3.format(planStartTime);
					String planEndTimeStr1 = sdf3.format(planEndTime);
					Map<String, String> dutyMap = new HashMap<String, String>();
					dutyMap.put("dutyStartTime", planStartTimeStr1);
					dutyMap.put("dutyEndTime", planEndTimeStr1);
					//计算休息时间
					List<Map<String, Object>> mesgListMap = getMesgListMap(areaSn,planStartTime,planEndTime,areaId);
					double sumRestHour = CalendarRestTimeUtil.calculateTotalWorkHours(dutyMap, mesgListMap);
					sumRestHourBig = new BigDecimal(sumRestHour);
				}
				return sumRestHourBig;
			}
		}
		return new BigDecimal(0);
	}
	
	/**
	 * 计算休息时间
	 * @param areaSn
	 * @param planStartTime
	 * @param planEndTime
	 * @param areaId
	 * @return
	 */
	public List<Map<String, Object>> getMesgListMap(String areaSn,Date planStartTime,Date planEndTime,String areaId) {
		List<Map<String, Object>> mergeList = new ArrayList<Map<String, Object>>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
		IWrapper<Calendar> cIWrapper2 = WrapperBuilder.create(Calendar.class);
		cIWrapper2.eq(Calendar::getAreaSn, areaSn).lte(Calendar::getStartDate, planStartTime)
				.gte(Calendar::getEndDate, planEndTime);
		Calendar calendar = daoSupport.queryForBean(cIWrapper2);
		
		CoArea coArea2 = null;
		// 找不到向上找车间的工厂日历
		if (calendar == null) {
			coArea2 = daoSupport.find(areaId, CoArea.class);
			if (coArea2 != null) {
				IWrapper<Calendar> cIWrapper3 = WrapperBuilder.create(Calendar.class);
				cIWrapper3.eq(Calendar::getAreaSn, coArea2.getParentSn())
						.lte(Calendar::getStartDate, planStartTime).gte(Calendar::getEndDate, planEndTime);
				calendar = daoSupport.queryForBean(cIWrapper3);
				if (calendar == null) {
					return mergeList;
				}
			}

		}
		// 工厂日历的主表ID
		String calendarId = calendar.getId();
		IWrapper<CalendarWorkTime> cIWrapper3 = WrapperBuilder.create(CalendarWorkTime.class);
		cIWrapper3.eq(CalendarWorkTime::getCalendarId, calendarId);
		List<CalendarWorkTime> calendarWorkTimes = daoSupport.queryForBeanList(cIWrapper3);
		if (calendarWorkTimes.size() > 0) {				
			List<String> workLists = calendarWorkTimes.stream().map(item -> StrKit.toString(item.getId()))
					.collect(Collectors.toList());
			String planStartTimeStr = sdf.format(planStartTime);
			String planEndTimeStr = sdf.format(planEndTime);

			List<Map<String, Object>> timeList = new ArrayList<>();
			List<String> dateRange = CalendarRestTimeUtil.getDateRange(planStartTimeStr, planEndTimeStr);

			// 找出所有休息时间
			IWrapper<CalendarRestTime> wrapper = WrapperBuilder.create(CalendarRestTime.class);
			wrapper.in(CalendarRestTime::getWorkId, workLists);
			List<CalendarRestTime> calendarRestTimes = daoSupport.queryForBeanList(wrapper);

			// 找出工作时间最大值和最小值
			CalendarWorkTime workTimeBeginCal = Collections.min(calendarWorkTimes,
					(c1, c2) -> c1.getWorkBegin().compareTo(c2.getWorkBegin()));
			CalendarWorkTime workTimeEndCal = Collections.max(calendarWorkTimes,
					(c1, c2) -> c1.getWorkEnd().compareTo(c2.getWorkEnd()));
			Date workBeginDate = workTimeBeginCal.getWorkBegin();
			Date workEndDate = workTimeEndCal.getWorkEnd();

			List<Map<String, Object>> workTimeList = new ArrayList<Map<String, Object>>();
			String workBeginTimeStr = timeFormat.format(workBeginDate);
			String workEndTimeStr = timeFormat.format(workEndDate);
			
			//处理有间隔的休息时间
			if (calendarWorkTimes.size()>0) {
				List<Map<String, Object>> workList=new ArrayList<Map<String,Object>>();
				for (CalendarWorkTime calendarWorkTime : calendarWorkTimes) {
					Map<String, Object> timeMap1 = new HashMap<>();
					timeMap1.put("startTime", timeFormat.format(calendarWorkTime.getWorkBegin()));
					timeMap1.put("endTime", timeFormat.format(calendarWorkTime.getWorkEnd()));
					workList.add(timeMap1);
				}
				Collections.sort(workList, Comparator.comparing(m -> StrKit.toString(m.get("startTime"))));	
				if (workList.size() >1) {
					for (int i = 0; i < workList.size(); i++) {
						if (workList.size()-1 != i) {
							String endTime = StrKit.toString(workList.get(i).get("endTime"));
							String startTimeNext = StrKit.toString(workList.get(i+1).get("startTime"));
							if (!StrKit.equals(endTime, startTimeNext)) {
								Map<String, Object> workFaultMap= new HashMap<>();
								workFaultMap.put("startTime", endTime);
								workFaultMap.put("endTime", startTimeNext);
								workTimeList.add(workFaultMap);
							}
						}
					}
				}
			}		
			if (StrKit.isNotBlank(workBeginTimeStr)) {
				Map<String, Object> workBeginTimeMap = new HashMap<>();
				workBeginTimeMap.put("startTime", "00:00:00");
				workBeginTimeMap.put("endTime", workBeginTimeStr);
				workTimeList.add(workBeginTimeMap);
			}
			if (StrKit.isNotBlank(workEndTimeStr)) {
				Map<String, Object> workEndTimeMap = new HashMap<>();
				workEndTimeMap.put("startTime", workEndTimeStr);
				workEndTimeMap.put("endTime", "23:59:59");
				workTimeList.add(workEndTimeMap);
			}
			// 处理休息时间
			for (CalendarRestTime restTime : calendarRestTimes) {
				Map<String, Object> timeMap = new HashMap<>();
				timeMap.put("startTime", timeFormat.format(restTime.getRestBegin()));
				timeMap.put("endTime", timeFormat.format(restTime.getRestEnd()));
				timeList.add(timeMap);
			}
			List<Map<String, Object>> strList = new ArrayList<Map<String, Object>>();
			if (dateRange.size() > 0) {
				for (String date : dateRange) {
					if (timeList.size() > 0) {
						List<Map<String, Object>> generateRestTimeList = CalendarRestTimeUtil
								.generateRestTimeList(date, timeList);
						strList.addAll(generateRestTimeList);
					}
					if (workTimeList.size() > 0) {
						List<Map<String, Object>> generateRestTimeList2 = CalendarRestTimeUtil
								.generateRestTimeList(date, workTimeList);
						strList.addAll(generateRestTimeList2);
					}
				}
			}
			// 停线时间分两种 timeType 1是指定范围的 2 是指定周期的
			IWrapper<CoCalendarStopTime> wrapper2 = WrapperBuilder.create(CoCalendarStopTime.class);
			wrapper2.eq(CoCalendarStopTime::getAreaSn, areaSn).eq(CoCalendarStopTime::getAreaSn, areaSn);
			List<CoCalendarStopTime> calendarStopTimes = daoSupport.queryForBeanList(wrapper2);
			
			if (calendarStopTimes.size() == 0) {
				coArea2 = daoSupport.find(areaId, CoArea.class);
				IWrapper<CoCalendarStopTime> wrapper3 = WrapperBuilder.create(CoCalendarStopTime.class);
				wrapper3.eq(CoCalendarStopTime::getAreaSn, coArea2.getParentSn());
			    calendarStopTimes = daoSupport.queryForBeanList(wrapper3);		
			}
			// 处理 按范围 停线时间
			List<CoCalendarStopTime> calendarStopTimes2 = calendarStopTimes.stream()
					.filter(n -> StrKit.equals(n.getTimeType(), "1")).collect(Collectors.toList());
			if (calendarStopTimes2.size() > 0) {
				List<Map<String, Object>> stopList = calendarStopTimes2.stream().map(item -> {
					Map<String, Object> timeMap = new HashMap<>();
					timeMap.put("restStartTime", sdf2.format(item.getStartTime()));
					timeMap.put("restEndTime", sdf2.format(item.getEndTime()));
					return timeMap;
				}).collect(Collectors.toList());
				strList.addAll(stopList);

			}			
			//处理按周 停线时间
			List<CoCalendarStopTime> calendarStopTimes3 = calendarStopTimes.stream()
					.filter(n -> StrKit.equals(n.getTimeType(), "2")).collect(Collectors.toList());
			if (calendarStopTimes3.size() > 0) {
				List<String> timeTypeList = getTimeTypeList(calendarStopTimes3,planStartTimeStr,planEndTimeStr);
				List<Map<String, Object>> weekList=new ArrayList<Map<String,Object>>();
				Map<String, Object> timeMap = new HashMap<>();
				timeMap.put("startTime","00:00:00" );
				timeMap.put("endTime","23:59:59" );
				weekList.add(timeMap);
				for (String date : timeTypeList) {
					List<Map<String, Object>> generateRestTimeList = CalendarRestTimeUtil
							.generateRestTimeList(date, weekList);
					strList.addAll(generateRestTimeList);
				}
				
			}			
			mergeList = CalendarRestTimeUtil.mergeOverlapping(strList);
			return mergeList;
		}
		return mergeList;
	}
	
	/** 
	 * 计算出 指定周几的所有天数
	 * @param calendarStopTimes
	 * @param startDate
	 * @param endDate
	 * @return
	 */
	public List<String> getTimeTypeList(List<CoCalendarStopTime> calendarStopTimes,String startDate,String endDate) {
		List<String> list=new ArrayList<String>();
		calendarStopTimes.stream().forEach(item -> {
			String weekDay = item.getWeekDay();
			DayOfWeek dayOfWeek = null; 
			switch (weekDay) {
	        case "1":
	            dayOfWeek = DayOfWeek.MONDAY;
	            break;
	        case "2":
	            dayOfWeek = DayOfWeek.TUESDAY;
	            break;
	        case "3":
	            dayOfWeek = DayOfWeek.WEDNESDAY;
	            break;
	        case "4":
	            dayOfWeek = DayOfWeek.THURSDAY;
	            break;
	        case "5":
	            dayOfWeek = DayOfWeek.FRIDAY;
	            break;
	        case "6":
	            dayOfWeek = DayOfWeek.SATURDAY;
	            break;
	        case "7":
	            dayOfWeek = DayOfWeek.SUNDAY;
	            break;
	        default:
	            // 可选：处理无效的星期几字符串
	            break;
	    }
			List<String> mondaysInDateRange = CalendarRestTimeUtil.getMondaysInDateRange(startDate, endDate, dayOfWeek);
			list.addAll(mondaysInDateRange);
		});
		return list;		
	}
	/**
	 * 制令单的FPY
	 * 
	 * @param dataAuth
	 * @param whId
	 * @return
	 */
	public List<Map<String, Object>> kanbanMoFPYInfo(String dataAuth, String whId) {
		String dbType = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(dbType) || "dm".equals(dbType)) {
			sql = "SELECT AREA_SN,AREA_ID,MO_NUMBER,WORK_STATIONID,COUNT_QTY,NG_QTY,OK_QTY,\r\n" + 
					"                 CASE WHEN COUNT_QTY =0 THEN 0 ELSE ROUND(to_number(NG_QTY)/to_number(COUNT_QTY),6) END FPY \r\n" + 
					"              FROM (  \r\n" + 
					"            SELECT A.PARENT_SN AREA_SN,MAX(A.PARENT_ID) AREA_ID,A.MO_NUMBER,A.WORK_STATIONID,MAX(A.WORK_STATIONNAME) WORK_STATIONNAME, \r\n" + 
					"               COUNT(1) COUNT_QTY,   \r\n" + 
					"               SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 0 ELSE 1 END) OK_QTY,\r\n" + 
					"               SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 1 ELSE 0 END) NG_QTY       FROM (\r\n" + 
					"              SELECT T2.PARENT_SN ,T2.PARENT_ID,T.MO_NUMBER,T.WORK_STATIONID,T.WORK_STATIONNAME, T.ERROR_FLAG,\r\n" + 
					"                ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T2.PARENT_ID,T.WORK_STATIONSN ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC )RN \r\n" + 
					"              FROM T_WIP_DETAIL T          LEFT JOIN T_CO_GROUP T1  \r\n" + 
					"                   ON  T.GROUP_CODE =T1.GROUP_CODE           AND T.DATA_AUTH =T1.DATA_AUTH \r\n" + 
					"                  LEFT JOIN T_CO_AREA T2             ON T.WORK_STATIONID =T2.ID \r\n" + 
					"                  LEFT JOIN T_CO_AREA T3             ON T2.PARENT_ID =T3.ID \r\n" + 
					"                  LEFT JOIN T_WIP_ERROR T4             ON T.ID =T4.WD_ID \r\n" + 
					"                WHERE T.IN_TIME >= trunc(sysdate)           AND  T.IN_TIME  < trunc(sysdate)+1\r\n" + 
					"                    AND T3.PARENT_ID =?           AND T.DATA_AUTH =?\r\n" + 
					"                    AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y'       ) A\r\n" + 
					"                WHERE RN='1'               GROUP BY A.MO_NUMBER,A.WORK_STATIONID,A.PARENT_SN \r\n" + 
					"            )A";
		} else {
			sql = "SELECT AREA_SN,AREA_ID,MO_NUMBER,WORK_STATIONID,COUNT_QTY,NG_QTY,OK_QTY,\r\n"
					+ "			 CASE WHEN COUNT_QTY =0 THEN 0 ELSE ROUND(NG_QTY::NUMERIC/COUNT_QTY::NUMERIC,6) END FPY \r\n"
					+ "		FROM ( 	\r\n"
					+ "	SELECT A.PARENT_SN AREA_SN,MAX(A.PARENT_ID) AREA_ID,A.MO_NUMBER,A.WORK_STATIONID,MAX(A.WORK_STATIONNAME) WORK_STATIONNAME, \r\n"
					+ "		 COUNT(1) COUNT_QTY,	 \r\n"
					+ "		 SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 0 ELSE 1 END) OK_QTY,\r\n"
					+ "		 SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 1 ELSE 0 END) NG_QTY 	 \r\n" + "	FROM (\r\n"
					+ "		SELECT T2.PARENT_SN ,T2.PARENT_ID,T.MO_NUMBER,T.WORK_STATIONID,T.WORK_STATIONNAME, T.ERROR_FLAG,\r\n"
					+ "			ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T2.PARENT_ID,T.WORK_STATIONSN ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC )RN \r\n"
					+ "		FROM T_WIP_DETAIL T \r\n" + "				LEFT JOIN T_CO_GROUP T1  \r\n"
					+ "				 ON  T.GROUP_CODE =T1.GROUP_CODE \r\n"
					+ "				 AND T.DATA_AUTH =T1.DATA_AUTH \r\n"
					+ "				LEFT JOIN T_CO_AREA T2  \r\n" + "					ON T.WORK_STATIONID =T2.ID \r\n"
					+ "				LEFT JOIN T_CO_AREA T3  \r\n" + "					ON T2.PARENT_ID =T3.ID \r\n"
					+ "				LEFT JOIN T_WIP_ERROR T4  \r\n" + "					ON T.ID =T4.WD_ID \r\n"
					+ "			WHERE T.IN_TIME >= NOW()::DATE  \r\n"
					+ "					AND  T.IN_TIME  < NOW()::DATE + INTERVAL '1 DAY' \r\n"
					+ "					AND T3.PARENT_ID =? \r\n" + "					AND T.DATA_AUTH =?  \r\n"
					+ "					AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y'\r\n" + "			) A\r\n"
					+ "			WHERE RN='1'	  		\r\n"
					+ "			GROUP BY A.MO_NUMBER,A.WORK_STATIONID,A.PARENT_SN \r\n" + "	)A";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { whId, dataAuth });
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

}
