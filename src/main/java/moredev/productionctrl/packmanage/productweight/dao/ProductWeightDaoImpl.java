package moredev.productionctrl.packmanage.productweight.dao;

import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;

public class ProductWeightDaoImpl extends BaseDaoImpl implements IProductWeightDao {

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Override
	public Object[] checkSnAct(UserPrincipal userPrincipal, String proSn, String workStationId, String workStationSn) {
		// TODO Auto-generated method stub
		String proc = "P_SC_CHECK_SN_ACT";
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, userPrincipal.getDataAuth());
		inArgIndexValueMap.put(2, proSn);
		inArgIndexValueMap.put(3, workStationId);
		inArgIndexValueMap.put(4, workStationSn);
		inArgIndexValueMap.put(5, userPrincipal.getLoginName());
		inArgIndexValueMap.put(6, userPrincipal.getLocale());
		inArgIndexValueMap.put(7, "");
		inArgIndexValueMap.put(8, "");
		inArgIndexValueMap.put(9, "");
		
		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
	    outIndexTypeMap.put(7, Types.VARCHAR);
	    outIndexTypeMap.put(8, Types.VARCHAR);
	    outIndexTypeMap.put(9, Types.VARCHAR);
	    outIndexTypeMap.put(10, Types.VARCHAR);
	    outIndexTypeMap.put(11, Types.VARCHAR);
	    outIndexTypeMap.put(12, Types.VARCHAR);
	    outIndexTypeMap.put(13, Types.VARCHAR);
	    outIndexTypeMap.put(14, Types.VARCHAR);
		return daoSupport.executeProcedure(proc,inArgIndexValueMap,outIndexTypeMap);
	}

	@Override
	public Map<String, Object> getMoNumByProductSn(UserPrincipal userPrincipal, String moNumber) {
		String sql = "SELECT T1.MO_NUMBER,T4.ITEM_CODE AS MODEL_CODE,T1.MODEL_CODE_ID,T2.WEIGHT,T2.WEIGHT_RANGE FROM T_PM_MO_ONLINE T1  \r\n" + 
				"        INNER JOIN T_CO_MODEL_INFO T2 ON T2.DATA_AUTH = T1.DATA_AUTH \r\n" + 
				"                                      AND T2.IS_DEFAULT='Y'  \r\n" + 
				"                                      AND T2.MODEL_ID = T1.MODEL_CODE_ID\r\n" + 
				"        INNER JOIN T_CO_BOM T3 ON T3.ID = T2.MODEL_ID\r\n" + 
				"        AND T3.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"        INNER JOIN T_CO_ITEM T4 ON T4.ID = T3.ITEM_CODE_ID\r\n" + 
				"        AND T4.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"        WHERE T1.MO_NUMBER = ? AND T1.DATA_AUTH = ?";
		return daoSupport.queryForMap(sql,moNumber,userPrincipal.getDataAuth());
	}

	/**
	 * 使用Object[]的方式可能会出现返回值顺序和存储过程定义的不一致，所以修改为Map方式
	 */
	@Override
	public Map<String,Object> saveSnAct(UserPrincipal userPrincipal, String proSn, String workStationId, String workStationSn,
			String moNumber, String isInput, String nextGroupId) {
		// 构建参数
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", userPrincipal.getDataAuth());
		params.put("M_SN", proSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_EMP", userPrincipal.getLoginName());
		params.put("M_LANG", userPrincipal.getLocale());
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_IS_INPUT", isInput);
		params.put("M_NEXT_GROUP_ID", nextGroupId);
		Map<String, Object> result = daoSupport.executeProcedure("P_SC_SAVE_SN_ACT", params);
		return result;
	}

	@Override
	public List<Map<String, Object>> getPrintLable(String templateId) {
		String sql = "SELECT T.MODEL_FILE,T.LABELCSS,T.SAMPLE_MAP FROM t_co_label_template T where t.id = ?";
		return daoSupport.queryForMapList(sql, new Object[] { templateId });
	}

}
