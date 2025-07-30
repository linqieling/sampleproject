package moredev.datacenter.kbcode.outstockcode.dao.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.kbcode.outstockcode.dao.OutStockKbDao;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocInfo;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocStatus;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockInventoryRate;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockItemQty;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockTodayTime;

public class OutStockKbDaoImpl implements OutStockKbDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private static Logger logging = LoggerFactory.getLogger(OutStockKbDaoImpl.class);

	@Override
	public List<KbOutStockDocInfo> getKbOutStockDocInfo() {
		// TODO Auto-generated method stub

		return daoSupport.findAll(KbOutStockDocInfo.class);
	}

	@Override
	public void deleteKbOutStockDocInfo(List<KbOutStockDocInfo> kbOutStockDocInfoList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbOutStockDocInfoList);
	}

	@Override
	public List<KbOutStockDocInfo> getKbOutStockDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		logging.info("获取数据库类型:" + type);
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DOC_NO,AREA_ID,SEND_NO,CUSTOMER,DOC_STATUS,PLAN_OUTSTOCK_DATE PLAN_DATE,ITEM_CODE,PLAN_QTY PLAN_NUM,SEND_NUM,IS_URGENT,\r\n"
					+ "        COALESCE(ROUND((CASE WHEN PLAN_QTY = '0' THEN 0  ELSE SEND_NUM / PLAN_QTY  END), 4) * 100,0) AS SEND_PERSEN\r\n"
					+ "  FROM (SELECT T.DOC_NO,\r\n" + "               MAX(T8.ID) AREA_ID,\r\n"
					+ "               MAX(T1.CONNECT_DOC) SEND_NO,\r\n"
					+ "               MAX(T3.CUSTOMER) CUSTOMER,\r\n"
					+ "               MAX(T4.VALUE) AS DOC_STATUS,\r\n"
					+ "               MIN(COALESCE(TO_CHAR(T.PLAN_OUTSTOCK_DATE, 'yyyy-MM-dd'), '暂无时间')) PLAN_OUTSTOCK_DATE,\r\n"
					+ "               MAX(COALESCE(T5.ITEM_CODE, T7.ITEM_CODE)) ITEM_CODE,\r\n"
					+ "               MAX(T1.PLAN_QTY) PLAN_QTY,\r\n" + "               SUM(T2.ITEM_QTY) SEND_NUM,\r\n"
					+ "               MAX(T.IS_URGENT) IS_URGENT\r\n" + "          FROM T_WMS_OUTSTOCK_DOC T\r\n"
					+ "          LEFT JOIN T_WMS_OUTSTOCK_ITEM T1\r\n" + "            ON T.ID = T1.OUTSTOCK_DOC_ID\r\n"
					+ "           AND T.DATA_AUTH = T1.DATA_AUTH\r\n"
					+ "          LEFT JOIN T_WMS_OUTSTOCK_DETAIL T2\r\n" + "            ON T2.ITEM_ID = T1.ID\r\n"
					+ "           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + "          LEFT JOIN T_CO_CUSTOMER T3\r\n"
					+ "            ON T3.ID = T.CUST_ID\r\n" + "           AND T.DATA_AUTH = T3.DATA_AUTH\r\n"
					+ "          LEFT JOIN SY_DICT_VAL T4\r\n" + "            ON T4.CODE = T.DOC_STATUS\r\n"
					+ "           AND T4.DICT_CODE = 'DOC_STATUS'\r\n" + "          LEFT JOIN T_CO_ITEM T5\r\n"
					+ "            ON T5.ID = T1.ITEM_CODE_ID\r\n" + "          LEFT JOIN T_CO_BOM T6\r\n"
					+ "            ON T6.ID = T1.MODEL_CODE_ID\r\n" + "          LEFT JOIN T_CO_ITEM T7\r\n"
					+ "            ON T7.ID = T6.ITEM_CODE_ID\r\n" + "          LEFT JOIN T_WMS_AREA T8\r\n"
					+ "            ON T8.ID = T1.WH_ID\r\n" + "         WHERE T.DOC_TYPE = 'DJ12'\r\n"
					+ "           AND T.DOC_STATUS <> '3'\r\n" + "           AND T.DATA_AUTH = ?\r\n"
					+ "           AND T3.CUSTOMER IS NOT NULL\r\n" + "           AND T1.PLAN_QTY IS NOT NULL\r\n"
					+ "           AND T1.OUT_QTY IS NOT NULL\r\n"
					 //+"           AND T8.ID = ?\r\n"
					+ "         GROUP BY T.DOC_NO,T1.CONNECT_DOC,T5.ITEM_CODE\r\n"
					+ "         ORDER BY PLAN_OUTSTOCK_DATE DESC) A";
		} else {
			sql = "SELECT DOC_NO,AREA_ID,SEND_NO,CUSTOMER,DOC_STATUS,PLAN_OUTSTOCK_DATE PLAN_DATE,ITEM_CODE,PLAN_QTY PLAN_NUM,SEND_NUM,IS_URGENT,\r\n"
					+ "        COALESCE(ROUND((CASE WHEN PLAN_QTY = '0' THEN 0  ELSE SEND_NUM / PLAN_QTY  END), 4) * 100,0) AS SEND_PERSEN\r\n"
					+ "  FROM (SELECT T.DOC_NO,\r\n" + "               MAX(T8.ID) AREA_ID,\r\n"
					+ "               MAX(T1.CONNECT_DOC) SEND_NO,\r\n"
					+ "               MAX(T3.CUSTOMER) CUSTOMER,\r\n"
					+ "               MAX(T4.VALUE) AS DOC_STATUS,\r\n"
					+ "               MIN(COALESCE(TO_CHAR(T.PLAN_OUTSTOCK_DATE, 'yyyy-MM-dd'), '暂无时间')) PLAN_OUTSTOCK_DATE,\r\n"
					+ "               MAX(COALESCE(T5.ITEM_CODE, T7.ITEM_CODE)) ITEM_CODE,\r\n"
					+ "               MAX(T1.PLAN_QTY) PLAN_QTY,\r\n" + "               SUM(T2.ITEM_QTY) SEND_NUM,\r\n"
					+ "               MAX(T.IS_URGENT) IS_URGENT\r\n" + "          FROM T_WMS_OUTSTOCK_DOC T\r\n"
					+ "          LEFT JOIN T_WMS_OUTSTOCK_ITEM T1\r\n" + "            ON T.ID = T1.OUTSTOCK_DOC_ID\r\n"
					+ "           AND T.DATA_AUTH = T1.DATA_AUTH\r\n"
					+ "          LEFT JOIN T_WMS_OUTSTOCK_DETAIL T2\r\n" + "            ON T2.ITEM_ID = T1.ID\r\n"
					+ "           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + "          LEFT JOIN T_CO_CUSTOMER T3\r\n"
					+ "            ON T3.ID = T.CUST_ID\r\n" + "           AND T.DATA_AUTH = T3.DATA_AUTH\r\n"
					+ "          LEFT JOIN SY_DICT_VAL T4\r\n" + "            ON T4.CODE = T.DOC_STATUS\r\n"
					+ "           AND T4.DICT_CODE = 'DOC_STATUS'\r\n" + "          LEFT JOIN T_CO_ITEM T5\r\n"
					+ "            ON T5.ID = T1.ITEM_CODE_ID\r\n" + "          LEFT JOIN T_CO_BOM T6\r\n"
					+ "            ON T6.ID = T1.MODEL_CODE_ID\r\n" + "          LEFT JOIN T_CO_ITEM T7\r\n"
					+ "            ON T7.ID = T6.ITEM_CODE_ID\r\n" + "          LEFT JOIN T_WMS_AREA T8\r\n"
					+ "            ON T8.ID = T1.WH_ID\r\n" + "         WHERE T.DOC_TYPE = 'DJ12'\r\n"
					+ "           AND T.DOC_STATUS <> '3'\r\n" + "           AND T.DATA_AUTH = ?\r\n"
					+ "           AND T3.CUSTOMER IS NOT NULL\r\n" + "           AND T1.PLAN_QTY IS NOT NULL\r\n"
					+ "           AND T1.OUT_QTY IS NOT NULL\r\n" + "           AND T8.ID = ?\r\n"
					+ "         GROUP BY T.DOC_NO,T1.CONNECT_DOC,T5.ITEM_CODE\r\n"
					+ "         ORDER BY PLAN_OUTSTOCK_DATE DESC) A";
		}//, areaId 
		List<KbOutStockDocInfo> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth},
				KbOutStockDocInfo.class);
		return list;
	}

	@Override
	public void addKbOutStockDocInfo(List<KbOutStockDocInfo> kbOutStockDocInfos) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbOutStockDocInfos);
	}

	@Override
	public List<KbOutStockDocStatus> getKbOutStockDocStatus() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbOutStockDocStatus.class);
	}

	@Override
	public void deleteKbOutStockDocStatus(List<KbOutStockDocStatus> kbOutStockDocStatuList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbOutStockDocStatuList);
	}

	@Override
	public List<KbOutStockDocStatus> getKbOutStockDocStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		logging.info("获取数据库类型:" + type);
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = " SELECT T1.VALUE AS DATA_NAME, COUNT(0) AS DATA_VALUE, MAX(T3.ID) AREA_ID \r\n"
					+ "     FROM T_WMS_OUTSTOCK_DOC T \r\n" + "    INNER JOIN SY_DICT_VAL T1 \r\n"
					+ "       ON T.DOC_STATUS = T1.CODE \r\n" + "      AND DICT_CODE = 'DOC_STATUS' \r\n"
					+ "     LEFT JOIN (SELECT OUTSTOCK_DOC_ID,WH_ID FROM T_WMS_OUTSTOCK_ITEM GROUP BY OUTSTOCK_DOC_ID,WH_ID) T2 \r\n"
					+ "       ON T.ID = T2.OUTSTOCK_DOC_ID \r\n" + "     LEFT JOIN T_WMS_AREA T3 \r\n"
					+ "       ON T3.ID = T2.WH_ID \r\n" + "    WHERE T.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE) \r\n"
					+ "      AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1 \r\n" + "      AND DOC_TYPE = 'DJ12' \r\n"
					+ "      AND T.DATA_AUTH = ?\r\n" 
					//+ "      AND T3.ID =?\r\n" 
					+ "    GROUP BY T1.VALUE ";
		} else {
			sql = " SELECT T1.VALUE AS DATA_NAME, COUNT(0) AS DATA_VALUE, MAX(T3.ID) AREA_ID\r\n"
					+ "   FROM T_WMS_OUTSTOCK_DOC T\r\n" + "  INNER JOIN SY_DICT_VAL T1\r\n"
					+ "     ON T.DOC_STATUS = T1.CODE\r\n" + "    AND DICT_CODE = 'DOC_STATUS'\r\n"
					+ "   LEFT JOIN (SELECT OUTSTOCK_DOC_ID,WH_ID FROM T_WMS_OUTSTOCK_ITEM GROUP BY OUTSTOCK_DOC_ID,WH_ID) T2\r\n"
					+ "     ON T.ID = T2.OUTSTOCK_DOC_ID\r\n" + "   LEFT JOIN T_WMS_AREA T3\r\n"
					+ "     ON T3.ID = T2.WH_ID\r\n" + "  WHERE T.PLAN_OUTSTOCK_DATE >= now()::date\r\n"
					+ "    AND T.PLAN_OUTSTOCK_DATE < now()::date + INTERVAL '1DAY'\r\n"
					+ "    AND DOC_TYPE = 'DJ12'\r\n" + "    AND T.DATA_AUTH = ?\r\n" + "    AND T3.ID = ?\r\n"
					+ "  GROUP BY T1.VALUE";
		}
		//, areaId
		List<KbOutStockDocStatus> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },
				KbOutStockDocStatus.class);
		return list;
	}

	@Override
	public void addKbOutStockDocStatus(List<KbOutStockDocStatus> kbOutStockDocStatus) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbOutStockDocStatus);
	}

	@Override
	public List<KbOutStockItemQty> getKbOutStockItemQty() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbOutStockItemQty.class);
	}

	@Override
	public void deleteKbOutStockItemQty(List<KbOutStockItemQty> kbOutStockItemQtieList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbOutStockItemQtieList);
	}

	@Override
	public List<KbOutStockItemQty> getKbOutStockItemQtyByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		logging.info("获取数据库类型:" + type);
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DATA_NAME, DATA_VALUE,AREA_ID \r\n"
					+ "    FROM (SELECT T5.ITEM_CODE DATA_NAME, SUM(T4.ITEM_QTY) AS DATA_VALUE, MIN(T.CREATE_TIME) CREATE_TIME,MAX(T3.ID) AREA_ID \r\n"
					+ "            FROM T_WMS_OUTSTOCK_ITEM T \r\n" + "            LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n"
					+ "              ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + "            LEFT JOIN T_CO_BOM T2 \r\n"
					+ "              ON T.ITEM_CODE_ID = T2.ID \r\n" + "            LEFT JOIN T_WMS_AREA T3 \r\n"
					+ "              ON T.WH_ID = T3.ID \r\n" + "			LEFT JOIN  T_WMS_OUTSTOCK_DETAIL T4\r\n"
					+ "             ON T4.ITEM_ID  = T.ID \r\n" + "			LEFT JOIN T_CO_ITEM T5 \r\n"
					+ "           ON T2.ITEM_CODE_ID = T5.ID\r\n"
					+ "           WHERE T4.CREATE_TIME >=TRUNC(SYSDATE) \r\n"
					+ "             AND T4.CREATE_TIME < TRUNC(SYSDATE) + 1 \r\n"
					+ "             AND T.DATA_AUTH =?\r\n" + "             AND T1.DOC_TYPE = 'DJ12' \r\n"
					+ "             AND T.OUT_QTY IS NOT NULL \r\n" 
					//+ "             AND T3.ID =? \r\n"
					+ "           GROUP BY T5.ITEM_CODE \r\n"
					+ "           ORDER BY SUM(T4.ITEM_QTY) DESC, MIN(T4.CREATE_TIME) DESC) A \r\n"
					+ "   WHERE ROWNUM = 5";
		} else {
			sql = " SELECT DATA_NAME, DATA_VALUE,AREA_ID \r\n"
					+ "    FROM (SELECT T5.ITEM_CODE DATA_NAME, SUM(T4.ITEM_QTY) AS DATA_VALUE, MIN(T.CREATE_TIME) CREATE_TIME,MAX(T3.ID) AREA_ID \r\n"
					+ "            FROM T_WMS_OUTSTOCK_ITEM T \r\n" + "            LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n"
					+ "              ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + "            LEFT JOIN T_CO_BOM T2 \r\n"
					+ "              ON T.MODEL_CODE_ID = T2.ID \r\n" + "            LEFT JOIN T_WMS_AREA T3 \r\n"
					+ "              ON T.WH_ID = T3.ID \r\n" + "			LEFT JOIN  T_WMS_OUTSTOCK_DETAIL T4\r\n"
					+ "             ON T4.ITEM_ID  = T.ID \r\n" + "			LEFT JOIN T_CO_ITEM T5 \r\n"
					+ "           ON T2.ITEM_CODE_ID = T5.ID\r\n" + "           WHERE T4.CREATE_TIME >=now()::date\r\n"
					+ "             AND T4.CREATE_TIME < now()::date + INTERVAL '1DAY'\r\n"
					+ "             AND T.DATA_AUTH = ?\r\n" + "             AND T1.DOC_TYPE = 'DJ12' \r\n"
					+ "             AND T.OUT_QTY IS NOT NULL \r\n" + "             AND T3.ID =?\r\n"
					+ "           GROUP BY T5.ITEM_CODE \r\n"
					+ "           ORDER BY SUM(T4.ITEM_QTY) DESC, MIN(T4.CREATE_TIME) DESC) A \r\n" + "   LIMIT 5";
		}//, areaId 
		List<KbOutStockItemQty> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth},
				KbOutStockItemQty.class);
		return list;
	}

	@Override
	public void addKbOutStockItemQty(List<KbOutStockItemQty> kbOutStockItemQties) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbOutStockItemQties);
	}

	@Override
	public List<KbOutStockTodayTime> getKbOutStockTodayTime() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbOutStockTodayTime.class);
	}

	@Override
	public void deleteKbOutStockTodayTime(List<KbOutStockTodayTime> kbOutStockTodayTimeList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbOutStockTodayTimeList);
	}

	@Override
	public List<KbOutStockTodayTime> getKbOutStockTodayTimeByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		logging.info("获取数据库类型:" + type);
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT  \n" + "      DOC_NO AS DATA_NAME, \n" + "      CASE  \n"
					+ "          WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) *24,2),0.00) \n"
					+ "          ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME)*24,2),0.00) \n"
					+ "      END AS DATA_VALUE \n" + "  FROM ( \n" + "      SELECT \n" + "          T1.DOC_NO, \n"
					+ "          MAX(T.CREATE_TIME) MAX_TIME, \n" + "          MIN(T.CREATE_TIME) MIN_TIME, \n"
					+ "          MAX((SELECT SUM(COALESCE(TO_NUMBER(T3.PLAN_QTY),0)) FROM t_wms_OUTSTOCK_item t3 WHERE T3.DOC_NO =T.DOC_NO AND T3.DATA_AUTH=T.DATA_AUTH)) AS PLAN_QTY, \n"
					+ "          MAX((SELECT SUM(COALESCE(TO_NUMBER(T4.out_qty),0)) FROM t_wms_OUTSTOCK_item t4 WHERE T4.DOC_NO =T.DOC_NO AND T4.DATA_AUTH=T.DATA_AUTH)) AS HANDOVER_QTY \n"
					+ "      FROM T_WMS_OUTSTOCK_DETAIL T  \n"
					+ "      LEFT JOIN T_WMS_OUTSTOCK_DOC T1 ON T.DOC_NO =T1.DOC_NO AND T.DATA_AUTH=T1.DATA_AUTH\n"
					+ "      LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID \n" + "      WHERE T1.DOC_TYPE = 'DJ12'  \n"
					+ "           AND T.CREATE_TIME >= trunc(sysdate)\n"
					+ "           AND T.CREATE_TIME < trunc(sysdate)+1\n" + "           AND T.DATA_AUTH =? \n"
					//+ "           AND T2.ID =?  \n" 
					+ "      GROUP BY T1.DOC_NO \n" + "      ORDER BY CASE  \n"
					+ "          WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) / 3600,2),0.00) \n"
					+ "          ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME) / 3600,2),0.00) \n"
					+ "      END DESC \n" + "  ) A \n" + "   WHERE ROWNUM <=5 ";
		} else {
			sql = "SELECT  \r\n" + "   DOC_NO AS DATA_NAME, \r\n" + "  CASE  \r\n"
					+ "  WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND(EXTRACT(EPOCH FROM (NOW() - MIN_TIME))::NUMERIC / 3600,2),0.00) \r\n"
					+ "     ELSE COALESCE(ROUND(EXTRACT(EPOCH FROM (MAX_TIME - MIN_TIME))::NUMERIC / 3600,2),0.00) \r\n"
					+ "     END AS DATA_VALUE\r\n" + "   FROM ( \r\n" + "     SELECT \r\n" + "      T1.DOC_NO, \r\n"
					+ "     MAX(T.CREATE_TIME) MAX_TIME, \r\n" + "     MIN(T.CREATE_TIME) MIN_TIME, \r\n"
					+ "    MAX((SELECT SUM(COALESCE(T3.PLAN_QTY::NUMERIC,0)) FROM t_wms_OUTSTOCK_item t3 WHERE T3.DOC_NO =T.DOC_NO AND T3.DATA_AUTH=T.DATA_AUTH)) AS PLAN_QTY, \r\n"
					+ "      MAX((SELECT SUM(COALESCE(T4.out_qty::NUMERIC,0)) FROM t_wms_OUTSTOCK_item t4 WHERE T4.DOC_NO =T.DOC_NO AND T4.DATA_AUTH=T.DATA_AUTH)) AS   HANDOVER_QTY \r\n"
					+ "     FROM T_WMS_OUTSTOCK_DETAIL T  \r\n"
					+ "   LEFT JOIN T_WMS_OUTSTOCK_DOC T1 ON T.DOC_NO =T1.DOC_NO AND T.DATA_AUTH=T1.DATA_AUTH\r\n"
					+ "   LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID \r\n" + "   WHERE T1.DOC_TYPE = 'DJ12'  \r\n"
					+ "     AND T.CREATE_TIME >= now()::DATE \r\n"
					+ "      AND T.CREATE_TIME < now()::DATE + INTERVAL '1DAY'       \r\n"
					+ "     AND T.DATA_AUTH =?  \r\n" + "      AND T2.ID =? \r\n" + "     GROUP BY T1.DOC_NO \r\n"
					+ "    ) AS A \r\n" + "    ORDER BY DATA_VALUE DESC \r\n" + "  LIMIT 5";
		}//, areaId
		List<KbOutStockTodayTime> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },
				KbOutStockTodayTime.class);
		return list;
	}

	@Override
	public void addKbOutStockTodayTime(List<KbOutStockTodayTime> kbOutStockTodayTimes) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbOutStockTodayTimes);
	}

	@Override
	public List<KbOutStockInventoryRate> getKbOutStockInventoryRate() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbOutStockInventoryRate.class);
	}

	@Override
	public void deleteKbOutStockInventoryRate(List<KbOutStockInventoryRate> kbOutStockInventoryRateList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbOutStockInventoryRateList);
	}

	@Override
	public List<KbOutStockInventoryRate> getKbOutStockInventoryRateByAreaIdAndDataAuth(String areaId,
			String kbDataAuth) {
		// TODO Auto-generated method stub

		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		logging.info("获取数据库类型:" + type);
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT TO_CHAR(TO_DATE(A.STATIS_DATE, 'yyyy-MM-dd'), 'MM-dd') DATA_NAME,\r\n"
					+ "       ROUND(NVL(DECODE(((INIT_QTY + ITEM_QTY) / 2),0,0,OUT_QTY / ((INIT_QTY + ITEM_QTY) / 2)),0),4) * 100 DATA_VALUE\r\n"
					+ "  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') STATIS_DATE\r\n"
					+ "          FROM DUAL T\r\n" + "        CONNECT BY LEVEL <= 7) A\r\n"
					+ "  LEFT JOIN (SELECT SUM(NVL(INIT_QTY, 0)) INIT_QTY,\r\n"
					+ "                    SUM(NVL(ITEM_QTY, 0)) ITEM_QTY,\r\n"
					+ "                    SUM(NVL(OUT_QTY, 0)) OUT_QTY,\r\n"
					+ "                    TO_CHAR(TRUNC(T.STATIS_DATE), 'YYYY-MM-DD') DATE_TIME\r\n"
					+ "               FROM T_WMS_STOCK_STATIS T\r\n" + "               LEFT JOIN T_WMS_AREA T1\r\n"
					+ "                 ON T.WH_CODE = T1.ID\r\n"
					+ "              WHERE T.STATIS_DATE >= TRUNC(SYSDATE) - 7\r\n"
					+ "                AND T.STATIS_DATE < TRUNC(SYSDATE) + 1\r\n"
					+ "                AND T.DATA_AUTH = ?\r\n" 
					//+ "                AND T1.ID = ?\r\n"
					+ "              GROUP BY TO_CHAR(TRUNC(T.STATIS_DATE), 'YYYY-MM-DD')) T2\r\n"
					+ "    ON A.STATIS_DATE = T2.DATE_TIME\r\n" + " ORDER BY STATIS_DATE";
		} else {
			sql = "SELECT\r\n" + "	to_char( to_date( A.STATIS_DATE, 'yyyy-MM-dd' ), 'MM-dd' ) DATA_NAME,\r\n"
					+ "	round( COALESCE ( OUT_QTY / NULLIF ( ( ( INIT_QTY + ITEM_QTY ) / 2 ), 0 ), 0 ), 4 ) * 100 DATA_VALUE \r\n"
					+ "FROM\r\n" + "	(\r\n" + "	SELECT\r\n"
					+ "		TO_CHAR( DATE ( T ), 'YYYY-MM-DD' ) AS STATIS_DATE \r\n" + "	FROM\r\n"
					+ "		generate_series ( ( CURRENT_TIMESTAMP - INTERVAL '6 day' ) :: DATE, CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T \r\n"
					+ "	)\r\n" + "	A LEFT JOIN (\r\n" + "	SELECT SUM\r\n"
					+ "		( COALESCE ( INIT_QTY, 0 ) ) INIT_QTY,\r\n"
					+ "		SUM ( COALESCE ( ITEM_QTY, 0 ) ) ITEM_QTY,\r\n"
					+ "		SUM ( COALESCE ( OUT_QTY, 0 ) ) OUT_QTY,\r\n"
					+ "		TO_CHAR( T.STATIS_DATE, 'YYYY-MM-DD' ) DATE_TIME \r\n" + "	FROM\r\n"
					+ "		T_WMS_STOCK_STATIS\r\n" + "		T LEFT JOIN T_WMS_AREA T1 ON T.WH_CODE = T1.ID \r\n"
					+ "	WHERE\r\n" + "		T.STATIS_DATE >= now( ) - INTERVAL '7 day' \r\n"
					+ "		AND T.STATIS_DATE < now( ) + INTERVAL '1 day' \r\n" + "		AND T.DATA_AUTH = ?\r\n"
					+ "		AND T1.ID = ?\r\n" + "	GROUP BY\r\n" + "		TO_CHAR( T.STATIS_DATE, 'YYYY-MM-DD' ) \r\n"
					+ "	) T2 ON A.STATIS_DATE = T2.DATE_TIME \r\n" + "ORDER BY\r\n" + "	STATIS_DATE";
		}
		//, areaId
		List<KbOutStockInventoryRate> list = ServiceFacade.getDaoSupport().queryForBeanList(sql,
				new Object[] { kbDataAuth }, KbOutStockInventoryRate.class);
		return list;
	}

	@Override
	public void addKbOutStockInventoryRate(List<KbOutStockInventoryRate> kbOutStockInventoryRates) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbOutStockInventoryRates);
	}

}
