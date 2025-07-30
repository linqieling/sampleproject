package moredev.productionctrl.productioncontrol.repairmanage.service;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

/**
 * @InterfaceName: WipTrackingService //类名
 * @Description: 产品在制表Service类 //描述
 * @Authour: fxy
 * @Data: 2023/4/7 9:46
 */
public interface WipTrackingService extends BaseService<WipTracking> {
    /*
     * @description:产品追溯--产品SN信息
     * @param proSn
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/4/7 9:53
     */
    Object getProSnMsg(String proSn, String dataAuth);
    /*
     * @description:导出Excel
     * @param proSn
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/4/10 14:12
     */
    Object exportExcel(String proSo,String numberArr, String dataAuth);
} 
