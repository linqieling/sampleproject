package moredev.datacenter.kbcode.workshopcode.dao.impl;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import moredev.datacenter.kbcode.workshopcode.dao.WorkShopKbDao;
import moredev.datacenter.kbcode.workshopcode.model.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WorkShopKbDaoImpl implements WorkShopKbDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<KbWorkShopBasicInfo> getKbWorkShopBasicInfo() {
		// TODO Auto-generated method stub
		
		return daoSupport.findAll(KbWorkShopBasicInfo.class);
	}

	@Override
	public void deleteKbWorkShopBasicInfo(List<KbWorkShopBasicInfo> kbLineDocBasicInfoList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbLineDocBasicInfoList);
	}

	@Override
	public List<KbWorkShopMoNumberInfo> getKbWorkShopMoNumberInfo() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopMoNumberInfo.class);
	}
	
	@Override
	public List<KbWorkShopMoNumberInfo> getKbWorkShopMoNumberInfoByAreaIdAndDataAuth(String workShopId,
			String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT   A.MO_NUMBER,AREA_NAME,COALESCE(PRODUCE_COUNT_QTY,0)PRODUCE_COUNT_QTY,COALESCE(PRODUCT_QTY,0)PRODUCT_QTY,STATUS_NAME,MODEL_CODE,ITEM_SPEC,AREA_SN\r\n" + 
					"         FROM (SELECT T.MO_NUMBER,T2.AREA_NAME,\r\n" + 
					"                      C.PLAN_QTY AS PRODUCE_COUNT_QTY,\r\n" + 
					"                      C.OUTPUT_QTY AS PRODUCT_QTY,\r\n" + 
					"                      H.VALUE AS STATUS_NAME,\r\n" + 
					"                      I.ITEM_CODE MODEL_CODE,\r\n" + 
					"                      I.ITEM_SPEC,T2.AREA_SN\r\n" + 
					"               FROM T_PM_MO_BASE T\r\n" + 
					"               LEFT JOIN T_CO_AREA T2\r\n" + 
					"                 ON T.AREA_ID = T2.ID\r\n" + 
					"               LEFT JOIN T_PM_PROJECT_BASE A\r\n" + 
					"                 ON T.PROJECT_ID = A.ID\r\n" + 
					"               LEFT JOIN T_CO_CUSTOMER B\r\n" + 
					"                 ON A.CUST_ID = B.ID\r\n" + 
					"                AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
					"               LEFT JOIN T_PM_MO_BASE C\r\n" + 
					"                 ON T.MO_NUMBER = C.MO_NUMBER\r\n" + 
					"                AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
					"               LEFT JOIN SY_DICT_VAL H ON T.STATUS = H.CODE \r\n" + 
					"                  AND H.DICT_CODE = 'MO_STATUS'\r\n" + 
					"              LEFT JOIN T_CO_BOM G\r\n" + 
					"                 ON T.MODEL_CODE_ID = G.ID\r\n" + 
					"                AND T.DATA_AUTH = G.DATA_AUTH\r\n" + 
					"              LEFT JOIN T_CO_ITEM I \r\n" + 
					"                 ON G.ITEM_CODE_ID =I.ID\r\n" + 
					"              WHERE  T.DATA_AUTH = ?\r\n" + 
					"               AND  T2.PARENT_ID =? \r\n" + 
					"          AND (T.STATUS = '2' OR (CASE WHEN T.STATUS = '1' then  TO_CHAR(C.PLAN_START_TIME, 'yyyy-MM-dd') \r\n" + 
					"                 WHEN (T.STATUS ='3' OR T.STATUS = '4') THEN TO_CHAR(C.CLOSE_TIME, 'yyyy-MM-dd') END = TO_CHAR(sysdate, 'yyyy-MM-dd')))\r\n" + 
					"            ) A";
		} else {
			sql = "SELECT    A.MO_NUMBER,AREA_NAME,COALESCE(PRODUCE_COUNT_QTY,0)PRODUCE_COUNT_QTY,COALESCE(PRODUCT_QTY,0)PRODUCT_QTY,STATUS_NAME,MODEL_CODE,ITEM_SPEC,AREA_SN\r\n" + 
					"				 FROM (SELECT T.MO_NUMBER,T2.AREA_NAME,\r\n" + 
					"											C.PLAN_QTY AS PRODUCE_COUNT_QTY,\r\n" + 
					"											C.OUTPUT_QTY AS PRODUCT_QTY,\r\n" + 
					"											H.VALUE AS STATUS_NAME,\r\n" + 
					"											I.ITEM_CODE MODEL_CODE,\r\n" + 
					"											I.ITEM_SPEC,T2.AREA_SN\r\n" + 
					"							 FROM T_PM_MO_BASE T\r\n" + 
					"							 LEFT JOIN T_CO_AREA T2\r\n" + 
					"								 ON T.AREA_ID = T2.ID\r\n" + 
					"							 LEFT JOIN T_PM_PROJECT_BASE A\r\n" + 
					"								 ON T.PROJECT_ID = A.ID\r\n" + 
					"							 LEFT JOIN T_CO_CUSTOMER B\r\n" + 
					"								 ON A.CUST_ID = B.ID\r\n" + 
					"								AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
					"							 LEFT JOIN T_PM_MO_BASE C\r\n" + 
					"								 ON T.MO_NUMBER = C.MO_NUMBER\r\n" + 
					"								AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
					"							 LEFT JOIN SY_DICT_VAL H ON T.STATUS = H.CODE \r\n" + 
					"							    AND H.DICT_CODE = 'MO_STATUS'\r\n" + 
					"							LEFT JOIN T_CO_BOM G\r\n" + 
					"								 ON T.MODEL_CODE_ID = G.ID\r\n" + 
					"								AND T.DATA_AUTH = G.DATA_AUTH\r\n" + 
					"							LEFT JOIN T_CO_ITEM I \r\n" + 
					"							   ON G.ITEM_CODE_ID =I.ID\r\n" + 
					"							WHERE  T.DATA_AUTH = ?\r\n" + 
					"							 AND  T2.PARENT_ID =?\r\n" + 
					"					AND (T.STATUS = '2' OR (CASE WHEN T.STATUS = '1' then  TO_CHAR(C.PLAN_START_TIME, 'yyyy-MM-dd') \r\n" + 
					"								 WHEN (T.STATUS ='3' OR T.STATUS = '4')THEN TO_CHAR(C.CLOSE_TIME, 'yyyy-MM-dd') END = TO_CHAR(NOW(), 'yyyy-MM-dd')))\r\n" + 
					"						) A";
		}
		List<KbWorkShopMoNumberInfo> list = daoSupport.queryForBeanList(sql, new Object[] {kbDataAuth,workShopId},KbWorkShopMoNumberInfo.class);
		return list;
	}

	@Override
	public void addKbWorkShopMoNumberInfo(List<KbWorkShopMoNumberInfo> kbWorkShopMoNumberInfos) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopMoNumberInfos);
	}
	@Override
	public void addKbWorkShopBasicInfo(KbWorkShopBasicInfo kbWorkShopBasicInfo) {
		// TODO Auto-generated method stub
		daoSupport.insert(kbWorkShopBasicInfo);
	}
	
	@Override
	public List<Map<String, Object>> getPpmValueByWorkShopIdAndDataAuth(String workShopId, String kbDataAuth,String dateStr) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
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
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql,dateStr,dateStr,workShopId,kbDataAuth);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	@Override
	public void deleteKbWorkShopMoNumberInfo(List<KbWorkShopMoNumberInfo> kbWorkShopMoNumberInfos) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopMoNumberInfos);
	}

	@Override
	public List<KbWorkShopWarnInfo> getKbWorkShopWarnInfo() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopWarnInfo.class);
	}

	@Override
	public void deleteKbWorkShopWarnInfo(List<KbWorkShopWarnInfo> kbWorkShopWarnInfoList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopWarnInfoList);
	}

	@Override
	public List<KbWorkShopWarnInfo> getKbWorkShopWarnInfoByAreaIdAndDataAuth(String workShopId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT ROWNUM SEQ_NUM, WARN_TIME, WARN_TYPE, WARN_CONTENT, WORK_SHOP_ID\r\n" + 
					"  FROM (SELECT TO_CHAR(T.ALARM_TIME, 'mm/dd hh24:mi:ss') WARN_TIME,\r\n" + 
					"               B.VALUE WARN_TYPE,\r\n" + 
					"               T.CONTENT WARN_CONTENT,\r\n" + 
					"               A.PARENT_ID WORK_SHOP_ID\r\n" + 
					"          FROM T_QC_WARNING_LOG T\r\n" + 
					"          LEFT JOIN T_CO_AREA A\r\n" + 
					"            ON T.AREA_ID = A.ID\r\n" + 
					"          LEFT JOIN SY_DICT_VAL B\r\n" + 
					"            ON T.ALARM_TYPE = B.CODE\r\n" + 
					"           AND B.DICT_CODE = 'ALARM_TYPE'\r\n" + 
					"         WHERE T.STATUS = 'N'\r\n" + 
					"           AND A.PARENT_ID = ?\r\n" + 
					"           AND T.DATA_AUTH = ?) AA\r\n" + 
					"" ;
		} else {
			sql = "SELECT row_number() OVER (ORDER BY WARN_TIME DESC) SEQ_NUM, WARN_TIME, WARN_TYPE, WARN_CONTENT, WORK_SHOP_ID\r\n" + 
					"  FROM (SELECT TO_CHAR(T.ALARM_TIME, 'mm/dd hh24:mi:ss') WARN_TIME,\r\n" + 
					"               B.VALUE WARN_TYPE,\r\n" + 
					"               T.CONTENT WARN_CONTENT,\r\n" + 
					"               A.PARENT_ID WORK_SHOP_ID\r\n" + 
					"          FROM T_QC_WARNING_LOG T\r\n" + 
					"          LEFT JOIN T_CO_AREA A\r\n" + 
					"            ON T.AREA_ID = A.ID\r\n" + 
					"          LEFT JOIN SY_DICT_VAL B\r\n" + 
					"            ON T.ALARM_TYPE = B.CODE\r\n" + 
					"           AND B.DICT_CODE = 'ALARM_TYPE'\r\n" + 
					"         WHERE T.STATUS = 'N'\r\n" + 
					"           AND A.PARENT_ID = ?\r\n" + 
					"           AND T.DATA_AUTH = ?) AA";
		}
		List<KbWorkShopWarnInfo> list = daoSupport.queryForBeanList(sql, new Object[] {workShopId,kbDataAuth },KbWorkShopWarnInfo.class);
		return list;
	}

	@Override
	public void addKbWorkShopWarnInfo(List<KbWorkShopWarnInfo> kbWorkShopWarnInfos) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopWarnInfos);
	}

	@Override
	public List<KbWorkShopProductNum> getKbWorkShopProductNum() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopProductNum.class);
	}

	@Override
	public void deleteKbWorkShopProductNum(List<KbWorkShopProductNum> kbWorkShopProductNumList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopProductNumList);
	}

	@Override
	public List<KbWorkShopProductNum> getKbWorkShopProductNumByAreaIdAndDataAuth(String workShopId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";	
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql ="select T.MODEL_CODE AS DATA_NAME, SUM(T.PRO_QTY)AS DATA_VALUE   \r\n" + 
					"  FROM T_WIP_TRACKING T \r\n" + 
					"  LEFT JOIN T_CO_AREA T1\r\n" + 
					"    ON T.WORK_STATIONID =T1.ID \r\n" + 
					"  LEFT JOIN T_CO_AREA T2 \r\n" + 
					"    ON T1.PARENT_ID =T2.ID\r\n" + 
					"  WHERE T2.PARENT_ID=? \r\n" + 
					"    AND T.DATA_AUTH =?\r\n" + 
					"    AND ROUTE_END='Y'\r\n" + 
					"    AND T.IN_TIME >= trunc(sysdate)\r\n" + 
					"    AND T.IN_TIME < trunc(sysdate)+1\r\n" + 
					"  GROUP BY  T.MODEL_CODE\r\n" + 
					"  ORDER BY SUM(T.PRO_QTY) DESC ";
			
		}else {
			sql ="select T.MODEL_CODE AS DATA_NAME, SUM(T.PRO_QTY)AS DATA_VALUE \r\n" + 
					"	FROM T_WIP_TRACKING T \r\n" + 
					"	LEFT JOIN T_CO_AREA T1\r\n" + 
					"	  ON T.WORK_STATIONID =T1.ID \r\n" + 
					"	LEFT JOIN T_CO_AREA T2 \r\n" + 
					"	  ON T1.PARENT_ID =T2.ID\r\n" + 
					"	WHERE T2.PARENT_ID=?\r\n" + 
					"	  AND T.DATA_AUTH =? \r\n" + 
					"	  AND ROUTE_END='Y'\r\n" + 
					"		AND T.IN_TIME >= NOW()::DATE\r\n" + 
					"		AND T.IN_TIME < NOW()::DATE  + INTERVAL '1 DAY'\r\n" + 
					"	GROUP BY  T.MODEL_CODE\r\n" + 
					"	ORDER BY SUM(T.PRO_QTY) DESC ";
		}
		List<KbWorkShopProductNum> list = daoSupport.queryForBeanList(sql, new Object[] { workShopId, kbDataAuth },KbWorkShopProductNum.class);
		return list;
	}

	@Override
	public void addKbWorkShopProductNum(List<KbWorkShopProductNum> kbWorkShopProductNums) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopProductNums);
	}

	@Override
	public List<KbWorkShopTopFiveBad> getKbWorkShopTopFiveBad() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopTopFiveBad.class);
	}

	@Override
	public void deleteKbWorkShopTopFiveBad(List<KbWorkShopTopFiveBad> kbWorkShopTopFiveBadList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopTopFiveBadList);
	}

	@Override
	public List<KbWorkShopTopFiveBad> getKbWorkShopTopFiveBadByAreaIdAndDataAuth(String workShopId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT B.ERROR_NAME DATA_NAME, B.BAD_NUM DATA_VALUE\r\n" + 
					"  FROM (SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM, A.ERROR_NAME\r\n" + 
					"          FROM T_WIP_ERROR T\r\n" + 
					"          LEFT JOIN T_CO_ERROR_CODE A\r\n" + 
					"            ON T.ERROR_CODE = A.ERROR_CODE\r\n" + 
					"           AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_AREA T1\r\n" + 
					"            ON T.WORK_STATIONID = T1.ID\r\n" + 
					"          LEFT JOIN T_CO_AREA T2\r\n" + 
					"            ON T1.PARENT_ID =T2.ID\r\n" + 
					"         WHERE T.CREATE_TIME >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T2.PARENT_ID = ?\r\n" + 
					"           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) " + 
					"         GROUP BY A.ERROR_NAME\r\n" + 
					"         ORDER BY BAD_NUM DESC) B\r\n" + 
					" WHERE ROWNUM <= 5\r\n" ;
		} else {
			sql = " SELECT B.ERROR_NAME DATA_NAME, B.BAD_NUM DATA_VALUE\r\n" + 
					"  FROM (SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM, A.ERROR_NAME\r\n" + 
					"          FROM T_WIP_ERROR T\r\n" + 
					"          LEFT JOIN T_CO_ERROR_CODE A\r\n" + 
					"            ON T.ERROR_CODE = A.ERROR_CODE\r\n" + 
					"           AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_AREA T1\r\n" + 
					"            ON T.WORK_STATIONID = T1.ID\r\n" + 
					"          LEFT JOIN T_CO_AREA T2\r\n" + 
					"            ON T1.PARENT_ID =T2.ID\r\n" + 
					"         WHERE T.CREATE_TIME >= now()::date\r\n" + 
					"           AND T.CREATE_TIME <  now()::date + INTERVAL '1 day'\r\n" + 
					"           AND T.DATA_AUTH =?\r\n" + 
					"           AND T2.PARENT_ID =?\r\n" + 
					"           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) " + 					
					"         GROUP BY A.ERROR_NAME\r\n" + 
					"         ORDER BY BAD_NUM DESC) B\r\n" + 
					" LIMIT 5";
		}
		List<KbWorkShopTopFiveBad> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, workShopId },KbWorkShopTopFiveBad.class);
		return list;
	}

	@Override
	public void addKbWorkShopTopFiveBad(List<KbWorkShopTopFiveBad> kbWorkShopTopFiveBads) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopTopFiveBads);
	}

	@Override
	public List<KbWorkShopTimeProduct> getKbWorkShopTimeProduct() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopTimeProduct.class);
	}

	@Override
	public void deleteKbWorkShopTimeProduct(List<KbWorkShopTimeProduct> kbWorkShopTimeProductList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopTimeProductList);
	}

	@Override
	public List<KbWorkShopTimeProduct> getKbWorkShopTimeProductByAreaIdAndDataAuth(String workShopId,
			String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		List<KbWorkShopTimeProduct> list = new ArrayList<>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT B.DATA_NAME,COALESCE(A2.data_value,B.DATA_VALUE) AS  DATA_VALUE FROM (\r\n" +
					"SELECT CONCAT(TO_CHAR(IN_TIME, 'FMHH24'),'点') DATA_NAME, SUM(PRO_QTY) DATA_VALUE\r\n" + 
					"  FROM (SELECT T.IN_TIME, T.PRO_QTY\r\n" + 
					"          FROM T_WIP_DETAIL T\r\n" + 
					"          LEFT JOIN T_CO_AREA T1\r\n" + 
					"            ON T.WORK_STATIONID = T1.ID\r\n" + 
					"          LEFT JOIN T_CO_AREA T2\r\n" + 
					"            ON T1.PARENT_ID=T2.ID\r\n" + 
					"         WHERE T2.PARENT_ID = ?\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T.IN_TIME >= TRUNC(SYSDATE)\r\n" + 
					"           AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"           AND T.ROUTE_END = 'Y' AND T.SC_END = 'N'\r\n" + 
					"        UNION \r\n" + 
					"        SELECT IN_TIME, PRO_QTY\r\n" + 
					"          FROM (SELECT T.IN_TIME,\r\n" + 
					"                       T.PRO_QTY,\r\n" + 
					"                       ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n" + 
					"                  FROM T_WIP_DETAIL T\r\n" + 
					"                  LEFT JOIN T_CO_AREA T1\r\n" + 
					"                    ON T.WORK_STATIONID = T1.ID\r\n" + 
					"                  LEFT JOIN T_CO_AREA T2\r\n" + 
					"                    ON T1.PARENT_ID=T2.ID\r\n" + 
					"                 WHERE T2.PARENT_ID =?\r\n" + 
					"                   AND T.DATA_AUTH =?\r\n" + 
					"                   AND T.IN_TIME >= TRUNC(SYSDATE)\r\n" + 
					"                   AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"                   AND T.SC_END = 'Y')\r\n" + 
					"         WHERE RN = '1') A\r\n" + 
					" GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A2\r\n"+
					" RIGHT JOIN  (SELECT  \r\n" + 
					"                        CONCAT(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)/24,'FMHH24'),'点') AS DATA_NAME, \r\n" + 
					"                        CAST(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)/24,'FMHH24') AS INT) AS H, \r\n" + 
					"                         0 AS DATA_VALUE  \r\n" + 
					"                         FROM DUAL CONNECT BY LEVEL <= COALESCE((SELECT CAST(TO_CHAR(G.WORK_END,'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C   \r\n" + 
					"                         LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE  \r\n" + 
					"                        LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID  \r\n" + 
					"                        LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS    \r\n" + 
					"                        WHERE AREA_ID =? AND ROWNUM =1 ),19) ORDER BY H) B   \r\n" + 
					"                       ON A2.DATA_NAME = B.DATA_NAME where B.H >=  COALESCE((SELECT CAST(TO_CHAR(G.WORK_BEGIN,'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C   \r\n" + 
					"                        LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE  \r\n" + 
					"                       LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID  \r\n" + 
					"                       LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS  \r\n" + 
					"                        WHERE AREA_ID =? AND ROWNUM =1 ),8) ORDER BY B.H";
			list = daoSupport.queryForBeanList(sql, new Object[] { workShopId,kbDataAuth,workShopId,kbDataAuth,workShopId,workShopId },KbWorkShopTimeProduct.class);
		} else {
			sql = "SELECT B.DATA_NAME,COALESCE(A2.data_value,B.DATA_VALUE) AS  DATA_VALUE FROM ( \r\n "+
					"SELECT CONCAT(TO_CHAR(IN_TIME, 'FMHH24'),'点') DATA_NAME, SUM(PRO_QTY) DATA_VALUE\r\n" + 
					"  FROM (SELECT T.IN_TIME, T.PRO_QTY\r\n" + 
					"          FROM T_WIP_DETAIL T\r\n" + 
					"          LEFT JOIN T_CO_AREA T1\r\n" + 
					"            ON T.WORK_STATIONID = T1.ID\r\n" + 
					"          LEFT JOIN T_CO_AREA T2\r\n" + 
					"            ON T1.PARENT_ID=T2.ID\r\n" + 
					"         WHERE T2.PARENT_ID = ?\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T.IN_TIME >= NOW()::DATE\r\n" + 
					"           AND T.IN_TIME < NOW()::DATE  + INTERVAL '1 DAY'\r\n" + 
					"           AND T.ROUTE_END = 'Y' AND T.SC_END = 'N' \r\n" + 
					"        UNION \r\n" + 
					"        SELECT IN_TIME, PRO_QTY\r\n" + 
					"          FROM (SELECT T.IN_TIME,\r\n" + 
					"                       T.PRO_QTY,\r\n" + 
					"                       ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n" + 
					"                  FROM T_WIP_DETAIL T\r\n" + 
					"                  LEFT JOIN T_CO_AREA T1\r\n" + 
					"                    ON T.WORK_STATIONID = T1.ID\r\n" + 
					"                  LEFT JOIN T_CO_AREA T2\r\n" + 
					"                    ON T1.PARENT_ID=T2.ID\r\n" + 
					"                 WHERE T2.PARENT_ID = ?\r\n" + 
					"                   AND T.DATA_AUTH = ?\r\n" + 
					"                   AND T.IN_TIME >= NOW()::DATE \r\n" + 
					"                   AND T.IN_TIME < NOW()::DATE  + INTERVAL '1 DAY'\r\n" + 
					"                   AND T.SC_END = 'Y') A\r\n" + 
					"         WHERE RN = '1') A\r\n" + 
					" GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A2 \r\n"+
					" RIGHT JOIN  (SELECT CONCAT(TO_CHAR(HOUR,'FMHH24'),'点') AS DATA_NAME,CAST(TO_CHAR(HOUR,'FMHH24') AS INT) H, 0 AS DATA_VALUE \r\n" + 
					"                                           FROM GENERATE_SERIES( '2024-01-01 00:00'::TIMESTAMP,'2024-01-01 23:00','1 hour') HOUR ) B \r\n" + 
					"                                       ON A2.DATA_NAME = B.DATA_NAME where B.H IN (\r\n" + 
					"                    SELECT GENERATE_SERIES(CAST(TO_CHAR(G.WORK_BEGIN,'FMHH24') AS INT),\r\n" + 
					"                     CAST(TO_CHAR(G.WORK_END,'FMHH24') AS INT)) FROM T_CO_KANBAN_CONFIG C  \r\n" + 
					"                                       LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n" + 
					"                                       LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n" + 
					"                                       LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN= G.AREA_SN AND D.work_class = G.WORK_CLASS \r\n" + 
					"                                       WHERE AREA_ID =? )  ";
			list = daoSupport.queryForBeanList(sql, new Object[] { workShopId,kbDataAuth,workShopId,kbDataAuth,workShopId },KbWorkShopTimeProduct.class);
		}
		return list;
	}

	@Override
	public void addKbWorkShopTimeProduct(List<KbWorkShopTimeProduct> kbWorkShopTimeProducts) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopTimeProducts);
	}

	@Override
	public List<KbWorkShopQualityTrend> getKbWorkShopQualityTrend() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopQualityTrend.class);
	}

	@Override
	public void deleteKbWorkShopQualityTrend(List<KbWorkShopQualityTrend> kbWorkShopQualityTrendList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopQualityTrendList);
	}

	@Override
	public List<KbWorkShopQualityTrend> getKbWorkShopQualityTrendByAreaIdAndDataAuth(String workShopId,
			String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT A2.AREA_SN AS DATA_NAME, \r\n" + 
					"                           COALESCE(CASE WHEN A2.SJ_TIME = 0 THEN 0 ELSE ROUND(a1.NEED_TIME / A2.SJ_TIME, 4) * 100 END, 0) AS DATA_VALUE \r\n" + 
					"                    FROM \r\n" + 
					"                    ( \r\n" + 
					"                        SELECT SUM(T.PRO_QTY * A.STANDARD_TIME) AS NEED_TIME,T3.AREA_SN\r\n" + 
					"                        FROM T_WIP_DETAIL t \r\n" + 
					"                        LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER AND T.DATA_AUTH = T1.DATA_AUTH \r\n" + 
					"                        LEFT JOIN T_CO_AREA t3 ON T1.AREA_ID = T3.ID \r\n" + 
					"                        left join T_CO_STANDARD_TIME A on A.MODEL_CODE_ID = T1.MODEL_CODE_ID \r\n" + 
					"                        AND A.DATA_AUTH = T.DATA_AUTH AND A.PRODUCT_SIDE = T1.PRODUCT_SIDE \r\n" + 
					"                        WHERE 1=1 \r\n" + 
					"                        AND T.IN_TIME >= trunc(SYSDATE) AND T.IN_TIME < trunc(SYSDATE) + 1 \r\n" + 
					"						 AND (T.SC_END = 'Y' OR (T.ROUTE_END = 'Y' AND T.SC_END = 'N'))	\r\n"+	
					"                        AND T.DATA_AUTH = ? \r\n" + 
					"                        AND T3.PARENT_ID = ? \r\n" + 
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
					"                                      WHERE C.DATA_AUTH = ?\r\n" + 
					"                                       		AND  C.AREA_ID = ?	\r\n" + 
					"                                       ORDER BY E2.AREA_SN,D.WORK_CLASS) A GROUP BY  AREA_SN \r\n" + 
					"                    )  \r\n" + 
					"                    A2 ON A1.AREA_SN = A2.AREA_SN    " ;
		} else {
			sql = " SELECT A2.AREA_SN AS DATA_NAME, \r\n" + 
					"                           COALESCE(CASE WHEN A2.SJ_TIME = 0 THEN 0 ELSE ROUND(a1.NEED_TIME / A2.SJ_TIME, 4) * 100 END, 0) AS DATA_VALUE \r\n" + 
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
					"                        AND T3.PARENT_ID = ? \r\n" + 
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
					"                                       WHERE C.DATA_AUTH = ? AND C.AREA_ID = ? ORDER BY E2.AREA_SN,D.WORK_CLASS) A GROUP BY  AREA_SN \r\n" + 
					"                    )  \r\n" + 
					"                    A2 ON A1.AREA_SN = A2.AREA_SN    ";
		}
		List<KbWorkShopQualityTrend> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, workShopId,kbDataAuth, workShopId },KbWorkShopQualityTrend.class);
		return list;
	}

	@Override
	public void addKbWorkShopQualityTrend(List<KbWorkShopQualityTrend> kbWorkShopQualityTrends) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopQualityTrends);
	}

	@Override
	public List<KbWorkShopProductCompare> getKbWorkShopProductCompare() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopProductCompare.class);
	}

	@Override
	public void deleteKbWorkShopProductCompare(List<KbWorkShopProductCompare> kbWorkShopProductCompareList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopProductCompareList);
	}

	@Override
	public List<KbWorkShopProductCompare> getKbWorkShopProductCompareByAreaIdAndDataAuth(String workShopId,
			String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql="SELECT\r\n" + 
					" SUM_CHECK AS DATA_NAME,\r\n" + 
					" SUM(CASE\r\n" + 
					"         WHEN GROUP_CODE = (SELECT T3.GROUP_CODE\r\n" + 
					"                              FROM T_CO_TECHNICS T1\r\n" + 
					"                              LEFT JOIN T_CO_TECHNICS_ROUTE T2\r\n" + 
					"                                ON T2.TECH_ID = T1.ID\r\n" + 
					"                              LEFT JOIN T_CO_GROUP T3\r\n" + 
					"                                ON T2.END_GROUP_ID = T3.ID\r\n" + 
					"                             WHERE T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN\r\n" + 
					"          COALESCE(PRO_QTY, 0)\r\n" + 
					"         ELSE\r\n" + 
					"          0\r\n" + 
					"     END) AS DATA_VALUE\r\n" + 
					"  FROM (SELECT MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n" + 
					"               SUM_CHECK,\r\n" + 
					"               AREA_SN,\r\n" + 
					"               MO_NUMBER,\r\n" + 
					"               PRO_SN,\r\n" + 
					"               MAX(PRO_QTY) AS PRO_QTY,\r\n" + 
					"               GROUP_CODE,\r\n" + 
					"               MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + 
					"          FROM (SELECT A.BEGIN_TIME,\r\n" + 
					"                       A.SUM_CHECK,\r\n" + 
					"                       A.AREA_SN,\r\n" + 
					"                       A.MO_NUMBER,\r\n" + 
					"                       A.PRO_SN,\r\n" + 
					"                       B.PRO_QTY,\r\n" + 
					"                       B.GROUP_CODE,\r\n" + 
					"                       B.ERROR_FLAG\r\n" + 
					"                  FROM (SELECT T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					"                               MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
					"                               T3.AREA_SN,\r\n" + 
					"                               T1.MO_NUMBER,\r\n" + 
					"                               T1.PRO_SN,\r\n" + 
					"                               T1.ID\r\n" + 
					"                          FROM T_WIP_DETAIL T1\r\n" + 
					"                          LEFT JOIN T_PM_MO_BASE T2\r\n" + 
					"                            ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					"                          LEFT JOIN T_CO_AREA T3\r\n" + 
					"                            ON T2.AREA_ID = T3.ID\r\n" + 
					"                          LEFT JOIN T_CO_BOM T5\r\n" + 
					"                            ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
					"                          LEFT JOIN T_CO_ITEM T4\r\n" + 
					"                            ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
					"                         WHERE 1 = 1\r\n" + 
					"                           AND T1.DATA_AUTH =? \r\n" + 
					"                           AND T3.PARENT_ID= ? \r\n" + 
					"                           AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =\r\n" + 
					"                               TO_CHAR(SYSDATE, 'yyyy-MM-dd')\r\n" + 
					"                         GROUP BY T3.AREA_SN, T1.MO_NUMBER, T1.PRO_SN, T1.ID, T1.IN_TIME) A\r\n" + 
					"                  LEFT JOIN (SELECT T.ID,\r\n" + 
					"                                   T.PRO_SN,\r\n" + 
					"                                   T.PRO_QTY,\r\n" + 
					"                                   T.GROUP_CODE,\r\n" + 
					"                                   T.MO_NUMBER,\r\n" + 
					"                                   T.ERROR_FLAG,\r\n" + 
					"                                   T10.PROJECT_NO,\r\n" + 
					"                                   T.IN_TIME\r\n" + 
					"                              FROM T_WIP_DETAIL T\r\n" + 
					"                              LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
					"                                ON T10.ID = T.PROJECT_ID) B\r\n" + 
					"                    ON B.ID = A.ID)\r\n" + 
					"         GROUP BY AREA_SN, MO_NUMBER, GROUP_CODE, PRO_SN, SUM_CHECK) WIP\r\n" + 
					" WHERE GROUP_CODE IS NOT NULL\r\n" + 
					" GROUP BY SUM_CHECK, AREA_SN\r\n" + 
					"";
		} else {
			sql = "SELECT\r\n" + 
					"		 SUM_CHECK AS DATA_NAME,\r\n" + 
					"		 SUM(CASE\r\n" + 
					"						 WHEN GROUP_CODE = (SELECT T3.GROUP_CODE\r\n" + 
					"																	FROM T_CO_TECHNICS T1\r\n" + 
					"																	LEFT JOIN T_CO_TECHNICS_ROUTE T2\r\n" + 
					"																		ON T2.TECH_ID = T1.ID\r\n" + 
					"																	LEFT JOIN T_CO_GROUP T3\r\n" + 
					"																		ON T2.END_GROUP_ID = T3.ID\r\n" + 
					"																 WHERE T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN\r\n" + 
					"							COALESCE(PRO_QTY, 0)\r\n" + 
					"						 ELSE\r\n" + 
					"							0\r\n" + 
					"				 END) AS DATA_VALUE\r\n" + 
					"			FROM (SELECT MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n" + 
					"									 SUM_CHECK,\r\n" + 
					"									 AREA_SN,\r\n" + 
					"									 MO_NUMBER,\r\n" + 
					"									 PRO_SN,\r\n" + 
					"									 MAX(PRO_QTY) AS PRO_QTY,\r\n" + 
					"									 GROUP_CODE,\r\n" + 
					"									 MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + 
					"							FROM (SELECT A.BEGIN_TIME,\r\n" + 
					"													 A.SUM_CHECK,\r\n" + 
					"													 A.AREA_SN,\r\n" + 
					"													 A.MO_NUMBER,\r\n" + 
					"													 A.PRO_SN,\r\n" + 
					"													 B.PRO_QTY,\r\n" + 
					"													 B.GROUP_CODE,\r\n" + 
					"													 B.ERROR_FLAG\r\n" + 
					"											FROM (SELECT T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					"																	 MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
					"																	 T3.AREA_SN,\r\n" + 
					"																	 T1.MO_NUMBER,\r\n" + 
					"																	 T1.PRO_SN,\r\n" + 
					"																	 T1.ID\r\n" + 
					"															FROM T_WIP_DETAIL T1\r\n" + 
					"															LEFT JOIN T_PM_MO_BASE T2\r\n" + 
					"																ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					"															LEFT JOIN T_CO_AREA T3\r\n" + 
					"																ON T2.AREA_ID = T3.ID\r\n" + 
					"															LEFT JOIN T_CO_BOM T5\r\n" + 
					"																ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
					"															LEFT JOIN T_CO_ITEM T4\r\n" + 
					"																ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
					"														 WHERE 1 = 1\r\n" + 
					"															 AND T1.DATA_AUTH =?\r\n" + 
					"															 AND T3.PARENT_ID= ?\r\n" + 
					"															 AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =\r\n" + 
					"																	 TO_CHAR(CURRENT_DATE, 'yyyy-MM-dd')\r\n" + 
					"														 GROUP BY T3.AREA_SN, T1.MO_NUMBER, T1.PRO_SN, T1.ID, T1.IN_TIME\r\n" + 
					"														 ) A\r\n" + 
					"											LEFT JOIN (SELECT T.ID,\r\n" + 
					"																			 T.PRO_SN,\r\n" + 
					"																			 T.PRO_QTY,\r\n" + 
					"																			 T.GROUP_CODE,\r\n" + 
					"																			 T.MO_NUMBER,\r\n" + 
					"																			 T.ERROR_FLAG,\r\n" + 
					"																			 T10.PROJECT_NO,\r\n" + 
					"																			 T.IN_TIME\r\n" + 
					"																	FROM T_WIP_DETAIL T\r\n" + 
					"																	LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
					"																		ON T10.ID = T.PROJECT_ID) B\r\n" + 
					"												ON B.ID = A.ID) C\r\n" + 
					"						 GROUP BY AREA_SN, MO_NUMBER, GROUP_CODE, PRO_SN, SUM_CHECK) WIP\r\n" + 
					"		 WHERE GROUP_CODE IS NOT NULL\r\n" + 
					"		 GROUP BY SUM_CHECK, AREA_SN";
		}
		List<KbWorkShopProductCompare> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth,workShopId},KbWorkShopProductCompare.class);
		return list;
	}

	@Override
	public void addKbWorkShopProductCompare(List<KbWorkShopProductCompare> kbWorkShopProductCompares) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopProductCompares);
	}

	@Override
	public List<KbWorkShopPassRate> getKbWorkShopPassRate() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbWorkShopPassRate.class);
	}

	@Override
	public void deleteKbWorkShopPassRate(List<KbWorkShopPassRate> kbWorkShopPassRateList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbWorkShopPassRateList);
	}

	@Override
	public List<KbWorkShopPassRate> getKbWorkShopPassRateByAreaIdAndDataAuth(String workShopId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT CONCAT(A.DATA_NAME,'点') DATA_NAME, \r\n" + 
					"                  ROUND((CASE WHEN COUNT_QTY = '0' THEN 0  ELSE NG_QTY / COUNT_QTY  END), 4) * 100 DATA_VALUE \r\n" + 
					"             FROM (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(PRO_QTY) COUNT_QTY \r\n" + 
					"                     FROM (SELECT T.IN_TIME, T.PRO_QTY \r\n" + 
					"                             FROM T_WIP_DETAIL T \r\n" + 
					"                             LEFT JOIN T_CO_AREA T1 \r\n" + 
					"                               ON T.WORK_STATIONID = T1.ID \r\n" + 
					"                             LEFT JOIN T_CO_AREA T2\r\n" + 
					"                               ON T1.PARENT_ID=T2.ID\r\n" + 
					"                            WHERE T2.PARENT_ID = ? \r\n" + 
					"                              AND T.DATA_AUTH = ? \r\n" + 
					"                              AND T.IN_TIME >= TRUNC(SYSDATE) \r\n" + 
					"                              AND T.IN_TIME < TRUNC(SYSDATE) + 1 \r\n" + 
					"                              AND T.ROUTE_END = 'Y' \r\n" + 
					"                           UNION ALL \r\n" + 
					"                           SELECT IN_TIME, PRO_QTY \r\n" + 
					"                             FROM (SELECT T.IN_TIME, \r\n" + 
					"                                          T.PRO_QTY, \r\n" + 
					"                                          ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN \r\n" + 
					"                                     FROM T_WIP_DETAIL T \r\n" + 
					"                                     LEFT JOIN T_CO_AREA T1 \r\n" + 
					"                                       ON T.WORK_STATIONID = T1.ID \r\n" + 
					"                                    WHERE T1.PARENT_ID = ? \r\n" + 
					"                                      AND T.DATA_AUTH = ? \r\n" + 
					"                                      AND T.IN_TIME >= TRUNC(SYSDATE) \r\n" + 
					"                                      AND T.IN_TIME < TRUNC(SYSDATE) + 1 \r\n" + 
					"                                      AND T.SC_END = 'Y') A \r\n" + 
					"                            WHERE RN = '1') A \r\n" + 
					"                    GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A \r\n" + 
					"             LEFT JOIN (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(T.NG_QTY) NG_QTY \r\n" + 
					"                          FROM T_WIP_DETAIL T \r\n" + 
					"                          LEFT JOIN T_CO_AREA T1 \r\n" + 
					"                            ON T.WORK_STATIONID = T1.ID \r\n" + 
					"                          LEFT JOIN T_CO_AREA T2\r\n" + 
					"                            ON T1.PARENT_ID=T2.ID\r\n" + 
					"                          WHERE T2.PARENT_ID = ? \r\n" + 
					"                           AND T.DATA_AUTH = ? \r\n" + 
					"                           AND T.ERROR_FLAG = '1' \r\n" + 
					"                           AND T.IN_TIME >= TRUNC(SYSDATE) \r\n" + 
					"                           AND T.IN_TIME < TRUNC(SYSDATE) + 1 \r\n" + 
					"                         GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) B \r\n" + 
					"               ON A.DATA_NAME = B.DATA_NAME" ;
		} else {
			sql = "SELECT CONCAT(A.DATA_NAME,'点') DATA_NAME, \r\n" + 
					"                  ROUND((CASE WHEN COUNT_QTY = '0' THEN 0  ELSE NG_QTY / COUNT_QTY  END), 4) * 100 DATA_VALUE \r\n" + 
					"             FROM (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(PRO_QTY) COUNT_QTY \r\n" + 
					"                     FROM (SELECT T.IN_TIME, T.PRO_QTY \r\n" + 
					"                             FROM T_WIP_DETAIL T \r\n" + 
					"                             LEFT JOIN T_CO_AREA T1 \r\n" + 
					"                               ON T.WORK_STATIONID = T1.ID \r\n" + 
					"                             LEFT JOIN T_CO_AREA T2\r\n" + 
					"                               ON T1.PARENT_ID=T2.ID\r\n" + 
					"                            WHERE T2.PARENT_ID = ? \r\n" + 
					"                              AND T.DATA_AUTH = ? \r\n" + 
					"                              AND T.IN_TIME >= now()::date\r\n" + 
					"                              AND T.IN_TIME < now()::date + INTERVAL '1 day'\r\n" + 
					"                              AND T.ROUTE_END = 'Y' \r\n" + 
					"                           UNION ALL \r\n" + 
					"                           SELECT IN_TIME, PRO_QTY \r\n" + 
					"                             FROM (SELECT T.IN_TIME, \r\n" + 
					"                                          T.PRO_QTY, \r\n" + 
					"                                          ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN \r\n" + 
					"                                     FROM T_WIP_DETAIL T \r\n" + 
					"                                     LEFT JOIN T_CO_AREA T1 \r\n" + 
					"                                       ON T.WORK_STATIONID = T1.ID \r\n" + 
					"                                    WHERE T1.PARENT_ID = ? \r\n" + 
					"                                      AND T.DATA_AUTH = ? \r\n" + 
					"                                      AND T.IN_TIME >= now()::date \r\n" + 
					"                                      AND T.IN_TIME < now()::date + INTERVAL '1 DAY' \r\n" + 
					"                                      AND T.SC_END = 'Y') A \r\n" + 
					"                            WHERE RN = '1') A \r\n" + 
					"                    GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A \r\n" + 
					"             LEFT JOIN (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(T.NG_QTY) NG_QTY \r\n" + 
					"                          FROM T_WIP_DETAIL T \r\n" + 
					"                          LEFT JOIN T_CO_AREA T1 \r\n" + 
					"                            ON T.WORK_STATIONID = T1.ID \r\n" + 
					"                          LEFT JOIN T_CO_AREA T2\r\n" + 
					"                            ON T1.PARENT_ID=T2.ID\r\n" + 
					"                          WHERE T2.PARENT_ID = ? \r\n" + 
					"                           AND T.DATA_AUTH = ? \r\n" + 
					"                           AND T.ERROR_FLAG = '1' \r\n" + 
					"                           AND T.IN_TIME >= now()::date\r\n" + 
					"                           AND T.IN_TIME <now()::date + INTERVAL '1 day'\r\n" + 
					"                         GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) B \r\n" + 
					"               ON A.DATA_NAME = B.DATA_NAME\r\n" + 
					"";
		}
		List<KbWorkShopPassRate> list = daoSupport.queryForBeanList(sql, new Object[] { workShopId,kbDataAuth,workShopId,kbDataAuth,workShopId,kbDataAuth },KbWorkShopPassRate.class);
		return list;
	}

	@Override
	public void addKbWorkShopPassRate(List<KbWorkShopPassRate> kbWorkShopPassRates) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbWorkShopPassRates);
	}	
	
	@Override
	public List<Map<String, Object>> workShopPassRate(String workShopId, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		// 2024/08/09 lj #39727 更新计算公式
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql="SELECT\n" +
					"\tT11.TIME_NAME,\n" +
					"CASE\n" +
					"\t\t\n" +
					"\t\tWHEN T12.INPUT_QTY > 0 THEN\n" +
					"\t\tROUND( ( to_number( T11.OUT_QTY ) / to_number( T12.INPUT_QTY ) ) * 100, 2 ) ELSE 0 \n" +
					"\tEND AS FYP_RATE \n" +
					"FROM\n" +
					"\t(\n" +
					"\tSELECT\n" +
					"\t\tTO_CHAR(T10.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
					"\t\tSUM ( T10.PRO_QTY - T10.NG_QTY ) AS OUT_QTY \n" +
					"\tFROM\n" +
					"\t\t(\n" +
					"\t\tSELECT\n" +
					"\t\t\tT6.IN_TIME,\n" +
					"\t\t\tT7.MO_NUMBER,\n" +
					"\t\t\tT7.PRO_SN,\n" +
					"\t\t\tT7.PRO_QTY,\n" +
					"\t\tCASE\n" +
					"\t\t\t\t\n" +
					"\t\t\t\tWHEN COALESCE ( T8.ERROR_COUNT, 0 ) > 0 THEN\n" +
					"\t\t\t\tT7.PRO_QTY ELSE 0 \n" +
					"\t\t\tEND AS NG_QTY,\n" +
					"\t\t\tROW_NUMBER ( ) OVER (\n" +
					"\t\t\t\tPARTITION BY T7.MO_NUMBER,\n" +
					"\t\t\t\tT7.PRO_SN\n" +
					"\t\t\tORDER BY\n" +
					"\t\t\t\tT8.ERROR_COUNT,\n" +
					"\t\t\t\tT7.CREATE_TIME DESC \n" +
					"\t\t\t) AS RN \n" +
					"\t\tFROM\n" +
					"\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					"\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_OUTPUT_ID\n" +
					"\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					"\t\t\tINNER JOIN (\n" +
					"\t\t\tSELECT \n" +
					"\t\t\t\tA.IN_TIME,\n" +
					"\t\t\t\tA.GROUP_CODE,\n" +
					"\t\t\t\tA.MO_NUMBER,\n" +
					"\t\t\t\tA.DATA_AUTH,\n" +
					"\t\t\t\tA.PRO_SN \n" +
					"\t\t\tFROM\n" +
					"\t\t\t\tT_WIP_DETAIL A \n" +
					"\t\t\tWHERE A.IN_TIME >= trunc( SYSDATE ) \n" +
					"\t\t\t\tAND A.IN_TIME < trunc( SYSDATE ) + 1\n" +
					"\t\t\t\tAND A.DATA_AUTH =? \n" +
					"\t\t\t) T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_WIP_DETAIL T7 ON T6.GROUP_CODE = T7.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T7.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T7.DATA_AUTH \n" +
					"\t\t\tAND T6.PRO_SN = T7.PRO_SN\n" +
					"\t\t\tLEFT JOIN ( SELECT WD_ID, COUNT ( 1 ) AS ERROR_COUNT FROM T_WIP_ERROR WHERE COALESCE ( IS_MISTAKE, 'N' ) <> 'Y' GROUP BY WD_ID ) T8 ON T8.WD_ID = T7.\n" +
					"\t\t\tID INNER JOIN T_CO_AREA T9 ON T3.AREA_ID = T9.ID \n" +
					"\t\t\tWHERE T9.PARENT_ID =? \n" +
					"\t\t) T10 \n" +
					"\tWHERE\n" +
					"\t\tT10.RN = 1 \n" +
					"\tGROUP BY\n" +
					"\t\tTO_CHAR(T10.IN_TIME, 'FMHH24' )\n" +
					"\t) T11\n" +
					"\tINNER JOIN (\n" +
					"\tSELECT\n" +
					"\t\tTO_CHAR(T8.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
					"\t\tSUM ( T8.PRO_QTY ) AS INPUT_QTY \n" +
					"\tFROM\n" +
					"\t\t(\n" +
					"\t\tSELECT \n" +
					"\t\t\tT6.IN_TIME,\n" +
					"\t\t\tT6.MO_NUMBER,\n" +
					"\t\t\tT6.PRO_SN,\n" +
					"\t\t\tT6.PRO_QTY,\n" +
					"\t\t\tROW_NUMBER ( ) OVER (\n" +
					"\t\t\t\tPARTITION BY T6.MO_NUMBER,\n" +
					"\t\t\t\tT6.PRO_SN\n" +
					"\t\t\tORDER BY\n" +
					"\t\t\t\tT6.IN_TIME DESC \n" +
					"\t\t\t) AS RN  \n" +
					"\t\tFROM\n" +
					"\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					"\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_INPUT_ID\n" +
					"\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					"\t\t\tINNER JOIN T_WIP_DETAIL T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_AREA T7 ON T7.ID = T3.AREA_ID \n" +
					"\t\tWHERE T6.IN_TIME >= trunc( SYSDATE ) \n" +
					"\t\t\tAND T6.IN_TIME < trunc( SYSDATE ) + 1 \n" +
					"\t\t\tAND T6.DATA_AUTH =? \n" +
					"\t\t\tAND T7.PARENT_ID =? \n" +
					"\t\t) T8 \n" +
					"\t\tWHERE RN = 1\n" +
					"\tGROUP BY\n" +
					"\tTO_CHAR(T8.IN_TIME, 'FMHH24' )\n" +
					"\t) T12 ON T11.TIME_NAME = T12.TIME_NAME";

//			sql="select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,area_id, area_sn,\r\n" +
//					"                 case when count_qty = 0 then 0 else  round(to_number(oK_qty)/ to_number(count_qty),4) END fyp_rate \r\n" +
//					"              from  \r\n" +
//					"               ( \r\n" +
//					"                SELECT TO_CHAR(IN_TIME, 'HH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,area_id,max(area_sn)area_sn, \r\n" +
//					"                       SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty \r\n" +
//					"                      FROM ( \r\n" +
//					"                        SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,T1.parent_id area_id,T2.area_sn, \r\n" +
//					"                                   ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T1.PARENT_ID,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN  \r\n" +
//					"                              FROM T_WIP_DETAIL T  \r\n" +
//					"                              LEFT JOIN T_CO_AREA T1  \r\n" +
//					"                                ON T.WORK_STATIONID = T1.ID  \r\n" +
//					"                              LEFT JOIN T_CO_AREA T2  \r\n" +
//					"                                ON T1.PARENT_ID =t2.ID \r\n" +
//					"                   LEFT JOIN T_WIP_ERROR T4  \r\n" +
//					"                        ON T.ID =T4.WD_ID           \r\n" +
//					"                             WHERE T2.PARENT_ID = ?\r\n" +
//					"                               AND T.DATA_AUTH =?  \r\n" +
//					"                               AND T.IN_TIME >= trunc(sysdate) \r\n" +
//					"                               AND T.IN_TIME < trunc(sysdate)+1 \r\n" +
//					"                     AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y'  \r\n" +
//					"                            ) A  \r\n" +
//					"                     WHERE RN = '1' \r\n" +
//					"                  GROUP BY TO_CHAR(IN_TIME, 'HH24'),area_id,WORK_STATIONSN \r\n" +
//					"                )B";
		 }else {
			 sql="SELECT\n" +
					 "\tT11.TIME_NAME,\n" +
					 "CASE\n" +
					 "\t\t\n" +
					 "\t\tWHEN T12.INPUT_QTY > 0 THEN\n" +
					 "\t\tROUND( ( T11.OUT_QTY :: NUMERIC / T12.INPUT_QTY :: NUMERIC ) * 100, 2 ) ELSE 0 \n" +
					 "\tEND FYP_RATE \n" +
					 "FROM\n" +
					 "\t(\n" +
					 "\tSELECT\n" +
					 "\t\tTO_CHAR(T10.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
					 "\t\tSUM ( T10.PRO_QTY - T10.NG_QTY ) AS OUT_QTY \n" +
					 "\tFROM\n" +
					 "\t\t(\n" +
					 "\t\tSELECT\n" +
					 "\t\t\tT6.IN_TIME,\n" +
					 "\t\t\tT7.MO_NUMBER,\n" +
					 "\t\t\tT7.PRO_SN,\n" +
					 "\t\t\tT7.PRO_QTY,\n" +
					 "\t\tCASE\n" +
					 "\t\t\t\t\n" +
					 "\t\t\t\tWHEN COALESCE ( T8.ERROR_COUNT, 0 ) > 0 THEN\n" +
					 "\t\t\t\tT7.PRO_QTY ELSE 0 \n" +
					 "\t\t\tEND AS NG_QTY,\n" +
					 "\t\t\tROW_NUMBER ( ) OVER (\n" +
					 "\t\t\t\tPARTITION BY T7.MO_NUMBER,\n" +
					 "\t\t\t\tT7.PRO_SN\n" +
					 "\t\t\tORDER BY\n" +
					 "\t\t\t\tT8.ERROR_COUNT,\n" +
					 "\t\t\t\tT7.CREATE_TIME DESC \n" +
					 "\t\t\t) AS RN \n" +
					 "\t\tFROM\n" +
					 "\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					 "\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					 "\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					 "\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					 "\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_OUTPUT_ID\n" +
					 "\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					 "\t\t\tINNER JOIN (\n" +
					 "\t\t\tSELECT \n" +
					 "\t\t\t\tA.IN_TIME,\n" +
					 "\t\t\t\tA.GROUP_CODE,\n" +
					 "\t\t\t\tA.MO_NUMBER,\n" +
					 "\t\t\t\tA.DATA_AUTH,\n" +
					 "\t\t\t\tA.PRO_SN \n" +
					 "\t\t\tFROM\n" +
					 "\t\t\t\tT_WIP_DETAIL A \n" +
					 "\t\t\tWHERE  \n" +
					 "\t\t\t\tA.IN_TIME >= NOW( ) :: DATE \n" +
					 "\t\t\t\tAND A.IN_TIME < NOW( ) :: DATE + INTERVAL '1 DAY' \n" +
					 "\t\t\t\tAND A.DATA_AUTH =? \n" +
					 "\t\t\t) T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					 "\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					 "\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					 "\t\t\tINNER JOIN T_WIP_DETAIL T7 ON T6.GROUP_CODE = T7.GROUP_CODE \n" +
					 "\t\t\tAND T6.MO_NUMBER = T7.MO_NUMBER \n" +
					 "\t\t\tAND T6.DATA_AUTH = T7.DATA_AUTH \n" +
					 "\t\t\tAND T6.PRO_SN = T7.PRO_SN\n" +
					 "\t\t\tLEFT JOIN ( SELECT WD_ID, COUNT ( 1 ) AS ERROR_COUNT FROM T_WIP_ERROR WHERE COALESCE ( IS_MISTAKE, 'N' ) <> 'Y' GROUP BY WD_ID ) T8 ON T8.WD_ID = T7.\n" +
					 "\t\t\tID INNER JOIN T_CO_AREA T9 ON T3.AREA_ID = T9.ID \n" +
					 "\t\t\tWHERE T9.PARENT_ID =? \n" +
					 "\t\t) T10 \n" +
					 "\tWHERE\n" +
					 "\t\tT10.RN = 1 \n" +
					 "\tGROUP BY\n" +
					 "\t\tTO_CHAR(T10.IN_TIME, 'FMHH24' )\n" +
					 "\t) T11\n" +
					 "\tINNER JOIN (\n" +
					 "\tSELECT\n" +
					 "\t\tTO_CHAR(T8.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
					 "\t\tSUM ( T8.PRO_QTY ) AS INPUT_QTY \n" +
					 "\tFROM\n" +
					 "\t\t(\n" +
					 "\t\tSELECT \n" +
					 "\t\t\tT6.IN_TIME,\n" +
					 "\t\t\tT6.MO_NUMBER,\n" +
					 "\t\t\tT6.PRO_SN,\n" +
					 "\t\t\tT6.PRO_QTY,\n" +
					 "\t\t\tROW_NUMBER ( ) OVER (\n" +
					 "\t\t\t\tPARTITION BY T6.MO_NUMBER,\n" +
					 "\t\t\t\tT6.PRO_SN\n" +
					 "\t\t\tORDER BY\n" +
					 "\t\t\t\tT6.IN_TIME DESC \n" +
					 "\t\t\t) AS RN \n" +
					 "\t\tFROM\n" +
					 "\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					 "\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					 "\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					 "\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					 "\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_INPUT_ID\n" +
					 "\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					 "\t\t\tINNER JOIN T_WIP_DETAIL T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					 "\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					 "\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					 "\t\t\tINNER JOIN T_CO_AREA T7 ON T7.ID = T3.AREA_ID \n" +
					 "\t\tWHERE T6.IN_TIME >= NOW( ) :: DATE \n" +
					 "\t\t\tAND T6.IN_TIME < NOW( ) :: DATE + INTERVAL '1 DAY' \n" +
					 "\t\t\tAND T6.DATA_AUTH =? \n" +
					 "\t\t\tAND T7.PARENT_ID =? \n" +
					 "\t\t) T8 \n" +
					 "\t\tWHERE RN = 1\n" +
					 "\tGROUP BY\n" +
					 "\tTO_CHAR(T8.IN_TIME, 'FMHH24' )\n" +
					 "\t) T12 ON T11.TIME_NAME = T12.TIME_NAME";
//			 sql="select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,area_id,\r\n" +
//			 		"			 				 case when count_qty = 0 then 0 else  round(oK_qty::NUMERIC/ count_qty::NUMERIC,4) END fyp_rate,\r\n" +
//			 		"							 area_sn\r\n" +
//			 		"			 			from \r\n" +
//			 		"			 			 (\r\n" +
//			 		"			 				SELECT TO_CHAR(IN_TIME, 'FMHH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,area_id,max(area_sn)area_sn,\r\n" +
//			 		"			 							 SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty\r\n" +
//			 		"			 							FROM (\r\n" +
//			 		"			 								SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,T1.parent_id area_id, T2.area_sn,\r\n" +
//			 		"			 													 ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T1.PARENT_ID,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN \r\n" +
//			 		"			 											FROM T_WIP_DETAIL T \r\n" +
//			 		"			 											LEFT JOIN T_CO_AREA T1 \r\n" +
//			 		"			 												ON T.WORK_STATIONID = T1.ID \r\n" +
//			 		"			 											LEFT JOIN T_CO_AREA T2 \r\n" +
//			 		"			 											  ON T1.PARENT_ID =t2.ID\r\n" +
//			 		"														LEFT JOIN T_WIP_ERROR T4 \r\n" +
//			 		"					  				   					  ON T.ID =T4.WD_ID			 		\r\n" +
//			 		"			 										 WHERE T2.PARENT_ID = ?\r\n" +
//			 		"			 											 AND T.DATA_AUTH =? \r\n" +
//			 		"			 											 AND T.IN_TIME >= now()::date \r\n" +
//			 		"			 											 AND T.IN_TIME < now()::date+ INTERVAL '1 day'\r\n" +
//			 		"														 AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y' 		 		\r\n" +
//			 		"			 										) A \r\n" +
//			 		"			 						 WHERE RN = '1'\r\n" +
//			 		"			 					GROUP BY TO_CHAR(IN_TIME, 'FMHH24'),area_id,WORK_STATIONSN\r\n" +
//			 		"			 				)B";
		 }
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, workShopId, dataAuth, workShopId);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	@Override
	public List<Map<String, Object>> kanbanMoFPYInfo(String dataAuth, String whId) {
		String dbType=daoSupport.getDbType().getName();
		String sql ="";
		// 2024/08/09 lj #39727 更新计算公式  
		if ("oracle".equals(dbType) || "dm".equals(dbType)) {
//			sql ="SELECT AREA_SN,AREA_ID,MO_NUMBER,WORK_STATIONID,COUNT_QTY,NG_QTY,OK_QTY,\r\n" +
//					"       CASE WHEN COUNT_QTY =0 THEN 0 ELSE ROUND(to_number(NG_QTY)/to_number(COUNT_QTY),6) END FPY \r\n" +
//					"    FROM (  \r\n" +
//					"  SELECT A.PARENT_SN AREA_SN,MAX(A.PARENT_ID) AREA_ID,A.MO_NUMBER,A.WORK_STATIONID,MAX(A.WORK_STATIONNAME) WORK_STATIONNAME, \r\n" +
//					"     COUNT(1) COUNT_QTY,   \r\n" +
//					"     SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 0 ELSE 1 END) OK_QTY,\r\n" +
//					"     SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 1 ELSE 0 END) NG_QTY    \r\n" +
//					"  FROM (\r\n" +
//					"    SELECT T2.PARENT_SN ,T2.PARENT_ID,T.MO_NUMBER,T.WORK_STATIONID,T.WORK_STATIONNAME, T.ERROR_FLAG,\r\n" +
//					"      ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T2.PARENT_ID,T.WORK_STATIONSN ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC )RN \r\n" +
//					"    FROM T_WIP_DETAIL T \r\n" +
//					"        LEFT JOIN T_CO_GROUP T1  \r\n" +
//					"         ON  T.GROUP_CODE =T1.GROUP_CODE \r\n" +
//					"         AND T.DATA_AUTH =T1.DATA_AUTH \r\n" +
//					"        LEFT JOIN T_CO_AREA T2  \r\n" +
//					"          ON T.WORK_STATIONID =T2.ID \r\n" +
//					"        LEFT JOIN T_CO_AREA T3  \r\n" +
//					"          ON T2.PARENT_ID =T3.ID \r\n" +
//					"        LEFT JOIN T_WIP_ERROR T4  \r\n" +
//					"          ON T.ID =T4.WD_ID \r\n" +
//					"      WHERE T.IN_TIME >= trunc(sysdate)\r\n" +
//					"          AND  T.IN_TIME  < trunc(sysdate)+1\r\n" +
//					"          AND T3.PARENT_ID =? \r\n" +
//					"          AND T.DATA_AUTH =?  \r\n" +
//					"          AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y'\r\n" +
//					"      ) A\r\n" +
//					"      WHERE RN='1'        \r\n" +
//					"      GROUP BY A.MO_NUMBER,A.WORK_STATIONID,A.PARENT_SN \r\n" +
//					"  )A";
			sql ="SELECT\n" +
					"\tT11.MO_NUMBER,\n" +
					"\tT11.AREA_SN,\n" +
					"CASE\t\n" +
					"\t\tWHEN T12.INPUT_QTY > 0 THEN\n" +
					"\t\tROUND( ( to_number(T11.OUT_QTY) / to_number(T12.INPUT_QTY) ) * 100, 2 ) ELSE 0 \n" +
					"\tEND FPY \n" +
					"FROM\n" +
					"\t(\n" +
					"\tSELECT\n" +
					"\t\tT10.DATA_AUTH,\n" +
					"\t\tT10.MO_NUMBER,\n" +
					"\t\tT10.AREA_SN,\n" +
					"\t\tSUM ( T10.PRO_QTY - T10.NG_QTY ) AS OUT_QTY \n" +
					"\tFROM\n" +
					"\t\t(\n" +
					"\t\tSELECT\n" +
					"\t\t\tT3.DATA_AUTH,\n" +
					"\t\t\tT7.MO_NUMBER,\n" +
					"\t\t\tT7.PRO_SN,\n" +
					"\t\t\tT7.PRO_QTY,\n" +
					"\t\t\tT7.GROUP_CODE,\n" +
					"\t\t\tT9.AREA_SN,\n" +
					"\t\tCASE\n" +
					"\t\t\t\tWHEN COALESCE ( T8.ERROR_COUNT, 0 ) > 0 THEN\n" +
					"\t\t\t\tT7.PRO_QTY ELSE 0 \n" +
					"\t\t\tEND AS NG_QTY,\n" +
					"\t\t\tROW_NUMBER ( ) OVER (\n" +
					"\t\t\t\tPARTITION BY T7.MO_NUMBER,\n" +
					"\t\t\t\tT9.AREA_SN,\n" +
					"\t\t\t\tT7.PRO_SN,\n" +
					"\t\t\t\tT7.GROUP_CODE \n" +
					"\t\t\tORDER BY\n" +
					"\t\t\t\tT8.ERROR_COUNT,\n" +
					"\t\t\t\tT7.CREATE_TIME DESC \n" +
					"\t\t\t) AS RN \n" +
					"\t\tFROM\n" +
					"\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					"\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_OUTPUT_ID\n" +
					"\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					"\t\t\tINNER JOIN (\n" +
					"\t\t\tSELECT A.GROUP_CODE,\n" +
					"\t\t\t\tA.MO_NUMBER,\n" +
					"\t\t\t\tA.DATA_AUTH,\n" +
					"\t\t\t\tA.PRO_SN \n" +
					"\t\t\tFROM\n" +
					"\t\t\t\tT_WIP_DETAIL A \n" +
					"\t\t\tWHERE A.IN_TIME >= trunc(sysdate) \n" +
					"\t\t\tAND A.IN_TIME < trunc(sysdate)+1\n" +
					"\t\t\tAND A.DATA_AUTH =?\n" +
					"\t\t\t) T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_WIP_DETAIL T7 ON T6.GROUP_CODE = T7.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T7.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T7.DATA_AUTH \n" +
					"\t\t\tAND T6.PRO_SN = T7.PRO_SN \n" +
					"\t\t\tLEFT JOIN ( SELECT WD_ID, COUNT ( 1 ) AS ERROR_COUNT FROM T_WIP_ERROR WHERE COALESCE ( IS_MISTAKE, 'N' ) <> 'Y' GROUP BY WD_ID ) T8 ON T8.WD_ID = T7.\n" +
					"\t\t\tID INNER JOIN T_CO_AREA T9 ON T3.AREA_ID = T9.ID \n" +
					"\t\t\tWHERE T9.PARENT_ID =?\n" +
					"\t\t) T10 \n" +
					"\tWHERE\n" +
					"\t\tT10.RN = 1 \n" +
					"\tGROUP BY\n" +
					"\t\tT10.DATA_AUTH,\n" +
					"\t\tT10.MO_NUMBER,\n" +
					"\t\tT10.AREA_SN \n" +
					"\t) T11\n" +
					"\tINNER JOIN (\n" +
					"\tSELECT\n" +
					"\t\tT8.MO_NUMBER,\n" +
					"\t\tSUM ( T8.PRO_QTY ) AS INPUT_QTY \n" +
					"\tFROM\n" +
					"\t\t(\n" +
					"\t\tSELECT DISTINCT\n" +
					"\t\t\tT6.MO_NUMBER,\n" +
					"\t\t\tT6.PRO_SN,\n" +
					"\t\t\tT6.PRO_QTY \n" +
					"\t\tFROM\n" +
					"\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					"\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_INPUT_ID\n" +
					"\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					"\t\t\tINNER JOIN T_WIP_DETAIL T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_AREA T7 ON T7.ID = T3.AREA_ID\n" +
					"\t\t\tWHERE T6.IN_TIME >= trunc(sysdate) \n" +
					"\t\t\tAND T6.IN_TIME < trunc(sysdate)+1\n" +
					"\t\t\tAND T6.DATA_AUTH =? \n" +
					"\t\t\tAND T7.PARENT_ID =?\n" +
					"\t\t) T8 \n" +
					"\tGROUP BY\n" +
					"\t\tT8.MO_NUMBER \n" +
					"\t) T12 ON T11.MO_NUMBER = T12.MO_NUMBER ";
		}else { 
//			sql ="SELECT AREA_SN,AREA_ID,MO_NUMBER,WORK_STATIONID,COUNT_QTY,NG_QTY,OK_QTY,\r\n" +
//					"			 CASE WHEN COUNT_QTY =0 THEN 0 ELSE ROUND(NG_QTY::NUMERIC/COUNT_QTY::NUMERIC,6) END FPY \r\n" +
//					"		FROM ( 	\r\n" +
//					"	SELECT A.PARENT_SN AREA_SN,MAX(A.PARENT_ID) AREA_ID,A.MO_NUMBER,A.WORK_STATIONID,MAX(A.WORK_STATIONNAME) WORK_STATIONNAME, \r\n" +
//					"		 COUNT(1) COUNT_QTY,	 \r\n" +
//					"		 SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 0 ELSE 1 END) OK_QTY,\r\n" +
//					"		 SUM(CASE WHEN  A.ERROR_FLAG ='0' THEN 1 ELSE 0 END) NG_QTY 	 \r\n" +
//					"	FROM (\r\n" +
//					"		SELECT T2.PARENT_SN ,T2.PARENT_ID,T.MO_NUMBER,T.WORK_STATIONID,T.WORK_STATIONNAME, T.ERROR_FLAG,\r\n" +
//					"			ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,T2.PARENT_ID,T.WORK_STATIONSN ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC )RN \r\n" +
//					"		FROM T_WIP_DETAIL T \r\n" +
//					"				LEFT JOIN T_CO_GROUP T1  \r\n" +
//					"				 ON  T.GROUP_CODE =T1.GROUP_CODE \r\n" +
//					"				 AND T.DATA_AUTH =T1.DATA_AUTH \r\n" +
//					"				LEFT JOIN T_CO_AREA T2  \r\n" +
//					"					ON T.WORK_STATIONID =T2.ID \r\n" +
//					"				LEFT JOIN T_CO_AREA T3  \r\n" +
//					"					ON T2.PARENT_ID =T3.ID \r\n" +
//					"				LEFT JOIN T_WIP_ERROR T4  \r\n" +
//					"					ON T.ID =T4.WD_ID \r\n" +
//					"			WHERE T.IN_TIME >= NOW()::DATE  \r\n" +
//					"					AND  T.IN_TIME  < NOW()::DATE + INTERVAL '1 DAY' \r\n" +
//					"					AND T3.PARENT_ID =? \r\n" +
//					"					AND T.DATA_AUTH =?  \r\n" +
//					"					AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y'\r\n" +
//					"			) A\r\n" +
//					"			WHERE RN='1'	  		\r\n" +
//					"			GROUP BY A.MO_NUMBER,A.WORK_STATIONID,A.PARENT_SN \r\n" +
//					"	)A";
			sql ="SELECT\n" +
					"\tT11.MO_NUMBER,\n" +
					"\tT11.AREA_SN,\n" +
					"CASE\n" +
					"\t\tWHEN T12.INPUT_QTY > 0 THEN\n" +
					"\t\tROUND( ( T11.OUT_QTY :: NUMERIC / T12.INPUT_QTY :: NUMERIC ) * 100, 2 ) ELSE 0 \n" +
					"\tEND FPY \n" +
					"FROM\n" +
					"\t(\n" +
					"\tSELECT\n" +
					"\t\tT10.DATA_AUTH,\n" +
					"\t\tT10.MO_NUMBER,\n" +
					"\t\tT10.AREA_SN,\n" +
					"\t\tSUM ( T10.PRO_QTY - T10.NG_QTY ) AS OUT_QTY \n" +
					"\tFROM\n" +
					"\t\t(\n" +
					"\t\tSELECT\n" +
					"\t\t\tT3.DATA_AUTH,\n" +
					"\t\t\tT7.MO_NUMBER,\n" +
					"\t\t\tT7.PRO_SN,\n" +
					"\t\t\tT7.PRO_QTY,\n" +
					"\t\t\tT7.GROUP_CODE,\n" +
					"\t\t\tT9.AREA_SN,\n" +
					"\t\tCASE\n" +
					"\t\t\t\tWHEN COALESCE ( T8.ERROR_COUNT, 0 ) > 0 THEN\n" +
					"\t\t\t\tT7.PRO_QTY ELSE 0 \n" +
					"\t\t\tEND AS NG_QTY,\n" +
					"\t\t\tROW_NUMBER ( ) OVER (\n" +
					"\t\t\t\tPARTITION BY T7.MO_NUMBER,\n" +
					"\t\t\t\tT9.AREA_SN,\n" +
					"\t\t\t\tT7.PRO_SN,\n" +
					"\t\t\t\tT7.GROUP_CODE \n" +
					"\t\t\tORDER BY\n" +
					"\t\t\t\tT8.ERROR_COUNT,\n" +
					"\t\t\t\tT7.CREATE_TIME DESC \n" +
					"\t\t\t) AS RN \n" +
					"\t\tFROM\n" +
					"\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					"\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_OUTPUT_ID\n" +
					"\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					"\t\t\tINNER JOIN (\n" +
					"\t\t\tSELECT A\n" +
					"\t\t\t\t.GROUP_CODE,\n" +
					"\t\t\t\tA.MO_NUMBER,\n" +
					"\t\t\t\tA.DATA_AUTH,\n" +
					"\t\t\t\tA.PRO_SN \n" +
					"\t\t\tFROM\n" +
					"\t\t\t\tT_WIP_DETAIL A \n" +
					"\t\t\tWHERE\n" +
					"\t\t\t\tA.IN_TIME >= NOW( ) :: DATE \n" +
					"\t\t\t\tAND A.IN_TIME < NOW( ) :: DATE + INTERVAL '1 DAY' \n" +
					"\t\t\t\tAND A.DATA_AUTH =? \n" +
					"\t\t\t) T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_WIP_DETAIL T7 ON T6.GROUP_CODE = T7.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T7.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T7.DATA_AUTH \n" +
					"\t\t\tAND T6.PRO_SN = T7.PRO_SN\n" +
					"\t\t\tLEFT JOIN ( SELECT WD_ID, COUNT ( 1 ) AS ERROR_COUNT FROM T_WIP_ERROR WHERE COALESCE ( IS_MISTAKE, 'N' ) <> 'Y' GROUP BY WD_ID ) T8 ON T8.WD_ID = T7.\n" +
					"\t\t\tID INNER JOIN T_CO_AREA T9 ON T3.AREA_ID = T9.ID \n" +
					"\t\t\tWHERE\tT9.PARENT_ID =? \n" +
					"\t\t) T10 \n" +
					"\tWHERE\n" +
					"\t\tT10.RN = 1 \n" +
					"\tGROUP BY\n" +
					"\t\tT10.DATA_AUTH,\n" +
					"\t\tT10.MO_NUMBER,\n" +
					"\t\tT10.AREA_SN \n" +
					"\t) T11\n" +
					"\tINNER JOIN (\n" +
					"\tSELECT\n" +
					"\t\tT8.MO_NUMBER,\n" +
					"\t\tSUM ( T8.PRO_QTY ) AS INPUT_QTY \n" +
					"\tFROM\n" +
					"\t\t(\n" +
					"\t\tSELECT DISTINCT\n" +
					"\t\t\tT6.MO_NUMBER,\n" +
					"\t\t\tT6.PRO_SN,\n" +
					"\t\t\tT6.PRO_QTY \n" +
					"\t\tFROM\n" +
					"\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
					"\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_INPUT_ID\n" +
					"\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
					"\t\t\tINNER JOIN T_WIP_DETAIL T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
					"\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
					"\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
					"\t\t\tINNER JOIN T_CO_AREA T7 ON T7.ID = T3.AREA_ID\n" +
					"\t\t\tWHERE T6.IN_TIME >= NOW( ) :: DATE \n" +
					"\t\t\tAND T6.IN_TIME < NOW( ) :: DATE + INTERVAL '1 DAY' \n" +
					"\t\t\tAND T6.DATA_AUTH =? \n" +
					"\t\t\tAND T7.PARENT_ID =?\n" +
					"\t\t) T8 \n" +
					"\tGROUP BY\n" +
					"\t\tT8.MO_NUMBER \n" +
					"\t) T12 ON T11.MO_NUMBER = T12.MO_NUMBER \n" +
					"-- \tAND T11.DATA_AUTH = T12.DATA_AUTH";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataAuth, whId, dataAuth, whId});
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}



}
