package moredev.productionctrl.technologymanagement.processflow.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.productionctrl.technologymanagement.processflow.dao.CoTechnicsRouteGroupDao;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: CoTechnicsRouteGroupDaoImpl //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/23 16:08
 */
@Repository
public class CoTechnicsRouteGroupDaoImpl extends BaseDaoImpl<CoTechnicsRouteGroup> implements CoTechnicsRouteGroupDao {
    public int checkIsTechnics(String dataAuth, String groupId){
        String sql = " SELECT  1 "
                + " FROM  T_CO_TECHNICS_ROUTE_GROUP T "
                + " WHERE GROUP_ID = ? "
                + " AND DATA_AUTH = ? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql,groupId,dataAuth);
        int count = StrKit.toInt(StrKit.toString(list.size()),0);
        return count;
    }
}
