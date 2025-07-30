package moredev.datacenter.warehousedata.dao;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.more.mes.util.db.EnumDbType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;



/**
 * 库存周转率
 * @author zwn
 *
 */
public class StockTurnoverDao {
	//日期格式化
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private static Logger logging = LoggerFactory.getLogger(StockTurnoverDao.class);
	
	/**
     * @throws ParseException
     * @Description:
     * @Param: queryParamList查询参数实体
     * @Param: flag 查询类型
     * @Param flag 年月日标记
     * @Param targetRatio 目标周转率
     * @Param dataAuth 组织机构
     * @Return: List
     * @Author: zf
     * @ChangeLog: 2020-4-13 zf 创建方法
     * @ChangeLog: 2021-4-26 xk sql语句通用
     */
    public static List getStatisDatasNew( String itemCode,String[] whCode,String[] timeArr ,
    		String dataAuth, String dataAuthParam,String flag, String targetRatio) throws ParseException{
        Map mapBegin = new HashMap();
        Calendar cd = null;
//        List<String> list = null;       

        // 日期前置
        String dateSql = "";
        // 月份前置
        String monthSql = "";
        // 周前置
        String weekSql = "";

        String querySql = "'" + targetRatio + "' AS targetRatio\r\n" + " FROM T_WMS_STOCK_STATIS T WHERE 1=1\r\n";
        String headSql = "";

        headSql = "COALESCE ( B.END_STOCK, 0 ) AS END_STOCK,\r\n" + "	COALESCE ( B.OUT_QTY, 0 ) AS OUT_QTY,\r\n"
                + "	COALESCE ( ( B.BEGIN_STOCK + B.END_STOCK ) / 2, 0 ) AS AVG_STOCK,\r\n" + "CASE\r\n"
                + "		WHEN COALESCE((B.BEGIN_STOCK + B.END_STOCK) / 2, 0) = 0 THEN 0\r\n"
                + "		ELSE ROUND( COALESCE ( B.OUT_QTY / (( B.BEGIN_STOCK + B.END_STOCK ) / 2), 0 ), 4 ) * 100 \r\n"
                + "	END AS TURNOVER_RATIO,\r\n" ;
        if ("day".equals(flag)) {

            headSql = "SELECT C.TIME AS STATIS_DATE, C.TEMP_DATE, coalesce( B.BEGIN_STOCK, 0 ) AS BEGIN_STOCK,\r\n"
                    + headSql+ "CASE\r\n"
                            + "		WHEN (B.BEGIN_STOCK + B.END_STOCK) = 0 OR B.OUT_QTY = 0 THEN\r\n"
                            + "		0 ELSE ROUND(COALESCE(1 / (B.OUT_QTY / ((B.BEGIN_STOCK + B.END_STOCK) / 2)), 0), 2)\r\n" + 
                            " \r\n"
                            + "END AS \"DAY\" ," + 
                            "    D.NAME AS DATA_AUTH_NAME\r\n";

            querySql = "SELECT TO_CHAR(T.STATIS_DATE,'MM-dd') AS STATIS_DATE,SUM(T.INIT_QTY) AS BEGIN_STOCK,SUM(T.ITEM_QTY) AS END_STOCK,SUM(T.OUT_QTY) AS OUT_QTY,MAX(T.DATA_AUTH) AS DATA_AUTH,\r\n"
                    + querySql;
        } else if ("month".equals(flag)) {
            String days;
            if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                days = "EXTRACT ( DAY FROM ( DATE_TRUNC( 'MONTH', now( ) ) + INTERVAL '1 MONTH - 1 day' ) ) :: INT";
            }else {
                days = "EXTRACT ( DAY FROM LAST_DAY ( TRUNC( SYSDATE, 'MONTH' ) ) )";
            }
            headSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.BEGIN_STOCK,0) AS BEGIN_STOCK,\r\n"
                    + headSql+"CASE\r\n"
                            + "		WHEN (B.BEGIN_STOCK + B.END_STOCK) = 0 OR B.OUT_QTY = 0 THEN\r\n"
                            + "		0 ELSE ROUND(COALESCE ( " + days + "  / ( B.OUT_QTY / (( B.BEGIN_STOCK + B.END_STOCK ) / 2 )), 0 ) ,2)\r\n"
                            + "END AS \"DAY\" ," +
                    "    D.NAME AS DATA_AUTH_NAME\r\n";
            querySql = "SELECT TO_CHAR(T.STATIS_DATE,'yyyy-MM') AS STATIS_DATE,SUM(T.INIT_QTY) AS BEGIN_STOCK,SUM(T.ITEM_QTY) AS END_STOCK,SUM(T.OUT_QTY) AS OUT_QTY,MAX(T.DATA_AUTH) AS DATA_AUTH,\r\n"
                    + querySql;
        } else if ("week".equals(flag)) {
            cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
            int weekRaw =InventarStockAlign.getWeekFirstDay(dataAuthParam);
            cd.setFirstDayOfWeek(weekRaw);
            headSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.BEGIN_STOCK,0) AS BEGIN_STOCK,\r\n"
                    + headSql+ "CASE\r\n"
                            + "		WHEN (B.BEGIN_STOCK + B.END_STOCK) = 0 OR B.OUT_QTY = 0 THEN\r\n"
                            + "		0 ELSE ROUND(COALESCE(7 / (B.OUT_QTY / ((B.BEGIN_STOCK + B.END_STOCK) / 2)), 0), 2)\r\n" + 
                            " \r\n"
                            + "END AS \"DAY\" ," +
                    "    D.NAME AS DATA_AUTH_NAME\r\n";
            querySql = "SELECT TO_CHAR(T.STATIS_DATE,'MM-dd') AS STATIS_DATE,TO_CHAR(T.STATIS_DATE,'yyyy-MM-dd') AS TEMP_DATE,SUM(T.INIT_QTY) AS BEGIN_STOCK,SUM(T.ITEM_QTY) AS END_STOCK,SUM(T.OUT_QTY) AS OUT_QTY,MAX(T.DATA_AUTH) AS DATA_AUTH,\r\n"
                    + querySql;
        }

        if (StrKit.isNotBlank(itemCode)) {
            String[] Code = itemCode.split(",");
            for (int i = 0; i < Code.length; i++) {
                if (i == 0) {
                    querySql += " AND T.ITEM_CODE_ID IN ( :ITEM_CODE_ID" + i;

                } else {
                    querySql += " ,:ITEM_CODE_ID" + i;

                }
                mapBegin.put("ITEM_CODE_ID" + i, Code[i]);

            }
            querySql += " )  ";
        }

//        if (StrKit.isNotBlank(whCode)) {
        
        if (whCode != null && whCode.length > 0) {
        	int len = whCode.length;
            for (int i = 0; i < whCode.length; i++) {
                if (i == 0) {
                    querySql += " AND T.WH_CODE IN ( :WH_CODE" + i;
                } else {
                    querySql += " ,:WH_CODE" + i;
                }
                mapBegin.put("WH_CODE" + i, whCode[i]);
            }
            querySql += " )  ";
        }

        querySql += " AND T.DATA_AUTH =:DATA_AUTH ";
        if (StrKit.isNotBlank(dataAuthParam)) {
            mapBegin.put("DATA_AUTH", dataAuthParam);
        } else {
            mapBegin.put("DATA_AUTH", dataAuth);
        }
        if (timeArr != null && timeArr.length > 0) {
        	if(ServiceFacade.getDaoSupport().getDbType().getName().equals("oracle")||ServiceFacade.getDaoSupport().getDbType().getName().equals("dm")){
                dateSql = " FROM (select to_char(to_date('" + timeArr[0]
                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
                        + timeArr[0]
                        + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
                        + "trunc(to_date('" + timeArr[1] + "', 'yyyy/mm/dd') - to_date('" + timeArr[0]
                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

                weekSql = " FROM (select to_char(to_date('" + timeArr[0]
                        + "', 'yyyy-MM-dd') + rownum - 1,'mm-dd') as TIME,             \r\n" + " to_char(to_date('"
                        + timeArr[0] + "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE," + "to_char(to_date('"
                        + timeArr[0] + "', 'yyyy-MM-dd') + rownum - 1,'yyyy') as YEAR  from dual connect by rownum <=  "
                        + " trunc(to_date('" + timeArr[1] + "', 'yyyy/mm/dd') - to_date('" + timeArr[0]
                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

                monthSql = " FROM (select to_char(add_months(to_date('" + timeArr[0]
                        + "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TIME,             \r\n"
                        + "to_char(add_months(to_date('" + timeArr[0]
                        + "', 'yyyy-MM-dd') , rownum - 1),'yyyy-MM') as TEMP_DATE from dual connect by rownum <=  "
                        + "MONTHS_BETWEEN(to_date('" + timeArr[1] + "', 'yyyy/mm/dd'),to_date('" + timeArr[0]
                        + "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

        	}else {
        		dateSql = " FROM (select distinct to_char( date(t) , 'mm-dd') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM-dd') as TEMP_DATE from  "
						+ "generate_series(to_date('" + timeArr[0] + "', 'yyyy/mm/dd') , to_date('" + timeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				weekSql = " FROM (select distinct to_char(date(t),'mm-dd') as TIME,"
						+ " to_char(date(t),'yyyy') as YEAR,"
						+ " to_char(date(t),'yyyy-MM-dd') as TEMP_DATE from "
						+ " generate_series(to_date('" + timeArr[0] + "', 'yyyy/mm/dd') ,to_date('" + timeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				monthSql = " FROM (select distinct to_char( date(t) , 'yyyy-MM') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM') as TEMP_DATE from  "
						+ "generate_series(to_date('" + timeArr[0] + "', 'yyyy/mm/dd') , to_date('" + timeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";
        	}
            querySql += " AND TO_DATE(TO_CHAR(T.STATIS_DATE,'yyyy-MM-dd'),'yyyy-MM-dd')>=to_date(:BEGIN_DATE,'yyyy-MM-dd')";
            mapBegin.put("BEGIN_DATE", timeArr[0]);
            querySql += " AND TO_DATE(TO_CHAR(T.STATIS_DATE,'yyyy-MM-dd'),'yyyy-MM-dd')<=to_date(:END_DATE,'yyyy-MM-dd')";
            mapBegin.put("END_DATE", timeArr[1]);

        }
        String totalSql = "";
        if ("day".equals(flag)) {
            querySql += " GROUP BY TO_CHAR(T.STATIS_DATE,'MM-dd') ORDER BY TO_CHAR(T.STATIS_DATE,'MM-dd')";
            totalSql = headSql + dateSql + querySql + ")B ON C.TIME = B.STATIS_DATE  LEFT JOIN  sy_dept D  ON B.DATA_AUTH = D.id";
        } else if ("month".equals(flag)) {
            querySql += " GROUP BY TO_CHAR(T.STATIS_DATE,'yyyy-MM') ORDER BY TO_CHAR(T.STATIS_DATE,'yyyy-MM')";
            totalSql = headSql + monthSql + querySql + ")B ON C.TIME = B.STATIS_DATE  LEFT JOIN  sy_dept D  ON B.DATA_AUTH = D.id";
        } else if ("week".equals(flag)) {
            querySql += " GROUP BY TO_CHAR(T.STATIS_DATE,'MM-dd'),TO_CHAR(T.STATIS_DATE,'yyyy-MM-dd') ORDER BY TO_CHAR(T.STATIS_DATE,'MM-dd'),TO_CHAR(T.STATIS_DATE,'yyyy-MM-dd') ";
            totalSql = headSql + weekSql + querySql + ")B ON C.TIME = B.STATIS_DATE  LEFT JOIN  sy_dept D  ON B.DATA_AUTH = D.id";
        }
        List<Map> dataList = ServiceFacade.getDaoSupport().queryForMapList(totalSql,mapBegin);
        
	        //将对应的map的key的下划线转换成驼峰，
	        List<Map<String,Object>> list = new ArrayList<>();
	        for (Map map : dataList) {
	        	Map<String,Object> changeMap=  new HashMap<>();
				for(Object name:map.keySet()) {
					changeMap.put(StrKit.toCamelCase(name.toString()), map.get(name));
				}
				list.add(changeMap);
			}
	        //根据map中key为tempDate的值排序
            list.sort((m1,m2)->{
            		return  StrKit.toString(m1.get("tempDate")).compareTo(StrKit.toString(m2.get("tempDate")));
            });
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
                list.clear();
                glist.forEach((k, slist) -> {
                    Map<String, Object> nmap = new HashMap<String, Object>();
                    DoubleSummaryStatistics sumbe = slist.stream().collect(
                            Collectors.summarizingDouble(e -> Double.valueOf(e.get("BEGIN_STOCK").toString())));
                    DoubleSummaryStatistics sumend = slist.stream()
                            .collect(Collectors.summarizingDouble(e -> Double.valueOf(e.get("END_STOCK").toString())));
                    DoubleSummaryStatistics sumcc = slist.stream()
                            .collect(Collectors.summarizingDouble(e -> Double.valueOf(e.get("AVG_STOCK").toString())));
                    DoubleSummaryStatistics sumaa = slist.stream()
                            .collect(Collectors.summarizingDouble(e -> Double.valueOf(e.get("OUT_QTY").toString())));
                    nmap.put("statisDate", slist.get(0).get("WEEK"));
                    nmap.put("tempDate", slist.get(0).get("YEAR"));
                    nmap.put("beginStock", sumbe.getSum());
                    nmap.put("endStock", sumend.getSum());
                    nmap.put("outQty", sumaa.getSum());// 出库数量求和
                    nmap.put("avgStock", sumcc.getSum());// 平均数量求和
                    BigDecimal sumaCount = BigDecimal.valueOf(sumaa.getSum());// 出库
                    BigDecimal sumcCount = BigDecimal.valueOf(sumcc.getSum());// 平均
                    nmap.put("targetRatio", slist.get(0).get("TARGET_RATIO"));
                    nmap.put("dataAuthName", slist.get(0).get("DATA_AUTH_NAME"));
                    Double turnoverRate = 0.0;
                    if (sumcc.getSum() * 100 != 0) {
                        turnoverRate = sumaCount.divide(sumcCount, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
                        nmap.put("turnoverRatio", turnoverRate * 100);// 计算周转率
                    } else {
                        nmap.put("turnoverRatio", 0);// 计算周转率
                    }
                    BigDecimal dayCount = new BigDecimal(slist.size());// 出库
                    Double day = 0.0;
                    if (slist.size() != 0 && turnoverRate != 0) {
                        day = dayCount.divide(BigDecimal.valueOf(turnoverRate), 2, BigDecimal.ROUND_HALF_UP).doubleValue();
                        nmap.put("DAY", day);// 周转天数
                    } else {
                        nmap.put("DAY", 0);// 周转天数
                    }
                    list.add(nmap);
                    list.sort((m1,m2)->{
                		return  StrKit.toString(m1.get("tempDate")).compareTo(StrKit.toString(m2.get("tempDate")));
                });

                    
                });
            }
        }
        return list;
    }

	public List queryTargetValue(String targetCode) {
		String sql = "SELECT TARGET_VALUE FROM T_CO_TARGET_SETTING WHERE TARGET_CODE = '"+targetCode+"'";
		 List<Map<String, Object>> targetValue = ServiceFacade.getDaoSupport().queryForMapList(sql);
		return targetValue;
	}
}
