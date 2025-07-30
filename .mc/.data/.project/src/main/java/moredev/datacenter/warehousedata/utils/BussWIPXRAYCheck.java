package moredev.datacenter.warehousedata.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

public class BussWIPXRAYCheck {
	public static List getProSnRelIdInfo(String proSn, String dataAuth) {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			List<Map<String,Object>> resultList = new ArrayList<>();
			String sql = "SELECT T.PRO_SN\r\n" + "  FROM T_WIP_TRACKING T\r\n" + " WHERE SN_RELID = (SELECT SN_RELID\r\n"
					+ "                     FROM T_WIP_TRACKING T\r\n" + "                    WHERE PRO_SN = ?\r\n"
					+ "                      AND DATA_AUTH = ?)";
			resultList = daoSupport.queryForMapList(sql, new Object[] { proSn, dataAuth });
			return resultList;
		} catch (Exception e) {
			// TODO: handle exception
			return null;
		}
	}
    public static Map<String, Object> getMoAreaId(String moNumber,String dataAuth){
    	try {
    		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    		Map<String, Object> map = new HashMap<String, Object>();
    		String areaSnSql = "SELECT T.AREA_ID,T.PROJECT_ID FROM T_PM_MO_BASE T WHERE T.MO_NUMBER = ? AND T.DATA_AUTH = ?";
    		map= daoSupport.queryForMap(areaSnSql, new Object[] { moNumber,dataAuth});
    		return map;
		} catch (Exception e) {
			// TODO: handle exception
			return null; 
		}
	}
	public static String getWorkstationParentId(String workstationSn,String dataAuth) {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			Map<String, Object> map = new HashMap<String, Object>();
			String workstationSql = "SELECT T.PARENT_ID FROM T_CO_AREA T WHERE T.AREA_SN = ? AND T.DATA_AUTH = ?";
			map= daoSupport.queryForMap(workstationSql, new Object[] { workstationSn,dataAuth});
			String areaSn = (String)map.get("PARENT_ID");
			return areaSn;
		} catch (Exception e) {
			// TODO: handle exception
			return null;
		}
	}
}
