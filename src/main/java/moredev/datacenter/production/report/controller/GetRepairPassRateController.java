package moredev.datacenter.production.report.controller;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;

/**
 * @ClassName: GetRepairPassRateController
 * @Description: 维修合格率分析 报表
 * @author
 * 
 * @date 2023年3月15日
 * 
 */
@RestController
@RequestMapping("/webmvc/api/production/repairPassRate")
public class GetRepairPassRateController {
	private Logger logging = LoggerFactory.getLogger(This.class);

	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	private static SimpleDateFormat sdfYear = new SimpleDateFormat("yyyy");
	private static SimpleDateFormat sdfMonthDay = new SimpleDateFormat("MM-dd");

	@PostMapping("/search")
	@ResponseBody
	public Object search(@RequestBody Map<String, Object> reqMap) {
		String dataAuthParam = StrKit.isEmptyIfStr(reqMap.get("dataAuth")) ? "" : reqMap.get("dataAuth").toString();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String mcDataAuth = "(select dept_id from sy_data_auth where user_id = " + "'" + userId + "')";
		String flag = StrKit.isEmptyIfStr(reqMap.get("flag")) ? "" : reqMap.get("flag").toString();
		String targetAccuracy = StrKit.isEmptyIfStr(reqMap.get("targetAccuracy")) ? ""
				: reqMap.get("targetAccuracy").toString();
		String moNumber = StrKit.isEmptyIfStr(reqMap.get("moNumber")) ? "" : reqMap.get("moNumber").toString();
		String areaSn = StrKit.isEmptyIfStr(reqMap.get("areaSn")) ? "" : reqMap.get("areaSn").toString();
		String areaSnOp = StrKit.isEmptyIfStr(reqMap.get("areaSnOp")) ? "" : reqMap.get("areaSnOp").toString();
		Long beginTimeLong = (Long) reqMap.get("beginTime");
		Long endTimeLong = (Long) reqMap.get("endTime");
		Date beginTimeDate = new Date(beginTimeLong);
		Date endTimeDate = new Date(endTimeLong);
		String beginTime = sdf.format(beginTimeDate);
		String endTime = sdf.format(endTimeDate);
		if (StrKit.isBlank(targetAccuracy)) {
			targetAccuracy = "";
		}
		String dbType = ServiceFacade.getDaoSupport().getDbType().getName();

		// 查询条件
		Map dataMap = new HashMap();
		Calendar cd = null;
		String moNumerSql = "";
		String areaSnSql = "";

		// 返回datalist
		List<Map> testList = new ArrayList<Map>();

		try {
			if (moNumber != null && moNumber.length() > 1) {
				moNumerSql = " and t1.mo_number=:MO_NUMBER";
			}
			// if (areaSn !=null && areaSn.length()>1) {
			// areaSnSql = " and t2.WORKSTATION_SN IN (select area_sn from t_co_area where
			// parent_sn=:AREA_SN)";
			// }

			// zy 2023.09.05 为areaSn字段增加关系符
			if (!StrKit.isBlank(areaSn)) {
				switch (areaSnOp) {
					case "eq":
						areaSnSql = "AND T2.WORKSTATION_SN IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN=:AREA_SN)";
						break;
					case "neq":
						areaSnSql = "AND T2.WORKSTATION_SN NOT IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN=:AREA_SN)";
						break;
					case "Like":
						areaSnSql = "AND T2.WORKSTATION_SN IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN LIKE %:AREA_SN%)";
						break;
					case "LeftLike":
						areaSnSql = "AND T2.WORKSTATION_SN IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN LIKE :AREA_SN%)";
						break;
					case "RighLike":
						areaSnSql = "AND T2.WORKSTATION_SN IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN LIKE %:AREA_SN)";
						break;
					case "isNull":
						areaSnSql = "AND T2.WORKSTATION_SN IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN IS NULL)";
						break;
					case "isNotNull":
						areaSnSql = "AND T2.WORKSTATION_SN IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN IS NOT NULL)";
						break;
					default:
						break;
				}
			}
			String sqlForDate = "";
			if (StrKit.equals("oracle", dbType) || StrKit.equals("dm", dbType)) {
				sqlForDate = "  \r\n"
						+ " SELECT PRO_SN, REPAIR_STATUS, REPAIR_RESULT, TEMP_DATE,TO_CHAR(TO_DATE(TEMP_DATE,'yyyy-MM-dd'),'yyyy') YEAR,TIME\r\n"
						+ "   FROM (SELECT T1.PRO_SN,\r\n" + "                T1.REPAIR_STATUS,\r\n"
						+ "                T1.MO_NUMBER,\r\n" + "                T2.REPAIR_RESULT,\r\n"
						+ "                TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') TESTTIME\r\n"
						+ "           FROM T_WIP_ERROR T1\r\n" + "           JOIN T_WIP_REPAIR T2\r\n"
						+ "             ON T1.ID = T2.WR_ID\r\n" + "            AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
						+ "          WHERE PRO_SN IN\r\n" + "                (SELECT DISTINCT T1.PRO_SN\r\n"
						+ "                   FROM T_WIP_ERROR T1\r\n" + "                   JOIN T_WIP_REPAIR T2\r\n"
						+ "                     ON T1.ID = T2.WR_ID\r\n"
						+ "                    AND T1.DATA_AUTH = T2.DATA_AUTH\r\n";
				if (StrKit.isBlank(dataAuthParam)) {
					sqlForDate += "WHERE T1.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = :USER_ID)   ";
					dataMap.put("USER_ID", userId);

				} else {
					sqlForDate += "WHERE T1.DATA_AUTH = :DATA_AUTH";
					dataMap.put("DATA_AUTH", dataAuthParam);
				}
				sqlForDate += "                    AND T1.REPAIR_STATUS = '2'\r\n"
						+ "                    AND TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') IN\r\n"
						+ "                        (\r\n" + "                         \r\n"
						+ "                         SELECT TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') +\r\n"
						+ "                                         ROWNUM - 1,\r\n"
						+ "                                         'YYYY-MM-DD') AS TEMP_DATE\r\n"
						+ "                           FROM DUAL\r\n"
						+ "                         CONNECT BY ROWNUM <=\r\n"
						+ "                                    TRUNC(TO_DATE(:END_TIME, 'YYYY/MM/DD') -\r\n"
						+ "                                          TO_DATE(:BEGIN_TIME, 'YYYY/MM/DD')) + 1))"
						+ moNumerSql
						+ areaSnSql + ") A\r\n"
						+ "    JOIN (SELECT TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1,\r\n"
						+ "                             'MM-DD') AS TIME,\r\n"
						+ "                     TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1,\r\n"
						+ "                             'YYYY-MM-DD') AS TEMP_DATE\r\n"
						+ "                FROM DUAL\r\n"
						+ "              CONNECT BY ROWNUM <=\r\n"
						+ "                         TRUNC(TO_DATE(:END_TIME, 'YYYY/MM/DD') -\r\n"
						+ "                               TO_DATE(:BEGIN_TIME, 'YYYY/MM/DD')) + 1) B\r\n"
						+ "     ON A.TESTTIME = B.TEMP_DATE\r\n" + "  ORDER BY PRO_SN,TEMP_DATE\r\n" + "";
			} else {
				sqlForDate = "SELECT\r\n" +
						"    PRO_SN,\r\n" +
						"    REPAIR_STATUS,\r\n" +
						"    REPAIR_RESULT,\r\n" +
						"    TEMP_DATE,\r\n" +
						"    TIME\r\n" +
						"FROM\r\n" +
						"    (\r\n" +
						"        SELECT\r\n" +
						"            T1.PRO_SN,\r\n" +
						"            T1.REPAIR_STATUS,\r\n" +
						"            T1.MO_NUMBER,\r\n" +
						"            T2.REPAIR_RESULT,\r\n" +
						"            TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') TESTTIME\r\n" +
						"        FROM\r\n" +
						"            T_WIP_ERROR T1\r\n" +
						"            JOIN T_WIP_REPAIR T2 ON T1.ID = T2.WR_ID\r\n" +
						"            AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
						"        WHERE\r\n" +
						"            PRO_SN IN (\r\n" +
						"                SELECT\r\n" +
						"                    DISTINCT T1.PRO_SN\r\n" +
						"                FROM\r\n" +
						"                    T_WIP_ERROR T1\r\n" +
						"                    JOIN T_WIP_REPAIR T2 ON T1.ID = T2.WR_ID\r\n" +
						"                    AND T1.DATA_AUTH = T2.DATA_AUTH\r\n";
				if (StrKit.isBlank(dataAuthParam)) {
					sqlForDate += " WHERE T1.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = :USER_ID)   ";
					dataMap.put("USER_ID", userId);

				} else {
					sqlForDate += " WHERE T1.DATA_AUTH = :DATA_AUTH";
					dataMap.put("DATA_AUTH", dataAuthParam);
				}
				sqlForDate += " AND T1.REPAIR_STATUS = '2'\r\n" +
						"                    AND TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') IN (\r\n" +
						"                        SELECT\r\n" +
						"                            TO_CHAR(DATE, 'YYYY-MM-DD') AS TEMP_DATE\r\n" +
						"                        FROM\r\n" +
						"                            GENERATE_SERIES(\r\n" +
						"                                TO_DATE(:BEGIN_TIME,'yyyy-MM-dd'),\r\n" +
						"                                TO_DATE(:END_TIME,'yyyy-MM-dd'),\r\n" +
						"                                '1 DAY'\r\n" +
						"                            ) AS DATE\r\n" +
						"                    )\r\n" +
						"            )"
						+ moNumerSql
						+ areaSnSql + ") A\r\n"
						+ "LEFT JOIN (\r\n" +
						"        SELECT\r\n" +
						"            TO_CHAR(GS, 'MM-DD') AS TIME,\r\n" +
						"            TO_CHAR(GS, 'YYYY-MM-DD') AS TEMP_DATE\r\n" +
						"        FROM\r\n" +
						"            GENERATE_SERIES(\r\n" +
						"                TO_DATE(:BEGIN_TIME,'yyyy-MM-dd'),\r\n" +
						"                TO_DATE(:END_TIME,'yyyy-MM-dd'),\r\n" +
						"                '1 DAY'\r\n" +
						"            ) GS\r\n" +
						"    ) B ON A.TESTTIME = B.TEMP_DATE\r\n" +
						"ORDER BY\r\n" +
						"    PRO_SN,\r\n" +
						"    TEMP_DATE\r\n";
			}

			dataMap.put("MO_NUMBER", moNumber);
			dataMap.put("AREA_SN", areaSn);
			dataMap.put("BEGIN_TIME", beginTime);
			dataMap.put("END_TIME", endTime);
			List<Map> dataListInDate = ServiceFacade.getDaoSupport().queryForMapList(sqlForDate, dataMap);
			String sqlForOutDate = "";

			if (StrKit.equals("oracle", dbType) || StrKit.equals("dm", dbType)) {
				sqlForOutDate = "  \r\n" + " SELECT PRO_SN, REPAIR_STATUS, REPAIR_RESULT, TEMP_DATE, TIME\r\n"
						+ "   FROM (SELECT T1.PRO_SN,\r\n" + "                T1.REPAIR_STATUS,\r\n"
						+ "                T1.MO_NUMBER,\r\n" + "                T2.REPAIR_RESULT,\r\n"
						+ "                TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') TESTTIME\r\n"
						+ "           FROM T_WIP_ERROR T1\r\n" + "           JOIN T_WIP_REPAIR T2\r\n"
						+ "             ON T1.ID = T2.WR_ID\r\n" + "            AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
						+ "          WHERE PRO_SN IN\r\n" + "                (SELECT DISTINCT T1.PRO_SN\r\n"
						+ "                   FROM T_WIP_ERROR T1\r\n" + "                   JOIN T_WIP_REPAIR T2\r\n"
						+ "                     ON T1.ID = T2.WR_ID\r\n"
						+ "                    AND T1.DATA_AUTH = T2.DATA_AUTH\r\n";
				if (StrKit.isBlank(dataAuthParam)) {
					// sqlForOutDate += "WHERE T1.DATA_AUTH in :DATA_AUTH";
					sqlForOutDate += " WHERE T1.DATA_AUTH in " + mcDataAuth;
					dataMap.put("DATA_AUTH", mcDataAuth);
				} else {
					sqlForOutDate += "WHERE T1.DATA_AUTH = :DATA_AUTH";
					dataMap.put("DATA_AUTH", dataAuthParam);
				}
				sqlForOutDate += "                    AND T1.REPAIR_STATUS = '2'\r\n"
						+ "                    AND TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') IN\r\n"
						+ "                        (\r\n" + "                         \r\n"
						+ "                         SELECT TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') +\r\n"
						+ "                                         ROWNUM - 1,\r\n"
						+ "                                         'YYYY-MM-DD') AS TEMP_DATE\r\n"
						+ "                           FROM DUAL\r\n"
						+ "                         CONNECT BY ROWNUM <=\r\n"
						+ "                                    TRUNC(TO_DATE(:END_TIME, 'YYYY/MM/DD') -\r\n"
						+ "                                          TO_DATE(:BEGIN_TIME, 'YYYY/MM/DD')) + 1))) A\r\n"
						+ "   LEFT JOIN (SELECT TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1,\r\n"
						+ "                             'MM-DD') AS TIME,\r\n"
						+ "                     TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1,\r\n"
						+ "                             'YYYY-MM-DD') AS TEMP_DATE\r\n"
						+ "                FROM DUAL\r\n"
						+ "              CONNECT BY ROWNUM <=\r\n"
						+ "                         TRUNC(TO_DATE(:END_TIME, 'YYYY/MM/DD') -\r\n"
						+ "                               TO_DATE(:BEGIN_TIME, 'YYYY/MM/DD')) + 1) B\r\n"
						+ "     ON A.TESTTIME = B.TEMP_DATE\r\n"
						+ "  ORDER BY PRO_SN,TEMP_DATE\r\n" + "";
			} else {
				sqlForOutDate = "SELECT\r\n" +
						"    PRO_SN,\r\n" +
						"    REPAIR_STATUS,\r\n" +
						"    REPAIR_RESULT,\r\n" +
						"    TEMP_DATE,\r\n" +
						"    TIME\r\n" +
						"FROM\r\n" +
						"    (\r\n" +
						"        SELECT\r\n" +
						"            T1.PRO_SN,\r\n" +
						"            T1.REPAIR_STATUS,\r\n" +
						"            T1.MO_NUMBER,\r\n" +
						"            T2.REPAIR_RESULT,\r\n" +
						"            TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') TESTTIME\r\n" +
						"        FROM\r\n" +
						"            T_WIP_ERROR T1\r\n" +
						"            JOIN T_WIP_REPAIR T2 ON T1.ID = T2.WR_ID\r\n" +
						"            AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
						"        WHERE\r\n" +
						"            PRO_SN IN (\r\n" +
						"                SELECT\r\n" +
						"                    DISTINCT T1.PRO_SN\r\n" +
						"                FROM\r\n" +
						"                    T_WIP_ERROR T1\r\n" +
						"                    JOIN T_WIP_REPAIR T2 ON T1.ID = T2.WR_ID\r\n" +
						"                    AND T1.DATA_AUTH = T2.DATA_AUTH\r\n";
				if (StrKit.isBlank(dataAuthParam)) {
					// sqlForOutDate += " WHERE T1.DATA_AUTH in :DATA_AUTH";
					sqlForOutDate += " WHERE T1.DATA_AUTH in " + mcDataAuth;
					dataMap.put("DATA_AUTH", mcDataAuth);
				} else {
					sqlForOutDate += " WHERE T1.DATA_AUTH = :DATA_AUTH";
					dataMap.put("DATA_AUTH", dataAuthParam);
				}
				sqlForOutDate += " AND T1.REPAIR_STATUS = '2'\r\n" +
						"                    AND TO_CHAR(T1.TEST_TIME, 'YYYY-MM-DD') IN (\r\n" +
						"                        SELECT\r\n" +
						"                            TO_CHAR(DATE, 'YYYY-MM-DD') AS TEMP_DATE\r\n" +
						"                        FROM\r\n" +
						"                            GENERATE_SERIES(\r\n" +
						"                                TO_DATE(:BEGIN_TIME,'yyyy-MM-dd'),\r\n" +
						"                                TO_DATE(:END_TIME,'yyyy-MM-dd'),\r\n" +
						"                                '1 DAY'\r\n" +
						"                            ) AS DATE\r\n" +
						"                    )\r\n" +
						"            )\r\n" +
						"    ) A\r\n" +
						"    LEFT JOIN (\r\n" +
						"        SELECT\r\n" +
						"            TO_CHAR(GS, 'MM-DD') AS TIME,\r\n" +
						"            TO_CHAR(GS, 'YYYY-MM-DD') AS TEMP_DATE\r\n" +
						"        FROM\r\n" +
						"            GENERATE_SERIES(\r\n" +
						"                TO_DATE(:BEGIN_TIME,'yyyy-MM-dd'),\r\n" +
						"                TO_DATE(:END_TIME,'yyyy-MM-dd'),\r\n" +
						"                '1 DAY'\r\n" +
						"            ) GS\r\n" +
						"    ) B ON A.TESTTIME = B.TEMP_DATE\r\n" +
						"ORDER BY\r\n" +
						"    PRO_SN,\r\n" +
						"    TEMP_DATE\r\n";
			}

			dataMap.put("DATA_AUTH", StrKit.isBlank(dataAuthParam) ? mcDataAuth : dataAuthParam);
			dataMap.put("BEGIN_TIME", beginTime);
			dataMap.put("END_TIME", endTime);
			List<Map> dataListOutDate = ServiceFacade.getDaoSupport().queryForMapList(sqlForOutDate, dataMap);
			Map dataItem; // 数据库中查询到的每条记录
			Map<String, List<Map>> resultMapInTime = new HashMap<String, List<Map>>(); // 最终要的结果
			for (int i = 0; i < dataListInDate.size(); i++) {
				dataItem = dataListInDate.get(i);
				if (resultMapInTime.containsKey(dataItem.get("TEMP_DATE"))) {
					resultMapInTime.get(dataItem.get("TEMP_DATE")).add(dataItem);
				} else {
					List<Map> list = new ArrayList<Map>();
					list.add(dataItem);
					resultMapInTime.put((String) dataItem.get("TEMP_DATE"), list);
				}
			} // 最终会形成{TEMP_DATE:[{},{}]}的数据格式。通过遍历每个日期里面的对象，dataItem.get("")可能得到空时间
				// 因为sql得出的proSn所对应的时间 会处在查询时间之外
			System.out.println(resultMapInTime); // 查询时间内根据分组得到的map

			Map<String, List<Map>> resultMapInProSn = new HashMap<String, List<Map>>(); // 最终要的结果
			for (int i = 0; i < dataListInDate.size(); i++) {
				dataItem = dataListInDate.get(i);
				if (resultMapInProSn.containsKey(dataItem.get("PRO_SN"))) {
					resultMapInProSn.get(dataItem.get("PRO_SN")).add(dataItem);
				} else {
					List<Map> list = new ArrayList<Map>();
					list.add(dataItem);
					resultMapInProSn.put((String) dataItem.get("PRO_SN"), list);
				}
			}

			List proSnList = new ArrayList<String>();
			for (String key : resultMapInProSn.keySet()) {
				proSnList.add(key);
			}

			System.out.println(proSnList); // 查询时间内根据产品SN分组得到的map

			Map<String, List<Map>> resultMapOutTime = new HashMap<String, List<Map>>(); // 最终要的结果
			for (int i = 0; i < dataListOutDate.size(); i++) {
				dataItem = dataListOutDate.get(i);
				if (resultMapOutTime.containsKey(dataItem.get("PRO_SN"))) {
					resultMapOutTime.get(dataItem.get("PRO_SN")).add(dataItem);
				} else {
					List<Map> list = new ArrayList<Map>();
					list.add(dataItem);
					resultMapOutTime.put((String) dataItem.get("PRO_SN"), list);
				}
			}

			System.out.println(resultMapOutTime);

			String sqlForSearchDate = "";
			if (StrKit.equals("oracle", dbType) || StrKit.equals("dm", dbType)) {
				sqlForSearchDate = "SELECT TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1, 'MM-DD') AS TIME,\r\n"
						+
						"       TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1,\r\n" +
						"               'YYYY-MM-DD') AS TEMP_DATE,\r\n" +
						"       TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1, 'YYYY') AS YEAR,\r\n" +
						"       TO_CHAR(TO_DATE(:BEGIN_TIME, 'YYYY-MM-DD') + ROWNUM - 1, 'YYYY-MM') AS MONTH\r\n" +
						"  FROM DUAL\r\n" +
						"CONNECT BY ROWNUM <=\r\n" +
						"           TRUNC(TO_DATE(:END_TIME, 'YYYY/MM/DD') -\r\n" +
						"                 TO_DATE(:BEGIN_TIME, 'YYYY/MM/DD')) + 1\r\n" +
						" ORDER BY YEAR DESC,TEMP_DATE ASC ";
			} else {
				sqlForSearchDate = "SELECT\r\n" +
						"    TO_CHAR(gs, 'MM-DD') AS TIME,\r\n" +
						"    TO_CHAR(gs, 'YYYY-MM-DD') AS temp_date,\r\n" +
						"    TO_CHAR(gs, 'YYYY') AS year,\r\n" +
						"    TO_CHAR(gs, 'YYYY-MM') AS month\r\n" +
						"FROM\r\n" +
						"    generate_series(\r\n" +
						"        TO_DATE(:BEGIN_TIME,'yyyy-MM-dd'),\r\n" +
						"        TO_DATE(:END_TIME,'yyyy-MM-dd'),\r\n" +
						"        '1 day'\r\n" +
						"    ) gs\r\n" +
						"ORDER BY\r\n" +
						"    YEAR DESC,\r\n" +
						"    TEMP_DATE ASC";
			}

			dataMap.put("BEGIN_TIME", beginTime);
			dataMap.put("END_TIME", endTime);
			List<Map> dataListSearchDate = ServiceFacade.getDaoSupport().queryForMapList(sqlForSearchDate, dataMap);
			System.out.println("查询的时间:" + dataListSearchDate);
			for (int i = 0; i < dataListSearchDate.size(); i++) {
				String searchTime = dataListSearchDate.get(i).get("TEMP_DATE").toString();
				String searchTimeSimple = dataListSearchDate.get(i).get("TIME").toString();
				String month = dataListSearchDate.get(i).get("MONTH").toString();
				String year = searchTime.substring(0, 4);
				if (resultMapInTime.get(searchTime) != null) {
					int totalCount = 0; // 合格产品数
					List acceptCountList = new ArrayList<String>(); // 维修产品数
					List<Map> listForPerDay = resultMapInTime.get(searchTime); // 根据时间筛选出产品维修的数组
					for (int j = 0; j < proSnList.size(); j++) {
						String proSnString = proSnList.get(j).toString();
						boolean qualifiedFlag = false; // 产品合格标志

						for (int x = 0; x < listForPerDay.size(); x++) {
							if (listForPerDay.get(x).get("PRO_SN").equals(proSnString)) {
								acceptCountList.add(proSnString);
								String repairStatus = listForPerDay.get(x).get("REPAIR_STATUS").toString();
								String repairResult = listForPerDay.get(x).get("REPAIR_RESULT") == null ? ""
										: listForPerDay.get(x).get("REPAIR_RESULT").toString();
								if ("2".equals(repairStatus) && "1".equals(repairResult)) {
									qualifiedFlag = true;
								} else {
									qualifiedFlag = false;
									break;
								}
							}
						}
						if (qualifiedFlag) {
							totalCount++;
						}
					}

					List<String> totalCountPerDay = getSingle(acceptCountList); // 维修产品数去重
					Map<String, Object> testMaps = new HashMap<String, Object>(); // 返回数据的每条MAP

					Double targetRate = 0.0;
					String acceptNum = totalCount + "";
					String totalNum = totalCountPerDay.size() + "";
					if (!"0".equals(acceptNum)) {
						double one = Double.parseDouble(acceptNum);
						double two = Double.parseDouble(totalNum);
						double percent = one / two;
						// 获取格式化对象
						NumberFormat nt = NumberFormat.getPercentInstance();
						// 设置百分数精确度2即保留两位小数
						nt.setMinimumFractionDigits(2);

						// 最后格式化并输出
						String targetStr = nt.format(percent).replace("%", "");
						targetRate = Double.valueOf(targetStr);

					}

					// DecimalFormat df = new DecimalFormat("0.00");
					// String s = df.format((float)totalCount/totalCountPerDay.size());
					// int targetFloat=(int) (Float.parseFloat(s)*100);
					testMaps.put("STATIS_DATE", searchTimeSimple);
					testMaps.put("TEMP_DATE", searchTime);
					testMaps.put("TOTAL_COUNT", totalCount); // 合格产品数
					testMaps.put("ACCEPT_COUNT", totalCountPerDay.size()); // 维修产品数
					testMaps.put("TARGET_RATE", targetRate);
					testMaps.put("YEAR", year);
					testMaps.put("MONTH", month);
					testList.add(testMaps);
				} else {
					Map<String, Object> testMaps = new HashMap<String, Object>(); // 返回数据的每条MAP
					testMaps.put("STATIS_DATE", searchTimeSimple);
					testMaps.put("TEMP_DATE", searchTime);
					testMaps.put("TOTAL_COUNT", 0);
					testMaps.put("ACCEPT_COUNT", 0);
					testMaps.put("TARGET_RATE", 0);
					testMaps.put("YEAR", year);
					testMaps.put("MONTH", month);
					testList.add(testMaps);
				}
			}

			if ("day".equals(flag)) {
				return Result.success(testList);
			}
			if ("week".equals(flag)) {
				List<Map> dataList = new ArrayList<Map>(); // 返回datalist

				if (testList != null && testList.size() > 0) {
					Map<String, Object> result = new HashMap<String, Object>();

					Map<String, List<Map>> ylist = testList.stream()
							.collect(Collectors.groupingBy(e -> e.get("YEAR").toString()));

					for (String key : ylist.keySet()) {
						// 新建两个数组
						List<Map> arr = ylist.get(key);
						List<List<String>> wrapList = new ArrayList<List<String>>();
						List<String> contentList = new ArrayList<String>();
						// 长度7个的时候为一组
						for (int i = 0; i < arr.size(); i++) {
							contentList.add(arr.get(i).get("STATIS_DATE").toString());
							if (contentList.size() == 7) {
								wrapList.add(contentList);
								contentList = new ArrayList<String>();

							} else if (arr.size() - 1 == i) {
								wrapList.add(contentList);
							}
						}

						String week;
						for (int i = 0; i < wrapList.size(); i++) {
							List<String> wrapMap = wrapList.get(i);
							week = wrapMap.get(0) + "~" + wrapMap.get(wrapMap.size() - 1);
							System.out.println(week);

							for (int j = 0; j < arr.size(); j++) {

								long dateStatis = sdfMonthDay
										.parse(StrKit.isEmptyIfStr(arr.get(j).get("STATIS_DATE")) ? ""
												: arr.get(j).get("STATIS_DATE").toString())
										.getTime();
								long dateFirst = sdfMonthDay
										.parse(StrKit.isEmptyIfStr(wrapMap.get(0)) ? "" : wrapMap.get(0).toString())
										.getTime();
								long dateLast = sdfMonthDay
										.parse(StrKit.isEmptyIfStr(wrapMap.get(wrapMap.size() - 1)) ? ""
												: wrapMap.get(wrapMap.size() - 1).toString())
										.getTime();

								if (dateStatis >= dateFirst && dateStatis <= dateLast) {
									Map map = arr.get(j);
									map.put("WEEK", week);
								}

							}
						}
						System.out.println("arr==>" + arr);

						Map<String, List<Map>> glist = arr.stream().collect(Collectors
								.groupingBy(e -> e.get("WEEK").toString(), LinkedHashMap::new, Collectors.toList()));
						arr.clear();
						glist.forEach((k, slist) -> {
							Map<String, Object> nmap = new HashMap<String, Object>();
							IntSummaryStatistics sumcc = slist.stream().collect(
									Collectors.summarizingInt(e -> Integer.valueOf(e.get("TOTAL_COUNT").toString())));
							IntSummaryStatistics sumaa = slist.stream().collect(
									Collectors.summarizingInt(e -> Integer.valueOf(e.get("ACCEPT_COUNT").toString())));

							Double targetRate = 0.0;
							String acceptNum = sumaa.getSum() + "";
							String totalNum = sumcc.getSum() + "";
							if (!"0".equals(acceptNum)) {
								double one = Double.parseDouble(acceptNum);
								double two = Double.parseDouble(totalNum);
								double percent = two / one;
								// 获取格式化对象
								NumberFormat nt = NumberFormat.getPercentInstance();
								// 设置百分数精确度2即保留两位小数
								nt.setMinimumFractionDigits(2);

								// 最后格式化并输出
								String targetStr = nt.format(percent).replace("%", "");
								targetRate = Double.valueOf(targetStr);

							}

							nmap.put("STATIS_DATE", slist.get(0).get("WEEK"));// 统计日期
							nmap.put("TEMP_DATE", slist.get(0).get("YEAR"));// 临时日期，排序用
							nmap.put("TARGET_RATE", targetRate);// 合格率
							nmap.put("ACCEPT_COUNT", sumaa.getSum()); // 维修产品数
							nmap.put("TOTAL_COUNT", sumcc.getSum()); // 合格产品数
							dataList.add(nmap);
						});
					}
				}
				return Result.success(dataList);
			}

			if ("month".equals(flag)) {
				if (testList != null && testList.size() > 0) {
					Map<String, Object> result = new HashMap<String, Object>();

					Map<String, List<Map>> ylist = testList.stream()
							.sorted(Comparator.comparing(e -> e.get("MONTH").toString()))
							.collect(Collectors.groupingBy(e -> e.get("MONTH").toString(), LinkedHashMap::new, Collectors.toList()));

					for (String key : ylist.keySet()) {
						testList.clear();
						ylist.forEach((k, slist) -> {
							Map<String, Object> nmap = new HashMap<String, Object>();
							IntSummaryStatistics sumcc = slist.stream().collect(
									Collectors.summarizingInt(e -> Integer.valueOf(e.get("TOTAL_COUNT").toString())));
							IntSummaryStatistics sumaa = slist.stream().collect(
									Collectors.summarizingInt(e -> Integer.valueOf(e.get("ACCEPT_COUNT").toString())));

							Double targetRate = 0.0;
							String acceptNum = sumaa.getSum() + "";
							String totalNum = sumcc.getSum() + "";
							if (!"0".equals(acceptNum)) {
								double one = Double.parseDouble(acceptNum);
								double two = Double.parseDouble(totalNum);
								double percent = two / one;
								// 获取格式化对象
								NumberFormat nt = NumberFormat.getPercentInstance();
								// 设置百分数精确度2即保留两位小数
								nt.setMinimumFractionDigits(2);

								// 最后格式化并输出
								String targetStr = nt.format(percent).replace("%", "");
								targetRate = Double.valueOf(targetStr);

							}
							nmap.put("STATIS_DATE", slist.get(0).get("MONTH"));// 统计日期
							nmap.put("TEMP_DATE", slist.get(0).get("MONTH"));// 临时日期，排序用
							nmap.put("TARGET_RATE", targetRate);// 合格率
							nmap.put("ACCEPT_COUNT", sumaa.getSum()); // 维修产品数
							nmap.put("TOTAL_COUNT", sumcc.getSum()); // 合格产品数
							testList.add(nmap);
						});
					}
				}
				return Result.success(testList);
			}
			return Result.fail("获取异常");
		} catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}

	}

	public static List<String> getSingle(List<String> list) {
		ListIterator<String> iter = list.listIterator();
		ArrayList<String> list2 = new ArrayList<String>();
		while (iter.hasNext()) {
			String str = (String) iter.next();
			if (!list2.contains(str)) {
				list2.add(str);
			}
		}
		return list2;
	}
}
