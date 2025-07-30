package moredev.wmsinfo.oveninfo.web.handler;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.DateKit;

@DynamicQueryHandler(pageCode = "pageOvenLogList",areaCode = "blockOvenLogList")
public class OvenLogQueryHandler extends AbstractQueryHandlerAdapter {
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
		return super.query(context, dynamicQueryContext, sql, sqlParamMap);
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
		long scale = 60 * 60 * 1000;
		for (QueryRowData queryRowData : result) {
			Object ovenTiming = queryRowData.getItemValue("ovenTiming"); // 烘烤设定时长
			Object ovenBegin = queryRowData.getItemValue("ovenBegin"); // 烘烤开始时间
			Object ovenEnd = queryRowData.getItemValue("ovenEnd"); // 预计结束时间
			if (null == ovenEnd && null != ovenBegin) {
				Calendar calendar = DateKit.calendar((Date) ovenBegin);
				if (null != ovenTiming) {
					BigDecimal[] days = new BigDecimal(ovenTiming.toString()).divideAndRemainder(new BigDecimal(24));
					BigDecimal day = days[0]; // 天数
					BigDecimal[] hours = days[1].divideAndRemainder(new BigDecimal(1));
					BigDecimal hour = hours[0]; // 小时数
					BigDecimal millSecond = hours[1].multiply(new BigDecimal(scale)); // 小时余数转换为毫秒
					calendar.add(Calendar.DAY_OF_MONTH, day.intValue());
					calendar.add(Calendar.HOUR, hour.intValue());
					calendar.add(Calendar.MILLISECOND, millSecond.intValue());
					ovenEnd = calendar.getTime(); // 预计结束时间
				}
			}
			queryRowData.setItemValue("ovenEnd", ovenEnd);
			}
		return super.dataPermission(context, dynamicQueryContext, result);
	}
}