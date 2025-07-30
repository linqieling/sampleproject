package moredev.datacenter.kbcode.workshopcode.dao;

import java.util.List;
import java.util.Map;

import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopBasicInfo;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopMoNumberInfo;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopPassRate;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopProductCompare;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopProductNum;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopQualityTrend;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopTimeProduct;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopTopFiveBad;
import moredev.datacenter.kbcode.workshopcode.model.entity.KbWorkShopWarnInfo;

public interface WorkShopKbDao {

	/**
	 * 车间看板_查询所有车间基础信息
	 * @return
	 */
	List<KbWorkShopBasicInfo> getKbWorkShopBasicInfo();

	/**
	 * 车间看板_批量删除所有车间基础信息
	 * @param kbLineDocBasicInfoList
	 */
	void deleteKbWorkShopBasicInfo(List<KbWorkShopBasicInfo> kbLineDocBasicInfoList);

	/**
	 * 车间看板_查询所有制令单信息区域
	 * @return
	 */
	List<KbWorkShopMoNumberInfo> getKbWorkShopMoNumberInfo();

	/**
	 * 车间看板_批量删除制令单信息区域
	 * @param kbWorkShopMoNumberInfos
	 */
	void deleteKbWorkShopMoNumberInfo(List<KbWorkShopMoNumberInfo> kbWorkShopMoNumberInfos);

	/**
	 * 车间看板_查询制令单信息区域
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopMoNumberInfo> getKbWorkShopMoNumberInfoByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_批量添加制令单信息区域
	 * @param kbWorkShopWarnInfos
	 */
	void addKbWorkShopMoNumberInfo(List<KbWorkShopMoNumberInfo> kbWorkShopMoNumberInfos);

	/**
	 * PPM计算
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<Map<String, Object>> getPpmValueByWorkShopIdAndDataAuth(String workShopId, String kbDataAuth,String dateStr);
	/**
	 * 车间看板_添加制令单信息区域
	 * @param kbWorkShopBasicInfo
	 */
	void addKbWorkShopBasicInfo(KbWorkShopBasicInfo kbWorkShopBasicInfo);

	/**
	 * 车间看板_批量查询预警信息
	 * @return
	 */
	List<KbWorkShopWarnInfo> getKbWorkShopWarnInfo();

	/**
	 * 车间看板_批量删除预警信息
	 * @param kbWorkShopWarnInfoList
	 */
	void deleteKbWorkShopWarnInfo(List<KbWorkShopWarnInfo> kbWorkShopWarnInfoList);

	/**
	 * 车间看板_查询预警信息
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopWarnInfo> getKbWorkShopWarnInfoByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_批量添加预警信息
	 * @param kbWorkShopWarnInfos
	 */
	void addKbWorkShopWarnInfo(List<KbWorkShopWarnInfo> kbWorkShopWarnInfos);

	/**
	 * 车间看板_批量查询产品生产数量
	 * @return
	 */
	List<KbWorkShopProductNum> getKbWorkShopProductNum();

	/**
	 * 车间看板_批量删除产品生产数量
	 * @param kbWorkShopProductNumList
	 */
	void deleteKbWorkShopProductNum(List<KbWorkShopProductNum> kbWorkShopProductNumList);

	/**
	 * 车间看板_查询产品生产数量
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopProductNum> getKbWorkShopProductNumByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_批量删除产品生产数量
	 * @param kbWorkShopProductNums
	 */
	void addKbWorkShopProductNum(List<KbWorkShopProductNum> kbWorkShopProductNums);

	/**
	 * 车间看板_批量查询前五大不良
	 * @return
	 */
	List<KbWorkShopTopFiveBad> getKbWorkShopTopFiveBad();

	/**
	 * 车间看板_批量删除前五大不良
	 * @param kbWorkShopTopFiveBadList
	 */
	void deleteKbWorkShopTopFiveBad(List<KbWorkShopTopFiveBad> kbWorkShopTopFiveBadList);

	/**
	 * 车间看板_查询前五大不良
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopTopFiveBad> getKbWorkShopTopFiveBadByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_批量添加前五大不良
	 * @param kbWorkShopTopFiveBads
	 */
	void addKbWorkShopTopFiveBad(List<KbWorkShopTopFiveBad> kbWorkShopTopFiveBads);

	/**
	 * 车间看板_批量查询时段产量
	 * @return
	 */
	List<KbWorkShopTimeProduct> getKbWorkShopTimeProduct();

	/**
	 * 车间看板_批量删除时段产量
	 * @param kbWorkShopTimeProductList
	 */
	void deleteKbWorkShopTimeProduct(List<KbWorkShopTimeProduct> kbWorkShopTimeProductList);

	/**
	 * 车间看板_查询时段产量
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopTimeProduct> getKbWorkShopTimeProductByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_批量添加时段产量
	 * @param kbWorkShopTimeProducts
	 */
	void addKbWorkShopTimeProduct(List<KbWorkShopTimeProduct> kbWorkShopTimeProducts);

	/**
	 * 车间看板_生产效率对比
	 * @return
	 */
	List<KbWorkShopQualityTrend> getKbWorkShopQualityTrend();

	/**
	 * 车间看板_生产效率对比
	 * @param kbWorkShopQualityTrendList
	 */
	void deleteKbWorkShopQualityTrend(List<KbWorkShopQualityTrend> kbWorkShopQualityTrendList);

	/**
	 * 车间看板_生产效率对比
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopQualityTrend> getKbWorkShopQualityTrendByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_生产效率对比
	 * @param kbWorkShopQualityTrends
	 */
	void addKbWorkShopQualityTrend(List<KbWorkShopQualityTrend> kbWorkShopQualityTrends);

	/**
	 * 车间看板_批量查询线体产量对比
	 * @return
	 */
	List<KbWorkShopProductCompare> getKbWorkShopProductCompare();

	/**
	 * 车间看板_批量删除线体产量对比
	 * @param kbWorkShopProductCompareList
	 */
	void deleteKbWorkShopProductCompare(List<KbWorkShopProductCompare> kbWorkShopProductCompareList);

	/**
	 * 车间看板_查询线体产量对比
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopProductCompare> getKbWorkShopProductCompareByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_批量添加线体产量对比
	 * @param kbWorkShopProductCompares
	 */
	void addKbWorkShopProductCompare(List<KbWorkShopProductCompare> kbWorkShopProductCompares);

	/**
	 * 车间看板_批量查询生产直通率
	 * @return
	 */
	List<KbWorkShopPassRate> getKbWorkShopPassRate();

	/**
	 * 车间看板_批量删除生产直通率
	 * @param kbWorkShopPassRateList
	 */
	void deleteKbWorkShopPassRate(List<KbWorkShopPassRate> kbWorkShopPassRateList);

	/**
	 * 车间看板_查询生产直通率
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbWorkShopPassRate> getKbWorkShopPassRateByAreaIdAndDataAuth(String workShopId, String kbDataAuth);

	/**
	 * 车间看板_批量添加生产直通率
	 * @param kbWorkShopPassRates
	 */
	void addKbWorkShopPassRate(List<KbWorkShopPassRate> kbWorkShopPassRates);
	
	/**
	 * 车间看板_查询新生产直通率
	 * @param workShopId
	 * @param kbDataAuth
	 * @return
	 */
	List<Map<String, Object>> workShopPassRate(String workShopId, String kbDataAuth);
	
	
	/**
	 * 制令单区域的FPY
	 * @param dataAuth
	 * @param whId
	 * @return
	 */
	List<Map<String, Object>> kanbanMoFPYInfo(String dataAuth, String whId);


}
