package moredev.datacenter.quality.dao;

import java.util.List;
import java.util.Map;

import com.alibaba.druid.util.StringUtils;
import com.more.fw.sdk.ServiceFacade;

public class QueryBadListDao {

	public static List<Map<String, Object>> getBadList(String dataAuth,String errorCode,String groupCode, String beginDate, String endDate) {
		String querySql = "";
		querySql = " select MAX(t1.id) AS ID,\r\n" + "       T1.DATA_AUTH,MAX(t4.name) AS NAME2, \r\n"
				+ "       t1.group_code AS group_code_ORIGINAL,\r\n" + "       MAX(t3.group_name) AS group_code,\r\n"
				+ "       t1.error_code AS error_code_ORIGINAL,\r\n" + "       MAX(t2.error_name) AS error_code,\r\n"
				+ "       t1.ec_point,\r\n" + "       sum(t1.ng_qty) AS ng_qty,\r\n"
				+ "       sum(t1.EC_POINT_QTY) AS EC_POINT_QTY\r\n" + "  from T_WIP_ERROR t1\r\n"
				+ "  left join T_CO_ERROR_CODE t2\r\n" + "    on t1.data_auth = t2.data_auth\r\n"
				+ "   and t1.error_code = t2.error_code\r\n" + "  left join T_CO_GROUP t3\r\n"
				+ "    on t1.data_auth = t3.data_auth\r\n" + "   and t1.group_code = t3.group_code\r\n"
				+ "  left join SY_DEPT T4\r\n" + "    ON T4.ID = T1.DATA_AUTH WHERE 1=1 ";
		String sqlWhere = "";
		if (!StringUtils.isEmpty(errorCode)) {
			sqlWhere += " AND T1.ERROR_CODE = '" + errorCode + "'";
		}
		if (!StringUtils.isEmpty(groupCode)) {
			sqlWhere += " AND T1.GROUP_CODE = '" + groupCode + "'";
		}
		if (!StringUtils.isEmpty(dataAuth)) {
			sqlWhere += " AND t1.DATA_AUTH= '" + dataAuth + "'";
		}
		if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
			sqlWhere += " AND T1.TEST_TIME BETWEEN TO_DATE('" + beginDate + "','YYYY-MM-DD HH24:MI:SS') AND  TO_DATE('" + endDate + "','YYYY-MM-DD HH24:MI:SS') ";
		}
		String groupBy = " group by T1.DATA_AUTH, t1.ec_point, t1.error_code, t1.group_code ";
		String sql = querySql + sqlWhere + groupBy;
		List<Map<String, Object>> qList = ServiceFacade.getDaoSupport().queryForMapList(sql);
		return qList;
	}
	
	public static List<Map<String, Object>> getBadDetailList(String dataAuth,String errorCode,String groupCode, String ecPoint, String beginDate, String endDate) {
		String querySql = " select t1.PRO_SN,\r\n" + "       t1.MO_NUMBER,\r\n" + "       t2.AREA_NAME,\r\n"
				+ "       t1.EC_POINT_QTY,\r\n" + "       t1.NG_QTY,\r\n"
				+ "       to_char(t1.TEST_TIME, 'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME\r\n" + "  from T_WIP_ERROR t1\r\n"
				+ "  left join t_co_area t2\r\n" + "    on t1.data_auth = t2.data_auth\r\n"
				+ "   and t1.WORK_STATIONID = t2.id\r\n" + " WHERE 1 = 1 ";

		if (!StringUtils.isEmpty(dataAuth)) {
			querySql += " AND t1.DATA_AUTH= '" + dataAuth + "' ";
		}
		if (!StringUtils.isEmpty(groupCode)) {
			querySql += " AND t1.GROUP_CODE= '" + groupCode + "' ";
		}
		if (!StringUtils.isEmpty(errorCode)) {
			querySql += " AND t1.ERROR_CODE= '" + errorCode + "' ";
		}
		if (!StringUtils.isEmpty(ecPoint)) {
			querySql += " AND t1.EC_POINT='" + ecPoint + "' ";
		}
		if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
			querySql += " AND T1.TEST_TIME BETWEEN TO_DATE('" + beginDate + "','YYYY-MM-DD HH24:MI:SS') AND  TO_DATE('" + endDate + "','YYYY-MM-DD HH24:MI:SS') ";
		}
		List<Map<String, Object>> qList = ServiceFacade.getDaoSupport().queryForMapList(querySql);
		return qList;
	}
}
