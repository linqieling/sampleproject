package moredev.configinfo.bussmodel.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.bussmodel.dao.ICoLowWarningConfigDao;
import moredev.wmsinfo.kanban.model.entity.CoLowWarningConfig;

@Repository
public class CoLowWarningConfigDaoImpl implements ICoLowWarningConfigDao {

	@Override
	public int isExistBySettingType(CoLowWarningConfig info) {
		// TODO Auto-generated method stub
		  List<CoLowWarningConfig> resList = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(CoLowWarningConfig.class)
				.eq(CoLowWarningConfig::getDataAuth, info.getDataAuth())
				.eq(CoLowWarningConfig::getProductStep, info.getProductStep())
				.neq(StrKit.isNotEmpty(info.getId()),CoLowWarningConfig::getId,info.getId()));
		return resList.size();
	}

}
