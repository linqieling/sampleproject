package moredev.datacenter.quality.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.datacenter.quality.model.vo.InspectInfoPassRateReport;

import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @ClassName: IQCReportDao
 * @Description: IQC检验批数据接口
 * @author wangxiang
 * @date 2023-02-02 11:27:29
 */
public class IQCReportDao {
	
	
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 
	 * @MethodName: getIqcPassRate
	 * @Description: IQC检验批合格率
	 * @author wangxiang
	 * @param itemCodeIds
	 * @param supplierIds
	 * @param itemGenres
	 * @param dateType
	 * @param endDate 
	 * @param beginDate 
	 * @return List<InspectInfoPassRateReport>
	 * @date 2023-02-02 11:33:17
	 */
	public static List<InspectInfoPassRateReport> getIqcPassRate(String itemCodeIds, String supplierIds,String itemGenres, String dateType, String beginDate, String endDate,String dataAuth) {
		
		List<Object> paramList = new ArrayList<Object>();
		StringBuffer countSql = new StringBuffer();
		countSql.append(" SELECT  MAX(T3.NAME) AS DATA_AUTH, COUNT ( CASE T.REVIEW_RESULT WHEN '5' THEN DOC_NO END ) AS TOTAL_COUNT, ");
		countSql.append(" COUNT ( CASE T.REVIEW_RESULT WHEN '1' THEN DOC_NO END ) AS CONCESSION_COUNT, ");
		countSql.append(" COUNT ( CASE T.REVIEW_RESULT WHEN '2' THEN DOC_NO END ) AS PART_COUNT, ");
		countSql.append(" COUNT ( CASE T.REVIEW_RESULT WHEN '3' THEN DOC_NO END ) AS REJECT_COUNT, ");
		countSql.append(" COUNT ( CASE T.REVIEW_RESULT WHEN '4' THEN DOC_NO END ) AS ACCEPT_COUNT, ");
		// 2024/07/29 lj #38876 统计由创建时间改为审核时间  
		//分组字段   日、周、月
		if("week".equals(dateType)) {
			countSql.append(" TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd') as STATIS_DATE  ");
		}else if("month".equals(dateType)) {
			countSql.append(" TO_CHAR(T.AUDIT_TIME,'yyyy-MM')  as STATIS_DATE ");
		}else {
			countSql.append(" TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd') as STATIS_DATE ");
		}
		
		//有评审的数据 
		countSql.append(" FROM  ( SELECT DATA_AUTH ,DOC_NO,REVIEW_RESULT,AUDIT_TIME,ITEM_CODE_ID,SUPPLIER_ID FROM  T_QM_INSPECT_INFO  ");
		countSql.append(" WHERE TEST_STEP='1' AND TEST_RESULT ='2' AND REVIEW_RESULT IN ('1','2','3') ");
		countSql.append(" UNION   ");
		//已审核,且OK的数据  为允许批数
		countSql.append(" SELECT DATA_AUTH ,DOC_NO, '4' AS REVIEW_RESULT,AUDIT_TIME,ITEM_CODE_ID,SUPPLIER_ID FROM  T_QM_INSPECT_INFO   ");
		countSql.append(" WHERE TEST_STEP='1' AND STATUS='5' AND TEST_RESULT ='1' ");
		countSql.append(" UNION   ");
		//已审核、批退和筛选完成 和为总批数
		countSql.append(" SELECT DATA_AUTH ,DOC_NO, '5' AS REVIEW_RESULT,AUDIT_TIME,ITEM_CODE_ID,SUPPLIER_ID FROM  T_QM_INSPECT_INFO   ");
		countSql.append(" WHERE TEST_STEP='1' AND STATUS IN ('5','7','9')   ");
		
		countSql.append( ") T");
		countSql.append(" LEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID  ");
		countSql.append(" LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID = T2.ITEM_ID ");
		countSql.append(" LEFT JOIN SY_DEPT T3 ON T.DATA_AUTH = T3.ID ");
		countSql.append(" WHERE 1=1 ");
		countSql.append(" AND T.DATA_AUTH = ? ");
		paramList.add(dataAuth);
		//where 过滤条件
		//筛选时间 begin
		if(StrKit.isNotBlank(beginDate)) {
			if(ServiceFacade.getDaoSupport().getDbType().getName().equals("oracle")){
				countSql.append(" AND  trunc(T.AUDIT_TIME) >= TO_DATE(? ,'yyyy-mm-dd')	");
			}else {
				countSql.append(" AND T.AUDIT_TIME >= TO_DATE(? ,'yyyy-mm-dd')	");
			}
			paramList.add(beginDate);
			
		}
		//筛选时间 end
		// 2024年2月19日 ztf 增加 + INTERVAL '23:59:59' HOUR TO SECOND
		if(StrKit.isNotBlank(endDate)) {
			if(ServiceFacade.getDaoSupport().getDbType().getName().equals("oracle")){
				countSql.append(" AND  trunc(T.AUDIT_TIME) <= TO_DATE(?,'yyyy-mm-dd')	+ INTERVAL '23:59:59' HOUR TO SECOND ");
			}else {
				countSql.append(" AND  T.AUDIT_TIME <= TO_DATE(?,'yyyy-mm-dd')	+ INTERVAL '23:59:59' HOUR TO SECOND ");
			}
			paramList.add(endDate);
		}
		//物料id
		if(StrKit.isNotBlank(itemCodeIds)) {
			countSql.append(" AND  T.ITEM_CODE_ID = ? ");
			paramList.add(itemCodeIds);
		}
		//供应商id
		if(StrKit.isNotBlank(supplierIds)) {
			countSql.append(" AND  T.SUPPLIER_ID = ? " );
			paramList.add(supplierIds);
		}
		//物料分组
		if(StrKit.isNotBlank(itemGenres)) {
			countSql.append(" AND  T2.ITEM_GENRE IN ( " );
			String[] itemGenre = itemGenres.split(",");
			for (int i = 0; i < itemGenre.length; i++) {
				if( i == itemGenre.length-1) {
					countSql.append(" ? ) ");
				}else {
					countSql.append(" ? ,");
				}
				paramList.add(itemGenre[i]);
			}
		}
		//分组字段   日、周、月
		if("week".equals(dateType)) {
			countSql.append(" GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd')  ");
			//countSql.append(" ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-iW')  DESC ");
		}else if("month".equals(dateType)) {
			countSql.append(" GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM')  ");
			//countSql.append(" ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM') DESC ");
		}else {
			countSql.append(" GROUP BY TO_CHAR(T.AUDIT_TIME,'yyyy-MM-dd')  ");
			//countSql.append(" ORDER BY TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd') DESC ");
		}
		
		return daoSupport.queryForBeanList(countSql.toString(),paramList.toArray(),InspectInfoPassRateReport.class);
		
	}
	
	
}