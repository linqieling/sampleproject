package moredev.datacenter.kbcode.iqccode.dao;

import java.util.List;

import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcBadRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcConsumeTime;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcDocInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcErrorInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcPassRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcTodaySum;

public interface IqcKbDao {

	/**
	 * IQC看板_查询所有IQC检验单信息
	 * @return
	 */
	List<KbIqcDocInfo> getKbIqcDocInfo();

	/**
	 * IQC看板_批量删除IQC检验单信息
	 * @param kbOutStockDocInfoList
	 */
	void deleteKbIqcDocInfo(List<KbIqcDocInfo> kbIqcDocInfoList);

	/**
	 * IQC看板_查询IQC检验单信息
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbIqcDocInfo> getKbIqcDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * IQC看板_批量添加IQC检验单信息
	 * @param kbOutStockDocInfos
	 */
	void addKbIqcDocInfo(List<KbIqcDocInfo> kbIqcDocInfo);

	/**
	 * IQC看板_查询所有当天检验耗时TOP5
	 * @return
	 */
	List<KbIqcConsumeTime> getKbIqcConsumeTime();

	/**
	 * IQC看板_批量删除当天检验耗时TOP5
	 * @param kbIqcConsumeTimeList
	 */
	void deleteKbIqcConsumeTime(List<KbIqcConsumeTime> kbIqcConsumeTimeList);

	/**
	 * IQC看板_查询当天检验耗时TOP5
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbIqcConsumeTime> getKbIqcConsumeTimeByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * IQC看板_批量添加当天检验耗时TOP5
	 * @param kbIqcConsumeTimes
	 */
	void addKbIqcConsumeTime(List<KbIqcConsumeTime> kbIqcConsumeTimes);

	/**
	 * IQC看板_查询所有前五大不良
	 * @return
	 */
	List<KbIqcErrorInfo> getKbIqcErrorInfo();

	/**
	 * IQC看板_批量删除前五大不良
	 * @param kbOutStockDocInfoList
	 */
	void deleteKbIqcErrorInfo(List<KbIqcErrorInfo> kbIqcErrorInfo);

	/**
	 * IQC看板_查询前五大不良
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbIqcErrorInfo> getKbIqcErrorInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * IQC看板_批量添加前五大不良
	 * @param kbOutStockDocInfos
	 */
	void addKbIqcErrorInfo(List<KbIqcErrorInfo> kbIqcErrorInfo);

	/**
	 * IQC看板_查询七天合格率趋势
	 * @return
	 */
	List<KbIqcPassRate> getKbIqcPassRate();

	/**
	 * IQC看板_批量删除七天合格率趋势
	 * @param kbOutStockDocInfoList
	 */
	void deleteKbIqcPassRate(List<KbIqcPassRate> kbIqcPassRate);

	/**
	 * IQC看板_查询七天合格率趋势
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbIqcPassRate> getKbIqcPassRateByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * IQC看板_批量添加七天合格率趋势
	 * @param kbOutStockDocInfos
	 */
	void addKbIqcPassRate(List<KbIqcPassRate> kbIqcPassRate);

	/**
	 * IQC看板_查询所有七天样本不良率
	 * @return
	 */
	List<KbIqcBadRate> getKbIqcBadRate();

	/**
	 * IQC看板_批量删除七天样本不良率
	 * @param kbIqcBadRateList
	 */
	void deleteKbIqcBadRate(List<KbIqcBadRate> kbIqcBadRateList);

	/**
	 * IQC看板_查询七天样本不良率
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbIqcBadRate> getKbIqcBadRateByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * IQC看板_批量添加七天样本不良率
	 * @param kbIqcBadRates
	 */
	void addKbIqcBadRate(List<KbIqcBadRate> kbIqcBadRates);

	/**
	 * IQC看板_查询当天检验单汇总
	 * @return
	 */
	List<KbIqcTodaySum> getKbIqcTodaySum();

	/**
	 * IQC看板_批量删除当天检验单汇总
	 * @param kbIqcTodaySumList
	 */
	void deleteKbIqcTodaySum(List<KbIqcTodaySum> kbIqcTodaySumList);

	/**
	 * IQC看板_查询当天检验单汇总
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbIqcTodaySum> getKbIqcTodaySumByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * IQC看板_批量添加当天检验单汇总
	 * @param kbIqcTodaySums
	 */
	void addKbIqcTodaySum(List<KbIqcTodaySum> kbIqcTodaySums);

}
