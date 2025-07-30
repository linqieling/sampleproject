package moredev.productionctrl.productioncontrol.repairmanage.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: WipTrackingDao //类名
 * @Description: 产品在制表Dao类 //描述
 * @Authour: fxy
 * @Data: 2023/4/7 9:48
 */
public interface WipTrackingDao extends BaseDao<WipTracking> {
    /*
     * @description:产品追溯--产品SN信息
     * @param proSn
     * @param dataAuth
     * @return: List<Map<String,Object>>
     * @author: fxy
     * @time: 2023/4/7 9:56
     */
    List<Map<String,Object>> getProSnMsg(String proSn, String dataAuth);


    /*
     * @description:产品追溯--产品SN基础信息
     * @param proSn
     * @param dataAuth
     * @return: List<Map<String,Object>>
     * @author: gjx
     * @time: 2024/2/4 15:11
     */
    List<Map<String,Object>> getBaseProSnMsg(String proSn, String dataAuth);
    
    /*
     * @description:产品追溯--产品批次信息
     * @param proSn
     * @param dataAuth
     * @return: List<Map<String,Object>>
     * @author: gjx
     * @time: 2024/2/4 15:37
     */
    List<Map<String,Object>> getProLotMsg(String proSn, String dataAuth);
}
 