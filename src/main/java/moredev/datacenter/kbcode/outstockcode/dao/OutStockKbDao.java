package moredev.datacenter.kbcode.outstockcode.dao;

import java.util.List;

import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocInfo;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocStatus;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockInventoryRate;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockItemQty;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockTodayTime;

public interface OutStockKbDao {

	/**
	 * 出货看板_查询所有销售发货单信息
	 * @return
	 */
	List<KbOutStockDocInfo> getKbOutStockDocInfo();

	/**
	 * 出货看板_批量删除销售发货单信息
	 * @param kbOutStockDocInfoList
	 */
	void deleteKbOutStockDocInfo(List<KbOutStockDocInfo> kbOutStockDocInfoList);

	/**
	 * 出货看板_查询销售发货单信息
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbOutStockDocInfo> getKbOutStockDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 出货看板_批量添加销售发货单信息
	 * @param kbOutStockDocInfos
	 */
	void addKbOutStockDocInfo(List<KbOutStockDocInfo> kbOutStockDocInfos);

	/**
	 * 出货看板_查询所有当天单据的状态占比
	 * @return
	 */
	List<KbOutStockDocStatus> getKbOutStockDocStatus();

	/**
	 * 出货看板_批量删除当天单据的状态占比
	 * @param kbOutStockDocStatuList
	 */
	void deleteKbOutStockDocStatus(List<KbOutStockDocStatus> kbOutStockDocStatuList);

	/**
	 * 出货看板_查询当天单据的状态占比
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbOutStockDocStatus> getKbOutStockDocStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 出货看板_批量添加当天单据的状态占比
	 * @param kbOutStockDocStatus
	 */
	void addKbOutStockDocStatus(List<KbOutStockDocStatus> kbOutStockDocStatus);

	/**
	 * 出货看板_查询所有当天发货产品的数量TOP5
	 * @return
	 */
	List<KbOutStockItemQty> getKbOutStockItemQty();

	/**
	 * 出货看板_批量删除当天发货产品的数量TOP5
	 * @param kbOutStockItemQtieList
	 */
	void deleteKbOutStockItemQty(List<KbOutStockItemQty> kbOutStockItemQtieList);

	/**
	 * 出货看板_查询当天发货产品的数量TOP5
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbOutStockItemQty> getKbOutStockItemQtyByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 出货看板_批量添加当天发货产品的数量TOP5
	 * @param kbOutStockItemQties
	 */
	void addKbOutStockItemQty(List<KbOutStockItemQty> kbOutStockItemQties);

	/**
	 * 出货看板_查询当天单据发货耗时TOP5
	 * @return
	 */
	List<KbOutStockTodayTime> getKbOutStockTodayTime();

	/**
	 * 出货看板_批量删除当天单据发货耗时TOP5
	 * @param kbOutStockTodayTimeList
	 */
	void deleteKbOutStockTodayTime(List<KbOutStockTodayTime> kbOutStockTodayTimeList);

	/**
	 * 出货看板_查询当天单据发货耗时TOP5
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbOutStockTodayTime> getKbOutStockTodayTimeByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 出货看板_批量添加当天单据发货耗时TOP5
	 * @param kbOutStockTodayTimes
	 */
	void addKbOutStockTodayTime(List<KbOutStockTodayTime> kbOutStockTodayTimes);

	/**
	 * 出货看板_查询最近7天库存周转率
	 * @return
	 */
	List<KbOutStockInventoryRate> getKbOutStockInventoryRate();

	/**
	 * 出货看板_批量删除最近7天库存周转率
	 * @param kbOutStockInventoryRateList
	 */
	void deleteKbOutStockInventoryRate(List<KbOutStockInventoryRate> kbOutStockInventoryRateList);

	/**
	 * 出货看板_查询最近7天库存周转率
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbOutStockInventoryRate> getKbOutStockInventoryRateByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 出货看板_批量添加最近7天库存周转率
	 * @param kbOutStockInventoryRates
	 */
	void addKbOutStockInventoryRate(List<KbOutStockInventoryRate> kbOutStockInventoryRates);

}
