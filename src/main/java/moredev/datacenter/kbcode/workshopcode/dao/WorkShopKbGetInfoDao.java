package moredev.datacenter.kbcode.workshopcode.dao;

import moredev.datacenter.kbcode.workshopcode.model.entity.*;

import java.util.List;
import java.util.Map;

public interface WorkShopKbGetInfoDao {

	/**
	 * 车间看板_车间基础信息
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopBasicInfo> getKbWorkShopBasicInfoByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_制令单信息区域
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopMoNumberInfo> getKbWorkShopMoNumberInfoByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_过站信息
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<Map<String,Object>> getKbWorkShopGroupPassInfoByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_预警信息
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopWarnInfo> getKbWorkShopWarnInfoByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_产品生产数量
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopProductNum> getKbWorkShopProductNumByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_前五大不良
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopTopFiveBad> getKbWorkShopTopFiveBadByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_时段产量
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopTimeProduct> getKbWorkShopTimeProductByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_生产效率对比
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopQualityTrend> getKbWorkShopQualityTrendByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_线体产量对比
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopProductCompare> getKbWorkShopProductCompareByAreaIdAndDataAuth(String workShopId, String dataAuth);

	/**
	 * 车间看板_生产直通率
	 * @param workShopId
	 * @param dataAuth
	 * @return
	 */
	List<KbWorkShopPassRate> getKbWorkShopPassRateByAreaIdAndDataAuth(String workShopId, String dataAuth);

}
