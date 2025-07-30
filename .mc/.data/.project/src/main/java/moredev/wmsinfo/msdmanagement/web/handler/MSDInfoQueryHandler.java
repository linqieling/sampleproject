package moredev.wmsinfo.msdmanagement.web.handler;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

import cn.hutool.core.date.DateUnit;

@DynamicQueryHandler(pageCode = "pageMSDInfoList",areaCode = "blockMSDInfoList")
public class MSDInfoQueryHandler  extends AbstractQueryHandlerAdapter {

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
		for (QueryRowData queryRowData : result) {
			// 累计烘烤次数
//			Object bakeTimes = queryRowData.getItemValue("bakeTimes");
			// 烘烤总时长
			Object bakeLimit = queryRowData.getItemValue("bakeLimit");
			// 烘烤衰减
//			Object bakeDecay = queryRowData.getItemValue("bakeDecay");
			String status = queryRowData.getItemValue("status").toString();
			String bakeHours = "";
//			if (null != bakeTimes && null != bakeLimit && null != bakeDecay && !"".equals(bakeTimes)
//					&& !"".equals(bakeLimit) && !"".equals(bakeDecay)) {
//				BigDecimal finnalPercent = new BigDecimal(1);
//				BigDecimal percent = new BigDecimal(100).subtract(new BigDecimal(bakeDecay.toString()));
//				percent = percent.movePointLeft(2);
//				int times = (new BigDecimal(bakeTimes.toString()) ).intValue();
//				for (int i = 0; i < times; i++) {
//					finnalPercent = finnalPercent.multiply(percent);
//				}
//				bakeHours = new BigDecimal(bakeLimit.toString()).multiply(finnalPercent)
//						.setScale(2, RoundingMode.HALF_UP).toString();
//			} else if (null != bakeLimit && !"".equals(bakeLimit)) {
//				bakeHours = bakeLimit.toString();
//			}

			if (null != bakeLimit && !"".equals(bakeLimit)) {
				bakeHours = bakeLimit.toString();
			}
			queryRowData.setItemValue("bakeHours", bakeHours);
			
			if ("1".equals(status)) { // 拆封
				Object object = queryRowData.get("exposureTime");
				if (null != object) {
					Date exposureTime = (Date) object;
					Object exposureTotal = queryRowData.get("exposureTotal");
					String total = exposureTotal == null ? "0" : exposureTotal.toString();
					long between = DateKit.between(exposureTime, new Date(), DateUnit.MS);
					BigDecimal singleExposureTotal = new BigDecimal(between).divide(new BigDecimal(60 * 60 * 1000), 2,
							RoundingMode.HALF_UP);
					queryRowData.setItemValue("singleExposureTotal", singleExposureTotal);
					queryRowData.setItemValue("exposureTotal", new BigDecimal(total).add(singleExposureTotal));
				}
			} else if ("3".equals(status)) { // 烘烤
				Object object = queryRowData.get("bakeTime");
				if (null != object) {
					Date bakeTime = (Date) object;
					Object bakeTotal = queryRowData.get("bakeTotal");
					Object bakeTimingObj = queryRowData.get("bakeTiming");
					String total = bakeTotal == null ? "0" : bakeTotal.toString();
					long between = DateKit.between(bakeTime, new Date(), DateUnit.MS);
					BigDecimal singlebakeTotal = new BigDecimal(between).divide(new BigDecimal(60 * 60 * 1000), 2,
							RoundingMode.HALF_UP);
					if (bakeTimingObj != null) {
						BigDecimal bakeTiming = (BigDecimal) bakeTimingObj;
						singlebakeTotal = singlebakeTotal.compareTo(bakeTiming) > 0 ? bakeTiming : singlebakeTotal;
					}
					queryRowData.setItemValue("bakeTotal", new BigDecimal(total).add(singlebakeTotal));
				}
			}
		}
		return super.dataPermission(context, dynamicQueryContext, result);
	}
}