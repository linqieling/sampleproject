package moredev.datacenter.kbcode.outstockcode.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.datacenter.kbcode.outstockcode.dao.OutStockKbGetInfoDao;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocInfo;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocStatus;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockInventoryRate;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockItemQty;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockTodayTime;

@Repository
public class OutStockKbGetInfoDaoImpl implements OutStockKbGetInfoDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public List<KbOutStockDocInfo> getKbOutStockDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbOutStockDocInfo> wIWrapper = WrapperBuilder.create(KbOutStockDocInfo.class);
		wIWrapper.eq(KbOutStockDocInfo::getAreaId, areaId).eq(KbOutStockDocInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wIWrapper);
	}

	@Override
	public List<KbOutStockDocStatus> getKbOutStockDocStatusByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbOutStockDocStatus> wIWrapper = WrapperBuilder.create(KbOutStockDocStatus.class);
		wIWrapper.eq(KbOutStockDocStatus::getAreaId, areaId).eq(KbOutStockDocStatus::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wIWrapper);
	}

	@Override
	public List<KbOutStockItemQty> getKbOutStockItemQtyByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbOutStockItemQty> wIWrapper = WrapperBuilder.create(KbOutStockItemQty.class);
		wIWrapper.eq(KbOutStockItemQty::getAreaId, areaId).eq(KbOutStockItemQty::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wIWrapper);
	}

	@Override
	public List<KbOutStockTodayTime> getKbOutStockTodayTimeByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbOutStockTodayTime> wIWrapper = WrapperBuilder.create(KbOutStockTodayTime.class);
		wIWrapper.eq(KbOutStockTodayTime::getAreaId, areaId).eq(KbOutStockTodayTime::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wIWrapper);
	}

	@Override
	public List<KbOutStockInventoryRate> getkbOutStockInventoryRateByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbOutStockInventoryRate> wIWrapper = WrapperBuilder.create(KbOutStockInventoryRate.class);
		wIWrapper.eq(KbOutStockInventoryRate::getAreaId, areaId).eq(KbOutStockInventoryRate::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wIWrapper);
	}

}
