package moredev.datacenter.kbcode.inventorycode.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.kbcode.inventorycode.dao.InventoryDao;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocInfo;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocStatus;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryStockPercent;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayLoss;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayProfit;

public class InventoryDaoImpl implements InventoryDao {
	@Autowired
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public List<KbInventoryDocInfo> getKbInventoryDocInfo() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbInventoryDocInfo.class);
	}

	@Override
	public void deleteKbInventoryDocInfo(List<KbInventoryDocInfo> kbInventoryDocInfoList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbInventoryDocInfoList);
	}

	@Override
	public List<KbInventoryDocInfo> getKbInventoryDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub	
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DOC_NO,STATUS,INV_DATE,AREA_ID,AREA_ID,ITEM_CODE,ITEM_NAME,ITEM_SPEC,STOCK_QTY,IS_URGENT,INV_QTY,\r\n" + 
					"        PROFIT_QTY,INV_PLAN\r\n" + 
					"  FROM (SELECT T.DOC_NO,\r\n" + 
					"               MAX(T4.VALUE)STATUS,\r\n" + 
					"               MIN(COALESCE(TO_CHAR(T.INV_DATE, 'yyyy-MM-dd'), '暂无时间')) INV_DATE,\r\n" + 
					" 				MAX(T5.AREA_NAME) AREA_NAME,\r\n"+			
					"               MAX(T5.ID) AREA_ID,\r\n" + 
					"               MAX(T2.ITEM_CODE) ITEM_CODE,\r\n" + 
					"               MAX(T2.ITEM_NAME) ITEM_NAME,\r\n" + 
					"               MAX(T2.ITEM_SPEC) ITEM_SPEC,\r\n" + 
					"               SUM(COALESCE(T1.STOCK_QTY,0)) STOCK_QTY,\r\n" + 
					"               SUM(COALESCE(T1.INV_QTY,0)) INV_QTY,\r\n" + 
					"               SUM(COALESCE(CASE WHEN T3.INV_STATUS = '0' THEN  0 WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3'\r\n" + 
					"              THEN T3.INV_QTY-T3.STOCK_QTY END,0)) PROFIT_QTY,\r\n"+
					"               MAX(T.IS_URGENT) IS_URGENT,\r\n" + 
					"         CAST(ROUND((CASE WHEN COUNT(T3.INV_STATUS) = '0' THEN  0 \r\n" + 
					"         ELSE (COUNT(CASE WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3' THEN T3.INV_STATUS END) / COUNT(T3.INV_STATUS)) END), 4) * 100 AS INT) AS INV_PLAN\r\n" + 
					"          FROM T_WMS_INVENTORY_DOC T\r\n" + 
					"          LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"            ON T.ID = T1.DOC_ID\r\n" + 
					"           AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_ITEM T2\r\n" + 
					"            ON T1.ITEM_CODE_ID = T2.ID\r\n" + 
					"           AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_WMS_INVENTORY_DETAIL T3\r\n" + 
					"            ON T1.ID = T3.ITEM_ID\r\n" + 
					"           AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"            ON T4.CODE = T.INV_DOC_STATUS\r\n" + 
					"           AND T4.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
					"          LEFT JOIN T_WMS_AREA T5\r\n" + 
					"            ON T5.ID = T1.WH_ID\r\n" + 
					"           AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"         WHERE T.INV_DOC_STATUS NOT IN ('6', '8', '9')\r\n" + 
					"           AND T.DATA_AUTH = ? \r\n" + 
					"           AND T5.ID = ?\r\n" + 
					"           AND T5.ID IS NOT NULL\r\n" + 
					"           AND T2.ID IS NOT NULL\r\n" + 
					"         GROUP BY T.DOC_NO,T2.ITEM_CODE\r\n" + 
					"         ORDER BY INV_DATE DESC) A\r\n" + 
					"" ;
		} else {
			sql = "SELECT DOC_NO,STATUS,INV_DATE,AREA_NAME,AREA_ID,ITEM_CODE,ITEM_NAME,ITEM_SPEC,STOCK_QTY,IS_URGENT,INV_QTY,\r\n" + 
					"        PROFIT_QTY,INV_PLAN\r\n" + 
					"  FROM (SELECT T.DOC_NO,\r\n" + 
					"               MAX(T4.VALUE)STATUS,\r\n" + 
					"               MIN(COALESCE(TO_CHAR(T.INV_DATE, 'yyyy-MM-dd'), '暂无时间')) INV_DATE,\r\n" + 
					" 				MAX(T5.AREA_NAME) AREA_NAME,\r\n"+				
					"               MAX(T5.ID) AREA_ID,\r\n" + 
					"               MAX(T2.ITEM_CODE) ITEM_CODE,\r\n" + 
					"               MAX(T2.ITEM_NAME) ITEM_NAME,\r\n" + 
					"               MAX(T2.ITEM_SPEC) ITEM_SPEC,\r\n" + 
					"               SUM(COALESCE(T3.STOCK_QTY,0)) STOCK_QTY,\r\n" + 
					"               SUM(COALESCE(T3.INV_QTY,0)) INV_QTY,\r\n" + 
					"               SUM(COALESCE(CASE WHEN T3.INV_STATUS = '0' THEN  0 WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3'\r\n" + 
					"              THEN T3.INV_QTY-T3.STOCK_QTY END,0)) PROFIT_QTY,\r\n"+
					"               MAX(T.IS_URGENT) IS_URGENT,\r\n" + 
					"         CAST(ROUND((CASE WHEN COUNT(T3.INV_STATUS) = '0' THEN  0 \r\n" + 
					"         ELSE (COUNT(CASE WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3' THEN T3.INV_STATUS END)::numeric / COUNT(T3.INV_STATUS)::numeric) END), 4) * 100 AS INT) AS INV_PLAN\r\n" + 
					"          FROM T_WMS_INVENTORY_DOC T\r\n" + 
					"          LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"            ON T.ID = T1.DOC_ID\r\n" + 
					"           AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_ITEM T2\r\n" + 
					"            ON T1.ITEM_CODE_ID = T2.ID\r\n" + 
					"           AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_WMS_INVENTORY_DETAIL T3\r\n" + 
					"            ON T1.ID = T3.ITEM_ID\r\n" + 
					"           AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"            ON T4.CODE = T.INV_DOC_STATUS\r\n" + 
					"           AND T4.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
					"          LEFT JOIN T_WMS_AREA T5\r\n" + 
					"            ON T5.ID = T1.WH_ID\r\n" + 
					"           AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"         WHERE T.INV_DOC_STATUS NOT IN ('6', '8', '9')\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T5.ID = ?\r\n" + 
					"           AND T5.ID IS NOT NULL\r\n" + 
					"           AND T2.ID IS NOT NULL\r\n" + 
					"         GROUP BY T.DOC_NO,T2.ITEM_CODE\r\n" + 
					"         ORDER BY INV_DATE DESC) A\r\n" + 
					"";
		}
		List<KbInventoryDocInfo> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbInventoryDocInfo.class);
		return list;
	}

	@Override
	public void addKbInventoryDocInfo(List<KbInventoryDocInfo> kbInventoryDocInfo) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbInventoryDocInfo);
	}

	@Override
	public List<KbInventoryDocStatus> getKbInventoryDocStatus() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbInventoryDocStatus.class);
	}

	@Override
	public void deleteKbInventoryDocStatus(List<KbInventoryDocStatus> kbInventoryDocStatuList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbInventoryDocStatuList);
	}

	@Override
	public List<KbInventoryDocStatus> getKbInventoryDocStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT T1.VALUE DATA_NAME, COUNT(1) AS DATA_VALUE\r\n" + 
					"    FROM T_WMS_INVENTORY_DOC T\r\n" + 
					"   LEFT JOIN SY_DICT_VAL T1\r\n" + 
					"    ON T.INV_DOC_STATUS = T1.CODE\r\n" + 
					"  AND T1.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
					"  WHERE 1=1 AND T.ID IN (select DISTINCT DOC_ID FROM T_WMS_INVENTORY_ITEM WHERE WH_ID=?) \r\n" + 
					"   AND T.INV_DATE >= trunc(sysdate)\r\n" + 
					"  AND T.INV_DATE < trunc(sysdate)+1\r\n" + 
					"  AND T.DATA_AUTH =?\r\n" + 
					"   GROUP BY T1.VALUE\r\n" + 
					"    ORDER BY DATA_NAME";
		} else {
			sql = "SELECT T1.VALUE DATA_NAME, COUNT(1) AS DATA_VALUE\r\n" + 
					"    FROM T_WMS_INVENTORY_DOC T\r\n" + 
					"    LEFT JOIN SY_DICT_VAL T1\r\n" + 
					"     ON T.INV_DOC_STATUS = T1.CODE\r\n" + 
					"     AND T1.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
					"     WHERE 1=1 AND ID IN (select DISTINCT DOC_ID FROM T_WMS_INVENTORY_ITEM WHERE WH_ID=?) \r\n" + 
					"   AND T.INV_DATE >= now()::date\r\n" + 
					"   AND T.INV_DATE < now()::date + INTERVAL '1DAY'\r\n" + 
					"    AND T.DATA_AUTH = ?\r\n" + 
					"     GROUP BY T1.VALUE\r\n" + 
					"     ORDER BY DATA_NAME\r\n";
		}
		List<KbInventoryDocStatus> list = daoSupport.queryForBeanList(sql, new Object[] {areaId , kbDataAuth },KbInventoryDocStatus.class);
		return list;
	}

	@Override
	public void addKbInventoryDocStatus(List<KbInventoryDocStatus> kbInventoryDocStatus) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbInventoryDocStatus);
	}

	@Override
	public List<KbInventoryStockPercent> getKbInventoryStockPercent() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbInventoryStockPercent.class);
	}

	@Override
	public void deleteKbInventoryStockPercent(List<KbInventoryStockPercent> kbInventoryStockPercentList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbInventoryStockPercentList);
	}

	@Override
	public List<KbInventoryStockPercent> getKbInventoryStockPercentByAreaIdAndDataAuth(String areaId,
			String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT TO_CHAR(TO_DATE(A.STATIS_DATE, 'yyyy-MM-dd'), 'MM-dd') DATA_NAME,\r\n" + 
					"       ROUND(COALESCE(CASE WHEN COUNT_QTY = 0 THEN 0 ELSE COUNT_QTY / INV_QTY END, 0) * 100, 4) DATA_VALUE\r\n" + 
					"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') STATIS_DATE   FROM DUAL T  CONNECT BY LEVEL <= 7) A\r\n" + 
					"  LEFT JOIN (SELECT T.INV_QTY, T1.COUNT_QTY, T.DATE_TIME\r\n" + 
					"               FROM (SELECT COUNT(1) INV_QTY,\r\n" + 
					"                            TO_CHAR(TRUNC(T.AUDIT_TIME), 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"                       FROM T_WMS_INVENTORY_DETAIL T\r\n" + 
					"                       LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"                         ON T.ITEM_ID = T1.ID\r\n" + 
					"                        AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                       LEFT JOIN T_WMS_INVENTORY_DOC T2\r\n" + 
					"                         ON T1.DOC_ID = T2.ID\r\n" + 
					"                        AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                       LEFT JOIN T_WMS_AREA T3\r\n" + 
					"                         ON T1.WH_ID = T3.ID\r\n" + 
					"                        AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                      WHERE 1=1 AND T.INV_STATUS  ='3' AND T.AUDIT_TIME >= TRUNC(SYSDATE) - 7\r\n" + 
					"                        AND T.AUDIT_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"                        AND T.DATA_AUTH = ?\r\n" + 
					"                        AND T1.WH_ID = ?\r\n" + 
					" 					     AND T1.ITEM_STATUS = '3'"+
					"                      GROUP BY TO_CHAR(TRUNC(T.AUDIT_TIME), 'YYYY-MM-DD')) T\r\n" + 
					"               LEFT JOIN (SELECT COUNT(1) AS COUNT_QTY,\r\n" + 
					"                                TO_CHAR(TRUNC(T.AUDIT_TIME), 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"                           FROM T_WMS_INVENTORY_DETAIL T\r\n" + 
					"                           LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"                             ON T.ITEM_ID = T1.ID\r\n" + 
					"                            AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                           LEFT JOIN T_WMS_INVENTORY_DOC T2\r\n" + 
					"                             ON T1.DOC_ID = T2.ID\r\n" + 
					"                            AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                           LEFT JOIN T_WMS_AREA T3\r\n" + 
					"                             ON T1.WH_ID = T3.ID\r\n" + 
					"                            AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                          WHERE T.PROFIT_QTY = 0\r\n" + 
					"                            AND T2.INV_DOC_STATUS = '8'\r\n" + 
					" 					     	 AND T1.ITEM_STATUS = '3'"+
					"                            AND T.AUDIT_TIME >= TRUNC(SYSDATE) - 7\r\n" + 
					"                            AND T.AUDIT_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"                            AND T.DATA_AUTH = ?\r\n" + 
					"                            AND T1.WH_ID = ?\r\n" + 
					"                          GROUP BY TO_CHAR(TRUNC(T.AUDIT_TIME), 'YYYY-MM-DD')) T1\r\n" + 
					"                 ON T.DATE_TIME = T1.DATE_TIME) T2\r\n" + 
					"    ON A.STATIS_DATE = T2.DATE_TIME\r\n" + 
					" ORDER BY STATIS_DATE\r\n";
		} else {
			sql = "SELECT TO_CHAR(TO_DATE(A.STATIS_DATE, 'yyyy-MM-dd'), 'MM-dd') DATA_NAME,\r\n" + 
					"       ROUND(COALESCE(CASE WHEN COUNT_QTY = 0 THEN 0 ELSE COUNT_QTY::numeric / INV_QTY END::numeric, 0) * 100, 2) AS DATA_VALUE\r\n" + 
					"  FROM (\r\n" + 
					"			\r\n" + 
					"SELECT  TO_CHAR( DATE ( T ), 'YYYY-MM-DD' ) AS STATIS_DATE  FROM\r\n" + 
					"				generate_series ( ( CURRENT_TIMESTAMP - INTERVAL '6 day' ) :: DATE, CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T\r\n" + 
					"	) A\r\n" + 
					"  LEFT JOIN (SELECT T.INV_QTY, T1.COUNT_QTY, T.DATE_TIME\r\n" + 
					"               FROM (SELECT COUNT(1) INV_QTY,\r\n" + 
					"                            TO_CHAR(T.AUDIT_TIME, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"                       FROM T_WMS_INVENTORY_DETAIL T\r\n" + 
					"                       LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"                         ON T.ITEM_ID = T1.ID\r\n" + 
					"                        AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                       LEFT JOIN T_WMS_INVENTORY_DOC T2\r\n" + 
					"                         ON T1.DOC_ID = T2.ID\r\n" + 
					"                        AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                       LEFT JOIN T_WMS_AREA T3\r\n" + 
					"                         ON T1.WH_ID = T3.ID\r\n" + 
					"                        AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                      WHERE 1=1 AND T.INV_STATUS  ='3' AND T.AUDIT_TIME >=now()::date - INTERVAL '7 DAY'\r\n" + 
					"                        AND T.AUDIT_TIME < now()::date+ INTERVAL '1 DAY'\r\n" + 
					"                        AND T.DATA_AUTH =?\r\n" + 
					"                        AND T1.WH_ID = ?\r\n" + 
					"                      GROUP BY TO_CHAR(T.AUDIT_TIME, 'YYYY-MM-DD')) T\r\n" + 
					"               LEFT JOIN (SELECT COUNT(1) AS COUNT_QTY,\r\n" + 
					"                                TO_CHAR(T.AUDIT_TIME, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"                           FROM T_WMS_INVENTORY_DETAIL T\r\n" + 
					"                           LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
					"                             ON T.ITEM_ID = T1.ID\r\n" + 
					"                            AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                           LEFT JOIN T_WMS_INVENTORY_DOC T2\r\n" + 
					"                             ON T1.DOC_ID = T2.ID\r\n" + 
					"                            AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                           LEFT JOIN T_WMS_AREA T3\r\n" + 
					"                             ON T1.WH_ID = T3.ID\r\n" + 
					"                            AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"                          WHERE T.PROFIT_QTY = 0\r\n" + 
					"                            AND T2.INV_DOC_STATUS = '8'\r\n" + 
					"                            AND T.AUDIT_TIME >= now()::date- INTERVAL '7 DAY'\r\n" + 
					"                            AND T.AUDIT_TIME < now()::date + INTERVAL '1 DAY'\r\n" + 
					"                            AND T.DATA_AUTH = ?\r\n" + 
					"                            AND T1.WH_ID = ?\r\n" + 
					"                          GROUP BY TO_CHAR(T.AUDIT_TIME, 'YYYY-MM-DD')) T1\r\n" + 
					"                 ON T.DATE_TIME = T1.DATE_TIME) T2\r\n" + 
					"    ON A.STATIS_DATE = T2.DATE_TIME\r\n" + 
					" ORDER BY STATIS_DATE\r\n" ;
		}
		List<KbInventoryStockPercent> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId, kbDataAuth, areaId },KbInventoryStockPercent.class);
		return list;
	}

	@Override
	public void addKbInventoryStockPercent(List<KbInventoryStockPercent> kbInventoryStockPercents) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbInventoryStockPercents);
	}

	@Override
	public List<KbInventoryTodayLoss> getKbInventoryTodayLoss() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbInventoryTodayLoss.class);
	}

	@Override
	public void deleteKbInventoryTodayLoss(List<KbInventoryTodayLoss> kbKbInventoryTodayLosseList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbKbInventoryTodayLosseList);
	}

	@Override
	public List<KbInventoryTodayLoss> getKbInventoryTodayLossByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT T5.AREA_NAME,\r\n" + 
					"       T2.ITEM_CODE,\r\n" + 
					"       MAX(T2.ITEM_NAME)ITEM_NAME,\r\n" + 
					"       MAX(T2.ITEM_SPEC)ITEM_SPEC,\r\n" + 
					"       SUM(T3.PROFIT_QTY) AS LOSS_NUM\r\n" + 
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
					"  LEFT JOIN T_WMS_AREA T5\r\n" + 
					"    ON T5.ID = T1.WH_ID\r\n" + 
					"   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
					" WHERE T3.INV_TIME >= TRUNC(SYSDATE)\r\n" + 
					"   AND T3.INV_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"   AND T3.INV_STATUS = '3'\r\n" + 
					"   AND T.DATA_AUTH = ?\r\n" + 
					"   AND T5.ID = ?\r\n" + 
					"   AND T3.INV_RESULT ='2'\r\n" + 
					"  GROUP BY T5.AREA_NAME, T2.ITEM_CODE";
		} else {
			sql = "SELECT T5.AREA_NAME,\r\n" + 
					"       T2.ITEM_CODE,\r\n" + 
					"       MAX(T2.ITEM_NAME)ITEM_NAME,\r\n" + 
					"       MAX(T2.ITEM_SPEC)ITEM_SPEC,\r\n" + 
					"       SUM(T3.PROFIT_QTY) AS LOSS_NUM\r\n" + 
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
					"  LEFT JOIN T_WMS_AREA T5\r\n" + 
					"    ON T5.ID = T1.WH_ID\r\n" + 
					"   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
					" WHERE T3.INV_TIME >= now()::date\r\n" + 
					"   AND T3.INV_TIME < now()::date + INTERVAL '1DAY'\r\n" + 
					"   AND T3.INV_STATUS = '3'\r\n" + 
					"   AND T.DATA_AUTH = ?\r\n" + 
					"   AND T5.ID = ?\r\n" + 
					"   AND T3.INV_RESULT ='2'\r\n" + 
					"  GROUP BY T5.AREA_NAME, T2.ITEM_CODE\r\n" + 
					"";
		}
		List<KbInventoryTodayLoss> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbInventoryTodayLoss.class);
		return list;
	}

	@Override
	public void addKbInventoryTodayLoss(List<KbInventoryTodayLoss> kbInventoryTodayLosses) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbInventoryTodayLosses);
	}

	@Override
	public List<KbInventoryTodayProfit> getKbInventoryTodayProfit() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbInventoryTodayProfit.class);
	}

	@Override
	public void deleteKbInventoryTodayProfit(List<KbInventoryTodayProfit> kbKbInventoryTodayLosseList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbKbInventoryTodayLosseList);
	}

	@Override
	public List<KbInventoryTodayProfit> getKbInventoryTodayProfitByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT T5.AREA_NAME,\r\n" + 
					"       T2.ITEM_CODE,\r\n" + 
					"       MAX(T2.ITEM_NAME)ITEM_NAME,\r\n" + 
					"       MAX(T2.ITEM_SPEC)ITEM_SPEC,\r\n" + 
					"       SUM(T3.PROFIT_QTY) AS PROFIT_NUM\r\n" + 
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
					"  LEFT JOIN T_WMS_AREA T5\r\n" + 
					"    ON T5.ID = T1.WH_ID\r\n" + 
					"   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
					" WHERE T3.INV_TIME >= TRUNC(SYSDATE)\r\n" + 
					"   AND T3.INV_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"   AND T3.INV_STATUS = '3'\r\n" + 
					"   AND T.DATA_AUTH = ?\r\n" + 
					"   AND T5.ID = ?\r\n" + 
					"   AND T3.INV_RESULT in('1','4')\r\n" + 
					"  GROUP BY T5.AREA_NAME, T2.ITEM_CODE";
		} else {
			sql = "SELECT T5.AREA_NAME,\r\n" + 
					"       T2.ITEM_CODE,\r\n" + 
					"       MAX(T2.ITEM_NAME)ITEM_NAME,\r\n" + 
					"       MAX(T2.ITEM_SPEC)ITEM_SPEC,\r\n" + 
					"       SUM(T3.PROFIT_QTY) AS PROFIT_NUM\r\n" + 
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
					"  LEFT JOIN T_WMS_AREA T5\r\n" + 
					"    ON T5.ID = T1.WH_ID\r\n" + 
					"   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
					" WHERE T3.INV_TIME >= now()::date\r\n" + 
					"   AND T3.INV_TIME < now()::date + INTERVAL '1DAY'\r\n" + 
					"   AND T3.INV_STATUS = '3'\r\n" + 
					"   AND T.DATA_AUTH = ?\r\n" + 
					"   AND T5.ID = ?\r\n" + 
					"   AND T3.INV_RESULT in('1','4')\r\n" + 
					"  GROUP BY T5.AREA_NAME, T2.ITEM_CODE\r\n" + 
					"";
		}
		List<KbInventoryTodayProfit> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbInventoryTodayProfit.class);
		return list;
	}

	@Override
	public void addKbInventoryTodayProfit(List<KbInventoryTodayProfit> kbInventoryTodayLosses) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbInventoryTodayLosses);
	}

}
