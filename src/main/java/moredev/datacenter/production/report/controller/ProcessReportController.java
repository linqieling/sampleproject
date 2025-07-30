package moredev.datacenter.production.report.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.buss.wisform.model.Page;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**  
* @ClassName: ProcessReportController  
* @Description: 测试工序直通率报表
* @author chs
* @date 2023年3月15日  
*    
*/  
@RestController
@RequestMapping("/webmvc/api/production/report")
public class ProcessReportController {

	@PostMapping("/search")
	@ResponseBody
	public Object search(@RequestBody Map<String, Object> reqMap) {
		String dataAuthParam = StrKit.isBlankIfStr(reqMap.get("dataAuth")) ? "" : reqMap.get("dataAuth").toString();
		UserPrincipal uerPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = uerPrincipal.getUserId();
		Map dataMap = new HashMap();
		Calendar cd = null;
		String testGroup = StrKit.isBlankIfStr(reqMap.get("testGroup")) ? "" : reqMap.get("testGroup").toString();// 测试工序
		String modelCodeId = StrKit.isBlankIfStr(reqMap.get("modelCode")) ? "" : reqMap.get("modelCode").toString();// 产品料号
		modelCodeId = modelCodeId.replace("[", "").replace("]", "");
		String areaSn = StrKit.isBlankIfStr(reqMap.get("areaSn")) ? "" : reqMap.get("areaSn").toString();// 线体
//			String[] cTimeArr = null;// 筛选时间
		Long beginTimeLong = Long.valueOf(reqMap.get("beginTime").toString());
		Long endTimeLong = Long.valueOf(reqMap.get("endTime").toString());
		String flag = StrKit.isBlankIfStr(reqMap.get("flag")) ? "" : reqMap.get("flag").toString();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date beginTimeDate = new Date(beginTimeLong);
		Date endTimeDate = new Date(endTimeLong);
		String beginTime = sdf.format(beginTimeDate);
		String endTime = sdf.format(endTimeDate);
		int page = (int) reqMap.get("page");
		int pageSize = (int) reqMap.get("pageSize");
		Pager pager = Pager.byLimit(page, pageSize);
		PagingResult<Map<String, Object>> resMap;
		// 日期前置
		String dateSql = "";
		// 月份前置
		String monthSql = "";
		// 周前置
		String weekSql = "";
		String accordSql = "";
		try {
			resMap = getTableInfo(beginTime, endTime,pager,dataAuthParam,userId);
			accordSql = "SELECT D.*  FROM ( SELECT *  FROM ( SELECT ";

			String totalSql = "SELECT " + "			( SUM( T.OK_QTY ) + SUM( T.NG_QTY ) ) TOTAL_NUM,\r\n"
					+ "			SUM( T.OK_QTY ) AS OK_NUM,\r\n" + "			SUM( T.NG_QTY ) AS NG_NUM,\r\n"
					+ "			ROUND( SUM( T.OK_QTY ) / ( SUM( T.OK_QTY ) + SUM( T.NG_QTY )), 2 ) * 100  ONCE_RATE,"
					+ "			ROUND( (SUM( T.OK_QTY )+SUM(T.OK_QTY_2)) / ( SUM( T.OK_QTY ) + SUM( T.NG_QTY )), 2 ) * 100 SYNTHESIZE_RATE,"
					+ "			C.GROUP_CODE," + "			C.GROUP_NAME TEST_GROUP,";

			String allSqlHead = "";
			if ("".equals(flag)) {

				flag = "day";
			}
			// 查询条件 筛选时间
			if ("day".equals(flag)) {
//				if (StringUtils.isNotBlank(cTimeArr)) {
				totalSql += "TO_CHAR(T.WORK_DATE,'yyyy-MM-dd') AS STATIS_DATE FROM T_MID_GROUP_STATISTIC T\r\n";
				accordSql += " TO_CHAR(T.WORK_DATE,'MM-dd') AS STATIS_DATE FROM  ";
//				}

			} else if ("week".equals(flag)) {
				// 查询工厂日历确定周首日
				cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
				int weekRaw = getWeekFirstDay(dataAuthParam);
				cd.setFirstDayOfWeek(weekRaw);
//				if (cTimeArr != null && cTimeArr.length > 0) {
				accordSql += " TO_CHAR(T.WORK_DATE,'MM-dd') as STATIS_DATE,TO_CHAR(T.WORK_DATE,'yyyy-MM-dd') as TEMP_DATE FROM  ";
				totalSql += "TO_CHAR(T.WORK_DATE,'MM-dd') as STATIS_DATE,TO_CHAR(T.WORK_DATE,'yyyy-MM-dd') as TEMP_DATE FROM\r\n"
						+ "	T_MID_GROUP_STATISTIC T ";

//				}
			} else if ("month".equals(flag)) {
//				if (StringUtils.isNotBlank(cTimeArr)) {
				totalSql += "TO_CHAR(T.WORK_DATE,'yyyy-MM') AS STATIS_DATE FROM T_MID_GROUP_STATISTIC T  ";
				accordSql += " TO_CHAR(T.WORK_DATE,'yyyy-MM') AS STATIS_DATE FROM  ";
//				}
			}
			accordSql += " (SELECT\r\n" + "						A.AREA_SN,\r\n"
					+ "						A.WORK_DATE,\r\n" + "						A.DATA_AUTH,\r\n" +
					"						C.MODEL_CODE_id,\r\n"
					+	"						B.GROUP_ID\r\n" + "					FROM\r\n"
					+ "						T_MID_GROUP_STATISTIC A\r\n"
					+ "						LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP B ON A.GROUP_ID = B.ID \r\n"
					+ "				AND A.DATA_AUTH = B.DATA_AUTH\r\n"
					+ "				LEFT JOIN T_PM_MO_BASE C ON A.MO_NUMBER = C.MO_NUMBER \r\n"
					+ "				AND A.DATA_AUTH = C.DATA_AUTH  ) T WHERE 1=1 ";
			totalSql += " LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP B ON T.GROUP_ID = B.ID \r\n"
					+ "			AND T.DATA_AUTH = B.DATA_AUTH\r\n"
					+ "			LEFT JOIN T_CO_GROUP C ON B.GROUP_ID = C.ID \r\n"
					+ "			AND B.DATA_AUTH = C.DATA_AUTH\r\n"
					+ "			LEFT JOIN T_PM_MO_BASE D ON T.MO_NUMBER = D.MO_NUMBER \r\n"
					+ "			AND T.DATA_AUTH = D.DATA_AUTH\r\n"
					+ "			left join T_CO_BOM BOM on BOM.id = D.MODEL_CODE_ID"	
					+ "			LEFT JOIN T_CO_ITEM E ON BOM.item_CODE_ID = E.id \r\n"
					+ "			AND D.DATA_AUTH = E.DATA_AUTH \r\n" + "		WHERE\r\n" + "			C.GROUP_TYPE = '2'"
					+ " AND  ((coalesce(T.OK_QTY,0)) + coalesce(T.NG_QTY,0)) <> 0 ";

			String endString = "";
			String endString2 = "";

			if (StrKit.isNotBlank(modelCodeId)) {

				totalSql += " AND D.MODEL_CODE_ID = :MODEL_CODE_ID";
				accordSql += " AND T.MODEL_CODE_ID = :MODEL_CODE_ID_ACO";

				dataMap.put("MODEL_CODE_ID", modelCodeId);
				dataMap.put("MODEL_CODE_ID_ACO", modelCodeId);

			}

			if (StrKit.isNotBlank(testGroup)) {

				totalSql += " AND B.GROUP_ID = :TEST_GROUP";
				accordSql += " AND T.GROUP_ID = :TEST_GROUP_ACO";
				dataMap.put("TEST_GROUP", testGroup);
				dataMap.put("TEST_GROUP_ACO", testGroup);

			}

			if (StrKit.isNotBlank(areaSn)) {

				totalSql += " AND T.AREA_SN = :AREA_SN";
				accordSql += " AND T.AREA_SN = :AREA_SN_ACO";

				dataMap.put("AREA_SN", areaSn);
				dataMap.put("AREA_SN_ACO", areaSn);

			}

			if (StrKit.isNotBlank(dataAuthParam)) {
				totalSql += " AND T.DATA_AUTH =:DATA_AUTH_T ";
				accordSql += " AND T.DATA_AUTH =:DATA_AUTH_A ";
				dataMap.put("DATA_AUTH_T", dataAuthParam);
				dataMap.put("DATA_AUTH_A", dataAuthParam);
			} else {
				totalSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_T )  ";
				accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_A )  ";
				dataMap.put("USER_ID_T", uerPrincipal.getUserId());
				dataMap.put("USER_ID_A", uerPrincipal.getUserId());
			}

			if (beginTime != null) {

				dateSql = " FROM (select to_char(to_date('" + beginTime
						+ "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ beginTime
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ "trunc(to_date('" + endTime + "', 'yyyy/mm/dd') - to_date('" + beginTime
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				weekSql = " FROM (select to_char(to_date('" + beginTime
						+ "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ beginTime + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
						+ beginTime
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ " trunc(to_date('" + endTime + "', 'yyyy/mm/dd') - to_date('" + beginTime
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				monthSql = " FROM (select to_char(add_months(to_date('" + beginTime
						+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TIME,             \r\n"
						+ "to_char(add_months(to_date('" + beginTime
						+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
						+ "MONTHS_BETWEEN(to_date('" + endTime + "', 'yyyy/mm/dd'),to_date('" + beginTime
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";
				totalSql += " AND T.WORK_DATE BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd')+1 ";
				dataMap.put("BEGIN_DATE", beginTime);
				dataMap.put("END_DATE", endTime);

				accordSql += " AND T.WORK_DATE BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd')+1 ";
				dataMap.put("BEGIN_DATE_ACO", beginTime);
				dataMap.put("END_DATE_ACO", endTime);
			}

			if ("day".equals(flag)) {
				if (StrKit.isNotBlank(beginTime)) {
					endString += " GROUP BY T.WORK_DATE,C.GROUP_CODE,C.GROUP_NAME ORDER BY T.WORK_DATE)B ON B.STATIS_DATE = C.TEMP_DATE ";

					endString2 += " GROUP BY\r\n" + "					TO_CHAR( T.WORK_DATE, 'MM-dd' ) \r\n"
							+ "				ORDER BY\r\n" + "				TO_CHAR( T.WORK_DATE, 'MM-dd' )) T \r\n"
							+ "			) D  )B ON B.STATIS_DATE = C.TIME ";

				}

				totalSql = "Select C.TIME AS STATIS_DATE,\r\n" + "		C.TEMP_DATE,\r\n" + "		B.OK_NUM,\r\n"
						+ "		B.NG_NUM,\r\n" + "		B.GROUP_CODE,\r\n"
						+ "		B.TEST_GROUP,B.ONCE_RATE,B.SYNTHESIZE_RATE  " + dateSql + totalSql + endString;
				accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + "               C.TEMP_DATE  " + dateSql + accordSql
						+ endString2;
				allSqlHead = "SELECT 	TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE AS PASS_RATE,";

			} else if ("week".equals(flag)) {
				if (StrKit.isNotBlank(beginTime)) {

					endString2 += " GROUP BY TO_CHAR(T.WORK_DATE,'MM-dd'),TO_CHAR(T.WORK_DATE, 'yyyy-MM-dd'))T)  D )B ON B.STATIS_DATE = C.TIME ";

					endString += " GROUP BY TO_CHAR(T.WORK_DATE,'MM-dd'),TO_CHAR(T.WORK_DATE,'yyyy-MM-dd'),C.GROUP_CODE,C.GROUP_NAME ORDER BY TO_CHAR(T.WORK_DATE,'MM-dd'))B ON B.TEMP_DATE = C.TEMP_DATE ";

				}

				totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,B.OK_NUM,\r\n" + "		B.NG_NUM,\r\n"
						+ "		b.GROUP_CODE,\r\n" + "		B.TEST_GROUP,B.ONCE_RATE,B.SYNTHESIZE_RATE " + weekSql
						+ totalSql + endString;
				accordSql = "SELECT C.TIME AS STATIS_DATE,              C.TEMP_DATE, C.YEAR " + weekSql + accordSql
						+ endString2;
				allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,TEMP_A.YEAR,";
			} else if ("month".equals(flag)) {

				if (StrKit.isNotBlank(beginTime)) {
					endString += " GROUP BY TO_CHAR(T.WORK_DATE,'yyyy-MM'),C.GROUP_CODE,C.GROUP_NAME  ORDER BY TO_CHAR(T.WORK_DATE,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";

					endString2 += " GROUP BY TO_CHAR(T.WORK_DATE,'yyyy-MM')  ORDER BY TO_CHAR(T.WORK_DATE,'yyyy-MM')) T "
							+ ")  D )B ON B.STATIS_DATE = C.TIME ";

				}
				totalSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,B.OK_NUM,\r\n" + "			B.NG_NUM,\r\n"
						+ "			b.GROUP_CODE,\r\n" + "			B.TEST_GROUP,B.ONCE_RATE,B.SYNTHESIZE_RATE "
						+ monthSql + totalSql + endString;
				accordSql = "SELECT C.TIME AS STATIS_DATE,    C.TEMP_DATE  " + monthSql + accordSql + endString2;
				allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,";
			}

			String accuracySql = allSqlHead + "   COALESCE(TEMP_B.OK_NUM, 0) OK_NUM,\r\n"
					+ "	COALESCE(TEMP_B.NG_NUM, 0) NG_NUM,\r\n" + "	TEMP_B.GROUP_CODE,\r\n"
					+ "	TEMP_B.TEST_GROUP,COALESCE(TEMP_B.ONCE_RATE, 0) ONCE_RATE,COALESCE(TEMP_B.SYNTHESIZE_RATE, 0) SYNTHESIZE_RATE  "
					+ " FROM ( " + accordSql + ")TEMP_A LEFT JOIN (" + totalSql
					+ ")TEMP_B ON TEMP_A.TEMP_DATE = TEMP_B.TEMP_DATE  ORDER BY TEMP_A.TEMP_DATE";

			List<Map> dataList = ServiceFacade.getDaoSupport().queryForMapList(accuracySql, dataMap);
			System.out.println(dataList);
			if (dataList != null && dataList.size() > 0) {
				if ("day".equals(flag)) {
					List<String> dayTime = new ArrayList<>();
					dataList.forEach(x -> {
						if (!dayTime.contains(x.get("PASS_RATE").toString())) {
							dayTime.add(x.get("PASS_RATE").toString());
						}
					});

					List<Map<String,Object>> daylist = new ArrayList<Map<String,Object>>();
					List<Map> list2 = new ArrayList<Map>();
					Map<String, Object> map2 = new HashMap<String, Object>();

					// Map<String, List<Map>> groupBySex =
					// dataList.stream().collect(Collectors.groupingBy(Map::map.));

					// Map<String, List<Map<String, Object>>> collect =
					// dataList.stream().collect(Collectors.groupingBy(Map::));
					Map<String, List<Map>> glist2 = new HashMap<>();
					Map<String, List<Map>> glist1 = dataList.stream().collect(Collectors.groupingBy(
							e -> StrKit.isBlankIfStr(e.get("TEST_GROUP")) ? "" : e.get("TEST_GROUP").toString()));
					boolean a = true;
					Map mapDate = null;

					for (String key : glist1.keySet()) {
						List<Map> list1 = glist1.get(key);
						List<Map> countListTemp = new ArrayList<>();

						for (int i = 0; i < list1.size(); i++) {
							String statisDate = StrKit.isBlankIfStr(list1.get(i).get("STATIS_DATE")) ? ""
									: list1.get(i).get("STATIS_DATE").toString();
							String tempDate = StrKit.isBlankIfStr(list1.get(i).get("PASS_RATE")) ? ""
									: list1.get(i).get("PASS_RATE").toString();
							String groupCode = StrKit.isBlankIfStr(list1.get(i).get("GROUP_CODE")) ? ""
									: list1.get(i).get("GROUP_CODE").toString();
							Double okNum = Double.parseDouble(list1.get(i).get("OK_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("OK_NUM")));
							Double ngNum = Double.parseDouble(list1.get(i).get("NG_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("NG_NUM")));
							Double directRateValue = Double.parseDouble(list1.get(i).get("DIRECT_RATE") == null ? "0.00"
									: String.valueOf(list1.get(i).get("DIRECT_RATE")));
							Double synTheSizeRate = Double.parseDouble(list1.get(i).get("SYNTHESIZE_RATE") == null ? "0"
									: String.valueOf(list1.get(i).get("SYNTHESIZE_RATE")));
							int falgA = 0;// 新增数据，1为增加count
							for (int j = 0; j < countListTemp.size(); j++) {
								String newstatisDate = String.valueOf(countListTemp.get(j).get("PASS_RATE"));
								if (statisDate.equals(newstatisDate)) {

									Double tempOkNum = Double
											.parseDouble(countListTemp.get(j).get("OK_NUM") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("OK_NUM")));
									Double tempNgNum = Double
											.parseDouble(countListTemp.get(j).get("NG_NUM") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("NG_NUM")));
									/*
									 * Long tempDirectRateValue = Long
									 * .parseLong(countListTemp.get(j).get("DIRECT_RATE") == null ? "0" :
									 * String.valueOf(countListTemp.get(j).get("DIRECT_RATE")));
									 */
									Double tempSynTheSizeRateValue = Double
											.parseDouble(countListTemp.get(j).get("SYNTHESIZE_RATE") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("SYNTHESIZE_RATE")));
									synTheSizeRate += tempSynTheSizeRateValue;
									okNum += tempOkNum;
									ngNum += tempNgNum;
									// directRateValue += tempDirectRateValue;
									countListTemp.get(j).put("TEMP_DATE", tempDate);
									countListTemp.get(j).put("OK_NUM", okNum);
									countListTemp.get(j).put("NG_NUM", ngNum);
									countListTemp.get(j).put("STATIS_DATE", statisDate);
									countListTemp.get(j).put("GROUP_CODE", groupCode);
									countListTemp.get(j).put("TEST_GROUP", key);
									if (!((okNum + ngNum) == 0)) {
										countListTemp.get(j).put("ONCE_RATE", okNum / (okNum + ngNum));
									} else {
										countListTemp.get(j).put("ONCE_RATE", "0");
									}
									countListTemp.get(j).put("SYNTHESIZE_RATE", synTheSizeRate);
									falgA = 1;
									continue;

								}

							}
							if (falgA == 0) {
								countListTemp.add(list1.get(i));

							}

						}

						for (int j = 0, k = dayTime.size(); j < k; j++) {
							for (int i = 0, l = countListTemp.size(); i < l; i++) {
								if (getStr(countListTemp.get(i).get("PASS_RATE")).equals(getStr(dayTime.get(j)))) {
									a = false;
									break;
								}

								else {
									a = true;
								}

							}
							if (a) {
								mapDate = new HashMap();
								mapDate.put("STATIS_DATE", getStr(dayTime.get(j)));
								mapDate.put("PASS_RATE", getStr(dayTime.get(j)));
								mapDate.put("TEST_GROUP", "");
								mapDate.put("GROUP_CODE", "");
								mapDate.put("OK_NUM", "0");
								mapDate.put("NG_NUM", "0");
								mapDate.put("ONCE_RATE", "0");
								mapDate.put("SYNTHESIZE_RATE", "0");
								countListTemp.add(mapDate);
								a = true;
							}

						}

						List<Map> newCountListTemp = new ArrayList<Map>();
						for (int j = 0, k = dayTime.size(); j < k; j++) {
							for (int x = 0, y = countListTemp.size(); x < y; x++) { // List<Map>
								String comPareWeek = countListTemp.get(x).get("PASS_RATE").toString();
								if (dayTime.get(j).equals(comPareWeek)) {
									newCountListTemp.add(countListTemp.get(x));
									break;
								}
							}
						}
						glist2.put(key, newCountListTemp);
					}

					// System.out.println("glist2====>>" + glist2);
					List<Map> aaList = new ArrayList<Map>();
					Map cMap = null;
					for (String str : glist2.keySet()) {
						List<String> dList = new ArrayList<String>();
						cMap = new HashMap<>();
						List<Map> bList = glist2.get(str);

						bList.forEach(x -> {
							dList.add(x.get("ONCE_RATE").toString() == null ? "0" : x.get("ONCE_RATE").toString());
						});
						cMap.put("name", str);
						cMap.put("type", "line");
						cMap.put("data", dList);
						aaList.add(cMap);
					}

					map2.put("title", "测试工序直通率");
					List<String> dayTimeNoYear = new ArrayList<>();
					for (int i = 0, j = dayTime.size(); i < j; i++) {
						dayTimeNoYear.add(dayTime.get(i).substring(5, 10));
					}
					map2.put("echartsXaxis", dayTimeNoYear);
					map2.put("seriesData", aaList);
					map2.put("tableInfo", resMap);
					daylist.add(map2);
					return Result.success("200", daylist);
				}

				if ("week".equals(flag)) {
					Map<String, Object> result = new HashMap<String, Object>();
					// 筛选出只有STATIS_DATE字段的数组
					List<String> weekDayList = new ArrayList<>();
					dataList.forEach(x -> {
						if (!weekDayList.contains(x.get("TEMP_DATE").toString())) {

							weekDayList.add(x.get("TEMP_DATE").toString());
						}
					});
					Object[] arr = weekDayList.stream().toArray();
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
						Calendar calendar = Calendar.getInstance();
						for (int j = 0; j < dataList.size(); j++) {
							long dateStatis = sdf.parse(dataList.get(j).get("TEMP_DATE").toString()).getTime();

							long dateFirst = sdf.parse(wrapMap.get(0).toString()).getTime();

							long dateLast = sdf.parse(wrapMap.get(wrapMap.size() - 1)).getTime();

							if (dateStatis >= dateFirst && dateStatis <= dateLast) {
								Map map = dataList.get(j);
								map.put("WEEK", week);
							}

						}
					}

					Map<String, List<Map>> glist = dataList.stream().collect(Collectors
							.groupingBy(e -> e.get("WEEK").toString(), LinkedHashMap::new, Collectors.toList()));

					List<String> dayWeekList = new ArrayList<>();
					Map<String, Object> nmap = new HashMap<String, Object>();
					List<Map> seriesDataList = new ArrayList<Map>();
					glist.forEach((k, slist) -> {
						dayWeekList.add(getStr(slist.get(0).get("WEEK")));
					});
					Collections.sort(dayWeekList);
					/*
					 * nmap.put("STATIS_DATE", slist.get(0).get("WEEK"));// 统计日期
					 * nmap.put("TEMP_DATE", slist.get(0).get("YEAR"));// 临时日期，排序用
					 * nmap.put("TARGET_RATE", slist.get(0).get("DIRECT_RATE"));
					 * nmap.put("TARGET_RATE", getStr(slist.get(0).get("TARGET_RATE")));
					 * nmap.put("NG_NUM", null==slist.get(0).get("NG_NUM") ?
					 * "0":getStr(slist.get(0).get("NG_NUM")));//不良品 nmap.put("OK_NUM",
					 * null==slist.get(0).get("OK_NUM") ?
					 * "0":getStr(slist.get(0).get("OK_NUM")));//良品数 nmap.put("DIRECT_RATE",
					 * getStr(slist.get(0).get("DIRECT_RATE")));//线体直通率
					 */
					Map<String, List<Map>> glist1 = dataList.stream().collect(
							Collectors.groupingBy(e -> e.get("TEST_GROUP") == null ? "" : getStr(e.get("TEST_GROUP"))));// 将不同的TEST_GROUP分组
					Map<String, List<Map>> glist2 = new HashMap<>();// 存入处理TEST_GROUP分组后的数据
					boolean a = true;
					Map mapDate = null;
					for (String key : glist1.keySet()) {

						List<Map> list1 = glist1.get(key);// 得到分组之后测试工序的列表
						List<Map> countListTemp = new ArrayList<>();// 存入处理同一周的列表

						for (int i = 0; i < list1.size(); i++) {
							String statisWeek = String.valueOf(list1.get(i).get("WEEK"));
							String statisDate = String.valueOf(list1.get(i).get("STATIS_DATE"));
							String tempDate = String.valueOf(list1.get(i).get("TEMP_DATE"));
							String groupCode = String.valueOf(list1.get(i).get("GROUP_CODE")) == null ? ""
									: getStr(list1.get(i).get("GROUP_CODE"));
							Long okNum = Long.parseLong(list1.get(i).get("OK_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("OK_NUM")));
							Long ngNum = Long.parseLong(list1.get(i).get("NG_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("NG_NUM")));
							Double directRateValue = Double.parseDouble(list1.get(i).get("DIRECT_RATE") == null ? "0.00"
									: String.valueOf(list1.get(i).get("DIRECT_RATE")));
							Double synTheSizeRate = Double.parseDouble(list1.get(i).get("SYNTHESIZE_RATE") == null ? "0"
									: String.valueOf(list1.get(i).get("SYNTHESIZE_RATE")));
							int falgA = 0;// 新增数据，1为增加count
							for (int j = 0; j < countListTemp.size(); j++) {
								String newStatisWeek = String.valueOf(countListTemp.get(j).get("WEEK"));
								if (statisWeek.equals(newStatisWeek)) {
									Long tempOkNum = Long.parseLong(countListTemp.get(j).get("OK_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("OK_NUM")));
									Long tempNgNum = Long.parseLong(countListTemp.get(j).get("NG_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("NG_NUM")));
									/*
									 * Long tempDirectRateValue = Long
									 * .parseLong(countListTemp.get(j).get("DIRECT_RATE") == null ? "0" :
									 * String.valueOf(countListTemp.get(j).get("DIRECT_RATE")));
									 */
									Long tempSynTheSizeRateValue = Long
											.parseLong(countListTemp.get(j).get("SYNTHESIZE_RATE") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("SYNTHESIZE_RATE")));
									synTheSizeRate += tempSynTheSizeRateValue;
									okNum += tempOkNum;
									ngNum += tempNgNum;
									// directRateValue += tempDirectRateValue;
									countListTemp.get(j).put("TEMP_DATE", tempDate);
									countListTemp.get(j).put("OK_NUM", okNum);
									countListTemp.get(j).put("NG_NUM", ngNum);
									countListTemp.get(j).put("STATIS_DATE", statisDate);
									countListTemp.get(j).put("GROUP_CODE", groupCode);
									countListTemp.get(j).put("TEST_GROUP", key);
									countListTemp.get(j).put("WEEK", newStatisWeek);
									if (!((okNum + ngNum) == 0)) {
										countListTemp.get(j).put("ONCE_RATE", okNum / (okNum + ngNum));
									} else {
										countListTemp.get(j).put("ONCE_RATE", "0");
									}

									falgA = 1;
									continue;

								}

							}
							if (falgA == 0) {
								countListTemp.add(list1.get(i));

							}

						}

						/**
						 * 将countListTemp集合中的数据的日期通过与dayList做判断，处理成连续的日期;
						 * 
						 */
						for (int j = 0, k = dayWeekList.size(); j < k; j++) {
							for (int i = 0, l = countListTemp.size(); i < l; i++) {
								if (getStr(countListTemp.get(i).get("WEEK")).equals(getStr(dayWeekList.get(j)))) {
									a = false;
									break;
								}

								else {
									a = true;
								}

							}
							if (a) {
								mapDate = new HashMap();
								mapDate.put("STATIS_DATE", "");
								mapDate.put("WEEK", getStr(dayWeekList.get(j)));
								mapDate.put("TEST_GROUP", "");
								mapDate.put("DATA_AUTH", "");
								mapDate.put("AREA_SN", "");
								mapDate.put("MODEL_CODE_ID", "");
								mapDate.put("MODEL_NAME", "");
								mapDate.put("MODEL_SPEC", "");
								mapDate.put("OK_NUM", "0");
								mapDate.put("NG_NUM", "0");
								mapDate.put("ONCE_RATE", "0");
								countListTemp.add(mapDate);
								a = true;
							}

						}

						List<Map> newCountListTemp = new ArrayList<Map>();
						for (int j = 0, k = dayWeekList.size(); j < k; j++) {
							for (int x = 0, y = countListTemp.size(); x < y; x++) { // List<Map>
								String comPareWeek = countListTemp.get(x).get("WEEK").toString();
								if (dayWeekList.get(j).equals(comPareWeek)) {
									newCountListTemp.add(countListTemp.get(x));
									break;
								}
							}
						}

						glist2.put(key, newCountListTemp);

					}

					// System.out.println("glist2====>>" + glist2);

					Map cMap = null;
					for (String str : glist2.keySet()) {
						List<String> dList = new ArrayList<String>();
						cMap = new HashMap<>();
						// 存入不同线体
						List<Map> bList = glist2.get(str);
						bList.forEach(x -> {
							dList.add(x.get("ONCE_RATE").toString() == null ? "0" : x.get("ONCE_RATE").toString());
						});
						cMap.put("name", str);
						cMap.put("type", "line");
						cMap.put("data", dList);
						seriesDataList.add(cMap);
					}

					List<Map> weeklist = new ArrayList<Map>();
					Map<String, Object> mapWeek = new HashMap<String, Object>();
					mapWeek.put("title", "测试工序直通率");
					mapWeek.put("echartsXaxis", dayWeekList);
					mapWeek.put("seriesData", seriesDataList);
					mapWeek.put("tableInfo", resMap);
					weeklist.add(mapWeek);
					return Result.success("200", weeklist);

				}
				if ("month".equals(flag)) {

					List<String> monthList = new ArrayList<>();
					dataList.forEach(x -> {
						if (!monthList.contains(x.get("STATIS_DATE").toString())) {
							monthList.add(x.get("STATIS_DATE").toString());
						}
					});
					List<Map> monthlist = new ArrayList<Map>();
					List<Map> list2 = new ArrayList<Map>();
					Map<String, Object> map2 = new HashMap<String, Object>();

					// Map<String, List<Map>> groupBySex =
					// dataList.stream().collect(Collectors.groupingBy(Map::map.));

					// Map<String, List<Map<String, Object>>> collect =
					// dataList.stream().collect(Collectors.groupingBy(Map::));
					Map<String, List<Map>> glist2 = new HashMap<>();
					Map<String, List<Map>> glist1 = dataList.stream()
							.collect(Collectors.groupingBy(e -> getStr(e.get("TEST_GROUP"))));
					System.out.println(glist1);
					boolean a = true;
					Map mapDate = null;

					for (String key : glist1.keySet()) {
						List<Map> list1 = glist1.get(key);
						List<Map> countListTemp = new ArrayList<>();

						for (int i = 0; i < list1.size(); i++) {
							String statisDate = String.valueOf(list1.get(i).get("STATIS_DATE"));
							String tempDate = String.valueOf(list1.get(i).get("TEMP_DATE"));
							String groupCode = String.valueOf(list1.get(i).get("GROUP_CODE")) == null ? ""
									: getStr(list1.get(i).get("GROUP_CODE"));
							Long okNum = Long.parseLong(list1.get(i).get("OK_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("OK_NUM")));
							Long ngNum = Long.parseLong(list1.get(i).get("NG_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("NG_NUM")));
							Double directRateValue = Double.parseDouble(list1.get(i).get("DIRECT_RATE") == null ? "0"
									: String.valueOf(list1.get(i).get("DIRECT_RATE")));
							Double synTheSizeRate = Double.parseDouble(list1.get(i).get("SYNTHESIZE_RATE") == null ? "0"
									: String.valueOf(list1.get(i).get("SYNTHESIZE_RATE")));
							int falgA = 0;// 新增数据，1为增加count
							for (int j = 0; j < countListTemp.size(); j++) {
								String newstatisDate = String.valueOf(countListTemp.get(j).get("STATIS_DATE"));
								if (statisDate.equals(newstatisDate)) {

									Long tempOkNum = Long.parseLong(countListTemp.get(j).get("OK_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("OK_NUM")));
									Long tempNgNum = Long.parseLong(countListTemp.get(j).get("NG_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("NG_NUM")));
									/*
									 * Long tempDirectRateValue = Long
									 * .parseLong(countListTemp.get(j).get("DIRECT_RATE") == null ? "0" :
									 * String.valueOf(countListTemp.get(j).get("DIRECT_RATE")));
									 */
									Long tempSynTheSizeRateValue = Long
											.parseLong(countListTemp.get(j).get("SYNTHESIZE_RATE") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("SYNTHESIZE_RATE")));
									synTheSizeRate += tempSynTheSizeRateValue;
									okNum += tempOkNum;
									ngNum += tempNgNum;
									// directRateValue += tempDirectRateValue;
									countListTemp.get(j).put("TEMP_DATE", tempDate);
									countListTemp.get(j).put("OK_NUM", okNum);
									countListTemp.get(j).put("NG_NUM", ngNum);
									countListTemp.get(j).put("STATIS_DATE", statisDate);
									countListTemp.get(j).put("GROUP_CODE", groupCode);
									countListTemp.get(j).put("TEST_GROUP", key);
									if (!((okNum + ngNum) == 0)) {
										countListTemp.get(j).put("ONCE_RATE", okNum / (okNum + ngNum));
									} else {
										countListTemp.get(j).put("ONCE_RATE", "0");
									}
									countListTemp.get(j).put("SYNTHESIZE_RATE", synTheSizeRate);
									falgA = 1;
									continue;

								}

							}
							if (falgA == 0) {
								countListTemp.add(list1.get(i));

							}

						}
						for (int j = 0, k = monthList.size(); j < k; j++) {
							for (int i = 0, l = countListTemp.size(); i < l; i++) {
								if (getStr(countListTemp.get(i).get("STATIS_DATE")).equals(getStr(monthList.get(j)))) {
									a = false;
									break;
								}

								else {
									a = true;
								}

							}
							if (a) {
								mapDate = new HashMap();
								mapDate.put("STATIS_DATE", getStr(monthList.get(j)));
								mapDate.put("TEMP_DATE", getStr(monthList.get(j)));
								mapDate.put("TEST_GROUP", "");
								mapDate.put("GROUP_CODE", "");
								mapDate.put("OK_NUM", "0");
								mapDate.put("NG_NUM", "0");
								mapDate.put("ONCE_RATE", "0");
								mapDate.put("SYNTHESIZE_RATE", "0");
								countListTemp.add(mapDate);
								a = true;
							}

						}

						List<Map> newCountListTemp = new ArrayList<Map>();
						for (int j = 0, k = monthList.size(); j < k; j++) {
							for (int x = 0, y = countListTemp.size(); x < y; x++) { // List<Map>
								String comPareWeek = countListTemp.get(x).get("STATIS_DATE").toString();
								if (monthList.get(j).equals(comPareWeek)) {
									newCountListTemp.add(countListTemp.get(x));
									break;
								}
							}
						}
						glist2.put(key, newCountListTemp);
					}

					System.out.println("glist2====>>" + glist2);
					List<Map> aaList = new ArrayList<Map>();
					Map cMap = null;
					for (String str : glist2.keySet()) {
						List<String> dList = new ArrayList<String>();
						cMap = new HashMap<>();
						List<Map> bList = glist2.get(str);
						bList.forEach(x -> {
							dList.add(x.get("ONCE_RATE").toString() == null ? "0" : x.get("ONCE_RATE").toString());
						});
						cMap.put("name", str);
						cMap.put("type", "line");
						cMap.put("data", dList);
						aaList.add(cMap);
					}

					map2.put("title", "测试工序直通率");
					map2.put("echartsXaxis", monthList);
					map2.put("seriesData", aaList);
					map2.put("tableInfo", resMap);
					monthlist.add(map2);
					return Result.success("200", monthlist);

				}
			}
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());

		}
		return Result.fail("500", "查询失败");
	}

	private String getStr(Object object) {
		// TODO Auto-generated method stub
		return StrKit.isBlankIfStr(object) ? "" : object.toString();
	}

	/**
	 * @Description:查询工厂日历确定周首日
	 * @Param:
	 * @Return:
	 * @Author: zf
	 * @ChangeLog: 2020-4-16 zf 创建方法
	 */
	public static int getWeekFirstDay(String dataAuth) {
		int weekRaw = 1;
		String sql = "SELECT SD.VALUE AS WEEK_BEGIN from T_CO_CALENDAR T \r\n" + "LEFT JOIN SY_DICT_VAL SD \r\n"
				+ "ON T.WEEK_BEGIN = SD.CODE AND SD.DICT_CODE='WEEK_BEGIN' "
				+ "WHERE T.IS_DEFAULT='Y' AND T.DATA_AUTH=?  ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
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
	
	private PagingResult<Map<String,Object>> getTableInfo(String beginTime,String endTime,Pager pager,String dataAuth,String userId){
		String sql = "";
		if(!"".equals(dataAuth)) {
			 sql = "SELECT DISTINCT\r\n" + 
					"	T.DATA_AUTH DATA_AUTH,\r\n" + 
					"	T.AREA_SN AREA_SN,\r\n" + 
					"	E.ITEM_CODE MODEL_CODE,\r\n" + 
					"	E.ITEM_NAME MODEL_NAME,\r\n" + 
					"	E.ITEM_SPEC MODEL_SPEC,\r\n" + 
					"	C.GROUP_NAME TEST_GROUP,\r\n" + 
					"	( T.OK_QTY + T.NG_QTY ) TOTAL_NUM,\r\n" + 
					"	T.OK_QTY AS OK_NUM,\r\n" + 
					"	T.NG_QTY AS NG_NUM,\r\n" + 
					"	ROUND( T.OK_QTY / ( T.OK_QTY + T.NG_QTY ), 2 ) * 100   DIRECT_RATE,\r\n" + 
					"	TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ) AS STATIS_DATE ,\r\n" + 
					"       S.NAME AS DATA_AUTH_NAME\r\n" + 
					"FROM\r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		SUM( A.OK_QTY ) OK_QTY,\r\n" + 
					"		SUM( A.NG_QTY ) NG_QTY,\r\n" + 
					"		A.DATA_AUTH,\r\n" + 
					"		A.MO_NUMBER,\r\n" + 
					"		B.GROUP_ID,\r\n" + 
					"		A.WORK_DATE,\r\n" + 
					"		A.AREA_SN \r\n" + 
					"	FROM\r\n" + 
					"		T_MID_GROUP_STATISTIC A\r\n" + 
					"		LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP B ON A.GROUP_ID = B.ID \r\n" + 
					"		AND A.DATA_AUTH = B.DATA_AUTH \r\n" + 
					"	GROUP BY\r\n" + 
					"		B.GROUP_CODE,\r\n" + 
					"		A.WORK_DATE,\r\n" + 
					"		A.DATA_AUTH,\r\n" + 
					"		A.MO_NUMBER,\r\n" + 
					"		B.GROUP_ID,\r\n" + 
					"		A.AREA_SN \r\n" + 
					"	) T\r\n" + 
					"	LEFT JOIN T_CO_GROUP C ON T.GROUP_ID = C.ID \r\n" + 
					"	AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_PM_MO_BASE D ON T.MO_NUMBER = D.MO_NUMBER \r\n" + 
					"	AND T.DATA_AUTH = D.DATA_AUTH\r\n" + 
					"	left join T_CO_BOM BOM on BOM.id = D.MODEL_CODE_ID" +
					"	LEFT JOIN T_CO_ITEM E ON bom.Item_CODE_ID = E.id \r\n" + 
					"	AND D.DATA_AUTH = E.DATA_AUTH \r\n" + 
					"        LEFT JOIN SY_DEPT S ON T.DATA_AUTH = S.ID\r\n" + 
					"WHERE\r\n" + 
					"	C.GROUP_TYPE = '2'  AND ((coalesce(T.OK_QTY,0)) + coalesce(T.NG_QTY,0)) <> 0\r\n" + 
					"AND T.WORK_DATE BETWEEN TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') AND TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss')" +
					" 	AND  S.data_auth = ?" + 
					"ORDER BY\r\n" + 
					"	STATIS_DATE DESC";
			 return ServiceFacade.getDaoSupport().pageForMapList(sql, pager, new Object[] {beginTime,endTime,dataAuth});
		}else {
			 sql = "SELECT DISTINCT\r\n" + 
						"	T.DATA_AUTH DATA_AUTH,\r\n" + 
						"	T.AREA_SN AREA_SN,\r\n" + 
						"	E.ITEM_CODE MODEL_CODE,\r\n" + 
						"	E.ITEM_NAME MODEL_NAME,\r\n" + 
						"	E.ITEM_SPEC MODEL_SPEC,\r\n" + 
						"	C.GROUP_NAME TEST_GROUP,\r\n" + 
						"	( T.OK_QTY + T.NG_QTY ) TOTAL_NUM,\r\n" + 
						"	T.OK_QTY AS OK_NUM,\r\n" + 
						"	T.NG_QTY AS NG_NUM,\r\n" + 
						"	ROUND( T.OK_QTY / ( T.OK_QTY + T.NG_QTY ), 2 ) * 100   DIRECT_RATE,\r\n" + 
						"	TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ) AS STATIS_DATE ,\r\n" + 
						"       S.NAME AS DATA_AUTH_NAME\r\n" + 
						"FROM\r\n" + 
						"	(\r\n" + 
						"	SELECT\r\n" + 
						"		SUM( A.OK_QTY ) OK_QTY,\r\n" + 
						"		SUM( A.NG_QTY ) NG_QTY,\r\n" + 
						"		A.DATA_AUTH,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		B.GROUP_ID,\r\n" + 
						"		A.WORK_DATE,\r\n" + 
						"		A.AREA_SN \r\n" + 
						"	FROM\r\n" + 
						"		T_MID_GROUP_STATISTIC A\r\n" + 
						"		LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP B ON A.GROUP_ID = B.ID \r\n" + 
						"		AND A.DATA_AUTH = B.DATA_AUTH \r\n" + 
						"	GROUP BY\r\n" + 
						"		B.GROUP_CODE,\r\n" + 
						"		A.WORK_DATE,\r\n" + 
						"		A.DATA_AUTH,\r\n" + 
						"		A.MO_NUMBER,\r\n" + 
						"		B.GROUP_ID,\r\n" + 
						"		A.AREA_SN \r\n" + 
						"	) T\r\n" + 
						"	LEFT JOIN T_CO_GROUP C ON T.GROUP_ID = C.ID \r\n" + 
						"	AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
						"	LEFT JOIN T_PM_MO_BASE D ON T.MO_NUMBER = D.MO_NUMBER \r\n" + 
						"	AND T.DATA_AUTH = D.DATA_AUTH\r\n" + 
						"	left join T_CO_BOM BOM on BOM.id = D.MODEL_CODE_ID" +
						"	LEFT JOIN T_CO_ITEM E ON bom.Item_CODE_ID = E.id \r\n" + 
						"	AND D.DATA_AUTH = E.DATA_AUTH \r\n" + 
						"        LEFT JOIN SY_DEPT S ON T.DATA_AUTH = S.ID\r\n" + 
						"WHERE\r\n" + 
						"	C.GROUP_TYPE = '2'  AND ((coalesce(T.OK_QTY,0)) + coalesce(T.NG_QTY,0)) <> 0\r\n" + 
						"AND T.WORK_DATE BETWEEN TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') AND TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss')" +
						" 	AND  S.data_auth in (SELECT t.dept_id from sy_data_auth T WHERE USER_ID  = ?)" + 
						"ORDER BY\r\n" + 
						"	STATIS_DATE DESC";
				 return ServiceFacade.getDaoSupport().pageForMapList(sql, pager, new Object[] {beginTime,endTime,userId});
		}
	}
}
