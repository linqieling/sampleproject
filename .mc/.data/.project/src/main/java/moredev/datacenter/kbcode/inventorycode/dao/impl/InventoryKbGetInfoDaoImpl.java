package moredev.datacenter.kbcode.inventorycode.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.datacenter.kbcode.inventorycode.dao.InventoryKbGetInfoDao;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocInfo;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocStatus;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryStockPercent;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayLoss;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayProfit;

@Repository
public class InventoryKbGetInfoDaoImpl implements InventoryKbGetInfoDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<KbInventoryDocInfo> getKbInventoryDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbInventoryDocInfo> wrapper = WrapperBuilder.create(KbInventoryDocInfo.class);
		wrapper.eq(KbInventoryDocInfo::getAreaId, areaId).eq(KbInventoryDocInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbInventoryDocStatus> getKbInventoryDocStatusByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbInventoryDocStatus> wrapper = WrapperBuilder.create(KbInventoryDocStatus.class);
		wrapper.eq(KbInventoryDocStatus::getAreaId, areaId).eq(KbInventoryDocStatus::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbInventoryStockPercent> getKbInventoryStockPercentByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbInventoryStockPercent> wrapper = WrapperBuilder.create(KbInventoryStockPercent.class);
		wrapper.eq(KbInventoryStockPercent::getAreaId, areaId).eq(KbInventoryStockPercent::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbInventoryTodayLoss> getKbInventoryTodayLossByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbInventoryTodayLoss> wrapper = WrapperBuilder.create(KbInventoryTodayLoss.class);
		wrapper.eq(KbInventoryTodayLoss::getAreaId, areaId).eq(KbInventoryTodayLoss::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbInventoryTodayProfit> getKbInventoryTodayProfitByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbInventoryTodayProfit> wrapper = WrapperBuilder.create(KbInventoryTodayProfit.class);
		wrapper.eq(KbInventoryTodayProfit::getAreaId, areaId).eq(KbInventoryTodayProfit::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

}
