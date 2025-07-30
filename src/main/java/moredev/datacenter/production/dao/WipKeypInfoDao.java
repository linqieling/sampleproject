package moredev.datacenter.production.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.datacenter.production.model.entity.WipKeypInfo;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: WipKeypInfoDao //类名
 * @Description: T_WIP_KEYP_INFO表Dao接口 //描述
 * @Authour: fxy
 * @Data: 2023/4/6 16:21
 */
public interface WipKeypInfoDao extends BaseDao<WipKeypInfo> {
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
    List<Map<String, Object>> getProSnTreeInfo(String productSn, String keypSn, String isValid,String dataAuth);
    
    List<WipKeypInfo>  getWipKeypInfo(String proSn,String dataAuth);
}
