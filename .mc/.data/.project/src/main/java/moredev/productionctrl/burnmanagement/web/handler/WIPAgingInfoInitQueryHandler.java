package moredev.productionctrl.burnmanagement.web.handler;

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

import moredev.wmsinfo.wmsmanage.itemlock.web.handler.WMSMidLightInfoInitQueryHandler;
/**
*
* @author 江楚
* 2023-06-16
*/
@DynamicQueryHandler(pageCode = "standard_f98a6765797a42489ddacc328aa6b1d8",areaCode = "table_0ykg3dkep71")
public class WIPAgingInfoInitQueryHandler  extends AbstractQueryHandlerAdapter {
	private static final Logger log = LoggerFactory.getLogger(WMSMidLightInfoInitQueryHandler.class);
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
		super.generatorSql(context, queryContext);
    // 2024/07/31 lj #39737 增加与制令单、产品BOM和物料的关联，查询物料信息
    queryContext.setSqlSelect("SELECT\n" +
				"\t\"wipAgingInfo\".CREATE_TIME AS CREATETIME,\n" +
				"\t\"wipAgingInfo\".DATA_VERSION AS DATAVERSION,\n" +
				"\t\"wipAgingInfo\".EDIT_USER AS EDITUSER,\n" +
				"\t\"wipAgingInfo\".DEPT_ID AS DEPTID,\n" +
				"\t\"wipAgingInfo\".DATA_AUTH AS DATAAUTH,\n" +
				"\t\"wipAgingInfo\".CREATE_USER AS CREATEUSER,\n" +
				"\t\"wipAgingInfo\".ID AS ID,\n" +
				"\t\"wipAgingInfo\".PRO_SN AS PROSN,\n" +
				"\t\"wipAgingInfo\".MO_NUMBER AS MONUMBER,\n" +
				"\t\"wipAgingInfo\".AGING_INTERVAL AS AGINGINTERVAL,\n" +
				"\tROUND( \"wipAgingInfo\".REAL_AGING_INTERVAL, 2 ) AS REALAGINGINTERVAL,\n" +
				"\t\"T1\".NAME AS BEGINUSER,\n" +
				"\t\"wipAgingInfo\".BEGIN_TIME AS BEGINTIME,\n" +
				"\t\"T2\".NAME AS ENDUSER,\n" +
				"\t\"wipAgingInfo\".END_TIME AS ENDTIME,\n" +
				"\t\"dataAuth\".NAME AS DATAAUTH_NAME,\n" +
				"\t\"area\".AREA_NAME AS AREA_AREANAME,\n" +
				"\t\"ca\".AREA_NAME AS CA_AREANAME,\n" +
				"\t\"area\".DATA_VERSION AS AREA_DATAVERSION,\n" +
				"\t\"ca\".DATA_VERSION AS CA_DATAVERSION,\n" +
				"\t\"CoItem\".ITEM_CODE AS TPMB_COBOM_COITEM_ITEMCODE,\n" +
				"\t\"CoItem\".ITEM_NAME AS TPMB_COBOM_COITEM_ITEMNAME,\n" +
				"\t\"CoItem\".ITEM_SPEC AS TPMB_COBOM_COITEM_ITEMSPEC \n" +
				"FROM\n" +
				"\tT_WIP_AGING_INFO \"wipAgingInfo\"\n" +
				"\tLEFT JOIN SY_DEPT \"dataAuth\" ON \"wipAgingInfo\".DATA_AUTH = \"dataAuth\".ID\n" +
				"\tLEFT JOIN T_CO_AREA \"area\" ON \"wipAgingInfo\".BEGIN_WORK_STATIONID = \"area\".ID\n" +
				"\tLEFT JOIN T_CO_AREA \"ca\" ON \"wipAgingInfo\".END_WORK_STATIONID = \"ca\".ID\n" +
				"\tLEFT JOIN SY_USER \"T1\" ON \"T1\".ID = \"wipAgingInfo\".CREATE_USER\n" +
				"\tLEFT JOIN SY_USER \"T2\" ON \"T2\".ID = \"wipAgingInfo\".END_USER\n" +
				"\tLEFT JOIN T_PM_MO_BASE \"tpmb\" ON \"wipAgingInfo\".MO_NUMBER = \"tpmb\".MO_NUMBER \n" +
				"\tAND \"wipAgingInfo\".DATA_AUTH = \"tpmb\".DATA_AUTH\n" +
				"\tLEFT JOIN T_CO_BOM \"coBom\" ON \"tpmb\".MODEL_CODE_ID = \"coBom\".ID\n" +
				"\tLEFT JOIN T_CO_ITEM \"CoItem\" ON \"CoItem\".ID = \"coBom\".ITEM_CODE_ID");
		String generatorSql = super.generatorSql(context, queryContext);
		return generatorSql;
     //return super.generatorSql(context, queryContext);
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
		List<QueryRowData> datas = super.dataPermission(context, queryContext, result);
//		  datas.forEach(action->{ String itemValue =
//			(String)action.getItemValue("realAgingInterval");
//	  		if(StrUtil.isNotEmpty(itemValue)) {
//	  			int strLength = itemValue.indexOf('.');
//	  			action.setItemValue("realAgingInterval", itemValue.substring(0, strLength+2)); 
//	  		} 
//
//		  });
		  
		return  datas;
	}
}