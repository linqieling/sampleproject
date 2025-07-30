package moredev.mesinfo.productionplan.productiontasks.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: MaterialOnlineDao //类名
 * @Description: 制令单在线料站表dao接口 //描述
 * @Authour: fxy
 * @Data: 2023/3/30 16:28
 */
public interface MaterialOnlineDao extends BaseDao<CoMaterialOnline> {
    /* 
     * @description:根据主表id获取关联制令单信息
     * @param dataId
     * @return: java.util.Map<java.lang.String,java.lang.Object>
     * @author: fxy 
     * @time: 2023/3/30 16:56
     */
    Map<String, Object> getBomCodeVer(String dataId);
    /*
     * @description:根据制令单数据获取替换料
     * @param modelCodeId
     * @param modelVer
     * @param projectId
     * @param itemCodeId
     * @param dataAuth
     * @return: java.util.List
     * @author: fxy
     * @time: 2023/3/30 16:59
     */
    List getEditBomDetailReplace(String modelCodeId, String modelVer, String projectId, String itemCodeId, String dataAuth);
    int checkTableOnline(String areaId, String deviceSeq, String tableNo, String loadPoint,
                         String chanelSn, String dataAuth);
    int checkPointLocation(String pointLocation, String dataAuth, String itemCodeId, String areaId, String moNumber);
}
