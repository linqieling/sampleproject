package moredev.datacenter.quality.dao;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @ClassName: IpqcInspectionReportDao
 * @Description: Ipqc品质报表
 * @author nyj
 * @date 2023-05-08 17:27:29
 */
@Component
public class IpqcInspectionReportDao {


	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

	/**
	 * @Description: 获取IPQC合格率报表数据(按时间)
	 * @param dataAuth 组织机构
	 * @param flag 统计类型 日 周 月
	 * @param targetAccuracy 基线
	 * @return map
	 * @ChangeLog: 2022-6-29 hys 创建方法
	 */
	public List<Map<String, Object>> getIpqcPassRate(String dataAuth, String flag, String targetAccuracy, Map<String, String> queryParamMap) throws Exception {
		// 数据库类型
		String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		// 验证参数
		if (StrKit.isBlank(targetAccuracy)) {
			targetAccuracy = "";
		}

		// 查询条件
		Map dataMap = new HashMap();
		Calendar cd = null;

		String createTimeBeginParam = queryParamMap.get("createTimeBeginParam");
		String createTimeEndParam = queryParamMap.get("createTimeEndParam");
		String areaTypeParam = queryParamMap.get("areaType");
		String areaSnParam = queryParamMap.get("areaSn");

		// 日期前置
		String dateSql = "";
		// 月份前置
		String monthSql = "";
		// 周前置
		String weekSql = "";

		// 允收批数/拒收批数/让步接收批数/部分接收批数
		String accordSql = "";
		if ("pg".equals(sqlLanguage)) {
			accordSql += "SELECT D.* FROM ( "
					+ " SELECT  COUNT ( CASE T.TEST_RESULT WHEN '1' THEN DOC_NO END )  AS ACCEPT_COUNT, "+
					"			COUNT ( CASE T.TEST_RESULT WHEN '2' THEN DOC_NO END ) AS REJECT_COUNT, "  ;
		}else {
			accordSql = "SELECT D.* FROM (SELECT * FROM (SELECT COUNT(T.DOC_NO) AS ACO_COUNT, T.TEST_RESULT, ";
		}

		// 所有检验批
		String totalSql = "SELECT COUNT(T.DOC_NO) AS TOTAL_COUNT, ";

		String allSqlHead = "";

		// 查询条件 筛选时间
		if ("day".equals(flag)) {
			if (StrKit.isNotBlank(createTimeBeginParam)) {
				totalSql += "TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_QM_IPQC_DOC T  ";
				accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM  ";
			}
		} else if ("week".equals(flag)) {
			// 查询工厂日历确定周首日
			cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
			int weekRaw = getWeekFirstDay(dataAuth);
			cd.setFirstDayOfWeek(weekRaw);
			if (StrKit.isNotBlank(createTimeBeginParam)) {
				totalSql += "TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_QM_IPQC_DOC T ";
				accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM  ";
			}
		} else if ("month".equals(flag)) {
			if (StrKit.isNotBlank(createTimeBeginParam)) {
				totalSql += "TO_CHAR(T.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_QM_IPQC_DOC T  ";
				accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM  ";
			}
		}
		accordSql += " (SELECT A.CREATE_TIME,\r\n" +
				"                                            A.DOC_NO,\r\n" +
				"                                            A.MODEL_CODE_ID,\r\n" +
				"                                            A.TEST_RESULT,\r\n" +
				"                                            A.STATUS,\r\n" +
				"                                            A.AREA_SN,\r\n" +
				"                                            A.DATA_AUTH\r\n"
				+ "                                          FROM T_QM_IPQC_DOC A\r\n"
//				+ "                                         WHERE A.TEST_RESULT = '1'\r\n"
				+ ") T ";
		totalSql += "LEFT JOIN T_CO_BOM T2 ON T.MODEL_CODE_ID = T2.ID " +
				" LEFT JOIN T_CO_ITEM T3 ON T2.ITEM_CODE_ID = T3.ID"
				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T.AREA_SN = T4.AREA_SN\r\n"
				+ "   AND T.DATA_AUTH = T4.DATA_AUTH" + " WHERE \r\n" + "    T.STATUS = '4'  \r\n"
				+ "   AND T.CREATE_TIME IS NOT NULL ";

		accordSql += "LEFT JOIN T_CO_BOM T2 ON T.MODEL_CODE_ID = T2.ID " +
				" LEFT JOIN T_CO_ITEM T3 ON T2.ITEM_CODE_ID = T3.ID"
				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T.AREA_SN = T4.AREA_SN\r\n"
				+ "   AND T.DATA_AUTH = T4.DATA_AUTH" + "    WHERE  T.STATUS = '4' \r\n"
				+ "      AND T.CREATE_TIME IS NOT NULL ";

		String endString = "";
		String endString2 = "";

		if (StrKit.isNotBlank(areaTypeParam)) {
			totalSql += " AND T4.AREA_TYPE =:areaType";
			accordSql += " AND T4.AREA_TYPE =:areaType";
			dataMap.put("areaType", areaTypeParam);
		}

		if (StrKit.isNotBlank(areaSnParam)) {
			totalSql += " AND T.AREA_SN =:areaSn";
			accordSql += " AND T.AREA_SN =:areaSn";
			dataMap.put("areaSn", areaSnParam);
		}

		if (StrKit.isNotBlank(dataAuth)) {
			totalSql += " AND T.DATA_AUTH =:DATA_AUTH_T ";
			accordSql += " AND T.DATA_AUTH =:DATA_AUTH_A ";
			dataMap.put("DATA_AUTH_T", dataAuth);
			dataMap.put("DATA_AUTH_A", dataAuth);
		} else {
			totalSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_T )  ";
			accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_A )  ";
			dataMap.put("USER_ID_T", userPrincipal.getUserId());
			dataMap.put("USER_ID_A", userPrincipal.getUserId());
		}

		if (StrKit.isNotBlank(createTimeBeginParam)) {
			if ("pg".equals(sqlLanguage)) {
				dateSql = " 		FROM(SELECT " +
						"				to_char( to_date( '"+createTimeBeginParam+"', 'yyyy-MM-dd' ) :: TIMESTAMP + ( ROW_NUMBER ( ) OVER ( ) - 1 || 'day' ) :: INTERVAL, 'yyyy-MM-dd' ) AS TIME, " +
						"				to_char( to_date( '"+createTimeBeginParam+"', 'yyyy-MM-dd' ) :: TIMESTAMP + ( ROW_NUMBER ( ) OVER ( ) - 1 || 'day' ) :: INTERVAL, 'yyyy-MM-dd' ) " +
						"				AS TEMP_DATE FROM generate_series ( '"+createTimeBeginParam+"' :: DATE, '"+createTimeEndParam+"', '1 days' ) ) C LEFT JOIN (";

				weekSql = " FROM(select to_char( to_date( '" + createTimeBeginParam
						+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'day')::interval, 'yyyy-MM-dd' ) AS TIME,\r\n"
						+ "    to_char( to_date( '" + createTimeBeginParam
						+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'day')::interval, 'yyyy-MM-dd' ) AS TEMP_DATE,\r\n"
						+ "		to_char( to_date( '" + createTimeBeginParam
						+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'day')::interval, 'yyyy' ) AS YEAR \r\n"
						+ " from \r\n" + " generate_series('"+createTimeBeginParam+"'::date,'" + createTimeEndParam
						+ "', '1 days') as dual) C LEFT JOIN (";

				monthSql = " FROM(select to_char( to_date( '" + createTimeBeginParam
						+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'MONTHS')::interval, 'yyyy-MM' ) AS TIME,\r\n"
						+ "    to_char( to_date( '" + createTimeBeginParam
						+ "', 'yyyy-MM-dd' )::timestamp + (row_number() over()-1||'MONTHS')::interval, 'yyyy-MM' ) AS TEMP_DATE \r\n"
						+ " from generate_series('" + createTimeBeginParam + "'::date,'" + createTimeEndParam
						+ "', '1 MONTHS') as dual) C LEFT JOIN (";
			}else {
				dateSql = " FROM (select to_char(to_date('" + createTimeBeginParam
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ createTimeBeginParam
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ "trunc(to_date('" + createTimeEndParam + "', 'yyyy/mm/dd') - to_date('" + createTimeBeginParam
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				weekSql = " FROM (select to_char(to_date('" + createTimeBeginParam
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ createTimeBeginParam + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
						+ createTimeBeginParam
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ " trunc(to_date('" + createTimeEndParam + "', 'yyyy/mm/dd') - to_date('" + createTimeBeginParam
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				monthSql = " FROM (select to_char(add_months(to_date('" + createTimeBeginParam
						+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TIME,             \r\n"
						+ "to_char(add_months(to_date('" + createTimeBeginParam
						+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
						+ "MONTHS_BETWEEN(to_date('" + createTimeEndParam + "', 'yyyy/mm/dd'),to_date('" + createTimeBeginParam
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";
			}
			totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd') + 1 ";
			dataMap.put("BEGIN_DATE", createTimeBeginParam);
			dataMap.put("END_DATE", createTimeEndParam);

			accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd') + 1 ";
			dataMap.put("BEGIN_DATE_ACO", createTimeBeginParam);
			dataMap.put("END_DATE_ACO", createTimeEndParam);
		}

		if ("day".equals(flag)) {
			if (StrKit.isNotBlank(createTimeBeginParam)) {
				if ("pg".equals(sqlLanguage)) {
					endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') "
							+ ")D )B ON B.STATIS_DATE = C.TIME ORDER BY C.TEMP_DATE";
				}else {
					endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),T.TEST_RESULT ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')) T "
							+ "PIVOT(SUM(ACO_COUNT) FOR TEST_RESULT IN('1' AS ACCEPT_COUNT,\r\n"
							+ "										   '2' AS REJECT_COUNT)))  D )B ON B.STATIS_DATE = C.TIME ";
				}
				endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";

			}

			totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT " + dateSql
					+ totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + "               C.TEMP_DATE,\r\n"
//					+ "               COALESCE(B.CONCESSION_COUNT, 0) AS CONCESSION_COUNT,\r\n"
//					+ "               COALESCE(B.PART_COUNT, 0) AS PART_COUNT,\r\n"
					+ "               COALESCE(B.REJECT_COUNT, 0) AS REJECT_COUNT,\r\n"
					+ "               COALESCE(B.ACCEPT_COUNT, 0) as ACCEPT_COUNT " + dateSql + accordSql + endString2;
			allSqlHead = "SELECT TO_CHAR(TO_DATE(TEMP_A.STATIS_DATE,'yyyy-MM-dd'),'MM-dd') AS STATIS_DATE,\r\n" +
					"       TEMP_A.TEMP_DATE,'";

		} else if ("week".equals(flag)) {
			if (StrKit.isNotBlank(createTimeBeginParam)){
				if ("pg".equals(sqlLanguage)) {
					endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),TO_CHAR(T.CREATE_TIME, 'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') "
							+ ")D )B ON B.STATIS_DATE = C.TIME ";
				}else {
					endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),T.TEST_RESULT,TO_CHAR(T.CREATE_TIME, 'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')) T "
							+ "PIVOT(SUM(ACO_COUNT) FOR TEST_RESULT IN('1' AS ACCEPT_COUNT,\r\n"
							+ "										   '2' AS REJECT_COUNT)))  D )B ON B.STATIS_DATE = C.TIME ";
				}
				endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";

			}

			totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT" + weekSql
					+ totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,              C.TEMP_DATE,"
//					+ "					              COALESCE(B.CONCESSION_COUNT, 0) AS CONCESSION_COUNT,"
//					+ "					              COALESCE(B.PART_COUNT, 0) AS PART_COUNT,"
					+ "					              COALESCE(B.REJECT_COUNT, 0) AS REJECT_COUNT,"
					+ "					              COALESCE(B.ACCEPT_COUNT, 0) as ACCEPT_COUNT , C.YEAR " + weekSql
					+ accordSql + endString2;
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,TEMP_A.YEAR,'";
		} else if ("month".equals(flag)) {

			if (StrKit.isNotBlank(createTimeBeginParam)) {
				if ("pg".equals(sqlLanguage)) {
					endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM') "
							+ ")D )B ON B.STATIS_DATE = C.TIME ";
				}else {
					endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM'),T.TEST_RESULT ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM')) T "
							+ "PIVOT(SUM(ACO_COUNT) FOR TEST_RESULT IN('1' AS ACCEPT_COUNT,\r\n"
							+ "										   '2' AS REJECT_COUNT)))  D )B ON B.STATIS_DATE = C.TIME ";
				}
				endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";

			}
			totalSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT" + monthSql
					+ totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,              C.TEMP_DATE,"
//					+ "					              COALESCE(B.CONCESSION_COUNT, 0) AS CONCESSION_COUNT,"
//					+ "					              COALESCE(B.PART_COUNT, 0) AS PART_COUNT,"
					+ "					              COALESCE(B.REJECT_COUNT, 0) AS REJECT_COUNT,"
					+ "					              COALESCE(B.ACCEPT_COUNT, 0) as ACCEPT_COUNT " + monthSql + accordSql
					+ endString2;
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,'";
		}

		// 获取是否 开关
		String tempSql="";
		if ("pg".equals(sqlLanguage)) {
			tempSql = "ROUND(CASE	COALESCE ( TEMP_B.TOTAL_COUNT, 0 ) \r\n" +
					"			WHEN 0 THEN\r\n" +
					"			0 ELSE COALESCE (  ( TEMP_A.ACCEPT_COUNT ) / TEMP_B.TOTAL_COUNT, 0 ) \r\n" +
					"		END ,  4) * 100 AS PASS_RATE ";
		}else {
			tempSql = "ROUND(DECODE(TEMP_B.TOTAL_COUNT,\r\n" + "                    0,\r\n"
					+ "                    0,\r\n" + "                    (TEMP_A.ACCEPT_COUNT) / TEMP_B.TOTAL_COUNT),\r\n"
					+ "             4) * 100 AS PASS_RATE ";
		}

//		BussParameter bp = new BussParameter();
//		List<Map> tempList = bp.getParameterInfo("QM009", dataAuthParam);
//		if (tempList != null & !tempList.isEmpty()) {
//			String lvr = tempList.get(0).get("VR_VALUE").toString();
//			if ("1".equals(lvr)) {
//				tempSql = "ROUND(DECODE(TEMP_B.TOTAL_COUNT,\r\n" + "                    0,\r\n"
//						+ "                    0,\r\n"
//						+ "                    (TEMP_A.ACCEPT_COUNT+TEMP_A.CONCESSION_COUNT) / TEMP_B.TOTAL_COUNT),\r\n"
//						+ "             4) * 100 AS PASS_RATE ";
//			}
//		}
		if (targetAccuracy == null || "".equals(targetAccuracy)) {
			targetAccuracy = "0";
		}
		String accuracySql = allSqlHead + targetAccuracy + "' AS TARGET_RATE,\r\n"
				+ "       TEMP_A.ACCEPT_COUNT AS ACCEPT_COUNT,\r\n"
//				+ "       TEMP_A.CONCESSION_COUNT,\r\n"
//				+ "       TEMP_A.PART_COUNT,\r\n"
				+ "       TEMP_A.REJECT_COUNT,\r\n"
				+ "       TEMP_B.TOTAL_COUNT, "
				+ tempSql + " FROM ( " + accordSql + ")TEMP_A LEFT JOIN (" + totalSql
				+ ")TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE ORDER BY TEMP_A.STATIS_DATE";
		List<Map<String, Object>> dataList = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(accuracySql, dataMap));
		if ("week".equals(flag)) {
			if (dataList != null && dataList.size() > 0) {
				Map<String, Object> result = new HashMap<String, Object>();

				// 筛选出只有STATIS_DATE字段的数组
				Object[] arr = dataList.stream().map(x -> x.get("STATIS_DATE")).toArray();
				// 新建两个数组
				List<List<String>> wrapList = new ArrayList<List<String>>();
				List<String> contentList = new ArrayList<String>();
				// 长度7个的时候为一组
				for (int i = 0; i < arr.length; i++) {
					contentList.add(arr[i].toString());
					if (contentList.size() == 7) {
						wrapList.add(contentList);
						contentList = new ArrayList<String>();

					} else if (arr.length - 1 == i) {
						wrapList.add(contentList);
					}
				}
				// wrapList:[[11-01, 11-02, 11-03, 11-04, 11-05, 11-06, 11-07], [11-08, 11-09,
				// 11-10, 11-11, 11-12, 11-13, 11-14], [11-15, 11-16, 11-17, 11-18, 11-19,
				// 11-20, 11-21], [11-22, 11-23, 11-24, 11-25, 11-26, 11-27, 11-28], [11-29,
				// 11-30]]
				// contentList:[11-29, 11-30]
				String week;
				for (int i = 0; i < wrapList.size(); i++) {
					List<String> wrapMap = wrapList.get(i);
					week = wrapMap.get(0) + "~" + wrapMap.get(wrapMap.size() - 1);
					System.out.println(week);

					for (int j = 0; j < dataList.size(); j++) {
						long dateStatis = DateKit.parseDate(dataList.get(j).get("STATIS_DATE").toString())
								.getTime();
						long dateFirst = DateKit.parseDate(wrapMap.get(0)).getTime();
						long dateLast = DateKit.parseDate(wrapMap.get(wrapMap.size() - 1)).getTime();

						if (dateStatis >= dateFirst && dateStatis <= dateLast) {
							Map map = dataList.get(j);
							map.put("WEEK", week);
						}

					}
				}

				System.out.println("dataList==>" + dataList);

				/*
				 * for (int i = 0; i < dataList.size(); i++) { Map map = dataList.get(i); Date
				 * date = null; date = sdf.parse(map.get("TEMP_DATE").toString());
				 * cd.setTime(date); int week = cd.get(Calendar.WEEK_OF_YEAR); map.put("WEEK",
				 * week); }
				 */

				Map<String, List<Map>> glist = dataList.stream()
						.collect(Collectors.groupingBy(e -> e.get("WEEK").toString()));
				dataList.clear();
				glist.forEach((k, slist) -> {
					Map<String, Object> nmap = new HashMap<String, Object>();
					IntSummaryStatistics sumcc = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("TOTAL_COUNT").toString())));
					IntSummaryStatistics sumaa = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("ACCEPT_COUNT").toString())));
//					IntSummaryStatistics sumbb = slist.stream().collect(
//							Collectors.summarizingInt(e -> Integer.valueOf(e.get("CONCESSION_COUNT").toString())));
//					IntSummaryStatistics sumdd = slist.stream()
//							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("PART_COUNT").toString())));
					IntSummaryStatistics sumee = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("REJECT_COUNT").toString())));
					nmap.put("STATIS_DATE", slist.get(0).get("WEEK"));// 统计日期
					nmap.put("TEMP_DATE", slist.get(0).get("TEMP_DATE"));// 临时日期，排序用
					nmap.put("TARGET_RATE", slist.get(0).get("TARGET_RATE"));// 目标合格率
					nmap.put("ACCEPT_COUNT", sumaa.getSum());// 允收批数
//					nmap.put("CONCESSION_COUNT", sumbb.getSum());// 让步接收批数
//					nmap.put("PART_COUNT", sumdd.getSum());// 部分接收批数
					nmap.put("REJECT_COUNT", sumee.getSum());// 拒收批数
					nmap.put("TOTAL_COUNT", sumcc.getSum());// 总批数
					BigDecimal sumaCount = BigDecimal.valueOf(sumaa.getSum()*100);
					BigDecimal sumcCount = BigDecimal.valueOf(sumcc.getSum());

					if (sumcc.getSum() * 100 != 0) {
						Double correctRate = sumaCount.divide(sumcCount, 2, BigDecimal.ROUND_HALF_UP).doubleValue();
						nmap.put("PASS_RATE", correctRate);// 合格率
					} else {
						nmap.put("PASS_RATE", 0);// 合格率
					}
					dataList.add(nmap);
				});
			}
		}
		return daoSupport.convertMapKey(dataList, MapKeyCaseType.UPPER);
	}

	/**
	 * @Description:查询工厂日历确定周首日
	 * @Param:
	 * @Return:
	 * @Author: zf
	 * @ChangeLog: 2020-4-16 zf 创建方法
	 *
	 */
	public int getWeekFirstDay(String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int weekRaw = 1;
		String sql = "SELECT SD.VALUE AS WEEK_BEGIN from T_CO_CALENDAR T \r\n" + "LEFT JOIN SY_DICT_VAL SD \r\n"
				+ "ON T.WEEK_BEGIN = SD.CODE AND SD.DICT_CODE='WEEK_BEGIN' "
				+ "WHERE T.IS_DEFAULT='Y' AND T.DATA_AUTH=?  ";
		List<Map<String, Object>> list = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(sql, new Object[] { dataAuth }));
		if (list != null && list.size() > 0) {
			String weekDay = (String) list.get(0).get("WEEK_BEGIN");
			// 转为Calendar的周
			switch (weekDay) {
				case "0":
					weekRaw = 1;
					break;
				case "1":
					weekRaw = 2;
					break;
				case "2":
					weekRaw = 3;
					break;
				case "3":
					weekRaw = 4;
					break;
				case "4":
					weekRaw = 5;
					break;
				case "5":
					weekRaw = 6;
					break;
				case "6":
					weekRaw = 7;
					break;
				default:
					break;
			}
		}
		return weekRaw;
	}

	public List<Map<String, Object>> getIPQCNotGoodData(String dataAuth, Map<String, String> params) {
		Map dataMap = new HashMap();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String createTimeBeginParam = "";
		String createTimeEndParam = "";
		String areaTypeParam = "";
		String areaSnParam = "";

		String sql= "SELECT MAX(SD.NAME) AS DATA_AUTH, T2.IPQC_ITEM_CODE AS BAD_ITEM_CODE,\r\n" +
				"       COALESCE(COUNT(T.ID), 0) AS BAD_ITEM_NUM\r\n" +
				"  FROM T_QM_IPQC_DOC_ITEM T\r\n" +
				"  LEFT JOIN T_QM_IPQC_ITEM T2\r\n" +
				"    ON T2.ID = T.TEST_ITEM_ID\r\n" +
				"   AND T2.DATA_AUTH = T.DATA_AUTH\r\n" +
				"  LEFT JOIN T_QM_IPQC_DOC T3\r\n" +
				"    ON T3.DOC_NO = T.DOC_NO\r\n" +
				"   AND T3.DATA_AUTH = T.DATA_AUTH\r\n" +
				"  LEFT JOIN T_CO_AREA T4\r\n" +
				"    ON T4.AREA_SN = T3.AREA_SN\r\n" +
				"   AND T4.DATA_AUTH = T.DATA_AUTH\r\n" +
				"   LEFT JOIN SY_DEPT SD ON T2.DATA_AUTH = SD.ID\r\n" +
				" WHERE T3.STATUS = '4'\r\n" +
				"   AND T.TEST_RESULT = '2'\r\n";
		if (params != null) {
			createTimeBeginParam = params.get("createTimeBeginParam");
			createTimeEndParam = params.get("createTimeEndParam");
			areaTypeParam = params.get("areaType");
			areaSnParam = params.get("areaSn");
		}
		if (StrKit.isNotBlank(areaTypeParam)) {
			sql += " AND T4.AREA_TYPE = :AREA_TYPE ";
			dataMap.put("AREA_TYPE", areaTypeParam);
		} else if(StrKit.isNotBlank(areaSnParam)) {
			sql += " AND T3.AREA_SN = :AREA_SN ";
			dataMap.put("AREA_SN", areaSnParam);
		}

		if(StrKit.isNotEmpty(createTimeBeginParam) && StrKit.isNotEmpty(createTimeEndParam)) {
			sql += " AND T3.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd')+1 ";
		} else if(StrKit.isNotEmpty(createTimeBeginParam)) {
			sql += " AND T3.CREATE_TIME <= TO_DATE(:END_DATE,'yyyy-MM-dd')+1 ";
		} else if(StrKit.isNotEmpty(createTimeEndParam)) {
			sql += " AND T3.CREATE_TIME >= TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') ";
		}
		dataMap.put("BEGIN_DATE", createTimeBeginParam);
		dataMap.put("END_DATE", createTimeEndParam);

		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T.DATA_AUTH =:DATA_AUTH ";
			dataMap.put("DATA_AUTH", dataAuth);
		} else {
			sql += " AND T.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID )  ";
			dataMap.put("USER_ID", userPrincipal.getUserId());
		}
		sql+=" GROUP BY T2.IPQC_ITEM_CODE";
		List<Map<String, Object>> rsMaps = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(sql, dataMap));
		return rsMaps;
	}

	/**
	 * @Description: 获取Ipqc样本不良率报表数据(按筛选条件)
	 * @Param:modelAction
	 * @Return: map
	 * @Author: sqr
	 * @ChangeLog: 2022-5-16 sqr 创建方法
	 */
	public List<Map<String, Object>> getIPQCNotGoodData2(String dataAuth, String targetAccuracy, Map<String, String> queryParamMap) {
		// 数据库类型
		String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		if (StrKit.isBlank(targetAccuracy)) {
			targetAccuracy = "";
		}
		// 查询条件
		Map dataMap = new HashMap();
		String createTimeBeginParam = queryParamMap.get("createTimeBeginParam");
		String createTimeEndParam = queryParamMap.get("createTimeEndParam");
		String areaTypeParam = queryParamMap.get("areaType");
		String areaSnParam = queryParamMap.get("areaSn");

		// 允收批数/拒收批数/让步接收批数/部分接收批数
		String accordSql = "SELECT D.*\r\n" + "                      FROM (SELECT *\r\n"
				+ "                               FROM (SELECT COALESCE(COUNT(T3.TEST_ITEM_ID),0) AS ACO_COUNT, T3.TEST_RESULT,T.AREA_SN, T4.AREA_NAME AS TEMP_CODE ";

		// 所有检验批
		String totalSql = "SELECT COALESCE(COUNT(T3.TEST_ITEM_ID), 0) AS TOTAL_COUNT,\r\n" +
				"               T.AREA_SN,\r\n" +
				"               T4.AREA_NAME TEMP_CODE ";

		String allSqlHead = "";

		totalSql += " FROM T_QM_IPQC_DOC_ITEM T3\r\n" +
				"          LEFT JOIN T_QM_IPQC_DOC T\r\n" +
				"            ON T.DOC_NO = T3.DOC_NO\r\n" +
				"           AND T.DATA_AUTH = T3.DATA_AUTH ";
		accordSql += "FROM T_QM_IPQC_DOC_ITEM T3\r\n" +
				"                          LEFT JOIN T_QM_IPQC_DOC T\r\n" +
				"                            ON T.DOC_NO = T3.DOC_NO\r\n" +
				"                           AND T.DATA_AUTH = T3.DATA_AUTH ";
		totalSql += " LEFT JOIN T_CO_AREA T4\r\n" +
				"            ON T.AREA_SN = T4.AREA_SN\r\n" +
				"           AND T.DATA_AUTH = T4.DATA_AUTH\r\n" +
				"         WHERE 1 = 1\r\n" +
				"           AND T.STATUS = '4'\r\n" +
				"           AND T.CREATE_TIME IS NOT NULL ";

		accordSql += "  LEFT JOIN T_CO_AREA T4\r\n" +
				"                            ON T.AREA_SN = T4.AREA_SN\r\n" +
				"                           AND T.DATA_AUTH = T4.DATA_AUTH\r\n" +
				"                         WHERE T3.TEST_RESULT IN ('2')\r\n" +
				"                           AND T.STATUS = '4'\r\n" +
//				"                           WHERE T.STATUS = '4'\r\n" +
				"                           AND T.CREATE_TIME IS NOT NULL ";

		if (StrKit.isNotBlank(areaTypeParam)) {
			totalSql += " AND T4.AREA_TYPE = :AREA_TYPE ";
			accordSql += " AND T4.AREA_TYPE = :AREA_TYPE_ACO ";
			dataMap.put("AREA_TYPE", areaTypeParam);
			dataMap.put("AREA_TYPE_ACO", areaTypeParam);
		}

		if (StrKit.isNotBlank(areaSnParam)) {
			totalSql += " AND T4.AREA_SN = :AREA_SN ";
			accordSql += " AND T4.AREA_SN = :AREA_SN_ACO ";
			dataMap.put("AREA_SN", areaSnParam);
			dataMap.put("AREA_SN_ACO", areaSnParam);
		}

		if(StrKit.isNotEmpty(createTimeBeginParam) && StrKit.isNotEmpty(createTimeEndParam)) {
			totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd') + 1 ";
			accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd') + 1 ";
		} else if(StrKit.isNotEmpty(createTimeEndParam)) {
			totalSql += " AND T.CREATE_TIME <= TO_DATE(:END_DATE,'yyyy-MM-dd') + 1 ";
			accordSql += " AND T.CREATE_TIME <= TO_DATE(:END_DATE_ACO,'yyyy-MM-dd') + 1 ";
		} else if(StrKit.isNotEmpty(createTimeBeginParam)) {
			totalSql += " AND T.CREATE_TIME >= TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') ";
			accordSql += " AND T.CREATE_TIME >= TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') ";
		}
		dataMap.put("BEGIN_DATE", createTimeBeginParam);
		dataMap.put("END_DATE", createTimeEndParam);
		dataMap.put("BEGIN_DATE_ACO", createTimeBeginParam);
		dataMap.put("END_DATE_ACO", createTimeEndParam);

		if (StrKit.isNotBlank(dataAuth)) {
			totalSql += " AND T.DATA_AUTH =:DATA_AUTH_T ";
			accordSql += " AND T.DATA_AUTH =:DATA_AUTH_A ";
			dataMap.put("DATA_AUTH_T", dataAuth);
			dataMap.put("DATA_AUTH_A", dataAuth);
		} else {
			totalSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_T )  ";
			accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_A )  ";
			dataMap.put("USER_ID_T", userPrincipal.getUserId());
			dataMap.put("USER_ID_A", userPrincipal.getUserId());
		}

		totalSql = "SELECT B.TEMP_CODE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT,B.AREA_SN FROM (" + totalSql + " GROUP BY T.AREA_SN,T4.AREA_NAME\r\n" +
				"         ORDER BY T.AREA_SN) B ";
		accordSql = "SELECT B.TEMP_CODE,\r\n" + "               COALESCE(B.ACO_COUNT, 0) AS NG_COUNT,B.AREA_SN FROM (\r\n" + accordSql
				+ " GROUP BY T.AREA_SN,T4.AREA_NAME, T3.TEST_RESULT \r\n" +
				"                         ORDER BY T.AREA_SN) T) D) B ";
		allSqlHead = "SELECT TEMP_A.TEMP_CODE,'";

		String tempSql="";
		if ("pg".equals(sqlLanguage)) {
			tempSql = "ROUND(		CASE\r\n" +
					"			COALESCE ( TEMP_B.TOTAL_COUNT, 0 ) \r\n" +
					"			WHEN 0 THEN\r\n" +
					"			0 ELSE COALESCE ( ( TEMP_A.NG_COUNT ) / TEMP_B.TOTAL_COUNT, 0 ) \r\n" +
					"		END,  4) * 100 AS BAD_RATE ";
		}else {
			tempSql = "ROUND(DECODE(TEMP_B.TOTAL_COUNT,\r\n" + "                    0,\r\n"
					+ "                    0,\r\n" + "                    (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT),\r\n"
					+ "             4) * 100 AS BAD_RATE ";
		}

		if (targetAccuracy == null || "".equals(targetAccuracy)) {
			targetAccuracy = "0";
		}
		String accuracySql = allSqlHead + targetAccuracy + "' AS TARGET_RATE,\r\n"
				+ "       TEMP_B.TOTAL_COUNT - TEMP_A.NG_COUNT OK_COUNT, \r\n" + "       TEMP_A.NG_COUNT ,\r\n"
				+ "       TEMP_B.TOTAL_COUNT, " + tempSql + " FROM ( " + accordSql + ")TEMP_A LEFT JOIN (" + totalSql
				+ ")TEMP_B  ON TEMP_A.AREA_SN = TEMP_B.AREA_SN WHERE TEMP_A.TEMP_CODE IS NOT NULL\r\n"
				+ "   AND TEMP_A.TEMP_CODE IS NOT NULL\r\n" + " ORDER BY TEMP_A.TEMP_CODE";
		List<Map<String, Object>> dataList = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(accuracySql, dataMap));
		return dataList;
	}
}