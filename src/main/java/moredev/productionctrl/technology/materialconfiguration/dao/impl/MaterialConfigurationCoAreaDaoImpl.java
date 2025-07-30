package moredev.productionctrl.technology.materialconfiguration.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.NumberKit;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.springframework.stereotype.Repository;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.productionctrl.technology.materialconfiguration.dao.MaterialConfigurationCoAreaDao;

@Repository
public class MaterialConfigurationCoAreaDaoImpl extends BaseDaoImpl<CoArea> implements MaterialConfigurationCoAreaDao {
    @Override
    public List<Map<String, Object>> getAreaInfoAndVerifyData(String areaSn, String dataAuth, String isValid, String cheskSn) {
        String sql = " SELECT 1 " + " FROM T_CO_AREA T1 " + " LEFT JOIN T_CO_AREA_DEVICE T2 "
                + " ON T1.DATA_AUTH = T2.DATA_AUTH " + " AND T1.ID=T2.AREA_ID "
                + " LEFT JOIN T_CO_DEVICE T3 ON T2.DEVICE_ID=T3.ID " + " WHERE T1.DATA_AUTH = :dataAuth "
                + " AND T1.PARENT_SN =:areaSn " + " AND T1.IS_VALID=:isValid " + " AND  EXISTS  ( " + " SELECT 1 "
                + " FROM T_CO_AREA T1 " + " LEFT JOIN T_CO_AREA_DEVICE T2 " + " ON T1.DATA_AUTH = T2.DATA_AUTH "
                + " AND T1.ID=T2.AREA_ID " + " LEFT JOIN T_CO_DEVICE A ON T2.DEVICE_ID=A.ID "
                + " WHERE T1.DATA_AUTH = :dataAuth " + " AND T1.PARENT_SN = :cheskSn " + " AND T1.IS_VALID=:isValid "
                + " AND t3.DEVICE_TYPE=A.DEVICE_TYPE "
                + " ) ";
        Map<String, String> map = new HashMap<String, String>();
        map.put("areaSn", areaSn);
        map.put("dataAuth", dataAuth); 
        map.put("isValid", isValid); 
        map.put("cheskSn", cheskSn);
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();

        return daoSupport.queryForMapList(sql,map);
    }
 
    @Override
    public String getAreaSnById(String areaId, String dataAuth) {
        String sql = "SELECT AREA_SN FROM T_CO_AREA WHERE ID = :areaId AND DATA_AUTH = :dataAuth ";
        Map<String, String> map = new HashMap<String, String>();
        map.put("areaId", areaId);
        map.put("dataAuth", dataAuth);
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        return StrKit.toString(daoSupport.queryForMapList(sql,map).get(0).get("AREA_SN"));
    }
 
    @Override
    public List<Map<String, Object>> getDeviceType(String areaSn, String dataAuth, String isValid) {
        String sql = " SELECT distinct T4.DEVICE_TYPE ,T4.DEVICE_NAME " + " FROM T_CO_AREA T1 "
                + " LEFT JOIN T_CO_AREA_DEVICE T2 " + " ON T1.DATA_AUTH = T2.DATA_AUTH " + " AND T1.ID=T2.AREA_ID "
                + " LEFT JOIN T_CO_DEVICE T3 ON T2.DEVICE_ID=T3.ID "
                + " LEFT JOIN T_CO_DEVICE_TYPE T4 ON T4.DEVICE_TYPE = T3.DEVICE_TYPE "
                + " AND T4.DATA_AUTH = T3.DATA_AUTH " + " WHERE T1.DATA_AUTH = :dataAuth " + " AND T1.PARENT_SN = :areaSn "
                + " AND T1.IS_VALID= :isValid ";
        Map<String, String> map = new HashMap<String, String>();
        map.put("areaSn", areaSn);
        map.put("dataAuth", dataAuth);
        map.put("isValid", isValid);
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        return daoSupport.queryForMapList(sql,map);
    }
 
    @Override
    public Map<String, Object> checkDeviceBookList(String areaSn, String deviceSeq, String tableNo, String loadpoint, String dataAuth) {
    	 String sql = "SELECT COUNT(*) AS LISTCOUNT\r\n" + 
    	 		"  FROM T_CO_AREA T1\r\n" + 
    	 		"  LEFT JOIN T_CO_AREA_DEVICE T2\r\n" + 
    	 		"    ON T2.AREA_ID = T1.ID\r\n" + 
    	 		"  LEFT JOIN T_CO_DEVICE_LOADPOINT T3\r\n" + 
    	 		"    ON T3.DEVICE_ID = T2.DEVICE_ID\r\n" + 
    	 		" WHERE T1.PARENT_ID = ?\r\n" + 
    	 		"   AND T2.DEVICE_SEQ = ?\r\n" + 
    	 		"   AND T3.TABLE_NO = ?\r\n" +
				"   AND T3.CDL_LOADPOINT = ?\r\n";
         DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        return daoSupport.queryForMap(sql, areaSn,
                StrKit.toInt(deviceSeq,0),
                NumberKit.toInteger(tableNo),
				loadpoint);
    }

    @Override
    public List<Map<String, Object>> getAreaList(String areaType, String trackVal, String dataAuth) {
        String sql = "";
        // 加入了阶别，名称 的排序 lh
        /*if (trackVal.equals("Y")) {
            sql = " SELECT T.ID AS VALUE,T.AREA_SN AS LABEL "
                    + " FROM T_CO_AREA T "
                    + " WHERE T.AREA_TYPE=? AND T.DATA_AUTH=? AND T.IS_TWO_TRACK=? \r\n"
                    + " ORDER BY T.PRODUCT_STEP,T.AREA_NAME";
        } else {
            sql = " SELECT T.ID AS VALUE,T.AREA_SN AS LABEL "
                    + " FROM T_CO_AREA T "
                    + " WHERE T.AREA_TYPE=? AND T.DATA_AUTH=? AND T.TRACK_TYPE=? \r\n"
                    + " ORDER BY T.PRODUCT_STEP,T.AREA_NAME";
        }*/
        sql = " SELECT T.ID AS VALUE,T.AREA_SN AS LABEL "
                + " FROM T_CO_AREA T "
                + " WHERE T.AREA_TYPE=? AND T.DATA_AUTH=? \r\n"
                + " ORDER BY T.PRODUCT_STEP,T.AREA_NAME";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        //List<Map<String,Object>> list = daoSupport.queryForMapList(sql,areaType,dataAuth,trackVal);
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql,areaType,dataAuth);
        return !CollectionUtils.isEmpty(list)? list:ListUtils.EMPTY_LIST;
    }
}
