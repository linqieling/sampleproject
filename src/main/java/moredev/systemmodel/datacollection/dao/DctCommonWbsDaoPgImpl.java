package moredev.systemmodel.datacollection.dao;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.common.tools.StrKit;

import moredev.systemmodel.datacollection.model.vo.CalendarVo;
import moredev.systemmodel.datacollection.model.vo.GroupQulityVo;
import moredev.systemmodel.datacollection.model.vo.TopFiveVo;
import moredev.systemmodel.datacollection.model.vo.WorkGroupVo;

@Repository
//@Conditional(PostgreSQLCondition.class)
public class DctCommonWbsDaoPgImpl extends DctCommonWbsDaoImpl {

	@Override
	public List<WorkGroupVo> getWorkGroupInfo(String parentSn, String groupCode, String dataAuth) {
		// TODO Auto-generated method stub
		StringBuilder sql = new StringBuilder();
		sql.append("   SELECT T.PTIME, T.PVALUE, T.AREA_SN, T.GROUP_CODE");
		sql.append("     FROM (SELECT TO_CHAR(A.BEGIN_TIME, 'HH24') AS PTIME,");
		sql.append("                  COALESCE(SUM(COALESCE(A.OK_QTY, 0) +");
		sql.append("                               COALESCE(A.OK_QTY_2, 0)),");
		sql.append("                           0) AS PVALUE,");
		sql.append("                  B.AREA_SN,");
		sql.append("                  A.GROUP_CODE");
		sql.append("             FROM T_MID_GROUP_STATISTIC A");
		sql.append("             LEFT JOIN T_CO_AREA B");
		sql.append("               ON A.AREA_SN = B.ID");
		sql.append("            WHERE 1 = 1");

		List<Object> list = new ArrayList<Object>();
		String sqlWhere = "";
		if (StrKit.isNotBlank(parentSn)) {
		    String[] areaSn = parentSn.split(",");
		    for (String sn : areaSn) {
		        sqlWhere += StrKit.isBlank(sqlWhere) ? " AND B.AREA_SN  IN (? " : ",?";
		        list.add(sn);

		    }
		    sqlWhere += " ) ";
		}
		sql.append(sqlWhere + " AND  A.WORK_DATE>=current_date::date       "
		        + " GROUP BY B.AREA_SN,TO_CHAR(A.BEGIN_TIME,'HH24'),A.GROUP_CODE " + " ) T  "
		        + " ORDER BY T.AREA_SN, T.PTIME ASC ");
		
		return getJdbcDaoSupport().queryForBeanList(sql.toString(), list.toArray(), WorkGroupVo.class);
	}

	@Override
	public List<TopFiveVo> getTopFiveError(String workStation, String dataAuth) {
		// TODO Auto-generated method stub
		String[] workId = workStation.split(",");
		List<Object> list = new ArrayList<Object>();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT T.ERROR_CODE AS ERROR_CODE,");
		sql.append("       T.ERROR_NAME,");
		sql.append("       T.ERROR_NUM AS EC_POINT_QTY,");
		sql.append("       T.WORK_STATIONSN ");
		sql.append(" FROM (");
		sql.append("    SELECT A.ERROR_CODE,");
		sql.append("           B.ERROR_NAME,");
		sql.append("           A.WORK_STATIONSN,");
		sql.append("           COALESCE(SUM(A.EC_POINT_QTY), 0) AS ERROR_NUM,");
		sql.append("           DENSE_RANK() OVER(PARTITION BY A.WORK_STATIONSN ORDER BY COALESCE(SUM(A.EC_POINT_QTY), 0) DESC) AS ROW_NUM");
		sql.append("      FROM T_WIP_ERROR A");
		sql.append("      LEFT JOIN T_CO_ERROR_CODE B");
		sql.append("        ON A.ERROR_CODE = B.ERROR_CODE");
		sql.append("       AND A.DATA_AUTH = B.DATA_AUTH");
		sql.append("     WHERE A.DATA_STATUS <> '-1'");
		sql.append("       AND A.EC_POINT_QTY IS NOT NULL");
		
		if (StrKit.isNotBlank(workStation)) {
			sql.append("           AND A.WORK_STATIONID IN (");
			for (String workStationId : workId) {
				sql.append("?,");
				list.add(workStationId);
			}
			sql.deleteCharAt(sql.length()-1);
			sql.append(")");
		}
		
		sql.append("       AND TO_CHAR(A.TEST_TIME, 'YYYY-MM-DD') = TO_CHAR(CURRENT_DATE, 'YYYY-MM-DD') ");
		sql.append("     GROUP BY A.WORK_STATIONSN, A.ERROR_CODE, B.ERROR_NAME");
		sql.append(") T ");
		sql.append(" WHERE ROW_NUM <= 5;");

		return getJdbcDaoSupport().queryForBeanList(sql.toString(), list.toArray(), TopFiveVo.class);
	}

	@Override
	public List<CalendarVo> getCalendarByAreaSN(String dataAuth, String areaSn) {
		// TODO Auto-generated method stub
		String sql = "SELECT CASE\r\n" + "		\r\n" + "	WHEN T\r\n" + "		.WORK_BEGIN > T.WORK_END THEN\r\n"
				+ "			TO_CHAR( now( ), 'yyyy-MM-dd' ) \r\n" + "			WHEN T.WORK_BEGIN <= T.WORK_END \r\n"
				+ "			AND T.CROSS_DAY = 'Y' THEN\r\n"
				+ "				TO_CHAR( now( ) - (1 || 'day' ) ::INTERVAL, 'yyyy-MM-dd' ) ELSE TO_CHAR( now( ), 'yyyy-MM-dd' ) \r\n"
				+ "				END AS M_WORK_DATE,\r\n" + "			T2.AREA_SN \r\n" + "		FROM\r\n"
				+ "			T_CO_CALENDAR_WORKTIME\r\n"
				+ "			T LEFT JOIN T_CO_CALENDAR T1 ON T1.ID = T.CALENDAR_ID\r\n"
				+ "			JOIN T_CO_CALENDAR_LINE T2 ON T1.ID = T2.CALENDAR_ID \r\n" + "		WHERE\r\n"
				+ "			F_C_GET_INIT_DATE ( now()::TIMESTAMP ) >= WORK_BEGIN \r\n"
				+ "			AND F_C_GET_INIT_DATE ( now()::TIMESTAMP ) <\r\n" + "		CASE\r\n"
				+ "				\r\n" + "				WHEN WORK_END < WORK_BEGIN THEN\r\n"
				+ "				now( ) + (1 || 'day' ) ::INTERVAL ELSE now( ) \r\n" + "			END \r\n"
				+ "			AND T1.MONTH_BEGIN :: NUMERIC <= TO_CHAR( now( ), 'MM' ) :: NUMERIC \r\n"
				+ "	AND T1.MONTH_END :: NUMERIC >= TO_CHAR( now( ), 'MM' ) :: NUMERIC";
		return getJdbcDaoSupport().queryForBeanList(sql, CalendarVo.class);
	}

	@Override
	public List<GroupQulityVo> getGroupQulityNum(String workDate, String areaSn, String groupCode, String dataAuth,
			String moNumber) {
		// TODO Auto-generated method stub
		StringBuilder sql = new StringBuilder();
		sql.append(" SELECT ");
		sql.append("    T2.AREA_SN,");
		sql.append("    COALESCE(SUM(T.OK_QTY), 0) + COALESCE(SUM(T.OK_QTY_2), 0) AS OK_PCS,");
		sql.append("    COALESCE(SUM(T.NG_QTY), 0) AS NG_PCS,");
		sql.append("    T.GROUP_CODE");
		sql.append(" FROM ");
		sql.append("    T_MID_GROUP_STATISTIC T");
		sql.append(" LEFT JOIN ");
		sql.append("    T_CO_AREA T2 ON T.AREA_SN = T2.ID");
		sql.append(" WHERE ");
		sql.append("    T.WORK_DATE >= CURRENT_DATE::DATE");

		String sqlWhere = "";
		List<Object> list = new ArrayList<Object>();
		if (StrKit.isNotBlank(areaSn)) {
			String[] areaSns = areaSn.split(",");
			for (String sn : areaSns) {
				sqlWhere += StrKit.isBlank(sqlWhere) ? " AND T.AREA_SN IN (? " : ",?";
				list.add(sn);
			}
			sqlWhere += " ) ";
		}
		sql.append(sqlWhere + " group by T2.AREA_SN,T.GROUP_CODE ");
		return getJdbcDaoSupport().queryForBeanList(sql.toString(),list.toArray(), GroupQulityVo.class);
	}

}
