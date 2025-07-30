package moredev.datacenter.warehousedata.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.core.query.SqlFilter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryFilterValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@DynamicQueryHandler(pageCode = "pageInventoryQuery",areaCode = "tableInventorySummary")
public class InventorySummaryQuerysHandler extends AbstractQueryHandlerAdapter {

	// 入库时间
	List<String> instockTime;

	List<String> values;

	// 物料料号
	List<String> itemCode;
//	// 仓库
//	List<String> whName;
//
//	// 库区
//
//	List<String> districtName;
//
//	// 库位
//	List<String> storageName;

	// 仓库
	List<String> whName;

	// 库区

	List<String> districtName;

	// 库位
	List<String> storageName;

	// 供应商
	// List<String> supplierCode;
	List<String> supplierName;

	// 物料SN状态
	List<String> status;

	// 物料分组
	List<String> itemGenre;

	// 存货类别
	List<String> itemType;

	// ABC类别
	List<String> abcType;

	// 生产分类
	List<String> itemAttr;

	// 是否冻结
	List<String> isFreeze;

	String sqlWhere;

	private static final Logger LOGGER = LoggerFactory.getLogger(InventorySummaryQuerysHandler.class);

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
		DynamicQuery queryVO = super.dataBind(context, requestBody);
		// 获取入库时间
		List<QueryFilterValue> fileterInstockTime = queryVO.getFilterValue("instockTime");
		instockTime = new ArrayList<String>();
		for (int i = 0; i < fileterInstockTime.size(); i++) {

			instockTime.add(fileterInstockTime.get(i).getValue().toString());

		}
		// 获取summaryMethod的值
		List<QueryFilterValue> fileterValues = queryVO.getFilterValue("summaryMethod");
		values = new ArrayList<String>();
		for (int i = 0; i < fileterValues.size(); i++) {
			if (!fileterValues.get(i).getValue().toString().contains(",")) {

				values.add(fileterValues.get(i).getValue().toString());
			}
		}

		// 物料料号
		List<QueryFilterValue> fileterItemCode = queryVO.getFilterValue("itemCode");
		itemCode = new ArrayList<String>();
		for (int i = 0; i < fileterItemCode.size(); i++) {
			if (!fileterItemCode.get(i).getValue().toString().contains(",")) {

				itemCode.add(fileterItemCode.get(i).getValue().toString());
			}
		}

		// 获取whName的值
		List<QueryFilterValue> fileterWarehouse = queryVO.getFilterValue("whName");
		whName = new ArrayList<String>();
		for (int i = 0; i < fileterWarehouse.size(); i++) {
			if (!fileterWarehouse.get(i).getValue().toString().contains(",")) {

				whName.add(fileterWarehouse.get(i).getValue().toString());
			}
		}

		// 获取districtName的值
		List<QueryFilterValue> fileterReservoir = queryVO.getFilterValue("districtName");
		districtName = new ArrayList<String>();
		for (int i = 0; i < fileterReservoir.size(); i++) {
			if (!fileterReservoir.get(i).getValue().toString().contains(",")) {

				districtName.add(fileterReservoir.get(i).getValue().toString());
			}
		}

		// 获取storageName的值
		List<QueryFilterValue> fileterLocation = queryVO.getFilterValue("storageName");
		storageName = new ArrayList<String>();
		for (int i = 0; i < fileterLocation.size(); i++) {
			if (!fileterLocation.get(i).getValue().toString().contains(",")) {

				storageName.add(fileterLocation.get(i).getValue().toString());
			}
		}

		// 获取supplierCode的值
		List<QueryFilterValue> fileterSupplierId = queryVO.getFilterValue("supplierName");
		supplierName = new ArrayList<String>();
		for (int i = 0; i < fileterSupplierId.size(); i++) {
			if (!fileterSupplierId.get(i).getValue().toString().contains(",")) {

				supplierName.add(fileterSupplierId.get(i).getValue().toString());
			}
		}

		// 物料SN状态
		List<QueryFilterValue> fileterStatus = queryVO.getFilterValue("status");
		status = new ArrayList<String>();
		for (int i = 0; i < fileterStatus.size(); i++) {
			if (!fileterStatus.get(i).getValue().toString().contains(",")) {

				status.add(fileterStatus.get(i).getValue().toString());
			}
		}

		// 物料分组
		List<QueryFilterValue> fileterItemGenre = queryVO.getFilterValue("itemGenre");
		itemGenre = new ArrayList<String>();
		for (int i = 0; i < fileterItemGenre.size(); i++) {
			if (!fileterItemGenre.get(i).getValue().toString().contains(",")) {

				itemGenre.add(fileterItemGenre.get(i).getValue().toString());
			}
		}

		// 存货类别
		List<QueryFilterValue> fileterItemType = queryVO.getFilterValue("itemType");
		itemType = new ArrayList<String>();
		for (int i = 0; i < fileterItemType.size(); i++) {
			if (!fileterItemType.get(i).getValue().toString().contains(",")) {

				itemType.add(fileterItemType.get(i).getValue().toString());
			}
		}

		// ABC类别
		List<QueryFilterValue> fileterAbcType = queryVO.getFilterValue("abcType");
		abcType = new ArrayList<String>();
		for (int i = 0; i < fileterAbcType.size(); i++) {
			if (!fileterAbcType.get(i).getValue().toString().contains(",")) {

				abcType.add(fileterAbcType.get(i).getValue().toString());
			}
		}

		// 生产分类
		List<QueryFilterValue> fileterItemAttr = queryVO.getFilterValue("itemAttr");
		itemAttr = new ArrayList<String>();
		for (int i = 0; i < fileterItemAttr.size(); i++) {
			if (!fileterItemAttr.get(i).getValue().toString().contains(",")) {

				itemAttr.add(fileterItemAttr.get(i).getValue().toString());
			}
		}

		// 是否冻结
		List<QueryFilterValue> fileterIsFreeze = queryVO.getFilterValue("isFreeze");
		isFreeze = new ArrayList<String>();
		for (int i = 0; i < fileterIsFreeze.size(); i++) {
			if (!fileterIsFreeze.get(i).getValue().toString().contains(",")) {

				isFreeze.add(fileterIsFreeze.get(i).getValue().toString());
			}
		}

		LOGGER.info("fileterValues0：{}", JsonKit.toJson(fileterValues));
		return super.dataBind(context, requestBody);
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
		SqlFilter sqlFilter = query.getSqlFilter();
		// 组织机构
		sqlFilter.replaceFieldName("dataAuth", "t.DATA_AUTH");
		// 物料SN
		sqlFilter.replaceFieldName("itemSn", "t.item_sn");
		// 物料品名
		sqlFilter.replaceFieldName("itemName", "t1.item_name");
		// 物料规格
		sqlFilter.replaceFieldName("itemSpec", "t1.item_spec");
		// 一级容器
		sqlFilter.replaceFieldName("packFirst", "t.pack_first");
		// 批次号
		sqlFilter.replaceFieldName("itemLot", "t.item_lot");
		// 入库单号
		sqlFilter.replaceFieldName("inDoc", "t.in_doc");
		// 出库单号
		sqlFilter.replaceFieldName("outDoc", "t.out_doc");
		sqlWhere = sqlFilter.buildWhereSql();
		if (sqlWhere.substring(1, sqlWhere.length() - 1).contains("(")
				&& sqlWhere.substring(1, sqlWhere.length() - 1).contains(")")) {

			sqlWhere = (sqlWhere.substring(1, sqlWhere.length() - 1)).replaceAll("\\([^\\(^\\)]*\\)", "");

		} else if (sqlWhere.contains("summaryMethod")) {

			sqlWhere = sqlWhere.replaceAll("\\([^\\(^\\)]*\\)", "");
		}
		sqlWhere = " where 1 = 1  AND " + sqlWhere;
		// 入库时间拼接
		if (instockTime != null && instockTime.size() > 0) {

			// TO_DATE(TO_CHAR(1672869966000 / (1000 * 60 * 60 * 24) +
			// TO_DATE('1970-01-01 08:00:00', 'YYYY-MM-DD HH24:MI:SS'), 'YYYY-MM-DD
			// HH24:MI:SS'),'YYYY-MM-DD HH24:MI:SS')

			sqlWhere = sqlWhere + " AND t.INSTOCK_TIME  > TO_DATE(TO_CHAR(" + instockTime.get(0)
					+ "/ (1000 * 60 * 60 * 24)+TO_DATE('1970-01-01 08:00:00', 'YYYY-MM-DD HH24:MI:SS'), 'YYYY-MM-DD HH24:MI:SS'),'YYYY-MM-DD HH24:MI:SS')"
					+ " and INSTOCK_TIME < TO_DATE(TO_CHAR(" + instockTime.get(1)
					+ "/ (1000 * 60 * 60 * 24)+TO_DATE('1970-01-01 08:00:00', 'YYYY-MM-DD HH24:MI:SS'), 'YYYY-MM-DD HH24:MI:SS'),'YYYY-MM-DD HH24:MI:SS') ";

		}
		// 物料号查询条件拼接
		if (itemCode != null && itemCode.size() > 0) {
			String item = itemCode.get(0);
			sqlWhere = sqlWhere + " AND  t1.item_code   like '%" + item + "%'";
		}
		// 仓库查询条件拼接
		if (whName != null && whName.size() > 0) {

			StringBuffer warehouseStr = new StringBuffer();
			for (int i = 0; i < whName.size(); i++) {
				if (i > 0) {
					warehouseStr.append(",");
				}
				warehouseStr.append("'").append(whName.get(i)).append("'");
			}

			sqlWhere = sqlWhere + " AND  t3.area_name  in ( " + warehouseStr + ")";

		}
		// 库区查询条件拼接
		if (districtName != null && districtName.size() > 0) {

			StringBuffer reservoirStr = new StringBuffer();
			for (int i = 0; i < districtName.size(); i++) {
				if (i > 0) {
					reservoirStr.append(",");
				}
				reservoirStr.append("'").append(districtName.get(i)).append("'");
			}

			sqlWhere = sqlWhere + " AND  t4.area_name  in ( " + reservoirStr + ")";

		}

		// 库位查询条件拼接
		if (storageName != null && storageName.size() > 0) {

			StringBuffer locationStr = new StringBuffer();
			for (int i = 0; i < storageName.size(); i++) {
				if (i > 0) {
					locationStr.append(",");
				}
				locationStr.append("'").append(storageName.get(i)).append("'");
			}

			sqlWhere = sqlWhere + " AND  t5.area_name  in ( " + locationStr + ")";

		}

		// 物料状态条件拼接
		if (status != null && status.size() > 0) {
			String statusStr = status.get(0);
			sqlWhere = sqlWhere + " AND t.status  like '%" + statusStr + "%'";
		}

		// 供应商条件拼接
		if (supplierName != null && supplierName.size() > 0) {
			String supplierIdStr = supplierName.get(0);
			sqlWhere = sqlWhere + " AND t6.supplier_name  like '%" + supplierIdStr + "%'";
		}

		// 物料分组
		// if (values.get(m).equals("5")) {
		if (itemGenre != null && itemGenre.size() > 0) {
			if (values.contains("5")) {
				StringBuffer itemGenreStr = new StringBuffer();
				for (int i = 0; i < itemGenre.size(); i++) {
					if (i > 0) {
						itemGenreStr.append(",");
					}
					itemGenreStr.append("'").append(itemGenre.get(i)).append("'");
				}

				sqlWhere = sqlWhere + " AND  b.code  in ( " + itemGenreStr + ")";
			} else {
				sqlWhere = sqlWhere + " AND  1 = 2 ";
			}
		}
		// }

		// 存货类别
		// if (values.get(m).equals("6")) {
		if (itemType != null && itemType.size() > 0) {
			if (values.contains("6")) {
				StringBuffer itemTypeStr = new StringBuffer();
				for (int i = 0; i < itemType.size(); i++) {
					if (i > 0) {
						itemTypeStr.append(",");
					}
					itemTypeStr.append("'").append(itemType.get(i)).append("'");
				}

				sqlWhere = sqlWhere + " AND  c.code  in ( " + itemTypeStr + ")";
			} else {
				sqlWhere = sqlWhere + " AND  1 = 2 ";
			}
		}

		if (abcType != null && abcType.size() > 0) {
			if (values.contains("8")) {
				StringBuffer abcTypeStr = new StringBuffer();
				for (int i = 0; i < abcType.size(); i++) {
					if (i > 0) {
						abcTypeStr.append(",");
					}
					abcTypeStr.append("'").append(abcType.get(i)).append("'");
				}

				sqlWhere = sqlWhere + " AND  d.code  in ( " + abcTypeStr + ")";

			} else {
				sqlWhere = sqlWhere + " AND  1 = 2 ";
			}

		}

		// 生产分类
		if (itemAttr != null && itemAttr.size() > 0) {
			String itemAttrStr = itemAttr.get(0);
			sqlWhere = sqlWhere + " AND a.code  like '%" + itemAttrStr + "%'";
		}

		// 是否冻结
		if (isFreeze != null && isFreeze.size() > 0) {
			String isFreezeStr = isFreeze.get(0);
			sqlWhere = sqlWhere + " AND t.is_freeze  like '%" + isFreezeStr + "%'";
		}

		for (int m = 0; m < 100; m++) {
			sqlWhere = sqlWhere.replace("AND  AND", "AND").replace("ANDAND", "AND");
		}

		sqlWhere = sqlWhere.trim();
		if (sqlWhere.substring(sqlWhere.length() - 3, sqlWhere.length()).equals("AND")) {

			sqlWhere = sqlWhere.substring(0, sqlWhere.length() - 3);
		}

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

		// 默认汇总方式(包含组织机构)
		String sql1 = "select \n" + 
				"       t.data_auth,\n" + 
				"			 t.DEPT_ID,\n" + 
				"			 t2.name,\n" + 
				"       t1.item_code itemCode,\n" + 
				"       t1.item_name itemName,\n" + 
				"       a.value itemAttr,a.code,\n" + 
				"       sum(t.item_qty) as itemQty ";

		String sql2 = " from T_WMS_STOCK_INFO t\n" + 
				"  LEFT JOIN t_co_item t1\n" + 
				"    ON t.item_code_id = t1.id\n" + 
				"   and t1.data_auth = t.data_auth\n" + 
				"  left join T_CO_ITEM_EXTEND ted\n" + 
				"	ON t1.id = ted.item_id\n" + 
				"	and t1.data_auth = ted.data_auth\n" + 
				"  left join sy_dept t2\n" + 
				"    on t2.id = t.data_auth\n" + 
				"  left join t_wms_area t3\n" + 
				"    on t3.id = t.WH_id\n" + 
				"   and t3.data_auth = t.data_auth\n" + 
				"  left join t_wms_area t4\n" + 
				"    on t4.id = t.DISTRICT_id\n" + 
				"   and t4.data_auth = t.data_auth\n" + 
				"  left join t_wms_area t5\n" + 
				"    on t5.id = t.STORAGE_id\n" + 
				"   and t5.data_auth = t.data_auth\n" + 
				"  left join t_co_supplier t6\n" + 
				"    on t6.id = t.SUPPLIER_id\n" + 
				"   and t.data_auth = t6.data_auth\n" + 
				"  left join t_co_customer t7\n" + 
				"    on t7.id = t.CUST_id\n" + 
				"   and t.data_auth = t7.data_auth\n" + 
				"  left join sy_dict_val a\n" + 
				"    on a.code = ted.ITEM_ATTR\n" + 
				"   and a.dict_code = 'ITEM_ATTR'\n" + 
				"  left join sy_dict_val b\n" + 
				"    on b.code = ted.ITEM_GENRE\n" + 
				"   and b.dict_code = 'ITEM_GENRE'\n" + 
				"  left join sy_dict_val c\n" + 
				"    on c.code = ted.ITEM_TYPE\n" + 
				"   and c.dict_code = 'ITEM_TYPE'\n" + 
				"  left join sy_dict_val d\n" + 
				"    on d.code = ted.ABC_TYPE\n" + 
				"   and d.dict_code = 'MATERIAL_ABC_TYPE'\n" + 
				"  left join sy_user t8\n" + 
				"    on t8.ID = t.INSTOCK_EMP\n" + 
				"  left join T_CO_ITEM_SN_INFO t9\n" + 
				"    on t9.ITEM_SN = T.ITEM_SN\n" + 
				"   AND T9.DATA_AUTH = T.DATA_AUTH\n" + 
				"  left join sy_user t10\n" + 
				"    on t10.ID = t.EDIT_USER\n" + 
				"  left join sy_dict_val f\n" + 
				"    on f.code = t9.ITEM_SN_SOURCE\n" + 
				"   and f.dict_code = 'ITEM_SN_SOURCE'";
		String groupSql = " GROUP BY t.data_auth,t.DEPT_ID,t2.name,t1.item_code,t1.item_name,a.value";

		if (values != null && values.size() > 0) {
			for (int i = 0; i < values.size(); i++) {
				if (values.get(i).equals("1")) { // 仓库汇总
					sql1 += ",t3.area_name whName";
					groupSql += ",t3.area_name";
				}

				if (values.get(i).equals("2")) { // 供应商
					sql1 += ",t6.supplier_name supplierName";
					groupSql += ",t6.supplier_name";
				}
				if (values.get(i).equals("3")) { // 客户汇总
					sql1 += ",t7.customer custName";
					groupSql += ",t7.customer";
				}

				if (values.get(i).equals("4")) { // 批次
					sql1 += ",t.ITEM_LOT itemLot";
					groupSql += ",t.ITEM_LOT";
				}
				if (values.get(i).equals("5")) { // 物料分组		
					sql1 += ",b.value itemGenre,b.code ";
					groupSql += ",b.value,b.code";
				}

				if (values.get(i).equals("6")) { // 存货类别
					sql1 += ",c.value itemType,c.code";
					groupSql += ",c.value,c.code";
				}

//				if (values.get(i).equals("7")) { // 机型
//					sql2 += " LEFT JOIN t_co_item t8 ON t8.id=t.ITEM_CODE_ID ";
//					sql1 += ",t8.ITEM_MODEL ITEM_MODEL ";
//					groupSql += ",t8.ITEM_MODEL ";
//				}

				if (values.get(i).equals("8")) { // 物料ABC类
					sql1 += ",d.value abcType,d.code";
					groupSql += ",d.value,d.code";
				}

				if (values.get(i).equals("9")) { // 物料状态AA
					sql1 += ",t.status status";
					groupSql += ",t.status";
				}

			}
		}

		sql = sql1 + sql2 + sqlWhere + groupSql;
		return super.query(context, queryContext, sql, sqlParamMap);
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
}