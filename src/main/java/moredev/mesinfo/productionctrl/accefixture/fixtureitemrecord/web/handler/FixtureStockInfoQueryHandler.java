package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.handler;

import java.math.BigDecimal;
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

import moredev.datacenter.warehousedata.web.handler.InventorySummaryQueryHandler;
/**
 *
 * @author 周晓梅
 * 2023-04-24
 */
@DynamicQueryHandler(pageCode = "pageFixtureStockInfoIndex", areaCode = "tableFixtureStockInfoIndex")
public class FixtureStockInfoQueryHandler extends AbstractQueryHandlerAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(InventorySummaryQueryHandler.class);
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
        String querySql = "";
        /*querySql = "SELECT T.ID,\n" + 
        		"       T.DATA_AUTH DATAAUTHVAL,\n" + 
        		"       T6.NAME DATAAUTHNAME,\n" + 
        		"       T.ITEM_SN AS ITEMSN,\n" + 
        		"       T.STATUS,\n" + 
        		"       T.STATUS STATUSORIGION,\n" + 
        		"       T4.VALUE STATUSNAME,\n" + 
        		"       T3.ITEM_CODE ITEMCODE,\n" + 
        		"       T3.ITEM_SPEC ITEMSPEC,\n" + 
        		"       T3.ITEM_NAME ITEMNAME,\n" + 
        		"       T2.ITEM_TYPE ITEMTYPEORIGION,\n" + 
        		"       T5.VALUE ITEMTYPENAME,\n" + 
        		"       T9.SUPPLIER_CODE SUPPLIERCODEORIGION,\n" + 
        		"       T9.SUPPLIER_NAME SUPPLIERNAME,\n" + 
        		"       T14.PO_DOC PODOC,\n" + 
        		"       T10.AREA_SN STORAGECODEORIGION,\n" + 
        		"       T10.AREA_NAME AREANAME,\n" + 
        		"       T.INSTOCK_EMP INSTOCKEMP,\n" + 
        		"       T11.NAME INSTOCKEMPNAME,\n" + 
        		"       TO_CHAR(T.INSTOCK_TIME, 'YYYY-MM-DD HH24:MI:SS') INSTOCKTIME,\n" + 
        		"       T.CREATE_USER CREATEUSER,\n" + 
        		"       T7.NAME CREATEUSERNAME,\n" + 
        		"       TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') CREATETIME,\n" + 
        		"       T.EDIT_USER EDITUSER,\n" + 
        		"       T8.NAME EDITUSERNAME,\n" + 
        		"       TO_CHAR(T.EDIT_TIME, 'YYYY-MM-DD HH24:MI:SS') EDITTIME,\n" + 
        		"       COALESCE(T.USE_COUNT, 0) USECOUNT,\n" + 
        		"       COALESCE(T.MAINTAIN_COUNT, 0) MAINTAINCOUNT,\n" + 
        		"       COALESCE(T.REMIND_COUNT, 0) REMINDCOUNT,\n" + 
        		"       SYSDATE CURRENTDAY,\n" + 
        		"       T.MAINTAIN_TIME MAINTAINTIME,\n" + 
        		"       TO_CHAR(T.MAINTAIN_TIME, 'YYYY-MM-DD HH24:MI:SS') MAINTAINTIMES,\n" + 
        		"       T12.NAME MAINTAINUSER,\n" + 
        		"       COALESCE(T.MAINTAIN_CYCLE, 0) MAINTAINCYCLE,\n" + 
        		"       COALESCE(T.REMIND_DAY, 0) REMINDDAY\n" + 
        		"  FROM T_FIXTURE_STOCK_INFO T\n" + 
        		"  LEFT JOIN T_FIXTURE_ITEM T2\n" + 
        		"    ON T.ITEM_CODE_ID = T2.ITEM_CODE_ID\n" + 
        		"  LEFT JOIN T_CO_ITEM T3\n" + 
        		"    ON T.ITEM_CODE_ID = T3.ID\n" + 
        		"  LEFT JOIN SY_DICT_VAL T4\n" + 
        		"    ON T.STATUS = T4.CODE\n" + 
        		"   AND T4.DICT_CODE = 'FIXTURE_STATUS'\n" + 
        		"  LEFT JOIN SY_DICT_VAL T5\n" + 
        		"    ON T2.ITEM_TYPE = T5.CODE\n" + 
        		"   AND T5.DICT_CODE = 'FIXTURE_TYPE'\n" + 
        		"  LEFT JOIN SY_DEPT T6\n" + 
        		"    ON T.DATA_AUTH = T6.ID\n" + 
        		"  LEFT JOIN SY_USER T7\n" + 
        		"    ON T.CREATE_USER = T7.ID\n" + 
        		"  LEFT JOIN SY_USER T8\n" + 
        		"    ON T.EDIT_USER = T8.ID\n" + 
        		"  LEFT JOIN T_CO_SUPPLIER T9\n" + 
        		"    ON T.SUPPLIER_ID = T9.ID\n" + 
        		"  LEFT JOIN T_WMS_AREA T10\n" + 
        		"    ON T.STORAGE_ID = T10.ID\n" + 
        		"  LEFT JOIN SY_USER T11\n" + 
        		"    ON T.INSTOCK_EMP = T11.ID\n" + 
        		"  LEFT JOIN SY_USER T12\n" + 
        		"    ON T.MAINTAIN_USER = T12.ID\n" + 
        		"  LEFT JOIN T_WMS_PO_DETAIL T13\n" + 
        		"    ON T13.ID = T.PO_DETAIL_ID\n" + 
        		"  LEFT JOIN T_WMS_PO_INFO T14\n" + 
        		"    ON T14.ID = T13.PO_ID\n" + 
        		" WHERE 1 = 1 ";*/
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
    public List < QueryRowData > dataPermission(OpenRequestContext context, DynamicQueryContext queryContext, List < QueryRowData > result) throws Exception {
        List < QueryRowData > data = super.dataPermission(context, queryContext, result);


        for (int i = 0; i < data.size(); i++) {
            QueryRowData rowData = data.get(i);
            String useCount = StrKit.toString(rowData.getItemValue("useCount"));
            String maintainCount = StrKit.toString(rowData.getItemValue("maintainCount"));
            String remindCount = StrKit.toString(rowData.getItemValue("remindCount"));

            BigDecimal useCountInt = new BigDecimal("0");
            BigDecimal maintainCountInt = new BigDecimal("0");
            BigDecimal remindCountInt = new BigDecimal("0");

            if (!useCount.isEmpty()) {
                useCountInt = new BigDecimal(useCount);
            }
            if (!maintainCount.isEmpty()) {
                maintainCountInt = new BigDecimal(maintainCount);
            }
            if (!remindCount.isEmpty()) {
                remindCountInt = new BigDecimal(remindCount);
            }
            if (useCountInt.compareTo(maintainCountInt.subtract(remindCountInt)) >= 0) {
                rowData.put("maintainStatus", "2");
            } else {
                rowData.put("maintainStatus", "1");
            }
            if (useCountInt.compareTo(maintainCountInt) >= 0) {
                rowData.put("maintainStatus", "3");
            }
            // 制具状态
            String status = StrKit.toString(rowData.getItemValue("status"));
            // 制具状态
            /*
			rowData.setOperateAclByDocumentElementId("forbiddenBtn", false);//禁用
			rowData.setOperateAclByDocumentElementId("useBtn", false);//领用
			rowData.setOperateAclByDocumentElementId("releaseBtn", false);//解禁
			rowData.setOperateAclByDocumentElementId("editBtn", false);//修改
			rowData.setOperateAclByDocumentElementId("deleteBtn", false);//删除
			rowData.setOperateAclByDocumentElementId("returnBtn", false);//归还
			rowData.setOperateAclByDocumentElementId("scrapBtn", false);//报废
			rowData.setOperateAclByDocumentElementId("btnRepair", false);//报修
			rowData.setOperateAclByDocumentElementId("btnMaintenance", false);//维修
			rowData.setOperateAclByDocumentElementId("btnRepairCheck", false);//维修确认*/
            // 未在库状态 
            if (status.equals("1")) {
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("scrapBtn", false); //报废
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
            } else if (status.equals("2")) { // 在库状态 才能禁用、领用、报修
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("scrapBtn", false); //报废
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
            } else if (status.equals("3")) { // 领用状态
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("deleteBtn", false); //删除
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("scrapBtn", false); //报废
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
                rowData.setOperateAclByDocumentElementId("editBtn", false); //修改
            } else if (status.equals("4")) { // 上线状态 禁止报废
                rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("scrapBtn", false); //报废
                rowData.setOperateAclByDocumentElementId("deleteBtn", false); //删除
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
              	rowData.setOperateAclByDocumentElementId("editBtn", false); //修改
            } else if (status.equals("5")) { // 报废状态
                rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("scrapBtn", false); //报废
                rowData.setOperateAclByDocumentElementId("deleteBtn", false); //删除
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
              	rowData.setOperateAclByDocumentElementId("editBtn", false); //修改
            }else if (status.equals("6")) { // 禁用状态
                 rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("deleteBtn", false); //删除
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
              	rowData.setOperateAclByDocumentElementId("editBtn", false); //修改
            }else if (status.equals("7")) { // 故障状态
                rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("deleteBtn", false); //删除
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
              	rowData.setOperateAclByDocumentElementId("editBtn", false); //修改
            }else if (status.equals("8")) { // 下线状态
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("editBtn", false); //修改
                rowData.setOperateAclByDocumentElementId("deleteBtn", false); //删除
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("scrapBtn", false); //报废
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
                rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("btnRepairCheck", false); //维修确认
            }else if (status.equals("9")) { // 维修待确认
                rowData.setOperateAclByDocumentElementId("forbiddenBtn", false); //禁用
                rowData.setOperateAclByDocumentElementId("useBtn", false); //领用
                rowData.setOperateAclByDocumentElementId("editBtn", false); //修改
                rowData.setOperateAclByDocumentElementId("deleteBtn", false); //删除
                rowData.setOperateAclByDocumentElementId("releaseBtn", false); //解禁
                rowData.setOperateAclByDocumentElementId("btnMaintenance", false); //维修
                rowData.setOperateAclByDocumentElementId("scrapBtn", false); //报废
                rowData.setOperateAclByDocumentElementId("returnBtn", false); //归还
                rowData.setOperateAclByDocumentElementId("btnRepair", false); //报修
            }

        }
        return data;
        //return super.dataPermission(context, queryContext, result);
    }
}