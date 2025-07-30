package moredev.datacenter.kbcode.producecode.dao;

import java.util.List;

import moredev.datacenter.kbcode.producecode.model.entity.KbProduceDocInfo;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayItemNum;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayStatus;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayTime;

public interface ProductKbGetInfoDao {

	/**
	 * 备料看板_生产领料单信息
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbProduceDocInfo> getKbProduceDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 备料看板_当天单据的状态占比
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbProduceTodayStatus> getKbProduceTodayStatusByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 备料看板_当天拣货物料数量TOP5
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbProduceTodayItemNum> getKbProduceTodayItemNumByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 备料看板_当天单据备料耗时TOP5
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbProduceTodayTime> getKbProduceTodayTimeByAreaIdAndDataAuth(String areaId, String dataAuth);

}
