package moredev.datacenter.production.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.production.dao.IWipErrorDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;

@Repository
public class WipErrorDaoImpl implements IWipErrorDao{


	@Override
	public List<Map<String, Object>> getWipErrorBySome(String sId, String sCode, String sMoNumber, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT\r\n" + 
				"	T1.ID,\r\n" + 
				"	T1.EC_POINT,\r\n" + 
				"	T1.EC_POINT_QTY,\r\n" + 
				"	T3.ITEM_CODE,\r\n" + 
				"	T3.ITEM_NAME,\r\n" + 
				"	T3.ITEM_SPEC\r\n" + 
				"FROM\r\n" + 
				"	T_WIP_ERROR T1\r\n" + 
				"	LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
				"		AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"	LEFT JOIN T_CO_BOM T5 ON T5.ID = T2.MODEL_CODE_ID \r\n" + 
				"	LEFT JOIN T_CO_ITEM T3 ON T5.ITEM_CODE_ID = T3.ID\r\n" + 
				"	LEFT JOIN T_CO_CALENDAR_WORKTIME T4 ON T4.WORK_CLASS = (\r\n" + 
				"			SELECT WORK_CLASS FROM T_MID_GROUP_STATISTIC \r\n" + 
				"			WHERE ID = ?\r\n" + 
				"		)\r\n" +
				"   WHERE \r\n"+
				"	T1.MO_NUMBER = ? \r\n" + 
				"	AND T1.GROUP_CODE = ? \r\n" + 
				"	AND T1.TEST_TIME BETWEEN T4.WORK_BEGIN\r\n" + 
				"		AND T4.WORK_END\r\n";
		List<Map<String, Object>> res = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[]{sId,sMoNumber,sCode});
		return res;
	}

}
