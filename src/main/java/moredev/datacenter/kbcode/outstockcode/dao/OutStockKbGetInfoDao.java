package moredev.datacenter.kbcode.outstockcode.dao;

import java.util.List;

import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocInfo;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocStatus;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockInventoryRate;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockItemQty;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockTodayTime;

public interface OutStockKbGetInfoDao {

	/**
	 * 出货看板_销售发货单信息
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbOutStockDocInfo> getKbOutStockDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 出货看板_当天单据的状态占比
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbOutStockDocStatus> getKbOutStockDocStatusByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 出货看板_当天发货产品的数量TOP5
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbOutStockItemQty> getKbOutStockItemQtyByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 出货看板_当天单据发货耗时TOP5
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbOutStockTodayTime> getKbOutStockTodayTimeByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 出货看板_最近7天库存周转率
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbOutStockInventoryRate> getkbOutStockInventoryRateByAreaIdAndDataAuth(String areaId, String dataAuth);

}
