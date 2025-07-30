package moredev.datacenter.kbcode.outstockcode.service;

public interface OutStockKbServcie {

	/**
	 * 出货看板_销售发货单信息
	 */
	void addKbOutStockDocInfo();

	/**
	 * 出货看板_当天单据的状态占比
	 */
	void addKbOutStockDocStatus();

	/**
	 * 出货看板_当天发货产品的数量TOP5
	 */
	void addKbOutStockItemQty();

	/**
	 * 出货看板_当天单据发货耗时TOP5
	 */
	void addKbOutStockTodayTime();

	/**
	 * 出货看板_最近7天库存周转率
	 */
	void addKbOutStockInventoryRate();

}
