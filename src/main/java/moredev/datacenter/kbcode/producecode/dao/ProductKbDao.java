package moredev.datacenter.kbcode.producecode.dao;

import java.util.List;

import moredev.datacenter.kbcode.producecode.model.entity.KbProduceDocInfo;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayItemNum;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayStatus;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayTime;

public interface ProductKbDao {

	/**
	 * 备料看板_查询所有生产领料单信息
	 * @return
	 */
	List<KbProduceDocInfo> getKbProduceDocInfo();

	/**
	 * 备料看板_批量删除所有生产领料单信息
	 * @param kbProduceDocInfos
	 */
	void deleteKbProduceDocInfo(List<KbProduceDocInfo> kbProduceDocInfos);

	/**
	 * 备料看板_获取所有生产领料单信息
	 * @param areaId 仓库ID
	 * @param kbDataAuth 数据组织机构
	 * @return
	 */
	List<KbProduceDocInfo> getKbProduceDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 备料看板_批量添加所有生产领料单信息
	 * @param kbReceiveDocInfos
	 */
	void addKbProduceDocInfo(List<KbProduceDocInfo> kbReceiveDocInfos);

	/**
	 * 备料看板_查找所有当天单据的状态占比
	 * @return
	 */
	List<KbProduceTodayStatus> getKbProduceTodayStatus();

	/**
	 * 备料看板_批量删除当天单据的状态占比
	 * @param kbProduceTodayStatuList
	 */
	void deleteKbProduceTodayStatus(List<KbProduceTodayStatus> kbProduceTodayStatuList);

	/**
	 * 备料看板_查找当天单据的状态占比
	 * @param areaId 仓库ID
	 * @param kbDataAuth 看板组织机构
	 * @return
	 */
	List<KbProduceTodayStatus> getKbProduceTodayStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 备料看板_批量添加当天单据的状态占比
	 * @param kbProduceTodayStatus
	 */
	void addKbProduceTodayStatus(List<KbProduceTodayStatus> kbProduceTodayStatus);

	/**
	 * 备料看板_查找所有当天拣货物料数量TOP5
	 * @return
	 */
	List<KbProduceTodayItemNum> getKbProduceTodayItemNum();

	/**
	 * 备料看板_批量删除当天拣货物料数量TOP5
	 * @param kbProduceTodayItemNumList
	 */
	void deleteKbProduceTodayItemNum(List<KbProduceTodayItemNum> kbProduceTodayItemNumList);

	/**
	 * 备料看板_查找当天拣货物料数量TOP5
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbProduceTodayItemNum> getKbProduceTodayItemNumByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 备料看板_批量添加当天拣货物料数量TOP5
	 * @param kbProduceTodayItemNums
	 */
	void addKbProduceTodayItemNum(List<KbProduceTodayItemNum> kbProduceTodayItemNums);

	/**
	 * 备料看板_查找所有当天单据备料耗时TOP5
	 * @return
	 */
	List<KbProduceTodayTime> getKbProduceTodayTimem();

	/**
	 * 备料看板_批量删除当天单据备料耗时TOP5
	 * @param kbProduceTodayTimeList
	 */
	void deleteKbProduceTodayTime(List<KbProduceTodayTime> kbProduceTodayTimeList);

	/**
	 * 备料看板_查找当天单据备料耗时TOP5
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbProduceTodayTime> getKbProduceTodayTimeByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 备料看板_批量删除当天单据备料耗时TOP5
	 * @param kbProduceTodayTimes
	 */
	void addKbProduceTodayTime(List<KbProduceTodayTime> kbProduceTodayTimes);

}
