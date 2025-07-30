package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;

public interface FixtureWeibaoService extends BaseService<FixtureSnLog> {

	

	Object reportToRepair(HttpServletRequest request, Map<String, Object> map);

	Object repair(HttpServletRequest request, Map<String, Object> map);

	Object baoyang(HttpServletRequest request, Map<String, Object> map);

	Object baoyangSave(HttpServletRequest request, Map<String, Object> map);

}
