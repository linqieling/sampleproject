package moredev.datacenter.kbcode.inventorycode.service;

public interface InventoryKbServcie {

	/**
	 * 盘点看板_仓库盘点单信息
	 */
	void addKbInventoryDocInfo();

	/**
	 * 盘点看板_当天单据的状态占比
	 */
	void addKbInventoryDocStatus();

	/**
	 * 盘点看板_最近7天盘点准确率
	 */
	void addKbInventoryStockPercent();

	/**
	 * 盘点看板_当日盘亏信息
	 */
	void addKbInventoryTodayLoss();

	/**
	 * 盘点看板_当日盘盈信息
	 */
	void addKbInventoryTodayProfit();
	
	

}
