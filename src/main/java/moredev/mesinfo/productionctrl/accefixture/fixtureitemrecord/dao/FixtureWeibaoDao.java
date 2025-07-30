package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;

public interface FixtureWeibaoDao extends BaseDao<FixtureSnLog>{
	
	Object reportToRpair(HttpServletRequest request,Map<String,Object> map);

	Object repair(HttpServletRequest request, Map<String, Object> map);

	Object baoyangQuery(HttpServletRequest request, Map<String, Object> map);

	Object repairConfirm(HttpServletRequest request, Map<String, Object> map);

	Object baoyangSave(HttpServletRequest request, Map<String, Object> map);

}
