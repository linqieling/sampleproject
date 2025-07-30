package moredev.productionctrl.technology.materialconfiguration.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.NumberKit;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Repository;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;

import moredev.mesinfo.productionctrl.technology.materiallist.model.entity.CoMaterialTable;
import moredev.productionctrl.technology.materialconfiguration.dao.CoMaterialTableDao;
@Repository
public class CoMaterialTableDaoImpl extends BaseDaoImpl<CoMaterialTable> implements CoMaterialTableDao {
    @Override
    public String queryIdByCode(String code, String id, String dataAuth) {
        String sql = " SELECT ID " + " FROM T_CO_MATERIAL_TABLE " + " WHERE DATA_AUTH= :dataAuth" + " AND IS_VALID= 'Y' "
                + " AND TABLE_NAME=:code ";
        Map<String, String> map = new HashMap<String, String>();
        map.put("code", code);
        map.put("dataAuth", dataAuth);
        if (StrKit.isNotBlank(id)){
            sql += " AND ID != :id ";
            map.put("id",id); 
        }
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,map);
        if (null == queryForMapList || queryForMapList.size() == 0) {
        	//String msg="未有数据";
        	  return  null;
		}
        return StrKit.toString(queryForMapList.get(0).get("ID"));
    }
 
    @Override
	public List<Map<String, Object>> checkOnlyTable(String areaId, String isValid, String dataAuth, String modelCodeId,
			String modelVer, String trackType, String id, String productSide) {
        String sql = " SELECT  T.ID " + " FROM T_CO_MATERIAL_TABLE T " + " LEFT JOIN T_CO_MATERIAL_LINE T1"
                + " ON T.ID = T1.MT_ID " + " WHERE T.DATA_AUTH= ?" + " AND T.MODEL_CODE_ID=? " //+ "	AND T.MODEL_VER=? "
                + " AND T.TRACK_TYPE=? " + " AND T1.AREA_ID=? AND T.PRODUCT_SIDE=? AND T.IS_VALID ='Y'   ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        if (StrKit.isNotBlank(id)){
            sql += " AND T.ID<> ? ";
			return daoSupport.queryForMapList(sql, dataAuth, modelCodeId, trackType, areaId, productSide, id);
        }else {
			return daoSupport.queryForMapList(sql, dataAuth, modelCodeId, trackType, areaId, productSide);
        }
    }

    @Override
    public Map<String, Object> getMtId(String areaId, String trackType, String dataAuth) {
        String sql = " SELECT T.ID,T.TABLE_NAME FROM T_CO_MATERIAL_TABLE T "
                + " LEFT JOIN T_CO_MATERIAL_LINE T1 ON T1.MT_ID = T.ID AND T.DATA_AUTH = T1.DATA_AUTH "
                + " WHERE T1.AREA_ID=? AND T.TRACK_TYPE=? AND T.DATA_AUTH =? AND IS_VALID='Y' ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String,Object>> mapList = daoSupport.queryForMapList(sql,areaId,trackType,dataAuth);
        mapList = daoSupport.convertMapKey(mapList, MapKeyCaseType.UPPER);
        return CollectionUtils.isNotEmpty(mapList)?mapList.get(0): null;
    }

	@Override
	public Map<String, Object> checkBookList(String tableNo, String loadpoint) {
		// TODO Auto-generated method stub
		String sql=" select COUNT(*) AS LISTCOUNT from T_CO_DEVICE_LOADPOINT WHERE TABLE_NO=? AND CDL_LOADPOINT=?";
		 DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	        return daoSupport.queryForMap(sql,
					NumberKit.toInteger(tableNo),
	                
	                loadpoint
	                );
	}

	@Override
	public List<Map<String, Object>> getProSideByProID(String ProID) {
		String sql = "SELECT\r\n" + 
				"    T1.PRODUCT_SIDE,\r\n" + 
				"    T3.VALUE \r\n" + 
				"FROM\r\n" + 
				"    T_CO_MATERIAL_TABLE T1\r\n" + 
				"LEFT JOIN \r\n" + 
				"    T_CO_BOM T2\r\n" + 
				"ON\r\n" + 
				"    T1.MODEL_CODE_ID = T2.ID\r\n" + 
				"LEFT JOIN SY_DICT_VAL T3 ON\r\n" + 
				"    T3.CODE = T1.PRODUCT_SIDE\r\n" + 
				"    AND T3.DICT_CODE = 'PRODUCT_SIDE'\r\n" + 
				"WHERE\r\n" + 
				"    T2.ID = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> res =  daoSupport.queryForMapList(sql, ProID);
		res = daoSupport.convertMapKey(res, MapKeyCaseType.UPPER);
		return res;
	}
}
