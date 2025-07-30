package moredev.datacenter.kbcode.producecode.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.datacenter.kbcode.producecode.dao.ProductKbGetInfoDao;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceDocInfo;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayItemNum;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayStatus;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayTime;

@Repository
public class ProductKbGetInfoDaoImpl implements ProductKbGetInfoDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<KbProduceDocInfo> getKbProduceDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbProduceDocInfo> wrapper = WrapperBuilder.create(KbProduceDocInfo.class);
		wrapper.eq(KbProduceDocInfo::getAreaId, areaId)
		.eq(KbProduceDocInfo::getDataAuth,dataAuth);
		List<KbProduceDocInfo> kbProduceDocInfos = daoSupport.queryForBeanList(wrapper);
		return kbProduceDocInfos;
	}

	@Override
	public List<KbProduceTodayStatus> getKbProduceTodayStatusByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbProduceTodayStatus> wrapper = WrapperBuilder.create(KbProduceTodayStatus.class);
		wrapper.eq(KbProduceTodayStatus::getAreaId, areaId)
		.eq(KbProduceTodayStatus::getDataAuth,dataAuth);
		List<KbProduceTodayStatus> kbProduceTodayStatus = daoSupport.queryForBeanList(wrapper);
		return kbProduceTodayStatus;
	}

	@Override
	public List<KbProduceTodayItemNum> getKbProduceTodayItemNumByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbProduceTodayItemNum> wrapper = WrapperBuilder.create(KbProduceTodayItemNum.class);
		wrapper.eq(KbProduceTodayItemNum::getAreaId, areaId)
		.eq(KbProduceTodayItemNum::getDataAuth,dataAuth);
		List<KbProduceTodayItemNum> kbProduceTodayItemNums = daoSupport.queryForBeanList(wrapper);
		return kbProduceTodayItemNums;
	}

	@Override
	public List<KbProduceTodayTime> getKbProduceTodayTimeByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbProduceTodayTime> wrapper = WrapperBuilder.create(KbProduceTodayTime.class);
		wrapper.eq(KbProduceTodayTime::getAreaId, areaId)
		.eq(KbProduceTodayTime::getDataAuth,dataAuth);
		List<KbProduceTodayTime> kbProduceTodayTimes = daoSupport.queryForBeanList(wrapper);
		return kbProduceTodayTimes;
	}

}
