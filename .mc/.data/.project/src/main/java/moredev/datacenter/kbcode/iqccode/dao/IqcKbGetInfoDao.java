package moredev.datacenter.kbcode.iqccode.dao;

import java.util.List;

import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcBadRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcConsumeTime;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcDocInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcErrorInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcPassRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcTodaySum;

public interface IqcKbGetInfoDao {

	/**
	 * IQC看板_IQC检验单信息
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbIqcDocInfo> getKbIqcDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * IQC看板_当天检验耗时TOP5
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbIqcConsumeTime> getKbIqcConsumeTimeByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * IQC看板_前五大不良
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbIqcErrorInfo> getKbIqcErrorInfoByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * IQC看板_七天合格率趋势
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbIqcPassRate> getKbIqcPassRateByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * IQC看板_七天样本不良率
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbIqcBadRate> getKbIqcBadRateByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * IQC看板_当天检验单汇总
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbIqcTodaySum> getKbIqcTodaySumByAreaIdAndDataAuth(String areaId, String dataAuth);

}
