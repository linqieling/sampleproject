package moredev.datacenter.quality.dao;

import cn.hutool.core.date.DateUtil;
import com.alibaba.druid.util.StringUtils;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.sdk.ServiceFacade;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年3月2日 下午5:51:46
 * @description IQC样本不良率公共类
 */
public class GetIqcBadSampleRateDataDao {

    /**
     * 
     * @Title: getIqcBadSampleRateData
     * @author cgc
     * @date 2023年3月2日下午5:51:10
     * @Description:IQC样本不良率 数据获取
     */
    public static List<Map<String, Object>> getIqcBadSampleRateData(String itemCodeIds, String supplierIds,
            String itemGenres, String flag, String beginDate, String endDate, String dataAuth, String userId,
            String targetPassRate) {

        Calendar cd = null;
        // 日期前置
        String dateSql = "";
        // 月份前置
        String monthSql = "";
        // 周前置
        String weekSql = "";
        // 2024/07/29 lj #38876 统计由创建时间改为审核时间 
        // 允收批数/拒收批数/让步接收批数/部分接收批数 
        String accordSql = "SELECT\r\n" +
                "		D.* \r\n" +
                "	FROM\r\n" +
                "		(\r\n" +
                "		SELECT\r\n" +
                "			* \r\n" +
                "		FROM\r\n" +
                "			(\r\n" +
                "			SELECT\r\n" +
                "				SUM( T3.ERROR_QTY ) AS ACO_COUNT,\r\n" +
                "				SUM( T3.TEST_QTY ) AS TOTAL_COUNT_EXAMINE,\r\n" +
                "				T3.TEST_RESULT,";

        // 所有检验批
        String totalSql = "SELECT SUM(T3.TEST_QTY) AS TOTAL_COUNT, ";

        String allSqlHead = "";

        // 查询条件 筛选时间
        if ("day".equals(flag)) {
            if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
                totalSql += " TO_CHAR( T.AUDIT_TIME, 'yyyy-MM-dd' ) AS STATIS_DATE \r\n" +
                        "	FROM\r\n" +
                        "		T_QM_INSPECT_PARENT_INFO T3\r\n" +
                        "		LEFT JOIN T_QM_INSPECT_INFO T ON T.ID = T3.DOC_ID ";
                accordSql += "TO_CHAR( T.AUDIT_TIME, 'yyyy-MM-dd' ) AS STATIS_DATE \r\n" +
                        "			FROM\r\n" +
                        "				T_QM_INSPECT_PARENT_INFO T3\r\n" +
                        "				LEFT JOIN T_QM_INSPECT_INFO T ON T.ID = T3.DOC_ID ";
            }

        } else if ("week".equals(flag)) {
            // 查询工厂日历确定周首日
            cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
            int weekRaw = 1;
            cd.setFirstDayOfWeek(weekRaw);
            if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
                totalSql += "TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
                        + "  LEFT JOIN T_QM_INSPECT_INFO T ON T.ID = T3.DOC_ID ";
                accordSql += "	TO_CHAR( T.AUDIT_TIME, 'yyyy-MM-dd' ) AS STATIS_DATE,\r\n" +
                        "  TO_CHAR( T.AUDIT_TIME, 'yyyy-MM-dd' ) AS TEMP_DATE \r\n" +
                        "FROM\r\n" +
                        "	T_QM_INSPECT_PARENT_INFO T3\r\n" +
                        "	LEFT JOIN T_QM_INSPECT_INFO T ON T.ID = T3.DOC_ID ";
            }
        } else if ("month".equals(flag)) {
            if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
                totalSql += "TO_CHAR(T.AUDIT_TIME,'yyyy-MM') AS STATIS_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
                        + "  LEFT JOIN T_QM_INSPECT_INFO T ON T.ID = T3.DOC_ID ";
                accordSql += "TO_CHAR( T.AUDIT_TIME, 'yyyy-MM' ) AS STATIS_DATE \r\n" +
                        "FROM\r\n" +
                        "	T_QM_INSPECT_PARENT_INFO T3\r\n" +
                        "	LEFT JOIN T_QM_INSPECT_INFO T ON T.ID = T3.DOC_ID ";
            }
        }

        String totalWhereSql = "	WHERE\r\n" +
                "		1 = 1 \r\n" +
                "		AND T.STATUS IN ( '5', '7' ) \r\n" +
                "		AND T.TEST_STEP = '1' \r\n" +
                "		AND T.CREATE_TIME IS NOT NULL ";

        String accordWhereSql = "			WHERE\r\n" +
                "				T3.TEST_RESULT = '2' \r\n" +
                "				AND T.STATUS IN ( '5' ) \r\n" +
                "				AND T.TEST_STEP = '1' \r\n" +
                "				AND T.AUDIT_TIME IS NOT NULL ";

        String endString = "";
        String endString2 = "";

        if (!StringUtils.isEmpty(itemCodeIds)) {

            totalWhereSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds + "'";
            accordWhereSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds + "'";
        }

        if (!StringUtils.isEmpty(supplierIds)) {
            totalWhereSql += " AND T.SUPPLIER_ID = '" + supplierIds + "'";
            accordWhereSql += " AND T.SUPPLIER_ID = '" + supplierIds + "'";
        }

        if (!StringUtils.isEmpty(itemGenres)) {
            totalSql += "   LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n" +
                    "		LEFT JOIN T_CO_ITEM_EXTEND TD ON TD.ITEM_ID = T2.ID \r\n";
            accordSql += "LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n" +
                    "	  LEFT JOIN T_CO_ITEM_EXTEND TD ON TD.ITEM_ID = T2.ID \r\n";
            totalWhereSql += " AND TD.ITEM_GENRE = '" + itemGenres + "'";
            accordWhereSql += " AND TD.ITEM_GENRE = '" + itemGenres + "'";
        }

        if (!StringUtils.isEmpty(dataAuth)) {
            totalWhereSql += " AND T.DATA_AUTH = '" + dataAuth + "'";
            accordWhereSql += " AND T.DATA_AUTH = '" + dataAuth + "'";
        }
        // else {
        // totalWhereSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH
        // WHERE USER_ID= ?) ";
        // accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE
        // USER_ID= ?) ";
        // }
        String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
        if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
            if ("pg".equals(sqlLanguage)) {
                dateSql = " FROM(" + "select to_char(to_date('\r\n" + beginDate +
                        "', 'yyyy-MM-dd') + (row_number () over () - 1 || 'day') :: interval, 'yyyy-MM-dd') as TIME, \r\n"
                        +
                        "to_char(to_date('\r\n" + beginDate +
                        "','yyyy-MM-dd') + (row_number () over () - 1 || 'day') :: interval, 'yyyy-MM-dd') as TEMP_DATE\r\n"
                        +
                        "from generate_series (DATE '\r\n" + beginDate +
                        "', DATE '\r\n" + endDate +
                        "', '1 day')" + ") C LEFT JOIN (";

                weekSql = " FROM(" + "select to_char(to_date('\r\n" + beginDate +
                        "', 'yyyy-MM-dd') + (row_number () over () - 1 || 'day') :: interval, 'yyyy-MM-dd') as TIME, \r\n"
                        +
                        "to_char(to_date('\r\n" + beginDate +
                        "','yyyy-MM-dd') + (row_number () over () - 1 || 'day') :: interval, 'yyyy-MM-dd') as TEMP_DATE,\r\n"
                        +
                        "to_char(to_date('\r\n" + beginDate +
                        "','yyyy-MM-dd') + (row_number () over () - 1 || 'day') :: interval, 'yyyy') as YEAR\r\n" +
                        "from generate_series (DATE '\r\n" + beginDate +
                        "', DATE '\r\n" + endDate +
                        "', '1 day')" + ") C LEFT JOIN (";

                monthSql = " FROM(" + "select to_char(to_date('\r\n" + beginDate +
                        "', 'yyyy-MM-dd') + (row_number () over () - 1 || 'MONTHS') :: interval, 'yyyy-MM') as TIME, \r\n"
                        +
                        "to_char(to_date('\r\n" + beginDate +
                        "','yyyy-MM-dd') + (row_number () over () - 1 || 'MONTHS') :: interval, 'yyyy-MM') as TEMP_DATE\r\n"
                        +
                        "from generate_series (DATE '\r\n" + beginDate +
                        "', DATE '\r\n" + endDate +
                        "', '1 MONTHS')" + ") C LEFT JOIN (";
            } else {
                dateSql = " FROM (select to_char(to_date('" + beginDate
                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
                        + beginDate
                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
                        + "trunc(to_date('" + endDate + "', 'yyyy-mm-dd') - to_date('" + beginDate
                        + "', 'yyyy-mm-dd')) + 1)C LEFT JOIN (";

                weekSql = " FROM (select to_char(to_date('" + beginDate
                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
                        + beginDate + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
                        + beginDate
                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
                        + " trunc(to_date('" + endDate + "', 'yyyy-mm-dd') - to_date('" + beginDate
                        + "', 'yyyy-mm-dd')) + 1)C LEFT JOIN (";

                monthSql = " FROM (select to_char(add_months(to_date('" + beginDate
                        + "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TIME,             \r\n"
                        + "to_char(add_months(to_date('" + beginDate
                        + "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
                        + "MONTHS_BETWEEN(to_date('" + endDate + "', 'yyyy/mm/dd'),to_date('" + beginDate
                        + "', 'yyyy-mm-dd')) + 1)C LEFT JOIN (";
            }
            totalWhereSql += " AND T.AUDIT_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('"
                    + endDate + "','yyyy-MM-dd')+1 ";
            accordWhereSql += " AND T.AUDIT_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('"
                    + endDate + "','yyyy-MM-dd')+1 ";
        }

        if ("day".equals(flag)) {
            if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
                endString += " GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
                endString2 += " GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd'),T3.TEST_RESULT ORDER BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd')) T "
                        + ")  D )B ON B.STATIS_DATE = C.TIME ORDER BY C.TEMP_DATE";
            }

            totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT " + dateSql
                    + totalSql + totalWhereSql + endString;
            accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + "               C.TEMP_DATE,\r\n"
                    + "               COALESCE(B.ACO_COUNT, 0) AS NG_COUNT,COALESCE(B.TOTAL_COUNT_EXAMINE, 0) AS TOTAL_COUNT_EXAMINE\r\n"
                    + dateSql + accordSql + accordWhereSql + endString2;
            allSqlHead = "SELECT TO_CHAR(TO_DATE(TEMP_A.STATIS_DATE,'yyyy-MM-dd'),'yyyy-MM-dd') AS STATIS_DATE,\r\n"
                    + "       TEMP_A.TEMP_DATE,'";

        } else if ("week".equals(flag)) {
            if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
                endString += " GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd'),TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
                endString2 += " GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd'),T3.TEST_RESULT,TO_CHAR(T.AUDIT_TIME, 'yyyy-MM-dd') ORDER BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd')) T "
                        + ")  D )B ON B.STATIS_DATE = C.TIME ";
            }

            totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT"
                    + weekSql + totalSql + totalWhereSql + endString;
            accordSql = "SELECT\r\n" +
                    "	C.TIME AS STATIS_DATE,\r\n" +
                    "	C.TEMP_DATE,\r\n" +
                    "	COALESCE( B.ACO_COUNT, 0 ) AS NG_COUNT, COALESCE( B.TOTAL_COUNT_EXAMINE, 0 ) AS TOTAL_COUNT_EXAMINE,\r\n"
                    +
                    "	C.YEAR " + weekSql + accordSql + accordWhereSql  + endString2;
            allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,TEMP_A.YEAR,'";
        } else if ("month".equals(flag)) {

            if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
                endString += " GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM') ORDER BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
                endString2 += " GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM'),T3.TEST_RESULT ORDER BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM')) T "
                        + ")  D )B ON B.STATIS_DATE = C.TIME ";
            }
            totalSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT "
                    + monthSql + totalSql + totalWhereSql + endString;
            accordSql = "SELECT C.TIME AS STATIS_DATE,              C.TEMP_DATE,"
                    + "					              COALESCE(B.ACO_COUNT, 0) AS NG_COUNT,COALESCE( B.TOTAL_COUNT_EXAMINE, 0 ) AS TOTAL_COUNT_EXAMINE  "
                    + monthSql + accordSql + accordWhereSql 
                    + endString2;
            allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,'";
        }

        // 获取是否 开关
        String tempSql = "";
        if ("pg".equals(sqlLanguage)) {
            // tempSql = "ROUND( CASE\r\n" + " COALESCE ( TEMP_B.TOTAL_COUNT, 0 ) \r\n"
            // + " WHEN 0 THEN\r\n"
            // + " 0 ELSE COALESCE ( ( TEMP_A.NG_COUNT ) / TEMP_B.TOTAL_COUNT,0 ) \r\n"
            // + " END, 4) * 100 AS BAD_RATE ";
            tempSql = "ROUND(CASE WHEN TEMP_B.TOTAL_COUNT = 0 THEN 0 ELSE TEMP_A.NG_COUNT::numeric/TEMP_B.TOTAL_COUNT::numeric END::numeric, 4)*100 AS BAD_RATE";
        } else {
            tempSql = "ROUND(DECODE(TEMP_B.TOTAL_COUNT,\r\n" + "                    0,\r\n"
                    + "                    0,\r\n" + "                    (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT),\r\n"
                    + "             4) * 100 AS BAD_RATE ";
        }

        if (targetPassRate == null || "".equals(targetPassRate)) {
            targetPassRate = "0";
        }
        String accuracySql = allSqlHead + targetPassRate + "' AS TARGET_RATE,\r\n"
                + "       TEMP_B.TOTAL_COUNT - TEMP_A.NG_COUNT OK_COUNT, \r\n" + "       TEMP_A.NG_COUNT ,\r\n"
                // + " TEMP_B.TOTAL_COUNT - TEMP_A.NG_COUNT OK_COUNT, \r\n" + " TEMP_A.NG_COUNT
                // ,\r\n"
                + "       TEMP_B.TOTAL_COUNT, " + tempSql + " FROM ( " + accordSql + ")TEMP_A LEFT JOIN (" + totalSql
                + ")TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE ORDER BY TEMP_A.STATIS_DATE";
        List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(accuracySql);
        ServiceFacade.getDaoSupport().convertMapKey(dataList, MapKeyCaseType.UPPER);
        if ("week".equals(flag)) {
            if (dataList != null && dataList.size() > 0) {
                Map<String, Object> result = new HashMap<String, Object>();

                /*
                 * for (int i = 0; i < dataList.size(); i++) { Map map = dataList.get(i); Date
                 * date = null; date = sdf.parse(map.get("TEMP_DATE").toString());
                 * cd.setTime(date); int week = cd.get(Calendar.WEEK_OF_YEAR); map.put("WEEK",
                 * week); }
                 */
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
                        long dateStatis = DateUtil.parse(dataList.get(j).get("STATIS_DATE").toString(), "yyyy-MM-dd")
                                .getTime();
                        long dateFirst = DateUtil.parse(wrapMap.get(0), "yyyy-MM-dd").getTime();
                        long dateLast = DateUtil.parse(wrapMap.get(wrapMap.size() - 1), "yyyy-MM-dd").getTime();

                        if (dateStatis >= dateFirst && dateStatis <= dateLast) {
                            Map map = dataList.get(j);
                            map.put("WEEK", week);
                        }

                    }
                }

                Map<String, List<Map>> glist = dataList.stream()
                        .collect(Collectors.groupingBy(e -> e.get("WEEK").toString()));
                dataList.clear();
                glist.forEach((k, slist) -> {
                    Map<String, Object> nmap = new HashMap<String, Object>();
                    DoubleSummaryStatistics sumcc = slist.stream().collect(
                            Collectors.summarizingDouble(e -> Double.parseDouble(e.get("TOTAL_COUNT").toString())));
                    DoubleSummaryStatistics sumaa = slist.stream().collect(
                            Collectors.summarizingDouble(e -> Double.parseDouble(e.get("OK_COUNT").toString())));
                    DoubleSummaryStatistics sumbb = slist.stream().collect(
                            Collectors.summarizingDouble(e -> Double.parseDouble(e.get("NG_COUNT").toString())));
                    nmap.put("STATIS_DATE", slist.get(0).get("WEEK"));// 统计日期
                    nmap.put("TEMP_DATE", slist.get(0).get("TEMP_DATE"));// 临时日期，排序用
                    nmap.put("TARGET_RATE", slist.get(0).get("TARGET_RATE"));// 目标不良率
                    nmap.put("OK_COUNT", sumaa.getSum());// OK样本数
                    nmap.put("NG_COUNT", sumbb.getSum());// NG样本数
                    nmap.put("TOTAL_COUNT", sumcc.getSum());// 总批数

                    // BigDecimal sumaCount = new BigDecimal(sumaa.getSum());
                    // BigDecimal sumcCount = new BigDecimal(sumcc.getSum());
                    // 修改 不应使用“ BigDecimal (double)”，使用 BigDecimal.valueOf(b);
                    BigDecimal sumbCount = BigDecimal.valueOf(sumbb.getSum() * 100);
                    BigDecimal sumcCount = BigDecimal.valueOf(sumcc.getSum());

                    if (sumcc.getSum() * 100 != 0) {
                        Double correctRate = sumbCount.divide(sumcCount, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
                        nmap.put("BAD_RATE", correctRate);// 样本不良率 correctRate * 100
                    } else {
                        nmap.put("BAD_RATE", 0);// 样本不良率
                    }
                    dataList.add(nmap);
                });
            }
        }
        dataList.sort(Comparator.comparing(m -> m.get("TEMP_DATE").toString()));
        return dataList;
    }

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
    
}
