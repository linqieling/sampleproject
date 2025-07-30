package moredev.mesinfo.productionplan.productiontasks.service;

import com.more.fw.sdk.mvc.service.BaseService;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;

import java.util.Map;

/**
 * @InterfaceName: MaterialOnlineService //类名
 * @Description: 制令单在线料站表服务接口 //描述
 * @Authour: fxy
 * @Data: 2023/3/30 16:22
 */
public interface MaterialOnlineService extends BaseService<CoMaterialOnline> {
    /*
     * @description:获取在线料表子表数据
     * @param dataId
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/30 16:46
     */
    Object getItemReplaceForMainId(String dataId, String dataAuth);
    /*
     * @description:新增在线物料变更记录
     * @param map
     * @param dataAuth
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/4/4 14:57
     */
    Object addMaterialChangeLog(Map map, String dataAuth);
}
