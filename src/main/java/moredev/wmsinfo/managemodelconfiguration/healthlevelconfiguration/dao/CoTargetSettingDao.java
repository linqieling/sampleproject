package moredev.wmsinfo.managemodelconfiguration.healthlevelconfiguration.dao;

import moredev.wmsinfo.managemodelconfiguration.areatargetsetting.model.entity.CoTargetSetting;


public interface CoTargetSettingDao {

    /**
     * 根据编码获取目标值
     *
     * @param targetCode
     * @param dataAuth
     * @return
     */
    CoTargetSetting getTargetValueByTargetCode(String targetCode, String dataAuth);
}
