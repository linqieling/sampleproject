package moredev.productionctrl.packagemanage.web.handler;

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
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
/**
 *
 * @author 林桂辉
 * 2023-03-15
 */
@DynamicQueryHandler(pageCode = "pageCoTechItemIndex", areaCode = "blockCoTechItemIndex")
public class CoTechItemIndex extends AbstractQueryHandlerAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(CoTechItemIndex.class);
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
    public PagingResult < QueryRowData > query(OpenRequestContext context, DynamicQueryContext queryContext, String sql, Map < String, Object > sqlParamMap) throws Exception {
//		String finalSql = "SELECT \"coTechItemSub\".CREATE_TIME  AS CREATETIME,\n"
//				+ "       \"coTechItemSub\".DATA_VERSION AS DATAVERSION,\n"
//				+ "       \"coTechItemSub\".EDIT_USER    AS EDITUSER,\n"
//				+ "       \"coTechItemSub\".DEPT_ID      AS DEPTID,\n"
//				+ "       \"coTechItemSub\".DATA_AUTH    AS DATAAUTH,\n"
//				+ "       \"coTechItemSub\".CREATE_USER  AS CREATEUSER,\n"
//				+ "       \"coTechItemSub\".ID           AS ID,\n"
//				+ "       \"coTechItemSub\".CONTROL_QTY  AS CONTROLQTY,\n"
//				+ "       \"coTechItemSub\".ASSY_SEQ     AS ASSYSEQ,\n"
//				+ "       \"coTechItemSub\".TIPS_MSG     AS TIPSMSG,\n"
//				+ "       \"coItem\".ITEM_NAME           AS COITEM_ITEMNAME,\n"
//				+ "       \"coItem\".ITEM_CODE           AS COITEM_ITEMCODE,\n"
//				+ "       \"coItem\".ITEM_SPEC           AS COITEM_ITEMSPEC,\n"
//				+ "       \"coItem\".DATA_VERSION        AS COITEM_DATAVERSION,\n" + "       T3.RULE_NAME \n"
//				+ "  FROM T_CO_TECH_ITEM_SUB \"coTechItemSub\"\n" + "  LEFT JOIN T_CO_ITEM \"coItem\"\n"
//				+ "    ON \"coTechItemSub\".ITEM_CODE_ID = \"coItem\".ID\n"
//				+ "  LEFT JOIN (SELECT ITEM_CODE_ID,DATA_AUTH,RULE_ID FROM T_CO_TECH_ITEM_RULE T WHERE T.IS_ENABLED='Y') T2\n"
//				+ "    on \"coTechItemSub\".ITEM_CODE_ID = t2.item_code_id\n"
//				+ "   and \"coTechItemSub\".DATA_AUTH = t2.data_auth\n" + "  LEFT JOIN T_CO_BARCODE_RULE T3\n"
//				+ "    on t2.rule_id = t3.id ";
//		sql = finalSql + " WHERE " + queryContext.getSqlWhere() + " ORDER BY " + queryContext.getSqlOrder();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<QueryRowData> query = super.query(context, queryContext, sql, sqlParamMap);
		List<QueryRowData> items = query.getItems();
		if (!items.isEmpty() || items != null) {
			for (int i = 0; i < items.size(); i++) {
				QueryRowData queryRowData = items.get(i);
				String itemCodeId = StrKit.toString(queryRowData.getItemValue("itemCodeId"));
				String dataAuth = StrKit.toString(queryRowData.getItemValue("dataAuth"));
				String selectSql = "SELECT RULE_NAME FROM T_CO_BARCODE_RULE T WHERE T.ID IN "
						+ "( SELECT RULE_ID FROM T_CO_TECH_ITEM_RULE T1 WHERE T1.IS_ENABLED='Y' AND T1.ITEM_CODE_ID = ? AND T1.DATA_AUTH = ? )";
				List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(selectSql,
						new Object[] { itemCodeId, dataAuth });
				if (null != queryForMapList && !queryForMapList.isEmpty()) {
					queryRowData.setItemValue("ruleName", queryForMapList.get(0).get("RULE_NAME"));
				}
			}
		}
		return query;
//      return super.query(context, queryContext, sql, sqlParamMap);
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
    public List < QueryRowData > dataPermission(OpenRequestContext context, DynamicQueryContext queryContext, List < QueryRowData > result) throws Exception {
        return super.dataPermission(context, queryContext, result);
    }
}