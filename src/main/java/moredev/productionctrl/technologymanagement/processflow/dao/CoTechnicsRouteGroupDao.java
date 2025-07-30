package moredev.productionctrl.technologymanagement.processflow.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;

/**
 * @InterfaceName: CoTechnicsRouteGroupDao //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/23 16:08
 */
public interface CoTechnicsRouteGroupDao extends BaseDao<CoTechnicsRouteGroup> {
    int checkIsTechnics(String dataAuth, String groupId);
   
}
