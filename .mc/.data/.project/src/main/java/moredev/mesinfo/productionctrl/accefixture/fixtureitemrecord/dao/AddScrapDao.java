package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;

public interface AddScrapDao extends BaseDao<FixtureSnLog>{
	void save(FixtureSnLog fixtureSnLog);	
}
