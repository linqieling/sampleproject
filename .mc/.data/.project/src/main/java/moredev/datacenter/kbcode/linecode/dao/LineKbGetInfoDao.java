package moredev.datacenter.kbcode.linecode.dao;

import java.util.List;

import moredev.datacenter.kbcode.linecode.model.entity.KbLineDocBasicInfo;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineLowWarning;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineMassPassRate;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTimeProduction;
import moredev.datacenter.kbcode.linecode.model.entity.KbLineTopFiveBadRate;

public interface LineKbGetInfoDao {

	/**
	 * 线体看板_基本信息展示区域
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbLineDocBasicInfo> getKbLineDocBasicInfoByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 线体看板_低位预警
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbLineLowWarning> getkbLineLowWarningsByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 线体看板_时段产量
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbLineTimeProduction> getlbLineTimeProductionsByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 线体看板_前五大不良
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbLineTopFiveBadRate> getkbLineTopFiveBadRatesByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**
	 * 线体看板_质量直通率
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbLineMassPassRate> getkbLineMassPassRateByAreaIdAndDataAuth(String areaId, String dataAuth);


}
