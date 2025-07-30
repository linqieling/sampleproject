package moredev.productionctrl.productioncontrol.repairmanage.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.productionctrl.productioncontrol.repairmanage.dao.WipDetailDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipDetail;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: WipDetailDaoImpl //类名
 * @Description: WipDetailDao接口实现类 //描述
 * @Authour: fxy
 * @Data: 2023/4/10 15:12
 */
@Repository
public class WipDetailDaoImpl extends BaseDaoImpl<WipDetail> implements WipDetailDao {
    @Override
    public List<Map<String, Object>> getProcesses(String proSn, String dataAuth) {
        String sql = " SELECT T.GROUP_CODE as 工序 ,T6.GROUP_NAME AS 工序名称 ,T.WORK_STATIONSN 工作中心, \n" +
                "            T.WORK_STATIONNAME AS 工作中心名称 ,T4.AREA_SN AS 线别 ,T4.AREA_NAME AS 线别名称,\n" +
                "            A.VALUE AS 标志,T.MO_NUMBER AS 制令单号 ,T10.PROJECT_NO AS 工单号, \n" +
                "            T9.ITEM_CODE AS 产品料号,T7.NAME AS 作业员, \n" +
                "            TO_CHAR(t.IN_TIME,'yyyy-MM-dd hh24:mi:ss') as 过站时间 \n" +
                "   FROM T_WIP_DETAIL T\n" +
                "  LEFT JOIN T_CO_AREA T3\n" +
                "    ON T3.ID = T.WORK_STATIONID\n" +
                "   AND T3.DATA_AUTH = T.DATA_AUTH\n" +
                "  LEFT JOIN T_CO_AREA T4\n" +
                "    ON T3.PARENT_ID = T4.ID\n" +
                "   AND T4.DATA_AUTH = T3.DATA_AUTH\n" +
                "  LEFT JOIN T_CO_GROUP T6\n" +
                "    ON T6.GROUP_CODE = T.GROUP_CODE\n" +
                "   AND T6.DATA_AUTH = T.DATA_AUTH\n" +
                "  LEFT JOIN SY_USER T7\n" +
                "    ON T7.ID = T.OPERATOR\n" +
                "  LEFT JOIN SY_DICT_VAL A\n" +
                "    ON A.CODE = T.ERROR_FLAG\n" +
                "   AND A.DICT_CODE = 'ERROR_FLAG'\n" +
                "  LEFT JOIN T_CO_BOM T8\n" +
                "    ON T8.ID = T.MODEL_CODE_ID\n" +
                "  LEFT JOIN T_CO_ITEM T9\n" +
                "    ON T8.ITEM_CODE_ID = T9.ID\n" +
                "\t\tLEFT JOIN T_PM_PROJECT_BASE T10\n" +
                "\t\tON T10.ID=T.PROJECT_ID\n" +
                " WHERE T.PRO_SN =:proSn  AND T.DATA_AUTH=:dataAuth ORDER BY T.IN_TIME ASC ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("proSn",proSn);
        paramMap.put("dataAuth",dataAuth);
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql,paramMap);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }

    @Override
    public List<Map<String, Object>> getDevice(String proSn, String dataAuth) {
        String sql = "SELECT  T5.DEVICE_SN as 设备编码,T5.DEVICE_NAME as 设备名称,T1.WORK_STATIONNAME as 工作中心名称,\n" +
                "T1.WORK_STATIONSN as 工作中心,T3.AREA_NAME as 线别名称,T3.AREA_SN as 线别,\n" +
                "to_char(T1.IN_TIME,'yyyy-MM-dd hh24:mi:ss') as 过站时间\n" +
                "FROM T_WIP_DETAIL T1\n" +
                "LEFT JOIN T_CO_AREA t2 ON T2.ID = T1.WORK_STATIONID AND T2.DATA_AUTH= T1.DATA_AUTH\n" +
                "LEFT JOIN T_CO_AREA t3 ON T3.AREA_SN = T2.PARENT_SN AND T3.DATA_AUTH= T1.DATA_AUTH\n" +
                "LEFT JOIN T_CO_AREA_DEVICE T4 ON  T1.WORK_STATIONID =  T4.AREA_ID\n" +
                "LEFT JOIN T_CO_DEVICE T5 ON T4.DEVICE_ID = T5.ID\n" +
                "WHERE T1.PRO_SN =:proSn AND T1.DATA_AUTH =:dataAuth AND T5.DEVICE_SN IS NOT NULL";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("proSn",proSn);
        paramMap.put("dataAuth",dataAuth);
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql,paramMap);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }
}
