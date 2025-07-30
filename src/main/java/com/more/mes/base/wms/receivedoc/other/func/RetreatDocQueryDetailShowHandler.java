package com.more.mes.base.wms.receivedoc.other.func;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;

import java.util.List;
import java.util.Map;
/**
*
* @author mkc
* 2023-04-18
*/
@DynamicQueryHandler(pageCode = "pageProductionShow",areaCode = "bzgeyn5zhlq")
public class  RetreatDocQueryDetailShowHandler extends AbstractQueryHandlerAdapter {
	/**
	* 数据接收处理,可以得到浏览器提交的body参数
	* <br/>可以做一些Http的头部校验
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
	* 数据绑定处理，可以得到body参数的Java实体实例
	* <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
	*
	* @param context     请求上下文
	* @param requestBody 请求body字符串
	* @return 请求body的实体对象
	* @throws Exception
	*/
	@Override
	public DynamicQuery dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}
	/**
	* 生成查询上下文
	* <br/>通过请求body生成查询的sql语句的各个组成部分
	*
	* @param context 请求上下文
	* @param query   请求body的实体对象
	* @return 查询上下文实体对象
	* @throws Exception
	*/
	@Override
	public DynamicQueryContext buildQueryContext(OpenRequestContext context, DynamicQuery query) throws Exception {
		return super.buildQueryContext(context, query);
	}
	/**
	* 数据有效性校验处理
	* <br/>可以对请求的数据做些校验逻辑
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
	* 数据行权限过滤
	* <br/>可以根据数据行列权限配置自行拼接一些过滤条件
	* <br/>例如：queryContext.setSqlWhere(queryContext.getSqlWhere()+" AND dataAuth = '1234'");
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
	* 生成最终的查询的sql
	* <br/>可以改写这个逻辑，返回需要的sql语句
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
	public PagingResult<QueryRowData> query(OpenRequestContext context, DynamicQueryContext queryContext, String sql, Map<String, Object> sqlParamMap) throws Exception {
			//制令单和领料单都是用的同一个字段CONNECTDOC，表单上无法添加不是关联的字段，所以先修改SQL处理
		sql = "SELECT\n" + 
        		"	\"wmsReceiveItem\".CREATE_TIME AS CREATETIME,\n" + 
        		"	\"wmsReceiveItem\".DATA_VERSION AS DATAVERSION,\n" + 
        		"	\"wmsReceiveItem\".EDIT_USER AS EDITUSER,\n" + 
        		"	\"wmsReceiveItem\".DEPT_ID AS DEPTID,\n" + 
        		"	\"wmsReceiveItem\".DATA_AUTH AS DATAAUTH,\n" + 
        		"	\"wmsReceiveItem\".CREATE_USER AS CREATEUSER,\n" + 
        		"	\"wmsReceiveItem\".ID AS ID,\n" + 
        		"	\"wmsReceiveItem\".STATUS AS STATUS,\n" + 
        		"	\"wmsReceiveItem\".ITEM_SEQ AS ITEMSEQ,\n" + 
        		"	\"wmsReceiveItem\".PLAN_QTY AS PLANQTY,\n" + 
        		"	\"wmsReceiveItem\".WH_ID AS WHID,\n" + 
        		"	\"wmsReceiveItem\".CONNECT_DOC AS CONNECTDOC,\n" + 
        		"	PMB.MO_NUMBER AS \"conMoNumber\",\n" + 
        		"	WOD.DOC_NO AS \"conDocNo\",\n" + 
        		"	\"wmsReceiveItem\".MEMO AS MEMO,\n" + 
        		"	\"wmsReceiveItem\".ITEM_CODE_ID AS ITEMCODEID,\n" + 
        		"	\"coItem\".ITEM_CODE AS COITEM_ITEMCODE,\n" + 
      			"	\"coItem\".ITEM_NAME AS COITEM_ITEMNAME,\n" + 
      			"	\"coItem\".ITEM_SPEC AS COITEM_ITEMSPEC,\n" + 
        		"	\"coItem\".DATA_VERSION AS COITEM_DATAVERSION\n" + 
        		"FROM\n" + 
        		"	T_WMS_RECEIVE_ITEM \"wmsReceiveItem\"\n" + 
        		"LEFT JOIN T_CO_ITEM \"coItem\" ON\n" + 
        		"	\"wmsReceiveItem\".ITEM_CODE_ID = \"coItem\".ID\n" + 
        		"LEFT JOIN T_PM_MO_BASE PMB ON\n" + 
        		"	\"wmsReceiveItem\".CONNECT_DOC = PMB.MO_NUMBER\n" + 
        		"	AND \"wmsReceiveItem\".DATA_AUTH = PMB.DATA_AUTH\n" + 
        		"LEFT JOIN T_WMS_OUTSTOCK_DOC WOD ON\n" + 
        		"	\"wmsReceiveItem\".CONNECT_DOC = WOD.DOC_NO\n" + 
        		"	AND \"wmsReceiveItem\".DATA_AUTH = WOD.DATA_AUTH\n" + 
        		"WHERE\n" + 
        		"	\"wmsReceiveItem\".RECEIVE_DOC_ID = (\n" + 
        		"		:p_0\n" + 
        		"	)\n" + 
        		"ORDER BY\n" + 
        		"	CREATETIME DESC";
    	return super.query(context, queryContext, sql, sqlParamMap);
	}
	/**
	* 数据列权限处理
	* <br/>查询结果后处理，可以用于行列数据的过滤，比如根据某些条件置空一些值
	*
	* @param context      请求上下文
	* @param queryContext 查询上下文实体对象
	* @param result       查询到的结果数据
	* @return 查询到的结果数据（可以是新的也可以是旧的）
	* @throws Exception
	*/
	@Override
	public List<QueryRowData> dataPermission(OpenRequestContext context, DynamicQueryContext queryContext, List<QueryRowData> result) throws Exception {
		return super.dataPermission(context, queryContext, result);
	}
}