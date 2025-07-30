package moredev.baseinfo.configurationcenter.production.workshop.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.core.query.SqlFilter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryFilterValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.fw.sdk.sql.SqlFilterBuilder;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;

import com.more.fw.api.mvc.annotation.DynamicQueryHandler;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author 陈国琛 2023-03-29
 */
@DynamicQueryHandler(pageCode = "pageWorkShopList", areaCode = "blockWorkShopList")
public class WorkShopListQueryHandler extends AbstractQueryHandlerAdapter {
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
		QueryFilterValue id = query.getFirstFilterValue("id");
		QueryFilterValue parentId = query.getFirstFilterValue("parentId");
		QueryFilterValue areaSn = query.getFirstFilterValue("areaSn");
		QueryFilterValue areaName = query.getFirstFilterValue("areaName");
		List<QueryFilterValue> dataAuthList = query.getFilterValue("dataAuth");
		query.setSqlFilter(SqlFilterBuilder.create());
		SqlFilter filter1 = query.getSqlFilter();
		if (id != null && parentId != null) {
			SqlFilter filter = SqlFilterBuilder.create();
			filter.eq("id", parentId.getValue()).or().eq("parentId", parentId.getValue());
			filter1.and(filter);
		} else {
			if (areaName != null) {
				SqlFilter filter = SqlFilterBuilder.create();
				IWrapper<CoArea> iWrapper = WrapperBuilder.create(CoArea.class).eq(CoArea::getAreaName,
						areaName.getValue());
				String _id = context.getDaoSupport().findAll(iWrapper).get(0).getId();
				filter.eq("id", _id).or().eq("parentId", _id);
				filter1.and(filter);
			}
			if (id != null) {
				SqlFilter filter = SqlFilterBuilder.create();
				filter.eq("id", id.getValue()).or().eq("parentId", id.getValue());
				filter1.and(filter);
			}
			if (areaSn != null) {
				SqlFilter filter = SqlFilterBuilder.create();
				IWrapper<CoArea> iWrapper = WrapperBuilder.create(CoArea.class).eq(CoArea::getAreaSn,
						areaSn.getValue());
				String _id = context.getDaoSupport().findAll(iWrapper).get(0).getId();
				filter.eq("id", _id).or().eq("parentId", _id);
				filter1.and(filter);
			}
			if (dataAuthList != null && dataAuthList.size() > 0) {
				List<String> authList = dataAuthList.stream().map(n -> StrKit.toString(n.getValue()))
						.collect(Collectors.toList());
				SqlFilter filter = SqlFilterBuilder.create();
				filter.in("dataAuth", Arrays.asList(authList.toArray()));
				filter1.and(filter);
			}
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
		List<QueryRowData> data = super.dataPermission(context, queryContext, result);
		for (int i = 0; i < data.size(); i++) {
			QueryRowData rowData = data.get(i);
			Object object = rowData.getItemValue("areaType");
			if (null != object) {
				String status = object.toString();
				if (status.equals("0")) { // 操作中状态隐藏修改、删除、供应链同步
					rowData.setOperateAclByDocumentElementId("btnUpdateWorkShopChild", false);
				} else {
					rowData.setOperateAclByDocumentElementId("btnUpdateWorkShop", false);
				}
			}
		}
		return data;
	}
}