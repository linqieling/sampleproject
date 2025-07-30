package moredev.defaultmodule.qualitycenter.inspection.web.handler;

import com.more.buss.db.badcode.CoErrorCode;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectErrorInfo;

import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.orm.DaoSupport;

import java.util.List;
import java.util.Map;

@DynamicQueryHandler(pageCode = "pageInspectError", areaCode = "block_l5h4lf6c3rq")
public class QmInspectErrorInfoTableData extends AbstractQueryHandlerAdapter {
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
        query.setDistinct(true);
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
        queryContext.setSqlWhere(queryContext.getSqlWhere() + "AND '1'='1'");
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
    public PagingResult < QueryRowData > query(OpenRequestContext context, DynamicQueryContext queryContext, String sql,
        Map < String, Object > sqlParamMap) throws Exception {
        sql="SELECT\n" + 
        		"	DISTINCT \"qmInspectErrorInfo\".CREATE_TIME AS CREATETIME,\n" + 
        		"	\"qmInspectErrorInfo\".EDIT_TIME AS EDITTIME,\n" + 
        		"	\"qmInspectErrorInfo\".HANDLE AS HANDLE,\n" + 
        		"	\"qmInspectErrorInfo\".HANDLE_TIME AS HANDLETIME,\n" + 
        		"	\"qmInspectErrorInfo\".ITEM_CODE_ID AS ITEMCODEID,\n" + 
        		"	\"qmInspectErrorInfo\".ITEM_SN AS ITEMSN,\n" + 
        		"	\"qmInspectErrorInfo\".MEMO AS MEMO,\n" + 
        		"	\"qmInspectErrorInfo\".REPLACE_SN AS REPLACESN,\n" + 
        		"	\"qmInspectErrorInfo\".TEST_STEP AS TESTSTEP,\n" + 
        		"	\"createUser\".NAME AS CREATEUSER_NAME,\n" + 
        		"	\"dataAuth\".NAME AS DATAAUTH_NAME,\n" + 
        		"	\"editUser\".NAME AS EDITUSER_NAME,\n" + 
        		"	\"inspectInfo\".DOC_NO AS INSPECTINFO_DOCNO,\n" + 
        		"	\"inspectItemInfo\".ERROR_CODE AS INSPECTITEMINFO_ERRORCODE,\n" + 
        		"	\"tCoItem\".ITEM_CODE AS TCOITEM_ITEMCODE,\n" + 
        		"	\"tCoItem\".ITEM_NAME AS TCOITEM_ITEMNAME,\n" + 
        		"	\"tCoItem\".ITEM_SPEC AS TCOITEM_ITEMSPEC,\n" + 
        		"	\"user\".NAME AS USER_NAME,\n" + 
        		"	\"inspectInfo\".DATA_VERSION AS INSPECTINFO_DATAVERSION,\n" + 
        		"	\"inspectItemInfo\".DATA_VERSION AS INSPECTITEMINFO_DATAVERSION,\n" + 
        		"	\"tCoItem\".DATA_VERSION AS TCOITEM_DATAVERSION\n" + 
        		"FROM\n" + 
        		"	T_QM_INSPECT_ERROR_INFO \"qmInspectErrorInfo\"\n" + 
        		"LEFT JOIN SY_USER \"createUser\" ON\n" + 
        		"	\"qmInspectErrorInfo\".CREATE_USER = \"createUser\".ID\n" + 
        		"LEFT JOIN SY_DEPT \"dataAuth\" ON\n" + 
        		"	\"qmInspectErrorInfo\".DATA_AUTH = \"dataAuth\".ID\n" + 
        		"LEFT JOIN SY_USER \"editUser\" ON\n" + 
        		"	\"qmInspectErrorInfo\".EDIT_USER = \"editUser\".ID\n" + 
        		"LEFT JOIN T_QM_INSPECT_INFO \"inspectInfo\" ON\n" + 
        		"	\"qmInspectErrorInfo\".DOC_ID = \"inspectInfo\".ID\n" + 
        		"	AND \"qmInspectErrorInfo\".DATA_AUTH = \"inspectInfo\".DATA_AUTH\n" + 
        		"LEFT JOIN T_QM_INSPECT_ITEM_INFO \"inspectItemInfo\" ON\n" + 
        		"	\"qmInspectErrorInfo\".ITEM_SN = \"inspectItemInfo\".ITEM_SN\n" + 
        		"	AND \"qmInspectErrorInfo\".DOC_ID = \"inspectItemInfo\".DOC_ID\n" + 
        		"	AND \"qmInspectErrorInfo\".DATA_AUTH = \"inspectItemInfo\".DATA_AUTH\n" + 
        		"LEFT JOIN T_CO_ITEM \"tCoItem\" ON\n" + 
        		"	\"qmInspectErrorInfo\".ITEM_CODE_ID = \"tCoItem\".ID\n" + 
        		"LEFT JOIN SY_USER \"user\" ON\n" + 
        		"	\"qmInspectErrorInfo\".HANDLE_USER = \"user\".ID\n" + 
        		"WHERE\n" + 
        		"	\"qmInspectErrorInfo\".DATA_AUTH = (:p_0)\n" + 
        		"	AND '1' = '1'\n" + 
        		"ORDER BY\n" + 
        		"	\"qmInspectErrorInfo\".CREATE_TIME DESC";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        PagingResult < QueryRowData > result = super.query(context, queryContext, sql, sqlParamMap);

        List < QueryRowData > list = result.getItems();
        if (list.size() > 0) {
            for (int i = 0; i < list.size(); i++) {

                QueryRowData data = list.get(i);
                System.out.println(data);

                String errorCode = (String) data.get("inspectItemInfo#errorCode");
                StringBuilder sb = new StringBuilder();

                String[] strings = StrKit.split(errorCode, ",");
                System.out.println(strings);

                String docNo = (String) data.get("inspectInfo#docNo");
                QmInspectErrorInfo errorInfo = daoSupport.queryForBean(
                    "SELECT T2.DATA_AUTH FROM T_QM_INSPECT_ERROR_INFO T1 LEFT JOIN T_QM_INSPECT_INFO T2 ON T1.DOC_ID=T2.ID WHERE T2.DOC_NO=? GROUP BY T2.DATA_AUTH",
                    new Object[] {
                        docNo
                    }, QmInspectErrorInfo.class);

                for (int j = 0; j < strings.length; j++) {

                    CoErrorCode code = daoSupport.queryForBean(
                        "SELECT ERROR_NAME,ERROR_LEVEL FROM T_CO_ERROR_CODE WHERE ERROR_CODE=? AND DATA_AUTH=?",
                        new Object[] {
                            strings[j], errorInfo.getDataAuth()
                        }, CoErrorCode.class);
                    sb.append(code.getErrorName());

                    if (j == 0) {
                        data.setItemValue("inspectItemInfo#coErrorCode#errorLevel", code.getErrorLevel());
                    } else {
                        char c1 = code.getErrorLevel().charAt(0);
                        char c2 = ((String) data.get("inspectItemInfo#coErrorCode#errorLevel")).charAt(0);
                        if (c1 < c2) {
                            data.setItemValue("inspectItemInfo#coErrorCode#errorLevel", StrKit.toString(c1));
                        }
                    }

                    if (j < strings.length - 1) {
                        sb.append(",");
                    }

                }

                data.setItemValue("inspectItemInfo#coErrorCode#errorName", sb.toString());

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
    public List < QueryRowData > dataPermission(OpenRequestContext context, DynamicQueryContext queryContext,
        List < QueryRowData > result) throws Exception {
        return super.dataPermission(context, queryContext, result);
    }
}