package moredev.wmsinfo.stockmanage.sched.task.jobx;
import java.util.List;
import java.util.Map;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

/**
 * @ClassName  BussRecheckInfo
 * @Description: ...库存复检触发器公共类
 * @version v1.0
 * @author lgh
 * @date 2022年10月26日下午1:52:09
 */
public class BussRecheckTrigInfo {

	/**@Description: TODO 查询库存信息
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 上午9:26:12
	 */
	
	UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
	String dataAuth = userPrincipal.getDataAuth();
	
	public List<Map<String, Object>> getRecheckItemList() {
		
		// TODO Auto-generated method stub
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
//			String sql = "select * from (SELECT DISTINCT T3.ID,T3.ITEM_SN,T3.ITEM_QTY,T3.DATA_AUTH,T3.STATUS,\r\n" + 
//					"          T3.WH_ID,T3.DISTRICT_ID,T3.STORAGE_ID,T3.ITEM_LOT,\r\n" + 
//					"         T3.IS_INSPECT,TT.ITEM_CODE,TT.ID ITEM_CODE_ID,TT.ITEM_NAME,T3.QC_STATUS, T1.CYCLE,\r\n" + 
//					"        TO_CHAR( COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE,'YYYY-MM-DD HH24:MI:SS') AS INSPECTLIMIT ,\r\n" + 
//					"         T3.SUPPLIER_ID,T4.SUPPLIER_NAME ,T3.CUST_ID,T5.CUSTOMER , \r\n" + 
//					"         TO_CHAR( T3.INSPECT_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSPECT_TIME,\r\n" + 
//					"         TO_CHAR( T3.INSTOCK_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSTOCK_TIME,\r\n" + 
//					"         T6.AREA_NAME AS WHNAME,T7.AREA_NAME AS DISTRICTNAME , T8.AREA_NAME AS STORAGENAME\r\n" + 
//					"        , CASE WHEN COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE-NOW()>= 0 THEN '0' \r\n" + 
//					"          WHEN  COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE-NOW()< 0  THEN '1'    END ISOVER \r\n" + 
//					"          FROM T_WMS_RECHECK_SCHEME  T1 \r\n" + 
//					"         LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID=T2.RECHECK_ID AND T2.DATA_AUTH=T1.DATA_AUTH \r\n" + 
//					"         LEFT JOIN T_CO_ITEM TT ON TT.ID=T2.ITEM_ID AND T2.DATA_AUTH=T1.DATA_AUTH \r\n" + 
//					"         LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_CODE_ID=T2.ITEM_ID  AND T2.DATA_AUTH =T3.DATA_AUTH \r\n" + 
//					"        LEFT JOIN T_CO_SUPPLIER T4 ON T3.SUPPLIER_ID=T4.ID AND T3.DATA_AUTH=T4.DATA_AUTH \r\n" + 
//					"        LEFT JOIN T_CO_CUSTOMER T5 ON T3.CUST_ID=T5.ID AND T3.DATA_AUTH=T5.DATA_AUTH \r\n" + 
//					"        LEFT JOIN T_WMS_AREA T6 ON T3.WH_ID=T6.ID \r\n" + 
//					"        LEFT JOIN T_WMS_AREA T7 ON T3.DISTRICT_ID=T7.ID \r\n" + 
//					"        LEFT JOIN T_WMS_AREA T8 ON T3.STORAGE_ID=T8.ID \r\n" + 
//					"        WHERE  T3.ITEM_SN IS NOT NULL  AND T3.ITEM_SN NOT IN (SELECT TI.ITEM_SN  FROM T_QM_RECHECK_DETAIL TI  LEFT JOIN T_QM_RECHECK_DOC TT  ON TI.DOC_ID =TT.ID \r\n" + 
//					"        LEFT JOIN T_QM_INSPECT_INFO TR ON TT.TEST_DOC=TR.DOC_NO AND TT.DATA_AUTH=TR.DATA_AUTH \r\n" + 
//					"        WHERE TR.STATUS  IN ('6','5','1','2','3','4')) AND T3.STATUS='2' \r\n" + 
//					"        ) where  isover ='1'\r\n";
////					"       and DATA_AUTH='6c6ff394138e488891995c4d408f4062' ";
			String sql = "SELECT *\r\n" + 
					"FROM (\r\n" + 
					"    SELECT DISTINCT\r\n" + 
					"        T3.ID,\r\n" + 
					"        T3.ITEM_SN,\r\n" + 
					"        T3.ITEM_QTY,\r\n" + 
					"        T3.DATA_AUTH,\r\n" + 
					"        T3.STATUS,\r\n" + 
					"        T3.WH_ID,\r\n" + 
					"        T3.DISTRICT_ID,\r\n" + 
					"        T3.STORAGE_ID,\r\n" + 
					"        T3.ITEM_LOT,\r\n" + 
					"        T3.IS_INSPECT,\r\n" + 
					"        TT.ITEM_CODE,\r\n" + 
					"        TT.ID AS ITEM_CODE_ID,\r\n" + 
					"        TT.ITEM_NAME,\r\n" + 
					"        T3.QC_STATUS,\r\n" + 
					"        TO_CHAR(COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE, 'YYYY-MM-DD HH24:MI:SS') AS INSPECTLIMIT,\r\n" + 
					"        T3.SUPPLIER_ID,\r\n" + 
					"        T4.SUPPLIER_NAME,\r\n" + 
					"        T3.CUST_ID,\r\n" + 
					"        T5.CUSTOMER,\r\n" + 
					"        TO_CHAR(T3.INSPECT_TIME, 'YYYY-MM-DD HH24:MI:SS') AS INSPECT_TIME,\r\n" + 
					"        TO_CHAR(T3.INSTOCK_TIME, 'YYYY-MM-DD HH24:MI:SS') AS INSTOCK_TIME,\r\n" + 
					"        T6.AREA_NAME AS WHNAME,\r\n" + 
					"        T7.AREA_NAME AS DISTRICTNAME,\r\n" + 
					"        T8.AREA_NAME AS STORAGENAME,\r\n" + 
					"        CASE\r\n" + 
					"            WHEN COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE - NOW() >= 0 THEN '0'\r\n" + 
					"            WHEN COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE - NOW() < 0 THEN '1'\r\n" + 
					"        END AS ISOVER\r\n" + 
					"    FROM T_WMS_RECHECK_SCHEME T1\r\n" + 
					"    LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID = T2.RECHECK_ID AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_ITEM TT ON TT.ID = T2.ITEM_ID AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_CODE_ID = T2.ITEM_ID AND T2.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_SUPPLIER T4 ON T3.SUPPLIER_ID = T4.ID AND T3.DATA_AUTH = T4.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_CUSTOMER T5 ON T3.CUST_ID = T5.ID AND T3.DATA_AUTH = T5.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_WMS_AREA T6 ON T3.WH_ID = T6.ID\r\n" + 
					"    LEFT JOIN T_WMS_AREA T7 ON T3.DISTRICT_ID = T7.ID\r\n" + 
					"    LEFT JOIN T_WMS_AREA T8 ON T3.STORAGE_ID = T8.ID\r\n" + 
					"    WHERE T3.ITEM_SN IS NOT NULL\r\n" + 
					"    AND T3.STATUS = '2'  AND T1.DATA_AUTH = ?\r\n" + 
					"    AND NOT EXISTS (\r\n" + 
					"                SELECT 1\r\n" + 
					"                FROM T_QM_RECHECK_DETAIL TI\r\n" + 
					"                LEFT JOIN T_QM_RECHECK_DOC TT ON TI.DOC_ID = TT.ID\r\n" + 
					"                LEFT JOIN T_QM_INSPECT_INFO TR ON TT.TEST_DOC = TR.DOC_NO AND TT.DATA_AUTH = TR.DATA_AUTH\r\n" + 
					"                WHERE TR.STATUS NOT IN ('6', '5') AND TI.ITEM_SN = T3.ITEM_SN\r\n" + 
					"        )\r\n" + 
					")\r\n" + 
					"WHERE isover = '1'";
			List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,dataAuth);
			return list;
			
		}else {
//			String sql = "select * from (SELECT DISTINCT T3.ID,T3.ITEM_SN,T3.ITEM_QTY,T3.DATA_AUTH,T3.STATUS,\r\n" + 
//					"          T3.WH_ID,T3.DISTRICT_ID,T3.STORAGE_ID,T3.ITEM_LOT,\r\n" + 
//					"         T3.IS_INSPECT,TT.ITEM_CODE,TT.ID ITEM_CODE_ID,TT.ITEM_NAME,T3.QC_STATUS, T1.CYCLE,\r\n" + 
//					"        TO_CHAR( COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE,'YYYY-MM-DD HH24:MI:SS') AS INSPECTLIMIT ,\r\n" + 
//					"         T3.SUPPLIER_ID,T4.SUPPLIER_NAME ,T3.CUST_ID,T5.CUSTOMER , \r\n" + 
//					"         TO_CHAR( T3.INSPECT_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSPECT_TIME,\r\n" + 
//					"         TO_CHAR( T3.INSTOCK_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSTOCK_TIME,\r\n" + 
//					"         T6.AREA_NAME AS WHNAME,T7.AREA_NAME AS DISTRICTNAME , T8.AREA_NAME AS STORAGENAME\r\n" + 
//					"        , CASE WHEN COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE-SYSDATE>= 0 THEN '0' \r\n" + 
//					"          WHEN  COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE-SYSDATE< 0  THEN '1'    END ISOVER \r\n" + 
//					"          FROM T_WMS_RECHECK_SCHEME  T1 \r\n" + 
//					"         LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID=T2.RECHECK_ID AND T2.DATA_AUTH=T1.DATA_AUTH \r\n" + 
//					"         LEFT JOIN T_CO_ITEM TT ON TT.ID=T2.ITEM_ID AND T2.DATA_AUTH=T1.DATA_AUTH \r\n" + 
//					"         LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_CODE_ID=T2.ITEM_ID  AND T2.DATA_AUTH =T3.DATA_AUTH \r\n" + 
//					"        LEFT JOIN T_CO_SUPPLIER T4 ON T3.SUPPLIER_ID=T4.ID AND T3.DATA_AUTH=T4.DATA_AUTH \r\n" + 
//					"        LEFT JOIN T_CO_CUSTOMER T5 ON T3.CUST_ID=T5.ID AND T3.DATA_AUTH=T5.DATA_AUTH \r\n" + 
//					"        LEFT JOIN T_WMS_AREA T6 ON T3.WH_ID=T6.ID \r\n" + 
//					"        LEFT JOIN T_WMS_AREA T7 ON T3.DISTRICT_ID=T7.ID \r\n" + 
//					"        LEFT JOIN T_WMS_AREA T8 ON T3.STORAGE_ID=T8.ID \r\n" + 
//					"        WHERE  T3.ITEM_SN IS NOT NULL  AND T3.ITEM_SN NOT IN (SELECT TI.ITEM_SN  FROM T_QM_RECHECK_DETAIL TI  LEFT JOIN T_QM_RECHECK_DOC TT  ON TI.DOC_ID =TT.ID \r\n" + 
//					"        LEFT JOIN T_QM_INSPECT_INFO TR ON TT.TEST_DOC=TR.DOC_NO AND TT.DATA_AUTH=TR.DATA_AUTH \r\n" + 
//					"        WHERE TR.STATUS  IN ('6','5','1','2','3','4')) AND T3.STATUS='2' \r\n" + 
//					"        ) where  isover ='1'\r\n";
////					"       and DATA_AUTH='6c6ff394138e488891995c4d408f4062' ";
			String sql = "select *\r\n" + 
					"from (\r\n" + 
					"    SELECT DISTINCT T3.ID, T3.ITEM_SN, T3.ITEM_QTY, T3.DATA_AUTH, T3.STATUS,\r\n" + 
					"           T3.WH_ID, T3.DISTRICT_ID, T3.STORAGE_ID, T3.ITEM_LOT,\r\n" + 
					"           T3.IS_INSPECT, TT.ITEM_CODE, TT.ID ITEM_CODE_ID, TT.ITEM_NAME, T3.QC_STATUS, T1.CYCLE,\r\n" + 
					"           TO_CHAR(COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE, 'YYYY-MM-DD HH24:MI:SS') AS INSPECTLIMIT,\r\n" + 
					"           T3.SUPPLIER_ID, T4.SUPPLIER_NAME, T3.CUST_ID, T5.CUSTOMER,\r\n" + 
					"           TO_CHAR(T3.INSPECT_TIME, 'YYYY-MM-DD HH24:MI:SS') AS INSPECT_TIME,\r\n" + 
					"           TO_CHAR(T3.INSTOCK_TIME, 'YYYY-MM-DD HH24:MI:SS') AS INSTOCK_TIME,\r\n" + 
					"           T6.AREA_NAME AS WHNAME, T7.AREA_NAME AS DISTRICTNAME, T8.AREA_NAME AS STORAGENAME,\r\n" + 
					"           CASE WHEN COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE - SYSDATE >= 0 THEN '0'\r\n" + 
					"                WHEN COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE - SYSDATE < 0 THEN '1' END ISOVER\r\n" + 
					"    FROM T_WMS_RECHECK_SCHEME T1\r\n" + 
					"    LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID = T2.RECHECK_ID AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_ITEM TT ON TT.ID = T2.ITEM_ID AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_CODE_ID = T2.ITEM_ID AND T2.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_SUPPLIER T4 ON T3.SUPPLIER_ID = T4.ID AND T3.DATA_AUTH = T4.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_CUSTOMER T5 ON T3.CUST_ID = T5.ID AND T3.DATA_AUTH = T5.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_WMS_AREA T6 ON T3.WH_ID = T6.ID\r\n" + 
					"    LEFT JOIN T_WMS_AREA T7 ON T3.DISTRICT_ID = T7.ID\r\n" + 
					"    LEFT JOIN T_WMS_AREA T8 ON T3.STORAGE_ID = T8.ID\r\n" + 
					"    WHERE T3.ITEM_SN IS NOT NULL \r\n" + 
					"		AND T3.STATUS = '2' AND T1.DATA_AUTH = ?\r\n" + 
					"		AND NOT EXISTS (\r\n" + 
					"				SELECT 1\r\n" + 
					"				FROM T_QM_RECHECK_DETAIL TI\r\n" + 
					"				LEFT JOIN T_QM_RECHECK_DOC TT ON TI.DOC_ID = TT.ID\r\n" + 
					"				LEFT JOIN T_QM_INSPECT_INFO TR ON TT.TEST_DOC = TR.DOC_NO AND TT.DATA_AUTH = TR.DATA_AUTH\r\n" + 
					"				WHERE TR.STATUS NOT IN ('6', '5') AND TI.ITEM_SN = T3.ITEM_SN\r\n" + 
					"		)\r\n" + 
					") \r\n" + 
					"where isover = '1'";
			List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,dataAuth);
			return list;
		}

		
	
	}
	
	/**@Description: TODO 查询参数配置信息
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 上午9:26:31
	 */
	public Map<String, Object> getUser(String dataAuth) {
		String sql ="SELECT T2.LOGIN_NAME, T2.ID AS USER_ID, T2.DEPT_ID FROM T_SYS_PARAMETER_INI T "
				+ "LEFT JOIN SY_USER T2 ON T2.LOGIN_NAME = T.VR_VALUE "
				+ "WHERE T.VR_CLASS = 'WMS029' AND T.DATA_AUTH=? AND ROWNUM <= 1";
		Map<String, Object> map=ServiceFacade.getDaoSupport().queryForMap(sql,dataAuth);
		return map;
	}

	/**@Description: TODO 根据物料sn修改库存状态
	 * @param status
	 * @param itemSn
	 * @param dataAuthStr
	 * @param userPrincipal
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 下午2:06:12
	 */
	public void editItemSn(String status, String itemSn, String dataAuthStr, String userId) {
		String sql="UPDATE T_WMS_STOCK_INFO SET STATUS=?,EDIT_USER=?,EDIT_TIME = sysdate  WHERE ITEM_SN = ? AND DATA_AUTH = ? ";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			sql="UPDATE T_WMS_STOCK_INFO SET STATUS=?,EDIT_USER=?,EDIT_TIME = now()  WHERE ITEM_SN = ? AND DATA_AUTH = ? ";
		}
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {status,userId,itemSn,dataAuthStr});
		
	}

	public static Map<String, Object> checkTimes(String itemSn,String dataAuth) {
		String sql ="SELECT (SELECT COUNT(1) FROM T_QM_RECHECK_DETAIL t1 \r\n" + 
				"LEFT JOIN T_QM_RECHECK_DOC t3\r\n" + 
				"ON t1.DOC_ID = t3.ID \r\n" + 
				"LEFT JOIN T_WMS_STOCK_INFO t4 \r\n" + 
				"ON t4.ITEM_SN = t1.ITEM_SN \r\n" + 
				"AND t4.DATA_AUTH = t1.DATA_AUTH \r\n" + 
				"LEFT JOIN T_CO_ITEM_EXTEND t2\r\n" + 
				"ON t2.ITEM_ID = t4.ITEM_CODE_ID \r\n" + 
				"LEFT JOIN T_WMS_RECHECK_SCHEME t5\r\n" + 
				"ON t5.id = t2.RECHECK_ID \r\n" + 
				"WHERE t1.ITEM_SN = ? AND t1.DATA_AUTH = ?) - (SELECT t5.TIMES  FROM T_QM_RECHECK_DETAIL t1 \r\n" + 
				"LEFT JOIN T_QM_RECHECK_DOC t3\r\n" + 
				"ON t1.DOC_ID = t3.ID \r\n" + 
				"LEFT JOIN T_WMS_STOCK_INFO t4 \r\n" + 
				"ON t4.ITEM_SN = t1.ITEM_SN \r\n" + 
				"AND t4.DATA_AUTH = t1.DATA_AUTH \r\n" + 
				"LEFT JOIN T_CO_ITEM_EXTEND t2\r\n" + 
				"ON t2.ITEM_ID = t4.ITEM_CODE_ID \r\n" + 
				"LEFT JOIN T_WMS_RECHECK_SCHEME t5\r\n" + 
				"ON t5.id = t2.RECHECK_ID \r\n" + 
				"WHERE t1.ITEM_SN = ? AND t1.DATA_AUTH = ?  FETCH FIRST ROWS ONLY) AS NUM FROM dual \r\n";
		Map<String, Object> map=ServiceFacade.getDaoSupport().queryForMap(sql,itemSn,dataAuth,itemSn,dataAuth);
		return map;
	}
}
