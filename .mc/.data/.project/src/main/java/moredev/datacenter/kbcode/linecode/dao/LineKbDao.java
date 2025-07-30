package moredev.datacenter.kbcode.linecode.dao;

import java.util.List;
import java.util.Map;

import moredev.datacenter.kbcode.linecode.model.entity.KbLineDocBasicInfo;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineLowWarning;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineMassPassRate;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTimeProduction;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTopFiveBadRate;

public interface LineKbDao {

	/**
	 * 线体看板_基本信息展示区域
	 * 
	 * @return
	 */
	List<KbLineDocBasicInfo> getKbLineDocBasicInfo();

	/**
	 * 线体看板_批量删除基本信息展示区域
	 * 
	 * @param kbLineDocBasicInfos
	 */
	void deleteKbLineDocBasicInfo(List<KbLineDocBasicInfo> kbLineDocBasicInfos);

	/**
	 * 线体看板_基本信息展示区域
	 * 
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbLineDocBasicInfo> getKbLineDocBasicInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 计算在制数
	 * @param areaId
	 * @param kbDataAuth
	 * @param moNumber
	 * @return
	 */
	int getKbWipPackCount(String areaId, String kbDataAuth, String moNumber);

	/**
	 * 线体看板_批量添加基本信息展示区域
	 * @param kbOutStockDocInfos
	 */
	void addKbLineDocBasicInfo(List<KbLineDocBasicInfo> kbLineDocBasicInfos);

	/**
	 * 线体看板_查询所有低位预警
	 * @return
	 */
	List<KbLineLowWarning> getKbLineLowWarning();

	/**
	 * 线体看板_删除所有低位预警
	 * @param kbLowWarningList
	 */
	void deleteKbLineLowWarning(List<KbLineLowWarning> kbLowWarningList);

	/**
	 * 线体看板_查询低位预警
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbLineLowWarning> getKbLineLowWarningByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 线体看板_批量添加低位预警
	 * @param kbLineLowWarnings
	 */
	void addKbLineLowWarning(List<KbLineLowWarning> kbLineLowWarnings);

	/**
	 * 线体看板_时段产量
	 * @return
	 */
	List<KbLineTimeProduction> getKbLineTimeProduction();

	/**
	 * 线体看板_时段产量
	 * @param kbLineTimeProductionList
	 */
	void deleteKbLineTimeProduction(List<KbLineTimeProduction> kbLineTimeProductionList);

	/**
	 * 线体看板_时段产量
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbLineTimeProduction> getKbLineTimeProductionByAreaIdAndDataAuth(String areaId, String kbDataAuth);


	/**
	 * 线体看板_时段产量
	 * @param kbLineTimeProductions
	 */
	void addKbLineTimeProduction(List<KbLineTimeProduction> kbLineTimeProductions);

	/**
	 * 线体看板_查询所有前五大不良
	 * @return
	 */
	List<KbLineTopFiveBadRate> getKbLineTopFiveBadRate();

	/**
	 * 线体看板_删除所有前五大不良
	 * @param kbLineFiveBadRateList
	 */
	void deleteKbLineTopFiveBadRate(List<KbLineTopFiveBadRate> kbLineFiveBadRateList);

	/**
	 * 线体看板_查询前五大不良
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbLineTopFiveBadRate> getKbLineTopFiveBadRateByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 线体看板_批量添加前五大不良
	 * @param kbLineFiveBadRates
	 */
	void addKbLineTopFiveBadRate(List<KbLineTopFiveBadRate> kbLineFiveBadRates);

	/**
	 * 线体看板_查询所有质量直通率
	 * @return
	 */
	List<KbLineMassPassRate> getKbLineMassPassRate();

	/**
	 * 线体看板_批量删除质量直通率
	 * @param kbLineMassPassRateList
	 */
	void deleteKbLineMassPassRate(List<KbLineMassPassRate> kbLineMassPassRateList);

	/**
	 * 线体看板_查询质量直通率
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbLineMassPassRate> getKbLineMassPassRateByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**
	 * 线体看板_批量添加质量直通率
	 * @param kbLineMassPassRates
	 */
	void addKbLineMassPassRate(List<KbLineMassPassRate> kbLineMassPassRates);

	/**是否存在在线制令单中
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	int  getExistOnlineMoNumber(String areaId, String kbDataAuth);

	/**
	 * 计算uph
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	Map<String, Object> getUphByAreaIdAndDataAuth(String areaId, String kbDataAuth);
	
	
	/** 新的方式计算质量直通率数据
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<Map<String, Object>> massPassRate(String areaId, String kbDataAuth);

}
