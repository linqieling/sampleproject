package moredev.datacenter.quality.dao;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.druid.util.StringUtils;
import com.martiansoftware.jsap.ParseException;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年5月15日 上午9:22:48
 * @description 获取FQC不良数据分布分析报表数据
 */
public class FqcInspectionReportDao {
	private static final Logger logger = LoggerFactory.getLogger(FqcInspectionReportDao.class);
	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

	/**
	 * @Description: 获取FQC不良数据分布分析报表数据
	 * @Param:modelAction
	 * @Return: map
	 * @Author: cgc
	 */
	public static List<Map<String, Object>> getFqcBadDataAnalysis(String dataAuthParam, String itemCode,
			String itemModel, String areaSn, String custCode, String beginDate, String endDate, String userId,Pager pager)
			throws ParseException {
		
		// 数据库类型
		String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
		String accordSql = "";
		String totalSql ="";
		String errorCodeSql ="";
		if ("pg".equals(sqlLanguage)) {
			accordSql = "SELECT T.DOC_NO,T3.MODEL_VER,COALESCE ( A.ERROR_CODE, ' ' ) ERROR_CODE,\r\n"
					+ "	SUM ( COALESCE ( A.ERROR_QTY, 0 ) ) AS ERROR_NUM,\r\n" + "	A.DATA_AUTH \r\n" + "FROM\r\n"
					+ "	T_QM_INSPECT_ITEM_INFO A\r\n" + "	LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.ID \r\n"
					+ "	AND A.DATA_AUTH = T.DATA_AUTH\r\n" + "	LEFT JOIN T_CO_CUSTOMER CU ON CU.ID = T.CUST_ID\r\n"
					+"LEFT JOIN T_PM_MO_BASE T9 ON T.CONNECT_DOC = T9.MO_NUMBER \r\n"
					+ " LEFT JOIN T_CO_BOM T3 ON T3.ID =T9.MODEL_CODE_ID \r\n"
					+ "	LEFT JOIN T_CO_ITEM T2 ON T3.ITEM_CODE_ID = T2.ID \r\n" + "	AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
					
					+ "	LEFT JOIN T_CO_ITEM_EXTEND TED ON TED.ITEM_ID = T2.ID\r\n"
					
					
					+ "	AND T.DATA_AUTH = T9.DATA_AUTH\r\n" + "	LEFT JOIN T_CO_AREA T10 ON T9.AREA_ID = T10.ID \r\n"
					+ "	AND T.DATA_AUTH = T10.DATA_AUTH\r\n" + "WHERE\r\n" + "	A.TEST_RESULT = '2' \r\n"
					+ "	AND A.ERROR_CODE IS NOT NULL \r\n" + "	AND T.STATUS = '5' \r\n" + "	AND T.TEST_STEP = '2' \r\n"
					+ "	AND T.CREATE_TIME IS NOT NULL\r\n";
			 totalSql = "SELECT T.DOC_NO,T3.MODEL_VER,\r\n" + "	T.STATUS,\r\n" + "	T4.VALUE STATUS_NAME,\r\n"
					+ "	T.TEST_RESULT,\r\n" + "	T5. VALUE TEST_RESULT_NAME,\r\n" + "	T2.ITEM_CODE,\r\n"
					+ "	T.REAL_QTY AS TOTAL_COUNT,\r\n" + "	T6.ACO_COUNT,\r\n" + "	T.DATA_AUTH,\r\n"
					+ "	T8.NAME DATA_AUTH_NAME,\r\n" + "	TED.ITEM_MODEL,\r\n" + "	T10.AREA_SN,\r\n"
					+ "	T10.AREA_NAME\r\n" + "	FROM\r\n" + "	T_QM_INSPECT_INFO T \r\n"
					+ "	LEFT JOIN T_PM_MO_BASE T9 ON T.CONNECT_DOC = T9.MO_NUMBER \r\n"
					+ " LEFT JOIN T_CO_BOM T3 ON T3.ID =T9.MODEL_CODE_ID \r\n"
					+ "	AND T.DATA_AUTH = T9.DATA_AUTH\r\n"
					+ "	LEFT JOIN T_CO_ITEM T2 ON T3.ITEM_CODE_ID = T2.ID \r\n" + "	AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
				
					+ "	LEFT JOIN T_CO_ITEM_EXTEND TED ON TED.ITEM_ID = T2.\r\n"
					+ "	ID LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE \r\n" + "	AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n"
					+ "	LEFT JOIN SY_DICT_VAL T5 ON T.TEST_RESULT = T5.CODE \r\n"
					+ "	AND T5.DICT_CODE = 'TEST_RESULT'\r\n" + "	LEFT JOIN SY_DEPT T8 ON T.DATA_AUTH = T8.\r\n"
					+ "	ID LEFT JOIN (\r\n" + "	SELECT SUM\r\n" + "		( A.ERROR_QTY ) AS ACO_COUNT,\r\n"
					+ "		A.DOC_ID,\r\n" + "		A.DATA_AUTH \r\n" + "	FROM\r\n"
					+ "		T_QM_INSPECT_ITEM_INFO A \r\n" + "	WHERE\r\n" + "		A.TEST_RESULT = '2' \r\n"
					+ "	GROUP BY\r\n" + "		A.DOC_ID,\r\n" + "		A.DATA_AUTH \r\n"
					+ "	) T6 ON T.ID = T6.DOC_ID \r\n" + "	AND T.DATA_AUTH = T6.DATA_AUTH\r\n"
					 + "	LEFT JOIN T_CO_AREA T10 ON T9.AREA_ID = T10.ID \r\n"
					+ "	AND T.DATA_AUTH = T10.DATA_AUTH \r\n" + "WHERE\r\n" + "	T.STATUS = '5' \r\n"
					+ "	AND T.TEST_STEP = '2' \r\n" + "	AND T.CREATE_TIME IS NOT NULL \r\n"
					+ "	AND T6.ACO_COUNT IS NOT NULL ";
			 errorCodeSql = "SELECT T.DOC_NO,\r\n" + "	COALESCE ( A.ERROR_CODE, ' ' ) ERROR_CODE,\r\n"
						+ "	SUM ( COALESCE ( A.ERROR_QTY, 0 ) ) AS ERROR_NUM,\r\n" + "	A.DATA_AUTH \r\n" + "FROM\r\n"
						+ "	T_QM_INSPECT_ITEM_INFO A\r\n" + "	LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.ID \r\n"
						+ "	AND A.DATA_AUTH = T.DATA_AUTH\r\n" 
						+ "   LEFT JOIN T_PM_MO_BASE T9 ON T.CONNECT_DOC = T9.MO_NUMBER \r\n"
						+ "	AND T.DATA_AUTH = T9.DATA_AUTH\r\n" 
						+ " LEFT JOIN T_CO_BOM T3 ON T3.ID =T9.MODEL_CODE_ID \r\n"
						+"	LEFT JOIN T_CO_ITEM T2 ON T3.ITEM_CODE_ID = T2.ID\r\n"
					
						+ "	AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
						+ "   LEFT JOIN T_CO_ITEM_EXTEND TED ON TED.ITEM_ID = T2.ID \r\n"
						
						+ "	LEFT JOIN T_CO_AREA T10 ON T9.AREA_ID = T10.ID \r\n"
						+ "	AND T.DATA_AUTH = T10.DATA_AUTH\r\n" + "WHERE\r\n" + "	A.TEST_RESULT = '2' \r\n"
						+ "	AND A.ERROR_CODE IS NOT NULL \r\n" + "	AND T.STATUS = '5' \r\n" + "	AND T.TEST_STEP = '2' \r\n"
						+ "	AND T.CREATE_TIME IS NOT NULL";
			 if (!StringUtils.isEmpty(itemCode)) {
					// totalSql += " AND T.ITEM_CODE_ID = '" + itemCode + "'";
					// accordSql += " AND T.ITEM_CODE_ID = '" + itemCode + "'";
					// errorCodeSql += " AND T.ITEM_CODE_ID = '" + itemCode + "'";
					totalSql += " AND T9.MODEL_CODE_ID = '" + itemCode + "'";
					
					accordSql += " AND T9.MODEL_CODE_ID = '" + itemCode + "'";;
				
					errorCodeSql +=" AND T9.MODEL_CODE_ID = '" + itemCode + "'";;
				}
				if (!StringUtils.isEmpty(custCode)) {
					totalSql += " AND CU.CUST_CODE = '" + custCode + "'";
					accordSql += " AND CU.CUST_CODE = '" + custCode + "'";
					errorCodeSql += " AND CU.CUST_CODE = '" + custCode + "'";
				}
				if (!StringUtils.isEmpty(areaSn)) {
					totalSql += " AND T10.AREA_SN = '" + areaSn + "'";
					accordSql += " AND T10.AREA_SN = '" + areaSn + "'";
					errorCodeSql += " AND T10.AREA_SN = '" + areaSn + "'";
				}

				if (!StringUtils.isEmpty(itemModel)) {
					// totalSql += " AND TED.ITEM_MODEL = '" + itemModel + "'";
					// accordSql += " AND TED.ITEM_MODEL = '" + itemModel + "'";
					// errorCodeSql += " AND TED.ITEM_MODEL = '" + itemModel + "'";

					totalSql += " AND TED.ITEM_MODEL like'%" + itemModel + "%' ";
					
					accordSql += " AND TED.ITEM_MODEL like'%" + itemModel + "%'";
					errorCodeSql += " AND TED.ITEM_MODEL like'%" + itemModel + "%'";
				}

				if (!StringUtils.isEmpty(dataAuthParam)) {
					totalSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
					accordSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
					errorCodeSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
				} else {
					totalSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "' )  ";
					accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "')  ";
					errorCodeSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "')  ";
				}

				if (beginDate != null && endDate != null) {
					totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('" + endDate
							+ "','yyyy-MM-dd') + 1 ";
					accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('" + endDate
							+ "','yyyy-MM-dd') + 1 ";
					errorCodeSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('"
							+ endDate + "','yyyy-MM-dd') + 1 ";
				}
			accordSql += "	group by T.DOC_NO,T3.MODEL_VER, A.ERROR_CODE , A.DATA_AUTH";
				errorCodeSql += "	group by T.DOC_NO, A.ERROR_CODE , A.DATA_AUTH";
			
		}else {
			 accordSql = "SELECT\r\n" + "	T.DOC_NO,T3.MODEL_VER,\r\n"
					+ "	regexp_substr( A.ERROR_CODE, '[^,]+', 1, l ) ERROR_CODE,\r\n"
					+ "	count(regexp_substr( A.ERROR_CODE, '[^,]+', 1, l )) ERROR_NUM,\r\n" + "	A.DATA_AUTH \r\n"
					+ "FROM\r\n" + "	T_QM_INSPECT_ITEM_INFO A\r\n"
					+ "	LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.ID \r\n" + "	AND A.DATA_AUTH = T.DATA_AUTH\r\n"
					+ "	LEFT JOIN T_CO_CUSTOMER CU ON CU.ID = T.CUST_ID \r\n"
					+ "	LEFT JOIN T_PM_MO_BASE T9 ON T.CONNECT_DOC = T9.MO_NUMBER \r\n"
					+ " LEFT JOIN T_CO_BOM T3 ON T3.ID =T9.MODEL_CODE_ID \r\n"
					
					
					+ "	LEFT JOIN T_CO_ITEM T2 ON T3.ITEM_CODE_ID = T2.ID\r\n" + "	AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
				
					+ "	LEFT JOIN T_CO_ITEM_EXTEND TED ON TED.ITEM_ID = T2.ID\r\n"
				
					+ "	AND T.DATA_AUTH = T9.DATA_AUTH\r\n" + "	LEFT JOIN T_CO_AREA T10 ON T9.AREA_ID = T10.ID \r\n"
					+ "	AND T.DATA_AUTH = T10.DATA_AUTH,\r\n"
					+ "	( SELECT LEVEL l FROM DUAL CONNECT BY LEVEL <= 100 ) b \r\n" + "WHERE\r\n"
					+ "	A.TEST_RESULT = '2' \r\n" + "	AND A.ERROR_CODE IS NOT NULL \r\n" + "	AND T.STATUS = '5' \r\n"
					+ "	AND T.TEST_STEP = '2' \r\n" + "	AND T.CREATE_TIME IS NOT NULL\r\n"
					+ "	AND l <= LENGTH( A.ERROR_CODE ) - LENGTH( REPLACE ( A.ERROR_CODE, ',', '' ) )+1 ";
			 totalSql = "SELECT\r\n" + "	T.DOC_NO,T3.MODEL_VER,\r\n" + "	T.STATUS,\r\n" + "	T4.VALUE STATUS_NAME,\r\n"
					+ "	T.TEST_RESULT,\r\n" + "	T5.VALUE TEST_RESULT_NAME,\r\n" + "	T2.ITEM_CODE,\r\n"
					+ "	T.REAL_QTY AS TOTAL_COUNT,\r\n" + "	T6.ACO_COUNT,\r\n" + "	T.DATA_AUTH,\r\n"
					+ "	T8.NAME DATA_AUTH_NAME, \r\n" +"CU.CUSTOMER,\r\n" +"TED.ITEM_MODEL,\r\n" + "T10.AREA_SN,\r\n" + "T10.AREA_NAME\r\n" 
					+ "FROM\r\n" + "	T_QM_INSPECT_INFO T\r\n"
					+ "	LEFT JOIN T_CO_CUSTOMER CU ON CU.ID = T.CUST_ID \r\n"
					+ "	LEFT JOIN T_PM_MO_BASE T9 ON T.CONNECT_DOC = T9.MO_NUMBER \r\n"
					+ " LEFT JOIN T_CO_BOM T3 ON T3.ID =T9.MODEL_CODE_ID \r\n"
					+ "	AND T.DATA_AUTH = T9.DATA_AUTH\r\n" 
					+ "	LEFT JOIN T_CO_ITEM T2 ON T3.ITEM_CODE_ID = T2.ID\r\n" + "	AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
					
					+ "	LEFT JOIN T_CO_ITEM_EXTEND TED ON TED.ITEM_ID = T2.ID\r\n"
					+ "	LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE \r\n" + "	AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n"
					+ "	LEFT JOIN SY_DICT_VAL T5 ON T.TEST_RESULT = T5.CODE \r\n"
					+ "	AND T5.DICT_CODE = 'TEST_RESULT'\r\n" + "	LEFT JOIN SY_DEPT T8 ON T.DATA_AUTH = T8.ID\r\n"
					+ "	LEFT JOIN (\r\n" + "	SELECT\r\n" + "		SUM( A.ERROR_QTY ) AS ACO_COUNT,\r\n"
					+ "		A.DOC_ID,\r\n" + "		A.DATA_AUTH \r\n" + "	FROM\r\n"
					+ "		T_QM_INSPECT_ITEM_INFO A \r\n" + "	WHERE\r\n" + "		A.TEST_RESULT = '2' \r\n"
					+ "	GROUP BY\r\n" + "		A.DOC_ID,\r\n" + "		A.DATA_AUTH \r\n"
					+ "	) T6 ON T.ID = T6.DOC_ID \r\n" + "	AND T.DATA_AUTH = T6.DATA_AUTH\r\n"
					+ "	LEFT JOIN T_CO_AREA T10 ON T9.AREA_ID = T10.ID\r\n"
					+ "	AND T.DATA_AUTH = T10.DATA_AUTH \r\n" + "WHERE\r\n" + "	T.STATUS = '5' \r\n"
					+ "	AND T.TEST_STEP = '2' \r\n" + "	AND T.CREATE_TIME IS NOT NULL \r\n"
					+ "	AND T6.ACO_COUNT IS NOT NULL";

			 errorCodeSql = "SELECT\r\n" + "	regexp_substr( A.ERROR_CODE, '[^,]+', 1, l ) ERROR_CODE,\r\n"
					+ "	count(regexp_substr( A.ERROR_CODE, '[^,]+', 1, l )) ERROR_NUM,\r\n" + "	A.DATA_AUTH \r\n"
					+ "FROM\r\n" + "	T_QM_INSPECT_ITEM_INFO A\r\n"
					+ "	LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.ID \r\n" + "	AND A.DATA_AUTH = T.DATA_AUTH\r\n"
					+ "	LEFT JOIN T_PM_MO_BASE T9 ON T.CONNECT_DOC = T9.MO_NUMBER \r\n"
					+ " LEFT JOIN T_CO_BOM T3 ON T3.ID =T9.MODEL_CODE_ID \r\n"
					+ "	AND T.DATA_AUTH = T9.DATA_AUTH\r\n"
					+ "	LEFT JOIN T_CO_ITEM T2 ON T3.ITEM_CODE_ID = T2.ID\r\n" + "	AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
			
					+ " LEFT JOIN T_CO_ITEM_EXTEND TED ON TED.ITEM_ID = T2.ID " 
					 + "	LEFT JOIN T_CO_AREA T10 ON T9.AREA_ID = T10.ID \r\n"
					+ "	AND T.DATA_AUTH = T10.DATA_AUTH,\r\n"
					+ "	( SELECT LEVEL l FROM DUAL CONNECT BY LEVEL <= 100 ) b \r\n" + "WHERE\r\n"
					+ "	A.TEST_RESULT = '2' \r\n" + "	AND A.ERROR_CODE IS NOT NULL \r\n" + "	AND T.STATUS = '5' \r\n"
					+ "	AND T.TEST_STEP = '2' \r\n" + "	AND T.CREATE_TIME IS NOT NULL\r\n"
					+ "	AND l <= LENGTH( A.ERROR_CODE ) - LENGTH( REPLACE ( A.ERROR_CODE, ',', '' ) )+1\r\n";

			if (!StringUtils.isEmpty(itemCode)) {
				//totalSql += " AND T.ITEM_CODE_ID = '" + itemCode + "'";
				//accordSql += " AND T.ITEM_CODE_ID = '" + itemCode + "'";
				//errorCodeSql += " AND T.ITEM_CODE_ID = '" + itemCode + "'";
				totalSql += " AND T9.MODEL_CODE_ID = '" + itemCode + "'";
				
				accordSql += " AND T9.MODEL_CODE_ID = '" + itemCode + "'";;
			
				errorCodeSql +=" AND T9.MODEL_CODE_ID = '" + itemCode + "'";;
				
			}
			if (!StringUtils.isEmpty(custCode)) {
				totalSql += " AND CU.CUST_CODE = '" + custCode + "'";
				accordSql += " AND CU.CUST_CODE = '" + custCode + "'";
				errorCodeSql += " AND CU.CUST_CODE = '" + custCode + "'";
			}
			if (!StringUtils.isEmpty(areaSn)) {
				totalSql += " AND T10.AREA_SN = '" + areaSn + "'";
				accordSql += " AND T10.AREA_SN = '" + areaSn + "'";
				errorCodeSql += " AND T10.AREA_SN = '" + areaSn + "'";
			}

			if (!StringUtils.isEmpty(itemModel)) {
				//totalSql += " AND TED.ITEM_MODEL = '" + itemModel + "'";
				//accordSql += " AND TED.ITEM_MODEL = '" + itemModel + "'";
				//errorCodeSql += " AND TED.ITEM_MODEL = '" + itemModel + "'";
				
				totalSql += " AND TED.ITEM_MODEL like'%" + itemModel + "%'";
				accordSql += " AND TED.ITEM_MODEL like'%" + itemModel + "%'";
				errorCodeSql += " AND TED.ITEM_MODEL like'%" + itemModel + "%'";
			}

			if (!StringUtils.isEmpty(dataAuthParam)) {
				totalSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
				accordSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
				errorCodeSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
			} else {
				totalSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "' )  ";
				accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "')  ";
				errorCodeSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "')  ";
			}

			if (beginDate != null && endDate != null) {
				totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('" + endDate
						+ "','yyyy-MM-dd') + 1 ";
				accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('" + endDate
						+ "','yyyy-MM-dd') + 1 ";
				errorCodeSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('"
						+ endDate + "','yyyy-MM-dd') + 1 ";
			}
			accordSql += "	GROUP BY T.DOC_NO,T3.MODEL_VER, regexp_substr( A.ERROR_CODE, '[^,]+', 1, l ) , A.DATA_AUTH";
			errorCodeSql += "	GROUP BY regexp_substr( A.ERROR_CODE, '[^,]+', 1, l ) , A.DATA_AUTH";
		}
		logger.info("wy1111"+totalSql);
		PagingResult<Map<String, Object>> pageForMapList = ServiceFacade.getDaoSupport().pageForMapList(totalSql, pager);
		//List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(totalSql);
		List<Map<String, Object>> dataList2 = ServiceFacade.getDaoSupport().queryForMapList(accordSql);
		List<Map<String, Object>> datListError = ServiceFacade.getDaoSupport().queryForMapList(errorCodeSql);
		List<Map<String, Object>> returnList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> tableList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> dataList = pageForMapList.getItems();
		for (Map<String, Object> map : dataList) {
			for (Map<String, Object> map3 : dataList2) {
				map.put((String) map3.get("ERROR_CODE"), 0);
			}
			for (Map<String, Object> map2 : dataList2) {
				if (map.get("DOC_NO").equals(map2.get("DOC_NO"))) {
					if (map2.get("ERROR_CODE") != null && map2.get("ERROR_NUM") != null) {
						map.put((String) map2.get("ERROR_CODE"), map2.get("ERROR_NUM"));
					}
				}
			}

			tableList.add(map);
		}
		ServiceFacade.getDaoSupport().convertMapKey(dataList, MapKeyCaseType.UPPER);
		ServiceFacade.getDaoSupport().convertMapKey(dataList2, MapKeyCaseType.UPPER);
		ServiceFacade.getDaoSupport().convertMapKey(tableList, MapKeyCaseType.UPPER);
		ServiceFacade.getDaoSupport().convertMapKey(datListError, MapKeyCaseType.UPPER);
		Map<String, Object> tempMap = new HashMap<String, Object>();
		tempMap.put("INSPECT_INFO", dataList);
		Map<String, Object> tempMap2 = new HashMap<String, Object>();
		tempMap.put("TOTAL_RECORD", pageForMapList.getTotalRecord());
		tempMap2.put("ERROR_INFO", dataList2);
		Map<String, Object> tempMap4 = new HashMap<String, Object>();
		tempMap4.put("TABLE_LIST", tableList);
		Map<String, Object> tempMap5 = new HashMap<String, Object>();
		tempMap5.put("ERROR_LIST", datListError);

		returnList.add(tempMap);
		returnList.add(tempMap2);
		returnList.add(tempMap4);
		returnList.add(tempMap5);
		return returnList;
	}

	public static List<Map<String, Object>> getFqcBadSampleRateData(String areaSn, String itemCodeIds, String itemModel,
			String khId, String flag, String beginDate, String endDate, String dataAuthParam, String userId,
			String targetPassRate) throws ParseException {

		if (StringUtils.isEmpty(targetPassRate)) {
			targetPassRate = "";
		}

		Calendar cd = null;

		// 日期前置
		String dateSql = "";
		// 月份前置
		String monthSql = "";
		// 周前置
		String weekSql = "";

		// 允收批数/拒收批数/让步接收批数/部分接收批数
		String accordSql = "SELECT D.*\r\n" + "                      FROM (SELECT *\r\n"
				+ "                               FROM (SELECT SUM(T3.ERROR_QTY) AS ACO_COUNT, T3.TEST_RESULT, ";

		// 所有检验批
		String totalSql = "SELECT SUM(T3.TEST_QTY) AS TOTAL_COUNT, ";

		String allSqlHead = "";

		// 查询条件 筛选时间
		if ("day".equals(flag)) {
			if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
				totalSql += "TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
						+ "                           LEFT JOIN T_QM_INSPECT_INFO T\r\n"
						+ "                             ON T.ID=T3.DOC_ID\r\n"
						+ "                            AND T.DATA_AUTH=T3.DATA_AUTH  ";
				accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') AS STATIS_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
						+ "                           LEFT JOIN T_QM_INSPECT_INFO T\r\n"
						+ "                             ON T.ID=T3.DOC_ID\r\n"
						+ "                            AND T.DATA_AUTH=T3.DATA_AUTH ";
			}

		} else if ("week".equals(flag)) {
			// 查询工厂日历确定周首日
			cd = Calendar.getInstance();// 用Calendar 进行日期比较判断
			int weekRaw = getWeekFirstDay(dataAuthParam);
			cd.setFirstDayOfWeek(weekRaw);
			if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
				totalSql += "TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
						+ "                                      LEFT JOIN T_QM_INSPECT_INFO T\r\n"
						+ "                                        ON T.ID=T3.DOC_ID\r\n"
						+ "                                       AND T.DATA_AUTH=T3.DATA_AUTH ";
				accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as STATIS_DATE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') as TEMP_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
						+ "                                      LEFT JOIN T_QM_INSPECT_INFO T\r\n"
						+ "                                        ON T.ID=T3.DOC_ID\r\n"
						+ "                                       AND T.DATA_AUTH=T3.DATA_AUTH ";
			}
		} else if ("month".equals(flag)) {
			if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
				totalSql += "TO_CHAR(T.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
						+ "                                      LEFT JOIN T_QM_INSPECT_INFO T\r\n"
						+ "                                        ON T.ID=T3.DOC_ID\r\n"
						+ "                                       AND T.DATA_AUTH=T3.DATA_AUTH  ";
				accordSql += " TO_CHAR(T.CREATE_TIME,'yyyy-MM') AS STATIS_DATE FROM T_QM_INSPECT_PARENT_INFO T3\r\n"
						+ "                                      LEFT JOIN T_QM_INSPECT_INFO T\r\n"
						+ "                                        ON T.ID=T3.DOC_ID\r\n"
						+ "                                       AND T.DATA_AUTH=T3.DATA_AUTH ";
			}
		}

		totalSql += "LEFT JOIN T_CO_ITEM T2\r\n" + "    ON T.ITEM_CODE_ID = T2.ID\r\n"
				+ "   AND T.DATA_AUTH = T2.DATA_AUTH LEFT JOIN T_CO_ITEM_EXTEND TED ON T2.ID = TED.ITEM_ID \r\n"
				+ "LEFT JOIN T_PM_MO_BASE T5\r\n" + "    ON T.CONNECT_DOC = T5.MO_NUMBER\r\n"
				+ "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_AREA T4\r\n"
				+ "    ON T5.AREA_ID = T4.ID \r\n" + "   AND T5.DATA_AUTH = T4.DATA_AUTH" + " WHERE 1=1 \r\n"
				+ "   AND T.STATUS = '5' AND T.TEST_STEP = '2' \r\n" + "   AND T.CREATE_TIME IS NOT NULL ";

		accordSql += "LEFT JOIN T_CO_ITEM T2\r\n" + "       ON T.ITEM_CODE_ID = T2.ID \r\n"
				+ "      AND T.DATA_AUTH = T2.DATA_AUTH LEFT JOIN T_CO_ITEM_EXTEND TED ON T2.ID = TED.ITEM_ID \r\n"
				+ "LEFT JOIN T_PM_MO_BASE T5\r\n" + "    ON T.CONNECT_DOC = T5.MO_NUMBER\r\n"
				+ "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_AREA T4\r\n"
				+ "    ON T5.AREA_ID = T4.ID \r\n" + "   AND T5.DATA_AUTH = T4.DATA_AUTH"
				+ "    WHERE T3.TEST_RESULT IN ('2') AND T.STATUS = '5' AND T.TEST_STEP = '2'\r\n"
				+ "      AND T.CREATE_TIME IS NOT NULL ";

		String endString = "";
		String endString2 = "";

		if (!StringUtils.isEmpty(itemCodeIds)) {
			totalSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds + "'";
			accordSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds + "'";
		}

		if (!StringUtils.isEmpty(areaSn)) {

			totalSql += " AND T4.AREA_SN = '" + areaSn + "'";
			accordSql += " AND T4.AREA_SN = '" + areaSn + "'";

		}
		if (!StringUtils.isEmpty(khId)) {
			totalSql += " AND T.CUST_ID  = '" + khId + "'";
			accordSql += " AND T.CUST_ID  = '" + khId + "'";
		}

		if (!StringUtils.isEmpty(itemModel)) {
			totalSql += " AND TED.ITEM_MODEL = '" + itemModel + "' ";
			accordSql += " AND TED.ITEM_MODEL = '" + itemModel + "' ";
		}

		if (StringUtils.isEmpty(dataAuthParam)) {
			totalSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
			accordSql += " AND T.DATA_AUTH = '" + dataAuthParam + "'";
		} else {
			totalSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "')  ";
			accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID='" + userId + "')  ";
		}

		if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				dateSql = " FROM\r\n" + "		(\r\n" + "			WITH RECURSIVE T AS (\r\n" + "			SELECT\r\n"
						+ "				1 AS rownum UNION ALL\r\n" + "			SELECT\r\n"
						+ "				rownum + 1 \r\n" + "			FROM\r\n" + "			T \r\n"
						+ "			WHERE\r\n" + "				rownum <= trunc( to_date( '" + endDate
						+ "', 'yyyy/MM/dd' ) - to_date( '" + beginDate + "', 'yyyy/MM/dd' ) ) \r\n"
						+ "			) SELECT\r\n" + "			to_char( to_date( '" + beginDate
						+ "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy-MM-dd' ) AS TIME,\r\n"
						+ "			to_char( to_date( '" + beginDate
						+ "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy' ) AS YEAR,\r\n" + "			to_char( to_date( '"
						+ beginDate + "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy-MM-dd' ) AS TEMP_DATE \r\n"
						+ "		FROM\r\n" + "		T \r\n" + "		)\r\n" + "		C LEFT JOIN (";

				weekSql = " FROM\r\n" + "		(\r\n" + "			WITH RECURSIVE T AS (\r\n" + "			SELECT\r\n"
						+ "				1 AS rownum UNION ALL\r\n" + "			SELECT\r\n"
						+ "				rownum + 1 \r\n" + "			FROM\r\n" + "			T \r\n"
						+ "			WHERE\r\n" + "				rownum <= trunc( to_date( '" + endDate
						+ "', 'yyyy/MM/dd' ) - to_date( '" + beginDate + "', 'yyyy/MM/dd' ) ) \r\n"
						+ "			) SELECT\r\n" + "			to_char( to_date( '" + beginDate
						+ "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy-MM-dd' ) AS TIME,\r\n"
						+ "			to_char( to_date( '" + beginDate
						+ "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy' ) AS YEAR,\r\n" + "			to_char( to_date( '"
						+ beginDate + "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy-MM-dd' ) AS TEMP_DATE \r\n"
						+ "		FROM\r\n" + "		T \r\n" + "		)\r\n" + "		C LEFT JOIN (";

				monthSql = " FROM\r\n" + "		(\r\n" + "			WITH RECURSIVE T AS (\r\n" + "			SELECT\r\n"
						+ "				1 AS rownum UNION ALL\r\n" + "			SELECT\r\n"
						+ "				rownum + 1 \r\n" + "			FROM\r\n" + "			T \r\n"
						+ "			WHERE\r\n" + "				rownum <= trunc( to_date( '" + endDate
						+ "', 'yyyy/MM/dd' ) - to_date( '" + beginDate + "', 'yyyy/MM/dd' ) ) \r\n"
						+ "			) SELECT\r\n" + "			to_char( to_date( '" + beginDate
						+ "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy-MM' ) AS TIME,\r\n" + "			to_char( to_date( '"
						+ beginDate + "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy' ) AS YEAR,\r\n"
						+ "			to_char( to_date( '" + beginDate
						+ "', 'yyyy-MM-dd' ) + T.rownum - 1, 'yyyy-MM' ) AS TEMP_DATE \r\n" + "		FROM\r\n"
						+ "		T \r\n" + "		)\r\n" + "		C LEFT JOIN (";
			} else {
				dateSql = " FROM (select to_char(to_date('" + beginDate
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
						+ beginDate
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TEMP_DATE from dual connect by rownum <=  "
						+ "trunc(to_date('" + endDate + "', 'yyyy/mm/dd') - to_date('" + beginDate
						+ "', 'yyyy/mm/dd')) + 1)C LEFT JOIN (";

				weekSql = " FROM (select to_char(to_date('" + beginDate
						+ "', 'yyyy-MM-dd') + rownum - 1,'yyyy-MM-dd') as TIME,             \r\n" + " to_char(to_date('"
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

			totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('" + endDate
					+ "','yyyy-MM-dd')+1 ";

			accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE('" + beginDate + "','yyyy-MM-dd') AND TO_DATE('" + endDate
					+ "','yyyy-MM-dd')+1 ";
		}

		if ("day".equals(flag)) {
			if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
				endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
				endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),T3.TEST_RESULT ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')) T "
						+ ")  D )B ON B.STATIS_DATE = C.TIME ORDER BY C.TEMP_DATE";
			}

			totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT " + dateSql
					+ totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,\r\n" + "               C.TEMP_DATE,\r\n"
					+ "               COALESCE(B.ACO_COUNT, 0) AS NG_COUNT\r\n" + dateSql + accordSql + endString2;
			allSqlHead = "SELECT TO_CHAR(TO_DATE(TEMP_A.STATIS_DATE,'yyyy-MM-dd'),'yyyy-MM-dd') AS STATIS_DATE,\r\n"
					+ "       TEMP_A.TEMP_DATE,'";

		} else if ("week".equals(flag)) {
			if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
				endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'))B ON B.STATIS_DATE = C.TIME ";
				endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),T3.TEST_RESULT,TO_CHAR(T.CREATE_TIME, 'yyyy-MM-dd') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')) T "
						+ ")  D )B ON B.STATIS_DATE = C.TIME ";
			}

			totalSql = "SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,C.YEAR,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT"
					+ weekSql + totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,              C.TEMP_DATE,"
					+ "					              COALESCE(B.ACO_COUNT, 0) AS NG_COUNT,"
					+ "					              C.YEAR " + weekSql + accordSql + endString2;
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,TEMP_A.YEAR,'";
		} else if ("month".equals(flag)) {

			if (!StringUtils.isEmpty(beginDate) && !StringUtils.isEmpty(endDate)) {
				endString += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM') ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM'))B ON B.STATIS_DATE = C.TEMP_DATE ";
				endString2 += " GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM'),T3.TEST_RESULT ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM')) T "
						+ ")  D )B ON B.STATIS_DATE = C.TIME ";
			}
			totalSql = "SELECT C.TEMP_DATE AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT"
					+ monthSql + totalSql + endString;
			accordSql = "SELECT C.TIME AS STATIS_DATE,              C.TEMP_DATE,"
					+ "					              COALESCE(B.ACO_COUNT, 0) AS NG_COUNT " + monthSql + accordSql
					+ endString2;
			allSqlHead = "SELECT TEMP_A.STATIS_DATE,TEMP_A.TEMP_DATE,'";
		}

		// 获取是否 开关
		String tempSql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			tempSql = "CASE\r\n" + "		WHEN TEMP_B.TOTAL_COUNT = 0 THEN\r\n"
					+ "		NULL ELSE ( TEMP_A.NG_COUNT / TEMP_B.TOTAL_COUNT * 100 ) \r\n" + "	END AS BAD_RATE ";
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
				+ "       TEMP_B.TOTAL_COUNT, " + tempSql + " FROM ( " + accordSql + ")TEMP_A LEFT JOIN (" + totalSql
				+ ")TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE ORDER BY TEMP_A.TEMP_DATE ";
		List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(accuracySql);
		if ("week".equals(flag)) {
			if (dataList != null && dataList.size() > 0) {
				Map<String, Object> result = new HashMap<String, Object>();
//				for (int i = 0; i < dataList.size(); i++) {
//					Map map = dataList.get(i);
//					Date date = null;
//					date = sdf.parse(map.get("TEMP_DATE").toString());
//					cd.setTime(date);
//					int week = cd.get(Calendar.WEEK_OF_YEAR);
//					map.put("WEEK", week);
//				}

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
					IntSummaryStatistics sumcc = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("TOTAL_COUNT").toString())));
					IntSummaryStatistics sumaa = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("OK_COUNT").toString())));
					IntSummaryStatistics sumbb = slist.stream()
							.collect(Collectors.summarizingInt(e -> Integer.valueOf(e.get("NG_COUNT").toString())));
					nmap.put("STATIS_DATE", slist.get(0).get("WEEK"));// 统计日期
					nmap.put("TEMP_DATE", slist.get(0).get("TEMP_DATE"));// 临时日期，排序用
					nmap.put("TARGET_RATE", slist.get(0).get("TARGET_RATE"));// 目标不良率
					nmap.put("OK_COUNT", sumaa.getSum());// OK样本数
					nmap.put("NG_COUNT", sumbb.getSum());// NG样本数
					nmap.put("TOTAL_COUNT", sumcc.getSum());// 总批数
//					BigDecimal sumaCount = new BigDecimal(sumaa.getSum());
//					BigDecimal sumcCount = new BigDecimal(sumcc.getSum());
					// 修改 不应使用“ BigDecimal (double)”，使用 BigDecimal.valueOf(b);
					BigDecimal sumbCount = BigDecimal.valueOf(sumbb.getSum() * 100);
					BigDecimal sumcCount = BigDecimal.valueOf(sumcc.getSum());

					if (sumcc.getSum() * 100 != 0) {
						Double correctRate = sumbCount.divide(sumcCount, 2, BigDecimal.ROUND_HALF_UP).doubleValue();
						nmap.put("BAD_RATE", correctRate);// 样本不良率 correctRate * 100
					} else {
						nmap.put("BAD_RATE", 0);// 样本不良率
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
	 * 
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

	/**
	 * @Description: 获取FQC样本不良率报表数据(按筛选条件)
	 * @Param:modelAction
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2020-9-01 csj 创建方法
	 * @ChangeLog: 2021-4-28 xk oracle/pgsql SQL通用
	 */
	public static List<Map<String, Object>> getFqcBadSampleRateQuery(String dataAuth, String flag, String targetAccuracy, Map<String, String> queryParamMap){
 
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

		Long createTimeBeginParam = Convert.toLong(queryParamMap.get("createTimeBeginParam"));
		Long createTimeEndParam = Convert.toLong(queryParamMap.get("createTimeEndParam"));
		String custIdParam = queryParamMap.get("custId");
		String areaSnParam = queryParamMap.get("areaSn");
		String itemCodeParam = queryParamMap.get("itemCode");
		String itemModelParam = queryParamMap.get("itemModel");

		// 允收批数/拒收批数/让步接收批数/部分接收批数
		String accordSql = "SELECT D.*\r\n" + "                      FROM (SELECT *\r\n"
				+ "                               FROM (SELECT SUM(T3.ERROR_QTY) AS ACO_COUNT, T3.TEST_RESULT, ";

		// 所有检验批
		String totalSql = "SELECT SUM(T3.TEST_QTY) AS TOTAL_COUNT, ";

		String allSqlHead = "";

		// 查询条件
		if ("custCode".equals(flag)) {
			// 客户
			if (StrKit.isNotBlank(custIdParam)) {
				// 若客户不为空
				if (StrKit.isNotBlank(areaSnParam)) {
					totalSql += " T4.AREA_SN TEMP_CODE ";
					accordSql += " T4.AREA_SN TEMP_CODE ";
				} else if (StrKit.isNotBlank(itemCodeParam)) {
					totalSql += " T2.ITEM_CODE TEMP_CODE ";
					accordSql += " T2.ITEM_CODE TEMP_CODE ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					totalSql += " T10.ITEM_MODEL TEMP_CODE ";
					accordSql += " T10.ITEM_MODEL TEMP_CODE ";
				} else {
					totalSql += " TCC.CUSTOMER TEMP_CODE ";
					accordSql += " TCC.CUSTOMER TEMP_CODE ";
				}
			} else {
				// 若客户为空，则按供应商分组
				totalSql += " TCC.CUSTOMER TEMP_CODE ";
				accordSql += " TCC.CUSTOMER TEMP_CODE ";
			}
		} else if ("itemCode".equals(flag)) {
			// 物料料号
			if (StrKit.isNotBlank(itemCodeParam)) {
				// 若物料料号不为空
				if (StrKit.isNotBlank(areaSnParam)) {
					totalSql += " T4.AREA_SN TEMP_CODE ";
					accordSql += " T4.AREA_SN TEMP_CODE ";
				} else if (StrKit.isNotBlank(custIdParam)) {
					totalSql += " TCC.CUSTOMER TEMP_CODE ";
					accordSql += " TCC.CUSTOMER TEMP_CODE ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					totalSql += " T10.ITEM_MODEL TEMP_CODE ";
					accordSql += " T10.ITEM_MODEL TEMP_CODE ";
				} else {
					totalSql += " T2.ITEM_CODE TEMP_CODE ";
					accordSql += " T2.ITEM_CODE TEMP_CODE ";
				}
			} else {
				// 若物料料号为空，则按物料料号分组
				totalSql += " T2.ITEM_CODE TEMP_CODE ";
				accordSql += " T2.ITEM_CODE TEMP_CODE ";
			}
		} else if ("areaSn".equals(flag)) {
			// 线别
			if (StrKit.isNotBlank(areaSnParam)) {
				// 若线别不为空
				if (StrKit.isNotBlank(itemCodeParam)) {
					totalSql += " T2.ITEM_CODE TEMP_CODE ";
					accordSql += " T2.ITEM_CODE TEMP_CODE ";
				} else if (StrKit.isNotBlank(custIdParam)) {
					totalSql += " TCC.CUSTOMER TEMP_CODE ";
					accordSql += " TCC.CUSTOMER TEMP_CODE ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					totalSql += " T10.ITEM_MODEL TEMP_CODE ";
					accordSql += " T10.ITEM_MODEL TEMP_CODE ";
				} else {
					totalSql += " T4.AREA_SN TEMP_CODE ";
					accordSql += " T4.AREA_SN TEMP_CODE ";
				}
			} else {
				// 若线别为空，则按线别分组
				totalSql += " T4.AREA_SN TEMP_CODE ";
				accordSql += " T4.AREA_SN TEMP_CODE ";
			}
		} else if ("itemModel".equals(flag)) {
			// 机型
			if (StrKit.isNotBlank(itemModelParam)) {
				// 若机型不为空
				if (StrKit.isNotBlank(itemCodeParam)) {
					totalSql += " T2.ITEM_CODE TEMP_CODE ";
					accordSql += " T2.ITEM_CODE TEMP_CODE ";
				} else if (StrKit.isNotBlank(custIdParam)) {
					totalSql += " TCC.CUSTOMER TEMP_CODE ";
					accordSql += " TCC.CUSTOMER TEMP_CODE ";
				} else if (StrKit.isNotBlank(areaSnParam)) {
					totalSql += " T4.AREA_SN TEMP_CODE ";
					accordSql += " T4.AREA_SN TEMP_CODE ";
				} else {
					totalSql += " T10.ITEM_MODEL TEMP_CODE ";
					accordSql += " T10.ITEM_MODEL TEMP_CODE ";
				}
			} else {
				// 若机型为空，则按机型分组
				totalSql += " T10.ITEM_MODEL TEMP_CODE ";
				accordSql += " T10.ITEM_MODEL TEMP_CODE ";
			}
		}
		totalSql += "FROM T_QM_INSPECT_PARENT_INFO T3\r\n" + "					LEFT JOIN T_QM_INSPECT_INFO T\r\n"
				+ "					  ON T.ID=T3.DOC_ID\r\n" + "					 AND T.DATA_AUTH=T3.DATA_AUTH";
		accordSql += "FROM T_QM_INSPECT_PARENT_INFO T3\r\n" + "					LEFT JOIN T_QM_INSPECT_INFO T\r\n"
				+ "					  ON T.ID=T3.DOC_ID\r\n" + "					 AND T.DATA_AUTH=T3.DATA_AUTH";
		totalSql += " LEFT JOIN T_CO_ITEM T2\r\n" + "    ON T.ITEM_CODE_ID = T2.ID\r\n"
				+ "  LEFT JOIN T_CO_ITEM_EXTEND T10 ON T2.ID = T10.ITEM_ID "
			
				+ "  LEFT JOIN T_CO_CUSTOMER TCC ON TCC.ID = T.CUST_ID \r\n"
				+ " LEFT JOIN T_PM_MO_BASE T5\r\n"
				+ "    ON T.CONNECT_DOC = T5.MO_NUMBER\r\n" + "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T5.AREA_ID = T4.ID\r\n"
				+ " WHERE 1=1 \r\n"
				+ "   AND T.STATUS = '5' AND T.TEST_STEP = '2' \r\n" + "   AND T.CREATE_TIME IS NOT NULL ";

		accordSql += " LEFT JOIN T_CO_ITEM T2\r\n" + "       ON T.ITEM_CODE_ID = T2.ID\r\n"
				+ "  LEFT JOIN T_CO_ITEM_EXTEND T10 ON T2.ID = T10.ITEM_ID "
				+ "  LEFT JOIN T_CO_CUSTOMER TCC ON TCC.ID = T.CUST_ID \r\n"
				+ " LEFT JOIN T_PM_MO_BASE T5\r\n"
				+ "    ON T.CONNECT_DOC = T5.MO_NUMBER\r\n" + "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T5.AREA_ID = T4.ID\r\n"
				+ "    WHERE T3.TEST_RESULT IN ('2') AND T.STATUS = '5' AND T.TEST_STEP = '2'\r\n"
				+ "      AND T.CREATE_TIME IS NOT NULL ";

		String endString = "";
		String endString2 = "";

		if (StrKit.isNotBlank(itemCodeParam)) {
			totalSql += " AND T5.MODEL_CODE_ID = :ITEM_CODE ";
			accordSql += " AND T5.MODEL_CODE_ID = :ITEM_CODE_ACO ";
			dataMap.put("ITEM_CODE", itemCodeParam);
			dataMap.put("ITEM_CODE_ACO", itemCodeParam);
		}

		if (StrKit.isNotBlank(custIdParam)) {
			totalSql += " AND T.CUST_ID = :CUST_CODE ";
			accordSql += " AND T.CUST_ID = :CUST_CODE_ACO ";
			dataMap.put("CUST_CODE", custIdParam);
			dataMap.put("CUST_CODE_ACO", custIdParam);
		}

		if (StrKit.isNotBlank(areaSnParam)) {
			totalSql += " AND T.AREA_SN = :AREA_SN ";
			accordSql += " AND T.AREA_SN = :AREA_SN_ACO ";
			dataMap.put("AREA_SN", areaSnParam);
			dataMap.put("AREA_SN_ACO", areaSnParam);
		}

		if (StrKit.isNotBlank(itemModelParam)) {
			//totalSql += " AND T10.ITEM_MODEL = :ITEM_MODEL ";
			//accordSql += " AND T10.ITEM_MODEL = :ITEM_MODEL_ACO ";
			//改like
			totalSql += " AND T10.ITEM_MODEL like '%' || :ITEM_MODEL || '%' ";
			accordSql += " AND T10.ITEM_MODEL  like '%' || :ITEM_MODEL_ACO || '%' ";
			dataMap.put("ITEM_MODEL", itemModelParam);
			dataMap.put("ITEM_MODEL_ACO", itemModelParam);
		}

		if (StrKit.isNotBlank(createTimeBeginParam)) {
			String createTimeBeginParamStr = sdf.format(new Date(createTimeBeginParam));
			String createTimeEndParamStr = sdf.format(new Date(createTimeEndParam));
			totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd') + 1 ";
			dataMap.put("BEGIN_DATE", createTimeBeginParamStr);
			dataMap.put("END_DATE", createTimeEndParamStr);
			accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd') + 1 ";
			dataMap.put("BEGIN_DATE_ACO", createTimeBeginParamStr);
			dataMap.put("END_DATE_ACO", createTimeEndParamStr);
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
		if ("custCode".equals(flag)) {
			// 客户
			if (StrKit.isNotBlank(custIdParam)) {
				// 若客户不为空
				if (StrKit.isNotBlank(areaSnParam)) {
					endString += " GROUP BY T4.AREA_SN ORDER BY T4.AREA_SN)B ";
					endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
				} else if (StrKit.isNotBlank(itemCodeParam)) {
					endString += " GROUP BY T2.ITEM_CODE ORDER BY T2.ITEM_CODE)B ";
					endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					endString += " GROUP BY T10.ITEM_MODEL ORDER BY T10.ITEM_MODEL)B ";
					endString2 += " GROUP BY T10.ITEM_MODEL,T3.TEST_RESULT ORDER BY T10.ITEM_MODEL) T ";
				} else {
					endString += " GROUP BY TCC.CUSTOMER ORDER BY T.CUST_ID)B ";
					endString2 += " GROUP BY TCC.CUSTOMER,T3.TEST_RESULT ORDER BY T.CUST_ID) T ";
				}
			} else {
				// 若客户为空，则按客户分组
				endString += " GROUP BY TCC.CUSTOMER ORDER BY TCC.CUSTOMER)B ";
				endString2 += " GROUP BY TCC.CUSTOMER,T3.TEST_RESULT ORDER BY TCC.CUSTOMER) T ";
			}
		} else if ("areaSn".equals(flag)) {
			// 线别
			if (StrKit.isNotBlank(areaSnParam)) {
				// 若线别不为空
				if (StrKit.isNotBlank(itemCodeParam)) {
					endString += " GROUP BY T2.ITEM_CODE ORDER BY T2.ITEM_CODE)B ";
					endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
				} else if (StrKit.isNotBlank(custIdParam)) {
					endString += " GROUP BY TCC.CUSTOMER ORDER BY TCC.CUSTOMER)B ";
					endString2 += " GROUP BY TCC.CUSTOMER,T3.TEST_RESULT ORDER BY TCC.CUSTOMER) T ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					endString += " GROUP BY T10.ITEM_MODEL ORDER BY T10.ITEM_MODEL)B ";
					endString2 += " GROUP BY T10.ITEM_MODEL,T3.TEST_RESULT ORDER BY T10.ITEM_MODEL) T ";
				} else {
					endString += " GROUP BY T4.AREA_SN ORDER BY T4.AREA_SN)B ";
					endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
				}
			} else {
				// 若线别为空，则按线别分组
				endString += " GROUP BY T4.AREA_SN ORDER BY T4.AREA_SN)B ";
				endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
			}
		} else if ("itemCode".equals(flag)) {
			// 机种
			if (StrKit.isNotBlank(itemCodeParam)) {
				// 若机种不为空
				if (StrKit.isNotBlank(areaSnParam)) {
					endString += " GROUP BY T4.AREA_SN ORDER BY T4.AREA_SN)B ";
					endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
				} else if (StrKit.isNotBlank(custIdParam)) {
					endString += " GROUP BY TCC.CUSTOMER ORDER BY TCC.CUSTOMER)B ";
					endString2 += " GROUP BY TCC.CUSTOMER,T3.TEST_RESULT ORDER BY TCC.CUSTOMER) T ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					endString += " GROUP BY T10.ITEM_MODEL ORDER BY T10.ITEM_MODEL)B ";
					endString2 += " GROUP BY T10.ITEM_MODEL,T3.TEST_RESULT ORDER BY T10.ITEM_MODEL) T ";
				} else {
					endString += " GROUP BY T2.ITEM_CODE ORDER BY T2.ITEM_CODE)B ";
					endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
				}
			} else {
				// 若机种为空，则按机种分组
				endString += " GROUP BY T2.ITEM_CODE ORDER BY T2.ITEM_CODE)B ";
				endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
			}
		} else if ("itemModel".equals(flag)) {
			// 机型
			if (StrKit.isNotBlank(itemModelParam)) {
				// 若机型不为空
				if (StrKit.isNotBlank(itemCodeParam)) {
					endString += " GROUP BY T2.ITEM_CODE ORDER BY T2.ITEM_CODE)B ";
					endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
				} else if (StrKit.isNotBlank(custIdParam)) {
					endString += " GROUP BY TCC.CUSTOMER ORDER BY TCC.CUSTOMER)B ";
					endString2 += " GROUP BY TCC.CUSTOMER,T3.TEST_RESULT ORDER BY TCC.CUSTOMER) T ";
				} else if (StrKit.isNotBlank(areaSnParam)) {
					endString += " GROUP BY T4.AREA_SN ORDER BY T4.AREA_SN)B ";
					endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
				} else {
					endString += " GROUP BY T10.ITEM_MODEL ORDER BY T10.ITEM_MODEL)B ";
					endString2 += " GROUP BY T10.ITEM_MODEL,T3.TEST_RESULT ORDER BY T10.ITEM_MODEL) T ";
				}
			} else {
				// 若机型为空，则按机型分组
				endString += " GROUP BY T10.ITEM_MODEL ORDER BY T10.ITEM_MODEL)B ";
				endString2 += " GROUP BY T10.ITEM_MODEL,T3.TEST_RESULT ORDER BY T10.ITEM_MODEL) T ";
			}
		}
		endString2 += ")  D )B ";

		totalSql = "SELECT B.TEMP_CODE,COALESCE(B.TOTAL_COUNT,0) AS TOTAL_COUNT FROM (" + totalSql + endString;
		accordSql = "SELECT B.TEMP_CODE,\r\n" + "               COALESCE(B.ACO_COUNT, 0) AS NG_COUNT FROM (\r\n" + accordSql
				+ endString2;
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
				+ ")TEMP_B  ON TEMP_A.TEMP_CODE = TEMP_B.TEMP_CODE WHERE TEMP_A.TEMP_CODE IS NOT NULL\r\n"
				+ "   AND TEMP_A.TEMP_CODE IS NOT NULL\r\n" + " ORDER BY TEMP_A.TEMP_CODE";
		logger.error("====================accuracySql:" + accuracySql);
		logger.error("====================dataMap:" + dataMap);
		List<Map<String, Object>> dataList = daoSupport.queryForMapList(accuracySql, dataMap);
		
		return daoSupport.convertMapKey(dataList, MapKeyCaseType.UPPER);
	}
}
