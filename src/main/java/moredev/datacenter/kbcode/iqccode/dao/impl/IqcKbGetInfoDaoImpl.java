package moredev.datacenter.kbcode.iqccode.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.datacenter.kbcode.iqccode.dao.IqcKbGetInfoDao;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcBadRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcConsumeTime;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcDocInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcErrorInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcPassRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcTodaySum;

@Repository
public class IqcKbGetInfoDaoImpl implements IqcKbGetInfoDao{
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public List<KbIqcDocInfo> getKbIqcDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbIqcDocInfo> wrapper = WrapperBuilder.create(KbIqcDocInfo.class);
		wrapper.eq(KbIqcDocInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbIqcConsumeTime> getKbIqcConsumeTimeByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbIqcConsumeTime> wrapper = WrapperBuilder.create(KbIqcConsumeTime.class);
		wrapper.eq(KbIqcConsumeTime::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbIqcErrorInfo> getKbIqcErrorInfoByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbIqcErrorInfo> wrapper = WrapperBuilder.create(KbIqcErrorInfo.class);
		wrapper.eq(KbIqcErrorInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbIqcPassRate> getKbIqcPassRateByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbIqcPassRate> wrapper = WrapperBuilder.create(KbIqcPassRate.class);
		wrapper.eq(KbIqcPassRate::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbIqcBadRate> getKbIqcBadRateByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbIqcBadRate> wrapper = WrapperBuilder.create(KbIqcBadRate.class);
		wrapper.eq(KbIqcBadRate::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbIqcTodaySum> getKbIqcTodaySumByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbIqcTodaySum> wrapper = WrapperBuilder.create(KbIqcTodaySum.class);
		wrapper.eq(KbIqcTodaySum::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}
	
	
}
