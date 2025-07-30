package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;

public interface FixtureScrapDao extends BaseDao<FixtureSnLog>{
	 Object scrapQuery(HttpServletRequest request, Map<String, Object> map);

	Object scrapSave(HttpServletRequest request, Map<String, Object> map);
  
}
