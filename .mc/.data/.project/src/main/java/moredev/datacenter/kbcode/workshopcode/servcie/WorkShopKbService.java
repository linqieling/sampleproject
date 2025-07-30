package moredev.datacenter.kbcode.workshopcode.servcie;

public interface WorkShopKbService {

	/**
	 * 车间看板_车间基础信息
	 */
	void addKbWorkShopBasicInfo();

	/**
	 * 车间看板_制令单信息区域
	 */
	void addKbWorkShopMoNumberInfo();

	/**
	 * 车间看板_预警信息
	 */
	void addKbWorkShopWarnInfo();

	/**
	 * 车间看板_产品生产数量
	 */
	void addKbWorkShopProductNum();

	/**
	 * 车间看板_前五大不良
	 */
	void addKbWorkShopTopFiveBad();

	/**
	 * 车间看板_时段产量
	 */
	void addKbWorkShopTimeProduct();

	/**
	 * 车间看板_生产效率对比
	 */
	void addKbWorkShopQualityTrend();

	/**
	 * 车间看板_线体产量对比
	 */
	void addKbWorkShopProductCompare();

	/**
	 * 车间看板_生产直通率
	 */
	void addKbWorkShopPassRate();

}
