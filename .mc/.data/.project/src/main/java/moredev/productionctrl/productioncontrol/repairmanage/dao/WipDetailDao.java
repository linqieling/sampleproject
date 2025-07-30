package moredev.productionctrl.productioncontrol.repairmanage.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipDetail;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: WipDetailDao //类名
 * @Description: WipDetail表Dao类 //描述
 * @Authour: fxy
 * @Data: 2023/4/10 15:09
 */
public interface WipDetailDao extends BaseDao<WipDetail> {
    /* 
     * @description:获取制程信息
     * @param proSn
     * @param dataAuth
     * @return: Map<String,Object>
     * @author: Kira
     * @time: 2023/4/10 15:11
     */
    List<Map<String, Object>> getProcesses(String proSn, String dataAuth);
    /*
     * @description:获取设备信息
     * @param proSn
     * @param dataAuth
     * @return: java.util.List<java.util.Map<java.lang.String,java.lang.Object>>
     * @author: fxy
     * @time: 2023/4/11 14:31
     */
    List<Map<String,Object>> getDevice(String proSn,String dataAuth);
}
