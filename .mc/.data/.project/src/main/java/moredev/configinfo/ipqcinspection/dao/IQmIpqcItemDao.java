package moredev.configinfo.ipqcinspection.dao;

import java.util.List;
import java.util.Map;



import moredev.configinfo.ipqcinspection.model.entity.QmIpqcScheme;

/**
 * @ClassName
 * @Description: IQPC巡检项目
 * @version v1.0
 * @author lgh
 * @date 2023年2月27日
 */
public interface IQmIpqcItemDao {

	int isExistIpqcItemCode(String ipqcItemCode, String dataAuth);

	List<Map<String, Object>> getAreaCa(String areaSn, String dataAuth);

	List<Map<String, Object>> getFactoryCalendarInfo(String areaSn, String calendarId);

	List<Map<String, Object>> getFactoryCalendarInfo1(String areaSn, String dataAuth);

	int getInspectionPlanByArea(String areaSn, String itemCodeId, String dataAuth,String id);

	int getInspectionPlanBySchemeName(String schemeName, String dataAuth);

	List<QmIpqcScheme> getInspectionPlanByArea(String areaSn, String modelCodeId, String dataAuth);

}
