
package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 *  生产作业-车间生产概况列表
 * @author 李长斌
 * 2024-06-11
 */
public class ProductOverviewList implements IHttpService<Object> {
	

private static final Logger logger = LoggerFactory.getLogger(ProductOverviewList.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source=ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 开始时间
		String beginTime = context.getRequest().getParameter("beginTime");
		// 结束时间
		String endTime = context.getRequest().getParameter("endTime");
//		// 时间维度  日/周/月 不用了
//		String timeType = context.getRequest().getParameter("timeType");
		// 车间
		String workShop = context.getRequest().getParameter("workShop");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}
		
		if (beginTime.equals("")) {
			Date date = new Date();
			SimpleDateFormat sdfDateFormat=new SimpleDateFormat("yyyy-MM-dd");
			beginTime = sdfDateFormat.format(date);
		}
		
		if (endTime.equals("")) {
			Date date = new Date();
			SimpleDateFormat sdfDateFormat=new SimpleDateFormat("yyyy-MM-dd");
			endTime = sdfDateFormat.format(date);
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getProductOverviewList(beginTime,endTime,workShop,dataAuth,queryPager) ;
		if (list==null || list.size()==0) {
			return Result.fail(ResponseCode.BAD_REQUEST,"列表无数据");
		}
		  
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		int count = queryPager.getPageCount();
		// 数量集合
		HashMap<String, Object> countMap = new HashMap<String, Object>();
		countMap.put("totalRecord", count);
		map.put("contentmap", countMap);
		
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	 * 获取车间生产概况列表
	 * 
	 * @param beginTime  开始时间
	 * @param endTime  结束时间
	 * @param workShop  车间
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getProductOverviewList(String beginTime, String endTime, String workShop, String dataAuth, PagingUtils queryPager) {
		
			List<Map<String, Object>> list = null;
			Map<String, String> params = new HashMap<String, String>();
			String type = ServiceFacade.getDaoSupport().getDbType().getName();
			StringBuffer sqlStr = new StringBuffer();
			if ("oracle".equals(type) || "dm".equals(type)) {
				sqlStr.append(
						"WITH VIEW_WIP_DETAIL ( DATA_AUTH, PRO_QTY, GROUP_CODE, WORK_STATIONID, STATISTICAL_DATE, SCARP_NUM ) AS (\n" + 
						"	SELECT\n" + 
						"		T1.DATA_AUTH,\n" + 
						"		T1.PRO_QTY,\n" + 
						"		T1.GROUP_CODE,\n" + 
						"		T1.WORK_STATIONID,\n" + 
						"		TRUNC(T1.CREATE_TIME)   AS STATISTICAL_DATE,\n" + 
						"		COALESCE( T3.SCARP_NUM, 0 ) AS SCARP_NUM \n" + 
						"	FROM\n" + 
						"		T_WIP_DETAIL T1\n" + 
						"		INNER JOIN ( SELECT ID, ROW_NUMBER ( ) OVER ( PARTITION BY DATA_AUTH, PRO_SN, GROUP_CODE ORDER BY CREATE_TIME DESC ) AS RN FROM T_WIP_DETAIL ) T2 ON T2.ID = T1.ID \n" + 
						"		AND T2.RN = 1\n" + 
						"		LEFT JOIN T_WIP_SN_SCARP_INFO T3 ON T1.PRO_SN = T3.PRO_SN \n" + 
						"		AND T1.DATA_AUTH = T3.DATA_AUTH \n" + 
						"	),\n" + 
						"	VIEW_TECHNICS_GROUP_DETAIL ( ID, GROUP_CODE, DATA_AUTH ) AS (\n" + 
						"	SELECT\n" + 
						"		T1.ID,\n" + 
						"		T2.GROUP_CODE,\n" + 
						"		T2.DATA_AUTH \n" + 
						"	FROM\n" + 
						"		T_CO_TECHNICS_ROUTE_GROUP T1\n" + 
						"		INNER JOIN T_CO_GROUP T2 ON T2.ID = T1.GROUP_ID \n" + 
						"	),\n" + 
						"	VIEW_GROUP_DETAIL ( GROUP_TYPE, DATA_AUTH, GROUP_CODE ) AS (\n" + 
						"	SELECT\n" + 
						"		1 GROUP_TYPE,\n" + 
						"		T3.DATA_AUTH,\n" + 
						"		T3.GROUP_CODE \n" + 
						"	FROM\n" + 
						"		T_CO_TECHNICS_ROUTE T1\n" + 
						"		INNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" + 
						"		INNER JOIN VIEW_TECHNICS_GROUP_DETAIL T3 ON T3.ID = T1.MO_OUTPUT_ID \n" + 
						"		AND T1.DATA_AUTH = T3.DATA_AUTH \n" + 
						"	GROUP BY\n" + 
						"		T3.DATA_AUTH,\n" + 
						"		T3.GROUP_CODE UNION ALL\n" + 
						"	SELECT\n" + 
						"		2 GROUP_TYPE,\n" + 
						"		T4.DATA_AUTH,\n" + 
						"		T4.GROUP_CODE \n" + 
						"	FROM\n" + 
						"		T_CO_TECHNICS_ROUTE T1\n" + 
						"		INNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" + 
						"		INNER JOIN VIEW_TECHNICS_GROUP_DETAIL T4 ON T4.ID = T1.MO_INPUT_ID \n" + 
						"		AND T1.DATA_AUTH = T4.DATA_AUTH \n" + 
						"	GROUP BY\n" + 
						"		T4.DATA_AUTH,\n" + 
						"		T4.GROUP_CODE \n" + 
						"	) SELECT\n" + 
						"	T1.DATA_AUTH,\n" + 
						"	T9.NAME AS DATA_AUTH_NAME,\n" + 
						"	TO_CHAR(T5.STATISTICAL_DATE,'YYYY/MM/DD') AS TIME,--统计时间\n" + 
						"	T7.ID AS LINK_ID,\n" + 
						"	T7.AREA_NAME AS LINK_NAME,\n" + 
						"	T8.ID AS AREA_ID,\n" + 
						"	T8.AREA_NAME AS AREA_NAME,--车间\n" + 
						"	SUM( CASE WHEN T1.GROUP_TYPE = 1 THEN T5.PRO_QTY - T5.SCARP_NUM ELSE 0 END ) AS OUTPUT_QTY,\n" + 
						"	SUM( CASE WHEN T1.GROUP_TYPE = 2 THEN T5.PRO_QTY - T5.SCARP_NUM ELSE 0 END ) AS INPUT_QTY, --投入数量\n" + 
						"	SUM( T5.SCARP_NUM ) AS SCRAP_QTY,--报废数量\n" + 
						"	'' AS PLAN_QTY,\n" + 
						"	'' AS DATE_TPYE \n" + 
						"FROM\n" + 
						"	VIEW_GROUP_DETAIL T1\n" + 
						"	INNER JOIN VIEW_WIP_DETAIL T5 ON T1.GROUP_CODE = T5.GROUP_CODE \n" + 
						"	AND T1.DATA_AUTH = T5.DATA_AUTH\n" + 
						"	INNER JOIN T_CO_AREA T6 ON T6.ID = T5.WORK_STATIONID\n" + 
						"	INNER JOIN T_CO_AREA T7 ON T7.ID = T6.PARENT_ID\n" + 
						"	INNER JOIN T_CO_AREA T8 ON T8.ID = T7.PARENT_ID\n" + 
						"	LEFT JOIN SY_DEPT T9 ON T9.ID = T1.DATA_AUTH \n" + 
						"	\n" + 
						"	WHERE T1.DATA_AUTH = :DATA_AUTH\n" + 
						"	AND T5.STATISTICAL_DATE BETWEEN TO_DATE(:BEGIN_DATE ,'YYYY-MM-DD') AND TO_DATE(:END_DATE,'YYYY-MM-DD')\n");
			} else {
				sqlStr.append(
						"WITH VIEW_WIP_DETAIL ( DATA_AUTH, PRO_QTY, GROUP_CODE, WORK_STATIONID, STATISTICAL_DATE, SCARP_NUM ) AS (\n" + 
						"	SELECT\n" + 
						"		T1.DATA_AUTH,\n" + 
						"		T1.PRO_QTY,\n" + 
						"		T1.GROUP_CODE,\n" + 
						"		T1.WORK_STATIONID,\n" + 
						"		DATE_TRUNC( 'day',   T1.CREATE_TIME )   AS STATISTICAL_DATE,\n" + 
						"		COALESCE( T3.SCARP_NUM, 0 ) AS SCARP_NUM \n" + 
						"	FROM\n" + 
						"		T_WIP_DETAIL T1\n" + 
						"		INNER JOIN ( SELECT ID, ROW_NUMBER ( ) OVER ( PARTITION BY DATA_AUTH, PRO_SN, GROUP_CODE ORDER BY CREATE_TIME DESC ) AS RN FROM T_WIP_DETAIL ) T2 ON T2.ID = T1.ID \n" + 
						"		AND T2.RN = 1\n" + 
						"		LEFT JOIN T_WIP_SN_SCARP_INFO T3 ON T1.PRO_SN = T3.PRO_SN \n" + 
						"		AND T1.DATA_AUTH = T3.DATA_AUTH \n" + 
						"	),\n" + 
						"	VIEW_TECHNICS_GROUP_DETAIL ( ID, GROUP_CODE, DATA_AUTH ) AS (\n" + 
						"	SELECT\n" + 
						"		T1.ID,\n" + 
						"		T2.GROUP_CODE,\n" + 
						"		T2.DATA_AUTH \n" + 
						"	FROM\n" + 
						"		T_CO_TECHNICS_ROUTE_GROUP T1\n" + 
						"		INNER JOIN T_CO_GROUP T2 ON T2.ID = T1.GROUP_ID \n" + 
						"	),\n" + 
						"	VIEW_GROUP_DETAIL ( GROUP_TYPE, DATA_AUTH, GROUP_CODE ) AS (\n" + 
						"	SELECT\n" + 
						"		1 GROUP_TYPE,\n" + 
						"		T3.DATA_AUTH,\n" + 
						"		T3.GROUP_CODE \n" + 
						"	FROM\n" + 
						"		T_CO_TECHNICS_ROUTE T1\n" + 
						"		INNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" + 
						"		INNER JOIN VIEW_TECHNICS_GROUP_DETAIL T3 ON T3.ID = T1.MO_OUTPUT_ID \n" + 
						"		AND T1.DATA_AUTH = T3.DATA_AUTH \n" + 
						"	GROUP BY\n" + 
						"		T3.DATA_AUTH,\n" + 
						"		T3.GROUP_CODE UNION ALL\n" + 
						"	SELECT\n" + 
						"		2 GROUP_TYPE,\n" + 
						"		T4.DATA_AUTH,\n" + 
						"		T4.GROUP_CODE \n" + 
						"	FROM\n" + 
						"		T_CO_TECHNICS_ROUTE T1\n" + 
						"		INNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" + 
						"		INNER JOIN VIEW_TECHNICS_GROUP_DETAIL T4 ON T4.ID = T1.MO_INPUT_ID \n" + 
						"		AND T1.DATA_AUTH = T4.DATA_AUTH \n" + 
						"	GROUP BY\n" + 
						"		T4.DATA_AUTH,\n" + 
						"		T4.GROUP_CODE \n" + 
						"	) SELECT\n" + 
						"	T1.DATA_AUTH,\n" + 
						"	T9.NAME AS DATA_AUTH_NAME,\n" + 
						"	TO_CHAR(T5.STATISTICAL_DATE,'YYYY/MM/DD') AS TIME,--统计时间\n" + 
						"	T7.ID AS LINK_ID,\n" + 
						"	T7.AREA_NAME AS LINK_NAME,\n" + 
						"	T8.ID AS AREA_ID,\n" + 
						"	T8.AREA_NAME AS AREA_NAME,--车间\n" + 
						"	SUM( CASE WHEN T1.GROUP_TYPE = 1 THEN T5.PRO_QTY - T5.SCARP_NUM ELSE 0 END ) AS OUTPUT_QTY,\n" + 
						"	SUM( CASE WHEN T1.GROUP_TYPE = 2 THEN T5.PRO_QTY - T5.SCARP_NUM ELSE 0 END ) AS INPUT_QTY, --投入数量\n" + 
						"	SUM( T5.SCARP_NUM ) AS SCRAP_QTY,--报废数量\n" + 
						"	'' AS PLAN_QTY,\n" + 
						"	'' AS DATE_TPYE \n" + 
						"FROM\n" + 
						"	VIEW_GROUP_DETAIL T1\n" + 
						"	INNER JOIN VIEW_WIP_DETAIL T5 ON T1.GROUP_CODE = T5.GROUP_CODE \n" + 
						"	AND T1.DATA_AUTH = T5.DATA_AUTH\n" + 
						"	INNER JOIN T_CO_AREA T6 ON T6.ID = T5.WORK_STATIONID\n" + 
						"	INNER JOIN T_CO_AREA T7 ON T7.ID = T6.PARENT_ID\n" + 
						"	INNER JOIN T_CO_AREA T8 ON T8.ID = T7.PARENT_ID\n" + 
						"	LEFT JOIN SY_DEPT T9 ON T9.ID = T1.DATA_AUTH \n" + 
						"	\n" + 
						"	WHERE T1.DATA_AUTH = :DATA_AUTH\n" + 
						"	AND T5.STATISTICAL_DATE BETWEEN TO_DATE(:BEGIN_DATE ,'YYYY-MM-DD') AND TO_DATE(:END_DATE,'YYYY-MM-DD')\n");
			}

			if (!StrKit.isEmpty(workShop)) {
				sqlStr.append(" AND T8.AREA_NAME=:WORKSHOP \n");
				params.put("WORKSHOP", workShop);
			}
			
			sqlStr.append(
					"GROUP BY\n" + 
							"	T1.DATA_AUTH,\n" + 
							"	T9.NAME,\n" + 
							"	T5.STATISTICAL_DATE,\n" + 
							"	T8.ID,\n" + 
							"	T8.AREA_NAME,\n" + 
							"	T7.ID,\n" + 
							"	T7.AREA_NAME\n" + 
							"	ORDER BY T5.STATISTICAL_DATE DESC\n");
			
				
				params.put("DATA_AUTH", dataAuth);
				params.put("BEGIN_DATE", beginTime);
				params.put("END_DATE", endTime);
				logger.error("sql="+sqlStr.toString());
			queryPager.setSql(sqlStr.toString());
			queryPager.setParaMap(params);
			logger.error("params="+new Gson().toJson(params));
			list = queryPager.queryInfoList();
			logger.error("list="+new Gson().toJson(list));
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}
}