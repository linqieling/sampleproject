package moredev.datacenter.production.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.datacenter.production.dao.WipStationItemDao;
import moredev.datacenter.production.model.entity.WipStationItem;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
 
/**
 * @ClassName: WipStationItemDaoItem //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/10 17:09
 */
@Repository
public class WipStationItemDaoImpl extends BaseDaoImpl<WipStationItem> implements WipStationItemDao {
    @Override
    public List<Map<String, Object>> getItemTable(String[] proSns, String dataAuth) {
        String sql = "SELECT  T2.ITEM_SN as 物料SN,A.VALUE AS 物料类型,T.MO_NUMBER as 制令单,T11.ITEM_CODE as 产品料号,  \n" +
                "         B.VALUE AS 加工面,T5.AREA_NAME as 线别,T6.AREA_NAME as 工作中心,T9.ITEM_CODE as 料号, \n" +
                "        T.ITEM_LOT as 批次,T.ITEM_QTY as 数量 , T.POINT_LOCATION as 点位,\n" +
                "        T.POINT_QTY as 点位,T8.SUPPLIER_NAME as 供应商,K.NAME as 作业员, \n" +
                "        TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:MI:SS') AS 作业时间 , \n" +
                "        T4.VALUE AS 生产阶别 \n" +
                " FROM T_WIP_STATION_ITEM T \n" +
                " LEFT JOIN T_WIP_TRACE_MO_ITEM T1 \n" +
                " ON T.MO_NUMBER=T1.MO_NUMBER AND T.DATA_AUTH=T1.DATA_AUTH \n" +
                " AND T.ITEM_SN = T1.ITEM_SN \n" +
                " LEFT JOIN T_WIP_ITEM_TRACE_INFO T2  \n" +
                " ON T1.MO_NUMBER=T2.MO_NUMBER AND T1.DATA_AUTH=T2.DATA_AUTH AND T2.WORKSTATION_ID = T1.WORKSTATION_ID  \n" +
                " and t1.ITEM_SN = t2.ITEM_SN \n" +
                " LEFT JOIN T_PM_MO_BASE T3 \n" +
                " ON T3.MO_NUMBER = T1.MO_NUMBER AND T1.DATA_AUTH=T3.DATA_AUTH  \n" +
                " LEFT JOIN SY_DICT_VAL B  \n" +
                " ON B.CODE = T3.PRODUCT_SIDE AND B.DICT_CODE = 'PRODUCT_SIDE' \n" +
                " LEFT JOIN SY_DICT_VAL T4 \n" +
                " ON T4.CODE = T3.PRODUCT_STEP  AND T4.DICT_CODE = 'PRODUCT_STEP' \n" +
                " LEFT JOIN SY_DICT_VAL A \n" +
                " ON A.CODE = T.ITEM_TYPE AND A.DICT_CODE='TCEI_ITEM_TYPE' \n" +
                " LEFT JOIN SY_USER K ON K.LOGIN_NAME=T.CREATE_USER \n" +
                " left join t_co_area t5 \n" +
                " on t5.AREA_SN = t.AREA_SN AND T5.DATA_AUTH=T.DATA_AUTH  \n" +
                " left join t_co_area t6 \n" +
                " on t6.ID = t.WORKSTATION_ID AND T6.DATA_AUTH=T.DATA_AUTH \n" +
                " LEFT JOIN T_CO_ITEM_SN_INFO T7  \n" +
                " ON T7.ITEM_SN = T.ITEM_SN \n" +
                " AND T7.DATA_AUTH = T.DATA_AUTH \n" +
                " LEFT JOIN T_CO_SUPPLIER T8 \n" +
                " ON T8.ID = T7.SUPPLIER_ID  \n" +
                " AND T8.DATA_AUTH = T7.DATA_AUTH \n" +
                " LEFT JOIN T_CO_ITEM T9\n" +
                " ON T9.ID = T.ITEM_CODE_ID \n" +
                " LEFT JOIN T_CO_BOM T10 \n" +
                " ON T10.ID = T3.MODEL_CODE_ID \n" +
                " LEFT JOIN T_CO_ITEM T11\n" +
                " ON T10.ITEM_CODE_ID = T11.ID \n" +
                " WHERE  T2.IN_TIME >T1.LOAD_TIME  AND T2.IN_TIME <T1.BLANK_TIME \n" +
                " AND T.DATA_AUTH=:dataAuth  \n" +
                "  AND T2.ITEM_SN  IN (:proSns) ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("proSns", StringUtils.join(proSns));
        paramMap.put("dataAuth",dataAuth);
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql,paramMap);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }

    @Override
    public List<Map<String, Object>> getFedder(String proSn, String dataAuth) {
        String sql = "SELECT DISTINCT T1.FEEDER_SN as 料枪SN,T1.CHANEL_SN as 料站通道,T3.AREA_SN as 工作中心 ,\n" +
                "T3.AREA_NAME AS 工作中心名称,T1.AREA_SN as 线别,T4.AREA_NAME AS 线别名称,\n" +
                "to_char(T1.LAST_SUB_TIME,'yyyy-MM-dd hh24:mi:ss') as 过站时间\n" +
                "FROM T_WIP_STATION_ITEM T1\n" +
                "LEFT JOIN T_WIP_ITEM_TRACE_INFO T2 ON T2.WSI_ID = T1.ID\n" +
                "LEFT JOIN T_CO_AREA T3 ON T1.WORKSTATION_ID = T3.ID and t3.DATA_AUTH=t1.DATA_AUTH\n" +
                "LEFT JOIN T_CO_AREA T4 ON T1.AREA_SN = T4.AREA_SN and t4.DATA_AUTH=t1.DATA_AUTH\n" +
                "WHERE T2.PRO_SN =:proSn AND T1.DATA_AUTH=:dataAuth AND T1.FEEDER_SN IS NOT NULL";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("proSn",proSn);
        paramMap.put("dataAuth",dataAuth);
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql,paramMap);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }
}
