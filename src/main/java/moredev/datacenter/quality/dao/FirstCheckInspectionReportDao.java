package moredev.datacenter.quality.dao;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 
 * @ClassName: FirstCheckInspectionReportDao
 * @Description: 首件检验报表
 * @author nyj
 * @date 2023-05-24 17:27:29
 */
@Component
public class FirstCheckInspectionReportDao {


	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

	/**
	 * @Description: 获取首件检验不合格率报表数据(按时间)
	 * @param dataAuth 组织机构
	 * @param flag 统计类型 日 周 月
	 * @param targetAccuracy 基线
	 * @return map
	 * @ChangeLog: 2022-6-29 hys 创建方法
	 */
	public List<Map<String, Object>> getFirstCheckNotGoodData(String dataAuth, String flag, String targetAccuracy, Map<String, String> queryParamMap) throws Exception {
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
		String itemCodeParam = queryParamMap.get("itemCode");
		String itemModelParam = queryParamMap.get("itemModel");
		String areaSnParam = queryParamMap.get("areaSn");

		// 允收批数/拒收批数/让步接收批数/部分接收批数
		String accordSql = "SELECT D.*\r\n" + "                      FROM (SELECT *\r\n"
				+ "                               FROM (SELECT COUNT(T3.PRO_SN) AS ACO_COUNT, T3.TEST_RESULT, ";

		// 所有检验批
		String totalSql = "SELECT SUM(A.QC_QTY) AS TOTAL_COUNT,\r\n" + 
				"			A.TEMP_CODE FROM (\r\n" + 
				"		SELECT\r\n" + 
				"			DISTINCT \r\n" + 
				"			T.DOC_NO,\r\n" + 
				"			T.QC_QTY, ";

		String allSqlHead = "";

		// 查询条件
		if ("itemCode".equals(flag)) {
			// 物料料号
			if (StrKit.isNotBlank(itemCodeParam)) {
				// 若物料料号不为空
				if (StrKit.isNotBlank(areaSnParam)) {
					totalSql += " T4.AREA_SN TEMP_CODE ";
					accordSql += " T4.AREA_SN TEMP_CODE ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					totalSql += " T.ITEM_MODEL TEMP_CODE ";
					accordSql += " T.ITEM_MODEL TEMP_CODE ";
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
				} else if (StrKit.isNotBlank(itemModelParam)) {
					totalSql += " T.ITEM_MODEL TEMP_CODE ";
					accordSql += " T.ITEM_MODEL TEMP_CODE ";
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
				} else if (StrKit.isNotBlank(areaSnParam)) {
					totalSql += " T4.AREA_SN TEMP_CODE ";
					accordSql += " T4.AREA_SN TEMP_CODE ";
				} else {
					totalSql += " T.ITEM_MODEL TEMP_CODE ";
					accordSql += " T.ITEM_MODEL TEMP_CODE ";
				}
			} else {
				// 若机型为空，则按机型分组
//				totalSql += " T8.ITEM_MODEL TEMP_CODE ";
//				accordSql += " T8.ITEM_MODEL TEMP_CODE ";
				totalSql += " T.ITEM_MODEL TEMP_CODE ";
				accordSql += " T.ITEM_MODEL TEMP_CODE ";
			}
		}
		totalSql += "FROM T_QM_FAI_SN_INFO T3\r\n" + "					LEFT JOIN T_QM_FAI_DOC_INFO T\r\n"
				+ "					  ON T.ID=T3.DOC_ID\r\n" + "					 AND T.DATA_AUTH=T3.DATA_AUTH";
		accordSql += "FROM T_QM_FAI_SN_INFO T3\r\n" + "					LEFT JOIN T_QM_FAI_DOC_INFO T\r\n"
				+ "					  ON T.ID=T3.DOC_ID\r\n" + "					 AND T.DATA_AUTH=T3.DATA_AUTH";
		totalSql += " LEFT JOIN T_CO_ITEM T2\r\n" + "    ON T.ITEM_CODE_ID = T2.ID\r\n"
				+ "   AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
				+ " LEFT JOIN T_PM_MO_BASE T7\r\n" + "       ON T7.MO_NUMBER = T.MO_NUMBER \r\n"
//				+ " LEFT JOIN T_CO_ITEM_EXTEND T8 ON T2.ID = T8.ITEM_ID "
//				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T.AREA_SN = T4.AREA_SN\r\n"
				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T.AREA_ID = T4.ID\r\n"
				+ "   AND T.DATA_AUTH = T4.DATA_AUTH" + " WHERE 1=1 \r\n"
				+ "   AND T.DOC_STATUS = '4'  \r\n" + "   AND T.CREATE_TIME IS NOT NULL ";

		accordSql += " LEFT JOIN T_CO_ITEM T2\r\n" + "       ON T.ITEM_CODE_ID = T2.ID\r\n"
				+ "      AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
				+ " LEFT JOIN T_PM_MO_BASE T7\r\n" + "       ON T7.MO_NUMBER = T.MO_NUMBER \r\n"
//				+ " LEFT JOIN T_CO_ITEM_EXTEND T8 ON T2.ID = T8.ITEM_ID "
//				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T.AREA_SN = T4.AREA_SN\r\n"
				+ "  LEFT JOIN T_CO_AREA T4\r\n" + "    ON T.AREA_ID = T4.ID\r\n"
				+ "   AND T.DATA_AUTH = T4.DATA_AUTH"
				+ "    WHERE T3.TEST_RESULT IN ('2') AND T.DOC_STATUS = '4' \r\n"
				+ "      AND T.CREATE_TIME IS NOT NULL ";

		String endString = "";
		String endString2 = "";

		if (StrKit.isNotBlank(itemCodeParam)) {
			totalSql += " AND T7.MODEL_CODE_ID = :ITEM_CODE ";
			accordSql += " AND T7.MODEL_CODE_ID = :ITEM_CODE_ACO ";
			dataMap.put("ITEM_CODE", itemCodeParam);
			dataMap.put("ITEM_CODE_ACO", itemCodeParam);
		}

		if (StrKit.isNotBlank(areaSnParam)) {
			totalSql += " AND T4.AREA_SN = :AREA_SN ";
			accordSql += " AND T4.AREA_SN = :AREA_SN_ACO ";
			dataMap.put("AREA_SN", areaSnParam);
			dataMap.put("AREA_SN_ACO", areaSnParam);
		}

		if (StrKit.isNotBlank(itemModelParam)) {
			totalSql += " AND T.ITEM_MODEL LIKE '%' || :ITEM_MODEL || '%' ";
			accordSql += " AND T.ITEM_MODEL LIKE '%' || :ITEM_MODEL_ACO || '%' ";
			dataMap.put("ITEM_MODEL", itemModelParam);
			dataMap.put("ITEM_MODEL_ACO", itemModelParam);
		}

		if (StrKit.isNotBlank(createTimeBeginParam)) {
			totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE,'yyyy-MM-dd') AND TO_DATE(:END_DATE,'yyyy-MM-dd') + 1 ";
			dataMap.put("BEGIN_DATE", createTimeBeginParam);
			dataMap.put("END_DATE", createTimeEndParam);

			accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd') + 1 ";
			dataMap.put("BEGIN_DATE_ACO", createTimeBeginParam);
			dataMap.put("END_DATE_ACO", createTimeEndParam);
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
		if ("areaSn".equals(flag)) {
			// 线别
			if (StrKit.isNotBlank(areaSnParam)) {
				// 若线别不为空
				if (StrKit.isNotBlank(itemCodeParam)) {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B  ";
					endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B ";
					endString2 += " GROUP BY T.ITEM_MODEL,T3.TEST_RESULT ORDER BY T.ITEM_MODEL) T ";
				} else {
					endString += ") A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B ";
					endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
				}
			} else {
				// 若线别为空，则按线别分组
				endString += " ) A GROUP BY\r\n" + 
						"			A.TEMP_CODE\r\n" + 
						"		ORDER BY\r\n" + 
						"			A.TEMP_CODE)B  ";
				endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
			}
		} else if ("itemCode".equals(flag)) {
			// 机种
			if (StrKit.isNotBlank(itemCodeParam)) {
				// 若机种不为空
				if (StrKit.isNotBlank(areaSnParam)) {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B  ";
					endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
				} else if (StrKit.isNotBlank(itemModelParam)) {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B  ";
					endString2 += " GROUP BY T.ITEM_MODEL,T3.TEST_RESULT ORDER BY T.ITEM_MODEL) T ";
				} else {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B ";
					endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
				}
			} else {
				// 若机种为空，则按机种分组
				endString += " ) A GROUP BY\r\n" + 
						"			A.TEMP_CODE\r\n" + 
						"		ORDER BY\r\n" + 
						"			A.TEMP_CODE)B  ";
				endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
			}
		} else if ("itemModel".equals(flag)) {
			// 机型
			if (StrKit.isNotBlank(itemModelParam)) {
				// 若机型不为空
				if (StrKit.isNotBlank(itemCodeParam)) {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B  ";
					endString2 += " GROUP BY T2.ITEM_CODE,T3.TEST_RESULT ORDER BY T2.ITEM_CODE) T ";
				} else if (StrKit.isNotBlank(areaSnParam)) {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B  ";
					endString2 += " GROUP BY T4.AREA_SN,T3.TEST_RESULT ORDER BY T4.AREA_SN) T ";
				} else {
					endString += " ) A GROUP BY\r\n" + 
							"			A.TEMP_CODE\r\n" + 
							"		ORDER BY\r\n" + 
							"			A.TEMP_CODE)B  ";
					endString2 += " GROUP BY T.ITEM_MODEL,T3.TEST_RESULT ORDER BY T.ITEM_MODEL) T ";
				}
			} else {
				// 若机型为空，则按机型分组
				endString += " ) A GROUP BY\r\n" + 
						"			A.TEMP_CODE\r\n" + 
						"		ORDER BY\r\n" + 
						"			A.TEMP_CODE)B  ";
				endString2 += " GROUP BY T.ITEM_MODEL,T3.TEST_RESULT ORDER BY T.ITEM_MODEL) T ";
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
		List<Map<String, Object>> dataList = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(accuracySql, dataMap));
		return dataList;
	}

	/**
	 * @Description: 获取FAI不良数据分布分析报表数据
	 * @Param:modelAction
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2020-9-01 csj 创建方法
	 */
	public static List<Map<String, Object>> getFaiBadDataAnalysis(String dataAuth, String flag, String targetAccuracy, Map<String, String> queryParamMap) throws Exception {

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
		String itemCodeParam = queryParamMap.get("itemCode");
		String itemModelParam = queryParamMap.get("itemModel");
		String areaSnParam = queryParamMap.get("areaSn");

		String accordSql = "SELECT T.DOC_NO,\r\n" + "       COALESCE(A.ERROR_CODE, ' ') ERROR_CODE,\r\n"
				+ "       COALESCE(COUNT(A.PRO_SN), 0) AS ERROR_NUM,A.DATA_AUTH \r\n"
				+ "  FROM T_QM_FAI_SN_ITEM A\r\n" + "  LEFT JOIN T_QM_FAI_DOC_INFO T\r\n"
				+ "    ON A.DOC_ID = T.ID\r\n" + "   AND A.DATA_AUTH = T.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_ITEM T2\r\n" + "    ON T.ITEM_CODE = T2.ITEM_CODE\r\n"
				+ "   AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
				+ "                                  LEFT JOIN T_CO_AREA T10\r\n"
				+ "                                    ON T.AREA_ID = T10.ID \r\n"
				+ "                                   AND T.DATA_AUTH = T10.DATA_AUTH\r\n"
				+ " LEFT JOIN T_PM_MO_BASE T7\r\n" + "       ON T7.MO_NUMBER = T.MO_NUMBER \r\n"
				+ " WHERE A.TEST_RESULT = '2'\r\n"
				+ "   AND A.ERROR_CODE IS NOT NULL\r\n"
				+ "   AND T.DOC_STATUS = '4'\r\n"  + "   AND T.CREATE_TIME IS NOT NULL";

		if (StrKit.isNotBlank(itemCodeParam)) {
			accordSql += " AND T7.MODEL_CODE_ID = :ITEM_CODE ";
			dataMap.put("ITEM_CODE", itemCodeParam);
		}
		if (StrKit.isNotBlank(areaSnParam)) {
			accordSql += " AND T10.AREA_SN = :AREA_SN ";
			dataMap.put("AREA_SN", areaSnParam);
		}
		if (StrKit.isNotBlank(itemModelParam)) {
			accordSql += " AND T.ITEM_MODEL LIKE '%' || :ITEM_MODEL || '%' ";
			dataMap.put("ITEM_MODEL", itemModelParam);
		}
		if (StrKit.isNotBlank(createTimeBeginParam)) {
			accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE(:BEGIN_DATE_ACO,'yyyy-MM-dd') AND TO_DATE(:END_DATE_ACO,'yyyy-MM-dd')+1 ";
			dataMap.put("BEGIN_DATE_ACO", createTimeBeginParam);
			dataMap.put("END_DATE_ACO", createTimeEndParam);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			accordSql += " AND T.DATA_AUTH =:DATA_AUTH_A ";
			dataMap.put("DATA_AUTH_A", dataAuth);
		} else {
			accordSql += " AND t.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID=:USER_ID_A )  ";
			dataMap.put("USER_ID_A", userPrincipal.getUserId());
		}

		accordSql += " GROUP BY T.DOC_NO, A.ERROR_CODE , A.DATA_AUTH ";
		List<Map<String, Object>> dataList2 = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(accordSql, dataMap));
		List<Map<String, Object>> returnList = new ArrayList<Map<String, Object>>();
		Map<String, Object> tempMap2 = new HashMap<String, Object>();
		tempMap2.put("ERROR_INFO", dataList2);
		returnList.add(tempMap2);
		return returnList;
	}
}