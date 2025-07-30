package moredev.mesinfo.productionplan.productiontasks.dao.impl;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.mesinfo.productionplan.productiontasks.dao.MaterialOnlineDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: MaterialOnlineDaoImpl //类名
 * @Description: 制令单在线料站表dao接口实现类 //描述
 * @Authour: fxy
 * @Data: 2023/3/30 16:29
 */  
@Repository
public class MaterialOnlineDaoImpl extends BaseDaoImpl<CoMaterialOnline> implements MaterialOnlineDao {
    @Override
    public Map<String, Object> getBomCodeVer(String dataId) {
        String sql = " SELECT T2.MODEL_CODE_ID, T2.MODEL_VER, T2.PROJECT_ID, T1.ITEM_CODE_ID\n" +
                "  FROM T_CO_MATERIAL_ONLINE T1\n" +
                "  LEFT JOIN T_PM_MO_ONLINE T2\n" +
                "    ON T2.MO_NUMBER = T1.MO_NUMBER\n" +
                "   AND T2.TRACK_TYPE = T1.TRACK_TYPE\n" +
                "   AND T2.DATA_AUTH = T1.DATA_AUTH\n" +
                " WHERE T1.ID = :dataId";
        Map map = new HashMap<>();
        map.put("dataId",dataId);
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        map = daoSupport.queryForMap(sql,map);
        return MapUtils.isNotEmpty(map)?map:MapUtils.EMPTY_MAP;
    }
    
    @Override
    public List getEditBomDetailReplace(String modelCodeId, String modelVer, String projectId, String itemCodeId, String dataAuth) {
        String sql = "SELECT T3.REPLACE_ITEM_ID, T4.ITEM_NAME, T4.ITEM_SPEC,T3.ID BOM_ID,T4.ITEM_CODE\n" +
                "  FROM (SELECT T.ID,T.REPLACE_ITEM_ID, T.DATA_AUTH\n" +
                "          FROM T_CO_ITEM_REPLACE T\n" +
                "         WHERE T.MAIN_ITEM_ID =:itemCodeId\n" +
                "           AND T.REPLACE_TYPE = '0'\n" +
                "           AND T.IS_VALID = 'Y'\n" +
                "           AND T.DATA_AUTH = :dataAuth\n" +
                "        UNION\n" +
                "        SELECT T1.ID,T1.REPLACE_ITEM_ID, T1.DATA_AUTH\n" +
                "          FROM T_CO_ITEM_REPLACE T1\n" +
                "         WHERE T1.MAIN_ITEM_ID =:itemCodeId\n" +
                "           AND T1.MODEL_CODE_ID = :modelCodeId\n" +
                "           AND T1.MODEL_VER = :modelVer\n" +
                "           AND T1.REPLACE_TYPE = '2'\n" +
                "           AND T1.IS_VALID = 'Y'\n" +
                "           AND T1.DATA_AUTH =:dataAuth\n" +
                "        UNION\n" +
                "        SELECT T2.ID,T2.REPLACE_ITEM_ID, T2.DATA_AUTH\n" +
                "          FROM T_CO_ITEM_REPLACE T2\n" +
                "         WHERE T2.MAIN_ITEM_ID= :itemCodeId\n" +
                "         AND T2.PROJECT_ID = :projectId\n" +
                "           AND T2.REPLACE_TYPE = '1'\n" +
                "           AND T2.IS_VALID = 'Y'\n" +
                "           AND T2.DATA_AUTH =:dataAuth) T3\n" +
                "  LEFT JOIN T_CO_ITEM T4\n" +
                "    ON T3.REPLACE_ITEM_ID = T4.ID\n" +
                "   AND T3.DATA_AUTH = T4.DATA_AUTH";
        Map map = new HashMap<>();
        map.put("modelCodeId",modelCodeId);
        map.put("modelVer",modelVer);
        map.put("projectId",projectId);
        map.put("itemCodeId",itemCodeId);
        map.put("dataAuth",dataAuth);
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List list = daoSupport.queryForMapList(sql,map);
        daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
        return CollectionUtils.isEmpty(list)?ListUtils.EMPTY_LIST: list;
    }

    @Override
    public int checkTableOnline(String areaId, String deviceSeq, String tableNo, String loadPoint, String chanelSn, String dataAuth) {
        String sql = " SELECT 1 " + " FROM T_CO_MATERIAL_ONLINE T "
                + " WHERE T.AREA_ID =?   AND T.DEVICE_SEQ=? AND T.TABLE_NO=? "
                + "  AND T.LOADPOINT=? AND T.CHANEL_SN=? AND T.DATA_AUTH=?  ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List list = daoSupport.queryForMapList(sql,areaId, deviceSeq, tableNo, loadPoint, chanelSn, dataAuth);
        return CollectionUtils.isNotEmpty(list)?list.size():0;
    }

    @Override
    public int checkPointLocation(String pointLocation, String dataAuth, String itemCodeId, String areaId, String moNumber) {
    	//2024.4.26 hesh 修复bug编号 38527
        String sql = " SELECT 1  FROM T_CO_MATERIAL_ONLINE T "
                + " WHERE instr(T.POINT_LOCATION,?,1,1) > 0 AND T.DATA_AUTH=? AND ITEM_CODE_ID <> ? AND AREA_ID = ? AND COALESCE(T.MO_NUMBER,'0') = ? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List list = daoSupport.queryForMapList(sql,pointLocation, dataAuth, itemCodeId, areaId, StrKit.isBlank(moNumber) ? "0" : moNumber);
        return CollectionUtils.isNotEmpty(list)?list.size():0;
    }
}
