package moredev.configinfo.smtinspection.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.db.EnumDbType;

import moredev.configinfo.smtinspection.dao.IQmSmtQcSchemeDao;
import moredev.configinfo.smtinspection.model.entity.QmSmtQcScheme;
import moredev.configinfo.smtinspection.model.entity.QmSmtQcSchemeTime;

@Repository
public class QmSmtQcSchemeDaoImpl implements IQmSmtQcSchemeDao {

	@Override
	public List<QmSmtQcScheme> checkBySchemeName(QmSmtQcScheme qcScheme) {
		// TODO Auto-generated method stub
		List<QmSmtQcScheme> resList = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(QmSmtQcScheme.class)
				.eq(QmSmtQcScheme::getDataAuth, qcScheme.getDataAuth())
				.eq(QmSmtQcScheme::getSchemeName, qcScheme.getSchemeName())
				.neq(StrKit.isNotEmpty(qcScheme.getId()), QmSmtQcScheme::getId,qcScheme.getId()));
		
		return resList;
	}

	@Override
	public List<QmSmtQcScheme> checkByDefault(QmSmtQcScheme qcScheme) {
		// TODO Auto-generated method stub
		List<QmSmtQcScheme> resList = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(QmSmtQcScheme.class)
				.eq(QmSmtQcScheme::getDataAuth, qcScheme.getDataAuth())
				.eq(QmSmtQcScheme::getIsDefault, "Y")
				.neq(StrKit.isNotEmpty(qcScheme.getId()), QmSmtQcScheme::getId,qcScheme.getId()));
		return resList;
	}

	@Override
	public List<Map<String, Object>> getFactoryCalendarInfo(String projectStep, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "";
		if(EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "SELECT\r\n" + 
					"    T2.CALENDAR_NAME,\r\n" + 
					"    T2.AREA_TYPE,\r\n" + 
					"    T2.AREA_SN,\r\n" + 
					"    T1.WORK_CLASS,\r\n" + 
					"    T1.WORK_TIME,\r\n" + 
					"(EXTRACT(EPOCH FROM T1.WORK_BEGIN) - EXTRACT(EPOCH FROM DATE_TRUNC('day', T1.WORK_BEGIN))) AS WORK_BEGIN,\r\n" + 
					"(EXTRACT(EPOCH FROM T1.WORK_END) - EXTRACT(EPOCH FROM DATE_TRUNC('day', T1.WORK_END))) AS WORK_END,\r\n" + 
					"    T1.CROSS_DAY\r\n" + 
					"FROM\r\n" + 
					"    T_CO_CALENDAR_WORKTIME T1\r\n" + 
					"LEFT JOIN\r\n" + 
					"    (\r\n" + 
					"        SELECT\r\n" + 
					"            *\r\n" + 
					"        FROM\r\n" + 
					"            (\r\n" + 
					"                SELECT\r\n" + 
					"                    T.AREA_SN,\r\n" + 
					"                    CALENDAR_ID,\r\n" + 
					"                    CALENDAR_NAME,\r\n" + 
					"                    T.DATA_AUTH,\r\n" + 
					"                    PRODUCT_STEP,\r\n" + 
					"                    T.AREA_TYPE,\r\n" + 
					"                    ROW_NUMBER() OVER (PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC) RN\r\n" + 
					"                FROM\r\n" + 
					"                    V_APS_CALENDAR_INFO T\r\n" + 
					"                WHERE\r\n" + 
					"                    T.START_DATE <= CURRENT_DATE\r\n" + 
					"                    AND T.END_DATE >= CURRENT_DATE\r\n" + 
					"                GROUP BY\r\n" + 
					"                    T.AREA_SN,\r\n" + 
					"                    CALENDAR_ID,\r\n" + 
					"                    CALENDAR_NAME,\r\n" + 
					"                    PRODUCT_STEP,\r\n" + 
					"                    T.AREA_TYPE,\r\n" + 
					"                    T.DATA_AUTH\r\n" + 
					"            ) subquery\r\n" + 
					"        WHERE\r\n" + 
					"            RN = 1\r\n" + 
					"    ) T2\r\n" + 
					"ON\r\n" + 
					"    T1.CALENDAR_ID = T2.CALENDAR_ID\r\n" + 
					"WHERE \r\n" + 
					"    T2.PRODUCT_STEP = ?\r\n" + 
					"    AND T2.DATA_AUTH = ? \r\n" + 
					"GROUP BY \r\n" + 
					"    CALENDAR_NAME,\r\n" + 
					"    T1.WORK_CLASS,\r\n" + 
					"    T1.WORK_TIME,\r\n" + 
					"		WORK_BEGIN,\r\n" + 
					"		WORK_END,\r\n" + 
					"    T2.AREA_TYPE,\r\n" + 
					"    T2.AREA_SN,\r\n" + 
					"    T1.CROSS_DAY\r\n" + 
					"ORDER BY\r\n" + 
					"    CALENDAR_NAME,\r\n" + 
					"    AREA_SN,\r\n" + 
					"    WORK_BEGIN";
		}else {
			sql = "SELECT \r\n" + 
					"	T2.CALENDAR_NAME,\r\n" + 
					"	T2.AREA_TYPE,\r\n" + 
					"	T2.AREA_SN,\r\n" + 
					"	T1.WORK_CLASS,\r\n" + 
					"	T1.WORK_TIME,\r\n" + 
					"  (TO_CHAR(T1.WORK_BEGIN, 'SSSSS') - TO_CHAR(TRUNC(T1.WORK_BEGIN, 'DD'), 'SSSSS')) AS WORK_BEGIN,\r\n" + 
					"	(TO_CHAR(T1.WORK_END, 'SSSSS') - TO_CHAR(TRUNC(T1.WORK_END, 'DD'), 'SSSSS')) AS WORK_END,\r\n" + 
					"	T1.CROSS_DAY\r\n" + 
					"FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
					"LEFT JOIN \r\n" + 
					"	(SELECT *\r\n" + 
					"	FROM \r\n" + 
					"		(SELECT \r\n" + 
					"			T.AREA_SN,\r\n" + 
					"			CALENDAR_ID,\r\n" + 
					"			CALENDAR_NAME,\r\n" + 
					"			T.DATA_AUTH,\r\n" + 
					"			PRODUCT_STEP,\r\n" + 
					"			T.AREA_TYPE, \r\n" + 
					"			ROW_NUMBER() OVER(PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC) RN\r\n" + 
					"		FROM \r\n" + 
					"			V_APS_CALENDAR_INFO T\r\n" + 
					"		WHERE \r\n" + 
					"			1 = 1\r\n" + 
					"			AND T.START_DATE <= TRUNC(SYSDATE)\r\n" + 
					"			AND T.END_DATE >= TRUNC(SYSDATE)\r\n" + 
					"		GROUP BY \r\n" + 
					"			T.AREA_SN,\r\n" + 
					"			CALENDAR_ID,\r\n" + 
					"			CALENDAR_NAME,\r\n" + 
					"			PRODUCT_STEP,\r\n" + 
					"			T.AREA_TYPE,\r\n" + 
					"			T.DATA_AUTH\r\n" + 
					"		)\r\n" + 
					"	WHERE RN = 1) T2\r\n" + 
					"ON T1.CALENDAR_ID = T2.CALENDAR_ID\r\n" + 
					"WHERE \r\n" + 
					"	1 = 1\r\n" + 
					"	AND T2.PRODUCT_STEP = ? \r\n" + 
					"	AND T2.DATA_AUTH = ? \r\n" + 
					"GROUP BY \r\n" + 
					"	CALENDAR_NAME,\r\n" + 
					"	T1.WORK_CLASS,\r\n" + 
					"	T1.WORK_TIME,\r\n" + 
					"	WORK_BEGIN,\r\n" + 
					"	WORK_END,\r\n" + 
					"	T2.AREA_TYPE,\r\n" + 
					"	T2.AREA_SN,\r\n" + 
					"	T1.CROSS_DAY\r\n" + 
					"ORDER BY \r\n" + 
					"	CALENDAR_NAME, AREA_SN, WORK_BEGIN\r\n" ;
		}
		
		List<Map<String,Object>> resList = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[]{projectStep,dataAuth});
		
		return resList;
	}

	@Override
	public List<QmSmtQcSchemeTime> getQmSmtQcSchemeTimesBySchemeId(String schemeId, String dataAuth) {
		List<QmSmtQcSchemeTime> resList = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(QmSmtQcSchemeTime.class)
				.eq(QmSmtQcSchemeTime::getDataAuth,dataAuth )
				.eq(QmSmtQcSchemeTime::getSchemeId, schemeId));
		return resList;
	}

}
