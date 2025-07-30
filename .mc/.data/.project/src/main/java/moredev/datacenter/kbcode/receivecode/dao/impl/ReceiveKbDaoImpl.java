package moredev.datacenter.kbcode.receivecode.dao.impl;

import java.util.List;

import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import moredev.datacenter.kbcode.receivecode.dao.ReceiveKbDao;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocItemQty;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocPutawayInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocSlow;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocStatus;


public class ReceiveKbDaoImpl implements ReceiveKbDao{
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private final Log log = LogFactory.getLog(this.getClass());
	
	@Override
	public List<KbReceiveDocInfo> getReceiveDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) { 
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT 	DOC_NO,AREA_NAME,SUPPLIER_NAME,\r\n" + 
					"       ITEM_CODE,ITEM_NAME,ITEM_SPEC,\r\n" + 
					"       TO_CHAR(TIME,'yyyy-MM-dd') PLAN_DATE,QC_STATUS,PLAN_QTY,\r\n" + 
					"       GIFT_QTY,RECEIVE_QTY,HANDOVER_QTY,IS_URGENT,AREA_ID,\r\n" + 
					"       DECODE(PLAN_QTY, 0, 0, ROUND((RECEIVE_QTY / PLAN_QTY) * 100, 0)) AS RECEIVE_PRO\r\n" + 
					"  FROM (SELECT MAX(T6.VALUE) AS INSPECT_STATUS_NAME,\r\n" + 
					"               SUM(T1.SHELVE_QTY) SHELVE_QTY,\r\n" + 
					"               T.DOC_NO,\r\n" + 
					"               MAX(T2.AREA_NAME) AREA_NAME,\r\n" + 
					"               MAX(T3.SUPPLIER_NAME) SUPPLIER_NAME,\r\n" + 
					"               MAX(T4.ITEM_CODE) ITEM_CODE,\r\n" + 
					"               MAX(T4.ITEM_NAME) ITEM_NAME,\r\n" + 
					"               MAX(T4.ITEM_SPEC) ITEM_SPEC,\r\n" + 
					"               MIN(T.PLAN_RECEIVE_DATE) AS TIME,\r\n" + 
					"               '未送检' AS QC_STATUS,MAX(T2.ID) AREA_ID,\r\n" + 
					"               MAX(COALESCE(T1.PLAN_QTY, 0)) PLAN_QTY,\r\n" + 
					"               MAX(COALESCE(T1.GIFT_QTY, 0)) GIFT_QTY,\r\n" + 
					"               MAX(COALESCE(T1.RECEIVE_QTY, 0)) AS RECEIVE_QTY,\r\n" + 
					"               MAX(COALESCE(T1.HANDOVER_QTY, 0)) AS HANDOVER_QTY,\r\n" + 
					"               MAX(T.IS_URGENT) IS_URGENT,\r\n" + 
					"               MAX((CASE\r\n" + 
					"                       WHEN (T.CREATE_TIME + INTERVAL '8' HOUR) < SYSDATE THEN\r\n" + 
					"                        'Y'\r\n" + 
					"                       ELSE\r\n" + 
					"                        'N'\r\n" + 
					"                   END)) AS IS_OVERTIME\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_ITEM T1\r\n" + 
					"            ON T.ID = T1.RECEIVE_DOC_ID\r\n" + 
					"           AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_WMS_AREA T2\r\n" + 
					"            ON T1.WH_ID = T2.ID\r\n" + 
					"           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_SUPPLIER T3\r\n" + 
					"            ON T.SUPPLIER_ID = T3.ID\r\n" + 
					"           AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_ITEM T4\r\n" + 
					"            ON T1.ITEM_CODE_ID = T4.ID\r\n" + 
					"           AND T.DATA_AUTH = T4.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_QM_INSPECT_INFO T5\r\n" + 
					"            ON T5.CONNECT_DOC = T.DOC_NO\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T6\r\n" + 
					"            ON T5.STATUS = T6.CODE\r\n" + 
					"           AND T6.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"         WHERE T.DATA_AUTH = ? \r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DOC_STATUS != '3'\r\n" + 
					"           AND T2.ID =?\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE > (SYSDATE - INTERVAL '50' DAY)\r\n" + 
					"         GROUP BY T.DOC_NO,T1.ITEM_CODE_ID) AA\r\n" + 
					" ORDER BY AA.TIME\r\n" ;
		} else {
			sql = "SELECT DOC_NO,AREA_NAME,SUPPLIER_NAME,ITEM_CODE,ITEM_NAME,ITEM_SPEC,\n" + 
					"       TO_CHAR(TIME,'yyyy-MM-dd') PLAN_DATE,QC_STATUS,PLAN_QTY,GIFT_QTY,RECEIVE_QTY,HANDOVER_QTY,IS_URGENT,AREA_ID,\n" +  
					"       CASE WHEN PLAN_QTY = 0 THEN 0 ELSE  ROUND((RECEIVE_QTY / PLAN_QTY ) * 100, 0) END AS RECEIVE_PRO	 \n" + 
					"  FROM (SELECT MAX(T6.VALUE) AS INSPECT_STATUS_NAME,\n" + 
					"               SUM(T1.SHELVE_QTY) SHELVE_QTY,\n" + 
					"               T.DOC_NO,MAX(T2.AREA_NAME)AREA_NAME,\n" + 
					"               MAX(T3.SUPPLIER_NAME) SUPPLIER_NAME,\n" + 
					"               MAX(T4.ITEM_CODE) ITEM_CODE,\n" + 
					"               MAX(T4.ITEM_NAME) ITEM_NAME,\n" + 
					"               MAX(T4.ITEM_SPEC) ITEM_SPEC,\n" + 
					"               MIN(T.PLAN_RECEIVE_DATE) AS TIME,\n" + 
					"               '未送检' AS QC_STATUS,\n" + 
					"               MAX(COALESCE(T1.PLAN_QTY,0)) PLAN_QTY,\n" + 
					"               MAX(COALESCE(T1.GIFT_QTY,0)) GIFT_QTY,\n" + 
					"               MAX(COALESCE(T1.RECEIVE_QTY, 0)) AS RECEIVE_QTY,\n" + 
					"               MAX(COALESCE(T1.HANDOVER_QTY, 0)) AS HANDOVER_QTY,\n" + 
					"               MAX(T.IS_URGENT) IS_URGENT, MAX(T2.ID) AREA_ID,\n" + 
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
					"               AND T2.ID = ? \n" + 
					"           AND T.PLAN_RECEIVE_DATE > (now() - INTERVAL '50' DAY)\n" + 
					"         GROUP BY T.DOC_NO,T1.ITEM_CODE_ID) AA\n" + 
					" ORDER BY AA.TIME ";
		}
		List<KbReceiveDocInfo> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbReceiveDocInfo.class);
		return list;
	}

	@Override
	public void addReceiveDocInfo(List<KbReceiveDocInfo> kbReceiveDocInfos) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbReceiveDocInfos);
	}

	@Override
	public void deleteReceiveDocInfo(List<KbReceiveDocInfo> kbReceiveDocInfos) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbReceiveDocInfos);
	}
	

	@Override
	public List<KbReceiveDocInfo> getKbReceiveDocInfo() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbReceiveDocInfo.class);
	}
	@Override
	public List<KbReceiveDocStatus> getReceiveDocStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql="SELECT T1.VALUE AS DATA_NAME, COUNT(0) AS DATA_VALUE, MAX(T3.ID) AREA_ID\r\n" + 
					"  FROM T_WMS_RECEIVE_DOC T\r\n" + 
					" INNER JOIN SY_DICT_VAL T1\r\n" + 
					"    ON T.DOC_STATUS = T1.CODE\r\n" + 
					"   AND DICT_CODE = 'DOC_STATUS'\r\n" + 
					"  LEFT JOIN (SELECT RECEIVE_DOC_ID,WH_ID from T_WMS_RECEIVE_ITEM group by RECEIVE_DOC_ID,WH_ID) T2\r\n" + 
					"    ON T.ID = T2.RECEIVE_DOC_ID\r\n" + 
					"  LEFT JOIN T_WMS_AREA T3\r\n" + 
					"    ON T3.ID = T2.WH_ID\r\n" + 
					" WHERE T.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE)\r\n" + 
					"   AND T.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"   AND DOC_TYPE = 'DJ02'\r\n" + 
					"   AND T.DATA_AUTH =?\r\n" + 
					"   AND T3.ID = ?\r\n" + 
					" GROUP BY T1.VALUE ";
		}else {
			sql="SELECT T1.VALUE AS DATA_NAME, COUNT(0) AS DATA_VALUE, MAX(T3.ID) AREA_ID\r\n" + 
					"  FROM T_WMS_RECEIVE_DOC T\r\n" + 
					" INNER JOIN SY_DICT_VAL T1\r\n" + 
					"    ON T.DOC_STATUS = T1.CODE\r\n" + 
					"   AND DICT_CODE = 'DOC_STATUS'\r\n" + 
					"  LEFT JOIN (SELECT RECEIVE_DOC_ID,WH_ID from T_WMS_RECEIVE_ITEM group by RECEIVE_DOC_ID,WH_ID) T2\r\n" + 
					"    ON T.ID = T2.RECEIVE_DOC_ID\r\n" + 
					"  LEFT JOIN T_WMS_AREA T3\r\n" + 
					"    ON T3.ID = T2.WH_ID\r\n" + 
					"  WHERE T.PLAN_RECEIVE_DATE >= now()::date \r\n" + 
					"    AND T.PLAN_RECEIVE_DATE < now()::date  + INTERVAL '1DAY'\r\n" + 
					"   AND DOC_TYPE = 'DJ02'\r\n" + 
					"   AND T.DATA_AUTH =?\r\n" + 
					"   AND T3.ID =? \r\n" + 
					" GROUP BY T1.VALUE ";
		}
		List<KbReceiveDocStatus> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbReceiveDocStatus.class);
		return list;
	}

	@Override
	public void deleteReceiveDocStatus(List<KbReceiveDocStatus> kbReceiveDocStatus) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbReceiveDocStatus);
	}

	@Override
	public void addReceiveDocStatus(List<KbReceiveDocStatus> kbReceiveDocStatus) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbReceiveDocStatus);
	}
	
	@Override
	public List<KbReceiveDocStatus> getKbReceiveDocStatus() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbReceiveDocStatus.class);
	}
	@Override
	public List<KbReceiveDocItemQty> getReceiveDocItemQtyByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DATA_NAME, DATA_VALUE,AREA_ID\r\n" + 
					"  FROM (SELECT T2.ITEM_CODE DATA_NAME, SUM(T.RECEIVE_QTY) AS DATA_VALUE, MIN(T.CREATE_TIME) CREATE_TIME,MAX(T3.ID) AREA_ID\r\n" + 
					"          FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"          LEFT JOIN T_CO_ITEM T2\r\n" + 
					"            ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"          LEFT JOIN T_WMS_AREA T3\r\n" + 
					"            ON T.WH_ID = T3.ID\r\n" + 
					"         WHERE T.CREATE_TIME >=TRUNC(SYSDATE)\r\n" + 
					"           AND T.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.RECEIVE_QTY IS NOT NULL\r\n" + 
					"           AND T3.ID = ?\r\n" + 
					"         GROUP BY T2.ITEM_CODE\r\n" + 
					"         ORDER BY SUM(T.RECEIVE_QTY) DESC, MIN(T.CREATE_TIME) DESC) A\r\n" + 
					" WHERE ROWNUM = 5";
		} else {
			sql = " SELECT DATA_NAME, DATA_VALUE,AREA_ID\r\n" + 
					"  FROM (SELECT T2.ITEM_CODE DATA_NAME, SUM(T.RECEIVE_QTY) AS DATA_VALUE, MIN(T.CREATE_TIME) CREATE_TIME,MAX(T3.ID) AREA_ID\r\n" + 
					"          FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"          LEFT JOIN T_CO_ITEM T2\r\n" + 
					"            ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"          LEFT JOIN T_WMS_AREA T3\r\n" + 
					"            ON T.WH_ID = T3.ID\r\n" + 
					"         WHERE T.CREATE_TIME >=now()::date \r\n" + 
					"           AND T.CREATE_TIME < now()::date  + INTERVAL '1DAY'\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.RECEIVE_QTY IS NOT NULL\r\n" + 
					"           AND T3.ID = ?\r\n" + 
					"         GROUP BY T2.ITEM_CODE\r\n" + 
					"         ORDER BY SUM(T.RECEIVE_QTY) DESC, MIN(T.CREATE_TIME) DESC) A\r\n" + 
					"  LIMIT 5";
		}
		List<KbReceiveDocItemQty> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbReceiveDocItemQty.class);
		return list;
	}

	@Override
	public void deleteReceiveDocItemQty(List<KbReceiveDocItemQty> kbReceiveDocItemQties) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbReceiveDocItemQties);
	}

	@Override
	public void addReceiveDocItemQty(List<KbReceiveDocItemQty> kbReceiveDocItemQties) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbReceiveDocItemQties);
		
	}

	@Override
	public List<KbReceiveDocItemQty> getKbReceiveDocItemQty() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbReceiveDocItemQty.class);
	}

	@Override
	public List<KbReceiveDocSlow> getReceiveDocSlowByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql= "SELECT A.DOC_NO DATA_NAME, A.TIME DATA_VALUE,AREA_ID\r\n" + 
					"  FROM (SELECT T2.DOC_NO, ROUND(TO_NUMBER(\r\n"+
					" (CASE WHEN MIN(COALESCE(T2.FINISH_TIME,TO_TIMESTAMP('1900-01-01','YYYY-MM-DD'))) =TO_TIMESTAMP('1900-01-01','YYYY-MM-DD') THEN SYSDATE ELSE MAX(T2.FINISH_TIME) END)\r\n"+
					" - MIN(T4.CREATE_TIME)) * 24, 2) AS TIME,MAX(T3.ID)AREA_ID\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_ITEM T2\r\n" + 
					"            ON T2.RECEIVE_DOC_ID = T.ID\r\n" + 
					"          LEFT JOIN T_WMS_AREA T3\r\n" + 
					"            ON T2.WH_ID = T3.ID\r\n" + 
					"        LEFT JOIN T_WMS_RECEIVE_DETAIL T4\r\n" + 
					"        ON T2.ID = T4.ITEM_ID and T.DOC_NO = T4.DOC_NO\r\n  "+
					"   and T4.CREATE_TIME>= trunc(sysdate)  AND T4.CREATE_TIME < trunc(sysdate)+1 \r\n" +
					"         WHERE T.ID IN\r\n" + 
					"               (SELECT DISTINCT T5.RECEIVE_DOC_ID FROM T_WMS_RECEIVE_ITEM T5\r\n" + 
					"                       LEFT JOIN T_WMS_RECEIVE_DETAIL T6 \r\n" + 
					"                       ON T5.ID = T6.ITEM_ID\r\n" + 
					"                       WHERE T6.CREATE_TIME>= trunc(sysdate)  \r\n" + 
					"                      AND T6.CREATE_TIME < trunc(sysdate)+1 )\r\n" + 
					"           AND T.DATA_AUTH =?\r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T3.ID = ?\r\n" + 
					"         GROUP BY T2.DOC_NO\r\n" + 
					"         ORDER BY TIME DESC) A\r\n" + 
					" WHERE ROWNUM = 5\r\n";
		} else {
			sql = "SELECT A.DOC_NO DATA_NAME, A.TIME DATA_VALUE,AREA_ID  \r\n" + 
					"    FROM (SELECT T2.DOC_NO, CAST(DATE_PART('epoch', \r\n" + 
					"  (CASE WHEN MIN(COALESCE(T2.FINISH_TIME,TO_TIMESTAMP('1900-01-01','YYYY-MM-DD'))) =TO_TIMESTAMP('1900-01-01','YYYY-MM-DD') THEN NOW() ELSE MAX(T2.FINISH_TIME) END) \r\n" +
				    " - MIN(T4.CREATE_TIME)) / 60 / 60 AS DECIMAL(10, 2)) AS TIME,MAX(T3.ID)AREA_ID  \r\n" + 
					"    FROM T_WMS_RECEIVE_DOC T  \r\n" + 
					"   LEFT JOIN T_WMS_RECEIVE_ITEM T2  \r\n" + 
					"   ON T2.RECEIVE_DOC_ID = T.ID  \r\n" + 
					"   LEFT JOIN T_WMS_AREA T3  \r\n" + 
					"     ON T2.WH_ID = T3.ID  \r\n" + 
					"   LEFT JOIN T_WMS_RECEIVE_DETAIL T4\r\n" + 
					"   ON T2.ID = T4.ITEM_ID and T.DOC_NO = T4.DOC_NO\r\n  "+
					"   and T4.CREATE_TIME>= NOW()::date  AND T4.CREATE_TIME < NOW()::date  + INTERVAL  '1DAY' \r\n" +
					"   WHERE T.ID IN  \r\n" + 
					"    (SELECT DISTINCT T5.RECEIVE_DOC_ID FROM T_WMS_RECEIVE_ITEM T5\r\n" + 
					"                       LEFT JOIN T_WMS_RECEIVE_DETAIL T6 \r\n" + 
					"                       ON T5.ID = T6.ITEM_ID\r\n" + 
					"                       WHERE T6.CREATE_TIME>= NOW()::date   \r\n" + 
					"                      AND T6.CREATE_TIME < NOW()::date  + INTERVAL  '1DAY')  \r\n" + 
					"      AND T.DATA_AUTH =?  \r\n" + 
					"      AND T.DOC_TYPE = 'DJ02'  \r\n" + 
					"      AND T3.ID = ? \r\n" + 
					"     GROUP BY T2.DOC_NO  \r\n" + 
					"  ORDER BY TIME DESC) A  \r\n" + 
					"   LIMIT 5";
		}
		List<KbReceiveDocSlow> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbReceiveDocSlow.class);
		return list;
	}

	@Override
	public void deleteReceiveDocSlow(List<KbReceiveDocSlow> keDocSlows) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(keDocSlows);
	}

	@Override
	public void addReceiveDocSlow(List<KbReceiveDocSlow> keDocSlows) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(keDocSlows);
	}


	@Override
	public List<KbReceiveDocSlow> getKbReceiveDocSlow() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbReceiveDocSlow.class);
	}
	@Override
	public List<KbReceiveDocPutawayInfo> getReceiveDocPutawayInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT T1.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, SUM(T.ITEM_QTY) AS ITEM_QTY,MAX(T1.ID)AREA_ID\r\n" + 
					"  FROM T_WMS_RECEIVE_DETAIL T\r\n" + 
					" INNER JOIN T_WMS_AREA T1\r\n" + 
					"    ON T.WH_ID = T1.ID\r\n" + 
					" INNER JOIN T_CO_ITEM T2\r\n" + 
					"    ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					" INNER JOIN T_WMS_RECEIVE_ITEM T3\r\n" + 
					"    ON T.ITEM_ID = T3.ID\r\n" + 
					" INNER JOIN T_WMS_RECEIVE_DOC T4\r\n" + 
					"    ON T3.RECEIVE_DOC_ID = T4.ID \r\n" + 
					"  LEFT JOIN T_WMS_STOCK_INFO T5\r\n" + 
					"    ON T5.ITEM_SN = T.ITEM_SN\r\n" + 
					"   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" + 
					" WHERE T5.DISTRICT_ID IS NULL\r\n" + 
					"   AND T5.STATUS ='2'   \r\n" + 
					"   AND T4.DOC_TYPE = 'DJ02' \r\n" + 
					"   AND T.DATA_AUTH = ? \r\n" + 
					"   AND T.CREATE_TIME >= trunc(sysdate)\r\n" + 
					"   AND T.CREATE_TIME <=trunc(sysdate)+1\r\n" + 
					"   AND T1.ID = ?\r\n" + 
					" GROUP BY T1.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME";
		} else {
			sql = "SELECT T1.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, SUM(T.ITEM_QTY) AS ITEM_QTY,MAX(T1.ID)AREA_ID  \r\n" + 
					"	  FROM T_WMS_RECEIVE_DETAIL T  \r\n" + 
					"	 INNER JOIN T_WMS_AREA T1  \r\n" + 
					"	    ON T.WH_ID = T1.ID  \r\n" + 
					"	 INNER JOIN T_CO_ITEM T2  \r\n" + 
					"	    ON T.ITEM_CODE_ID = T2.ID  \r\n" + 
					"	 INNER JOIN T_WMS_RECEIVE_ITEM T3  \r\n" + 
					"	    ON T.ITEM_ID = T3.ID  \r\n" + 
					"	 INNER JOIN T_WMS_RECEIVE_DOC T4  \r\n" + 
					"	    ON T3.RECEIVE_DOC_ID = T4.ID   \r\n" + 
					"	  LEFT JOIN T_WMS_STOCK_INFO T5  \r\n" + 
					"	    ON T5.ITEM_SN = T.ITEM_SN  \r\n" + 
					"	   AND T5.DATA_AUTH = T.DATA_AUTH  \r\n" + 
					"	 WHERE T5.DISTRICT_ID IS NULL  \r\n" + 
					"	   AND T5.STATUS ='2'   \r\n" + 
					"	   AND T4.DOC_TYPE = 'DJ02'   \r\n" + 
					"	   AND T.DATA_AUTH = ?     \r\n" + 
					"	   AND T.CREATE_TIME >= NOW()::date  \r\n" + 
					"	   AND T.CREATE_TIME <=NOW()::date  + INTERVAL  '1DAY'  \r\n" + 
					"	   AND T1.ID = ?  \r\n" + 
					"	 GROUP BY T1.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME";
		}
		List<KbReceiveDocPutawayInfo> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, areaId },KbReceiveDocPutawayInfo.class);
		return list;
	}

	@Override
	public void deleteReceiveDocPutawayInfo(List<KbReceiveDocPutawayInfo> kbReceiveDocPutawayInfos) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbReceiveDocPutawayInfos);
	}

	@Override
	public void addReceiveDocPutawayInfo(List<KbReceiveDocPutawayInfo> kbReceiveDocPutawayInfos) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbReceiveDocPutawayInfos);
	}

	@Override
	public List<KbReceiveDocPutawayInfo> getKbReceiveDocPutawayInfo() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbReceiveDocPutawayInfo.class);
	}







}
