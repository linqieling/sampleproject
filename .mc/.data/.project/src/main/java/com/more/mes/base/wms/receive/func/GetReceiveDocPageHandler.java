package com.more.mes.base.wms.receive.func;

import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.pager.PagingResult;

/**
 * @Title 完工入库查询
 * @Description 完工入库查询
 * @ClassName GetReceiveDocPageHandler
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
@DynamicQueryHandler(pageCode = "standard_353037c16a854e8991bb89b52b53c6a1",areaCode = "block_xh7ny3yiss5")
public class GetReceiveDocPageHandler extends AbstractQueryHandlerAdapter {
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
	public DynamicQueryContext buildQueryContext(OpenRequestContext context, DynamicQuery queryVO) throws Exception {
		return super.buildQueryContext(context, queryVO);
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
	public void dataValidate(OpenRequestContext context, DynamicQuery queryVO) throws Exception {
		super.dataValidate(context, queryVO);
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
	public String generatorSql(OpenRequestContext context, DynamicQueryContext dynamicQueryContext) throws Exception {
//		String sql = "SELECT \"wmsReceiveDoc\".ID AS ID,\"wmsReceiveDoc\".CREATE_USER AS CREATEUSER,"
//				+ "\"wmsReceiveDoc\".EDIT_USER AS EDITUSER,\"wmsReceiveDoc\".DEPT_ID AS DEPTID,"
//				+ "\"wmsReceiveDoc\".DATA_AUTH AS DATAAUTH,\"wmsReceiveDoc\".CREATE_TIME AS CREATETIME,"
//				+ "\"dataAuth\".NAME AS DATAAUTH_NAME,\"wmsReceiveDoc\".DOC_NO AS DOCNO,"
//				+ "t.DISPATCH_NAME AS DISPATCHSN,\"wmsReceiveDoc\".DOC_STATUS AS DOCSTATUS,"
//				+ "\"wmsReceiveDoc\".IS_URGENT AS ISURGENT,\"wmsReceiveDoc\".IS_UPLOAD_ERP AS ISUPLOADERP,"
//				+ "\"wmsReceiveDoc\".PLAN_RECEIVE_DATE AS PLANRECEIVEDATE,\"wmsReceiveDoc\".RECEIVE_DATE "
//				+ "AS RECEIVEDATE,\"createUser\".NAME AS CREATEUSER_NAME "
//				+ "FROM T_WMS_RECEIVE_DOC \"wmsReceiveDoc\" LEFT JOIN SY_DEPT \"dataAuth\" ON "
//				+ "\"wmsReceiveDoc\".DATA_AUTH = \"dataAuth\".ID LEFT JOIN SY_USER \"createUser\" ON "
//				+ "\"wmsReceiveDoc\".CREATE_USER = \"createUser\".ID left join T_WMS_DOC_DISPATCH_TYPE t "
//				+ "on t.DISPATCH_SN = \"wmsReceiveDoc\".DISPATCH_SN and t.data_auth = "
//				+ "\"wmsReceiveDoc\".data_auth and t.DOC_TYPE_SN = \"wmsReceiveDoc\".doc_type";
//		dynamicQueryContext.setSqlSelect(sql);
//		String sqlWhere = dynamicQueryContext.getSqlWhere();
//		if(StringUtils.isBlank(sqlWhere)) {
//			sqlWhere = " \"wmsReceiveDoc\".DOC_TYPE = (:docType) ";
//		}else {
//			sqlWhere += " and \"wmsReceiveDoc\".DOC_TYPE = (:docType) ";
//		}
//		dynamicQueryContext.setSqlWhere(sqlWhere);
		return super.generatorSql(context, dynamicQueryContext);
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
	public PagingResult<QueryRowData> query(OpenRequestContext context, DynamicQueryContext dynamicQueryContext, String sql, Map<String, Object> sqlParamMap) throws Exception {
		//sqlParamMap.put("docType", "DJ05");
		return super.query(context, dynamicQueryContext, sql, sqlParamMap);
	}
	/**
	 * @Description 根据状态隐藏部分按钮
	 * @param context      请求上下文
	 * @param queryContext 查询上下文实体对象
	 * @param result       查询到的结果数据
	 * @return 查询到的结果数据（可以是新的也可以是旧的）
	 * @throws Exception
	 */
	@Override
	public List<QueryRowData> dataPermission(OpenRequestContext context, DynamicQueryContext dynamicQueryContext, List<QueryRowData> result) throws Exception {
		List<QueryRowData> data = super.dataPermission(context, dynamicQueryContext, result);
		for (int i = 0; i < data.size(); i++) {
			QueryRowData rowData = data.get(i);
			Object object = rowData.getItemValue("docStatus");

			if (null != object) {
				String docStatus = object.toString();
				if (docStatus.equals("1")) { // 开立状态隐藏打印、关结、查询SN清单
					rowData.setOperateAclByDocumentElementId("btnPrint", false);
					rowData.setOperateAclByDocumentElementId("btnClosing", false);
					rowData.setOperateAclByDocumentElementId("btnCheckBillOfSN", false);
				} else if (docStatus.equals("2")) { // 操作中状态隐藏修改、删除、回传
					rowData.setOperateAclByDocumentElementId("btnEdit", false);
					rowData.setOperateAclByDocumentElementId("btnDelete", false);
					rowData.setOperateAclByDocumentElementId("btnEcho", false);
				} else { // 关结状态隐藏修改、删除、关结、回传
					rowData.setOperateAclByDocumentElementId("btnEdit", false);
					rowData.setOperateAclByDocumentElementId("btnDelete", false);
					rowData.setOperateAclByDocumentElementId("btnClosing", false);
					rowData.setOperateAclByDocumentElementId("btnEcho", false);
					rowData.setOperateAclByDocumentElementId("btnImport", false);
				}
			}
		}
		return data;
	}
}