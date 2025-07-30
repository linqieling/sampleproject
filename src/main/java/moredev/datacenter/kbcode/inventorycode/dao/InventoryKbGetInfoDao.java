package moredev.datacenter.kbcode.inventorycode.dao;

import java.util.List;

import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocInfo;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocStatus;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryStockPercent;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayLoss;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayProfit;

public interface InventoryKbGetInfoDao {

	/**
	 * 盘点看板_仓库盘点单信息
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbInventoryDocInfo> getKbInventoryDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 盘点看板_当天单据的状态占比
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbInventoryDocStatus> getKbInventoryDocStatusByAreaIdAndDataAuth(String areaId, String dataAuth);
	
	/**
	 * 盘点看板_最近7天盘点准确率
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbInventoryStockPercent> getKbInventoryStockPercentByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 盘点看板_当日盘亏信息
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbInventoryTodayLoss> getKbInventoryTodayLossByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 盘点看板_当日盘盈信息
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbInventoryTodayProfit> getKbInventoryTodayProfitByAreaIdAndDataAuth(String areaId, String dataAuth);

	

}
