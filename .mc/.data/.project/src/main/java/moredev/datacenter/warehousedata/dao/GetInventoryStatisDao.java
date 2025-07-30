package moredev.datacenter.warehousedata.dao;

import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import cn.hutool.core.convert.Convert;
import sun.util.logging.resources.logging;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Title 获取盘点准确率报表数据
 * @Description 获取盘点准确率报表数据
 * @ClassName TopOfDullInfoService
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-12 zwn 创建类
 */
public class GetInventoryStatisDao {

	// 日期格式化
	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private static Logger logging = LoggerFactory.getLogger(GetInventoryStatisDao.class);

	/**
	 * 
	 * @param flag           日期类型
	 * @param itemId
	 * @param whId
	 * @param whKeeperId
	 * @param cTimeArr
	 * @param iTimeArr
	 * @param aTimeArr
	 * @param dataAuthParam
	 * @param userId
	 * @param targetAccuracy 目标准确率
	 * @return
	 */
	public List<Map<String, Object>> getInventoryStatisDatas(String flag, String[] itemId, String[] whId, String[] districtId,
			String[] whKeeperId, String[] cTimeArr, String[] iTimeArr, String[] aTimeArr, String dataAuthParam,
			String dataAuth, String targetAccuracy,String targetRatio) {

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
		
		String dbType = ServiceFacade.getDaoSupport().getDbType().getName();

		if ("day".equals(flag)) {
			if (StrKit.isNotBlank(aTimeArr[0])) {
				totalSql += "TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
				accordSql += " TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			} else if (StrKit.isNotBlank(cTimeArr[0])) {
				totalSql += "TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
				accordSql += " TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			} else if (StrKit.isNotBlank(iTimeArr[0])) {
				totalSql += "TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
				accordSql += " TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			}

		} else if ("week".equals(flag)) {
			// 查询工厂日历确定周首日
			cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
			int weekRaw = getWeekFirstDay(dataAuthParam);
			cd.setFirstDayOfWeek(weekRaw);
			if (StrKit.isNotBlank(aTimeArr[0])) {
				totalSql += "TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
				accordSql += " TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			} else if (StrKit.isNotBlank(cTimeArr[0])) {
				totalSql += "TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
				accordSql += " TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			} else if (StrKit.isNotBlank(iTimeArr[0])) {
				totalSql += "TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
				accordSql += " TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') as TEMP_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			} 
		} else if ("month".equals(flag)) {
			if (StrKit.isNotBlank(aTimeArr[0])) {
				totalSql += "TO_CHAR(T2.AUDIT_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
				accordSql += " TO_CHAR(T2.AUDIT_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			} else if (StrKit.isNotBlank(cTimeArr[0])) {
				totalSql += "TO_CHAR(T2.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T  ";
				accordSql += " TO_CHAR(T2.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			} else if (StrKit.isNotBlank(iTimeArr[0])) {
				totalSql += "TO_CHAR(T2.INV_DATE,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
				accordSql += "TO_CHAR(T2.INV_DATE,'yyyy-MM') AS STATIS_DATE FROM T_WMS_INVENTORY_DETAIL T ";
			}
		}

		// 2024.04.12，crx，bug：37731，库存分析时去除待盘点状态的数据（AND T.INV_STATUS != '1'）
		totalSql += "LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID AND T1.DATA_AUTH = T.DATA_AUTH\r\n"
				+ "LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_ID = T2.ID AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
				+ "WHERE 1=1 AND T2.INV_DOC_STATUS = '8' AND T.INV_STATUS != '1' ";

		accordSql += "LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID AND T1.DATA_AUTH = T.DATA_AUTH\r\n"
				+ "LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_ID = T2.ID AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
				//zy 2023.09.01 修改账实一致的总数sql 
				+ "WHERE T.PROFIT_QTY = 0   AND T2.INV_DOC_STATUS = '8' AND T.INV_STATUS != '1' ";
//				+ "WHERE T2.INV_DOC_STATUS ='9'OR T2.INV_DOC_STATUS ='8' AND T2.CLOSE_TIME IS NOT NULL ";

		String endString = "";
		if (itemId != null && itemId.length > 0 && StrKit.isNotBlank(itemId[0])) {
			for (int i = 0; i < itemId.length; i++) {
				if (i == 0) {
					totalSql += " AND T.ITEM_CODE_ID IN ( :ITEM_CODE_ID" + i;
					accordSql += " AND T.ITEM_CODE_ID IN ( :ITEM_CODE_ID" + i;
				} else {
					totalSql += " ,:ITEM_CODE_ID" + i;
					accordSql += " ,:ITEM_CODE_ID" + i;
				}
				dataMap.put("ITEM_CODE_ID" + i, itemId[i]);
				// dataMap.put("ITEM_ID" + i, itemId[i]);
			}
			totalSql += " )  ";
			accordSql += " )";
		}

		if (StrKit.isNotBlank(whId) && whId.length > 0 && StrKit.isNotBlank(whId[0])) {
			for (int i = 0; i < whId.length; i++) {
				if (i == 0) {
					totalSql += " AND T.WH_ID IN ( :WH_ID" + i;
					accordSql += " AND T.WH_ID IN ( :WH_ID" + i;
				} else {
					totalSql += " ,:WH_ID" + i;
					accordSql += " ,:WH_ID" + i;
				}
				dataMap.put("WH_ID" + i, whId[i]);
				// dataMap.put("WH_ID" + i, whId[i]);
			}
			totalSql += " )  ";
			accordSql += " )  ";
		}
		
		if (StrKit.isNotBlank(districtId) && districtId.length > 0 && StrKit.isNotBlank(districtId[0])) {
			for (int i = 0; i < districtId.length; i++) {
				if (i == 0) {
					totalSql += " AND T.DISTRICT_ID IN ( :DISTRICT_ID" + i;
					accordSql += " AND T.DISTRICT_ID IN ( :DISTRICT_ID" + i;
				} else {
					totalSql += " ,:DISTRICT_ID" + i;
					accordSql += " ,:DISTRICT_ID" + i;
				}
				dataMap.put("DISTRICT_ID" + i, districtId[i]);
				// dataMap.put("WH_ID" + i, whId[i]);
			}
			totalSql += " )  ";
			accordSql += " )  ";
		}

		// if (whKeeperId != null && whKeeperId.length > 0) {
		// 	for (int i = 0; i < whKeeperId.length; i++) {
		// 		if (i == 0) {
		// 			totalSql += " AND T.WH_CODE IN ( :INV_EMP" + i;
		// 			accordSql += " AND T.WH_CODE IN ( :INV_EMP_ACO" + i;
		// 		} else {
		// 			totalSql += " ,:INV_EMP" + i;
		// 			accordSql += " ,:INV_EMP_ACO" + i;
		// 		}
		// 		dataMap.put("INV_EMP" + i, whKeeperId[i]);
		// 		dataMap.put("INV_EMP_ACO" + i, whKeeperId[i]);
		// 	}
		// 	totalSql += " )  ";
		// 	accordSql += " )  ";
		// }

		if (StrKit.isNotBlank(dataAuthParam)) {
			totalSql += " AND T.DATA_AUTH =:DATA_AUTH_T ";
			accordSql += " AND T.DATA_AUTH =:DATA_AUTH_A ";
			dataMap.put("DATA_AUTH_T", dataAuthParam);
			dataMap.put("DATA_AUTH_A", dataAuthParam);
		} else {
			totalSql += " AND t.DATA_AUTH in( SELECT DATA_AUTH FROM SY_DEPT WHERE DATA_AUTH=:DATA_AUTH_T )  ";
			accordSql += " AND t.DATA_AUTH in( SELECT DATA_AUTH FROM SY_DEPT WHERE DATA_AUTH=:DATA_AUTH_A )  ";
			dataMap.put("DATA_AUTH_T", dataAuth);
			dataMap.put("DATA_AUTH_A", dataAuth);
		}

		//2023-09-28 mkc 解决1.日查询数据重复问题 2.pg库月份重复问题
		if (StrKit.isNotBlank(cTimeArr[0])) {
			if(dbType.equals("oracle") || dbType.equals("dm")){
				dateSql = " FROM (select to_char(to_date('" + cTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ cTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ "trunc(to_date('" + cTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + cTimeArr[0]
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				weekSql = " FROM (select to_char(to_date('" + cTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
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
			}else {
				dateSql = " FROM (select distinct to_char( date(t) , 'yyyy-MM-dd') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM-dd') as TEMP_DATE from  "
						+ "generate_series(to_date('" + cTimeArr[0] + "', 'yyyy/mm/dd') , to_date('" + cTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				weekSql = " FROM (select distinct to_char(date(t),'yyyy-MM-dd') as TIME,"
						+ " to_char(date(t),'yyyy') as YEAR,"
						+ " to_char(date(t),'yyyy-MM-dd') as TEMP_DATE from "
						+ " generate_series(to_date('" + cTimeArr[0] + "', 'yyyy/mm/dd') ,to_date('" + cTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				monthSql = " FROM (select distinct to_char( date(t) , 'MM') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM') as TEMP_DATE from  "
						+ "generate_series(to_date('" + cTimeArr[0] + "', 'yyyy/mm/dd') , to_date('" + cTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 month') t)C LEFT JOIN (";
			}
			totalSql += " AND T2.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd')+1 ";
			dataMap.put("BEGIN_DATE", cTimeArr[0]);
			dataMap.put("END_DATE", cTimeArr[1]);

			accordSql += " AND T2.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd')+1 ";
			dataMap.put("BEGIN_DATE_ACO", cTimeArr[0]);
			dataMap.put("END_DATE_ACO", cTimeArr[1]);
		}

		if (StrKit.isNotBlank(iTimeArr[0])) {
//
			if(dbType.equals("oracle") || dbType.equals("dm")){
				dateSql = " FROM (select to_char(to_date('" + iTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ iTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ "trunc(to_date('" + iTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + iTimeArr[0]
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				weekSql = " FROM (select to_char(to_date('" + iTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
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
			}else {
				dateSql = " FROM (select distinct  to_char( date(t) , 'yyyy-MM-dd') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM-dd') as TEMP_DATE from  "
						+ "generate_series(to_date('" + iTimeArr[0] + "', 'yyyy/mm/dd') , to_date('" + iTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				weekSql = " FROM (select distinct  to_char(date(t),'yyyy-MM-dd') as TIME,"
						+ " to_char(date(t),'yyyy') as YEAR,"
						+ " to_char(date(t),'yyyy-MM-dd') as TEMP_DATE from "
						+ " generate_series(to_date('" + iTimeArr[0] + "', 'yyyy/mm/dd') ,to_date('" + iTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				monthSql = " FROM (select distinct  to_char( date(t) , 'MM') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM') as TEMP_DATE from  "
						+ "generate_series(to_date('" + iTimeArr[0] + "', 'yyyy/mm/dd') , to_date('" + iTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 month') t)C LEFT JOIN (";
			}

			totalSql += " AND T2.INV_DATE BETWEEN TO_DATE(:BEGIN_INV_DATE,'yyyy-MM-dd') AND TO_DATE(:END_INV_DATE,'yyyy-MM-dd')+1 ";
			dataMap.put("BEGIN_INV_DATE", iTimeArr[0]);
			dataMap.put("END_INV_DATE", iTimeArr[1]);

			accordSql += " AND T2.INV_DATE BETWEEN TO_DATE(:BEGIN_INV_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_INV_DATE_ACO,'yyyy-MM-dd')+1 ";
			dataMap.put("BEGIN_INV_DATE_ACO", iTimeArr[0]);
			dataMap.put("END_INV_DATE_ACO", iTimeArr[1]);
		}

		if (StrKit.isNotBlank(aTimeArr[0])) {
			if(dbType.equals("oracle") || dbType.equals("dm")){
				dateSql = " FROM (select to_char(to_date('" + aTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ aTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ "trunc(to_date('" + aTimeArr[1] + "', 'yyyy/mm/dd') - to_date('" + aTimeArr[0]
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				weekSql = " FROM (select to_char(to_date('" + aTimeArr[0]
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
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
			}else {
				dateSql = " FROM (select to_char( date(t) , 'yyyy-MM-dd') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM-dd') as TEMP_DATE from  "
						+ "generate_series(to_date('" + aTimeArr[0] + "', 'yyyy/mm/dd') , to_date('" + aTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				weekSql = " FROM (select to_char(date(t),'yyyy-MM-dd') as TIME,"
						+ " to_char(date(t),'yyyy') as YEAR,"
						+ " to_char(date(t),'yyyy-MM-dd') as TEMP_DATE from "
						+ " generate_series(to_date('" + aTimeArr[0] + "', 'yyyy/mm/dd') ,to_date('" + aTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 day') t)C LEFT JOIN (";

				monthSql = " FROM (select to_char( date(t) , 'MM') as TIME,             \r\n"
						+ " to_char( date(t) , 'yyyy-MM') as TEMP_DATE from  "
						+ "generate_series(to_date('" + aTimeArr[0] + "', 'yyyy/mm/dd') , to_date('" + aTimeArr[1]
						+ "', 'yyyy/mm/dd'),'1 month') t)C LEFT JOIN (";
			}

			totalSql += " AND T2.AUDIT_TIME BETWEEN TO_DATE(:BEGIN_AUDIT_DATE,'yyyy-MM-dd') AND TO_DATE(:END_AUDIT_DATE,'yyyy-MM-dd')+1 ";
			dataMap.put("BEGIN_AUDIT_DATE", aTimeArr[0]);
			dataMap.put("END_AUDIT_DATE", aTimeArr[1]);

			accordSql += " AND T2.AUDIT_TIME BETWEEN TO_DATE(:BEGIN_AUDIT_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_AUDIT_DATE_ACO,'yyyy-MM-dd')+1 ";
			dataMap.put("BEGIN_AUDIT_DATE_ACO", aTimeArr[0]);
			dataMap.put("END_AUDIT_DATE_ACO", aTimeArr[1]);
		}

		if ("day".equals(flag)) {
			if (StrKit.isNotBlank(aTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
			} else if (StrKit.isNotBlank(cTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
			} else if (StrKit.isNotBlank(iTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.INV_DATE,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
			}

			totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT" + dateSql
					+ totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.ACO_COUNT,0) AS ACO_COUNT" + dateSql
					+ accordSql + endString;
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,'";

		} else if ("week".equals(flag)) {
			if (StrKit.isNotBlank(aTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd'),TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
			} else if (StrKit.isNotBlank(cTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd'),TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
			} else if (StrKit.isNotBlank(iTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.INV_DATE,'yyyy-MM-dd'),TO_CHAR(T2.INV_DATE,'yyyy-MM-dd') ORDER BY TO_CHAR(T2.INV_DATE,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
			}

			totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT"
					+ weekSql + totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.ACO_COUNT,0) AS ACO_COUNT" + weekSql
					+ accordSql + endString;
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,TEMP_A.YEAR,'";
		} else if ("month".equals(flag)) {

			if (StrKit.isNotBlank(aTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM') ORDER BY TO_CHAR(T2.AUDIT_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
			} else if (StrKit.isNotBlank(cTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM') ORDER BY TO_CHAR(T2.CREATE_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
			} else if (StrKit.isNotBlank(iTimeArr[0])) {
				endString += " GROUP BY TO_CHAR(T2.INV_DATE,'yyyy-MM') ORDER BY TO_CHAR(T2.INV_DATE,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
			}
			totalSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT"
					+ monthSql + totalSql + endString;
			accordSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.ACO_COUNT,0) AS ACO_COUNT" + monthSql
					+ accordSql + endString;
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,'";
		}
		String accuracySql;
		// 计算盘点准确率
		if(dbType.equals("oracle") || dbType.equals("dm")){
			accuracySql = allSqlHead + targetAccuracy
					+ "' AS TARGET_RATE,TEMP_A.ACO_COUNT,TEMP_B.TOTAL_COUNT,ROUND(DECODE(TEMP_B.TOTAL_COUNT,0,0,TEMP_A.ACO_COUNT/TEMP_B.TOTAL_COUNT),4)*100 AS ACCURACY_RATE  ,\r\n" + 
					"    D.NAME AS DATA_AUTH_NAME FROM ("
					+ accordSql + ")TEMP_A LEFT JOIN (" + totalSql + ")TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE LEFT JOIN SY_DEPT D ON D.ID = :DATA_AUTH_A";
		}else {
			accuracySql = allSqlHead + targetAccuracy
					+ "' AS TARGET_RATE,TEMP_A.ACO_COUNT,TEMP_B.TOTAL_COUNT,ROUND( CASE WHEN TEMP_B.TOTAL_COUNT = 0 THEN 0 ELSE TEMP_A.ACO_COUNT::NUMERIC / TEMP_B.TOTAL_COUNT::NUMERIC END, 4) * 100  AS ACCURACY_RATE  ,\r\n" + 
					"    D.NAME AS DATA_AUTH_NAME FROM ("
					+ accordSql + ")TEMP_A LEFT JOIN (" + totalSql + ")TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE LEFT JOIN SY_DEPT D ON D.ID = :DATA_AUTH_A";
		}

//	            List<Map> dataList = modelService.listSql(accuracySql, null, dataMap, null, null);
//		logging.error("gyh--test==="+accuracySql);
		List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(accuracySql, dataMap);
		// 将对应的map的key的下划线转换成驼峰，
		List<Map<String, Object>> list = new ArrayList<>();
		
		
		for (Map map : dataList) {
			Map<String, Object> changeMap = new HashMap<>();
			for (Object name : map.keySet()) {
				changeMap.put(StrKit.toCamelCase(name.toString()), map.get(name));
			}
			changeMap.put("targetRate", targetRatio);
			list.add(changeMap);
		}

		// 根据map中key为statisDate的值排序
		list.sort((m1, m2) -> {
			return StrKit.toString(m1.get("tempDate")).compareTo(StrKit.toString(m2.get("tempDate")));
		});

		if ("week".equals(flag)) {
			if (dataList != null && dataList.size() > 0) {
				Map<String, Object> result = new HashMap<String, Object>();
				for (int i = 0; i < dataList.size(); i++) {
					Map map = dataList.get(i);
					Date date = null;
					try {
						date = sdf.parse(map.get("TEMP_DATE").toString());
					} catch (Exception e2) {
//							 TODO: handle exception
					}
					cd.setTime(date);
					int week = cd.get(Calendar.WEEK_OF_YEAR);
					map.put("WEEK", week);
				}
                Map<String, List<Map>> glist = dataList.stream()
                        .sorted(Comparator.comparing(e -> e.get("WEEK").toString()))
                        .collect(Collectors.groupingBy(e -> e.get("WEEK").toString(), LinkedHashMap::new, Collectors.toList()));
				list.clear();
				glist.forEach((k, slist) -> {
					Map<String, Object> nmap = new HashMap<String, Object>();
					IntSummaryStatistics sumcc = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("TOTAL_COUNT").toString())));
					IntSummaryStatistics sumaa = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("ACO_COUNT").toString())));
					nmap.put("statisDate", slist.get(0).get("WEEK"));// 统计日期
					//2023-09-28 mkc 只按年份排序周会乱序
					nmap.put("tempDate", Convert.toStr(slist.get(0).get("YEAR")) + String.format("%02d", Convert.toInt(slist.get(0).get("WEEK"),0)));// 临时日期，排序用
					nmap.put("       ", slist.get(0).get("TARGET_RATE"));// 目标准确率
					nmap.put("dataAuthName", slist.get(0).get("DATA_AUTH_NAME"));// 组织机构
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
					list.add(nmap);
					list.sort((m1, m2) -> {
						return StrKit.toString(m1.get("tempDate")).compareTo(StrKit.toString(m2.get("tempDate")));
					});

				});
			}
		}else {
			for(Map map:list) {
				map.get("totalCount");
				map.get("acoCount");
				BigDecimal sumaCount = NumberKit.toBigDecimal(StrKit.toString(map.get("acoCount")));
				BigDecimal sumcCount =NumberKit.toBigDecimal(StrKit.toString(map.get("totalCount")));
				if (sumcCount.compareTo(BigDecimal.ZERO) > 0) {
					Double correctRate = sumaCount.divide(sumcCount, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
					map.put("accuracyRate", correctRate * 100);// 盘点准确率
				} else {
					map.put("accuracyRate", 0);// 盘点准确率
				}
			}
		}
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("accuracySql", accuracySql);
		return list;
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
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth);
		if (list != null && list.size() > 0) {
			String weekDay = (String) list.get(0).get("WEEK_BEGIN");
			if (weekDay == null) {
				weekDay = "";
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
