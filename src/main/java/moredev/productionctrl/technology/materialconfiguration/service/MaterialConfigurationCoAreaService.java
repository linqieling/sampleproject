package moredev.productionctrl.technology.materialconfiguration.service;

import com.more.fw.api.result.Result;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;

/**
 * @ClassName: MaterialConfigurationCoAreaService //类名
 * @Description: MaterialConfigurationCoAreaService服务接口//描述
 * @Authour: fxy
 * @Data: 2023/3/21 16:04
 */
public interface MaterialConfigurationCoAreaService extends BaseService<CoArea> {
    /*
     * @description:校验并获取线体数据
     * @param areaId
     * @param dataAuth
     * @param isValid
     * @param cheskSn
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 14:10
     */
    Result getAreaInfoAndVerifyData(String areaId, String dataAuth, String isValid, String cheskSn);
}
 