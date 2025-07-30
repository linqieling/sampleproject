package moredev.datacenter.quality.dao;

import com.alibaba.druid.util.StringUtils;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年3月7日 上午10:10:50
 * @description IQC样本不良数据分析公共类
 */
public class GetIqcBadDataDao {
	/**
	 * 
	 * @Title: getIqcBadDataAnalysis 
	 * @author cgc
	 * @date 2023年3月7日上午10:10:50
	 * @Description:IQC样本不良数据分析数据获取
	 */
	public static List<Map<String, Object>> getIqcBadDataAnalysis(String itemCodeIds, String supplierIds,String itemGenres, String beginDate, String endDate,String dataAuth,String userId,Pager pager){
		String sqlLanguage = ServiceFacade.getDaoSupport().getDbType().getName();
		String accordSql ="";
		String totalSql="";
		String where = "";
		String newTotal="";
		String errorCodeSql="";
		// 2024/08/06 lj #39645 不良代码重新计算  
		if ("pg".equals(sqlLanguage)) {
		accordSql = "SELECT\r\n" + 
					"	A.DOC_ID,\r\n" + 
					"	COALESCE( A.ERROR_CODE, ' ' ) ERROR_CODE,\r\n" + 
					"	SUM( COALESCE( A.ERROR_QTY, 0 ) ) AS ERROR_NUM,\r\n" + 
					"	A.DATA_AUTH \r\n" +
					"FROM\r\n" + 
					"	T_QM_INSPECT_ITEM_INFO A\r\n" + 
					"	LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.ID\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"	LEFT JOIN T_CO_ITEM_EXTEND T3 ON T2.ID = T3.ITEM_ID\r\n" + 
					"WHERE\r\n" + 
					"	A.TEST_RESULT = '2' \r\n" + 
					"	AND A.ERROR_CODE IS NOT NULL \r\n" + 
					"	AND T.STATUS IN ( '5', '7','9' ) \r\n" + 
					"	AND T.TEST_STEP = '1' \r\n" + 
					"	AND T.CREATE_TIME IS NOT NULL";
			 totalSql = "SELECT\r\n" + 
					"	T.DOC_NO,\r\n" + 
					"	T.STATUS,\r\n" + 
					"	T4.VALUE STATUS_NAME,\r\n" + 
					"	T.TEST_RESULT,\r\n" + 
					"	T5.VALUE REVIEW_RESULT_NAME,\r\n" + 
					"	T.ITEM_CODE_ID,\r\n" + 
					"	T2.ITEM_CODE,"+
					"	T.REAL_QTY AS TOTAL_COUNT,\r\n" + 
//					"	T6.ACO_COUNT,\r\n" +
					"	T.ERROR_QTY AS ACO_COUNT,\r\n"+
					"	T.DATA_AUTH,\r\n" + 
					"	T8.NAME DATA_AUTH_NAME \r\n"  +
					"FROM\r\n" + 
					"	T_QM_INSPECT_INFO T\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"	LEFT JOIN T_CO_ITEM_EXTEND T3 ON T3.ITEM_ID = T2.ID\r\n" + 
					"	LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE \r\n" + 
					"	AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"	LEFT JOIN SY_DICT_VAL T5 ON T.TEST_RESULT = T5.CODE \r\n" + 
					"	AND T5.DICT_CODE = 'TEST_RESULT'\r\n" + 
					"	LEFT JOIN SY_DEPT T8 ON T.DATA_AUTH = T8.ID\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"	SELECT\r\n" + 
					"		SUM( A.ERROR_QTY ) AS ACO_COUNT,\r\n" + 
					"		A.DOC_ID,\r\n" + 
					"		A.DATA_AUTH \r\n" + 
					"	FROM\r\n" + 
					"		T_QM_INSPECT_ITEM_INFO A \r\n" + 
					"	WHERE\r\n" + 
					"		A.TEST_RESULT = '2' \r\n" + 
					"	GROUP BY\r\n" + 
					"		A.DOC_ID,\r\n" + 
					"		A.DATA_AUTH \r\n" + 
					"	) T6 ON T.ID = T6.DOC_ID \r\n" + 
					"WHERE\r\n" + 
					"	T.STATUS IN ( '5', '7','9' ) \r\n" + 
					"	AND T.TEST_STEP = '1' \r\n" + 
					"	AND T.CREATE_TIME IS NOT NULL \r\n";
//					"	AND T6.ACO_COUNT IS NOT NULL";

			
			
			if (!StringUtils.isEmpty(itemCodeIds)) {
				accordSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds +"' ";
				totalSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds +"' ";
				where += " AND T.ITEM_CODE_ID = '" + itemCodeIds +"' ";
			}
				

			if (!StringUtils.isEmpty(supplierIds)) {
				accordSql += " AND T.SUPPLIER_ID = '"  + supplierIds + "' ";
				totalSql +=" AND T.SUPPLIER_ID = '"  + supplierIds + "' " ;
				where +=" AND T.SUPPLIER_ID = '"  + supplierIds + "' " ;
			}

			if (!StringUtils.isEmpty(itemGenres)) {
				accordSql += " AND T3.ITEM_GENRE = '" + itemGenres + "' ";
				totalSql += " AND T3.ITEM_GENRE = '" + itemGenres + "' ";
				where += " AND T3.ITEM_GENRE = '" + itemGenres + "' ";	
			}
			if (!StringUtils.isEmpty(dataAuth)) {
				accordSql += " AND T.DATA_AUTH = '" + dataAuth + "'";
				totalSql += " AND T.DATA_AUTH = '" + dataAuth + "'";
				where += " AND T.DATA_AUTH = '" + dataAuth + "'";
				
			} else {
				accordSql += " AND T.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '"+ userId +"') ";
				totalSql += " AND T.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '"+ userId +"') ";
				where += " AND T.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '"+ userId +"') ";
			}

			// 2024年2月19日 ztf 增加 + INTERVAL '23:59:59' HOUR TO SECOND
			if (beginDate != null && endDate != null) {
				accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE('"+ beginDate +"','yyyy-MM-dd') AND (TO_DATE('"+ endDate +"','yyyy-MM-dd')+ INTERVAL '23:59:59' HOUR TO SECOND)";
				totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE('"+ beginDate +"','yyyy-MM-dd') AND (TO_DATE('"+ endDate +"','yyyy-MM-dd')+ INTERVAL '23:59:59' HOUR TO SECOND)";
				where += " AND T.CREATE_TIME BETWEEN TO_DATE('"+ beginDate +"','yyyy-MM-dd') AND (TO_DATE('"+ endDate +"','yyyy-MM-dd')+ INTERVAL '23:59:59' HOUR TO SECOND)";
			}
			accordSql += "GROUP BY A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH ";
			//分组字段   日、周、月
//					if("week".equals(dateType)) {
//						accordSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH ";
//						//totalSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')";
//					}else if("month".equals(dateType)) {
//						accordSql +="GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM'),A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH  ";
//						//totalSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM')";
//					}else {
//						accordSql +="GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH  ";
//						//totalSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')";
//					}
					
			 newTotal = "SELECT \r\n" + 
					"    SSS.*, \r\n" + 
					"    BBB.ERROR_CODE, \r\n" + 
					"    BBB.ERROR_NUM\r\n" + 
					"FROM \r\n" + 
					"    (\r\n" + 
					"        SELECT \r\n" + 
					"            T.DOC_NO, \r\n" + 
					"            T.STATUS, \r\n" + 
					"            T4.VALUE AS STATUS_NAME, \r\n" + 
					"            T.TEST_RESULT, \r\n" + 
					"            T5.VALUE AS REVIEW_RESULT_NAME, \r\n" + 
					"            T2.ITEM_CODE, \r\n" + 
					"            T.REAL_QTY AS TOTAL_COUNT, \r\n" + 
//					"            T6.ACO_COUNT, \r\n" +
					"            T.ERROR_QTY AS ACO_COUNT,\r\n" +
					"            T.DATA_AUTH, \r\n" + 
					"            T8.NAME AS DATA_AUTH_NAME\r\n" + 
					"        FROM \r\n" + 
					"            T_QM_INSPECT_INFO T\r\n" + 
					"            LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"            LEFT JOIN T_CO_ITEM_EXTEND T3 ON T3.ITEM_ID = T2.ID\r\n" + 
					"            LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"            LEFT JOIN SY_DICT_VAL T5 ON T.TEST_RESULT = T5.CODE AND T5.DICT_CODE = 'TEST_RESULT'\r\n" + 
					"            LEFT JOIN SY_DEPT T8 ON T.DATA_AUTH = T8.ID\r\n" + 
					"            LEFT JOIN (\r\n" + 
					"                SELECT \r\n" + 
					"                    SUM(A.ERROR_QTY) AS ACO_COUNT,\r\n" + 
					"                    A.DOC_ID,\r\n" + 
					"                    A.DATA_AUTH \r\n" + 
					"                FROM \r\n" + 
					"                    T_QM_INSPECT_ITEM_INFO A \r\n" + 
					"                WHERE \r\n" + 
					"                    A.TEST_RESULT = '2' \r\n" + 
					"                GROUP BY \r\n" + 
					"                    A.DOC_ID,\r\n" + 
					"                    A.DATA_AUTH\r\n" + 
					"            ) T6 ON T.ID = T6.DOC_ID \r\n" + 
					"        WHERE \r\n" + 
					"            T.STATUS IN ('5', '7', '9') \r\n" + 
					"            AND T.TEST_STEP = '1' \r\n" + 
					"            AND T.CREATE_TIME IS NOT NULL \r\n" + 
//					"            AND T6.ACO_COUNT IS NOT NULL "+
					where + 
					" 	 )SSS\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"SELECT A\n" +
					 "\t.DATA_AUTH,\n" +
					 "\tT.DOC_NO,\n" +
					 "\tstring_agg ( A.ERROR_CODE, ',' ) AS ERROR_CODE,\n" +
					 "\t0 AS ERROR_NUM \n" +
					 "FROM\n" +
					 "\tT_QM_INSPECT_ITEM_INFO\n" +
					 "\tA LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.\n" +
					 "\tID LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.\n" +
					 "\tID LEFT JOIN T_CO_ITEM_EXTEND T3 ON T2.ID = T3.ITEM_ID \n" +
					 "WHERE\n" +
					 "\tA.TEST_RESULT = '2' \n" +
					 "\tAND A.ERROR_CODE IS NOT NULL \n" +
					 "\tAND T.STATUS IN ( '5', '7', '9' ) \n" +
					 "\tAND T.TEST_STEP = '1' \n" +
					 "\tAND T.CREATE_TIME IS NOT NULL " +
					where + 
					"	GROUP BY\n" +
					 "\tA.DATA_AUTH,\n" +
					 "\tT.DOC_NO\r\n" +
					"    ) BBB ON SSS.DOC_NO = BBB.DOC_NO AND SSS.DATA_AUTH = BBB.DATA_AUTH";
		 errorCodeSql = "SELECT\n" +
						 "\tstring_agg ( A.ERROR_CODE, ',' ) AS ERROR_CODE \n" +
						 "FROM\n" +
						 "\tT_QM_INSPECT_ITEM_INFO\n" +
						 "\tA LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.\n" +
						 "\tID LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.\n" +
						 "\tID LEFT JOIN T_CO_ITEM_EXTEND T3 ON T2.ID = T3.ITEM_ID \n" +
						 "WHERE\n" +
						 "\tA.TEST_RESULT = '2' \n" +
						 "\tAND A.ERROR_CODE IS NOT NULL \n" +
						 "\tAND T.STATUS IN ( '5', '7', '9' ) \n" +
						 "\tAND T.TEST_STEP = '1' \n" +
						 "\tAND T.CREATE_TIME IS NOT NULL " +
					where;
		}
		else {
			 accordSql = "SELECT\r\n" + 
					"	A.DOC_ID,\r\n" + 
					"	COALESCE( A.ERROR_CODE, ' ' ) ERROR_CODE,\r\n" + 
					"	SUM( COALESCE( A.ERROR_QTY, 0 ) ) AS ERROR_NUM,\r\n" + 
					"	A.DATA_AUTH \r\n" +
					"FROM\r\n" + 
					"	T_QM_INSPECT_ITEM_INFO A\r\n" + 
					"	LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.ID\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"	LEFT JOIN T_CO_ITEM_EXTEND T3 ON T2.ID = T3.ITEM_ID\r\n" + 
					"WHERE\r\n" + 
					"	A.TEST_RESULT = '2' \r\n" + 
					"	AND A.ERROR_CODE IS NOT NULL \r\n" + 
					"	AND T.STATUS IN ( '5', '7','9' ) \r\n" + 
					"	AND T.TEST_STEP = '1' \r\n" + 
					"	AND T.CREATE_TIME IS NOT NULL";
			totalSql = "SELECT\r\n" + 
					"	T.DOC_NO,\r\n" + 
					"	T.STATUS,\r\n" + 
					"	T4.VALUE STATUS_NAME,\r\n" + 
					"	T.TEST_RESULT,\r\n" + 
					"	T5.VALUE REVIEW_RESULT_NAME,\r\n" + 
					"	T.ITEM_CODE_ID,\r\n" + 
					"	T2.ITEM_CODE,"+
					"	T.REAL_QTY AS TOTAL_COUNT,\r\n" + 
//					"	T6.ACO_COUNT,\r\n" +
					"	T.ERROR_QTY AS ACO_COUNT,\r\n" +
					"	T.DATA_AUTH,\r\n" + 
					"	T8.NAME DATA_AUTH_NAME \r\n"  +
					"FROM\r\n" + 
					"	T_QM_INSPECT_INFO T\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"	LEFT JOIN T_CO_ITEM_EXTEND T3 ON T3.ITEM_ID = T2.ID\r\n" + 
					"	LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE \r\n" + 
					"	AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"	LEFT JOIN SY_DICT_VAL T5 ON T.TEST_RESULT = T5.CODE \r\n" + 
					"	AND T5.DICT_CODE = 'TEST_RESULT'\r\n" + 
					"	LEFT JOIN SY_DEPT T8 ON T.DATA_AUTH = T8.ID\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"	SELECT\r\n" + 
					"		SUM( A.ERROR_QTY ) AS ACO_COUNT,\r\n" + 
					"		A.DOC_ID,\r\n" + 
					"		A.DATA_AUTH \r\n" + 
					"	FROM\r\n" + 
					"		T_QM_INSPECT_ITEM_INFO A \r\n" + 
					"	WHERE\r\n" + 
					"		A.TEST_RESULT = '2' \r\n" + 
					"	GROUP BY\r\n" + 
					"		A.DOC_ID,\r\n" + 
					"		A.DATA_AUTH \r\n" + 
					"	) T6 ON T.ID = T6.DOC_ID \r\n" + 
					"WHERE\r\n" + 
					"	T.STATUS IN ( '5', '7','9' ) \r\n" + 
					"	AND T.TEST_STEP = '1' \r\n" + 
					"	AND T.CREATE_TIME IS NOT NULL \r\n";
//					"	AND T6.ACO_COUNT IS NOT NULL";

			
			
			if (!StringUtils.isEmpty(itemCodeIds)) {
				accordSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds +"' ";
				totalSql += " AND T.ITEM_CODE_ID = '" + itemCodeIds +"' ";
				where += " AND T.ITEM_CODE_ID = '" + itemCodeIds +"' ";
			}
				

			if (!StringUtils.isEmpty(supplierIds)) {
				accordSql += " AND T.SUPPLIER_ID = '"  + supplierIds + "' ";
				totalSql +=" AND T.SUPPLIER_ID = '"  + supplierIds + "' " ;
				where +=" AND T.SUPPLIER_ID = '"  + supplierIds + "' " ;
			}

			if (!StringUtils.isEmpty(itemGenres)) {
				accordSql += " AND T3.ITEM_GENRE = '" + itemGenres + "' ";
				totalSql += " AND T3.ITEM_GENRE = '" + itemGenres + "' ";
				where += " AND T3.ITEM_GENRE = '" + itemGenres + "' ";	
			}
			if (!StringUtils.isEmpty(dataAuth)) {
				accordSql += " AND T.DATA_AUTH = '" + dataAuth + "'";
				totalSql += " AND T.DATA_AUTH = '" + dataAuth + "'";
				where += " AND T.DATA_AUTH = '" + dataAuth + "'";
				
			} else {
				accordSql += " AND T.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '"+ userId +"') ";
				totalSql += " AND T.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '"+ userId +"') ";
				where += " AND T.DATA_AUTH IN ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = '"+ userId +"') ";
			}

			if (beginDate != null && endDate != null) {
				accordSql += " AND T.CREATE_TIME BETWEEN TO_DATE('"+ beginDate +"','yyyy-MM-dd') AND (TO_DATE('"+ endDate +"','yyyy-MM-dd')+ INTERVAL '23:59:59' HOUR TO SECOND)";
				totalSql += " AND T.CREATE_TIME BETWEEN TO_DATE('"+ beginDate +"','yyyy-MM-dd') AND (TO_DATE('"+ endDate +"','yyyy-MM-dd')+ INTERVAL '23:59:59' HOUR TO SECOND)";
				where += " AND T.CREATE_TIME BETWEEN TO_DATE('"+ beginDate +"','yyyy-MM-dd') AND (TO_DATE('"+ endDate +"','yyyy-MM-dd')+ INTERVAL '23:59:59' HOUR TO SECOND)";
			}
			accordSql += "GROUP BY A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH ";
			//分组字段   日、周、月
//					if("week".equals(dateType)) {
//						accordSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH ";
//						//totalSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')";
//					}else if("month".equals(dateType)) {
//						accordSql +="GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM'),A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH  ";
//						//totalSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM')";
//					}else {
//						accordSql +="GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd'),A.DOC_ID, A.ERROR_CODE, A.DATA_AUTH  ";
//						//totalSql += "GROUP BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd')";
//					}
					
			 newTotal = "SELECT SSS.*,BBB.ERROR_CODE,BBB.ERROR_NUM FROM\r\n" + 
					"(SELECT\r\n" + 
					"	T.DOC_NO,\r\n" + 
					"	T.STATUS,\r\n" + 
					"	T4.VALUE STATUS_NAME,\r\n" + 
					"	T.TEST_RESULT,\r\n" + 
					"	T5.VALUE REVIEW_RESULT_NAME,\r\n" + 
					"	T2.ITEM_CODE,\r\n" + 
					"	T.REAL_QTY AS TOTAL_COUNT,\r\n" + 
//					"	T6.ACO_COUNT,\r\n" +
					"	T.ERROR_QTY AS ACO_COUNT,\r\n" +
					"	T.DATA_AUTH,\r\n" + 
					"	T8.NAME DATA_AUTH_NAME \r\n" + 
					"FROM\r\n" + 
					"	T_QM_INSPECT_INFO T\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"	LEFT JOIN T_CO_ITEM_EXTEND T3 ON T3.ITEM_ID = T2.ID\r\n" + 
					"	LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE \r\n" + 
					"	AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"	LEFT JOIN SY_DICT_VAL T5 ON T.TEST_RESULT = T5.CODE \r\n" + 
					"	AND T5.DICT_CODE = 'TEST_RESULT'\r\n" + 
					"	LEFT JOIN SY_DEPT T8 ON T.DATA_AUTH = T8.ID\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"	SELECT\r\n" + 
					"		SUM( A.ERROR_QTY ) AS ACO_COUNT,\r\n" + 
					"		A.DOC_ID,\r\n" + 
					"		A.DATA_AUTH \r\n" + 
					"	FROM\r\n" + 
					"		T_QM_INSPECT_ITEM_INFO A \r\n" + 
					"	WHERE\r\n" + 
					"		A.TEST_RESULT = '2' \r\n" + 
					"	GROUP BY\r\n" + 
					"		A.DOC_ID,\r\n" + 
					"		A.DATA_AUTH \r\n" + 
					"	) T6 ON T.ID = T6.DOC_ID \r\n" + 
					"WHERE\r\n" + 
					"	T.STATUS IN ( '5', '7' ,'9') \r\n" + 
					"	AND T.TEST_STEP = '1' \r\n" + 
					"	AND T.CREATE_TIME IS NOT NULL \r\n" + 
//					"	AND T6.ACO_COUNT IS NOT NULL \r\n" +
					where + 
					" 	 )SSS\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"	SELECT\n" +
					 "\tA.DATA_AUTH,\n" +
					 "\tT.DOC_NO,\n" +
					 "\tLISTAGG ( A.ERROR_CODE, ',' ) WITHIN GROUP ( ORDER BY A.ERROR_CODE ) AS ERROR_CODE,\n" +
					 "\t0 AS ERROR_NUM \n" +
					 "FROM\n" +
					 "\tT_QM_INSPECT_ITEM_INFO A\n" +
					 "\tLEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.ID\n" +
					 "\tLEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\n" +
					 "\tLEFT JOIN T_CO_ITEM_EXTEND T3 ON T2.ID = T3.ITEM_ID \n" +
					 "WHERE\n" +
					 "\tA.TEST_RESULT = '2' \n" +
					 "\tAND A.ERROR_CODE IS NOT NULL \n" +
					 "\tAND T.STATUS IN ( '5', '7', '9' ) \n" +
					 "\tAND T.TEST_STEP = '1' \n" +
					 "\tAND T.CREATE_TIME IS NOT NULL  \r\n" +
					where + 
					" GROUP BY\n" +
					 "\tA.DATA_AUTH,\n" +
					 "\tT.DOC_NO\n"+
					 "    ) BBB ON SSS.DOC_NO = BBB.DOC_NO AND SSS.DATA_AUTH = BBB.DATA_AUTH";
			 errorCodeSql = "SELECT\n" +
					 "\t LISTAGG(A.ERROR_CODE, ',') WITHIN GROUP (ORDER BY A.ERROR_CODE) AS ERROR_CODE \n" +
					 "FROM\n" +
					 "\tT_QM_INSPECT_ITEM_INFO\n" +
					 "\tA LEFT JOIN T_QM_INSPECT_INFO T ON A.DOC_ID = T.\n" +
					 "\tID LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.\n" +
					 "\tID LEFT JOIN T_CO_ITEM_EXTEND T3 ON T2.ID = T3.ITEM_ID \n" +
					 "WHERE\n" +
					 "\tA.TEST_RESULT = '2' \n" +
					 "\tAND A.ERROR_CODE IS NOT NULL \n" +
					 "\tAND T.STATUS IN ( '5', '7', '9' ) \n" +
					 "\tAND T.TEST_STEP = '1' \n" +
					 "\tAND T.CREATE_TIME IS NOT NULL  \r\n" +
					where ;
			
		}
		
	//	List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(totalSql);
		PagingResult<Map<String, Object>> pageForMapList = ServiceFacade.getDaoSupport().pageForMapList(totalSql, pager);

		List<Map<String, Object>> dataList2 = ServiceFacade.getDaoSupport().queryForMapList(accordSql);
		dataList2 = ServiceFacade.getDaoSupport().convertMapKey(dataList2, MapKeyCaseType.UPPER);

		List<Map<String, Object>> datListTotal = ServiceFacade.getDaoSupport().queryForMapList(newTotal);
		datListTotal = ServiceFacade.getDaoSupport().convertMapKey(datListTotal, MapKeyCaseType.UPPER);

		List<Map<String, Object>> datListError = ServiceFacade.getDaoSupport().queryForMapList(errorCodeSql);
		datListError = ServiceFacade.getDaoSupport().convertMapKey(datListError, MapKeyCaseType.UPPER);
		List<Map<String, Object>> tableList = new ArrayList<Map<String, Object>>();

		List<Map<String, Object>> dataList = pageForMapList.getItems();
		dataList = ServiceFacade.getDaoSupport().convertMapKey(dataList, MapKeyCaseType.UPPER);

		Map<String, Long> errorCodeMap = new HashMap<>();

		String errorCodes = String.valueOf(datListError.get(0).get("ERROR_CODE"));
		if (StrKit.isNotBlank(errorCodes)) {
			// 切割分组求和
			errorCodeMap = Arrays.stream(errorCodes.split(","))
					.collect(Collectors.groupingBy(e -> e, Collectors.counting()));
			// 重新赋值
			datListError = errorCodeMap.entrySet().stream()
					.map(entry -> {
						Map<String, Object> m = new HashMap<>();
						m.put("ERROR_CODE", entry.getKey());
						m.put("ERROR_NUM", entry.getValue());
						return m;
					})
					.collect(Collectors.toList());
		}

		for (Map<String, Object> map : dataList) {
			for (String errorCode : errorCodeMap.keySet()) {
				map.put(errorCode, 0);
			}
			String first = datListTotal.stream().filter(dat -> map.get("DOC_NO").equals(dat.get("DOC_NO"))
							&& map.get("DATA_AUTH").equals(dat.get("DATA_AUTH"))
							&& StrKit.isNotBlank(dat.get("ERROR_CODE")))
					.map(dat -> String.valueOf(dat.get("ERROR_CODE")))
					.findFirst().orElse(null);
			if (StrKit.isNotBlank(first)) {
				Map<String, Long> errorCodeMapTemp = Arrays.stream(first.split(","))
						.collect(Collectors.groupingBy(e -> e, Collectors.counting()));
				map.putAll(errorCodeMapTemp);
			}
			tableList.add(map);
		}

		List<Map<String, Object>> returnList = new ArrayList<Map<String, Object>>();
		Map<String, Object> tempMap = new HashMap<String, Object>();
		tempMap.put("INSPECT_INFO", dataList);
		tempMap.put("TOTAL_RECORD", pageForMapList.getTotalRecord());
		Map<String, Object> tempMap2 = new HashMap<String, Object>();
		tempMap2.put("ERROR_INFO", dataList2);
		Map<String, Object> tempMap3 = new HashMap<String, Object>();
		tempMap3.put("NEW_TOTAL", datListTotal);
		Map<String, Object> tempMap4 = new HashMap<String, Object>();
		tempMap4.put("TABLE_LIST", tableList);
		Map<String, Object> tempMap5 = new HashMap<String, Object>();
		tempMap5.put("ERROR_LIST", datListError);
		returnList.add(tempMap);
		returnList.add(tempMap2);
		returnList.add(tempMap3);
		returnList.add(tempMap4);
		returnList.add(tempMap5);
		return returnList;
	}
}
