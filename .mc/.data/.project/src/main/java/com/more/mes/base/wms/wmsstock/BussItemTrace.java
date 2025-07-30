package com.more.mes.base.wms.wmsstock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**  
 * @ClassName: BussItemTrace
 * @Description:物料追溯
 * @author chs
 * @date 2022-12-04 05:05:23
*/  
public class BussItemTrace {

	/**  
	* @Description: 物料追溯--查询物料SN基本信息
	* @param @param itemSn
	* @param @return    参数  
	* @return List<Map>    返回类型  
	* @author chs
	* @date 2022年10月26日 
	*/  
	public static List<Map<String,Object>> getItemBaseInfo(String itemSn,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String,Object>> map= new ArrayList<Map<String,Object>>();
//		String sql = " SELECT TL.ITEM_CODE_ID,TL.ITEM_CODE,TI.ITEM_SPEC,TI.ITEM_NAME,TS.SUPPLIER_NAME,TL.ITEM_LOT,TL.ITEM_QTY, \r\n" + 
//				"       SDVV.VALUE AS QC_VALUE,TL.STATUS,SDV.VALUE AS STATUS_VALUE,TL.QC_STATUS,\r\n" + 
//				"       TO_CHAR(TL.INSTOCK_TIME, 'yyyy-MM-dd HH24:MI:SS') AS INSTOCK_TIME,\r\n" + 
//				"       TO_CHAR(TL.PRODUCT_DATE, 'yyyy-MM-dd HH24:MI:SS') AS PRODUCT_DATE,\r\n" + 
//				"       TO_CHAR(TL.INVALID_DATE, 'yyyy-MM-dd') AS INVALID_DATE,TL.TRACE_CODE\r\n" + 
//				"  FROM (SELECT T2.ITEM_CODE_ID,T.*, T2.ITEM_CODE, T2.ITEM_LOT, T2.TRACE_CODE\r\n" + 
//				"          FROM (SELECT ITEM_SN,DATA_AUTH,SUPPLIER_CODE,STATUS,ITEM_QTY,\r\n" + 
//				"                       INSTOCK_TIME,PRODUCT_DATE,INVALID_DATE,QC_STATUS\r\n" + 
//				"                  FROM T_WMS_STOCK_INFO\r\n" + 
//				"                UNION ALL\r\n" + 
//				"                SELECT ITEM_SN,DATA_AUTH,SUPPLIER_CODE,STATUS,ITEM_QTY,\r\n" + 
//				"                       INSTOCK_TIME,PRODUCT_DATE,INVALID_DATE,QC_STATUS\r\n" + 
//				"                  FROM T_WMS_STOCK_INFO_HISTORY) T\r\n" + 
//				"          LEFT JOIN T_CO_ITEM_SN_INFO T2\r\n" + 
//				"            ON T.ITEM_SN = T2.ITEM_SN\r\n" + 
//				"           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
//				"        UNION ALL\r\n" + 
//				"        SELECT null,A.ITEM_SN,A.DATA_AUTH,A.SUPPLIER_CODE,NULL,A.ITEM_QTY,\r\n" + 
//				"               NULL,A.PRODUCE_DATE AS PRODUCT_DATE,NULL,NULL,A.ITEM_CODE,A.ITEM_LOT,NULL\r\n" + 
//				"          FROM T_WMS_MID_ITEM A\r\n" + 
//				"         WHERE A.ITEM_SN NOT IN\r\n" + 
//				"               (SELECT B.ITEM_SN\r\n" + 
//				"                  FROM T_WMS_STOCK_INFO B\r\n" + 
//				"                 WHERE B.DATA_AUTH = A.DATA_AUTH\r\n" + 
//				"                UNION ALL\r\n" + 
//				"                SELECT C.ITEM_SN\r\n" + 
//				"                  FROM T_WMS_STOCK_INFO_HISTORY C\r\n" + 
//				"                 WHERE C.DATA_AUTH = A.DATA_AUTH)) TL\r\n" + 
//				"  LEFT JOIN T_CO_SUPPLIER TS\r\n" + 
//				"    ON TL.SUPPLIER_CODE = TS.SUPPLIER_CODE\r\n" + 
//				"   AND TL.DATA_AUTH = TS.DATA_AUTH\r\n" + 
//				"  LEFT JOIN SY_DICT_VAL SDV\r\n" + 
//				"    ON TL.STATUS = SDV.CODE\r\n" + 
//				"   AND SDV.DICT_CODE = 'ITEM_SN_STATUS'\r\n" + 
//				"  LEFT JOIN T_CO_ITEM TI\r\n" + 
//				"    ON TL.ITEM_CODE_ID = TI.ID\r\n" + 
//				"   AND TL.DATA_AUTH = TI.DATA_AUTH\r\n" + 
//				"  LEFT JOIN SY_DICT_VAL SDVV\r\n" + 
//				"    ON TL.QC_STATUS = SDVV.CODE\r\n" + 
//				"   AND SDVV.DICT_CODE = 'QC_STATUS'\r\n" + 
//				" WHERE TL.ITEM_SN = ?\r\n" + 
//				"   AND TL.DATA_AUTH = ?";
		
		StringBuffer sb = new StringBuffer();
		sb.append("   	SELECT TL.ITEM_CODE_ID \"ITEM_CODE_ID\",TI.ITEM_CODE \"ITEM_CODE\",TI.ITEM_SPEC \"ITEM_SPEC\",TI.ITEM_NAME \"ITEM_NAME\",TS.SUPPLIER_NAME \"SUPPLIER_NAME\",TL.ITEM_LOT \"ITEM_LOT\",TL.ITEM_QTY \"ITEM_QTY\",	");
		sb.append("   	SDVV.VALUE AS \"QC_VALUE\",TL.STATUS,SDV.VALUE AS \"STATUS_VALUE\",TL.QC_STATUS \"QC_STATUS\",	");
		sb.append("		TO_CHAR(TL.INSTOCK_TIME, 'yyyy-MM-dd HH24:MI:SS') AS \"INSTOCK_TIME\",	");
		sb.append("		TO_CHAR(TL.PRODUCT_DATE, 'yyyy-MM-dd HH24:MI:SS') AS \"PRODUCT_DATE\",	");
		sb.append("		TO_CHAR(TL.INVALID_DATE, 'yyyy-MM-dd') AS \"INVALID_DATE\",TL.TRACE_CODE \"TRACE_CODE\"	");
		sb.append("		FROM (SELECT T.*, T2.ITEM_LOT, T2.TRACE_CODE	");
		//2023年11月17日 修改sql 修改ITEM_CODE_ID来源
		sb.append("				FROM (SELECT ITEM_CODE_ID,ITEM_SN,DATA_AUTH,SUPPLIER_ID,STATUS,ITEM_QTY,INSTOCK_TIME,PRODUCT_DATE,INVALID_DATE,QC_STATUS FROM T_WMS_STOCK_INFO	");
		sb.append("					  UNION ALL");
		sb.append("					  SELECT ITEM_CODE_ID,ITEM_SN,DATA_AUTH,SUPPLIER_ID,'14' AS STATUS,ITEM_QTY, INSTOCK_TIME,PRODUCT_DATE,INVALID_DATE,QC_STATUS FROM T_WMS_STOCK_INFO_HISTORY " );
		sb.append("					 ) T"	);
		sb.append("					  LEFT JOIN T_CO_ITEM_SN_INFO T2 ON T.ITEM_SN = T2.ITEM_SN	AND T.DATA_AUTH = T2.DATA_AUTH ");
		sb.append("					  UNION ALL ");
		sb.append("					  SELECT null,A.ITEM_SN,A.DATA_AUTH,A.SUPPLIER_ID,NULL,A.ITEM_QTY, NULL,A.PRODUCE_DATE AS PRODUCT_DATE,NULL,NULL,A.ITEM_LOT,NULL ");
		sb.append("					  FROM T_WMS_MID_ITEM A  WHERE A.ITEM_SN NOT IN   ");
		sb.append("							(SELECT B.ITEM_SN  FROM T_WMS_STOCK_INFO B  WHERE B.DATA_AUTH = A.DATA_AUTH    UNION ALL   SELECT C.ITEM_SN FROM T_WMS_STOCK_INFO_HISTORY C WHERE C.DATA_AUTH = A.DATA_AUTH) ");
		sb.append(" 		) TL");
		sb.append("  LEFT JOIN T_CO_SUPPLIER TS ON TL.SUPPLIER_ID = TS.ID  AND TL.DATA_AUTH = TS.DATA_AUTH		");
		sb.append("	 LEFT JOIN SY_DICT_VAL SDV ON TL.STATUS = SDV.CODE  AND SDV.DICT_CODE = 'ITEM_SN_STATUS'	");
		sb.append("	 LEFT JOIN T_CO_ITEM TI  ON TL.ITEM_CODE_ID = TI.ID  AND TL.DATA_AUTH = TI.DATA_AUTH	");
		sb.append("	 LEFT JOIN SY_DICT_VAL SDVV  ON TL.QC_STATUS = SDVV.CODE  AND SDVV.DICT_CODE = 'QC_STATUS'	");
		sb.append("  WHERE TL.ITEM_SN = ? ");
		if (StrKit.isNotBlank(dataAuth)) {
			sb.append(" AND TL.DATA_AUTH = ? "); 
			 map =  daoSupport.queryForMapList(sb.toString(), new Object[] {itemSn,dataAuth});
			
		}
		else {
			 map =  daoSupport.queryForMapList(sb.toString(), new Object[] {itemSn});
			
		}
		
		
		
		return map;
	}

	/**  
	* @Description: 物料追溯--查询同一批次物料信息   
	* @param @param itemSn
	* @param @param itemLot
	* @param @param dataAuth
	* @param @return    参数  
	* @return Map    返回类型  
	* @author chs
	* @date 2022年10月26日 
	*/  
	public static  PagingResult<Map<String, Object>> getSameLotItemInfo(String itemCodeId, String itemLot, String dataAuth,Pager pager) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		String sql = " SELECT  T.ITEM_SN \"ITEM_SN\",T.STATUS \"STATUS\",SDV.VALUE AS \"STATUS_VALUE\" FROM T_WMS_STOCK_INFO T\r\n"
				+ " LEFT JOIN SY_DICT_VAL SDV ON T.STATUS = SDV.CODE AND SDV.DICT_CODE='ITEM_SN_STATUS' \r\n"
				+ " WHERE  T.ITEM_LOT=? AND T.ITEM_CODE_ID = ?  ";
		if (StrKit.isNotBlank(dataAuth)) {
			sql+="AND T.DATA_AUTH =?";
			pagingResult =  daoSupport.pageForMapList(sql, pager,new Object[]  {itemLot,itemCodeId,dataAuth} );
			
		}
		else {
			pagingResult =  daoSupport.pageForMapList(sql, pager,new Object[]  {itemLot,itemCodeId} );
		}
		
		
		
		return pagingResult;
	}

	/**  
	* @Description: 物料追溯--查询物料追溯履历  
	* @param @param itemSn
	* @param @return    参数  
	* @return Map    返回类型  
	* @author chs
	* @date 2022年10月26日 
	*/  
	public static PagingResult<Map<String, Object>> getItemSnLogInfo(String itemSn,String dataAuth,Pager page) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		String sql = " SELECT  T.ID \"ID\",T.OPERATE_TYPE \"OPERATE_TYPE\",T.DOC_NO \"DOC_NO\",T.DOC_TYPE \"DOC_TYPE\",T.ITEM_QTY \"ITEM_QTY\",TT.TYPE_NAME \"TYPE_NAME\",T.EMP_NAME \"EMP_NAME\",TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd HH24:MI:SS') AS \"CREATE_TIME\"   FROM T_CO_ITEM_SN_LOG T\r\n"
				+ " LEFT JOIN T_WMS_DOC_TYPE TT ON TT.TYPE_SN = T.DOC_TYPE AND TT.DATA_AUTH = T.DATA_AUTH "
				+ " WHERE T.ITEM_SN=? ";
		if (StrKit.isNotBlank(dataAuth)) {
			sql+="AND T.DATA_AUTH=?";
			pagingResult = daoSupport.pageForMapList(sql,page, new Object[] {itemSn,dataAuth});
		}
		else {
			pagingResult = daoSupport.pageForMapList(sql,page, new Object[] {itemSn});
		}
		
	
		return pagingResult;
	}

	/**  
	* @Description: 物料追溯--查询物料追溯产品信息
	* @param @param itemSn
	* @param @param dataAuth
	* @param @return    参数  
	* @return List<Map<String,Object>>    返回类型  
	* @author chs
	* @date 2022年10月26日 
	*/  
	public static PagingResult<Map<String, Object>> getProductInfo(String itemSn, String dataAuth,Pager page) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<Map<String, Object>> pagingResult=new PagingResult<Map<String,Object>>();
		String sql = "SELECT T.ID \"ID\",\r\n" +
				"       T.PRO_SN \"PRO_SN\",\r\n" +
				"       T.MO_NUMBER \"MO_NUMBER\",\r\n" +
				"       T3.PROJECT_NO \"PROJECT_NO\",\r\n" +
				
				"       T5.ITEM_NAME \"ITEM_NAME\",\r\n" +
				"       T5.ITEM_SPEC \"ITEM_SPEC\",\r\n" +
				"       T5.ITEM_CODE \"ITEM_CODE\"\r\n " +
				"  FROM T_WIP_ITEM_TRACE_INFO T\r\n" + 
				" INNER JOIN T_PM_MO_BASE T2 ON T2.MO_NUMBER = T.MO_NUMBER \r\n" + 
				"	AND T2.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"	INNER JOIN T_PM_PROJECT_BASE T3 ON T3.ID = T2.PROJECT_ID \r\n" + 
				"	AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"	INNER JOIN T_CO_BOM T4 ON T4.ID = T3.MODEL_CODE_ID \r\n" + 
				"	AND T4.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"	INNER JOIN T_CO_ITEM T5 ON T5.ID = T4.ITEM_CODE_ID \r\n" + 
				"	AND T4.DATA_AUTH = T.DATA_AUTH" + 
				" WHERE T.ITEM_SN = ?\r\n" ;
		if (StrKit.isNotBlank(dataAuth)) {
			sql+="AND T.DATA_AUTH=?";
			
			 pagingResult = daoSupport.pageForMapList(sql,page, new Object[] {itemSn,dataAuth});
		}
		else {
			 pagingResult = daoSupport.pageForMapList(sql,page, new Object[] {itemSn});
		}
		
		return pagingResult;
	}

	/**  
	* @Description: 物料追溯--查询物料追溯质量信息
	* @param @param itemSn
	* @param @param dataAuth
	* @param @return    参数  
	* @return List<Map<String,Object>>    返回类型  
	* @author chs
	* @date 2022年10月26日 
	*/  
	public static PagingResult<Map<String, Object>> getQualityInfo(String itemSn, String dataAuth,Pager page) {
		PagingResult<Map<String, Object>> pagingResult=new PagingResult<Map<String,Object>>();
		// TODO Auto-generated method stub
//		String sql = " SELECT T.DOC_NO,\r\n" + "       T2.VALUE TEST_STEP_NAME,\r\n"
//				+ "       T3.VALUE SAMPLE_TYPE_NAME,\r\n" + "       T4.VALUE STATUS_NAME,\r\n"
//				+ "       T5.VALUE TEST_RESULT_NAME,\r\n" + "       T6.CUSTOMER CUST_NAME,\r\n"
//				+ "       T7.SUPPLIER_NAME,\r\n" + "       T8.NAME || '(' || T8.LOGIN_NAME || ')' SEND_USER_NAME,\r\n"
//				+ "       TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS') SEND_END_TIME\r\n"
//				+ "  FROM T_QM_INSPECT_INFO T\r\n" + "  LEFT JOIN T_QM_INSPECT_PARENT_INFO T1\r\n"
//				+ "    ON T1.DOC_ID = T.ID \r\n" + "   AND T1.DATA_AUTH = T.DATA_AUTH\r\n"
//				+ "  LEFT JOIN SY_DICT_VAL T2\r\n" + "    ON T2.CODE = T.TEST_STEP\r\n"
//				+ "   AND T2.DICT_CODE = 'TEST_STEP'\r\n" + "  LEFT JOIN SY_DICT_VAL T3\r\n"
//				+ "    ON T3.CODE = T.SAMPLE_TYPE\r\n" + "   AND T3.DICT_CODE = 'SAMPLE_TYPE'\r\n"
//				+ "  LEFT JOIN SY_DICT_VAL T4\r\n" + "    ON T4.CODE = T.STATUS\r\n"
//				+ "   AND T4.DICT_CODE = 'LIST_FLAG'\r\n" + "  LEFT JOIN SY_DICT_VAL T5\r\n"
//				+ "    ON T5.CODE = T.TEST_RESULT\r\n" + "   AND T5.DICT_CODE = 'TEST_RESULT'\r\n"
//				+ "  LEFT JOIN T_CO_CUSTOMER T6\r\n" + "    ON T.CUST_ID = T6.ID\r\n"
//				+ "   AND T6.DATA_AUTH = T.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_SUPPLIER T7\r\n"
//				+ "    ON T.SUPPLIER_ID = T7.ID\r\n" + "   AND T7.DATA_AUTH = T.DATA_AUTH\r\n"
//				+ "  LEFT JOIN SY_USER T8\r\n" + "    ON T8.ID = T.SEND_USER\r\n" 
//				+ " WHERE T1.ITEM_SN = ?\r\n"
//				+ "   AND T1.DATA_AUTH = ?\r\n";
		StringBuffer sb = new StringBuffer();
		sb.append("	SELECT  T.DOC_NO \"DOC_NO\", T2.VALUE \"TEST_STEP_NAME\",T3.VALUE \"SAMPLE_TYPE_NAME\",T4.VALUE \"STATUS_NAME\",	");
		sb.append("			T5.VALUE \"TEST_RESULT_NAME\",T6.CUSTOMER \"CUST_NAME\",T7.SUPPLIER_NAME \"SUPPLIER_NAME\",T8.NAME || '(' || T8.LOGIN_NAME || ')' \"SEND_USER_NAME\",	");
		sb.append("			 TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS') \"SEND_END_TIME\" ");
		sb.append("	FROM T_QM_INSPECT_INFO T	");
		sb.append("	LEFT JOIN T_QM_INSPECT_PARENT_INFO T1 ON T1.DOC_ID = T.ID  	");
		sb.append("	LEFT JOIN SY_DICT_VAL T2 ON T2.CODE = T.TEST_STEP AND T2.DICT_CODE = 'TEST_STEP'		");
		sb.append("	LEFT JOIN SY_DICT_VAL T3 ON T3.CODE = T.SAMPLE_TYPE AND T3.DICT_CODE = 'SAMPLE_TYPE'	");
		sb.append("	LEFT JOIN SY_DICT_VAL T4 ON T4.CODE = T.STATUS AND T4.DICT_CODE = 'LIST_FLAG'	");
		sb.append("	LEFT JOIN SY_DICT_VAL T5 ON T5.CODE = T.TEST_RESULT AND T5.DICT_CODE = 'TEST_RESULT'	");
		sb.append("	LEFT JOIN T_CO_CUSTOMER T6 ON T.CUST_ID = T6.ID  	");
		sb.append("	LEFT JOIN T_CO_SUPPLIER T7 ON T.SUPPLIER_ID = T7.ID  AND T7.DATA_AUTH = T.DATA_AUTH	");
		sb.append("	LEFT JOIN SY_USER T8 ON T8.ID = T.SEND_USER	");
		sb.append("	WHERE T1.ITEM_SN = ? 	");
		if (StrKit.isNotBlank(dataAuth)) {
			sb.append("  AND T1.DATA_AUTH = ?");
			pagingResult = ServiceFacade.getDaoSupport().pageForMapList(sb.toString(),page, new Object[] {itemSn,dataAuth});
		}
		else {
			pagingResult = ServiceFacade.getDaoSupport().pageForMapList(sb.toString(),page, new Object[] {itemSn});
			
		}
		
		
		return pagingResult;
	}

}
