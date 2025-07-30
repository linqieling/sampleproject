package moredev.wmsinfo.managemodelconfiguration.healthlevelconfiguration.dao.impl;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.wmsinfo.managemodelconfiguration.areatargetsetting.model.entity.CoTargetSetting;
import moredev.wmsinfo.managemodelconfiguration.healthlevelconfiguration.dao.CoTargetSettingDao;
import org.springframework.stereotype.Repository;


@Repository
public class CoTargetSettingDaoImpl implements CoTargetSettingDao {

    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    @Override
    public CoTargetSetting getTargetValueByTargetCode(String targetCode, String dataAuth) {
        IWrapper<CoTargetSetting> wrapper = WrapperBuilder.create(CoTargetSetting.class);
        wrapper.eq(CoTargetSetting::getDataAuth, dataAuth).eq(CoTargetSetting::getTargetCode, targetCode);
        return daoSupport.queryForBeanList(wrapper).stream().findFirst().orElse(new CoTargetSetting());
    }
}
