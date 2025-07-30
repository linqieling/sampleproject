package moredev.productionctrl.productioncontrol.wipxraycheck.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.productioncontrol.wipxraycheck.dao.WIPXRAYInfoServiceDao;

@Repository
public class WIPXRAYInfoServiceDaoImpl implements WIPXRAYInfoServiceDao{
	
	
	@Override
	public List<Map<String, Object>> getMoAnadProject(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT T.PRO_SN\r\n" + "  FROM T_WIP_TRACKING T\r\n" + " WHERE SN_RELID = (SELECT SN_RELID\r\n"
				+ "                     FROM T_WIP_TRACKING T\r\n" + "                    WHERE PRO_SN = ?\r\n"
				+ "                      AND DATA_AUTH = ?)";
		return  ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { proSn, dataAuth });
	}
	
	@Override
	public Map<String, Object> getMoAreaSn(String moNumber, String dataAuth) {
		String areaSnSql = "SELECT T.AREA_ID,T.PROJECT_ID FROM T_PM_MO_BASE T WHERE T.MO_NUMBER = ? AND T.DATA_AUTH = ?";
		return ServiceFacade.getDaoSupport().queryForMap(areaSnSql,new Object[] {moNumber,dataAuth});
	}  
	
	@Override
	public String getWorkstationParentSn(String areaSn, String dataAuth) {
		// TODO Auto-generated method stub
		String workstationSql = "SELECT T.PARENT_SN FROM T_CO_AREA T WHERE T.AREA_SN = ? AND T.DATA_AUTH = ?";
		return ServiceFacade.getDaoSupport().queryForObject(workstationSql,new Object[] {areaSn,dataAuth},String.class);
	}
}
