package moredev.datacenter.kbcode.inventorycode.dao;

import java.util.List;

import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocInfo;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocStatus;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryStockPercent;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayLoss;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayProfit;

public interface InventoryDao {

	/**
	 * 盘点看板_查询所有仓库盘点单信息
	 * @return
	 */
	List<KbInventoryDocInfo> getKbInventoryDocInfo();

	/**
	 * 盘点看板_批量删除仓库盘点单信息
	 * @param kbInventoryDocInfoList
	 */
	void deleteKbInventoryDocInfo(List<KbInventoryDocInfo> kbInventoryDocInfoList);

	/**
	 * 盘点看板_查询仓库盘点单信息
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbInventoryDocInfo> getKbInventoryDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 盘点看板_批量添加仓库盘点单信息
	 * @param kvInventoryDocInfos
	 */
	void addKbInventoryDocInfo(List<KbInventoryDocInfo> kbInventoryDocInfos);

	/**
	 * 盘点看板_查询所有当天单据的状态占比
	 * @return
	 */
	List<KbInventoryDocStatus> getKbInventoryDocStatus();

	/**
	 * 盘点看板_批量删除当天单据的状态占比
	 * @param kbInventoryDocStatuList
	 */
	void deleteKbInventoryDocStatus(List<KbInventoryDocStatus> kbInventoryDocStatuList);

	/**
	 * 盘点看板_查询当天单据的状态占比
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbInventoryDocStatus> getKbInventoryDocStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 盘点看板_批量添加当天单据的状态占比
	 * @param kbInventoryDocStatus
	 */
	void addKbInventoryDocStatus(List<KbInventoryDocStatus> kbInventoryDocStatus);

	/**
	 * 盘点看板_查询所有最近7天盘点准确率
	 * @return
	 */
	List<KbInventoryStockPercent> getKbInventoryStockPercent();

	/**
	 * 盘点看板_批量删除最近7天盘点准确率
	 * @param kbInventoryStockPercentList
	 */
	void deleteKbInventoryStockPercent(List<KbInventoryStockPercent> kbInventoryStockPercentList);

	/**
	 * 盘点看板_查询最近7天盘点准确率
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbInventoryStockPercent> getKbInventoryStockPercentByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 盘点看板_批量添加最近7天盘点准确率
	 * @param kbInventoryStockPercents
	 */
	void addKbInventoryStockPercent(List<KbInventoryStockPercent> kbInventoryStockPercents);

	/**
	 * 盘点看板_查询所有当日盘亏信息
	 * @return
	 */
	List<KbInventoryTodayLoss> getKbInventoryTodayLoss();

	/**
	 * 盘点看板_批量删除当日盘亏信息
	 * @param kvKbInventoryTodayLosseList
	 */
	void deleteKbInventoryTodayLoss(List<KbInventoryTodayLoss> kbKbInventoryTodayLosseList);

	/**
	 * 盘点看板_查询当日盘亏信息
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbInventoryTodayLoss> getKbInventoryTodayLossByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 盘点看板_批量添加当日盘亏信息
	 * @param kbInventoryTodayLosses
	 */
	void addKbInventoryTodayLoss(List<KbInventoryTodayLoss> kbInventoryTodayLosses);

	/**
	 * 盘点看板_查询所有当日盘盈信息
	 * @return
	 */
	List<KbInventoryTodayProfit> getKbInventoryTodayProfit();

	/**
	 * 盘点看板_批量删除当日盘盈信息
	 * @param kvKbInventoryTodayLosseList
	 */
	void deleteKbInventoryTodayProfit(List<KbInventoryTodayProfit> kbKbInventoryTodayLosseList);

	/**
	 * 盘点看板_查询当日盘盈信息
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbInventoryTodayProfit> getKbInventoryTodayProfitByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 盘点看板_批量删除当日盘盈信息
	 * @param kbInventoryTodayLosses
	 */
	void addKbInventoryTodayProfit(List<KbInventoryTodayProfit> kbInventoryTodayLosses);

}
