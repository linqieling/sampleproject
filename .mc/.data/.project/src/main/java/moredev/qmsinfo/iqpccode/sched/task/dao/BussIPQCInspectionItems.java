package moredev.qmsinfo.iqpccode.sched.task.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.sdk.ServiceFacade;

public class BussIPQCInspectionItems {

	public static List<Map<String, Object>> getSchemeByDataAuth() {
		// TODO Auto-generated method stub		
		String sql="SELECT T1.ID,\r\n" + 
				"       T1.CREATE_USER,\r\n" + 
				"       T1.DEPT_ID,\r\n" +//增加部门字段 zy 2023.10.09
				"       T1.DATA_AUTH,\r\n" + 
				"       T1.SCHEME_NAME,\r\n" + 
				"       T1.AREA_SN,\r\n" + 
				"       T1.BEFORE_TIME,\r\n" + 
				"       T1.RULE_ID,\r\n" + 
				"       T1.MODEL_CODE_ID \r\n" + 
				"  FROM T_QM_IPQC_SCHEME T1\r\n" + 
				" WHERE T1.DATA_AUTH IN \r\n" + 
				" (SELECT DATA_AUTH FROM T_SYS_PARAMETER_INI WHERE VR_CLASS = 'QM003' AND VR_VALUE = '1')\r\n" + 
				"   AND STATUS = '1'";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql);
		//对这个类中的查询结果转大写键值 zy 2023.10.09
		queryForMapList = ServiceFacade.getDaoSupport().convertMapKey(queryForMapList, MapKeyCaseType.UPPER);
		return queryForMapList;
	}

	public static List<Map<String, Object>> getWorkTimeBySchemeId(String schemeId) {
		// TODO Auto-generated method stub
		String sql="SELECT  T1.BEGIN_TIME,\r\n" + 
				"        T1.END_TIME,\r\n" + 
				"       t1.id\r\n" + 
				"  FROM T_QM_IPQC_SCHEME_TIME T1\r\n" + 
				" WHERE T1.SCHEME_ID = ?";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,schemeId);
		queryForMapList = ServiceFacade.getDaoSupport().convertMapKey(queryForMapList, MapKeyCaseType.UPPER);
		return queryForMapList;
	}

	public static List<Map<String, Object>> getInspectionListBySchemeId(String schemeId, String workTimeId) {
		// TODO Auto-generated method stub
		String sql="SELECT *\r\n" + 
				"  FROM T_QM_IPQC_DOC\r\n" + 
				" WHERE SCHEME_ID = ?\r\n" + 
				"   AND SCHEME_ID_DETAIL = ?";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,schemeId,workTimeId);
		queryForMapList = ServiceFacade.getDaoSupport().convertMapKey(queryForMapList, MapKeyCaseType.UPPER);
		return queryForMapList;
	}

	public static List<Map<String, Object>> getInspectionItemsBySchemeId(String schemeId) {
		// TODO Auto-generated method stub
		String sql="SELECT T1.ITEM_ID\r\n" + 
				"  FROM T_QM_IPQC_SCHEME_ITEM T1\r\n" + 
				"  LEFT JOIN T_QM_IPQC_ITEM T2\r\n" + 
				"    ON T2.ID = T1.ITEM_ID\r\n" + 
				" WHERE T1.SCHEME_ID =?";
		
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,schemeId);
		queryForMapList = ServiceFacade.getDaoSupport().convertMapKey(queryForMapList, MapKeyCaseType.UPPER);
		return queryForMapList;
	}

	public static List<Map<String, Object>> getInspectionPlanByArea(Object object, String areaSn, String modelCodeId) {
		// TODO Auto-generated method stub
		String sql="select ID, RULE_ID\r\n" + 
				"  from T_QM_IPQC_SCHEME\r\n" + 
				" where AREA_SN = ?\r\n" + 
				"   and STATUS ='1'\r\n" + 
				"   and MODEL_CODE_ID = ?\r\n" ;
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,areaSn,modelCodeId);
		queryForMapList = ServiceFacade.getDaoSupport().convertMapKey(queryForMapList, MapKeyCaseType.UPPER);
		return queryForMapList;
	}

}
