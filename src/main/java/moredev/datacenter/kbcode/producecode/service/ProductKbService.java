package moredev.datacenter.kbcode.producecode.service;

public interface ProductKbService {

	/**
	 * 添加备料看板_生产领料单信息
	 */
	void addKbProduceDocInfo();

	/**
	 * 添加备料看板_当天单据的状态占比
	 */
	void addKbProduceTodayStatus();

	/**
	 * 添加备料看板_当天拣货物料数量TOP5
	 */
	void addKbProduceTodayItemNum();

	/**
	 * 备料看板_当天单据备料耗时TOP5
	 */
	void addKbProduceTodayTime();
	
	

}
