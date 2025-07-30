package moredev.datacenter.kbcode.iqccode.servcie;

public interface IqcKbServcie {

	/**
	 * IQC看板_IQC检验单信息
	 */
	void addKbIqcDocInfo();

	/**
	 * IQC看板_当天检验耗时TOP5
	 */
	void addKbIqcConsumeTime();

	/**
	 * IQC看板_前五大不良
	 */
	void addKbIqcErrorInfo();

	/**
	 * IQC看板_七天合格率趋势
	 */
	void addKbIqcPassRate();

	/**
	 * IQC看板_七天样本不良率
	 */
	void addKbIqcBadRate();

	/**
	 * IQC看板_当天检验单汇总
	 */
	void addKbIqcTodaySum();

}
