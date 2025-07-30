package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.handler;

import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

/**
 *
 * @author 陈国琛 2023-08-11
 */
@DynamicQueryHandler(pageCode = "pageToolMaintenance", areaCode = "tableToolMaintenance")
public class ToolMaintenanceQueryHandler extends AbstractQueryHandlerAdapter {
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
		String maintainStateSql="";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			maintainStateSql +=", CASE WHEN coalesce(\"fixtureStockInfo\".USE_COUNT,0) >= coalesce(\"fixtureStockInfo\".MAINTAIN_COUNT,0) -coalesce(\"fixtureStockInfo\".REMIND_COUNT,0) THEN '2'\n" + 
					"        WHEN coalesce(\"fixtureStockInfo\".USE_COUNT,0) >coalesce(\"fixtureStockInfo\".MAINTAIN_COUNT,0) THEN '3'\n" + 
					"        ELSE '1' END AS maintainStatus";
		}else {
			maintainStateSql +=" , CASE WHEN NVL(\"fixtureStockInfo\".USE_COUNT,0) >= NVL(\"fixtureStockInfo\".MAINTAIN_COUNT,0) -NVL(\"fixtureStockInfo\".REMIND_COUNT,0) THEN '2'\n" + 
					"        WHEN NVL(\"fixtureStockInfo\".USE_COUNT,0) >NVL(\"fixtureStockInfo\".MAINTAIN_COUNT,0) THEN '3'\n" + 
					"        ELSE '1' END AS maintainStatus ";
		}
		
		String sqlDbType="SELECT \"fixtureStockInfo\".CREATE_TIME    AS CREATETIME,\n" + 
				"       \"fixtureStockInfo\".DATA_VERSION   AS DATAVERSION,\n" + 
				"       \"fixtureStockInfo\".EDIT_USER      AS EDITUSER,\n" + 
				"       \"fixtureStockInfo\".DEPT_ID        AS DEPTID,\n" + 
				"       \"fixtureStockInfo\".DATA_AUTH      AS DATAAUTH,\n" + 
				"       \"fixtureStockInfo\".CREATE_USER    AS CREATEUSER,\n" + 
				"       \"fixtureStockInfo\".ID             AS ID,\n" + 
				"       \"fixtureStockInfo\".ITEM_SN        AS ITEMSN,\n" + 
				"       \"fixtureStockInfo\".STATUS         AS STATUS,\n" + 
				"       \"fixtureStockInfo\".INSTOCK_TIME   AS INSTOCKTIME,\n" + 
				"       \"fixtureStockInfo\".USE_COUNT      AS USECOUNT,\n" + 
				"       \"fixtureStockInfo\".EDIT_TIME      AS EDITTIME,\n" + 
				"       \"fixtureStockInfo\".ITEM_CODE_ID   AS ITEMCODEID,\n" + 
				"       \"fixtureStockInfo\".MAINTAIN_COUNT AS MAINTAINCOUNT,\n" + 
				"       \"fixtureStockInfo\".REMIND_COUNT   AS REMINDCOUNT,\n" + 
				"       \"fixtureStockInfo\".FLATNESS   	AS FLATNESS,\n"
				+ "       \"fixtureStockInfo\".TINCKNESS   	AS TINCKNESS,\n"
				+ "       \"fixtureStockInfo\".TENSION_LT   	AS TENSIONLT,\n"
				+ "       \"fixtureStockInfo\".TENSION_LB   	AS TENSIONLB,\n"
				+ "       \"fixtureStockInfo\".TENSION_C   	AS TENSIONC,\n"
				+ "       \"fixtureStockInfo\".TENSION_RT   	AS TENSIONRT,\n"
				+ "       \"fixtureStockInfo\".TENSION_RB  	AS TENSIONRB,\n"
				+ 
				"       \"dataAuth\".NAME                   AS DATAAUTH_NAME,\n" + 
				"       \"coItem\".ITEM_TYPE                AS COITEM_ITEMTYPE,\n" + 
				"       \"instockEmp\".NAME                 AS INSTOCKEMP_NAME,\n" + 
				"       \"ID\".AREA_NAME                    AS ID_AREANAME,\n" + 
				"       \"createUser\".NAME                 AS CREATEUSER_NAME,\n" + 
				"       \"editUser\".NAME                   AS EDITUSER_NAME,\n" + 
				"       \"coItem\".DATA_VERSION             AS COITEM_DATAVERSION,\n" + 
				"       \"ID\".DATA_VERSION                 AS ID_DATAVERSION,\n" + 
				"       \"coItem#CoItem\".ITEM_CODE         AS COITEM_COITEM_ITEMCODE,\n" + 
				"       \"coItem#CoItem\".ITEM_NAME         AS COITEM_COITEM_ITEMNAME,\n" + 
				"       \"coItem#CoItem\".ITEM_SPEC         AS COITEM_COITEM_ITEMSPEC,\n" + 
				"       \"coItem#CoItem\".DATA_VERSION      AS COITEM_COITEM_DATAVERSION" + maintainStateSql
				+ " FROM T_FIXTURE_STOCK_INFO \"fixtureStockInfo\"\n" + 
				"  LEFT JOIN SY_DEPT \"dataAuth\"\n" + 
				"    ON \"fixtureStockInfo\".DATA_AUTH = \"dataAuth\".ID\n" + 
				"  LEFT JOIN T_FIXTURE_ITEM \"coItem\"\n" + 
				"    ON \"fixtureStockInfo\".ITEM_CODE_ID = \"coItem\".ITEM_CODE_ID\n" + 
				"   AND \"fixtureStockInfo\".DATA_AUTH = \"coItem\".DATA_AUTH\n" + 
				"  LEFT JOIN SY_USER \"instockEmp\"\n" + 
				"    ON \"fixtureStockInfo\".INSTOCK_EMP = \"instockEmp\".ID\n" + 
				"  LEFT JOIN T_WMS_AREA \"ID\"\n" + 
				"    ON \"fixtureStockInfo\".STORAGE_ID = \"ID\".ID\n" + 
				"  LEFT JOIN SY_USER \"createUser\"\n" + 
				"    ON \"fixtureStockInfo\".CREATE_USER = \"createUser\".ID\n" + 
				"  LEFT JOIN SY_USER \"editUser\"\n" + 
				"    ON \"fixtureStockInfo\".EDIT_USER = \"editUser\".ID\n" + 
				"  LEFT JOIN T_CO_ITEM \"coItem#CoItem\"\n" + 
				"    ON \"coItem\".ITEM_CODE_ID = \"coItem#CoItem\".ID ";
		queryContext.setSqlSelect(sqlDbType);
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
		String finalsql = "SELECT * FROM ("+sql + ")\"fixtureStockInfo\" WHERE \"fixtureStockInfo\".maintainStatus in('2','3')" ;
		PagingResult<QueryRowData> result = super.query(context, queryContext, finalsql, sqlParamMap);
    List<QueryRowData> data = result.getItems();
    for (int i = 0; i < data.size(); i++) {
			QueryRowData rowData = data.get(i);
			String maintainStatus = StrKit.toString(rowData.getItemValue("MAINTAINSTATUS"));
			rowData.put("maintainStatus", maintainStatus);
//			String useCount = StrKit.toString(rowData.getItemValue("useCount"));
//			String maintainCount = StrKit.toString(rowData.getItemValue("maintainCount"));
//			String remindCount = StrKit.toString(rowData.getItemValue("remindCount"));
//			
//			int useCountInt = 0;
//			int maintainCountInt = 0;
//			int remindCountInt = 0;
//			
//			if(!useCount.isEmpty()) {
//				useCountInt = Integer.parseInt(useCount);
//			}
//			if(!maintainCount.isEmpty()) {
//				maintainCountInt = Integer.parseInt(maintainCount);
//			}
//			if(!remindCount.isEmpty()) {
//				remindCountInt = Integer.parseInt(remindCount);
//			}
//			if(useCountInt >= maintainCountInt - remindCountInt) {
//				rowData.put("maintainStatus", "2");
//			}else{
//				rowData.put("maintainStatus", "1");
//			}
//			if(useCountInt >= maintainCountInt ) {
//				rowData.put("maintainStatus", "3");
//			}
			String status = StrKit.toString(rowData.getItemValue("status"));

			// 未在库状态
			if (status.equals("1")||status.equals("5")) {
				rowData.setOperateAclByDocumentElementId("maintenanceBtn", false);		
			}else {
				rowData.setOperateAclByDocumentElementId("maintenanceBtn", true);	
			}					
		}
    
    return result;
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

		/*for (int i = 0; i < data.size(); i++) {
			QueryRowData rowData = data.get(i);
			String maintainStatus = StrKit.toString(rowData.getItemValue("MAINTAINSTATUS"));
			rowData.put("maintainStatus", maintainStatus);
//			String useCount = StrKit.toString(rowData.getItemValue("useCount"));
//			String maintainCount = StrKit.toString(rowData.getItemValue("maintainCount"));
//			String remindCount = StrKit.toString(rowData.getItemValue("remindCount"));
//			
//			int useCountInt = 0;
//			int maintainCountInt = 0;
//			int remindCountInt = 0;
//			
//			if(!useCount.isEmpty()) {
//				useCountInt = Integer.parseInt(useCount);
//			}
//			if(!maintainCount.isEmpty()) {
//				maintainCountInt = Integer.parseInt(maintainCount);
//			}
//			if(!remindCount.isEmpty()) {
//				remindCountInt = Integer.parseInt(remindCount);
//			}
//			if(useCountInt >= maintainCountInt - remindCountInt) {
//				rowData.put("maintainStatus", "2");
//			}else{
//				rowData.put("maintainStatus", "1");
//			}
//			if(useCountInt >= maintainCountInt ) {
//				rowData.put("maintainStatus", "3");
//			}
			String status = StrKit.toString(rowData.getItemValue("status"));

			// 未在库状态
			if (status.equals("1")||status.equals("5")) {
				rowData.setOperateAclByDocumentElementId("maintenanceBtn", false);		
			}else {
				rowData.setOperateAclByDocumentElementId("maintenanceBtn", true);	
			}					
		}*/

		return data;
	}
}