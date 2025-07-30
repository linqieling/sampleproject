package moredev.productionctrl.technology.materialconfiguration.dao.impl;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.mes.common.utils.file.FileUtil;
import moredev.productionctrl.technology.materialconfiguration.dao.MaterialCoBomDao;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class MaterialCoBomDaoImpl extends BaseDaoImpl<CoBom> implements MaterialCoBomDao {

    @Override
    public List<Map<String, Object>> checkBomInfo(String modelCodeId, String bomVer, String dataAuth) {
        String sql = "SELECT T1.id " + " FROM T_CO_BOM T " + " LEFT JOIN T_CO_BOM_DETAIL T1 " + " ON T.ID = T1.BOM_ID "
                + " WHERE T.id = ? " + " AND T.MODEL_VER=? " + " AND T.DATA_AUTH=? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        return daoSupport.queryForMapList(sql,modelCodeId,bomVer,dataAuth);
    }
   
    @Override
    public int checkBomItem(String modelCodeId, String bomVer, String itemCode, String pointLocation, String dataAuth) {
        String dbtype = FileUtil.getDBType();
        String sql = "";
        //2024.6.3 hesh 修复bug编号39182
        if (dbtype.equals("pg")) {
            sql = "SELECT 1 " + " FROM T_CO_BOM T " + " LEFT JOIN T_CO_BOM_DETAIL T1 " + " ON T.ID = T1.BOM_ID "
            		+ " LEFT JOIN T_CO_ITEM T2 on T1.ITEM_CODE_ID = T2.ID  "
                    + " WHERE T.id = ? " + " AND T.MODEL_VER=? " + " AND T.DATA_AUTH=? "
                    + " AND T2.ITEM_CODE=? "
                    + " AND (instr(T1.POINT_LOCATION,?,1,1)>0 OR coalesce(T1.POINT_LOCATION ::text, '') = '')  ";
        } else {
            sql = "SELECT 1 " + " FROM T_CO_BOM T " + " LEFT JOIN T_CO_BOM_DETAIL T1 " + " ON T.ID = T1.BOM_ID "
            		+ " LEFT JOIN T_CO_ITEM T2 on T1.ITEM_CODE_ID = T2.ID  "
                    + " WHERE T.id = ? " + " AND T.MODEL_VER=? " + " AND T.DATA_AUTH=? "
                    + " AND T1.ITEM_CODE=? "
                    + " AND (dbms_lob.instr(T1.POINT_LOCATION,?,1,1)>0 OR T1.POINT_LOCATION IS NULL )  ";
        }
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql, modelCodeId, bomVer, dataAuth, itemCode, pointLocation);
        return CollectionUtils.isNotEmpty(list)?list.size():0;
    }
 
    @Override
    public int checkBomItem(String modelCode, String isValid, String itemCode, String dataAuth) {
        String sql = "SELECT 1 " + " FROM T_CO_BOM T " + " LEFT JOIN T_CO_BOM_DETAIL T1 " + " ON T.ID = T1.BOM_ID "
                + " WHERE T.MODEL_CODE = ? " + " AND T.DATA_AUTH=? " + " AND T1.ITEM_CODE=? " + " AND T.IS_VALID=?  ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List list = daoSupport.queryForMapList("sql",modelCode, dataAuth, itemCode, isValid);
        return CollectionUtils.isNotEmpty(list)?list.size():0;
    }
}
