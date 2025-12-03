package moredev.datacenter.warehousedata.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryField;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryFilterValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.engine.wisform.dynamic.vo.dynamic.DynamicQueryVO;
import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author 陈国琛1 2023-01-09
 */
@DynamicQueryHandler(pageCode = "pageInventory", areaCode = "tableInventorySummary")
public class InventorySummaryQueryHandler extends AbstractQueryHandlerAdapter {
	String summaryMethod = "";
	String status = "";
	String itemGenre = "";
	String itemType = "";
	String abcType = "";
	String itemAttr = "";
	String isFreeze = "";
	String itemCode = "";
	String whName = "";
	String districtName = "";
	String storageName = "";
	String supplierName = "";

	String itemName = "";
	String itemSpec = "";
	String custName = "";
	String itemSn = "";
	String inDoc = "";
	String outDoc = "";
	String lightDoc = "";
	String itemModel = "";
	String packFirst = "";
    String packSecond = "";
	String itemLot = "";

	String instockTime = "";
	String timeStart = "";
	String timeEnd = "";
	String req = "";
	String dataAuth = "";
	//
	private static final Logger LOGGER = LoggerFactory.getLogger(InventorySummaryQueryHandler.class);

	/**
	 * 数据接收处理,可以得到浏览器提交的body参数 <br/>
	 * 可以做一些Http的头部校验
	 *
	 * @param context 请求上下文
	 * @return 返回请求body字符串
	 * @throws Exception
	 */
	@Override
	public String dataAccept(OpenRequestContext context) throws Exception {
		return super.dataAccept(context);
	}

	/**
	 * 数据绑定处理，可以得到body参数的Java实体实例 <br/>
	 * 可以对请求的数据做些处理，比如根据一些条件进行增减
	 *
	 * @param context     请求上下文
	 * @param requestBody 请求body字符串
	 * @return 请求body的实体对象
	 * @throws Exception
	 */
	@Override
	public DynamicQuery dataBind(OpenRequestContext context, String requestBody) throws Exception {
		DynamicQueryVO queryBean = (DynamicQueryVO) super.dataBind(context, requestBody);
		// 获取查询条件 name 对应的值（可能存在多个，这里使用getFirstFilterValue快速获取第一个值）
		req = requestBody;
		List<LinkedHashMap<String, Object>> list= (List<LinkedHashMap<String, Object>>) queryBean.getFilter().get("and");
		QueryFilterValue summaryMethodValues = queryBean.getFirstFilterValue("summaryMethod");
		if (summaryMethodValues != null) {
			summaryMethod = summaryMethodValues.getValue().toString();
		}
		QueryFilterValue statusValues = queryBean.getFirstFilterValue("status");
		if (statusValues != null) {
			if(containsKey(list,"status","isNotNull")) {
				status = "is not null";
			}else if(containsKey(list,"status","isNull")) {
				status = "is null";
			}else {
				status = statusValues.getValue().toString();
			}
		}else {
			status = "";
		}
		QueryFilterValue itemGenreValues = queryBean.getFirstFilterValue("itemGenre1");
		if (itemGenreValues != null) {
			if(containsKey(list,"itemGenre1","isNotNull")) {
				itemGenre = "is not null";
			}else if(containsKey(list,"itemGenre1","isNull")) {
				itemGenre = "is null";
			}else {
				itemGenre = itemGenreValues.getValue().toString();
			}

		} else {
			itemGenre = "";
		}
		QueryFilterValue itemTypeValues = queryBean.getFirstFilterValue("itemType1");
		if (itemTypeValues != null) {
			itemType = itemTypeValues.getValue().toString();
		}
		QueryFilterValue abcTypeValues = queryBean.getFirstFilterValue("abcType1");
		if (abcTypeValues != null) {
			abcType = abcTypeValues.getValue().toString(); 
		}
		QueryFilterValue itemAttrValues = queryBean.getFirstFilterValue("itemAttr1");
		if (itemAttrValues != null) {
			itemAttr = itemAttrValues.getValue().toString();
		}
		QueryFilterValue isFreezeValues = queryBean.getFirstFilterValue("isFreeze");
		if (isFreezeValues != null) {
			isFreeze = isFreezeValues.getValue().toString();
		}
		QueryFilterValue itemCodeValues = queryBean.getFirstFilterValue("itemCode");
		if (itemCodeValues != null) {
			if(containsKey(list,"itemCode","isNotNull")) {
				itemCode = "is not null";
			}else if(containsKey(list,"itemCode","isNull")) {
				itemCode = "is null";
			}else {
				itemCode = itemCodeValues.getValue().toString();
			}
		} else {
			itemCode = "";
		}
		QueryFilterValue whNameValues = queryBean.getFirstFilterValue("whName");
		if (whNameValues != null) {
			if(containsKey(list,"whName","isNotNull")) {
				whName = "is not null";
			}else if(containsKey(list,"whName","isNull")) {
				whName = "is null";
			}else {
				whName = whNameValues.getValue().toString();
			}
		}else {
			whName = ""; 
		}

		QueryFilterValue districtNameValues = queryBean.getFirstFilterValue("districtName");
		if (districtNameValues != null) {
			if(containsKey(list,"districtName","isNotNull")) {
				districtName = "is not null";
			}else if(containsKey(list,"districtName","isNull")) {
				districtName = "is null";
			}else {
				districtName = districtNameValues.getValue().toString();
			}
		}else {
			districtName = "";
		}
		QueryFilterValue storageNameValues = queryBean.getFirstFilterValue("storageName");
		if (storageNameValues != null) {
			if(containsKey(list,"storageName","isNotNull")) {
				storageName = "is not null";
			}else if(containsKey(list,"storageName","isNull")) {
				storageName = "is null";
			}else {
				storageName = storageNameValues.getValue().toString();
			}
		}else {
			storageName = "";
		}
		QueryFilterValue supplierNameValues = queryBean.getFirstFilterValue("supplierName");
		if (supplierNameValues != null) {
			if(containsKey(list,"supplierName","isNotNull")) {
				supplierName = "is not null";
			}else if(containsKey(list,"supplierName","isNull")) {
				supplierName = "is null";
			}else {
				supplierName = supplierNameValues.getValue().toString();
			}
		}else {
			supplierName = "";
		}

		QueryFilterValue itemNameValues = queryBean.getFirstFilterValue("itemName");
		if (itemNameValues != null) {
			itemName = itemNameValues.getValue().toString();
		}
		QueryFilterValue itemSpecValues = queryBean.getFirstFilterValue("itemSpec");
		if (itemSpecValues != null) {
			itemSpec = itemSpecValues.getValue().toString();
		}
		QueryFilterValue custNameValues = queryBean.getFirstFilterValue("custName");
		if (custNameValues != null) {
			if(containsKey(list,"custName","isNotNull")) {
				custName = "is not null";
			}else if(containsKey(list,"supplierName","isNull")) {
				custName = "is null";
			}else {
				custName = custNameValues.getValue().toString();
			}
		}else {
			custName = "";
		}
		QueryFilterValue itemSnValues = queryBean.getFirstFilterValue("itemSn");
		if (itemSnValues != null) {
			itemSn = itemSnValues.getValue().toString();
		}
		QueryFilterValue inDocValues = queryBean.getFirstFilterValue("inDoc");
		if (inDocValues != null) {
			inDoc = inDocValues.getValue().toString();
		}
		QueryFilterValue outDocValues = queryBean.getFirstFilterValue("outDoc");
		if (outDocValues != null) {
			outDoc = outDocValues.getValue().toString();
		}
		QueryFilterValue lightDocValues = queryBean.getFirstFilterValue("lightDoc");
		if (lightDocValues != null) {
			lightDoc = lightDocValues.getValue().toString();
		}
		QueryFilterValue itemModelValues = queryBean.getFirstFilterValue("itemModel");
		if (itemModelValues != null) {
			itemModel = itemModelValues.getValue().toString();
		}
    QueryFilterValue packFirstValues = queryBean.getFirstFilterValue("packFirst");
		if (packFirstValues != null) {
			packFirst = packFirstValues.getValue().toString();
		}
      
		QueryFilterValue packSecondValues = queryBean.getFirstFilterValue("packSecond");
		if (packSecondValues != null) {
			packSecond = packSecondValues.getValue().toString();
		}
      
   
      
		QueryFilterValue itemLotValues = queryBean.getFirstFilterValue("itemLot");
		if (itemLotValues != null) {
			itemLot = itemLotValues.getValue().toString();
		}

		QueryFilterValue dataAuthValues = queryBean.getFirstFilterValue("dataAuth");
		List<QueryFilterValue> filterValue = queryBean.getFilterValue("dataAuth");

//		if(dataAuthValues != null) {
//			dataAuth = dataAuthValues.getValue().toString();
//		}
		dataAuth = "";
		if (filterValue.size() > 0) {
			for (QueryFilterValue queryFilterValue : filterValue) {
				dataAuth = dataAuth + "'" + queryFilterValue.getValue() + "',";
			}
			dataAuth = dataAuth.substring(0, dataAuth.length() - 1);
			// dataAuth = dataAuthValues.getValue().toString();
		}
		List<QueryFilterValue> inTime = queryBean.getFilterValue("instockTime");
		if (inTime != null && !inTime.isEmpty()) {
			timeStart = inTime.get(0).getValue().toString();
			if (inTime.size() > 1) {
				timeEnd = inTime.get(1).getValue().toString();
			}
//			timeEnd = inTime.get(1).getValue().toString();
		}
		return queryBean;
		// return super.dataBind(context, requestBody);
	}

	/**
	 * 生成查询上下文 <br/>
	 * 通过请求body生成查询的sql语句的各个组成部分
	 *
	 * @param context 请求上下文
	 * @param query   请求body的实体对象
	 * @return 查询上下文实体对象
	 * @throws Exception
	 */
	@Override
	public DynamicQueryContext buildQueryContext(OpenRequestContext context, DynamicQuery query) throws Exception {

		List<QueryField> queryFields = query.getFields();
		LOGGER.info("获取本次查询的字段集合: ");
		queryFields.forEach(i -> {
			LOGGER.info("   字段名: {}", i.getFieldName());
		});
		return super.buildQueryContext(context, query);
	}

	/**
	 * 数据有效性校验处理 <br/>
	 * 可以对请求的数据做些校验逻辑
	 *
	 * @param context 请求上下文
	 * @param query
	 * @throws Exception
	 */
	@Override
	public void dataValidate(OpenRequestContext context, DynamicQuery query) throws Exception {
		super.dataValidate(context, query);
	}

	/**
	 * 数据行权限过滤 <br/>
	 * 可以根据数据行列权限配置自行拼接一些过滤条件 <br/>
	 * 例如：queryContext.setSqlWhere(queryContext.getSqlWhere()+" AND dataAuth =
	 * '1234'");
	 *
	 * @param context      请求上下文
	 * @param queryContext 查询上下文实体对象
	 * @throws Exception
	 */
	@Override
	public void dataRowFilter(OpenRequestContext context, DynamicQueryContext queryContext) throws Exception {
		super.dataRowFilter(context, queryContext);
	}

	/**
	 * 生成最终的查询的sql <br/>
	 * 可以改写这个逻辑，返回需要的sql语句
	 *
	 * @param context      请求上下文
	 * @param queryContext
	 * @return 最终的sql语句
	 * @throws Exception
	 */
	@Override
	public String generatorSql(OpenRequestContext context, DynamicQueryContext queryContext) throws Exception {
		return super.generatorSql(context, queryContext);
	}

	/**
	 * 查询数据
	 *
	 * @param context      请求上下文
	 * @param queryContext 查询上下文实体对象
	 * @param sql          最终的查询语句
	 * @param sqlParamMap  查询条件中的参数列表。为了防止sql注入，把sql语句里面的查询条件参数化，sqlParamMap的key是形参名，value是参数值。
	 * @return 查询到的结果数据
	 * @throws Exception
	 */
	@Override
	public PagingResult<QueryRowData> query(OpenRequestContext context, DynamicQueryContext queryContext, String sql,
			Map<String, Object> sqlParamMap) throws Exception {
		String sqlOrder = queryContext.getSqlOrder();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String userId = userPrincipal.getUserId();
		String userSql = "SELECT t.dept_id from sy_data_auth T WHERE USER_ID = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> dataAuthList = daoSupport.queryForMapList(userSql, new Object[] { userId });
		String dataAuthWhere = "";
		if (dataAuth == null || "".equals(dataAuth)) {
			for (Map<String, Object> map : dataAuthList) {
				dataAuthWhere = dataAuthWhere + "'" + map.get("DEPT_ID") + "'" + ",";
			}
			dataAuthWhere = dataAuthWhere.substring(0, dataAuthWhere.length() - 1);
		} else {
			dataAuthWhere = dataAuth;
		}    
		String sss = "";
		String sql0 = "SELECT 1 AS id, \"viewTwsStockDetail\".NAME AS NAME,\"viewTwsStockDetail\".ITEM_CODE AS ITEMCODE,\"viewTwsStockDetail\".ITEM_NAME AS ITEMNAME,\"viewTwsStockDetail\".ITEM_ATTR AS ITEMATTR,\"viewTwsStockDetail\".ITEM_QTY AS ITEMQTY";
		String sql1 = " FROM (select  \n" + "       1 AS id,\n" + "       t.data_auth,\n" + "			 t2.name,\n" + "       t1.item_code,\n"
				+ "       t1.item_name item_name,\n" + "       a.value ITEM_ATTR,\n"
				+ "       sum(t.item_qty) as item_qty," + " '' se ";
		String sql2 = " from T_WMS_STOCK_INFO t\n" + "  LEFT JOIN t_co_item t1\n" + "    ON t.item_code_id = t1.id\n"
				+ "   and t1.data_auth = t.data_auth\n" + "  left join T_CO_ITEM_EXTEND ted\n"
				+ "	ON t1.id = ted.item_id\n" + "	and t1.data_auth = ted.data_auth\n" + "  left join sy_dept t2\n"
				+ "    on t2.id = t.data_auth\n" + "  left join t_wms_area t3\n" + "    on t3.id = t.WH_id\n"
				+ "   and t3.data_auth = t.data_auth\n" + "  left join t_wms_area t4\n"
				+ "    on t4.id = t.DISTRICT_id\n" + "   and t4.data_auth = t.data_auth\n"
				+ "  left join t_wms_area t5\n" + "    on t5.id = t.STORAGE_id\n"
				+ "   and t5.data_auth = t.data_auth\n" + "  left join t_co_supplier t6\n"
				+ "    on t6.id = t.SUPPLIER_id\n" + "   and t.data_auth = t6.data_auth\n"
				+ "  left join t_co_customer t7\n" + "    on t7.id = t.CUST_id\n"
				+ "   and t.data_auth = t7.data_auth\n" + "  left join sy_dict_val a\n"
				+ "    on a.code = ted.ITEM_ATTR\n" + "   and a.dict_code = 'ITEM_ATTR'\n"
				+ "  left join sy_dict_val b\n" + "    on b.code = ted.ITEM_GENRE\n"
				+ "   and b.dict_code = 'ITEM_GENRE'\n" + "  left join sy_dict_val c\n"
				+ "    on c.code = ted.ITEM_TYPE\n" + "   and c.dict_code = 'ITEM_TYPE'\n"
				+ "  left join sy_dict_val d\n" + "    on d.code = ted.ABC_TYPE\n"
				+ "   and d.dict_code = 'MATERIAL_ABC_TYPE'\n" + "  left join sy_user t8\n"
				+ "    on t8.ID = t.INSTOCK_EMP\n" + "  left join T_CO_ITEM_SN_INFO t9\n"
				+ "    on t9.ITEM_SN = T.ITEM_SN\n" + "   AND T9.DATA_AUTH = T.DATA_AUTH\n"
				+ "  left join sy_user t10\n" + "    on t10.ID = t.EDIT_USER\n" + "  left join sy_dict_val f\n"
				+ "    on f.code = t9.ITEM_SN_SOURCE\n" + "   and f.dict_code = 'ITEM_SN_SOURCE'\n";
		String group = "	group by  t.data_auth,t2.name,t1.item_code,t1.item_name,a.value\n ";
		String sqlend = ") \"viewTwsStockDetail\" ";
		String order ="";
		if(StrKit.isNotBlank(sqlOrder)){
			order="order by "+sqlOrder;
		}else {
			order="order by \"viewTwsStockDetail\".NAME asc";
		}

		String where = "";
		if (sql.indexOf("\"viewTwsStockDetail\" WHERE") > 0) {
			sss = sql.substring(sql.indexOf("\"viewTwsStockDetail\" WHERE"), sql.length());
//			if(req.indexOf("\"gte\":")>0) {
//				timeStart = req.substring(req.indexOf("\"gte\":")+6,req.indexOf("\"gte\":")+19);
//			}
//			if(req.indexOf("\"lt\":")>0) {
//				timeEnd = req.substring(req.indexOf("\"lt\":")+5,req.indexOf("\"lt\":")+18);
//			}
			String s1 = timeStart;
			String s2 = timeEnd;
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

			where = "where 1=1 AND t.data_auth in (" + dataAuthWhere + ")";
			if (!"null".equals(s1) && StringUtils.isNotBlank(s1) && !"null".equals(s2) && StringUtils.isNotBlank(s2)) {
				// 转换
				String timeBegin = sdf.format(new Date(Long.parseLong(s1)));
				String timeOver = sdf.format(new Date(Long.parseLong(s2)));
				if (sss.indexOf("\"viewTwsStockDetail\".INSTOCK_TIME") > 0) {
					if (ServiceFacade.getDaoSupport().getDbType().getName().equals("oracle")) {
						where = where + " AND t.INSTOCK_TIME BETWEEN TO_DATE('" + timeBegin
								+ "', 'YYYY-MM-DD HH24:MI:SS') AND TO_DATE('" + timeOver
								+ "', 'YYYY-MM-DD HH24:MI:SS') ";
					} else {
						where = where + " AND t.INSTOCK_TIME BETWEEN '" + timeBegin + "' AND '" + timeOver + "' ";
					}
				}
			}
			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_CODE") > 0 && itemCode.startsWith("is")) {
				where = where + " AND t1.item_code " + itemCode ;
			}else if(StrKit.isNotEmpty(itemCode)) {
				where = where + " AND t1.item_code = \'" + itemCode + "\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".STATUS") > 0 && status.startsWith("is")) {
				where = where + " AND t.status " + status ;
			}else if (StrKit.isNotEmpty(status)) {
				where = where + " AND t.status = \'" + status + "\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_GENRE") > 0 && itemGenre.startsWith("is")) {
				where = where + " AND ted.ITEM_GENRE " + itemGenre ;
			}else if (StrKit.isNotEmpty(itemGenre)){
				where = where + " AND ted.ITEM_GENRE = \'" + itemGenre + "\'";
			}

			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_TYPE") > 0) {
				where = where + " AND ted.ITEM_TYPE = \'" + itemType + "\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".ABC_TYPE") > 0) {
				where = where + " AND ted.ABC_TYPE = \'" + abcType + "\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_ATTR") > 0 && itemAttr.startsWith("is")) {
				where = where + " AND ted.ITEM_ATTR " + itemAttr ;
			}else if (StrKit.isNotEmpty(itemAttr)){
				where = where + " AND ted.ITEM_ATTR = \'" + itemAttr + "\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".IS_FREEZE") > 0) {
				where = where + " AND t.IS_FREEZE = \'" + isFreeze + "\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".WH_NAME") > 0 && whName.startsWith("is")) {
//				where = where + " AND t3.area_name " + whName ; 
				where = where + " AND t3.id " + whName ;
			}else if (StrKit.isNotEmpty(whName)){
//				where = where + " AND t3.area_name = \'" + whName + "\'";
				where = where + " AND t3.id = \'" + whName + "\'";
			}
 
			if (sss.indexOf("\"viewTwsStockDetail\".DISTRICT_NAME") > 0 && districtName.startsWith("is")) {
//				where = where + " AND t4.area_name " + districtName ;
				where = where + " AND t4.id " + districtName ;
			}else if (StrKit.isNotEmpty(districtName)){
//				where = where + " AND t4.area_name = \'" + districtName + "\'";
				where = where + " AND t4.id = \'" + districtName + "\'";
			}

			if (sss.indexOf("\"viewTwsStockDetail\".STORAGE_NAME") > 0 && storageName.startsWith("is")) {
				where = where + " AND t5.area_name " + storageName ;
			}else if (StrKit.isNotEmpty(storageName)){
				where = where + " AND t5.area_name = \'" + storageName + "\'";
			}

			if (sss.indexOf("\"viewTwsStockDetail\".SUPPLIER_NAME") > 0 && supplierName.startsWith("is")) {
				where = where + " AND t6.supplier_name " + supplierName ;
			}else if (StrKit.isNotEmpty(supplierName)){
				where = where + " AND t6.supplier_name like \'" + supplierName + "\'";
			}
//			if (sss.indexOf("\"viewTwsStockDetail\".DATA_AUTH") > 0) {
//				where = where + " AND t.data_auth = \'" + dataAuth + "\'";
//			}
//			if (sss.indexOf("\"viewTwsStockDetail\".WH_NAME") > 0) {
//				where = where + " AND t3.area_name = \'" + whName + "\'";
//			}
//			if (sss.indexOf("\"viewTwsStockDetail\".DISTRICT_NAME") > 0) {
//				where = where + " AND t4.area_name = \'" + districtName + "\'";
//			}
//			if (sss.indexOf("\"viewTwsStockDetail\".STORAGE_NAME") > 0) {
//				where = where + " AND t5.area_name = \'" + storageName + "\'";
//			}
//			if (sss.indexOf("\"viewTwsStockDetail\".SUPPLIER_NAME") > 0) {
//				where = where + " AND t6.supplier_name = \'" + supplierName + "\'";
//			}
			// if (sss.indexOf("\"viewTwsStockDetail\".DATA_AUTH") > 0) {
			// where = where + " AND t.data_auth in( " + dataAuth + " )";
			// }//
			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_NAME") > 0) {
				where = where + " AND t1.item_name like \'%" + itemName + "%\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_SPEC") > 0) {
				where = where + " AND t1.item_spec like \'%" + itemSpec + "%\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".CUST_NAME") > 0 && custName.startsWith("is")) {
				where = where + " AND t7.customer " + custName ;
			}else if (StrKit.isNotEmpty(custName)){
				where = where + " AND t7.customer = \'" + custName + "\'";
			}

			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_SN") > 0) {
				where = where + " AND (t.item_sn like \'%" + itemSn + "%\' OR t.PACK_FIRST like \'%" + itemSn + "%\')"; 
			}
			if (sss.indexOf("\"viewTwsStockDetail\".IN_DOC") > 0) {
				where = where + " AND t.IN_DOC like \'%" + inDoc + "%\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".OUT_DOC") > 0) {
				where = where + " AND t.OUT_DOC like \'%" + outDoc + "%\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".LIGHT_DOC") > 0) {
				where = where + " AND t.LIGHT_DOC like \'%" + lightDoc + "%\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_MODEL") > 0) {
				where = where + " AND ted.ITEM_MODEL like \'%" + itemModel + "%\'";
			}
			if (sss.indexOf("\"viewTwsStockDetail\".PACK_FIRST") > 0) {
				where = where + " AND t.PACK_FIRST like \'%" + packFirst + "%\'";
			}
        
      if (sss.indexOf("\"viewTwsStockDetail\".PACK_SECOND") > 0) {
				where = where + " AND t.PACK_SECOND like \'%" + packSecond + "%\'";
			}
        
			if (sss.indexOf("\"viewTwsStockDetail\".ITEM_LOT") > 0) {
				where = where + " AND t.ITEM_LOT like \'%" + itemLot + "%\'";
			}
		}

		String[] summaryMethodArr = summaryMethod.split(",");
		if (summaryMethodArr != null) {
			int p = -1;
			for (int i = 0; i < summaryMethodArr.length; i++) {
				if (summaryMethodArr[i].equals("1")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".WH_NAME AS WHNAME";
					sql1 = sql1 + ",t3.area_name WH_NAME";
					group = group + ",t3.area_name";
				} else if (summaryMethodArr[i].equals("2")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".SUPPLIER_NAME AS SUPPLIERNAME";
					sql1 = sql1 + ",t6.supplier_name SUPPLIER_NAME";
					group = group + ",t6.supplier_name";
				} else if (summaryMethodArr[i].equals("3")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".CUST_NAME AS CUSTNAME";
					sql1 = sql1 + ",t7.customer CUST_NAME";
					group = group + ",t7.customer";
				} else if (summaryMethodArr[i].equals("4")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".ITEM_LOT AS ITEMLOT";
					sql1 = sql1 + ",t.ITEM_LOT";
					group = group + ",t.ITEM_LOT";
				} else if (summaryMethodArr[i].equals("5")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".ITEM_GENRE AS ITEMGENRE";
					sql1 = sql1 + ",b.value ITEM_GENRE";
					group = group + ",b.value";
				} else if (summaryMethodArr[i].equals("6")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".ITEM_TYPE AS ITEMTYPE";
					sql1 = sql1 + ",c.value ITEM_TYPE";
					group = group + ",c.value";
				} else if (summaryMethodArr[i].equals("7")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".ITEM_MODEL AS ITEMMODEL";
					sql1 = sql1 + ",ted.ITEM_MODEL";
					group = group + ",ted.ITEM_MODEL";
				} else if (summaryMethodArr[i].equals("8")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".ABC_TYPE AS ABCTYPE";
					sql1 = sql1 + ",d.value ABC_TYPE";
					group = group + ",d.value";
				} else if (summaryMethodArr[i].equals("9")) {
					sql0 = sql0 + ",\"viewTwsStockDetail\".STATUS AS STATUS";
					sql1 = sql1 + ",t.status status";
					group = group + ",t.status";
				}
			}
		}
		String sqlAll = sql0 + sql1 + sql2 + where + group + sqlend +order;
		return super.query(context, queryContext, sqlAll, sqlParamMap);
	}

	/**
	 * 数据列权限处理 <br/>
	 * 查询结果后处理，可以用于行列数据的过滤，比如根据某些条件置空一些值
	 *
	 * @param context      请求上下文
	 * @param queryContext 查询上下文实体对象
	 * @param result       查询到的结果数据
	 * @return 查询到的结果数据（可以是新的也可以是旧的）
	 * @throws Exception
	 */
	@Override
	public List<QueryRowData> dataPermission(OpenRequestContext context, DynamicQueryContext queryContext,
			List<QueryRowData> result) throws Exception {
		return super.dataPermission(context, queryContext, result);
	}

	public static boolean containsKey(List<LinkedHashMap<String, Object>> list,String key, String targetKey) {
		for (LinkedHashMap<String, Object> map : list) {
			if (map.containsKey(key)) {
				LinkedHashMap<String, Object> result = (LinkedHashMap<String, Object>) map.get(key);
				if(result.containsKey(targetKey)){
					return true;
				}
			}
		}
		return false;
	}
}

