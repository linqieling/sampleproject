package moredev.datacenter.kbcode.receivecode.service;

public interface ReceiveKbService {

	/**新增采购入库单信息
	 */
	void addReceiveDocInfo();

	/**
	 * 新增当天单据的状态占比
	 */
	void addReceiveDocStatus();

	/**
	 * 新增当天收料物料的数量TOP5
	 */
	void addReceiveDocItemQtyTop5();

	/**
	 * 当天单据收料耗时TOP5(H)
	 */
	void addReceiveDocSlowTop5();

	/**
	 * 当天待上架清单
	 */
	void addReceiveDocPutawayInfo();

}
