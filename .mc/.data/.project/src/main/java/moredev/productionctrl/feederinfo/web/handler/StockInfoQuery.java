package moredev.productionctrl.feederinfo.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryFilterValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;



import com.more.fw.api.mvc.annotation.DynamicQueryHandler;

import java.util.List;
import java.util.Map;
/**
 * FEEDER库存信息查询
 * @author 林桂辉
 * 2023-05-30
 */
@DynamicQueryHandler(pageCode = "pageStockInfo", areaCode = "tableStockInfo")
public class StockInfoQuery extends AbstractQueryHandlerAdapter {
    String maintainStateValue = "";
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
        List < QueryFilterValue > filterValue = query.getFilterValue("maintainState");
        if (filterValue.size() > 0) {
            for (int i = 0; i < filterValue.size(); i++) {
                QueryFilterValue queryFilterValue = filterValue.get(i);
                String fieldName = queryFilterValue.getFieldName();
                if ("maintainState".equals(fieldName)) {
                    maintainStateValue = (String) queryFilterValue.getValue();
                    break;
                }
            }
        }
        query.getSqlFilter().deleteField("maintainState");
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
        String maintainStateSql = "";
        if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            maintainStateSql += ", CASE WHEN ((COALESCE(\"feederStockInfo\".CURRENT_USE_QTY,0) >= COALESCE(\"feederStockInfo\".MAINTAIN_QTY,0)) OR\n" +
                "                        (CLOCK_TIMESTAMP() >= (\"feederStockInfo\".MAINTAIN_TIME + (coalesce(\"feederStockInfo\".MAINTAIN_DAY, 0)||'day')::INTERVAL))) THEN  '3'\n" +
                "                   WHEN ((COALESCE(\"feederStockInfo\".CURRENT_USE_QTY,0) >= (COALESCE(\"feederStockInfo\".MAINTAIN_QTY,0) - COALESCE(\"feederStockInfo\".REMAIN_QTY,0))) OR\n" +
                "                        (CLOCK_TIMESTAMP() >= (\"feederStockInfo\".MAINTAIN_TIME + (coalesce(\"feederStockInfo\".MAINTAIN_DAY, 0)||'day')::INTERVAL - (coalesce(\"feederStockInfo\".REMAIN_DAY, 0)||'day')::INTERVAL))) THEN '2'\n" +
                "                    ELSE  '1'  END  AS MAINTAIN_STATUS";

        } else {
            maintainStateSql += " , CASE\n" +
                "         WHEN ((NVL(\"feederStockInfo\".CURRENT_USE_QTY,0) >= NVL(\"feederStockInfo\".MAINTAIN_QTY,0)) OR\n" +
                "              (SYSDATE >= (\"feederStockInfo\".MAINTAIN_TIME + \"feederStockInfo\".MAINTAIN_DAY))) THEN\n" +
                "          '3'\n" +
                "         WHEN ((NVL(\"feederStockInfo\".CURRENT_USE_QTY,0) >= (NVL(\"feederStockInfo\".MAINTAIN_QTY,0) - NVL(\"feederStockInfo\".REMAIN_QTY,0))) OR\n" +
                "              (SYSDATE >=\n" +
                "              (\"feederStockInfo\".MAINTAIN_TIME + \"feederStockInfo\".MAINTAIN_DAY - \"feederStockInfo\".REMAIN_DAY))) THEN\n" +
                "          '2'\n" +
                "         ELSE\n" +
                "          '1'\n" +
                "       END AS MAINTAIN_STATUS\n";
        }
        String sqlDbType = "SELECT \"feederStockInfo\".CREATE_TIME     AS CREATETIME,\n" +
            "       \"feederStockInfo\".DATA_VERSION    AS DATAVERSION,\n" +
            "       \"feederStockInfo\".EDIT_USER       AS EDITUSER,\n" +
            "       \"feederStockInfo\".DEPT_ID         AS DEPTID,\n" +
            "       \"feederStockInfo\".DATA_AUTH       AS DATAAUTH,\n" +
            "       \"feederStockInfo\".CREATE_USER     AS CREATEUSER,\n" +
            "       \"feederStockInfo\".ID              AS ID,\n" +
            "       \"feederStockInfo\".FEEDER_SN       AS FEEDERSN,\n" +
            "       \"feederStockInfo\".STATUS          AS STATUS,\n" +
            "       \"feederStockInfo\".FEEDER_ID       AS FEEDERID,\n" +
            "       \"feederStockInfo\".FEEDER_SPEC     AS FEEDERSPEC,\n" +
            "       \"feederStockInfo\".FEEDER_TYPE     AS FEEDERTYPE,\n" +
            "       \"feederStockInfo\".PRODUCT_DATE    AS PRODUCTDATE,\n" +
            "       \"feederStockInfo\".CURRENT_USE_QTY AS CURRENTUSEQTY,\n" +
            "       \"feederStockInfo\".MAINTAIN_TIME   AS MAINTAINTIME,\n" +
            "       \"feederStockInfo\".EDIT_TIME       AS EDITTIME,\n" +
            "       \"dataAuth\".NAME                   AS DATAAUTH_NAME,\n" +
            "       \"maintainUser\".NAME               AS MAINTAINUSER_NAME,\n" +
            "       \"createUser\".NAME                 AS CREATEUSER_NAME,\n" +
            "       \"editUser\".NAME                   AS EDITUSER_NAME\n" +
            maintainStateSql +
            "  FROM T_FEEDER_STOCK_INFO \"feederStockInfo\"\n" +
            "  LEFT JOIN SY_DEPT \"dataAuth\"\n" +
            "    ON \"feederStockInfo\".DATA_AUTH = \"dataAuth\".ID\n" +
            "  LEFT JOIN SY_USER \"maintainUser\"\n" +
            "    ON \"feederStockInfo\".MAINTAIN_USER = \"maintainUser\".ID\n" +
            "  LEFT JOIN SY_USER \"createUser\"\n" +
            "    ON \"feederStockInfo\".CREATE_USER = \"createUser\".ID\n" +
            "  LEFT JOIN SY_USER \"editUser\"\n" +
            "    ON \"feederStockInfo\".EDIT_USER = \"editUser\".ID";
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
    public PagingResult < QueryRowData > query(OpenRequestContext context, DynamicQueryContext queryContext, String sql, Map < String, Object > sqlParamMap) throws Exception {
        String finalString = "";

        if (StrKit.isNotBlank(maintainStateValue)) {
            if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                finalString = "SELECT * FROM (" + sql + ") \"feederStockInfo\" WHERE  MAINTAIN_STATUS=" + maintainStateValue + "::text";

            } else {
                finalString = "SELECT * FROM (" + sql + ") \"feederStockInfo\" WHERE  MAINTAIN_STATUS=" + maintainStateValue;
            }
        } else {
            finalString = sql;
        }
        PagingResult < QueryRowData > query = super.query(context, queryContext, finalString, sqlParamMap);
        List < QueryRowData > items = query.getItems();
        if (!items.isEmpty() || items != null) {
            for (int i = 0; i < items.size(); i++) {
                QueryRowData queryRowData = items.get(i);
                String itemValue = StrKit.toString(queryRowData.getItemValue("MAINTAIN_STATUS"));
                if (StrKit.isNotBlank(itemValue)) {
                    queryRowData.setItemValue("maintainState", itemValue);
                }
            }
        }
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
    public List < QueryRowData > dataPermission(OpenRequestContext context, DynamicQueryContext queryContext, List < QueryRowData > result) throws Exception {
        List < QueryRowData > datas = super.dataPermission(context, queryContext, result);
        for (int i = 0; i < datas.size(); i++) {
            QueryRowData rowData = datas.get(i);
            Object allotStatusObj = rowData.getItemValue("status");
            if (allotStatusObj != null) {
                /*
                 * feederEditBtn 修改
                 * feederDeleteBtn 删除
                 * disableBtn 禁用
                 * liftBanBtn 解禁
                 * repairBtn 报修
                 * scrapBtn 报废
                 * feederQueryBtn 查看
                 * repairConfirmBtn 维修确认
                 * fixBtn 维修
                 * */
                rowData.setOperateAclByDocumentElementId("repairConfirmBtn", false);
                rowData.setOperateAclByDocumentElementId("fixBtn", false);
                String repairStatus = StrKit.toString(allotStatusObj);
                if (StrKit.equals(repairStatus, "0")) { //禁用
                    //
                    rowData.setOperateAclByDocumentElementId("disableBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederDeleteBtn", false);
                    rowData.setOperateAclByDocumentElementId("repairBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederEditBtn", false);
                } else if (StrKit.equals(repairStatus, "1")) { //正常
                    //
                    rowData.setOperateAclByDocumentElementId("disableBtn", true);
                    rowData.setOperateAclByDocumentElementId("liftBanBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederEditBtn", true);
                    rowData.setOperateAclByDocumentElementId("feederDeleteBtn", true);
                    rowData.setOperateAclByDocumentElementId("scrapBtn", false);
                    rowData.setOperateAclByDocumentElementId("repairBtn", true);
                } else if (StrKit.equals(repairStatus, "2")) { //使用中
                    // 
                    rowData.setOperateAclByDocumentElementId("disableBtn", false);
                    rowData.setOperateAclByDocumentElementId("liftBanBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederDeleteBtn", false);
                    rowData.setOperateAclByDocumentElementId("scrapBtn", false);
                    rowData.setOperateAclByDocumentElementId("repairBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederEditBtn", false);
                } else if (StrKit.equals(repairStatus, "3")) { //报废
                    //
                    rowData.setOperateAclByDocumentElementId("disableBtn", false);
                    rowData.setOperateAclByDocumentElementId("liftBanBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederDeleteBtn", false);
                    rowData.setOperateAclByDocumentElementId("scrapBtn", false);
                    rowData.setOperateAclByDocumentElementId("repairBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederEditBtn", false);
                } else if (StrKit.equals(repairStatus, "4")) { //故障
                    //
                    rowData.setOperateAclByDocumentElementId("disableBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederDeleteBtn", false);
                    rowData.setOperateAclByDocumentElementId("repairBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("liftBanBtn", false);
                    rowData.setOperateAclByDocumentElementId("fixBtn", true);
                } else if (StrKit.equals(repairStatus, "5")) { //维修待确认
                    //
                    rowData.setOperateAclByDocumentElementId("disableBtn", false);
                    rowData.setOperateAclByDocumentElementId("liftBanBtn", false);
                  	rowData.setOperateAclByDocumentElementId("feederEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("feederDeleteBtn", false);
                    rowData.setOperateAclByDocumentElementId("repairConfirmBtn", true);
                    rowData.setOperateAclByDocumentElementId("scrapBtn", false);
                    rowData.setOperateAclByDocumentElementId("repairBtn", false);
                } else {
                    rowData.setOperateAclByDocumentElementId("feederQueryBtn", true);
                }
            }
        }
        return datas;
    }
}