package moredev.datacenter.production.service;

import java.util.List;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.datacenter.production.model.entity.WipKeypInfo;

/**
 * @InterfaceName: WipKeypInfoService //类名
 * @Description: 产品组件信息表Service接口 //描述
 * @Authour: fxy
 * @Data: 2023/4/6 16:24
 */
public interface WipKeypInfoService extends BaseService<WipKeypInfo> {
    /*
     * @description:产品追溯--产品SN树结构
     * @param jsonObject
     * @param dataAuth
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/4/6 16:32
     */
    Object proSnTreeInfo(JSONObject jsonObject, String dataAuth);
    
    List<WipKeypInfo>  getWipKeypInfo(String proSn,String dataAuth);
}
