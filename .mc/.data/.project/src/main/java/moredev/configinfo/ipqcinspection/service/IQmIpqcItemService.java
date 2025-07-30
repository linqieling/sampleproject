package moredev.configinfo.ipqcinspection.service;

import java.util.List;
import java.util.Map;


import moredev.configinfo.ipqcinspection.model.entity.QmIpqcScheme;

public interface IQmIpqcItemService  {

	/**
	 * 
	 * 
	 *  判断项目代码是否存 
	 * lgh
	 * */
	int isExistIpqcItemCode(String ipqcItemCode, String dataAuth);

	/**@Description: TODO 获取工厂日历信息
	 * @param areaType
	 * @param areaSn
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月28日 
	 */
	List<Map<String, Object>> getFactoryCalendarInfo(String areaType, String areaSn);

	/**@Description: 判断同一个巡检区域下是否存在形同的产品料号
	 * @param areaSn
	 * @param itemCodeId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月1日 
	 */
	int getInspectionPlanByArea(String areaSn, String modelCodeId, String dataAuth,String id);

	/**@Description: 判断 巡检方案是否存相同的的方案名称
	 * @param schemeName
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月1日 
	 */
	int getInspectionPlanBySchemeName(String schemeName, String dataAuth);

	/**@Description: 判断巡检方案是否启用
	 * @param areaSn
	 * @param modelCodeId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月6日 
	 */
	List<QmIpqcScheme> getInspectionPlanByArea(String areaSn, String modelCodeId, String dataAuth);



}
