package moredev.productionctrl.productioncontrol.repairmanage.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.productionctrl.productioncontrol.repairmanage.dao.WipRepairDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipRepair;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: WipRepairDaoImpl //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/11 14:13
 */
@Repository
public class WipRepairDaoImpl extends BaseDaoImpl<WipRepair> implements WipRepairDao {
    @Override
    public List<Map<String, Object>> getWipRepairMsg(String proSn, String dataAuth) {
        String sql = "SELECT T1.WORKSTATION_SN as 工作中心, C.VALUE AS 维修状态, T4.MO_NUMBER as 制令单,\n" +
                "        T3.ITEM_CODE as 产品料号,T3.ITEM_NAME as 产品料号名称,T3.ITEM_SPEC as 规格 , B.VALUE as 加工面,\n" +
                "        T4.ERROR_CODE as 不良代码,T4.EC_POINT as 不良点位,T4.EC_POINT_QTY  as 不良点数\n" +
                "        FROM T_WIP_REPAIR T1\n" +
                "        LEFT JOIN T_WIP_ERROR T4\n" +
                "        ON T4.ID = T1.WR_ID  AND T1.DATA_AUTH=T4.DATA_AUTH\n" +
                "        LEFT JOIN T_PM_MO_BASE T2\n" +
                "        ON T2.MO_NUMBER = T4.MO_NUMBER AND T4.DATA_AUTH=T2.DATA_AUTH\n" +
                "        LEFT JOIN T_CO_ITEM T3\n" +
                "        ON T3.ID = T2.MODEL_CODE_ID AND T1.DATA_AUTH=T3.DATA_AUTH\n" +
                "        LEFT JOIN T_WIP_TRACKING T5\n" +
                "        ON T5.PRO_SN = T4.PRO_SN AND T5.DATA_AUTH=T4.DATA_AUTH\n" +
                "        LEFT JOIN SY_DICT_VAL B\n" +
                "        ON B.CODE = T2.PRODUCT_SIDE AND B.DICT_CODE = 'PRODUCT_SIDE'\n" +
                "        LEFT JOIN SY_DICT_VAL C\n" +
                "        ON C.CODE = T1.REPAIR_RESULT AND B.DICT_CODE = 'PASS_RESULT'\n" +
                "        WHERE T4.PRO_SN =:proSn  AND T1.DATA_AUTH=:dataAuth";
        Map<String, Object> map = new HashMap<>();
        map.put("proSn", proSn);
        map.put("dataAuth", dataAuth);
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql,map);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }
}
