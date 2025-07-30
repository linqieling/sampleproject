
package moredev.wmsinfo.kanbanmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 收料看板
 * @author 李长斌
 * 2023-02-17
 */
public class ReceivingKanban implements IHttpService<Object> {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			String jsonString = context.parseRequestBodyAsJson();
			Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
			String dataAuth = StrKit.toString(requestMap.get("dataAuth"));
			String whCode = StrKit.toString(requestMap.get("whCode"));
			String kbCode = StrKit.toString(requestMap.get("kbCode"));// 看板编码

			DataBaseUtils dbUtil = new DataBaseUtils();
			if (StrKit.isNotBlank(kbCode)) {
				// 看板配置
				List<Map<String, Object>> list = dbUtil.getKanBanInfo(kbCode);

				if (list.size() > 0) {
					dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
					whCode = list.get(0).get("AREA_SN") + "";
					map.put("kanbanTitle", list.get(0).get("KANBAN_NAME") + "");// 传看板NAME
				}

			}

			// 采购入库单信息
			List<Map<String, Object>> list = this.receiveInfo(dataAuth, whCode);
			// 当天单据的状态占比
			List<Map<String, Object>> list1 = this.docStatus(dataAuth, whCode);
			// 当日所收物料数量
			List<Map<String, Object>> list2 = this.receiveItemCodeNum(dataAuth, whCode);
			// 当天待上架清单
			List<Map<String, Object>> list3 = this.waitingList(dataAuth, whCode);
			// 当天单据收料耗时 
			List<Map<String, Object>> list4 = this.docReceiveTime(dataAuth, whCode);

			map.put("whEntryInf", list);// 采购入库单信息
			map.put("docStatusPro", list1);// 当天单据的状态占比
			map.put("itemQtyInf", list2);// 当日所收物料数量
			map.put("noShelfInf", list3);// 当天待上架清单
			map.put("docTimeInf", list4);// 当天单据收料耗时
		} catch (Exception e) {
//			e.printStackTrace();
			logging.error("收料看板异常:" + this.getClass(), e);
			return Result.fail(CommonMethod.getMulLaguageString("收料看板异常")+":"+(e.getMessage()==null ? "" : e.getMessage()));
		}
		return Result.success(map);
	}


 


	/** 采购入库单信息
	 * @param dataAuth
	 * @param whCode
	 * @return
	 */
	private List<Map<String, Object>> receiveInfo(String dataAuth, String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		// 采购入库单信息
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DOC_NO,INSPECT_STATUS_NAME,INSPECT_STATUS_NAME,SHELVE_QTY,\n" +
					"       AREA_NAME,ITEM_CODE,ITEM_NAME,ITEM_SPEC,TIME,\n" +
					"       QC_STATUS,PLAN_QTY,GIFT_QTY,RECEIVE_QTY,HANDOVER_QTY,IS_URGENT,SUPPLIER_NAME,\n" +
					"       DECODE(PLAN_QTY,0,0, ROUND((RECEIVE_QTY / PLAN_QTY ) * 100, 0)) AS RECEIVE_PRO\n" +
					"  FROM (SELECT MAX(T6.VALUE) AS INSPECT_STATUS_NAME,\n" +
					"               SUM(T1.SHELVE_QTY) SHELVE_QTY,\n" +
					"               T.DOC_NO,MAX(T2.AREA_NAME)AREA_NAME,\n" +
					"               MAX(T3.SUPPLIER_NAME) SUPPLIER_NAME,\n" +
					"               MAX(T4.ITEM_CODE) ITEM_CODE,\n" +
					"               MAX(T4.ITEM_NAME) ITEM_NAME,\n" +
					"               MAX(T4.ITEM_SPEC) ITEM_SPEC,\n" +
					"               MIN(COALESCE(TO_CHAR(T.PLAN_RECEIVE_DATE, 'yyyy-MM-dd'), '暂无时间')) AS TIME,\n" +
					"               '未送检' AS QC_STATUS,\n" +
					"               MAX(COALESCE(T1.PLAN_QTY,0)) PLAN_QTY,\n" +
					"               MAX(COALESCE(T1.GIFT_QTY,0)) GIFT_QTY,\n" +
					"               MAX(COALESCE(T1.RECEIVE_QTY, 0)) AS RECEIVE_QTY,\n" +
					"               MAX(COALESCE(T1.HANDOVER_QTY, 0)) AS HANDOVER_QTY,\n" +
					"               MAX(T.IS_URGENT) IS_URGENT,\n" +
					"               MAX((CASE WHEN (T.CREATE_TIME + INTERVAL '8' HOUR) < SYSDATE THEN 'Y' ELSE 'N' END)) AS IS_OVERTIME\n" +
					"          FROM T_WMS_RECEIVE_DOC T\n" +
					"          LEFT JOIN T_WMS_RECEIVE_ITEM T1\n" +
					"            ON T.ID = T1.RECEIVE_DOC_ID\n" +
					"           AND T.DATA_AUTH = T1.DATA_AUTH\n" +
					"          LEFT JOIN T_WMS_AREA T2\n" +
					"            ON T1.WH_ID = T2.ID\n" +
					"           AND T.DATA_AUTH = T2.DATA_AUTH\n" +
					"          LEFT JOIN T_CO_SUPPLIER T3\n" +
					"            ON T.SUPPLIER_ID = T3.ID\n" +
					"           AND T.DATA_AUTH = T3.DATA_AUTH\n" +
					"          LEFT JOIN T_CO_ITEM T4\n" +
					"            ON T1.ITEM_CODE_ID = T4.ID\n" +
					"           AND T.DATA_AUTH = T4.DATA_AUTH\n" +
					"          LEFT JOIN T_QM_INSPECT_INFO T5\n" +
					"            ON T5.CONNECT_DOC = T.DOC_NO\n" +
					"          LEFT JOIN SY_DICT_VAL T6\n" +
					"            ON T5.STATUS = T6.CODE\n" +
					"           AND T6.DICT_CODE = 'QM_DOC_STATUS'\n" +
					"         WHERE T.DATA_AUTH = ? \n" +
					"           AND T.DOC_TYPE = 'DJ02'\n" +
					"           AND T.DOC_STATUS != '3'\n" +
					"               AND T2.AREA_SN = ? \n" +
					"           AND T.PLAN_RECEIVE_DATE > (SYSDATE - INTERVAL '50' DAY)\n" +
					"         GROUP BY T.DOC_NO,T1.ITEM_CODE_ID) AA\n" +
					" ORDER BY AA.TIME\n" +
					" ";
		} else {
			sql = "SELECT DOC_NO,INSPECT_STATUS_NAME,INSPECT_STATUS_NAME,SHELVE_QTY,\n" +
					"       AREA_NAME,ITEM_CODE,ITEM_NAME,ITEM_SPEC,TIME,\n" +
					"       QC_STATUS,PLAN_QTY,GIFT_QTY,RECEIVE_QTY,HANDOVER_QTY,IS_URGENT,SUPPLIER_NAME,\n" +
					"       CASE WHEN PLAN_QTY = 0 THEN 0 ELSE  ROUND((RECEIVE_QTY / PLAN_QTY ) * 100, 0) END AS RECEIVE_PRO	 \n" +
					"  FROM (SELECT MAX(T6.VALUE) AS INSPECT_STATUS_NAME,\n" +
					"               SUM(T1.SHELVE_QTY) SHELVE_QTY,\n" +
					"               T.DOC_NO,MAX(T2.AREA_NAME)AREA_NAME,\n" +
					"               MAX(T3.SUPPLIER_NAME) SUPPLIER_NAME,\n" +
					"               MAX(T4.ITEM_CODE) ITEM_CODE,\n" +
					"               MAX(T4.ITEM_NAME) ITEM_NAME,\n" +
					"               MAX(T4.ITEM_SPEC) ITEM_SPEC,\n" +
					"               MIN(COALESCE(TO_CHAR(T.PLAN_RECEIVE_DATE, 'yyyy-MM-dd'), '暂无时间')) AS TIME,\n" +
					"               '未送检' AS QC_STATUS,\n" +
					"               MAX(COALESCE(T1.PLAN_QTY,0)) PLAN_QTY,\n" +
					"               MAX(COALESCE(T1.GIFT_QTY,0)) GIFT_QTY,\n" +
					"               MAX(COALESCE(T1.RECEIVE_QTY, 0)) AS RECEIVE_QTY,\n" +
					"               MAX(COALESCE(T1.HANDOVER_QTY, 0)) AS HANDOVER_QTY,\n" +
					"               MAX(T.IS_URGENT) IS_URGENT,\n" +
					"               MAX(( CASE WHEN ( T.CREATE_TIME + interval '8' hour ) < now() THEN 'Y' ELSE 'N' END )) AS IS_OVERTIME\n" +
					"          FROM T_WMS_RECEIVE_DOC T\n" +
					"          LEFT JOIN T_WMS_RECEIVE_ITEM T1\n" +
					"            ON T.ID = T1.RECEIVE_DOC_ID\n" +
					"           AND T.DATA_AUTH = T1.DATA_AUTH\n" +
					"          LEFT JOIN T_WMS_AREA T2\n" +
					"            ON T1.WH_ID = T2.ID\n" +
					"           AND T.DATA_AUTH = T2.DATA_AUTH\n" +
					"          LEFT JOIN T_CO_SUPPLIER T3\n" +
					"            ON T.SUPPLIER_ID = T3.ID\n" +
					"           AND T.DATA_AUTH = T3.DATA_AUTH\n" +
					"          LEFT JOIN T_CO_ITEM T4\n" +
					"            ON T1.ITEM_CODE_ID = T4.ID\n" +
					"           AND T.DATA_AUTH = T4.DATA_AUTH\n" +
					"          LEFT JOIN T_QM_INSPECT_INFO T5\n" +
					"            ON T5.CONNECT_DOC = T.DOC_NO\n" +
					"          LEFT JOIN SY_DICT_VAL T6\n" +
					"            ON T5.STATUS = T6.CODE\n" +
					"           AND T6.DICT_CODE = 'QM_DOC_STATUS'\n" +
					"         WHERE T.DATA_AUTH = ? \n" +
					"           AND T.DOC_TYPE = 'DJ02'\n" +
					"           AND T.DOC_STATUS != '3'\n" +
					"               AND T2.AREA_SN = ? \n" +
					"           AND T.PLAN_RECEIVE_DATE > (now() - INTERVAL '50' DAY)\n" +
					"         GROUP BY T.DOC_NO,T1.ITEM_CODE_ID) AA\n" +
					" ORDER BY AA.TIME ";
		}
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, new Object[] { dataAuth, whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**当天单据的状态占比
	 * @param dataAuth
	 * @param whCode
	 * @return
	 */
	private List<Map<String, Object>> docStatus(String dataAuth, String whCode) {
		String type = daoSupport.getDbType().getName();
		String sql1 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql1 = "SELECT\r\n" +
					"	T1.VALUE AS NAME,\r\n" +
					"	COUNT( 0 ) AS VALUE \r\n" +
					"FROM\r\n" +
					"	T_WMS_RECEIVE_DOC T\r\n" +
					"	INNER JOIN SY_DICT_VAL T1 ON T.DOC_STATUS = T1.CODE \r\n" +
					"	AND DICT_CODE = 'DOC_STATUS' \r\n" +
					"	LEFT JOIN T_WMS_RECEIVE_ITEM T2 ON T.ID=T2.RECEIVE_DOC_ID\r\n" +
					"	LEFT JOIN T_WMS_AREA T3 ON T3.ID=T2.WH_ID\r\n" +
					"	WHERE\r\n" +
					"	Trunc( SYSDATE )  <= T.plan_receive_date \r\n" +
					"	AND T.plan_receive_date < Trunc( SYSDATE ) + 1 \r\n" +
					"	AND DOC_TYPE = 'DJ02' \r\n" +
					"	AND T.DATA_AUTH = ? \r\n" +
					"	AND T3.AREA_SN=?\r\n" +
					"GROUP BY\r\n" +
					"	T1.VALUE ";
		} else {
			sql1 = "SELECT T1.VALUE AS NAME ,COUNT(0) AS VALUE   \r\n" + "        		FROM T_WMS_RECEIVE_DOC T  \r\n"
					+ "        		INNER JOIN SY_DICT_VAL T1 ON T.DOC_STATUS = T1.CODE AND DICT_CODE = 'DOC_STATUS'  \r\n"
					+"	LEFT JOIN T_WMS_RECEIVE_ITEM T2 ON T.ID=T2.RECEIVE_DOC_ID\r\n"
					+"	LEFT JOIN T_WMS_AREA T3 ON T3.ID=T2.WH_ID\r\n"
					+ "        		WHERE   CURRENT_DATE <= T.plan_receive_date  AND T.plan_receive_date < CURRENT_DATE + INTERVAL '1DAY'\r\n"
					+ "        		AND DOC_TYPE = 'DJ02' AND T.DATA_AUTH = ?   \r\n"
					+ "	AND T3.AREA_SN=?\r\n"
					+ "        		GROUP BY T1.VALUE ";
		}
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql1, new Object[] { dataAuth,whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	/**当日所收物料数量TOP5
	 * @param dataAuth
	 * @param whCode
	 * @return
	 */
	private List<Map<String, Object>> receiveItemCodeNum(String dataAuth, String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql2 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql2 = "SELECT ITEM_CODE,NUM FROM ( \n" + 
					"   SELECT T2.ITEM_CODE,  \n" + 
					"          SUM(COALESCE(T.ITEM_QTY,0)) AS NUM \n" + 
					"   FROM T_WMS_RECEIVE_DETAIL T \n" + 
					"   LEFT JOIN T_WMS_RECEIVE_DOC T1\n" + 
					"     ON T.RECEIVE_DOC_ID=T1.ID\n" + 
					"   LEFT JOIN T_CO_ITEM T2 \n" + 
					"      ON T.ITEM_CODE_ID = T2.ID \n" + 
					"   LEFT JOIN T_WMS_AREA T3 \n" + 
					"      ON T.WH_ID = T3.ID \n" + 
					"   WHERE T1.DOC_TYPE = 'DJ02' \n" + 
					"     AND T.CREATE_TIME >= TRUNC(SYSDATE) \n" + 
					"     AND T.CREATE_TIME < TRUNC(SYSDATE)+1 \n" + 
					"     AND T1.DATA_AUTH =?\n" + 
					"     AND T3.AREA_SN = ?\n" + 
					"    GROUP BY T2.ITEM_CODE \n" + 
					"    ORDER BY SUM(COALESCE(T.ITEM_QTY,0)) DESC,MIN(T.CREATE_TIME) DESC \n" + 
					"   ) \n" + 
					"   WHERE ROWNUM <=5";
		} else {
			sql2 = "SELECT ITEM_CODE,NUM FROM (\n" + 
					"			SELECT T2.ITEM_CODE, \n" + 
					"						 SUM(COALESCE(T.ITEM_QTY,0)) AS NUM\n" + 
					"			FROM T_WMS_RECEIVE_DETAIL T\n" + 
					"			LEFT JOIN T_WMS_RECEIVE_DOC T1\n" + 
					"				 ON T.RECEIVE_DOC_ID = T1.ID\n" + 
					"			LEFT JOIN T_CO_ITEM T2\n" + 
					"				 ON T.ITEM_CODE_ID = T2.ID\n" + 
					"			LEFT JOIN T_WMS_AREA T3\n" + 
					"				 ON T.WH_ID = T3.ID\n" + 
					"			WHERE T1.DOC_TYPE = 'DJ02'\n" + 
					"				AND T.CREATE_TIME >= CURRENT_DATE\n" + 
					"				AND T.CREATE_TIME < CURRENT_DATE + INTERVAL '1DAY'\n" + 
					"				AND T1.DATA_AUTH =?\n" + 
					"				AND T3.AREA_SN =? \n" + 
					"			 GROUP BY T2.ITEM_CODE\n" + 
					"			 ORDER BY SUM(COALESCE(T.ITEM_QTY,0)) DESC,MIN(T.CREATE_TIME) DESC\n" + 
					"		 )A \n" + 
					"		LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[] { dataAuth,whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	/* 当天待上架清单
	 * @param dataAuth
	 * @param whCode
	 * @return
	 */
	private List<Map<String, Object>> waitingList(String dataAuth, String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql3 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql3 = "	SELECT T1.AREA_NAME,\r\n" +
					"	T2.ITEM_CODE,\r\n" +
					"	T2.ITEM_NAME,\r\n" +
					"	SUM(T.ITEM_QTY) AS TOTAL  \r\n" +
					"	FROM\r\n" +
					"	T_WMS_RECEIVE_DETAIL T  \r\n" +
					"	INNER JOIN T_WMS_AREA T1 ON T.WH_ID = T1.ID\r\n" +
					"	INNER JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" +
					"	INNER JOIN T_WMS_RECEIVE_ITEM T3 ON T.ITEM_ID = T3.ID\r\n" +
					"	INNER JOIN T_WMS_RECEIVE_DOC T4 ON T3.RECEIVE_DOC_ID = T4.ID "
					+ "	LEFT JOIN T_WMS_STOCK_INFO T5 ON T5.ITEM_SN = T.ITEM_SN AND T5.DATA_AUTH = T.DATA_AUTH \r\n" +
					"	WHERE\r\n" +
					"	T5.DISTRICT_ID IS NULL \r\n" +
					"	AND T4.DOC_TYPE = 'DJ02' AND T5.STATUS ='2' "
					+ " AND T.DATA_AUTH = ?\r\n" +
					"	AND T.CREATE_TIME >= trunc(sysdate)  AND T.CREATE_TIME < trunc(sysdate) +1 " +
					"	AND T1.AREA_SN=?  GROUP BY\r\n" +
					"	T1.AREA_NAME,\r\n" +
					"	T2.ITEM_CODE,\r\n" +
					"	T2.ITEM_NAME ";
		} else {
			sql3 = "						SELECT T1.AREA_NAME,T2.ITEM_CODE,T2.ITEM_NAME,SUM(T.ITEM_QTY) AS TOTAL FROM T_WMS_RECEIVE_DETAIL T\r\n"
					+ "        		        		INNER JOIN T_WMS_AREA T1 ON T.WH_ID = T1.ID\r\n"
					+ "        		        		INNER JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n"
					+ "        		        		INNER JOIN T_WMS_RECEIVE_DOC T3 ON T.DOC_NO = T3.DOC_NO"
					+ " LEFT JOIN T_WMS_STOCK_INFO T5 ON T5.ITEM_SN = T.ITEM_SN AND T5.DATA_AUTH = T.DATA_AUTH \r\n"
					+ " WHERE COALESCE(T5.DISTRICT_ID,'') = ''  AND T3.DOC_TYPE = 'DJ02' AND T5.STATUS ='2' "
					+ "AND T.DATA_AUTH = ? \r\n"
					+ " AND  CURRENT_DATE <= T.CREATE_TIME  AND T.CREATE_TIME < CURRENT_DATE + INTERVAL '1DAY' \r\n"
				//	+"AND T.CREATE_TIME <= NOW() "
					+ "   AND T1.AREA_SN=?  GROUP BY T1.AREA_NAME,T2.ITEM_CODE,T2.ITEM_NAME ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql3, new Object[] { dataAuth,whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}



	/** 当天单据收料耗时
	 * @param dataAuth
	 * @param whCode
	 * @return
	 */
	private List<Map<String, Object>> docReceiveTime(String dataAuth, String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql4 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql4 = " SELECT \n" + 
					"    DOC_NO,\n" + 
					"    CASE \n" + 
					"        WHEN PLAN_QTY > RECEIVE_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME)*24,2),0.00)\n" + 
					"        ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME) * 24,2),0.00)\n" + 
					"    END AS TIME\n" + 
					"FROM (\n" + 
					"    SELECT\n" + 
					"        T1.DOC_NO,\n" + 
					"        MAX(T.CREATE_TIME) MAX_TIME,\n" + 
					"        MIN(T.CREATE_TIME) MIN_TIME,\n" + 
					"        MAX((SELECT SUM(COALESCE(TO_NUMBER(PLAN_QTY),0)) FROM t_wms_receive_item t3 WHERE t3.RECEIVE_DOC_ID = T.RECEIVE_DOC_ID)) AS PLAN_QTY,\n" + 
					"        MAX((SELECT SUM(COALESCE(TO_NUMBER(RECEIVE_QTY),0)) FROM t_wms_receive_item t4 WHERE t4.RECEIVE_DOC_ID = T.RECEIVE_DOC_ID)) AS RECEIVE_QTY\n" + 
					"    FROM T_WMS_RECEIVE_DETAIL T \n" + 
					"    LEFT JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.ID \n" + 
					"    LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID\n" + 
					"    WHERE T1.DOC_TYPE = 'DJ02' \n" + 
					"         AND TO_CHAR(T.CREATE_TIME, 'yyyy-mm-dd') = TO_CHAR(SYSDATE, 'yyyy-mm-dd')  \n" + 
					"         AND T.DATA_AUTH =?\n" + 
					"         AND T2.AREA_SN =? \n" + 
					"    GROUP BY T1.DOC_NO\n" + 
					"    ORDER BY CASE \n" + 
					"        WHEN PLAN_QTY > RECEIVE_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) / 3600,2),0.00)\n" + 
					"        ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME) / 3600,2),0.00)\n" + 
					"    END DESC\n" + 
					") A\n" + 
					" WHERE ROWNUM <=5 ";
		} else {
			sql4 = " SELECT \n" + 
					"    DOC_NO,\n" + 
					"    CASE \n" + 
					"        WHEN PLAN_QTY > RECEIVE_QTY THEN COALESCE(ROUND(EXTRACT(EPOCH FROM (NOW() - MIN_TIME))::NUMERIC / 3600,2),0.00)\n" + 
					"        ELSE COALESCE(ROUND(EXTRACT(EPOCH FROM (MAX_TIME - MIN_TIME))::NUMERIC / 3600,2),0.00)\n" + 
					"    END AS TIME\n" + 
					"FROM (\n" + 
					"    SELECT\n" + 
					"        T1.DOC_NO,\n" + 
					"        MAX(T.CREATE_TIME) MAX_TIME,\n" + 
					"        MIN(T.CREATE_TIME) MIN_TIME,\n" + 
					"        MAX((SELECT SUM(COALESCE(PLAN_QTY::NUMERIC,0)) FROM t_wms_receive_item t3 WHERE t3.RECEIVE_DOC_ID = T.RECEIVE_DOC_ID)) AS PLAN_QTY,\n" + 
					"        MAX((SELECT SUM(COALESCE(RECEIVE_QTY::NUMERIC,0)) FROM t_wms_receive_item t4 WHERE t4.RECEIVE_DOC_ID = T.RECEIVE_DOC_ID)) AS RECEIVE_QTY\n" + 
					"    FROM T_WMS_RECEIVE_DETAIL T \n" + 
					"    LEFT JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.ID \n" + 
					"    LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID\n" + 
					"    WHERE T1.DOC_TYPE = 'DJ02' \n" + 
					"        AND TO_CHAR(T.CREATE_TIME, 'yyyy-mm-dd') = TO_CHAR(now(), 'yyyy-mm-dd')  \n" + 
					"        AND T.DATA_AUTH =? \n" + 
					"        AND T2.AREA_SN =?\n" + 
					"    GROUP BY T1.DOC_NO\n" + 
					") AS A\n" + 
					" ORDER BY TIME DESC\n" + 
					" LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql4, new Object[] { dataAuth,whCode });

		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}


}
