package moredev.systemmodel.datacollection.dao;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;

public class DctCommonWbsDao {

	public CoArea selGroupCode(String workId) {
		IWrapper<CoArea> qWrapper = WrapperBuilder.create(CoArea.class);
		qWrapper.eq(CoArea::getAreaSn, workId);
		return ServiceFacade.getDaoSupport().queryForBean(qWrapper);
	}
}
