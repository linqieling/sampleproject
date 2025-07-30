package moredev.datacenter.warehousedata.dao;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * 盘点库存
**/
public class InventarStockAlign {
	
	
	
	//日期格式化
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

	
	/**
	 * 
	 * @param flag   日期类型
	 * @param itemCode
	 * @param whCode
	 * @param inEmp
	 * @param cTimeArr
	 * @param iTimeArr
	 * @param aTimeArr
	 * @param dataAuthParam
	 * @param userId
	 * @param targetAccuracy    目标准确率
	 * @return
	 */
	public List<Map> getInventoryStatisDatas(String flag, String[] itemCode,String[] whCode,String[] 
			inEmp ,String[] cTimeArr, String[] iTimeArr,String[] aTimeArr,String dataAuthParam,String userId,String targetAccuracy){
		
		
				        
	        Map dataMap = new HashMap();
	        Calendar cd = null;       

	        // 日期前置
	        String dateSql = "";
	        // 月份前置
	        String monthSql = "";
	        // 周前置
	        String weekSql = "";

	        // 总盘点SN数量
	        String totalSql = "SELECT COUNT(T.ITEM_SN) AS TOTAL_COUNT, ";

	        // 账实一致SN数量
	        String accordSql = "SELECT  COUNT(T.ITEM_SN) AS ACO_COUNT, ";

	        String allSqlHead = "";

	        if ("day".equals(flag)) {
	            if (StrKit.isNotBlank(iTimeArr)) {
	                totalSql += "TO_CHAR(T2.INV_DATE,'MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
	                accordSql += " TO_CHAR(T2.INV_DATE,'MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            } else if (StrKit.isNotBlank(cTimeArr)) {
	                totalSql += "TO_CHAR(T2.CREATE_TIME,'MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
	                accordSql += " TO_CHAR(T2.CREATE_TIME,'MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            } else if (StrKit.isNotBlank(aTimeArr)) {
	                totalSql += "TO_CHAR(T2.AUDIT_TIME,'MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
	                accordSql += " TO_CHAR(T2.AUDIT_TIME,'MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            }

	        } else if ("week".equals(flag)) {
	            // 查询工厂日历确定周首日
	            cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
	            int weekRaw = getWeekFirstDay(dataAuthParam);
	            cd.setFirstDayOfWeek(weekRaw);
	            if (iTimeArr != null && iTimeArr.length > 0) {
	                totalSql += "TO_CHAR(T2.INV_DATE,'MM-dd') as STATIS_DATE,TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	                accordSql += " TO_CHAR(T2.INV_DATE,'MM-dd') as STATIS_DATE,TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            } else if (cTimeArr != null && cTimeArr.length > 0) {
	                totalSql += "TO_CHAR(T2.CREATE_TIME,'MM-dd') as STATIS_DATE,TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	                accordSql += " TO_CHAR(T2.CREATE_TIME,'MM-dd') as STATIS_DATE,TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            } else if (aTimeArr != null && aTimeArr.length > 0) {
	                totalSql += "TO_CHAR(T2.AUDIT_TIME,'MM-dd') as STATIS_DATE,TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	                accordSql += " TO_CHAR(T2.AUDIT_TIME,'MM-dd') as STATIS_DATE,TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            }
	        } else if ("month".equals(flag)) {
	            if (StrKit.isNotBlank(iTimeArr)) {
	                totalSql += "TO_CHAR(T2.INV_DATE,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	                accordSql += "TO_CHAR(T2.INV_DATE,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            } else if (StrKit.isNotBlank(cTimeArr)) {
	                totalSql += "TO_CHAR(T2.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
	                accordSql += " TO_CHAR(T2.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            } else if (StrKit.isNotBlank(aTimeArr)) {
	                totalSql += "TO_CHAR(T2.AUDIT_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
	                accordSql += " TO_CHAR(T2.AUDIT_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
	            }
	        }

	        totalSql += "LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID AND T1.DATA_AUTH = T.DATA_AUTH\r\n"
	                + "LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_NO = T2.DOC_NO AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
	                + "WHERE 1=1 AND T2.CLOSE_TIME IS NOT NULL  ";

	        accordSql += "LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID AND T1.DATA_AUTH = T.DATA_AUTH\r\n"
	                + "LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_NO = T2.DOC_NO AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
	                + "WHERE T.INV_RESULT='5' AND T2.CLOSE_TIME IS NOT NULL ";

	        String endString = "";

	        if (StrKit.isNotBlank(itemCode) && itemCode.length > 0 && StrKit.isNotBlank(itemCode[0])) {
	            for (int i = 0; i < itemCode.length; i++) {
	                if (i == 0) {
	                    totalSql += " AND T.ITEM_CODE IN ( :ITEM_CODE" + i;
	                    accordSql += " AND T.ITEM_CODE IN ( :ITEM_CODE_ACO" + i;
	                } else {
	                    totalSql += " ,:ITEM_CODE" + i;
	                    accordSql += " ,:ITEM_CODE_ACO" + i;
	                }
	                dataMap.put("ITEM_CODE" + i, itemCode[i]);
	                dataMap.put("ITEM_CODE_ACO" + i, itemCode[i]);
	            }
	            totalSql += " )  ";
	            accordSql += " )";
	        }

	        if (whCode != null && whCode.length > 0) {
	            for (int i = 0; i < whCode.length; i++) {
	                if (i == 0) {
	                    totalSql += " AND T.WH_CODE IN ( :WH_CODE" + i;
	                    accordSql += " AND T.WH_CODE IN ( :WH_CODE_ACO" + i;
	                } else {
	                    totalSql += " ,:WH_CODE" + i;
	                    accordSql += " ,:WH_CODE_ACO" + i;
	                }
	                dataMap.put("WH_CODE" + i, whCode[i]);
	                dataMap.put("WH_CODE_ACO" + i, whCode[i]);
	            }
	            totalSql += " )  ";
	            accordSql += " )  ";
	        }

	        if (inEmp != null && inEmp.length > 0) {
	            for (int i = 0; i < inEmp.length; i++) {
	                if (i == 0) {
	                    totalSql += " AND T.WH_CODE IN ( :INV_EMP" + i;
	                    accordSql += " AND T.WH_CODE IN ( :INV_EMP_ACO" + i;
	                } else {
	                    totalSql += " ,:INV_EMP" + i;
	                    accordSql += " ,:INV_EMP_ACO" + i;
	                }
	                dataMap.put("INV_EMP" + i, inEmp[i]);
	                dataMap.put("INV_EMP_ACO" + i, inEmp[i]);
	            }
	            totalSql += " )  ";
	            accordSql += " )  ";
	        }

	        if (StrKit.isNotBlank(dataAuthParam)) {
	            totalSql += " AND T.DATA_AUTH =:DATA_AUTH_T ";
	            accordSql += " AND T.DATA_AUTH =:DATA_AUTH_A ";
	            dataMap.put("DATA_AUTH_T", dataAuthParam);
	            dataMap.put("DATA_AUTH_A", dataAuthParam);
	        } else {
	            totalSql += " AND t.DATA_AUTH in( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_T )  ";
	            accordSql += " AND t.DATA_AUTH in( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_A )  ";
	            dataMap.put("USER_ID_T", userId);
	            dataMap.put("USER_ID_A", userId);
	        }

	        if (cTimeArr != null && cTimeArr.length > 0) {
          
	                dateSql = " FROM (select to_char(to_date('" + cTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
	                        + cTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
	                        + "trunc(to_date('" + cTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + cTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

	                weekSql = " FROM (select to_char(to_date('" + cTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
	                        + cTimeArr[0] + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
	                        + cTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
	                        + " trunc(to_date('" + cTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + cTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

	                monthSql = " FROM (select to_char(add_months(to_date('" + cTimeArr[0]
	                        + "', 'yyyy-MM-dd') , rownum - 1),'MM') as TIME,             \r\n" + "to_char(add_months(to_date('"
	                        + cTimeArr[0]
	                        + "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
	                        + "MONTHS_BETWEEN(to_date('" + cTimeArr[1] + "', 'yyyy/mm/dd'),to_date('" + cTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

	            totalSql += " AND T2.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd')+1 ";
	            dataMap.put("BEGIN_DATE", cTimeArr[0]);
	            dataMap.put("END_DATE", cTimeArr[1]);

	            accordSql += " AND T2.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd')+1 ";
	            dataMap.put("BEGIN_DATE_ACO", cTimeArr[0]);
	            dataMap.put("END_DATE_ACO", cTimeArr[1]);
	        }

	        if (iTimeArr != null && iTimeArr.length > 0) {
//	           
	                dateSql = " FROM (select to_char(to_date('" + iTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
	                        + iTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
	                        + "trunc(to_date('" + iTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + iTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

	                weekSql = " FROM (select to_char(to_date('" + iTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
	                        + iTimeArr[0] + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
	                        + iTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
	                        + " trunc(to_date('" + iTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + iTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

	                monthSql = " FROM (select to_char(add_months(to_date('" + iTimeArr[0]
	                        + "', 'yyyy-MM-dd') , rownum - 1),'MM') as TIME,             \r\n" + "to_char(add_months(to_date('"
	                        + iTimeArr[0]
	                        + "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
	                        + "MONTHS_BETWEEN(TRUNC(to_date('" + iTimeArr[1] + "', 'yyyy/mm/dd'),'MONTH'),TRUNC(to_date('"
	                        + iTimeArr[0] + "', 'yyyy/mm/dd'),'MONTH')) + 1)C LEFT JOIN (";

	            totalSql += " AND T2.INV_DATE BETWEEN TO_DATE(:BEGIN_INV_DATE,'yyyy-MM-dd') AND TO_DATE(:END_INV_DATE,'yyyy-MM-dd')+1 ";
	            dataMap.put("BEGIN_INV_DATE", iTimeArr[0]);
	            dataMap.put("END_INV_DATE", iTimeArr[1]);

	            accordSql += " AND T2.INV_DATE BETWEEN TO_DATE(:BEGIN_INV_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_INV_DATE_ACO,'yyyy-MM-dd')+1 ";
	            dataMap.put("BEGIN_INV_DATE_ACO", iTimeArr[0]);
	            dataMap.put("END_INV_DATE_ACO", iTimeArr[1]);
	        }

	        if (aTimeArr != null && aTimeArr.length > 0) {
        
	                dateSql = " FROM (select to_char(to_date('" + aTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
	                        + aTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
	                        + "trunc(to_date('" + aTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + aTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

	                weekSql = " FROM (select to_char(to_date('" + aTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
	                        + aTimeArr[0] + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR," + " to_char(to_date('"
	                        + aTimeArr[0]
	                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
	                        + "trunc(to_date('" + aTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + aTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

	                monthSql = " FROM (select to_char(add_months(to_date('" + aTimeArr[0]
	                        + "', 'yyyy-MM-dd') , rownum - 1),'MM') as TIME,             \r\n" + "to_char(add_months(to_date('"
	                        + aTimeArr[0]
	                        + "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
	                        + "MONTHS_BETWEEN(to_date('" + aTimeArr[1] + "', 'yyyy/mm/dd'),to_date('" + aTimeArr[0]
	                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";
	            

	            totalSql += " AND T2.AUDIT_TIME BETWEEN TO_DATE(:BEGIN_AUDIT_DATE,'yyyy-MM-dd') AND TO_DATE(:END_AUDIT_DATE,'yyyy-MM-dd')+1 ";
	            dataMap.put("BEGIN_AUDIT_DATE", aTimeArr[0]);
	            dataMap.put("END_AUDIT_DATE", aTimeArr[1]);

	            accordSql += " AND T2.AUDIT_TIME BETWEEN TO_DATE(:BEGIN_AUDIT_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_AUDIT_DATE_ACO,'yyyy-MM-dd')+1 ";
	            dataMap.put("BEGIN_AUDIT_DATE_ACO", aTimeArr[0]);
	            dataMap.put("END_AUDIT_DATE_ACO", aTimeArr[1]);
	        }

	        if ("day".equals(flag)) {
	            if (StrKit.isNotBlank(iTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.INV_DATE,'MM-dd') ORDER BY TO_CHAR(T2.INV_DATE,'MM-dd'))B ON B.STATIS_DATE = C.TIME ";
	            } else if (StrKit.isNotBlank(cTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.CREATE_TIME,'MM-dd') ORDER BY TO_CHAR(T2.CREATE_TIME,'MM-dd'))B ON B.STATIS_DATE = C.TIME ";
	            } else if (StrKit.isNotBlank(aTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.AUDIT_TIME,'MM-dd') ORDER BY TO_CHAR(T2.AUDIT_TIME,'MM-dd'))B ON B.STATIS_DATE = C.TIME ";
	            }

	            totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT" + dateSql
	                    + totalSql + endString;
	            accordSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.ACO_COUNT,0) AS ACO_COUNT" + dateSql + accordSql
	                    + endString;
	            allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,'";

	        } else if ("week".equals(flag)) {
	            if (StrKit.isNotBlank(iTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.INV_DATE,'MM-dd'),TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.INV_DATE,'MM-dd'))B ON B.STATIS_DATE = C.TIME ";
	            } else if (StrKit.isNotBlank(cTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.CREATE_TIME,'MM-dd'),TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.CREATE_TIME,'MM-dd'))B ON B.STATIS_DATE = C.TIME ";
	            } else if (StrKit.isNotBlank(aTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.AUDIT_TIME,'MM-dd'),TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.AUDIT_TIME,'MM-dd'))B ON B.STATIS_DATE = C.TIME ";
	            }

	            totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT" + weekSql
	                    + totalSql + endString;
	            accordSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.ACO_COUNT,0) AS ACO_COUNT" + weekSql
	                    + accordSql + endString;
	            allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,TEMP_A.YEAR,'";
	        } else if ("month".equals(flag)) {

	            if (StrKit.isNotBlank(iTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.INV_DATE,'yyyy-MM') ORDER BY TO_CHAR(T2.INV_DATE,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
	            } else if (StrKit.isNotBlank(cTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM') ORDER BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
	            } else if (StrKit.isNotBlank(aTimeArr)) {
	                endString += " GROUP BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM') ORDER BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
	            }
	            totalSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT" + monthSql
	                    + totalSql + endString;
	            accordSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.ACO_COUNT,0) AS ACO_COUNT" + monthSql
	                    + accordSql + endString;
	            allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,'";
	        }
	        String accuracySql;
	        // 计算盘点准确率	      
	            accuracySql = allSqlHead + targetAccuracy
	                    + "' AS TARGET_RATE,TEMP_A.ACO_COUNT,TEMP_B.TOTAL_COUNT,ROUND(DECODE(TEMP_B.TOTAL_COUNT,0,0,TEMP_A.ACO_COUNT/TEMP_B.TOTAL_COUNT),4)*100 AS ACCURACY_RATE  FROM ("
	                    + accordSql + ")TEMP_A LEFT JOIN (" + totalSql + ")TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE";

//	        List<Map> dataList = modelService.listSql(accuracySql, null, dataMap, null, null);
	            List<Map> dataList = ServiceFacade.getDaoSupport().queryForMapList(accuracySql,dataMap);
	        if ("week".equals(flag)) {
	            if (dataList != null && dataList.size() > 0) {
	                Map<String, Object> result = new HashMap<String, Object>();
	                for (int i = 0; i < dataList.size(); i++) {
	                    Map map = dataList.get(i);
	                    Date date = null;
	                    try{	                   
	                    	date = sdf.parse(map.get("TEMP_DATE").toString());
	                    }catch (Exception e2) {
	                    e2.printStackTrace();
	                    }
	                    cd.setTime(date);
	                    int week = cd.get(Calendar.WEEK_OF_YEAR);
	                    map.put("WEEK", week);
	                }
	                Map<String, List<Map>> glist = dataList.stream()
	                        .collect(Collectors.groupingBy(e -> e.get("WEEK").toString()));
	                dataList.clear();
	                glist.forEach((k, slist) -> {
	                    Map<String, Object> nmap = new HashMap<String, Object>();
	                    IntSummaryStatistics sumcc = slist.stream()
	                            .collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("TOTAL_COUNT").toString())));
	                    IntSummaryStatistics sumaa = slist.stream()
	                            .collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("ACO_COUNT").toString())));
	                    nmap.put("statisDate", slist.get(0).get("WEEK"));// 统计日期
	                    nmap.put("tempDate", slist.get(0).get("YEAR"));// 临时日期，排序用
	                    nmap.put("targetRate", slist.get(0).get("TARGET_RATE"));// 目标准确率
	                    nmap.put("totalCount", sumcc.getSum());// 总SN数量
	                    nmap.put("acoCount", sumaa.getSum());// 无差异SN数量
	                    BigDecimal sumaCount = new BigDecimal(sumaa.getSum());
	                    BigDecimal sumcCount = new BigDecimal(sumcc.getSum());

	                    if (sumcc.getSum() * 100 != 0) {
	                        Double correctRate = sumaCount.divide(sumcCount, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
	                        nmap.put("accuracyRate", correctRate * 100);// 盘点准确率
	                    } else {
	                        nmap.put("accuracyRate", 0);// 盘点准确率
	                    }
	                    dataList.add(nmap);
	                });
	            }
	        }
	        return dataList;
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
        List<Map<String,Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,   dataAuth );
        if (list != null && list.size() > 0) {
            String weekDay = (String) list.get(0).get("WEEK_BEGIN");
            if(weekDay==null) {
                weekDay="";
            }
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
