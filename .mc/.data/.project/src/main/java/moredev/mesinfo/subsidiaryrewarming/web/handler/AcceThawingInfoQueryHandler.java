package moredev.mesinfo.subsidiaryrewarming.web.handler;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;

import cn.hutool.core.date.DateUtil;
import net.bytebuddy.asm.Advice.This;
/**
*
* @author yhp
* 2023-08-11
*/
@DynamicQueryHandler(pageCode = "pageAcceThawing",areaCode = "tableMain")
public class AcceThawingInfoQueryHandler  extends AbstractQueryHandlerAdapter {
	
	private Logger logging = LoggerFactory.getLogger(This.class);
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
		List<QueryRowData> data = super.dataPermission(context, queryContext, result);
		for (int i = 0; i < data.size(); i++) {
			QueryRowData rowData = data.get(i);
			String thawingBegin = String.valueOf(rowData.getItemValue("thawingBegin"));
			String thawingEnd = String.valueOf(rowData.getItemValue("thawingEnd"));
			String thawingMax = String.valueOf(rowData.getItemValue("thawingMax"));
			String thawingMin = StrKit.toString(rowData.getItemValue("thawingMin"));
			String thawingStatus = null;
			BigDecimal decimal = new BigDecimal(thawingMin);
			if(thawingBegin != ""  && thawingMax != "" ){
				//1回温中 2回温结束  3回温超时
				if(thawingEnd != "" && !"null".equals(thawingEnd)){
					LocalDateTime begin = DateUtil.parseLocalDateTime(thawingBegin);
					LocalDateTime end = DateUtil.parseLocalDateTime(thawingEnd);
					Duration duration = Duration.between(begin, end);
					if(duration.toMinutes() > Long.valueOf(thawingMax)) {
						thawingStatus = "3";
					}else {
						thawingStatus = "2";
					}
				}else {
					LocalDateTime begin = DateUtil.parseLocalDateTime(thawingBegin);
					LocalDateTime end = LocalDateTime.now();
					Duration duration = Duration.between(begin, end);
					if(duration.toMinutes() > Long.valueOf(thawingMax)) {
						thawingStatus = "3";
					} 
					//修改decimal.longValue() 为Long.valueOf(thawingMax)
					else if (duration.toMinutes() < decimal.longValue() ) {
						thawingStatus = "1";
					}else{
						thawingStatus = "2";
					}
				}
			}else {
				//2023年10月30日 修改1为9
				thawingStatus = "9";
			}
			if(null != thawingStatus) {
				rowData.setItemValue("thawingStatus",thawingStatus);
			}
			logging.error("==========AcceThawingInfoQueryHandler->thawingStatus:" + thawingStatus);
			logging.info("==========AcceThawingInfoQueryHandler->thawingStatus:" + thawingStatus);
		}
		return data;
	}
}