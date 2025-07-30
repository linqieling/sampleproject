package moredev.configinfo.ipqcinspection.dao.impl;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.db.EnumDbType;

import moredev.configinfo.ipqcinspection.dao.IQmIpqcItemDao;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcItem;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcScheme;

/**
 * @ClassName
 * @Description: IQPC巡检项目
 * @version v1.0
 * @author lgh
 * @date 2023年2月27日
 */
@Repository
public class IQmIpqcItemDaoImpl  implements IQmIpqcItemDao{

	@Override
	public int isExistIpqcItemCode(String ipqcItemCode, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<QmIpqcItem> qIWrapper=WrapperBuilder.create(QmIpqcItem.class);
		qIWrapper.eq(QmIpqcItem::getIpqcItemCode, ipqcItemCode)
				.eq(QmIpqcItem::getDataAuth, dataAuth);
		int count =(int) ServiceFacade.getDaoSupport().count(qIWrapper);
		return count;
	}

	@Override
	public List<Map<String, Object>> getAreaCa(String areaSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT AREA_SN,\r\n" + 
				"       PARENT_SN,\r\n" + 
				"       DATA_AUTH,\r\n" + 
				"       CALENDAR_ID,\r\n" + 
				"       CALENDAR_NAME,\r\n" + 
				"       TO_CHAR(START_DATE, 'YYYY-MM-DD') START_DATE,\r\n" + 
				"       TO_CHAR(END_DATE, 'YYYY-MM-DD') END_DATE,\r\n" + 
				"       AREA_TYPE,\r\n" + 
				"       CAL_AREA_SN,\r\n" + 
				"       PRODUCT_STEP\r\n" + 
				"  FROM V_APS_CALENDAR_INFO V1\r\n" + 
				" WHERE DATA_AUTH = ?\r\n" + 
				"   AND AREA_SN = ?\r\n" + 
				"ORDER BY AREA_TYPE DESC";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth,areaSn);
		return queryForMapList;
	}

	@Override
	public List<Map<String, Object>> getFactoryCalendarInfo(String areaSn, String calendarId) {
		// TODO Auto-generated method stub
		Map<String , Object> map=new HashMap<String, Object>();
		String sql="SELECT T2.CALENDAR_NAME,\r\n" + 
				"       :AREASN AREA_SN,\r\n" + 
				"       T1.WORK_CLASS,\r\n" + 
				"       T1.WORK_TIME,\r\n" + 
				"       (TO_CHAR( T1.WORK_BEGIN, 'SSSSS') - TO_CHAR(TRUNC( T1.WORK_BEGIN, 'DD'), 'SSSSS')) AS  BEGIN_TIME,\r\n" + 
				"       (TO_CHAR( T1.WORK_END, 'SSSSS') - TO_CHAR(TRUNC( T1.WORK_END, 'DD'), 'SSSSS')) AS END_TIME,\r\n" + 
				"       T1.CROSS_DAY IS_CROSS_DAY\r\n" + 
				"  FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
				"  LEFT JOIN T_CO_CALENDAR T2\r\n" + 
				"    ON T1.CALENDAR_ID = T2.ID\r\n" + 
				" WHERE T2.ID = :CALENDARID";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			sql="SELECT T2.CALENDAR_NAME,\r\n" + 
					"       :AREASN AREA_SN,\r\n" + 
					"       T1.WORK_CLASS,\r\n" + 
					"       T1.WORK_TIME,\r\n" + 
					"        (EXTRACT(EPOCH FROM  T1.WORK_BEGIN) - EXTRACT(EPOCH FROM DATE_TRUNC('day',  T1.WORK_BEGIN))) AS BEGIN_TIME,\r\n" + 
					"       (EXTRACT(EPOCH FROM  T1.WORK_END) - EXTRACT(EPOCH FROM DATE_TRUNC('day',  T1.WORK_END))) AS END_TIME,\r\n" + 
					"       T1.CROSS_DAY IS_CROSS_DAY\r\n" + 
					"  FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
					"  LEFT JOIN T_CO_CALENDAR T2\r\n" + 
					"    ON T1.CALENDAR_ID = T2.ID\r\n" + 
					" WHERE T2.ID = :CALENDARID";
		}
		map.put("AREASN",areaSn); 
        map.put("CALENDARID",calendarId);
        List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
		return queryForMapList;
	}

	@Override
	public List<Map<String, Object>> getFactoryCalendarInfo1(String areaSn, String dataAuth) {
		// TODO Auto-generated method stub
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			String sql="WITH TEMP AS\r\n" + 
					" (SELECT T2.CALENDAR_NAME,\r\n" + 
					"         T2.AREA_SN,\r\n" + 
					"         T1.WORK_CLASS,\r\n" + 
					"         T1.WORK_TIME,\r\n" + 
					"         T1.WORK_BEGIN BEGIN_TIME,\r\n" + 
					"         T1.WORK_END  END_TIME,\r\n" + 
					"         T1.CROSS_DAY IS_CROSS_DAY\r\n" + 
					"    FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
					"    LEFT JOIN (SELECT *\r\n" + 
					"                FROM (SELECT T.AREA_SN,\r\n" + 
					"                             CALENDAR_ID,\r\n" + 
					"                             CALENDAR_NAME,\r\n" + 
					"                             T.DATA_AUTH,\r\n" + 
					"                             PRODUCT_STEP,\r\n" + 
					"                             T.AREA_TYPE, ROW_NUMBER() OVER(PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC) RN\r\n" + 
					"                        FROM V_APS_CALENDAR_INFO T\r\n" + 
					"                       WHERE 1 = 1\r\n" + 
					"                         AND T.START_DATE <= now()\r\n" + 
					"                         AND T.END_DATE >= now()\r\n" + 
					"                       GROUP BY T.AREA_SN,\r\n" + 
					"                                CALENDAR_ID,\r\n" + 
					"                                CALENDAR_NAME,\r\n" + 
					"                                PRODUCT_STEP,\r\n" + 
					"                                T.AREA_TYPE,\r\n" + 
					"                                T.DATA_AUTH) A\r\n" + 
					"               WHERE RN = 1) T2\r\n" + 
					"      ON T1.CALENDAR_ID = T2.CALENDAR_ID\r\n" + 
					"   WHERE T2.AREA_SN = ? \r\n" + 
					"      OR T2.AREA_SN = \r\n" + 
					"         (SELECT PARENT_SN FROM T_CO_AREA WHERE AREA_SN = ?)\r\n" + 
					"      OR T2.AREA_SN IN\r\n" + 
					"         (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN = ?)\r\n" + 
					"     AND T1.DATA_AUTH = ?)\r\n" + 
					"SELECT CALENDAR_NAME,\r\n" + 
					"       STRING_AGG(AREA_SN, ',') AREA_SN,\r\n" + 
					"       WORK_CLASS,\r\n" + 
					"       WORK_TIME,\r\n" + 
					"      (EXTRACT(EPOCH FROM  BEGIN_TIME) - EXTRACT(EPOCH FROM DATE_TRUNC('day',  BEGIN_TIME)))AS BEGIN_TIME,\r\n" + 
					"      (EXTRACT(EPOCH FROM  END_TIME) - EXTRACT(EPOCH FROM DATE_TRUNC('day',  END_TIME)))AS END_TIME\r\n" + 
					"  FROM TEMP\r\n" + 
					" GROUP BY CALENDAR_NAME, WORK_CLASS, WORK_TIME, BEGIN_TIME, END_TIME\r\n" + 
					" ORDER BY CALENDAR_NAME, WORK_TIME, BEGIN_TIME ";
			List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,areaSn,areaSn,areaSn,dataAuth);
			return queryForMapList;
		}else {
			String sql="WITH TEMP AS\r\n" + 
					" (SELECT T2.CALENDAR_NAME,\r\n" + 
					"         T2.AREA_SN,\r\n" + 
					"         T1.WORK_CLASS,\r\n" + 
					"         T1.WORK_TIME,\r\n" + 
					"         T1.WORK_BEGIN BEGIN_TIME,\r\n" + 
					"         T1.WORK_END  END_TIME,\r\n" + 
					"         T1.CROSS_DAY IS_CROSS_DAY\r\n" + 
					"    FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
					"    LEFT JOIN (SELECT *\r\n" + 
					"                FROM (SELECT T.AREA_SN,\r\n" + 
					"                             CALENDAR_ID,\r\n" + 
					"                             CALENDAR_NAME,\r\n" + 
					"                             T.DATA_AUTH,\r\n" + 
					"                             PRODUCT_STEP,\r\n" + 
					"                             T.AREA_TYPE, ROW_NUMBER() OVER(PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC) RN\r\n" + 
					"                        FROM V_APS_CALENDAR_INFO T\r\n" + 
					"                       WHERE 1 = 1\r\n" + 
					"                         AND T.START_DATE <= TRUNC(SYSDATE)\r\n" + 
					"                         AND T.END_DATE >= TRUNC(SYSDATE)\r\n" + 
					"                       GROUP BY T.AREA_SN,\r\n" + 
					"                                CALENDAR_ID,\r\n" + 
					"                                CALENDAR_NAME,\r\n" + 
					"                                PRODUCT_STEP,\r\n" + 
					"                                T.AREA_TYPE,\r\n" + 
					"                                T.DATA_AUTH)\r\n" + 
					"               WHERE RN = 1) T2\r\n" + 
					"      ON T1.CALENDAR_ID = T2.CALENDAR_ID\r\n" + 
					"   WHERE T2.AREA_SN = ? \r\n" + 
					"      OR T2.AREA_SN = \r\n" + 
					"         (SELECT PARENT_SN FROM T_CO_AREA WHERE AREA_SN = ?)\r\n" + 
					"      OR T2.AREA_SN IN\r\n" + 
					"         (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN = ?)\r\n" + 
					"     AND T1.DATA_AUTH = ?)\r\n" + 
					"SELECT CALENDAR_NAME,\r\n" + 
					"       LISTAGG(AREA_SN, ',') WITHIN GROUP(ORDER BY AREA_SN) AREA_SN,\r\n" + 
					"       WORK_CLASS,\r\n" + 
					"       WORK_TIME,\r\n" + 
					"       (TO_CHAR( BEGIN_TIME, 'SSSSS') - TO_CHAR(TRUNC( BEGIN_TIME, 'DD'), 'SSSSS')) AS BEGIN_TIME,\r\n" + 
					"       (TO_CHAR( END_TIME, 'SSSSS') - TO_CHAR(TRUNC( END_TIME, 'DD'), 'SSSSS')) AS END_TIME\r\n" + 
					"  FROM TEMP\r\n" + 
					" GROUP BY CALENDAR_NAME, WORK_CLASS, WORK_TIME, BEGIN_TIME, END_TIME\r\n" + 
					" ORDER BY CALENDAR_NAME, WORK_TIME, BEGIN_TIME ";
			List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,areaSn,areaSn,areaSn,dataAuth);
			return queryForMapList;
		}
	}

	@Override
	public int getInspectionPlanByArea(String areaSn, String itemCodeId, String dataAuth,String id) {
		// TODO Auto-generated method stub
		IWrapper<QmIpqcScheme> qIWrapper=WrapperBuilder.create(QmIpqcScheme.class);
		qIWrapper.eq(QmIpqcScheme::getAreaSn, areaSn)
		.eq(QmIpqcScheme::getModelCodeId, itemCodeId)
		.eq(QmIpqcScheme::getDataAuth,dataAuth)
		.neq(StrKit.isNotBlank(id), QmIpqcScheme::getId, id);
		int count = (int)ServiceFacade.getDaoSupport().count(qIWrapper);
		return count;
	}

	@Override
	public int getInspectionPlanBySchemeName(String schemeName, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<QmIpqcScheme> qIWrapper=WrapperBuilder.create(QmIpqcScheme.class);
		qIWrapper.eq(QmIpqcScheme::getSchemeName, schemeName)
		.eq(QmIpqcScheme::getDataAuth,dataAuth);
		int count = (int)ServiceFacade.getDaoSupport().count(qIWrapper);
		return count;
	}

	@Override
	public List<QmIpqcScheme> getInspectionPlanByArea(String areaSn, String modelCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		
		IWrapper<QmIpqcScheme> qIWrapper=WrapperBuilder.create(QmIpqcScheme.class);
		qIWrapper.eq(QmIpqcScheme::getAreaSn, areaSn)
		.eq(QmIpqcScheme::getModelCodeId, modelCodeId)
		.eq(QmIpqcScheme::getStatus, "1")
		.eq(QmIpqcScheme::getDataAuth, dataAuth);
		List<QmIpqcScheme> lIpqcSchemes = ServiceFacade.getDaoSupport().queryForBeanList(qIWrapper);
		return lIpqcSchemes;
	}
	
	

}
