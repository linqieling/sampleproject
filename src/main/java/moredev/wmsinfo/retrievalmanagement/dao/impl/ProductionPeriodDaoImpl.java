package moredev.wmsinfo.retrievalmanagement.dao.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.mes.util.db.EnumDbType;
import org.springframework.stereotype.Repository;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.wmsinfo.retrievalmanagement.dao.ProductionPeriodDao;

@Repository
public class ProductionPeriodDaoImpl implements ProductionPeriodDao{

	@Override
	public PagingResult<Map<String, Object>> getWipProductionPeriodList(String areaId, String dateTpye, String serachDataAuth,
			String benTime, String endTime, String dataAuth,Pager page) {
		// TODO Auto-generated method stub
		String sql="";
		String sqlTime="";
		String sqlWhere="";
		List<String> list=new ArrayList<String>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		if (StrKit.isNotBlank(serachDataAuth)) {
			sqlWhere += " T1.DATA_AUTH=? ";
			list.add(serachDataAuth);
		}else {
			sqlWhere += " T1.data_auth in (select dept_id from sy_data_auth where user_id=?) ";
			list.add(userPrincipal.getUserId());
		}
		if (StrKit.isNotBlank(benTime)) {
			sqlWhere +="AND T1.CREATE_TIME >= TO_DATE(?,'YYYY-MM-DD HH24:MI:SS') ";
			list.add(benTime);
		}
		if (StrKit.isNotBlank(endTime)) {
			sqlWhere +="AND T1.CREATE_TIME<=TO_DATE(?,'YYYY-MM-DD HH24:MI:SS') ";
			list.add(endTime);
		}
		if (StrKit.isNotBlank(areaId)) {
			list.add(areaId);
			sqlWhere += " AND T1.AREA_ID= ? ";
		}
		
		if (StrKit.equals(dateTpye, "1")) {
			 sqlTime="CREATE_TIME";
			 sql="SELECT MAX(DATA_AUTH_NAME) DATA_AUTH_NAME, \r\n" + 
					"       AREA_ID, \r\n" 
					       +sqlTime+" AS TIME, \r\n" +
					"       MAX(DATA_AUTH)DATA_AUTH,\r\n" + 
					"       MAX(AREA_NAME) AS AREA_SN,\r\n" + 
					"       SUM(COALESCE(PLAN_QTY, 0)) AS PLAN_QTY,\r\n" + 
					"       SUM(COALESCE(INPUT_QTY, 0)) AS INPUT_QTY,\r\n" + 
					"       SUM(COALESCE(OUTPUT_QTY, 0)) AS OUTPUT_QTY,\r\n" + 
					"       SUM(COALESCE(SCRAP_QTY, 0)) AS SCRAP_QTY\r\n" + 
					"  FROM (SELECT T1.DATA_AUTH,\r\n" + 
					"               T3.NAME DATA_AUTH_NAME,\r\n" + 
					"               T1.AREA_ID,\r\n" + 
					"               TO_CHAR(T1.CREATE_TIME, 'YYYY-MM-DD') CREATE_TIME,\r\n" + 
					"               T2.AREA_NAME,\r\n" + 
					"               T1.PLAN_QTY,\r\n" + 
					"               T1.INPUT_QTY,\r\n" + 
					"               T1.OUTPUT_QTY,\r\n" + 
					"               T1.SCRAP_QTY\r\n" + 
					"          FROM T_PM_MO_BASE T1\r\n" + 
					"          LEFT JOIN T_CO_AREA T2\r\n" + 
					"            ON T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"           AND T1.AREA_ID = T2.ID\r\n" + 
					"          LEFT JOIN SY_DEPT T3\r\n" + 
					"            ON T3.ID = T1.DATA_AUTH  WHERE \r\n"  + 					
					sqlWhere+
					"         ) T \r\n" + 
					" GROUP BY AREA_ID,CREATE_TIME ";
		   
		}else if (StrKit.equals(dateTpye, "2")) {
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sqlTime = "TO_CHAR(DATE_TRUNC('week', min(CREATE_TIME)) , 'YYYY-MM-DD') || '~' || TO_CHAR(DATE_TRUNC('week', min(CREATE_TIME)) + INTERVAL '6 days', 'YYYY-MM-DD')";
			} else {
				sqlTime = "TO_CHAR(TRUNC(min(CREATE_TIME), 'D') + 1, 'YYYY-MM-DD') || '~' ||TO_CHAR(TRUNC(min(CREATE_TIME), 'D') + 7, 'YYYY-MM-DD')";
			}
			 sql=	"SELECT  MAX(DATA_AUTH_NAME) DATA_AUTH_NAME,  \r\n" + 
					"     AREA_ID,  \r\n" + 	
					  sqlTime+	" AS TIME,  \r\n" +
					"     MAX(DATA_AUTH)DATA_AUTH, \r\n" + 
					"     MAX(AREA_NAME) AS AREA_SN, \r\n" + 
					"     SUM(COALESCE(PLAN_QTY, 0)) AS PLAN_QTY, \r\n" + 
					"     SUM(COALESCE(INPUT_QTY, 0)) AS INPUT_QTY, \r\n" + 
					"     SUM(COALESCE(OUTPUT_QTY, 0)) AS OUTPUT_QTY, \r\n" + 
					"     SUM(COALESCE(SCRAP_QTY, 0)) AS SCRAP_QTY \r\n" + 
					"FROM (SELECT T1.DATA_AUTH, \r\n" + 
					"             T3.NAME DATA_AUTH_NAME, \r\n" + 
					"             T1.AREA_ID, \r\n" + 
					"             T1.CREATE_TIME, \r\n" + 
					"             T2.AREA_NAME, \r\n" + 
					"             T1.PLAN_QTY, \r\n" + 
					"             T1.INPUT_QTY, \r\n" + 
					"             T1.OUTPUT_QTY, \r\n" + 
					"             T1.SCRAP_QTY \r\n" + 
					"        FROM T_PM_MO_BASE T1 \r\n" + 
					"        LEFT JOIN T_CO_AREA T2 \r\n" + 
					"          ON T1.DATA_AUTH = T2.DATA_AUTH \r\n" + 
					"         AND T1.AREA_ID = T2.ID \r\n" + 
					"        LEFT JOIN SY_DEPT T3 \r\n" + 
					"          ON T3.ID = T1.DATA_AUTH WHERE \r\n" + 
					sqlWhere+
					"       ) T \r\n" + 
					"GROUP BY AREA_ID";
		}else if (StrKit.equals(dateTpye, "3")) {
			sqlTime="TO_CHAR(CREATE_TIME, 'yyyy-MM')";
			sql="SELECT      	 MAX(DATA_AUTH_NAME) DATA_AUTH_NAME,  \r\n" + 
					"		     AREA_ID,  \r\n"  
					+sqlTime+	      " AS TIME,  \r\n" +
					"		     MAX(DATA_AUTH)DATA_AUTH, \r\n" + 
					"		     MAX(AREA_NAME) AS AREA_SN, \r\n" + 
					"		     SUM(COALESCE(PLAN_QTY, 0)) AS PLAN_QTY, \r\n" + 
					"		     SUM(COALESCE(INPUT_QTY, 0)) AS INPUT_QTY, \r\n" + 
					"		     SUM(COALESCE(OUTPUT_QTY, 0)) AS OUTPUT_QTY, \r\n" + 
					"		     SUM(COALESCE(SCRAP_QTY, 0)) AS SCRAP_QTY \r\n" + 
					"		FROM (SELECT T1.DATA_AUTH, \r\n" + 
					"		             T3.NAME DATA_AUTH_NAME, \r\n" + 
					"		             T1.AREA_ID, \r\n" + 
					"		             T1.CREATE_TIME, \r\n" + 
					"		             T2.AREA_NAME, \r\n" + 
					"		             T1.PLAN_QTY, \r\n" + 
					"		             T1.INPUT_QTY, \r\n" + 
					"		             T1.OUTPUT_QTY, \r\n" + 
					"		             T1.SCRAP_QTY \r\n" + 
					"		        FROM T_PM_MO_BASE T1 \r\n" + 
					"		        LEFT JOIN T_CO_AREA T2 \r\n" + 
					"		          ON T1.DATA_AUTH = T2.DATA_AUTH \r\n" + 
					"		         AND T1.AREA_ID = T2.ID \r\n" + 
					"		        LEFT JOIN SY_DEPT T3 \r\n" + 
					"		          ON T3.ID = T1.DATA_AUTH WHERE \r\n" + 
					sqlWhere+
					"		       ) T \r\n" + 
					"		GROUP BY AREA_ID,TO_CHAR(CREATE_TIME, 'yyyy-MM')";
		}
		PagingResult<Map<String, Object>> pageForMapList = ServiceFacade.getDaoSupport().pageForMapList(sql, page, list.toArray());
	    List<Map<String, Object>> items = pageForMapList.getItems();
	    items = HumpTurnUtil.toListCamelCase(items);
	    pageForMapList.setItems(items);
	    return pageForMapList;
	}

	@Override
	public List<Map<String, Object>> getWipProductionPeriodList(String areaId, String dateTpye, String serachDataAuth,
		String time, UserPrincipal userPrincipal) {
		String sqlWhere="";
		List<String> list=new ArrayList<String>();
		if (StrKit.isNotBlank(serachDataAuth)) {
			sqlWhere += " T.DATA_AUTH=? ";
			list.add(serachDataAuth);
		}else {
			sqlWhere += " T.data_auth in (select dept_id from sy_data_auth where user_id=?) ";
			list.add(userPrincipal.getUserId());
		}
		if (StrKit.isNotBlank(areaId)) {
			list.add(areaId);
			sqlWhere += " AND T.AREA_ID= ? ";
		}	
		String sql="SELECT T.MO_NUMBER, \r\n" + 
				"       T1.PROJECT_NO, \r\n" + 
				"       T3.ITEM_CODE MODEL_CODE, \r\n" + 
				"       T2.MODEL_VER, \r\n" + 
				"       T3.ITEM_NAME, \r\n" + 
				"       T3.ITEM_SPEC, \r\n" +
				"       T.PRODUCT_SIDE, \r\n" +
				"       TO_CHAR(T.ACTUAL_START_TIME, 'yyyy-MM-dd HH:mi:ss') ACTUAL_START_TIME, \r\n" + 
				"       TO_CHAR(T.CREATE_TIME, 'yyyy-MM-dd HH:mi:ss') CREATE_TIME \r\n" +
				"  FROM T_PM_MO_BASE T \r\n" + 
				"  LEFT JOIN T_PM_PROJECT_BASE T1 \r\n" + 
				"    ON T.PROJECT_ID = T1.ID \r\n" + 
				"   AND T.DATA_AUTH = T1.DATA_AUTH \r\n" + 
				"  LEFT JOIN T_CO_BOM T2 \r\n" + 
				"    ON T.MODEL_CODE_ID = T2.ID\r\n" + 
				"  LEFT JOIN T_CO_ITEM T3 \r\n" + 
				"    ON T2.ITEM_CODE_ID = T3.ID\r\n" + 
				"  WHERE  "+sqlWhere;
			if ("1".equals(dateTpye)) {
				sql += " AND TO_CHAR(T.CREATE_TIME, 'yyyy-MM-dd') = ?";
				list.add(time);
			} else if ("2".equals(dateTpye)) {
				sql += " AND T.CREATE_TIME BETWEEN TO_DATE(?, 'YYYY-MM-DD' )  AND TO_DATE( ?, 'YYYY-MM-DD' )";
				list.add(time.split("~")[0]);
				list.add(time.split("~")[1]);
			} else if ("3".equals(dateTpye)) {
				sql += " AND TO_CHAR(T.CREATE_TIME, 'yyyy-MM') = ?";
				list.add(time);
			}
		 List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,list.toArray());    
		 return queryForMapList;
	}

}
