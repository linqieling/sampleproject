package moredev.datacenter.quality.dao;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.alibaba.druid.util.StringUtils;
import com.martiansoftware.jsap.ParseException;
import com.more.fw.sdk.ServiceFacade;
public class InspectionReportDao {
	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	
	/**
	 * @Description: 获取品质校验效率报表数据(按时间)
	 * @Param:modelAction
	 * @Return: map
	 * @Author: cgc
	 */
	public static List<Map<String, Object>> getInspectEfficiency(String dataAuthParam,String flag,String testUser,String testStep, String beginDate, String endDate) throws ParseException
	{
		// 查询条件
		Calendar cd = null;
		// 日期前置
		String dateSql = "";
		// 月份前置
		String monthSql = "";
		// 周前置
		String weekSql = "";

		// 作业数
		String accordSql = "";
		String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
		if ("pg".equals(sqlLanguage)) {
			accordSql = "SELECT\r\n" + "	SUM( COALESCE ( T.REAL_QTY, 0 ) ) REAL_QTY,\r\n"
					+ "	 SUM(COALESCE(ROUND(\r\n" + 
					"               cast( EXTRACT(epoch FROM ( (T.TEST_END_TIME - T.SEND_END_TIME)))/3600 as NUMERIC),\r\n" + 
					"                                  2),\r\n" + 
					"                            0)) CONSUME_TIME,"
					+ "";
		} else {
			accordSql = "SELECT SUM(COALESCE(T.REAL_QTY, 0)) REAL_QTY,\r\n"
					+ "                           SUM(COALESCE(ROUND((T.TEST_END_TIME - T.SEND_END_TIME) * 24,\r\n"
					+ "                                         2),\r\n"
					+ "                                   0)) CONSUME_TIME, ";
		}

		String allSqlHead = "";
		try {
			// 查询条件 筛选时间
			if ("day".equals(flag)) {
				if (beginDate != null && endDate != null) {
					accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_QM_INSPECT_INFO T ";
				}

			} else if ("week".equals(flag)) {
				// 查询工厂日历确定周首日
				cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
				//int weekRaw = getWeekFirstDay(dataAuthParam);
				int weekRaw = 1;
				cd.setFirstDayOfWeek(weekRaw);
				if (beginDate != null && endDate != null) {
					accordSql += " TO_CHAR(T.CREATE_TIME,'MM-dd') as STATIS_DATE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_QM_INSPECT_INFO T ";
				}
			} else if ("month".equals(flag)) {
				if (beginDate != null && endDate != null) {
					accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_QM_INSPECT_INFO T ";
				}
			}

			accordSql += "		LEFT JOIN T_CO_ITEM T3 ON T.ITEM_CODE_ID = T3.ID \r\n" + 
					"	WHERE\r\n" + 
					"		T.STATUS IN ( '4', '5' ) ";

			String endString = "";

			if (!StringUtils.isEmpty(testUser)) {
				accordSql += " AND T.TEST_USER = '"+ testUser +"'";
			}
			if (!StringUtils.isEmpty(testStep)) {
				accordSql += " AND T.TEST_STEP = '" + testStep + "'";
			}

			if (!StringUtils.isEmpty(dataAuthParam)) {
				accordSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
			}

			if (beginDate != null && endDate != null) {
				if ("pg".equals(sqlLanguage)) {
					dateSql = "FROM(SELECT " + "				to_char( to_date( '" + beginDate
							+ "', 'yyyy-MM-dd' ) :: TIMESTAMP + ( ROW_NUMBER ( ) OVER ( ) - 1 || 'day' ) :: INTERVAL, 'MM-dd' ) AS TIME, "
							+ "				to_char( to_date( '" + beginDate
							+ "', 'yyyy-MM-dd' ) :: TIMESTAMP + ( ROW_NUMBER ( ) OVER ( ) - 1 || 'day' ) :: INTERVAL, 'yyyy-MM-dd' ) "
							+ "				AS TEMP_DATE FROM generate_series ( '" + beginDate + "' :: DATE, '"
							+ endDate + "', '1 days' ) ) C LEFT JOIN (";

					weekSql = " FROM(select to_char( to_date( '" + beginDate
							+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'day')::interval, 'mm-dd' ) AS TIME,\r\n"
							+ "    to_char( to_date( '" + beginDate
							+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'day')::interval, 'yyyy-MM-dd' ) AS TEMP_DATE,\r\n"
							+ "		to_char( to_date( '" + beginDate
							+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'day')::interval, 'yyyy' ) AS YEAR \r\n"
							+ " from \r\n" + " generate_series('" + beginDate + "'::date,'" + endDate
							+ "', '1 days') as dual) C LEFT JOIN (";

					monthSql = " FROM(select to_char( to_date( '" + beginDate
							+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'MONTHS')::interval, 'yyyy-MM' ) AS TIME,\r\n"
							+ "    to_char( to_date( '" + beginDate
							+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'MONTHS')::interval, 'yyyy-MM' ) AS TEMP_DATE \r\n"
							+ " from generate_series('" + beginDate + "'::date,'" + endDate
							+ "', '1 MONTHS') as dual) C LEFT JOIN (";
				} else {
					dateSql = " FROM (select to_char(to_date('" + beginDate
							+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-mm-dd') as TIME,             \r\n" + " to_char(to_date('"
							+ beginDate
							+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
							+ "trunc(to_date('" + endDate + "', 'yyyy/mm/dd') - to_date('" + beginDate
							+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

					weekSql = " FROM (select to_char(to_date('" + beginDate
							+ "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
							+ beginDate + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
							+ beginDate
							+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
							+ " trunc(to_date('" + endDate + "', 'yyyy/mm/dd') - to_date('" + beginDate
							+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

					monthSql = " FROM (select to_char(add_months(to_date('" + beginDate
							+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TIME,             \r\n"
							+ "to_char(add_months(to_date('" + beginDate
							+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
							+ "MONTHS_BETWEEN(to_date('" + endDate + "', 'yyyy/mm/dd'),to_date('" + beginDate
							+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";
				}

				accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('" + endDate +"','yyyy-MM-dd') ";
			}

			if ("day".equals(flag)) {
				if (beginDate != null && endDate != null) {
					endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
				}
				// 修改 去掉条件结构中完全相同的实现的代码
				accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + "               C.TEMP_DATE,\r\n"
						+ "               COALESCE(B.REAL_QTY, 0) AS REAL_QTY,\r\n"
						+ "               COALESCE(B.CONSUME_TIME, 0) AS CONSUME_TIME " + dateSql + accordSql
						+ endString;

			} else if ("week".equals(flag)) {
				if (beginDate != null && endDate != null) {
					endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'MM-dd'),TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'MM-dd'))B ON B.STATIS_DATE = C.TIME ";
				}
				// 修改 去掉条件结构中完全相同的实现的代码
				accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + "               C.TEMP_DATE,\r\n"
						+ "               COALESCE(B.REAL_QTY, 0) AS REAL_QTY,\r\n"
						+ "               COALESCE(B.CONSUME_TIME, 0) AS CONSUME_TIME " + weekSql + accordSql
						+ endString;
			} else if ("month".equals(flag)) {

				if (beginDate != null && endDate != null) {
					endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
				}
				// 修改 去掉重复的if条件结构里面完全相同的实现
				accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + "               C.TEMP_DATE,\r\n"
						+ "               COALESCE(B.REAL_QTY, 0) AS REAL_QTY,\r\n"
						+ "               COALESCE(B.CONSUME_TIME, 0) AS CONSUME_TIME " + monthSql + accordSql
						+ endString;
			}
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,\r\n" + "       TEMP_A.TEMP_DATE,\r\n"
					+ "       TEMP_A.REAL_QTY,\r\n" + "       TEMP_A.CONSUME_TIME ";
			String accuracySql = allSqlHead + " FROM ( " + accordSql + ") TEMP_A\r\n"
					+ "  ORDER BY TEMP_A.STATIS_DATE ";
			List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(accuracySql);
			if ("week".equals(flag)) {
				if (dataList != null && dataList.size() > 0) {
					Map<String, Object> result = new HashMap<String, Object>();
					for (int i = 0; i < dataList.size(); i++) {
						Map map = dataList.get(i);
						Date date = null;
						date = sdf.parse(map.get("TEMP_DATE").toString());
						cd.setTime(date);
						int week = cd.get(Calendar.WEEK_OF_YEAR);
						map.put("WEEK", week);
					}
					Map<String, List<Map>> glist = dataList.stream()
							.collect(Collectors.groupingBy(e -> e.get("WEEK").toString()));
					dataList.clear();
					glist.forEach((k, slist) -> {
						Map<String, Object> nmap = new HashMap<String, Object>();
						IntSummaryStatistics sumaa = slist.stream()
								.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("REAL_QTY").toString())));
						DoubleSummaryStatistics sumbb = slist.stream().collect(
								Collectors.summarizingDouble(e -> Double.valueOf(e.get("CONSUME_TIME").toString())));
						nmap.put("STATIS_DATE", slist.get(0).get("WEEK"));// 统计日期
						nmap.put("TEMP_DATE", slist.get(0).get("YEAR"));// 临时日期，排序用
						nmap.put("REAL_QTY", sumaa.getSum());// 检验数量（实抽数量)
						nmap.put("CONSUME_TIME", sumbb.getSum());// 检验耗时
						// BigDecimal sumaCount = new BigDecimal(sumaa.getSum());
						// 修改 不应使用“ BigDecimal (double)” ，使用BigDecimal.valueOf(d);
						BigDecimal sumaCount = BigDecimal.valueOf(sumaa.getSum());
						dataList.add(nmap);
					});
				}
			}
			return dataList;
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("出错啦");
		}
		return null;
	}
	
	/**
	 * @Description: 获取品质校验效率报表数据(按时间)
	 * @Param:modelAction
	 * @Return: map
	 * @Author: cgc
	 */
	public static List<Map<String, Object>>  getInspectEfficiencyTableData(String dataAuthParam,String flag,String testUser,String testStep, String beginDate, String endDate) {
		String sql = "";
		String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
		if ("pg".equals(sqlLanguage)) {
			sql = "SELECT T.DOC_NO, T4.NAME AS TEST_USER, T.ITEM_CODE, SUM(COALESCE(T.REAL_QTY, 0)) REAL_QTY,\r\n" + 
					"                                  SUM(COALESCE(ROUND(\r\n" + 
					"               cast( EXTRACT(epoch FROM ( (T.TEST_END_TIME - T.SEND_END_TIME)))/3600 as NUMERIC),\r\n" + 
					"                                  2),\r\n" + 
					"                            0)) TEST_TIME,\r\n" + 
					"                                   TO_CHAR(T.CREATE_TIME, 'yyyy-MM-dd') AS OPEN_TIME \r\n" + 
					"                              FROM T_QM_INSPECT_INFO T \r\n" + 
					"                              LEFT JOIN T_CO_ITEM T3 \r\n" + 
					"                                ON T.ITEM_CODE = T3.ITEM_CODE\r\n" + 
					"                               AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"                              LEFT JOIN SY_USER T4\r\n" + 
					"    							 ON T.TEST_USER = T4.ID\r\n" + 
					"                             WHERE T.STATUS IN ('4', '5')";
		} else {
			sql = "SELECT\r\n" + 
					"	T.CREATE_TIME,\r\n" + 
					"	T.DATA_AUTH,\r\n" + 
					"	T.TEST_STEP,\r\n" + 
					"	T.DOC_NO,\r\n" + 
					"	T4.NAME AS TEST_USER,\r\n" + 
					"	T3.ITEM_CODE,\r\n" + 
					"	COALESCE( T.REAL_QTY, 0 )  REAL_QTY,\r\n" + 
					"	COALESCE( ROUND( ( T.TEST_END_TIME - T.SEND_END_TIME ) * 24, 2 ), 0 )  TEST_TIME,\r\n" + 
					"	TO_CHAR( T.CREATE_TIME, 'yyyy-MM-dd' ) AS OPEN_TIME \r\n" + 
					"FROM\r\n" + 
					"	T_QM_INSPECT_INFO T\r\n" + 
					"	LEFT JOIN T_CO_ITEM T3 ON T.ITEM_CODE_ID = T3.ID\r\n" + 
					"	LEFT JOIN SY_USER T4 ON T.TEST_USER = T4.ID \r\n" + 
					"WHERE\r\n" + 
					"	T.STATUS IN ( '4', '5' ) ";
		}
				
		if (!StringUtils.isEmpty(testUser)) {
				sql += " AND T.TEST_USER = ? ";
		}
		if (!StringUtils.isEmpty(testStep) ) {
			sql += " AND T.TEST_STEP = ? ";
		}
		if (!StringUtils.isEmpty(dataAuthParam)) {
			sql += " AND T.DATA_AUTH = ? ";
		}
		if (beginDate != null && endDate != null) {
			sql += " AND TO_DATE(TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),'yyyy-MM-dd') BETWEEN TO_DATE('"+beginDate+"','yyyy-MM-dd') AND  TO_DATE('"+endDate+"','yyyy-MM-dd') ";
		}
		sql += "  ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),T.DOC_NO,T.ITEM_CODE,T4.NAME";

		List<Map<String, Object>> resultList = ServiceFacade.getDaoSupport().queryForMapList(sql);
		return resultList;
	}
}
