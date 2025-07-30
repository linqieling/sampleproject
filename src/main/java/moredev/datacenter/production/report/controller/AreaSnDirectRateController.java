package moredev.datacenter.production.report.controller;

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

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.sun.jna.platform.win32.Netapi32Util.User;

/**  
* @ClassName: AreaSnDirectRateController  
* @Description: 线体直通率报表
* @author chs
* @date 2023年3月15日  
*    
*/  
@RestController
@RequestMapping("/webmvc/api/production/areaSnDirectRate")
public class AreaSnDirectRateController {

	@PostMapping("/search")
	@ResponseBody
	public Object search(@RequestBody Map<String, Object> reqMap) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String dataAuthParam = StrKit.isBlankIfStr(reqMap.get("dataAuth")) ? "" : reqMap.get("dataAuth").toString();
		UserPrincipal uerPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = uerPrincipal.getUserId();
//		String mcDataAuth = String.valueOf(modelAction.getRequest().getSession().getAttribute("mcDataAuth"));
		String flag = StrKit.isBlankIfStr(reqMap.get("flag")) ? "" : reqMap.get("flag").toString();
		String targetAccuracy = StrKit.isBlankIfStr(reqMap.get("targetAccuracy")) ? ""
				: reqMap.get("targetAccuracy").toString();
		if (StrKit.isBlank(targetAccuracy)) {
			targetAccuracy = "";
		}
		int offset = (int) reqMap.get("page");
		int limit = (int) reqMap.get("pageSize");
		// 查询条件
		Map dataMap = new HashMap();
		Calendar cd = null;
		String modelCodeId = StrKit.isBlankIfStr(reqMap.get("modelCodeId")) ? "" : reqMap.get("modelCodeId").toString();// 产品料号
		String lineBody = StrKit.isBlankIfStr(reqMap.get("areaSn")) ? "" : reqMap.get("areaSn").toString();// 产品料号;// 线体
		Long beginTimeLong = (Long) reqMap.get("beginTime");
		Long endTimeLong = (Long) reqMap.get("endTime");
		Date beginTimeDate = new Date(beginTimeLong);
		Date endTimeDate = new Date(endTimeLong);
		String beginTimeString = sdf.format(beginTimeDate);
		String endTimeString = sdf.format(endTimeDate);
		// 日期前置
		String dateSql = "";
		// 月份前置
		String monthSql = "";
		// 周前置
		String weekSql = "";
		String accordSql = "";

		// 统计数=良品数+不良品数 / 合格数=一次良品数 / 不良数=一次不良品数/
		try {
			Pager pager = Pager.byLimit(offset, limit);
			PagingResult<Map<String,Object>> resTable = getTableInfo(beginTimeString, endTimeString, pager,dataAuthParam,userId);
			accordSql = "	SELECT DISTINCT\r\n" + "	A.AREA_SN,\r\n" + "	t2.item_code as model_code,\r\n"
					+ "	T2.ITEM_NAME MODEL_NAME,\r\n" + "	T2.ITEM_SPEC MODEL_SPEC,\r\n"
					+ "	T3.DATA_AUTH DATA_AUTH,\r\n" + "	COALESCE( A.OK_NUM, 0 ) OK_NUM,\r\n"
					+ "	COALESCE(A.NG_NUM, 0 ) NG_NUM,\r\n" + "	COALESCE( A.TOTAL_NUM, 0 ) TOTAL_NUM,\r\n"
					+ "	A.STATIS_DATE,\r\n" + "	ROUND( COALESCE( A.OK_NUM, 0 ) / COALESCE( A.TOTAL_NUM, 0 ), 2 \r\n"
					+ "			)*100  DIRECT_RATE \r\n" + "   FROM \r\n" + "	(  \r\n" + "SELECT\r\n"
					+ "		T.AREA_SN,\r\n" + "		T.MO_NUMBER,\r\n" + "		T.DATA_AUTH,\r\n"
					+ "		SUM( T.OK_QTY ) OK_NUM,\r\n" + "		SUM( T.NG_QTY ) NG_NUM,\r\n"
					+ "		SUM( T.OK_QTY ) + SUM( T.NG_QTY ) TOTAL_NUM,";
			// 查询条件 筛选时间
			if ("".equals(flag)) {

				flag = "day";
			}
			if ("day".equals(flag)) {
				accordSql += "  TO_CHAR(T.WORK_DATE, 'yyyy-MM-dd') AS STATIS_DATE FROM  ";
			} else if ("week".equals(flag)) {
				// 查询工厂日历确定周首日
				cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
				int weekRaw = getWeekFirstDay(dataAuthParam);
				cd.setFirstDayOfWeek(weekRaw);

				accordSql += " TO_CHAR(T.WORK_DATE,'yyyy-MM-dd') as STATIS_DATE FROM  ";

			} else if ("month".equals(flag)) {

				accordSql += " TO_CHAR(T.WORK_DATE,'yyyy-MM') AS STATIS_DATE FROM  ";

			}

			accordSql += "	T_MID_GROUP_STATISTIC T\r\n" + "       WHERE 1=1 \r\n"
					+ "      AND T.WORK_DATE IS NOT NULL ";

			String endString = "";

			if (StrKit.isNotBlank(modelCodeId)) {
				accordSql += " AND T.MODEL_CODE_id = :ITEM_CODE_id";

				dataMap.put("ITEM_CODE_id", modelCodeId);

			}

			if (lineBody != null && lineBody != "") {
				accordSql += " AND T.AREA_SN = :AREA_SN";
				dataMap.put("AREA_SN", lineBody);

			}

			if (StrKit.isNotBlank(dataAuthParam)) {
				accordSql += " AND T.DATA_AUTH =:DATA_AUTH_A ";
				dataMap.put("DATA_AUTH_A", dataAuthParam);
			} else {
				accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_A )  ";
				dataMap.put("USER_ID_A", uerPrincipal.getUserId());
			}

			if (beginTimeLong != null) {

				dateSql = " FROM (select to_char(to_date('" + beginTimeString
						+ "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ beginTimeString
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ "trunc(to_date('" + endTimeString + "', 'yyyy/mm/dd') - to_date('" + beginTimeString
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				weekSql = " FROM (select to_char(to_date('" + beginTimeString
						+ "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ beginTimeString + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
						+ beginTimeString
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ " trunc(to_date('" + endTimeString + "', 'yyyy/mm/dd') - to_date('" + beginTimeString
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				monthSql = " FROM (select to_char(add_months(to_date('" + beginTimeString
						+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TIME,             \r\n"
						+ "to_char(add_months(to_date('" + beginTimeString
						+ "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
						+ "MONTHS_BETWEEN(to_date('" + endTimeString + "', 'yyyy/mm/dd'),to_date('" + beginTimeString
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				accordSql += " AND T.WORK_DATE BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd')+1 ";
				dataMap.put("BEGIN_DATE_ACO", beginTimeString);
				dataMap.put("END_DATE_ACO", endTimeString);
			}
			if ("day".equals(flag)) {
				if (StrKit.isNotBlank(beginTimeString)) {
					endString += "  GROUP BY \r\n" + "	T.AREA_SN,\r\n" + "	T.DATA_AUTH,\r\n" + "	T.MO_NUMBER,\r\n"
							+ "  T.WORK_DATE ORDER BY T.WORK_DATE" + ") A\r\n"
							+ "	LEFT JOIN T_PM_MO_BASE T1 ON T1.MO_NUMBER = A.MO_NUMBER AND T1.DATA_AUTH = A.DATA_AUTH\r\n"
							+ "left join T_CO_Bom bom on bom.id = t1.model_CODE_ID "
							+ "	LEFT JOIN T_CO_ITEM T2 ON bom.ITEM_CODE_ID  = T2.id AND T1.DATA_AUTH=T2.DATA_AUTH \r\n"
							+ "	LEFT JOIN SY_DEPT T3 ON A.DATA_AUTH = T3.DATA_AUTH WHERE 1=1 AND COALESCE( A.TOTAL_NUM, 0 ) <> 0\r\n"
							+ ") B ON B.STATIS_DATE = C.TEMP_DATE \r\n";
				}

				accordSql = "SELECT C.TEMP_DATE AS STATIS_DATE,\r\n" + " B.DATA_AUTH ,\r\n" + " B.AREA_SN,\r\n"
						+ " B.MODEL_CODE,\r\n" + " B.MODEL_NAME,\r\n" + " B.TOTAL_NUM,\r\n" + " B.MODEL_SPEC,\r\n" +
						// " B.GROUP_NAME,\r\n" +
						" B.OK_NUM,\r\n" + " B.NG_NUM,\r\n" + " B.DIRECT_RATE\r\n" + dateSql + accordSql + endString;

			} else if ("week".equals(flag)) {
				if (StrKit.isNotBlank(beginTimeString)) {
					if (StrKit.isNotBlank(beginTimeString)) {
						endString += "  GROUP BY \r\n" + "	T.AREA_SN,\r\n" + "	T.DATA_AUTH,\r\n"
								+ "	T.MO_NUMBER,\r\n"
								+ "  TO_CHAR(T.WORK_DATE,'yyyy-MM-dd') ORDER BY TO_CHAR(T.WORK_DATE,'yyyy-MM-dd')"
								+ "  ) A\r\n"
								+ "	LEFT JOIN T_PM_MO_BASE T1 ON T1.MO_NUMBER = A.MO_NUMBER AND T1.DATA_AUTH = A.DATA_AUTH\r\n"
								+ "	left join T_CO_BOM BOM ON BOM.ID = t1.MODEL_CODE_ID "
								+ "	LEFT JOIN T_CO_ITEM T2 ON bom.item_CODE_ID = T2.id AND T1.DATA_AUTH=T2.DATA_AUTH\r\n"
								+ "	LEFT JOIN SY_DEPT T3 ON A.DATA_AUTH = T3.DATA_AUTH WHERE 1=1 AND COALESCE( A.TOTAL_NUM, 0 ) <> 0\r\n"
								+ ") B ON B.STATIS_DATE = C.TEMP_DATE \r\n";
					}

					accordSql = "SELECT C.TEMP_DATE AS STATIS_DATE,\r\n" + " B.DATA_AUTH ,\r\n" + " B.AREA_SN,\r\n"
							+ " B.MODEL_CODE,\r\n" + " B.MODEL_NAME,\r\n" + " B.TOTAL_NUM,\r\n" + " B.MODEL_SPEC,\r\n" +
							// " B.GROUP_NAME,\r\n" +
							" B.OK_NUM,\r\n" + " B.NG_NUM,\r\n" + " B.DIRECT_RATE\r\n" + weekSql + accordSql
							+ endString;

				}
			} else if ("month".equals(flag)) {

				if (StrKit.isNotBlank(beginTimeString)) {
					if (StrKit.isNotBlank(beginTimeString)) {
						endString += "  GROUP BY \r\n" + "	T.AREA_SN,\r\n" + "	T.DATA_AUTH,\r\n"
								+ "	T.MO_NUMBER,\r\n"
								+ "   TO_CHAR(T.WORK_DATE,'yyyy-MM') ORDER BY TO_CHAR(T.WORK_DATE,'yyyy-MM')"
								+ "   ) A\r\n"
								+ "	LEFT JOIN T_PM_MO_BASE T1 ON T1.MO_NUMBER = A.MO_NUMBER AND T1.DATA_AUTH = A.DATA_AUTH\r\n"
								+ "	left join T_CO_BOM BOM ON BOM.ID = t1.MODEL_CODE_ID "
								+ "	LEFT JOIN T_CO_ITEM T2 ON bom.item_CODE_ID = T2.id AND T1.DATA_AUTH=T2.DATA_AUTH\r\n"
								+ "	LEFT JOIN SY_DEPT T3 ON A.DATA_AUTH = T3.DATA_AUTH WHERE 1=1 AND COALESCE( A.TOTAL_NUM, 0 ) <> 0\r\n"
								+ "   ) B ON B.STATIS_DATE = C.TIME \r\n";
					}

					accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + " B.DATA_AUTH ,\r\n" + " B.AREA_SN,\r\n"
							+ " B.MODEL_CODE,\r\n" + " B.MODEL_NAME,\r\n" + " B.TOTAL_NUM,\r\n" + " B.MODEL_SPEC,\r\n" +
							// " B.GROUP_NAME,\r\n" +
							" B.OK_NUM,\r\n" + " B.NG_NUM,\r\n" + " B.DIRECT_RATE\r\n" + monthSql + accordSql
							+ endString;
				}
			}

			if (targetAccuracy == null || "".equals(targetAccuracy)) {
				targetAccuracy = "0";
			}
			String accuracySql = "SELECT  DISTINCT   TEMP_A.AREA_SN,\r\n'" + targetAccuracy + "' AS TARGET_RATE,\r\n"
					+ "       TEMP_A.DATA_AUTH,\r\n" + " TEMP_A.STATIS_DATE,\r\n" + "       TEMP_A.MODEL_CODE,\r\n"
					+ "       TEMP_A.MODEL_NAME,\r\n" + "       TEMP_A.TOTAL_NUM,\r\n"
					+ "        TEMP_A.MODEL_SPEC, \r\n"
					// +" TEMP_A.GROUP_NAME,\r\n"
					+ "        TEMP_A.OK_NUM ,\r\n" + "        TEMP_A.NG_NUM ,\r\n" + "        TEMP_A.DIRECT_RATE\r\n"
					+ "        FROM ( " + accordSql + ") TEMP_A  ORDER BY TEMP_A.STATIS_DATE";
			List<Map> dataList = ServiceFacade.getDaoSupport().queryForMapList(accuracySql, dataMap);
			if (dataList != null && dataList.size() > 0) {

				if ("day".equals(flag)) {
					List<String> dayList = new ArrayList<>();
					dataList.forEach(x -> {
						if (!dayList.contains(x.get("STATIS_DATE").toString())) {

							dayList.add(x.get("STATIS_DATE").toString());
						}
					});

					List<Map> daylist = new ArrayList<Map>();// 最终返回每天的数据
					// List<Map> list2 = new ArrayList<Map>();
					Map<String, Object> map2 = new HashMap<String, Object>();
					// Map<String, List<Map>> groupBySex =
					// dataList.stream().collect(Collectors.groupingBy(Map::map.));

					// Map<String, List<Map<String, Object>>> collect =
					// dataList.stream().collect(Collectors.groupingBy(Map::));
					Map<String, List<Map>> glist2 = new HashMap<>();
					Map<String, List<Map>> glist1 = dataList.stream().collect(
							Collectors.groupingBy(e -> e.get("AREA_SN") == null ? "" : getStr(e.get("AREA_SN"))));// 将不同的AREA_SN分组
					boolean a = true;
					Map mapDate = null;
					for (String key : glist1.keySet()) {
						List<Map> list1 = glist1.get(key);
						List<Map> countListTemp = new ArrayList<>();

						for (int i = 0; i < list1.size(); i++) {
							String statisDate = getStr(list1.get(i).get("STATIS_DATE"));
							String targetRate = String.valueOf(list1.get(i).get("TARGET_RATE"));
							String dataAuth = String.valueOf(list1.get(i).get("DATA_AUTH")) == null ? ""
									: getStr(list1.get(i).get("DATA_AUTH"));
							String modeCode = String.valueOf(list1.get(i).get("MODEL_CODE")) == null ? ""
									: getStr(list1.get(i).get("MODEL_CODE"));
							String modelSpec = String.valueOf(list1.get(i).get("MODEL_SPEC")) == null ? ""
									: getStr(list1.get(i).get("MODEL_SPEC"));
							String modelNAME = String.valueOf(list1.get(i).get("MODEL_NAME")) == null ? ""
									: getStr(list1.get(i).get("MODEL_NAME"));
							Double totalNum = Double.parseDouble(list1.get(i).get("TOTAL_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("TOTAL_NUM")));
							Double okNum = Double.parseDouble(list1.get(i).get("OK_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("OK_NUM")));
							Double ngNum = Double.parseDouble(list1.get(i).get("NG_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("NG_NUM")));
							Double directRateValue = Double.parseDouble(list1.get(i).get("DIRECT_RATE") == null ? "0.00"
									: String.valueOf(list1.get(i).get("DIRECT_RATE")));
							int falgA = 0;// 新增数据，1为增加count
							for (int j = 0; j < countListTemp.size(); j++) {
								String newstatisDate = String.valueOf(countListTemp.get(j).get("STATIS_DATE"));
								if (statisDate.equals(newstatisDate)) {

									Double tempTotalNum = Double
											.parseDouble(countListTemp.get(j).get("TOTAL_NUM") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("TOTAL_NUM")));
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
									totalNum = +tempTotalNum;
									okNum += tempOkNum;
									ngNum += tempNgNum;
									// directRateValue += tempDirectRateValue;
									countListTemp.get(j).put("TOTAL_NUM", totalNum);
									countListTemp.get(j).put("OK_NUM", okNum);
									countListTemp.get(j).put("NG_NUM", ngNum);
									countListTemp.get(j).put("STATIS_DATE", newstatisDate);
									countListTemp.get(j).put("MODEL_CODE_ID", modelCodeId);
									countListTemp.get(j).put("TARGET_RATE", targetRate);
									countListTemp.get(j).put("MODEL_SPEC", modelSpec);
									countListTemp.get(j).put("MODEL_NAME", modelNAME);
									countListTemp.get(j).put("AREA_AN", key);
									if (!(totalNum == 0)) {
										countListTemp.get(j).put("DIRECT_RATE", okNum / totalNum);
									} else {
										countListTemp.get(j).put("DIRECT_RATE", "0");
									}
									countListTemp.get(j).put("DATA_AUTH", dataAuth);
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
						for (int j = 0, k = dayList.size(); j < k; j++) {
							for (int i = 0, l = countListTemp.size(); i < l; i++) {
								if (getStr(countListTemp.get(i).get("STATIS_DATE")).equals(getStr(dayList.get(j)))) {
									a = false;
									break;
								}

								else {
									a = true;
								}

							}
							if (a) {
								mapDate = new HashMap();
								mapDate.put("STATIS_DATE", getStr(dayList.get(j)));
								mapDate.put("TARGET_RATE", glist1.get(key).get(0).get("TARGET_RATE"));
								mapDate.put("DATA_AUTH", "");
								mapDate.put("AREA_SN", "");
								mapDate.put("MODEL_CODE", "");
								mapDate.put("MODEL_NAME", "");
								mapDate.put("MODEL_SPEC", "");
								mapDate.put("OK_NUM", "0");
								mapDate.put("NG_NUM", "0");
								mapDate.put("DIRECT_RATE", "0");
								countListTemp.add(mapDate);
								a = true;
							}

						}

						List<Map> newCountListTemp = new ArrayList<Map>();
						for (int j = 0, k = dayList.size(); j < k; j++) {
							for (int x = 0, y = countListTemp.size(); x < y; x++) { // List<Map>
								String comPareWeek = countListTemp.get(x).get("STATIS_DATE").toString();
								if (dayList.get(j).equals(comPareWeek)) {

									newCountListTemp.add(countListTemp.get(x));
									break;
								}
							}
						}
						// glist2.put(key, countListTemp);
						glist2.put(key, newCountListTemp);
					}

					System.out.println("glist2====>>" + glist2);
					List<Map> aaList = new ArrayList<Map>();
					Map cMap = null;
					for (String str : glist2.keySet()) {
						List<String> dList = new ArrayList<String>();
						cMap = new HashMap<>();
						// 存入不同线体
						List<Map> bList = glist2.get(str);
						bList.forEach(x -> {
							dList.add(x.get("DIRECT_RATE") == null ? "0" : getStr(x.get("DIRECT_RATE")));
						});
						cMap.put("name", str);
						cMap.put("type", "line");
						cMap.put("data", dList);
						aaList.add(cMap);
					}
					map2.put("title", "线体直通率");

					List<String> newdayList = new ArrayList<String>();
					dayList.forEach(x -> {
						//
						System.out.println(1);
						String newday = x.substring(5, 10);
						newdayList.add(newday);

					});
					map2.put("echartsXaxis", newdayList);
					map2.put("seriesData", aaList);
					
					map2.put("resTable", resTable);
					daylist.add(map2);

					System.out.println(daylist);
					return Result.success(daylist);
				}

				if ("week".equals(flag)) {

					Map<String, Object> result = new HashMap<String, Object>();
					// 筛选出只有STATIS_DATE字段的数组
					List<String> weekDayList = new ArrayList<>();
					dataList.forEach(x -> {
						if (!weekDayList.contains(x.get("STATIS_DATE").toString())) {

							weekDayList.add(x.get("STATIS_DATE").toString());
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

						for (int j = 0; j < dataList.size(); j++) {
							long dateStatis = sdf.parse(dataList.get(j).get("STATIS_DATE").toString()).getTime();

							long dateFirst = sdf.parse(wrapMap.get(0)).getTime();

							long dateLast = sdf.parse(wrapMap.get(wrapMap.size() - 1)).getTime();
							;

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
							Collectors.groupingBy(e -> e.get("AREA_SN") == null ? "" : getStr(e.get("AREA_SN"))));// 将不同的AREA_SN分组

					Map<String, List<Map>> glist2 = new HashMap<>();// 存入处理AREA_SN分组后的数据
					boolean a = true;
					Map mapDate = null;
					for (String key : glist1.keySet()) {

						List<Map> list1 = glist1.get(key);// 得到分组之后线体的列表
						List<Map> countListTemp = new ArrayList<>();// 存入处理同一周的列表

						for (int i = 0; i < list1.size(); i++) {
							String statisWeek = String.valueOf(list1.get(i).get("WEEK"));
							String statisDate = getStr(list1.get(i).get("STATIS_DATE"));
							String targetRate = getStr(list1.get(i).get("TARGET_RATE"));
							String dataAuth = null == list1.get(i).get("DATA_AUTH") ? ""
									: getStr(list1.get(i).get("DATA_AUTH"));
							String modeCode = null == list1.get(i).get("MODEL_CODE") ? ""
									: getStr(list1.get(i).get("MODEL_CODE"));
							String modelSpec = null == list1.get(i).get("MODEL_SPEC") ? ""
									: getStr(list1.get(i).get("MODEL_SPEC"));
							String modelNAME = null == list1.get(i).get("MODEL_NAME") ? ""
									: getStr(list1.get(i).get("MODEL_NAME"));
							Long totalNum = null == list1.get(i).get("TOTAL_NUM") ? 0l
									: Long.parseLong(String.valueOf(list1.get(i).get("TOTAL_NUM")));
							Long okNum = null == list1.get(i).get("OK_NUM") ? 0l
									: Long.parseLong(String.valueOf(list1.get(i).get("OK_NUM")));
							Long ngNum = null == list1.get(i).get("NG_NUM") ? 0l
									: Long.parseLong(String.valueOf(list1.get(i).get("NG_NUM")));
							Double directRateValue = null == list1.get(i).get("DIRECT_RATE") ? 0
									: Double.parseDouble(String.valueOf(list1.get(i).get("DIRECT_RATE")));
							int falgA = 0;// 新增数据，1为增加count
							for (int j = 0; j < countListTemp.size(); j++) {
								String newStatisWeek = String.valueOf(countListTemp.get(j).get("WEEK"));
								if (statisWeek.equals(newStatisWeek)) {

									Long tempTotalNum = Long
											.parseLong(countListTemp.get(j).get("TOTAL_NUM") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("TOTAL_NUM")));
									Long tempOkNum = Long.parseLong(countListTemp.get(j).get("OK_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("OK_NUM")));
									Long tempNgNum = Long.parseLong(countListTemp.get(j).get("NG_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("NG_NUM")));
									/*
									 * Long tempDirectRateValue = Long
									 * .parseLong(countListTemp.get(j).get("DIRECT_RATE") == null ? "0" :
									 * String.valueOf(countListTemp.get(j).get("DIRECT_RATE")));
									 */
									totalNum = +tempTotalNum;
									okNum += tempOkNum;
									ngNum += tempNgNum;
									// directRateValue += tempDirectRateValue;
									countListTemp.get(j).put("TOTAL_NUM", totalNum);
									countListTemp.get(j).put("OK_NUM", okNum);
									countListTemp.get(j).put("NG_NUM", ngNum);
									countListTemp.get(j).put("WEEK", newStatisWeek);
									countListTemp.get(j).put("STATIS_DATE", statisDate);
									countListTemp.get(j).put("MODEL_CODE_ID", modelCodeId);
									countListTemp.get(j).put("TARGET_RATE", targetRate);
									countListTemp.get(j).put("MODEL_SPEC", modelSpec);
									countListTemp.get(j).put("MODEL_NAME", modelNAME);
									countListTemp.get(j).put("AREA_AN", key);
									if (!(totalNum == 0)) {
										countListTemp.get(j).put("DIRECT_RATE", okNum / totalNum);
									} else {
										countListTemp.get(j).put("DIRECT_RATE", "0");
									}
									countListTemp.get(j).put("DATA_AUTH", dataAuth);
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
								System.out.println("进入");
								mapDate = new HashMap();
								mapDate.put("STATIS_DATE", "");
								mapDate.put("WEEK", getStr(dayWeekList.get(j)));
								mapDate.put("TARGET_RATE", glist1.get(key).get(0).get("TARGET_RATE"));
								mapDate.put("DATA_AUTH", "");
								mapDate.put("AREA_SN", "");
								mapDate.put("MODEL_CODE", "");
								mapDate.put("MODEL_NAME", "");
								mapDate.put("MODEL_SPEC", "");
								mapDate.put("OK_NUM", "0");
								mapDate.put("NG_NUM", "0");
								mapDate.put("DIRECT_RATE", "0");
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
						// glist2.put(key, countListTemp);
						glist2.put(key, newCountListTemp);
					}

					System.out.println("glist2====>>" + glist2);

					Map cMap = null;
					for (String str : glist2.keySet()) {
						List<String> dList = new ArrayList<String>();
						cMap = new HashMap<>();
						// 存入不同线体
						List<Map> bList = glist2.get(str);
						bList.forEach(x -> {
							dList.add(x.get("DIRECT_RATE") == null ? "0" : getStr(x.get("DIRECT_RATE")));
						});
						cMap.put("name", str);
						cMap.put("type", "line");
						cMap.put("data", dList);
						seriesDataList.add(cMap);
					}

					List<Map> weeklist = new ArrayList<Map>();
					Map<String, Object> mapWeek = new HashMap<String, Object>();
					mapWeek.put("title", "线体直通率");
					mapWeek.put("echartsXaxis", dayWeekList);
					mapWeek.put("seriesData", seriesDataList);
					mapWeek.put("resTable", resTable);
					weeklist.add(mapWeek);
					return Result.success(weeklist);

				}

				if ("month".equals(flag)) {

					List<String> monthList = new ArrayList<>();
					dataList.forEach(x -> {
						if (!monthList.contains(x.get("STATIS_DATE").toString())) {

							monthList.add(x.get("STATIS_DATE").toString());
						}
					});
					List<Map> monthlist = new ArrayList<Map>();// 存入最终返回每月的数据
					Map<String, Object> map2 = new HashMap<String, Object>();
					Map<String, List<Map>> glist2 = new HashMap<>();
					Map<String, List<Map>> glist1 = dataList.stream().collect(
							Collectors.groupingBy(e -> e.get("AREA_SN") == null ? "" : getStr(e.get("AREA_SN"))));// 将不同的AREA_SN分组
					boolean a = true;
					Map mapDate = null;
					for (String key : glist1.keySet()) {
						List<Map> list1 = glist1.get(key);
						List<Map> countListTemp = new ArrayList<>();

						for (int i = 0; i < list1.size(); i++) {
							String statisDate = getStr(list1.get(i).get("STATIS_DATE"));
							String targetRate = String.valueOf(list1.get(i).get("TARGET_RATE"));
							String dataAuth = String.valueOf(list1.get(i).get("DATA_AUTH")) == null ? ""
									: getStr(list1.get(i).get("DATA_AUTH"));
							String modeCode = String.valueOf(list1.get(i).get("MODEL_CODE")) == null ? ""
									: getStr(list1.get(i).get("MODEL_CODE"));
							String modelSpec = String.valueOf(list1.get(i).get("MODEL_SPEC")) == null ? ""
									: getStr(list1.get(i).get("MODEL_SPEC"));
							String modelNAME = String.valueOf(list1.get(i).get("MODEL_NAME")) == null ? ""
									: getStr(list1.get(i).get("MODEL_NAME"));
							Long totalNum = Long.parseLong(list1.get(i).get("TOTAL_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("TOTAL_NUM")));
							Long okNum = Long.parseLong(list1.get(i).get("OK_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("OK_NUM")));
							Long ngNum = Long.parseLong(list1.get(i).get("NG_NUM") == null ? "0"
									: String.valueOf(list1.get(i).get("NG_NUM")));
							Double directRateValue = Double.parseDouble(list1.get(i).get("DIRECT_RATE") == null ? "0.00"
									: String.valueOf(list1.get(i).get("DIRECT_RATE")));
							int falgA = 0;// 新增数据，1为增加count
							for (int j = 0; j < countListTemp.size(); j++) {
								String newstatisDate = String.valueOf(countListTemp.get(j).get("STATIS_DATE"));
								if (statisDate.equals(newstatisDate)) {

									Long tempTotalNum = Long
											.parseLong(countListTemp.get(j).get("TOTAL_NUM") == null ? "0"
													: String.valueOf(countListTemp.get(j).get("TOTAL_NUM")));
									Long tempOkNum = Long.parseLong(countListTemp.get(j).get("OK_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("OK_NUM")));
									Long tempNgNum = Long.parseLong(countListTemp.get(j).get("NG_NUM") == null ? "0"
											: String.valueOf(countListTemp.get(j).get("NG_NUM")));
									/*
									 * Long tempDirectRateValue = Long
									 * .parseLong(countListTemp.get(j).get("DIRECT_RATE") == null ? "0" :
									 * String.valueOf(countListTemp.get(j).get("DIRECT_RATE")));
									 */
									totalNum = +tempTotalNum;
									okNum += tempOkNum;
									ngNum += tempNgNum;
									// directRateValue += tempDirectRateValue;
									countListTemp.get(j).put("TOTAL_NUM", totalNum);
									countListTemp.get(j).put("OK_NUM", okNum);
									countListTemp.get(j).put("NG_NUM", ngNum);
									countListTemp.get(j).put("STATIS_DATE", newstatisDate);
									countListTemp.get(j).put("MODEL_CODE_ID", modelCodeId);
									countListTemp.get(j).put("TARGET_RATE", targetRate);
									countListTemp.get(j).put("MODEL_SPEC", modelSpec);
									countListTemp.get(j).put("MODEL_NAME", modelNAME);
									countListTemp.get(j).put("AREA_AN", key);
									if (!(totalNum == 0)) {
										countListTemp.get(j).put("DIRECT_RATE", okNum / totalNum);
									} else {
										countListTemp.get(j).put("DIRECT_RATE", "0");
									}
									countListTemp.get(j).put("DATA_AUTH", dataAuth);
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
								mapDate.put("TARGET_RATE", glist1.get(key).get(0).get("TARGET_RATE"));
								mapDate.put("DATA_AUTH", "");
								mapDate.put("AREA_SN", "");
								mapDate.put("MODEL_CODE", "");
								mapDate.put("MODEL_NAME", "");
								mapDate.put("MODEL_SPEC", "");
								mapDate.put("OK_NUM", "0");
								mapDate.put("NG_NUM", "0");
								mapDate.put("DIRECT_RATE", "0");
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
						// glist2.put(key, countListTemp);
						glist2.put(key, newCountListTemp);
					}

					System.out.println("glist2====>>" + glist2);
					List<Map> aaList = new ArrayList<Map>();
					Map cMap = null;
					for (String str : glist2.keySet()) {
						List<String> dList = new ArrayList<String>();
						cMap = new HashMap<>();
						// 存入不同线体
						List<Map> bList = glist2.get(str);
						bList.forEach(x -> {
							dList.add(x.get("DIRECT_RATE") == null ? "0" : getStr(x.get("DIRECT_RATE")));
						});
						cMap.put("name", str);
						cMap.put("type", "line");
						cMap.put("data", dList);
						aaList.add(cMap);
					}
					map2.put("title", "线体直通率");
					map2.put("echartsXaxis", monthList);
					map2.put("seriesData", aaList);
					map2.put("resTable", resTable);
					monthlist.add(map2);

					System.out.println(monthlist);
					return Result.success(monthlist);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}

		return null;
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
		String sql  = "";
		if(!"".equals(dataAuth)) {
			sql ="SELECT DISTINCT B.AREA_SN  \"areaSn\",\r\n" + 
					"                T1.MODEL_CODE_ID \"modelCodeId\",\r\n" + 
					"								T2.ITEM_CODE \"itemCode\",\r\n" + 
					"								de.name as \"dataAuthName\",\r\n" + 
					"                T2.ITEM_NAME \"modelName\",\r\n" + 
					"                T2.ITEM_SPEC \"modelSpec\",\r\n" + 
					"                T3.DATA_AUTH \"dataAuth\",\r\n" + 
					"                COALESCE(B.OK_QTY, 0) \"okNum\",\r\n" + 
					"                COALESCE(B.NG_QTY, 0) \"ngNum\",\r\n" + 
					"                B.OK_QTY + B.NG_QTY \"totalNum\",\r\n" + 
					"                ROUND(COALESCE(B.OK_QTY, 0) / CASE\r\n" + 
					"                        WHEN (COALESCE(B.OK_QTY, 0) + COALESCE(B.NG_QTY, 0)) = 0 THEN\r\n" + 
					"                         1\r\n" + 
					"                        ELSE\r\n" + 
					"                         COALESCE(B.OK_QTY, 0) + COALESCE(B.NG_QTY, 0)\r\n" + 
					"                      END,\r\n" + 
					"                      2) * 100 || '%' \"directRate\",\r\n" + 
					"                TO_CHAR(B.WORK_DATE, 'yyyy-MM-dd') AS \"statisDate\" \r\n" + 
					"  FROM (SELECT T.AREA_SN,\r\n" + 
					"               T.MO_NUMBER,\r\n" + 
					"               T.DATA_AUTH,\r\n" + 
					"               SUM(T.OK_QTY) OK_QTY,\r\n" + 
					"               SUM(T.NG_QTY) NG_QTY,\r\n" + 
					"               T.WORK_DATE\r\n" + 
					"          FROM T_MID_GROUP_STATISTIC T where T.WORK_DATE BETWEEN TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') AND TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss')\r\n" + 
					"         GROUP BY T.AREA_SN, T.WORK_DATE, T.DATA_AUTH, T.MO_NUMBER) B\r\n" + 
					"  LEFT JOIN T_PM_MO_BASE T1\r\n" + 
					"    ON T1.MO_NUMBER = B.MO_NUMBER\r\n" + 
					"   AND T1.DATA_AUTH = B.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_CO_BOM bom \r\n" + 
					"		on bom.id = MODEL_CODE_ID\r\n" + 
					"  LEFT JOIN T_CO_ITEM T2\r\n" + 
					"    ON bom.ITEM_CODE_ID = T2.id\r\n" + 
					"   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"  LEFT JOIN SY_DEPT T3\r\n" + 
					"    ON B.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"	LEFT JOIN sy_dept de\r\n" + 
					"	on t3.data_auth = de.id\r\n" + 
					" 	where  T3.data_auth = ?" + 
					" ORDER BY \"statisDate\" DESC\r\n" ;
			return ServiceFacade.getDaoSupport().pageForMapList(sql, pager, new Object[] {beginTime,endTime,dataAuth});
		}else {
			sql ="SELECT DISTINCT B.AREA_SN  \"areaSn\",\r\n" + 
					"                T1.MODEL_CODE_ID \"modelCodeId\",\r\n" + 
					"								T2.ITEM_CODE \"itemCode\",\r\n" + 
					"								de.name as \"dataAuthName\",\r\n" + 
					"                T2.ITEM_NAME \"modelName\",\r\n" + 
					"                T2.ITEM_SPEC \"modelSpec\",\r\n" + 
					"                T3.DATA_AUTH \"dataAuth\",\r\n" + 
					"                COALESCE(B.OK_QTY, 0) \"okNum\",\r\n" + 
					"                COALESCE(B.NG_QTY, 0) \"ngNum\",\r\n" + 
					"                B.OK_QTY + B.NG_QTY \"totalNum\",\r\n" + 
					"                ROUND(COALESCE(B.OK_QTY, 0) / CASE\r\n" + 
					"                        WHEN (COALESCE(B.OK_QTY, 0) + COALESCE(B.NG_QTY, 0)) = 0 THEN\r\n" + 
					"                         1\r\n" + 
					"                        ELSE\r\n" + 
					"                         COALESCE(B.OK_QTY, 0) + COALESCE(B.NG_QTY, 0)\r\n" + 
					"                      END,\r\n" + 
					"                      2) * 100 || '%' \"directRate\",\r\n" + 
					"                TO_CHAR(B.WORK_DATE, 'yyyy-MM-dd') AS \"statisDate\" \r\n" + 
					"  FROM (SELECT T.AREA_SN,\r\n" + 
					"               T.MO_NUMBER,\r\n" + 
					"               T.DATA_AUTH,\r\n" + 
					"               SUM(T.OK_QTY) OK_QTY,\r\n" + 
					"               SUM(T.NG_QTY) NG_QTY,\r\n" + 
					"               T.WORK_DATE\r\n" + 
					"          FROM T_MID_GROUP_STATISTIC T where T.WORK_DATE BETWEEN TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') AND TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss')\r\n" + 
					"         GROUP BY T.AREA_SN, T.WORK_DATE, T.DATA_AUTH, T.MO_NUMBER) B\r\n" + 
					"  LEFT JOIN T_PM_MO_BASE T1\r\n" + 
					"    ON T1.MO_NUMBER = B.MO_NUMBER\r\n" + 
					"   AND T1.DATA_AUTH = B.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_CO_BOM bom \r\n" + 
					"		on bom.id = MODEL_CODE_ID\r\n" + 
					"  LEFT JOIN T_CO_ITEM T2\r\n" + 
					"    ON bom.ITEM_CODE_ID = T2.id\r\n" + 
					"   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"  LEFT JOIN SY_DEPT T3\r\n" + 
					"    ON B.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"	LEFT JOIN sy_dept de\r\n" + 
					"	on t3.data_auth = de.id\r\n" + 
					" 	where  T3.data_auth in (SELECT t.dept_id from sy_data_auth T WHERE USER_ID  = ?)" + 
					" ORDER BY \"statisDate\" DESC\r\n" ;
			return ServiceFacade.getDaoSupport().pageForMapList(sql, pager, new Object[] {beginTime,endTime,userId});
		}
	}
}
