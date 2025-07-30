package moredev.datacenter.production.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

public class RepairReplaceComponentInfoDao {

	/**
	 * @Description:获取维修替换组件的子表单数据
	 * @param @param  dataAuth
	 * @param @param  proNo
	 * @param @param  userPrincipal
	 * @param @return 参数
	 * @return List<Map<String,Object>> 返回类型
	 * @author chs
	 * @date 2023年3月15日
	 */
	public PagingResult<Map<String, Object>> getQlist(String dataAuth, String proNo, UserPrincipal userPrincipal,
			Pager pager) {
		String querySql = "";
		Map<String, String> map = new HashMap<String, String>();
		PagingResult<Map<String, Object>> qList = null;
		querySql = "select T.*,T8.ITEM_CODE,T8.ITEM_NAME,T8.ITEM_SPEC,T2.VALUE VAL,T3.NAME OPERATION_NAME,\r\n"
				+ "	T4.VALUE ITEM_VAL ,\r\n" + "	T5.VALUE SOURCE_VAL,\r\n" + " T7.KEYP_SN AS REPLACE_SN, "
				+ "	T6.VALUE STEP_VAL,\r\n" + "T9.REPLACE_REASON\r\n" + "from T_WIP_KEYP_INFO T \r\n"
				+ "LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE = 'PRO_CONTROL_TYPE' AND T2.CODE = T.KEYP_TYPE \r\n"
				+ "LEFT JOIN SY_USER T3 ON T3.ID = T.OPERATION_USER AND T3.DATA_AUTH = T.DATA_AUTH \r\n"
				+ "LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE = 'TCEI_ITEM_TYPE' AND T4.CODE = T.ITEM_TYPE\r\n"
				+ "LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE = 'ITEM_SOURCE' AND T5.CODE = T.ITEM_SOURCE\r\n"
				+ "LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE = 'PRODUCT_STEP' AND T6.CODE = T.PRODUCT_STEP\r\n "
				+ "LEFT JOIN T_WIP_KEYP_INFO T7 ON T.REPLACE_ID = T7.ID\r\n"
				+ "LEFT JOIN T_CO_ITEM t8 ON T.ITEM_CODE_ID = T8.id\r\n"
				+ "LEFT JOIN T_WIP_ERROR_KEYP_INFO T9 ON T7.PRO_SN  = T9.PRO_SN ";
		String sqlWhere = " WHERE 1=1 ";
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += " AND t.DATA_AUTH=:dataAuth ";
			map.put("dataAuth", dataAuth);
		} else {
			sqlWhere += " AND t.DATA_AUTH in ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID )  ";
			map.put("USER_ID", userPrincipal.getUserId());
		}
		if (StrKit.isNotBlank(proNo)) {
			sqlWhere += " AND t.PRO_SN=:proNo ";
			map.put("proNo", proNo);
		}
		qList = ServiceFacade.getDaoSupport().pageForMapList(querySql + sqlWhere, pager, map);
		qList = ServiceFacade.getDaoSupport().convertMapKey(qList, MapKeyCaseType.UPPER);
		return qList;
	}

	public static List<Map<String, Object>> getQlistQuery(UserPrincipal userPrincipal) {
		String querySql = "";
		Map<String, String> map = new HashMap<String, String>();
		querySql = "select t.PRO_SN " + "from T_WIP_ERROR  T \r\n";
//				+ "LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE = 'PRO_CONTROL_TYPE' AND T2.CODE = T.KEYP_TYPE \r\n"
//				+ "LEFT JOIN SY_USER T3 ON T3.ID = T.OPERATION_USER AND T3.DATA_AUTH = T.DATA_AUTH \r\n"
//				+ "LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE = 'TCEI_ITEM_TYPE' AND T4.CODE = T.ITEM_TYPE\r\n"
//				+ "LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE = 'ITEM_SOURCE' AND T5.CODE = T.ITEM_SOURCE\r\n"
//				+ "LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE = 'PRODUCT_STEP' AND T6.CODE = T.PRODUCT_STEP\r\n "
//				+ "LEFT JOIN T_WIP_KEYP_INFO T7 ON T.REPLACE_ID = T7.ID   "
//				+ "LEFT JOIN T_CO_ITEM t8 ON T.ITEM_CODE_ID = T8.id";
		String sqlWhere = " WHERE 1=1 ";
		sqlWhere += " AND t.DATA_AUTH in ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID )  "
				+ " AND EXISTS (SELECT 1 FROM T_WIP_KEYP_INFO T2 WHERE T.PRO_SN = T2.PRO_SN  AND T2.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = :USER_ID)"
				+ ") ";
		map.put("USER_ID", userPrincipal.getUserId());
		//map.put("DATA_AUTH", userPrincipal.getDataAuth());
		List<Map<String, Object>> qList = ServiceFacade.getDaoSupport().queryForMapList(querySql + sqlWhere, map);
		qList = ServiceFacade.getDaoSupport().convertMapKey(qList, MapKeyCaseType.UPPER);
		return qList;
	}
}
