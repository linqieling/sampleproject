package com.more.mes.base.wms.scrap.func;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.more.buss.db.wms.scrap.ScrapDetail;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

/**
 * 
 * @ClassName: ScrapDocQueryHandler
 * @Description: 报废管理查询列表handler
 * @author wangxiang
 * @date 2023-01-04 09:45:48
 */
@DynamicQueryHandler(pageCode = "pageScrapDoc",areaCode = "blockScrapDoc")
public class ScrapDocQueryHandler  extends AbstractQueryHandlerAdapter {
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
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<QueryRowData> query = super.query(context, dynamicQueryContext, sql, sqlParamMap);
		List<QueryRowData> items = query.getItems();
		items.stream().forEach(n -> {
			String id = StrKit.toString(n.getItemValue("id"));
			IWrapper<ScrapDetail> sWrapper = WrapperBuilder.create(ScrapDetail.class);
			sWrapper.eq(ScrapDetail::getDocId,id);
			List<ScrapDetail> scrapDetails = daoSupport.queryForBeanList(sWrapper);
			if (scrapDetails.size()>0) {
				//计算总的报废数量
				BigDecimal scrapQtySum = scrapDetails.stream()
					    .map(ScrapDetail::getScrapQty)
					    .reduce(BigDecimal.ZERO, BigDecimal::add);
				n.setItemValue("scrapQtySum", scrapQtySum);
			}
			
		});
		return query;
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
	public List<QueryRowData> dataPermission(OpenRequestContext context, DynamicQueryContext dynamicQueryContext, List<QueryRowData> result) throws Exception {
		List<QueryRowData> data = super.dataPermission(context, dynamicQueryContext, result);
		for (int i = 0; i < data.size(); i++) {
			QueryRowData rowData = data.get(i);
			Object object = rowData.getItemValue("docStatus");
			if (null != object) {
				String status = object.toString();
				if (status.equals("1")) { // 开立状态不允许发起审核，审核
					rowData.setOperateAclByDocumentElementId("btnInitiateAudit", false);
					rowData.setOperateAclByDocumentElementId("btnAudit", false);
				} else if (status.equals("2")) { // 操作中状态隐藏修改、删除、审核
//					rowData.setOperateAclByDocumentElementId("btnEdit", false);
//					rowData.setOperateAclByDocumentElementId("btnDelete", false);
					rowData.setOperateAclByDocumentElementId("btnAudit", false);
				} else if (status.equals("3")) { // 发起审核状态 隐藏修改、删除、发起审核
					rowData.setOperateAclByDocumentElementId("btnEdit", false);
					rowData.setOperateAclByDocumentElementId("btnDelete", false);
					rowData.setOperateAclByDocumentElementId("btnInitiateAudit", false);
				}else {//隐藏修改、删除、发起审核、审核
					rowData.setOperateAclByDocumentElementId("btnEdit", false);
					rowData.setOperateAclByDocumentElementId("btnDelete", false);
					rowData.setOperateAclByDocumentElementId("btnAudit", false);
					rowData.setOperateAclByDocumentElementId("btnInitiateAudit", false);
				}
			}
		}
		return data;
	}
}