package moredev.baseinfo.homepage.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.homepage.dao.HomePageDao;
@Repository
public class HomePageDaoImpl implements HomePageDao {
	
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	String dbType = daoSupport.getDbType().getName();
	@Override
	public Map<String, Object> getInventoryType(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(*) INVENTORY_TYPE_NUM  \r\n" + 
				"  FROM (SELECT T.ITEM_CODE_ID \r\n" + 
				"          FROM T_WMS_STOCK_INFO T\r\n" + 
				"         WHERE DATA_AUTH = ? "+ 
				"         GROUP BY ITEM_CODE_ID) T1";
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getQuantityReceived(String dataAuth) {
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT COALESCE(SUM(RECEIVE_QTY), 0) QUANTITY_RECEIVED\r\n" + 
					"  FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"  LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"  ON T.RECEIVE_DOC_ID =T1.ID \r\n" + 
					" WHERE T.CREATE_TIME >=current_date \r\n" + 
					"   AND T1.DOC_TYPE='DJ02'\r\n" + 
					"   AND T.DATA_AUTH=? ";
		}else {
			sql="SELECT NVL(SUM(RECEIVE_QTY), 0) QUANTITY_RECEIVED\r\n" + 
					"  FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"  LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"  ON T.RECEIVE_DOC_ID =T1.ID \r\n" + 
					" WHERE T.CREATE_TIME >= TRUNC(SYSDATE)\r\n" + 
					"   AND T.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"   AND T1.DOC_TYPE='DJ02'\r\n" + 
					"   AND T.DATA_AUTH=? ";
		}		 
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getReceivingInspectedNum(String dataAuth) {
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT SUM(COALESCE(ITEM_QTY,0)) RECEIVING_INSPECTED_NUM \r\n" + 
					"  FROM (SELECT T.CONNECT_DOC, T.DATA_AUTH\r\n" + 
					"          FROM T_QM_INSPECT_INFO T\r\n" + 
					"         WHERE T.STATUS IN ('1', '2', '3', '8')) T1\r\n" + 
					"  LEFT JOIN (SELECT A2.DOC_NO, A2.DATA_AUTH,A1.ITEM_QTY,A1.CREATE_TIME\r\n" + 
					"               FROM T_WMS_RECEIVE_ITEM A1\r\n" + 
					"               LEFT JOIN T_WMS_RECEIVE_DOC A2\r\n" + 
					"                 ON A1.RECEIVE_DOC_ID = A2.ID) T2\r\n" + 
					"    ON T1.CONNECT_DOC = T2.DOC_NO\r\n" + 
					"   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"   AND T1.DATA_AUTH=? ";
		}else {
			sql="SELECT SUM(NVL(ITEM_QTY,0)) RECEIVING_INSPECTED_NUM \r\n" + 
					"  FROM (SELECT T.CONNECT_DOC, T.DATA_AUTH\r\n" + 
					"          FROM T_QM_INSPECT_INFO T\r\n" + 
					"         WHERE T.STATUS IN ('1', '2', '3', '8')) T1\r\n" + 
					"  LEFT JOIN (SELECT A2.DOC_NO, A2.DATA_AUTH,A1.ITEM_QTY,A1.CREATE_TIME\r\n" + 
					"               FROM T_WMS_RECEIVE_ITEM A1\r\n" + 
					"               LEFT JOIN T_WMS_RECEIVE_DOC A2\r\n" + 
					"                 ON A1.RECEIVE_DOC_ID = A2.ID) T2\r\n" + 
					"    ON T1.CONNECT_DOC = T2.DOC_NO\r\n" + 
					"   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"   AND T1.DATA_AUTH=? ";
		}		 		
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getDeliverGoodsNum(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {			
		    sql="SELECT COALESCE(SUM(OUT_QTY),0) DELIVER_GOODS_NUM\r\n" + 
	        		"		  FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
	        		"		  LEFT JOIN  T_WMS_OUTSTOCK_DOC T1\r\n" + 
	        		"		  ON T.OUTSTOCK_DOC_ID=T1.ID\r\n" + 
	        		"		 WHERE T.CREATE_TIME >= current_date\r\n" + 
	        		"		   AND T1.DOC_TYPE='DJ11'\r\n" + 
	        		"		   AND T.DATA_AUTH= ?";
		}else {
		    sql="SELECT NVL(SUM(OUT_QTY),0) DELIVER_GOODS_NUM\r\n" + 
	        		"		  FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
	        		"		  LEFT JOIN  T_WMS_OUTSTOCK_DOC T1\r\n" + 
	        		"		  ON T.OUTSTOCK_DOC_ID=T1.ID\r\n" + 
	        		"		 WHERE T.CREATE_TIME >= TRUNC(SYSDATE)\r\n" + 
	        		"		   AND T.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
	        		"		   AND T1.DOC_TYPE='DJ11'\r\n" + 
	        		"		   AND T.DATA_AUTH= ?";
		}
        
        Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getPlaneReceiptCount(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {	
			sql="SELECT SUM(TODAY_NUM + OVERHUB_NUM) PLANE_RECEIPT_COUNT\r\n" + 
					"  FROM (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >=  current_date\r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ? ) A,\r\n" + 
					"       (SELECT COUNT(*) OVERHUB_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.DOC_STATUS = '1'\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE <  current_date\r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ? ) B";	
		}else {
			sql="SELECT SUM(TODAY_NUM + OVERHUB_NUM) PLANE_RECEIPT_COUNT\r\n" + 
					"  FROM (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ? ) A,\r\n" + 
					"       (SELECT COUNT(*) OVERHUB_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.DOC_STATUS = '1'\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < TRUNC(SYSDATE)\r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ? ) B";	
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getPlaneReceiptYoy(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {	
			sql="SELECT COALESCE(ROUND( ( TODAY_NUM - YESTEDAY_NUM ) /NULLIF( YESTEDAY_NUM,0), 2 ) * 100,0) || '%'  PLANE_RECEIPT_YOY \r\n" + 
					"  FROM (SELECT COUNT(*) YESTEDAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >= now() - INTERVAL '1 day' \r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < now() \r\n" + 
					"           AND T.Doc_Type='DJ02'\r\n" + 
					"           AND T.DATA_AUTH=? \r\n" + 
					"       ) A,\r\n" + 
					"       (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >=current_date\r\n" + 
					"           AND T.Doc_Type='DJ02'\r\n" + 
					"           AND T.DATA_AUTH=? \r\n" + 
					"           ) B \r\n" ;
		}else {
			sql="SELECT DECODE(YESTEDAY_NUM,0,0,ROUND((TODAY_NUM-YESTEDAY_NUM)/YESTEDAY_NUM,2))*100||'%' PLANE_RECEIPT_YOY \r\n" + 
					"  FROM (SELECT COUNT(*) YESTEDAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE) - 1\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < TRUNC(SYSDATE)\r\n" + 
					"           AND T.Doc_Type='DJ02'\r\n" + 
					"           AND T.DATA_AUTH=? \r\n" + 
					"       ) A,\r\n" + 
					"       (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.Doc_Type='DJ02'\r\n" + 
					"           AND T.DATA_AUTH=? \r\n" + 
					"           ) B \r\n" ;
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getPlaneReceiptOverdue(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT COALESCE(ROUND( OVERDUE_NUM / NULLIF(( OVERDUE_NUM + TODAY_NUM ),0), 2 ) * 100 ,0) || '%'  PLANE_RECEIPT_OVERDUE \r\n" + 
					"  FROM (SELECT COUNT(*) OVERDUE_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.DOC_STATUS = '1'\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < now() \r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ?) A,\r\n" + 
					"       (SELECT COALESCE(COUNT(*), 0) TODAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >=current_date \r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ?) B\r\n" ;
		}else {
			sql="SELECT DECODE(OVERDUE_NUM + TODAY_NUM,0,0,ROUND(OVERDUE_NUM / (OVERDUE_NUM + TODAY_NUM), 2) * 100) || '%' PLANE_RECEIPT_OVERDUE \r\n" + 
					"  FROM (SELECT COUNT(*) OVERDUE_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.DOC_STATUS = '1'\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < TRUNC(SYSDATE)\r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ?) A,\r\n" + 
					"       (SELECT NVL(COUNT(*), 0) TODAY_NUM\r\n" + 
					"          FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"         WHERE T.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T.DATA_AUTH = ?) B\r\n" ;
		}
		
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public List<Map<String, Object>> getPlaneReceiptList(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT A.DATE_TIME,COALESCE(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"					  FROM (\r\n" + 
					"						  SELECT TO_CHAR(DATE(T),'YYYY-MM-DD') AS DATE_TIME\r\n" + 
					"								FROM\r\n" + 
					"								generate_series (( CURRENT_TIMESTAMP - INTERVAL '6 day' ) :: DATE,CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T\r\n" + 
					"						) A\r\n" + 
					"					  LEFT JOIN (SELECT COUNT(*) DOCNUM,\r\n" + 
					"					                    TO_CHAR(T.PLAN_RECEIVE_DATE, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"					               FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"					              WHERE T.PLAN_RECEIVE_DATE >= now() - INTERVAL '7 day'\r\n" + 
					"					                AND T.PLAN_RECEIVE_DATE < now()+ INTERVAL '1 day'\r\n" + 
					"					                AND T.Doc_type='DJ02'\r\n" + 
					"					                AND T.data_auth=? \r\n" + 
					"					              GROUP BY TO_CHAR(T.PLAN_RECEIVE_DATE, 'YYYY-MM-DD')) T2\r\n" + 
					"					    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					"					 ORDER BY DATE_TIME ";
		}else {
			sql="SELECT A.DATE_TIME, NVL(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"          FROM DUAL T\r\n" + 
					"        CONNECT BY LEVEL <= 7) A\r\n" + 
					"  LEFT JOIN (SELECT COUNT(*) DOCNUM,\r\n" + 
					"                    TO_CHAR(TRUNC(T.PLAN_RECEIVE_DATE), 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"               FROM T_WMS_RECEIVE_DOC T\r\n" + 
					"              WHERE T.PLAN_RECEIVE_DATE >= SYSDATE - 7\r\n" + 
					"                AND T.PLAN_RECEIVE_DATE < SYSDATE + 1\r\n" + 
					"                AND T.Doc_type='DJ02'\r\n" + 
					"                AND T.data_auth=?\r\n" + 
					"              GROUP BY TO_CHAR(TRUNC(T.PLAN_RECEIVE_DATE), 'YYYY-MM-DD')) T2\r\n" + 
					"    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					" ORDER BY DATE_TIME ";
		}
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}
	@Override
	public Map<String, Object> getPurchaseWarehousingReceivingNum(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT TODAY_ITEM_QTY + YESTEDAY_ITEM_QTY  PURCHASE_WAREHOUSING_RECEIVING_NUM \r\n" + 
				"			FROM (SELECT COALESCE(SUM(T.ITEM_QTY), 0) TODAY_ITEM_QTY\r\n" + 
				"							FROM T_WMS_RECEIVE_ITEM T\r\n" + 
				"							LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
				"								ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
				"							 AND T1.DOC_TYPE = 'DJ02'\r\n" + 
				"							 AND T1.DATA_AUTH = ? \r\n" + 
				"						 WHERE T1.PLAN_RECEIVE_DATE >=current_date ) A ,\r\n" + 
				"					 (SELECT COALESCE(SUM(T.ITEM_QTY), 0) YESTEDAY_ITEM_QTY\r\n" + 
				"							FROM T_WMS_RECEIVE_ITEM T\r\n" + 
				"							LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
				"								ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
				"							 AND T1.DOC_TYPE = 'DJ02'\r\n" + 
				"							 AND T1.DATA_AUTH = ? \r\n" + 
				"						 WHERE T1.PLAN_RECEIVE_DATE >= now() - INTERVAL '1 day' \r\n" + 
				"							 AND T1.PLAN_RECEIVE_DATE < now()										 \r\n" + 
				"						)B";
		}else {
			sql="SELECT TODAY_ITEM_QTY + YESTEDAY_ITEM_QTY PURCHASE_WAREHOUSING_RECEIVING_NUM \r\n" + 
					"  FROM (SELECT NVL(SUM(T.ITEM_QTY), 0) TODAY_ITEM_QTY\r\n" + 
					"          FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"           AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T1.DATA_AUTH = ? \r\n" + 
					"         WHERE T1.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T1.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1) A,\r\n" + 
					"       (SELECT NVL(SUM(T.ITEM_QTY), 0) YESTEDAY_ITEM_QTY\r\n" + 
					"          FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"           AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T1.DATA_AUTH = ? \r\n" + 
					"         WHERE T1.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE) - 1\r\n" + 
					"           AND T1.PLAN_RECEIVE_DATE < TRUNC(SYSDATE)) B";
		}
		
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	
	@Override
	public Map<String, Object> getPurchaseWarehousingReceivingYoy(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT COALESCE(ROUND((TODAY_ITEM_QTY-YESTEDAY_ITEM_QTY)/NULLIF(YESTEDAY_ITEM_QTY,0),2),0)*100||'%' PURCHASE_WAREHOUSING_RECEIVING_YOY \r\n" + 
					"					  FROM (SELECT COALESCE(SUM(T.ITEM_QTY), 0) TODAY_ITEM_QTY \r\n" + 
					"					          FROM T_WMS_RECEIVE_ITEM T \r\n" + 
					"					          LEFT JOIN T_WMS_RECEIVE_DOC T1 \r\n" + 
					"					            ON T.RECEIVE_DOC_ID = T1.ID \r\n" + 
					"					            AND T1.DOC_TYPE = 'DJ02' \r\n" + 
					"					            AND T1.DATA_AUTH =? \r\n" + 
					"					         WHERE T1.PLAN_RECEIVE_DATE >= now()\r\n" + 
					"					           AND T1.PLAN_RECEIVE_DATE < now() + INTERVAL '1 day') A, \r\n" + 
					"					       (SELECT COALESCE(SUM(T.ITEM_QTY), 0) YESTEDAY_ITEM_QTY \r\n" + 
					"					          FROM T_WMS_RECEIVE_ITEM T \r\n" + 
					"					          LEFT JOIN T_WMS_RECEIVE_DOC T1 \r\n" + 
					"					            ON T.RECEIVE_DOC_ID = T1.ID \r\n" + 
					"					            AND T1.DOC_TYPE = 'DJ02' \r\n" + 
					"					            AND T1.DATA_AUTH = ? \r\n" + 
					"					         WHERE T1.PLAN_RECEIVE_DATE >= now()- INTERVAL '1 day'\r\n" + 
					"					           AND T1.PLAN_RECEIVE_DATE < now()) B";
		}else {
			sql="SELECT DECODE(YESTEDAY_ITEM_QTY,0,0,ROUND((TODAY_ITEM_QTY-YESTEDAY_ITEM_QTY)/YESTEDAY_ITEM_QTY,2))*100||'%' PURCHASE_WAREHOUSING_RECEIVING_YOY \r\n" + 
					"  FROM (SELECT NVL(SUM(T.ITEM_QTY), 0) TODAY_ITEM_QTY\r\n" + 
					"          FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"            AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"            AND T1.DATA_AUTH = ?\r\n" + 
					"         WHERE T1.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T1.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1) A,\r\n" + 
					"       (SELECT NVL(SUM(T.ITEM_QTY), 0) YESTEDAY_ITEM_QTY\r\n" + 
					"          FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"            AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"            AND T1.DATA_AUTH = ?\r\n" + 
					"         WHERE T1.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE) - 1\r\n" + 
					"           AND T1.PLAN_RECEIVE_DATE < TRUNC(SYSDATE)) B";
		}	
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	
	@Override
	public Map<String, Object> getPurchaseWarehousingReceivingOverdue(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT COALESCE\r\n" + 
					"	( ROUND( OVERDUE_NUM / NULLIF ( ( OVERDUE_NUM + TODAY_NUM ), 0 ), 2 ) * 100, 0 ) || '%' PURCHASE_WAREHOUSING_RECEIVING_OVERDUE \r\n" + 
					"FROM\r\n" + 
					"	(\r\n" + 
					"	SELECT COALESCE\r\n" + 
					"		( SUM ( T.ITEM_QTY ), 0 ) OVERDUE_NUM \r\n" + 
					"	FROM\r\n" + 
					"		T_WMS_RECEIVE_ITEM T\r\n" + 
					"		 LEFT JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.ID \r\n" + 
					"		AND T1.DOC_TYPE = 'DJ02' \r\n" + 
					"		AND T1.DATA_AUTH =? \r\n" + 
					"	WHERE\r\n" + 
					"		T1.PLAN_RECEIVE_DATE < now( ) \r\n" + 
					"	) A,\r\n" + 
					"	(\r\n" + 
					"	SELECT COALESCE\r\n" + 
					"		( SUM ( T.ITEM_QTY ), 0 ) TODAY_NUM \r\n" + 
					"	FROM\r\n" + 
					"		T_WMS_RECEIVE_ITEM T\r\n" + 
					"		LEFT JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.ID \r\n" + 
					"		AND T1.DOC_TYPE = 'DJ02' \r\n" + 
					"		AND T1.DATA_AUTH = ? \r\n" + 
					"	WHERE\r\n" + 
					"		T1.PLAN_RECEIVE_DATE >= now() - INTERVAL '1 day' \r\n" + 
					"		AND T1.PLAN_RECEIVE_DATE < now() \r\n" + 
					"	) B";	
		}else {
		 sql="SELECT DECODE(OVERDUE_NUM + TODAY_NUM,0,0,ROUND(OVERDUE_NUM / (OVERDUE_NUM + TODAY_NUM), 2) * 100) || '%' PURCHASE_WAREHOUSING_RECEIVING_OVERDUE\r\n" + 
				"  FROM (select NVL(SUM(T.ITEM_QTY), 0) OVERDUE_NUM\r\n" + 
				"          from T_WMS_RECEIVE_ITEM T\r\n" + 
				"          left join T_WMS_RECEIVE_DOC T1\r\n" + 
				"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
				"             AND T1.DOC_TYPE = 'DJ02'\r\n" + 
				"             AND T1.DATA_AUTH = ?\r\n" + 
				"         where  T1.PLAN_RECEIVE_DATE < TRUNC(SYSDATE)) A,\r\n" + 
				"       (select NVL(SUM(T.ITEM_QTY), 0) TODAY_NUM\r\n" + 
				"          from T_WMS_RECEIVE_ITEM T\r\n" + 
				"          left join T_WMS_RECEIVE_DOC T1\r\n" + 
				"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
				"             AND T1.DOC_TYPE = 'DJ02'\r\n" + 
				"            AND T1.DATA_AUTH = ?\r\n" + 
				"         where T1.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE)\r\n" + 
				"           AND T1.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1) B";		
		}
		
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public List<Map<String, Object>> getPurchaseWarehousingReceivingList(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT A.DATE_TIME, COALESCE(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"					  FROM (\r\n" + 
					"						SELECT TO_CHAR(DATE(T),'YYYY-MM-DD') AS DATE_TIME \r\n" + 
					"												FROM \r\n" + 
					"												generate_series (( CURRENT_TIMESTAMP - INTERVAL '6 day' ) :: DATE,CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T						\r\n" + 
					"						) A\r\n" + 
					"					  LEFT JOIN (select COALESCE(SUM(T.ITEM_QTY), 0) DOCNUM,\r\n" + 
					"					         TO_CHAR(T1.PLAN_RECEIVE_DATE, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"					          from T_WMS_RECEIVE_ITEM T\r\n" + 
					"					          left join T_WMS_RECEIVE_DOC T1\r\n" + 
					"					            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"					              WHERE T1.PLAN_RECEIVE_DATE >= now() - INTERVAL '7 day'\r\n" + 
					"					                AND T1.PLAN_RECEIVE_DATE < now() + INTERVAL '1 day'\r\n" + 
					"					                AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"					                AND T1.DATA_AUTH = ? \r\n" + 
					"					              GROUP BY TO_CHAR(T1.PLAN_RECEIVE_DATE, 'YYYY-MM-DD')) T2\r\n" + 
					"					    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					"					 ORDER BY DATE_TIME";
		}else {
			sql="SELECT A.DATE_TIME, NVL(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"          FROM DUAL T\r\n" + 
					"        CONNECT BY LEVEL <= 7) A\r\n" + 
					"  LEFT JOIN (select NVL(SUM(T.ITEM_QTY), 0) DOCNUM,\r\n" + 
					"         TO_CHAR(TRUNC(T1.PLAN_RECEIVE_DATE), 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"          from T_WMS_RECEIVE_ITEM T\r\n" + 
					"          left join T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"              WHERE T1.PLAN_RECEIVE_DATE >= TRUNC(SYSDATE) - 7\r\n" + 
					"                AND T1.PLAN_RECEIVE_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"                AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"                AND T1.DATA_AUTH = ?\r\n" + 
					"              GROUP BY TO_CHAR(TRUNC(T1.PLAN_RECEIVE_DATE), 'YYYY-MM-DD')) T2\r\n" + 
					"    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					" ORDER BY DATE_TIME ";
		}
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}
	@Override
	public Map<String, Object> getSalesInvoiceNum(String dataAuth) {
		// TODO Auto-generated method stub、
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT SUM(TODAY_NUM + OVERHUB_NUM) SALES_INVOICE_NUM\r\n" + 
					"					  FROM (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"					         WHERE T.PLAN_OUTSTOCK_DATE >= now()\r\n" + 
					"					           AND T.DOC_TYPE='DJ12'\r\n" + 
					"					           AND T.DATA_AUTH=? \r\n" + 
					"					           ) A,\r\n" + 
					"					       (SELECT COUNT(*) OVERHUB_NUM\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"					         WHERE T.DOC_STATUS = '1'\r\n" + 
					"					           AND T.DOC_TYPE='DJ12'\r\n" + 
					"					           AND T.DATA_AUTH=? \r\n" + 
					"					           AND T.PLAN_OUTSTOCK_DATE < now())B";
		}else {
			sql="SELECT SUM(TODAY_NUM + OVERHUB_NUM) SALES_INVOICE_NUM\r\n" + 
					"  FROM (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"         WHERE T.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.DOC_TYPE='DJ12'\r\n" + 
					"           AND T.DATA_AUTH=?\r\n" + 
					"           ) A,\r\n" + 
					"       (SELECT COUNT(*) OVERHUB_NUM\r\n" + 
					"          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"         WHERE T.DOC_STATUS = '1'\r\n" + 
					"           AND T.DOC_TYPE='DJ12'\r\n" + 
					"           AND T.DATA_AUTH=?\r\n" + 
					"           AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE)) B";
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getSalesInvoiceYoy(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT COALESCE(ROUND((TODAY_NUM - YESTEDAY_NUM) / NULLIF(YESTEDAY_NUM,0), 2),0) * 100 || '%' SALES_INVOICE_YOY\r\n" + 
					"					  FROM (SELECT COUNT(*) YESTEDAY_NUM\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"					         WHERE T.PLAN_OUTSTOCK_DATE >= now() - INTERVAL '1 day'\r\n" + 
					"					           AND T.PLAN_OUTSTOCK_DATE < now()\r\n" + 
					"					           AND T.DOC_TYPE = 'DJ12'\r\n" + 
					"					           AND T.DATA_AUTH =? ) A,\r\n" + 
					"					       (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"					         WHERE T.PLAN_OUTSTOCK_DATE >= now()\r\n" + 
					"					           AND T.DOC_TYPE = 'DJ12'\r\n" + 
					"					           AND T.DATA_AUTH = ? ) B";
		}else {
			sql="SELECT DECODE(YESTEDAY_NUM,0,0,ROUND((TODAY_NUM - YESTEDAY_NUM) / YESTEDAY_NUM, 2)) * 100 || '%' SALES_INVOICE_YOY\r\n" + 
					"  FROM (SELECT COUNT(*) YESTEDAY_NUM\r\n" + 
					"          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"         WHERE T.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE) - 1\r\n" + 
					"           AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE)\r\n" + 
					"           AND T.DOC_TYPE = 'DJ12'\r\n" + 
					"           AND T.DATA_AUTH = ?) A,\r\n" + 
					"       (SELECT COUNT(*) TODAY_NUM\r\n" + 
					"          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"         WHERE T.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.DOC_TYPE = 'DJ12'\r\n" + 
					"           AND T.DATA_AUTH = ?) B";
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getSalesInvoiceOverdue(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT COALESCE(ROUND(OVERDUE_NUM / NULLIF((OVERDUE_NUM + TODAY_NUM),0), 2) * 100,0) || '%' SALES_INVOICE_OVERDUE\r\n" + 
					"					  FROM (SELECT COUNT(*) OVERDUE_NUM\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"					         WHERE T.DOC_STATUS = '1'\r\n" + 
					"					           AND T.Doc_Type = 'DJ12'\r\n" + 
					"					           AND T.Data_Auth = ? \r\n" + 
					"					           AND T.PLAN_OUTSTOCK_DATE < now()\r\n" + 
					"					        \r\n" + 
					"					        ) A,\r\n" + 
					"					       (SELECT COALESCE(COUNT(*), 0) TODAY_NUM\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"					         WHERE T.PLAN_OUTSTOCK_DATE >= now()\r\n" + 
					"					           AND T.Doc_Type = 'DJ12'\r\n" + 
					"					           AND T.Data_Auth = ? \r\n" + 
					"					        ) B";
		}else {
			sql="SELECT DECODE(OVERDUE_NUM + TODAY_NUM,0,0,ROUND(OVERDUE_NUM / (OVERDUE_NUM + TODAY_NUM), 2) * 100) || '%' SALES_INVOICE_OVERDUE\r\n" + 
					"  FROM (SELECT COUNT(*) OVERDUE_NUM\r\n" + 
					"          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"         WHERE T.DOC_STATUS = '1'\r\n" + 
					"           AND T.Doc_Type = 'DJ12'\r\n" + 
					"           AND T.Data_Auth = ?\r\n" + 
					"           AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE)\r\n" + 
					"        \r\n" + 
					"        ) A,\r\n" + 
					"       (SELECT NVL(COUNT(*), 0) TODAY_NUM\r\n" + 
					"          FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"         WHERE T.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.Doc_Type = 'DJ12'\r\n" + 
					"           AND T.Data_Auth = ?\r\n" + 
					"        ) B";
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public List<Map<String, Object>> getSalesInvoiceList(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT A.DATE_TIME, COALESCE(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"					  FROM (\r\n" + 
					"							SELECT TO_CHAR(DATE(T),'YYYY-MM-DD') AS DATE_TIME FROM\r\n" + 
					"									generate_series (( CURRENT_TIMESTAMP - INTERVAL '6 day' ) :: DATE,CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T\r\n" + 
					"							) A\r\n" + 
					"					  LEFT JOIN (SELECT COUNT(*) DOCNUM,\r\n" + 
					"					                    TO_CHAR(T.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"					               FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"					              WHERE T.PLAN_OUTSTOCK_DATE >= now() - INTERVAL '7 day'\r\n" + 
					"					                AND T.PLAN_OUTSTOCK_DATE < now() + INTERVAL '1 day'\r\n" + 
					"					                AND T.DOC_TYPE = 'DJ12'\r\n" + 
					"					                AND T.DATA_AUTH =? \r\n" + 
					"					              GROUP BY TO_CHAR(T.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD')) T2\r\n" + 
					"					    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					"					 ORDER BY DATE_TIME " ;		
			
		}else {
			sql=" SELECT A.DATE_TIME, NVL(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"          FROM DUAL T\r\n" + 
					"        CONNECT BY LEVEL <= 7) A\r\n" + 
					"  LEFT JOIN (SELECT COUNT(*) DOCNUM,\r\n" + 
					"                    TO_CHAR(TRUNC(T.PLAN_OUTSTOCK_DATE), 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"               FROM T_WMS_OUTSTOCK_DOC T\r\n" + 
					"              WHERE T.PLAN_OUTSTOCK_DATE >= SYSDATE - 7\r\n" + 
					"                AND T.PLAN_OUTSTOCK_DATE < SYSDATE + 1\r\n" + 
					"                AND T.DOC_TYPE = 'DJ12'\r\n" + 
					"                AND T.DATA_AUTH = ? \r\n" + 
					"              GROUP BY TO_CHAR(TRUNC(T.PLAN_OUTSTOCK_DATE), 'YYYY-MM-DD')) T2\r\n" + 
					"    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					" ORDER BY DATE_TIME \r\n" ;		
			
		}
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}
	@Override
	public Map<String, Object> getSalesInvoiceModelNum(String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT TODAY_PLAN_QTY + YESTEDAY_PLAN_QTY SALES_INVOICE_MODEL_NUM\r\n" + 
					"					  FROM (SELECT COALESCE(SUM(T.PLAN_QTY), 0) TODAY_PLAN_QTY\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"					          LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"					            ON T.OUTSTOCK_DOC_ID = T1.ID           \r\n" + 
					"					         WHERE T1.PLAN_OUTSTOCK_DATE >= now()\r\n" + 
					"					           AND T1.PLAN_OUTSTOCK_DATE < now() + INTERVAL '1 day'\r\n" + 
					"					           AND T1.DOC_TYPE='DJ12'\r\n" + 
					"					           AND T1.DATA_AUTH=? \r\n" + 
					"					           ) A,\r\n" + 
					"					       (SELECT COALESCE(SUM(T.PLAN_QTY), 0) YESTEDAY_PLAN_QTY\r\n" + 
					"					          FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"					          LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"					            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"					         WHERE T1.PLAN_OUTSTOCK_DATE >= now()\r\n" + 
					"					           AND T1.DOC_TYPE='DJ12'\r\n" + 
					"					           AND T1.DATA_AUTH=? \r\n" + 
					"					        ) B";
		}else {
			sql="SELECT TODAY_PLAN_QTY + YESTEDAY_PLAN_QTY SALES_INVOICE_MODEL_NUM\r\n" + 
					"  FROM (SELECT NVL(SUM(T.PLAN_QTY), 0) TODAY_PLAN_QTY\r\n" + 
					"          FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"            ON T.OUTSTOCK_DOC_ID = T1.ID            \r\n" + 
					"         WHERE T1.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T1.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T1.DOC_TYPE='DJ12'\r\n" + 
					"           AND T1.DATA_AUTH=? \r\n" + 
					"           ) A,\r\n" + 
					"       (SELECT NVL(SUM(T.PLAN_QTY), 0) YESTEDAY_PLAN_QTY\r\n" + 
					"          FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"         WHERE T1.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE) - 1\r\n" + 
					"           AND T1.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE)\r\n" + 
					"           AND T1.DOC_TYPE='DJ12'\r\n" + 
					"           AND T1.DATA_AUTH=?\r\n" + 
					"        ) B";			
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getSalesInvoiceModelYoy(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT COALESCE(ROUND((TODAY_PLAN_QTY-YESTEDAY_PLAN_QTY)/NULLIF(YESTEDAY_PLAN_QTY,0),2),0)*100||'%' SALES_INVOICE_MODEL_YOY \r\n" + 
					"				  FROM (SELECT COALESCE(SUM(T.PLAN_QTY), 0) TODAY_PLAN_QTY \r\n" + 
					"				          FROM T_WMS_OUTSTOCK_ITEM T \r\n" + 
					"				          LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n" + 
					"				            ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + 
					"				         WHERE T1.PLAN_OUTSTOCK_DATE >= now()\r\n" + 
					"				           AND T1.PLAN_OUTSTOCK_DATE < now() + INTERVAL '1 day' \r\n" + 
					"				           AND T1.DOC_TYPE='DJ12' \r\n" + 
					"				           AND T1.DATA_AUTH=? \r\n" + 
					"				        ) A, \r\n" + 
					"				       (SELECT COALESCE(SUM(T.PLAN_QTY), 0) YESTEDAY_PLAN_QTY \r\n" + 
					"				          FROM T_WMS_OUTSTOCK_ITEM T \r\n" + 
					"				          LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n" + 
					"				            ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + 
					"				         WHERE T1.PLAN_OUTSTOCK_DATE >= now() - INTERVAL '1 day'\r\n" + 
					"				           AND T1.PLAN_OUTSTOCK_DATE < now()\r\n" + 
					"				           AND T1.DOC_TYPE='DJ12' \r\n" + 
					"				           AND T1.DATA_AUTH=? \r\n" + 
					"				        ) B";
		}else {
			sql="SELECT DECODE(YESTEDAY_PLAN_QTY,0,0,ROUND((TODAY_PLAN_QTY-YESTEDAY_PLAN_QTY)/YESTEDAY_PLAN_QTY,2))*100||'%' SALES_INVOICE_MODEL_YOY\r\n" + 
					"  FROM (SELECT NVL(SUM(T.PLAN_QTY), 0) TODAY_PLAN_QTY\r\n" + 
					"          FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"         WHERE T1.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T1.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T1.DOC_TYPE='DJ12'\r\n" + 
					"           AND T1.DATA_AUTH=?\r\n" + 
					"        ) A,\r\n" + 
					"       (SELECT NVL(SUM(T.PLAN_QTY), 0) YESTEDAY_PLAN_QTY\r\n" + 
					"          FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"         WHERE T1.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE) - 1\r\n" + 
					"           AND T1.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE)\r\n" + 
					"           AND T1.DOC_TYPE='DJ12'\r\n" + 
					"           AND T1.DATA_AUTH=?\r\n" + 
					"        ) B";
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public Map<String, Object> getSalesInvoiceModelOverdue(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT   COALESCE(ROUND(OVERDUE_NUM / NULLIF((OVERDUE_NUM + TODAY_NUM),0), 2) * 100,0) || '%' SALES_INVOICE_MODEL_OVERDUE\r\n" + 
					"					 FROM (select COALESCE(SUM(T.PLAN_QTY), 0) OVERDUE_NUM\r\n" + 
					"					         from T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"					         left join T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"					           ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"					        where  T1.PLAN_OUTSTOCK_DATE < now()\r\n" + 
					"					        AND T1.DOC_TYPE='DJ12'\r\n" + 
					"					          AND T1.DATA_AUTH=? \r\n" + 
					"					       ) A,\r\n" + 
					"					      (select COALESCE(SUM(T.PLAN_QTY), 0) TODAY_NUM\r\n" + 
					"					         from T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"					         left join T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"					           ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"					        where T1.PLAN_OUTSTOCK_DATE >=now()\r\n" + 
					"					          AND T1.DOC_TYPE='DJ12'\r\n" + 
					"					          AND T1.DATA_AUTH=? \r\n" + 
					"					       ) B";
		}else {
			sql="SELECT DECODE(OVERDUE_NUM + TODAY_NUM,0,0,ROUND(OVERDUE_NUM / (OVERDUE_NUM + TODAY_NUM), 2) * 100) || '%' SALES_INVOICE_MODEL_OVERDUE\r\n" + 
					"  FROM (select NVL(SUM(T.PLAN_QTY), 0) OVERDUE_NUM\r\n" + 
					"          from T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"          left join T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"         where  T1.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE)\r\n" + 
					"         AND T1.DOC_TYPE='DJ12'\r\n" + 
					"           AND T1.DATA_AUTH=?\r\n" + 
					"        ) A,\r\n" + 
					"       (select NVL(SUM(T.PLAN_QTY), 0) TODAY_NUM\r\n" + 
					"          from T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"          left join T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"         where T1.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE)\r\n" + 
					"           AND T1.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T1.DOC_TYPE='DJ12'\r\n" + 
					"           AND T1.DATA_AUTH=?\r\n" + 
					"        ) B";
		}
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql,dataAuth,dataAuth);
		return queryForMap;
	}
	@Override
	public List<Map<String, Object>> getSalesInvoiceModelList(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT A.DATE_TIME, COALESCE(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"					  FROM (\r\n" + 
					"							SELECT TO_CHAR(DATE(T),'YYYY-MM-DD') AS DATE_TIME FROM \r\n" + 
					"														generate_series (( CURRENT_TIMESTAMP - INTERVAL '6 day' ) :: DATE,CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T\r\n" + 
					"\r\n" + 
					"									) A\r\n" + 
					"					  LEFT JOIN (select COALESCE(SUM(T.PLAN_QTY), 0) DOCNUM,\r\n" + 
					"					         TO_CHAR(T1.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"					          from T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"					          left join T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"					            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"					              WHERE T1.PLAN_OUTSTOCK_DATE >= now() - INTERVAL '7 day'\r\n" + 
					"					                AND T1.PLAN_OUTSTOCK_DATE < now() + INTERVAL '1 day'\r\n" + 
					"					                AND T1.DOC_TYPE='DJ12'\r\n" + 
					"					                AND T1.DATA_AUTH=? \r\n" + 
					"					              GROUP BY TO_CHAR(T1.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD')) T2\r\n" + 
					"					    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					"					 ORDER BY DATE_TIME ";
		}else {
			sql="SELECT A.DATE_TIME, NVL(T2.DOCNUM, 0) DOC_NUMBER\r\n" + 
					"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"          FROM DUAL T\r\n" + 
					"        CONNECT BY LEVEL <= 7) A\r\n" + 
					"  LEFT JOIN (select NVL(SUM(T.PLAN_QTY), 0) DOCNUM,\r\n" + 
					"         TO_CHAR(TRUNC(T1.PLAN_OUTSTOCK_DATE), 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"          from T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"          left join T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"            ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"              WHERE T1.PLAN_OUTSTOCK_DATE >= TRUNC(SYSDATE) - 7\r\n" + 
					"                AND T1.PLAN_OUTSTOCK_DATE < TRUNC(SYSDATE) + 1\r\n" + 
					"                AND T1.DOC_TYPE='DJ12'\r\n" + 
					"                AND T1.DATA_AUTH=?\r\n" + 
					"              GROUP BY TO_CHAR(TRUNC(T1.PLAN_OUTSTOCK_DATE), 'YYYY-MM-DD')) T2\r\n" + 
					"    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					" ORDER BY DATE_TIME";
		}
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}
	@Override
	public List<Map<String, Object>> getPalnAndSjReceiveNum(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT to_char(to_date(A.DATE_TIME,'yyyy-MM-dd'),'MM-dd') DATE_TIME, COALESCE(T2.SJ_RECEIVE_NUM, 0) SJ_RECEIVE_NUM,\r\n" + 
					"					       COALESCE(T2.JH_RECEIVE_NUM, 0) JH_RECEIVE_NUM\r\n" + 
					"					  FROM (\r\n" + 
					"									SELECT TO_CHAR(DATE(T),'YYYY-MM-DD') AS DATE_TIME FROM\r\n" + 
					"													generate_series (( CURRENT_TIMESTAMP - INTERVAL '13 day' ) :: DATE,CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T\r\n" + 
					"									) A\r\n" + 
					"					  LEFT JOIN (SELECT SJ_RECEIVE_NUM, JH_RECEIVE_NUM,DATE_TIME\r\n" + 
					"					               FROM (SELECT COALESCE(SUM(RECEIVE_QTY), 0) SJ_RECEIVE_NUM,\r\n" + 
					"					                            COALESCE(SUM(PLAN_QTY), 0) JH_RECEIVE_NUM,\r\n" + 
					"					                            TO_CHAR(T1.CREATE_TIME, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"					                       FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"					                       LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"					                         ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"					                      WHERE T1.CREATE_TIME >=now() - INTERVAL '13 day'\r\n" + 
					"					                        AND T1.CREATE_TIME < now() + INTERVAL '1 day'\r\n" + 
					"					                        AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"					                        AND T1.DATA_AUTH=?\r\n" + 
					"					                      GROUP BY TO_CHAR(T1.CREATE_TIME,\r\n" + 
					"					                                       'YYYY-MM-DD') \r\n" + 
					"					                     )C) T2\r\n" + 
					"					    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					"					 ORDER BY DATE_TIME";
		}else {
			sql="SELECT to_char(to_date(A.DATE_TIME,'yyyy-MM-dd'),'MM-dd') DATE_TIME, NVL(T2.SJ_RECEIVE_NUM, 0) SJ_RECEIVE_NUM,\r\n" + 
					"       NVL(T2.JH_RECEIVE_NUM, 0) JH_RECEIVE_NUM\r\n" + 
					"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"          FROM DUAL T\r\n" + 
					"        CONNECT BY LEVEL <= 14) A\r\n" + 
					"  LEFT JOIN (SELECT SJ_RECEIVE_NUM, JH_RECEIVE_NUM,DATE_TIME\r\n" + 
					"               FROM (SELECT NVL(SUM(RECEIVE_QTY), 0) SJ_RECEIVE_NUM,\r\n" + 
					"                            NVL(SUM(PLAN_QTY), 0) JH_RECEIVE_NUM,\r\n" + 
					"                            TO_CHAR(TRUNC(T1.CREATE_TIME), 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"                       FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"                       LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"                         ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"                      WHERE T1.CREATE_TIME >= TRUNC(SYSDATE) - 13\r\n" + 
					"                        AND T1.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"                        AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"                        AND T1.DATA_AUTH=?\r\n" + 
					"                      GROUP BY TO_CHAR(TRUNC(T1.CREATE_TIME),\r\n" + 
					"                                       'YYYY-MM-DD') \r\n" + 
					"                     )) T2\r\n" + 
					"    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					" ORDER BY DATE_TIME";
		}
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}
	@Override
	public List<Map<String, Object>> getPalnAndSjOutNum(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT A.DATE_TIME, COALESCE(T2.SJ_OUTSTOCK_NUM, 0) SJ_OUTSTOCK_NUM,\r\n" + 
					"						       COALESCE(T2.JH_OUTSTOCK_NUM, 0) JH_OUTSTOCK_NUM\r\n" + 
					"						  FROM (\r\n" + 
					"							SELECT TO_CHAR(DATE(T),'YYYY-MM-DD') AS DATE_TIME FROM\r\n" + 
					"													generate_series (( CURRENT_TIMESTAMP - INTERVAL '13 day' ) :: DATE,CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T\r\n" + 
					"										) A\r\n" + 
					"						  LEFT JOIN (SELECT SJ_OUTSTOCK_NUM, JH_OUTSTOCK_NUM,DATE_TIME\r\n" + 
					"						               FROM (SELECT COALESCE(SUM(OUT_QTY), 0) SJ_OUTSTOCK_NUM,\r\n" + 
					"						                            COALESCE(SUM(PLAN_QTY), 0) JH_OUTSTOCK_NUM,\r\n" + 
					"						                            TO_CHAR(T1.CREATE_TIME, 'YYYY-MM-DD') DATE_TIME\r\n" + 
					"						                       FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
					"						                       LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
					"						                         ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
					"						                      WHERE T1.CREATE_TIME >= now() - INTERVAL '13 day'\r\n" + 
					"						                        AND T1.CREATE_TIME < now() + INTERVAL '1 day'\r\n" + 
					"						                        AND T1.DOC_TYPE = 'DJ12'\r\n" + 
					"						                        AND T1.DATA_AUTH=? \r\n" + 
					"						                      GROUP BY TO_CHAR(T1.CREATE_TIME,\r\n" + 
					"						                                       'YYYY-MM-DD')\r\n" + 
					"						                     )B) T2\r\n" + 
					"						    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
					"						 ORDER BY DATE_TIME ";
		}else {
			 sql=" SELECT A.DATE_TIME, NVL(T2.SJ_OUTSTOCK_NUM, 0) SJ_OUTSTOCK_NUM,\r\n" + 
						"       NVL(T2.JH_OUTSTOCK_NUM, 0) JH_OUTSTOCK_NUM\r\n" + 
						"  FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') DATE_TIME\r\n" + 
						"          FROM DUAL T\r\n" + 
						"        CONNECT BY LEVEL <= 14) A\r\n" + 
						"  LEFT JOIN (SELECT SJ_OUTSTOCK_NUM, JH_OUTSTOCK_NUM,DATE_TIME\r\n" + 
						"               FROM (SELECT NVL(SUM(OUT_QTY), 0) SJ_OUTSTOCK_NUM,\r\n" + 
						"                            NVL(SUM(PLAN_QTY), 0) JH_OUTSTOCK_NUM,\r\n" + 
						"                            TO_CHAR(TRUNC(T1.CREATE_TIME), 'YYYY-MM-DD') DATE_TIME\r\n" + 
						"                       FROM T_WMS_OUTSTOCK_ITEM T\r\n" + 
						"                       LEFT JOIN T_WMS_OUTSTOCK_DOC T1\r\n" + 
						"                         ON T.OUTSTOCK_DOC_ID = T1.ID\r\n" + 
						"                      WHERE T1.CREATE_TIME >= TRUNC(SYSDATE) - 13\r\n" + 
						"                        AND T1.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
						"                        AND T1.DOC_TYPE = 'DJ12'\r\n" + 
						"                        AND T1.DATA_AUTH=?\r\n" + 
						"                      GROUP BY TO_CHAR(TRUNC(T1.CREATE_TIME),\r\n" + 
						"                                       'YYYY-MM-DD') \r\n" + 
						"                     )) T2\r\n" + 
						"    ON A.DATE_TIME = T2.DATE_TIME\r\n" + 
						" ORDER BY DATE_TIME";
		}
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}
	@Override
	public List<Map<String, Object>> getAreaNumReceiptPie(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="SELECT SUM(RECEIVE_QTY) VALUE_S, WH_ID,MAX(AREA_NAME) NAME_S \r\n" + 
					"					 FROM (SELECT T.RECEIVE_QTY, T.WH_ID,T2.AREA_NAME\r\n" + 
					"					         FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"					         LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"					           ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"					         LEFT JOIN T_WMS_AREA T2\r\n" + 
					"					           ON T.WH_ID=T2.ID\r\n" + 
					"					        WHERE T1.DOC_TYPE = 'DJ02'\r\n" + 
					"					          AND T1.CREATE_TIME >=now()\r\n" + 
					"					          AND T1.CREATE_TIME < now() + INTERVAL '1 day'\r\n" + 
					"					          AND T1.DATA_AUTH=? \r\n" + 
					"					       ) A\r\n" + 
					"					GROUP BY WH_ID";
		}else {
			sql="SELECT SUM(RECEIVE_QTY) VALUE_S, WH_ID,MAX(AREA_NAME) NAME_S \r\n" + 
					"  FROM (SELECT T.RECEIVE_QTY, T.WH_ID,T2.AREA_NAME\r\n" + 
					"          FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"          LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"            ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"          LEFT JOIN T_WMS_AREA T2\r\n" + 
					"            ON T.WH_ID=T2.ID\r\n" + 
					"         WHERE T1.DOC_TYPE = 'DJ02'\r\n" + 
					"           AND T1.CREATE_TIME >= TRUNC(SYSDATE)\r\n" + 
					"           AND T1.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T1.DATA_AUTH=? \r\n" + 
					"        ) A\r\n" + 
					" GROUP BY WH_ID ";
		}
		
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}
	@Override
	public List<Map<String, Object>> getAreaNumOutPie(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (StrKit.equals("pg", dbType)) {
			sql="	SELECT SUM(OUT_QTY) VALUE_S, WH_ID,MAX(AREA_NAME) NAME_S \r\n" + 
					"					          FROM (SELECT T.OUT_QTY, T.WH_ID,T2.AREA_NAME \r\n" + 
					"					                  FROM T_WMS_OUTSTOCK_ITEM T \r\n" + 
					"					                  LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n" + 
					"					                    ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + 
					"					                  LEFT JOIN T_WMS_AREA T2 \r\n" + 
					"					                    ON T.WH_ID=T2.ID \r\n" + 
					"					                 WHERE T1.DOC_TYPE = 'DJ12' \r\n" + 
					"					                   AND T1.CREATE_TIME >=now()\r\n" + 
					"					                   AND T1.CREATE_TIME < now() + INTERVAL '1 day'\r\n" + 
					"					                  AND T1.DATA_AUTH=? \r\n" + 
					"					                ) A \r\n" + 
					"					         GROUP BY WH_ID	 ";
		}else {
			sql="SELECT SUM(OUT_QTY) VALUE_S, WH_ID,MAX(AREA_NAME) NAME_S \r\n" + 
					"          FROM (SELECT T.OUT_QTY, T.WH_ID,T2.AREA_NAME \r\n" + 
					"                  FROM T_WMS_OUTSTOCK_ITEM T \r\n" + 
					"                  LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \r\n" + 
					"                    ON T.OUTSTOCK_DOC_ID = T1.ID \r\n" + 
					"                  LEFT JOIN T_WMS_AREA T2 \r\n" + 
					"                    ON T.WH_ID=T2.ID \r\n" + 
					"                 WHERE T1.DOC_TYPE = 'DJ12' \r\n" + 
					"                   AND T1.CREATE_TIME >= TRUNC(SYSDATE) \r\n" + 
					"                   AND T1.CREATE_TIME < TRUNC(SYSDATE) + 1 \r\n" + 
					"                  AND T1.DATA_AUTH=? \r\n" + 
					"                ) A \r\n" + 
					"         GROUP BY WH_ID ";
		}
		List<Map<String, Object>> list=daoSupport.queryForMapList(sql,dataAuth);
		return list;
	}

}
