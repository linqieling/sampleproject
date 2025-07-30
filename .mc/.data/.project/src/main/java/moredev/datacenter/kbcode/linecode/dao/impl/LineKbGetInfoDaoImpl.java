package moredev.datacenter.kbcode.linecode.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.datacenter.kbcode.linecode.dao.LineKbGetInfoDao;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineDocBasicInfo;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineLowWarning;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineMassPassRate;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTimeProduction;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTopFiveBadRate;


@Repository
public class LineKbGetInfoDaoImpl implements LineKbGetInfoDao{
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Override
	public List<KbLineDocBasicInfo> getKbLineDocBasicInfoByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbLineDocBasicInfo> wrapper = WrapperBuilder.create(KbLineDocBasicInfo.class);
		wrapper.eq(KbLineDocBasicInfo::getAreaId, areaId).eq(KbLineDocBasicInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbLineLowWarning> getkbLineLowWarningsByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbLineLowWarning> wrapper = WrapperBuilder.create(KbLineLowWarning.class);
		wrapper.eq(KbLineLowWarning::getAreaId, areaId).eq(KbLineLowWarning::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbLineTimeProduction> getlbLineTimeProductionsByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbLineTimeProduction> wrapper = WrapperBuilder.create(KbLineTimeProduction.class);
		wrapper.eq(KbLineTimeProduction::getAreaId, areaId).eq(KbLineTimeProduction::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbLineTopFiveBadRate> getkbLineTopFiveBadRatesByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbLineTopFiveBadRate> wrapper = WrapperBuilder.create(KbLineTopFiveBadRate.class);
		wrapper.eq(KbLineTopFiveBadRate::getAreaId, areaId).eq(KbLineTopFiveBadRate::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbLineMassPassRate> getkbLineMassPassRateByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbLineMassPassRate> wrapper = WrapperBuilder.create(KbLineMassPassRate.class);
		wrapper.eq(KbLineMassPassRate::getAreaId, areaId).eq(KbLineMassPassRate::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

}
