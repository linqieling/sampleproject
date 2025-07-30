package moredev.datacenter.production.dao.impl;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.datacenter.production.dao.WipKeypInfoDao;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: WipKeypInfoDaoImpl //类名
 * @Description: WipKeypInfoDao的实现类 //描述
 * @Authour: fxy
 * @Data: 2023/4/6 16:22
 */
@Repository
public class WipKeypInfoDaoImpl extends BaseDaoImpl<WipKeypInfo> implements WipKeypInfoDao {
    /*
     * @description:产品追溯--产品SN树结构
     * @param productSn 产品SN
     * @param keypSn 组件SN
     * @param isValid 有效标识
     * @param dataAuth 组织机构
     * @return: java.util.List<java.util.Map<java.lang.String,java.lang.Object>>
     * @author: fxy
     * @time: 2023/4/6 16:56
     */
    @Override
    public List<Map<String, Object>> getProSnTreeInfo(String productSn, String keypSn, String isValid, String dataAuth) {
        // 2024-04-24，林逸轩，#38651，组件展示格式修改，关键件名称-SN码
        String sql = "SELECT K.KEYP_SN, K.PRO_SN, I.ITEM_NAME FROM T_WIP_KEYP_INFO K LEFT JOIN T_CO_ITEM I ON " +
                "I.ID = K.ITEM_CODE_ID WHERE 1=1 ";
        String whereSql = "";
        Map<String, Object> whereMap = new HashMap<String, Object>();
        if (StrKit.isNotBlank(productSn)) {
            whereSql += " AND K.PRO_SN =:productSn ";
            whereMap.put("productSn", productSn);
        }
        if (StrKit.isNotBlank(isValid)) {
            whereSql += " AND K.IS_VALID =:isValid ";
            whereMap.put("isValid", isValid);
        }
        if (StrKit.isNotBlank(dataAuth)) {
            whereSql += " AND K.DATA_AUTH =:dataAuth ";
            whereMap.put("dataAuth", dataAuth);
        }
        if (StrKit.isNotBlank(keypSn)) {
            whereSql += " AND K.KEYP_SN =:keypSn ";
            whereMap.put("keypSn", keypSn);
        }
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql+whereSql,whereMap);
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }

	@Override
	public List<WipKeypInfo> getWipKeypInfo(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<WipKeypInfo> resList = daoSupport.queryForBeanList(WrapperBuilder.create(WipKeypInfo.class)
				.eq(WipKeypInfo::getDataAuth, dataAuth)
				.eq(WipKeypInfo::getProSn, proSn));
		return resList;
	}


}
