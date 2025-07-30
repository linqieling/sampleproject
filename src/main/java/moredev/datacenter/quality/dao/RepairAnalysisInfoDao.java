package moredev.datacenter.quality.dao;

import java.util.List;
import java.util.Map;

import com.alibaba.druid.util.StringUtils;
import com.more.fw.sdk.ServiceFacade;

public class RepairAnalysisInfoDao {
	public static List<Map<String, Object>>  getNCRUnqualifiedReportData(String dataAuth,String top,String areaSn, String beginDate, String endDate) {
		String querySql = "";
		String subsql = "";
		String sql = "";
		String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
		if (beginDate != null && endDate != null) {
			querySql += " AND trunc(T1.REPAIR_TIME) BETWEEN TO_DATE('" + beginDate + "','YYYY-MM-DD HH24:MI:SS') AND  TO_DATE('" + endDate +"','YYYY-MM-DD HH24:MI:SS') ";
		}
		if (!StringUtils.isEmpty(areaSn)) {
			querySql += " AND T1.WORKSTATION_SN = '" + areaSn + "' ";
		}
		
		String groupBy = "  GROUP BY T1.DATA_AUTH, T1.WORKSTATION_ID, T2.GROUP_CODE, T2.EC_POINT ";
		
		subsql = " SELECT COALESCE(MAX(T3.AREA_NAME),' ') AS AREA_NAME,\r\n" + 
				"       COALESCE(MAX(T4.ERROR_NAME),' ') AS ERROR_NAME,\r\n" + 
				"       COALESCE(T2.EC_POINT,' ') AS EC_POINT,\r\n" + 
				"       COALESCE(SUM(NG_QTY),0) AS NG_QTY\r\n" + 
				"  FROM T_WIP_REPAIR T1\r\n" + 
				"  LEFT JOIN T_WIP_ERROR T2\r\n" + 
				"    ON T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"   AND T1.WR_ID = T2.ID\r\n" + 
				"  LEFT JOIN T_CO_AREA T3\r\n" + 
				"    ON T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
				"   AND T1.WORKSTATION_SN = T3.AREA_SN\r\n" + 
				"  LEFT JOIN T_CO_ERROR_CODE T4\r\n" + 
				"    ON T2.DATA_AUTH = T4.DATA_AUTH\r\n" + 
				"   AND T2.ERROR_CODE = T4.ERROR_CODE\r\n" + 
				" WHERE 1 = 1 AND T1.DATA_AUTH = ? ";
		if (!StringUtils.isEmpty(top)) {
			if ("pg".equals(sqlLanguage)) {
				sql = subsql + querySql + groupBy + " ORDER BY NG_QTY DESC limit :top ";
			} else {
				sql = " SELECT AREA_NAME,ERROR_NAME,EC_POINT,NG_QTY FROM (  " + subsql + querySql + groupBy + " ORDER BY NG_QTY DESC )  WHERE ROWNUM <= " + top + " ";
			}
		} else {
			sql = subsql + querySql + groupBy;
		}
		List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(sql,dataAuth);
		return dataList;
	}
}
