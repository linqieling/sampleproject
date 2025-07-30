package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.transaction.annotation.Transactional;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;

public interface FixtureScarpService extends BaseService<FixtureSnLog>{
	
	 Object scrapQuery(HttpServletRequest request, Map<String, Object> map);

	
	Object scrapSave(HttpServletRequest request, Map<String, Object> map);

}
