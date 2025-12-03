
package moredev.pdainfo.docmode.port.http;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 单据作业列表
 * @author lcb
 * @Date 2022年10月25日
 */
public class DocList implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(DocList.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) { 
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 仓库
		String wmsArea = context.getRequest().getParameter("wmsArea");
		// 单据类型 
		String docType = context.getRequest().getParameter("docType");
		// 客户名称
		String custName = context.getRequest().getParameter("custName");
		// 供应商名称
		String supplierName = context.getRequest().getParameter("supplierName");
		// 状态编码
		String status = context.getRequest().getParameter("status");
		// 物料信息(物料料号或物料名称)
		String itemInfo = context.getRequest().getParameter("itemInfo");
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		
		String requestInfo=CommonMethod.paramsString(context.getRequest());
		logger.error("DocList进来参数:"+requestInfo);
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空", languageType));
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);
		
		List<Map<String, Object>> list = getDocList(wmsArea,docType,custName,supplierName,
				status,docNo,itemInfo,dataAuth,index,pageSize,queryPager) ;
		
		logger.error("DocList查询结果:"+new Gson().toJson(list));
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		int count = queryPager.getPageCount();
		// 数量集合
		HashMap<String, Object> countMap = new HashMap<String, Object>();
		countMap.put("totalRecord", count);
		map.put("contentmap", countMap);
		return Result.success(map);
	}
	
	/**
	 * 获取单据作业列表
	 * 
	 * @param wmsArea  仓库
	 * @param docType  单据类型
	 * @param custName  客户名称
	 * @param supplierName  供应商名称
	 * @param status  状态编码 1 2 3
	 * @param docNo    单据号
	 * @param itemInfo 物料信息(物料料号或物料名称)
	 * @param dataAuth 组织机构
	 * @param index    分页指引 (暂时保留 未使用)
	 * @param pageSize 当前页的条数 (暂时保留 未使用)
	 */
	public List<Map<String, Object>> getDocList(String wmsArea, String docType,String custName, 
			String supplierName,String status,String docNo,String itemInfo, String dataAuth,
			String index, String pageSize, PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			String type=daoSupport.getDbType().getName();
			Map<String, String> params = new HashMap<String, String>();
	
			StringBuffer sqlStr = new StringBuffer();
			sqlStr.append(
					"SELECT     \n" + 
					"  DISTINCT\n" + 
					"	--A.ITEM_CODE,\n" + 
					"	--A.ITEM_NAME,\n" + 
					"	A.DOC_STATUS,\n" + 
					"	A.DOC_STATUS_NAME,\n" + 
					"	A.DOC_TYPE,\n" + 
					"	A.DOC_NO,\n" + 
					"	CREATEDATE,\n" + 
					"	--PLAN_DATE,\n" + 
					"	SUPPLIER_NAME,\n" + 
					"	CUST_NAME,\n" + 
					"	T2.TYPE_NAME,   ");
			if ("DJ11".equals(docType)){
				sqlStr.append(" 	tcb.cb_item_code,tci.item_name,  ");  
			}
			if ("DJ21".equals(docType)){
				sqlStr.append(" 	A.ITEM_CODE cb_item_code,A.ITEM_NAME,  ");
			}
			if ("oracle".equals(type) || "dm".equals(type)) {
				sqlStr.append("LISTAGG(CONNECT_DOC, ',') WITHIN GROUP( ORDER BY ITEM_CODE,ITEM_NAME,DOC_STATUS,DOC_STATUS_NAME,DOC_NO,DOC_TYPE,CREATEDATE,PLAN_DATE,SUPPLIER_NAME,CUST_NAME)  AS CONNECT_DOC  ");
			}else {
				sqlStr.append(" 	STRING_AGG(DISTINCT CONNECT_DOC, ',') AS CONNECT_DOC  ");
			}
			
			sqlStr.append(
					" FROM\n" + 
					"	(\n" + 
					"	SELECT  DISTINCT\n" + 
					"		ITEM_CODE,\n" + 
					"		ITEM_NAME,\n" + 
					"		DOC_STATUS,\n" + 
					"		DOC_STATUS_NAME,\n" + 
					"		DOC_NO,\n" + 
					"		DOC_TYPE,\n" + 
					"		CREATEDATE,\n" + 
					"		PLAN_DATE,\n" + 
					"		SUPPLIER_NAME,\n" + 
					"		CUST_NAME,\n" + 
					"		CONNECT_DOC,\n" + 
					"	  DATA_AUTH\n" + 
					"	FROM\n" + 
					"		V_PDA_DOC_INFO2 T  ");
			sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH AND T.IS_PDA_DISPLAY ='Y'   ");
			if (StrKit.isNotEmpty(docNo)) {
				sqlStr.append(" AND T.DOC_NO LIKE  '%' || :DOC_NO || '%' OR T.ITEM_CODE LIKE '%' || :DOC_NO || '%'  ");
				params.put("DOC_NO", docNo);
			}
	
			if (StrKit.isNotEmpty(docType) && StrKit.isNotBlank(docType)) {
				sqlStr.append(" AND T.DOC_TYPE = :DOC_TYPE ");
				params.put("DOC_TYPE", docType);
			}
			
			if (StrKit.isNotEmpty(custName) && StrKit.isNotBlank(custName)) {
				sqlStr.append(" AND T.CUST_NAME = :CUST_NAME ");
				params.put("CUST_NAME", custName);
			}
			
			if (StrKit.isNotEmpty(supplierName) && StrKit.isNotBlank(supplierName)) {
				sqlStr.append(" AND T.SUPPLIER_NAME = :SUPPLIER_NAME ");
				params.put("SUPPLIER_NAME", supplierName);
			}
			//全部状态用-1
			if (StrKit.isNotEmpty(status) && !status.equals("-1")) {
				sqlStr.append(" AND T.DOC_STATUS = :DOC_STATUS ");
				params.put("DOC_STATUS", status);
			}
			
			if (StrKit.isNotEmpty(itemInfo) && StrKit.isNotBlank(itemInfo)) {
				sqlStr.append(" AND (T.ITEM_CODE LIKE '%' || :ITEM_INFO ||'%' OR T.ITEM_NAME LIKE '%' || :ITEM_INFO ||'%' )");
				params.put("ITEM_INFO", itemInfo);
			}
			
			//新增单据类型为DJ21(完工制令单)时,不添加仓库筛选条件
			if (StrKit.isNotEmpty(wmsArea) && StrKit.isNotBlank(wmsArea) && !docType.equals("DJ25") && !docType.equals("DJ21") && !docType.equals("DJ50")) {
				sqlStr.append(" AND (T.WH_CODE = :WH_CODE OR T.WH_CODE2 = :WH_CODE ) ");
				params.put("WH_CODE", wmsArea);
			}
			sqlStr.append(" ) A  LEFT JOIN  T_WMS_DOC_TYPE T2 ON A.DOC_TYPE=T2.TYPE_SN AND T2.DATA_AUTH=A.DATA_AUTH  ");
			if ("DJ11".equals(docType)){
				sqlStr.append(" LEFT JOIN t_pm_mo_base tmo on A.CONNECT_DOC = tmo.mo_number ");
				sqlStr.append(" LEFT JOIN t_co_bom tcb on tmo.model_code_id = tcb.id ");
				sqlStr.append(" LEFT JOIN t_co_item tci on  tcb.item_code_id = tci.id ");
			}
			sqlStr.append(" GROUP BY ");
			if ("DJ11".equals(docType)){
				sqlStr.append(" tcb.cb_item_code,tci.item_name, ");
			}
			if ("DJ21".equals(docType)){
				sqlStr.append(" A.ITEM_CODE,A.ITEM_NAME, ");
			}
			sqlStr.append(" CREATEDATE,DOC_STATUS,DOC_STATUS_NAME,A.DOC_NO,A.DOC_TYPE,PLAN_DATE,SUPPLIER_NAME,CUST_NAME,T2.TYPE_NAME  ");
			sqlStr.append(" ORDER BY CREATEDATE DESC  ");
			List<Map<String, Object>> list = null;
	
			params.put("DATA_AUTH", dataAuth);
	
			logger.error("pg SQL查询语句:"+sqlStr.toString());
			logger.error("pg SQL查询语句参数:"+new Gson().toJson(params));
			queryPager.setSql(sqlStr.toString());
			queryPager.setParaMap(params);
			list = queryPager.queryInfoList();
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
		}else {
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sqlStr = new StringBuffer();
//			sqlStr.append(
//					"SELECT --DISTINCT A.ITEM_CODE,A.ITEM_NAME,A.DOC_STATUS,A.DOC_STATUS_NAME,"
//					+ "A.DOC_TYPE,A.DOC_NO,CREATEDATE,PLAN_DATE,SUPPLIER_NAME,CUST_NAME,T2.TYPE_NAME,LISTAGG(CONNECT_DOC, ',')  ");
			sqlStr.append(
					"SELECT DISTINCT A.DOC_STATUS,A.DOC_STATUS_NAME,  "
					+ "A.DOC_TYPE,A.DOC_NO,CREATEDATE,PLAN_DATE,SUPPLIER_NAME,CUST_NAME,T2.TYPE_NAME,LISTAGG(CONNECT_DOC, ',')  ");
			sqlStr.append(" WITHIN GROUP( ORDER BY ITEM_CODE,ITEM_NAME,DOC_STATUS,DOC_STATUS_NAME,DOC_NO,DOC_TYPE,CREATEDATE,PLAN_DATE,SUPPLIER_NAME,CUST_NAME)   ");
			sqlStr.append(
					" AS CONNECT_DOC FROM (SELECT DISTINCT ITEM_CODE,ITEM_NAME,DOC_STATUS,DOC_STATUS_NAME,DOC_NO,DOC_TYPE,CREATEDATE,PLAN_DATE,SUPPLIER_NAME,CUST_NAME,CONNECT_DOC, DATA_AUTH  FROM V_PDA_DOC_INFO2 T  ");
			sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH AND T.IS_PDA_DISPLAY ='Y'   ");
			if (StrKit.isNotEmpty(docNo)) {
				sqlStr.append(" AND T.DOC_NO LIKE  '%' || :DOC_NO || '%' ");
				params.put("DOC_NO", docNo);
			}
			
			if (StrKit.isNotEmpty(itemInfo) && StrKit.isNotBlank(itemInfo)) {
				sqlStr.append(" AND (T.ITEM_CODE LIKE '%' || :ITEM_INFO ||'%' OR T.ITEM_NAME LIKE '%' || :ITEM_INFO ||'%' )");
				params.put("ITEM_INFO", itemInfo);
			}
 
			if (StrKit.isNotEmpty(docType) && StrKit.isNotBlank(docType)) {
				sqlStr.append(" AND T.DOC_TYPE = :DOC_TYPE ");
				params.put("DOC_TYPE", docType);
			}
			//新增单据类型为DJ21(完工制令单)、销售订单时,不添加仓库筛选条件
			if (StrKit.isNotEmpty(wmsArea) && StrKit.isNotBlank(wmsArea) && !docType.equals("DJ25") && !docType.equals("DJ21") && !docType.equals("DJ50")) {
				sqlStr.append(" AND (T.WH_CODE = :WH_CODE OR T.WH_CODE2 = :WH_CODE ) ");
				params.put("WH_CODE", wmsArea);
			}

			sqlStr.append(" ) A  LEFT JOIN  T_WMS_DOC_TYPE T2 ON A.DOC_TYPE=T2.TYPE_SN  AND T2.DATA_AUTH=A.DATA_AUTH  GROUP BY CREATEDATE,ITEM_CODE,ITEM_NAME,DOC_STATUS,DOC_STATUS_NAME,A.DOC_NO,A.DOC_TYPE,PLAN_DATE,SUPPLIER_NAME,CUST_NAME,T2.TYPE_NAME ");
			sqlStr.append(" ORDER BY CREATEDATE DESC  ");
			List<Map<String, Object>> list = null;

			params.put("DATA_AUTH", dataAuth);
			logger.error("SQL查询语句:"+sqlStr.toString());
			logger.error("SQL查询语句参数:"+new Gson().toJson(params));
			queryPager.setSql(sqlStr.toString());
			queryPager.setParaMap(params);
			list = queryPager.queryInfoList();
			return list;
		}
	}
}