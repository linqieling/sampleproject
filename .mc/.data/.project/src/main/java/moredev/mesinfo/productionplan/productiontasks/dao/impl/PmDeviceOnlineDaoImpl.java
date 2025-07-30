package moredev.mesinfo.productionplan.productiontasks.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.mesinfo.productionplan.productiontasks.dao.PmDeviceOnlineDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmDeviceOnline;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: PmDeviceOnlineDaoImpl //类名
 * @Description: 在线设备表Dao实现类 //描述
 * @Authour: fxy
 * @Data: 2023/4/4 19:43
 */
@Repository
public class PmDeviceOnlineDaoImpl extends BaseDaoImpl<PmDeviceOnline> implements PmDeviceOnlineDao {
    @Override
    public int checkDeviceTable(String areaId, String deviceSeq, String tableNo, String dataAuth) {
        String sql = " SELECT count(1) FROM T_PM_DEVICE_ONLINE T " + " INNER JOIN T_CO_DEVICE_LOADPOINT A "
                + " ON T.DEVICE_ID=A.DEVICE_ID AND T.DATA_AUTH=A.DATA_AUTH " + " WHERE T.AREA_ID=?  AND T.DEVICE_SEQ=? "
                + " AND A.TABLE_NO=?  AND T.DATA_AUTH=?  ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql, areaId, NumberKit.toInteger(deviceSeq), NumberKit.toInteger(tableNo), dataAuth);
        return CollectionUtils.isNotEmpty(list) ? list.size() : 0;
    }

    @Override
    public List<Map<String, Object>> checkLoadPoint(String areaId, String deviceSeq, String tableNo, String loadPoint, String dataAuth) {
        //2024.4.24 hesh 修复bug 38704 在线料表保存失败
        String sql = " SELECT T.DEVICE_ID,T.TRACK_TYPE " + " FROM T_PM_DEVICE_ONLINE T  "
                + " INNER JOIN T_CO_DEVICE_LOADPOINT A  " + " ON T.DEVICE_ID=A.DEVICE_ID AND T.DATA_AUTH=A.DATA_AUTH "
                + " WHERE T.AREA_ID=? AND T.DEVICE_SEQ=? " + " AND A.TABLE_NO=? AND CASE WHEN A.LOADPOINT IS NULL THEN CAST(A.CDL_LOADPOINT AS INT) ELSE A.LOADPOINT END=?  AND T.DATA_AUTH=? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql, areaId, NumberKit.toInteger(deviceSeq), NumberKit.toInteger(tableNo), NumberKit.toInteger(loadPoint), dataAuth);
        return CollectionUtils.isNotEmpty(list) ? list : ListUtils.EMPTY_LIST;
    }

    @Override
    public Map<String, Object> getMoNumberInfo(String areaId, String deviceSeq, String dataAuth) {
        String sql = " SELECT T.MO_NUMBER, T1.PROJECT_ID, T1.MODEL_CODE_ID, T1.PRODUCT_SIDE "
                + " FROM T_PM_DEVICE_ONLINE T " + " LEFT JOIN T_PM_MO_ONLINE T1 "
                + " ON T.TRACK_TYPE=T.TRACK_TYPE AND T.MO_NUMBER=T1.MO_NUMBER "
                + " AND T.AREA_ID=T1.AREA_ID AND T.DATA_AUTH =T1.DATA_AUTH "
                + " WHERE T.AREA_ID = ? AND T.DEVICE_SEQ = ? AND T.DATA_AUTH=?  ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String, Object>> mapList = daoSupport.queryForMapList(sql, areaId, NumberKit.toInteger(deviceSeq), dataAuth);
        return CollectionUtils.isNotEmpty(mapList) ? mapList.get(0) : null;
    }

    @Override
    public void delDeviceOnline(String dataAuth) {
        String sql = "DELETE FROM T_PM_DEVICE_ONLINE WHERE DEVICE_ID IN( \r\n"
                + "            select t.DEVICE_ID from T_PM_DEVICE_ONLINE t WHERE NOT EXISTS \r\n"
                + "            (SELECT 1 FROM T_CO_MATERIAL_ONLINE a WHERE a.area_sn=t.area_sn AND a.device_seq=t.device_seq))\r\n"
                + "              AND DATA_AUTH=? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        daoSupport.executeSQL(sql);
    }

    @Override
    public String getDeviceType(String areaId, String deviceSeq, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT\n" +
                "\tT2.DEVICE_TYPE \n" +
                "FROM\n" +
                "\tT_PM_DEVICE_ONLINE T1\n" +
                "\tINNER JOIN T_CO_DEVICE T2 ON T1.DEVICE_ID = T2.\n" +
                "\tID INNER JOIN T_CO_AREA_DEVICE T3 ON T1.DEVICE_ID = T3.DEVICE_ID\n" +
                "\tINNER JOIN T_CO_AREA T4 ON T3.AREA_ID = T4.ID \n" +
                "\tAND T1.TRACK_TYPE = T4.TRACK_TYPE\n" +
                "\tINNER JOIN T_CO_GROUP T5 ON T5.GROUP_CODE = T4.GROUP_CODE \n" +
                "\tAND T5.DATA_AUTH = T4.DATA_AUTH \n" +
                "WHERE\n" +
                "\t1 = 1 \n" +
                "\tAND T4.PARENT_ID = ? \n" +
                "\tAND T1.DEVICE_SEQ = ? \n" +
                "\tAND T1.DATA_AUTH = ? \n" +
                "\tAND T4.AREA_TYPE = '2' \n" +
                "\tAND T5.GROUP_TYPE = '6'";
        List<Map<String, Object>> mapList = daoSupport.queryForMapList(sql, areaId, NumberKit.toInteger(deviceSeq), dataAuth);
        return CollectionUtils.isNotEmpty(mapList) ? MapKit.getStr(MapKit.convertMapKey(mapList.get(0), MapKeyCaseEnum.UPPER), "DEVICE_TYPE") : null;
    }
}
