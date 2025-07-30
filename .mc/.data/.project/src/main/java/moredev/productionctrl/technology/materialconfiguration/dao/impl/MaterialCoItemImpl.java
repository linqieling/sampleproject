package moredev.productionctrl.technology.materialconfiguration.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.productionctrl.technology.materialconfiguration.dao.MaterialCoItemDao;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class MaterialCoItemImpl extends BaseDaoImpl<CoItem> implements MaterialCoItemDao {
    @Override
    public String getIdByCode(String dataAuth, String code) {
        List<CoItem> list = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(CoItem.class).eq(CoItem::getDataAuth,dataAuth)
                .eq(CoItem::getItemCode,code));
        return CollectionUtils.isNotEmpty(list)?list.get(0).getId():"";
    }

    @Override
    public List<Map<String, Object>> getitemName(String itemCode, String dataAuth) {
        String sql = " SELECT  ITEM_NAME, ITEM_SPEC  " + " FROM T_CO_ITEM T1 " + " LEFT JOIN T_CO_BOM T2  "
                + " ON T1.ITEM_CODE = T2.MODEL_CODE  AND T1.DATA_AUTH = T2.DATA_AUTH " + " WHERE T2.MODEL_CODE = ?   "
                + "  AND T1.DATA_AUTH =?   ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        return daoSupport.queryForMapList(sql,itemCode,dataAuth);
    }
 
    @Override
    public Map<String, Object> getItemSpec(String itemCode, String dataAuth) {
        String sql = " SELECT ITEM_CODE,ITEM_NAME,ITEM_SPEC FROM  T_CO_ITEM WHERE ITEM_CODE=? and data_auth=? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        return daoSupport.queryForMap(sql,itemCode,dataAuth);
    }
}
 