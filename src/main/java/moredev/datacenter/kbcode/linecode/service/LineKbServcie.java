package moredev.datacenter.kbcode.linecode.service;

public interface LineKbServcie {

	/**
	 * 线体看板_基本信息展示区域
	 */
	void addKbLineDocBasicInfo();

	/**
	 * 线体看板_低位预警
	 */
	void addKbLineLowWarning();

	/**
	 * 线体看板_时段产量
	 */
	void addKbLineTimeProduction();

	/**
	 * 前五大不良
	 */
	void addKbLineTopFiveBadRate();

	/**
	 * 线体看板_质量直通率
	 */
	void addKbLineMassPassRate();

}
