package ${dbType};

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicStatisticResult;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;

import java.util.List;
import java.util.Map;
<#if classCodeTypeAlias?? && classCodeTypeAlias != "base">
import org.springframework.context.annotation.Conditional;
</#if>
<#if classCodeTypeAlias?? && classCodeTypeAlias == "oracle">
import com.more.fw.api.condition.OracleCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "pg">
import com.more.fw.api.condition.PostgreSQLCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "sqlserver">
import com.more.fw.api.condition.SQLServerCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "mysql">
import com.more.fw.api.condition.MySQLCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "dm">
import com.more.fw.api.condition.DmCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "kingbase">
import com.more.fw.api.condition.KingbaseCondition;
</#if>
/**
*
* @author ${author}
* ${date}
*/
<#if classCodeTypeAlias?? && classCodeTypeAlias == "oracle">
@Conditional(OracleCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "pg">
@Conditional(PostgreSQLCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "sqlserver">
@Conditional(SQLServerCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "mysql">
@Conditional(MySQLCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "dm">
@Conditional(DmCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "kingbase">
@Conditional(KingbaseCondition.class)
</#if>
@DynamicQueryHandler(pageCode = "${pageCode}",areaCode = "${areaCode}")
public class   extends AbstractQueryHandlerAdapter {

    /**
    * 数据接收处理,可以得到浏览器提交的body参数
    * <br/>可以做一些Http的头部校验
    * <br/>仅查询列表、数据列表、数据循环、子表单、明细子表控件支持该方法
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
    * <br/>仅查询列表、数据列表、数据循环、子表单、明细子表控件支持该方法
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
    * 数据行权限过滤
    * <br/>可以根据数据行列权限配置自行拼接一些过滤条件
    * <br/>例如：queryContext.setSqlWhere(queryContext.getSqlWhere()+" AND dataAuth = '1234'");
    * <br/>非弹窗公共页面无行权限控制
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
    * <br/>非弹窗公共页面无行权限控制
    *
    * @param context      请求上下文
    * @param queryContext 查询上下文实体对象
    * @param result       查询到的结果数据
    * @return 查询到的结果数据（可以是新的也可以是旧的）
    * @throws Exception
    */
    @Override
    public List<QueryRowData> dataPermission(OpenRequestContext context, DynamicQueryContext queryContext, List<QueryRowData> result) throws Exception {
        return super.dataPermission(context, queryContext, result);
    }


    /**
     * 数据汇总处理
     * <br/>执行数据汇总逻辑，从db查询。
     * <br/>执行时机在dataPermission方法之后，且无列权限字段不会参与db查询
     *
     * @param context         请求上下文
     * @param queryContext    查询上下文实体对象
     * @param queryListResult 查询列表数据，这是query方法查询到的数据
     * @return 汇总数据
     * @throws Exception
     * @see DynamicStatisticResult
     * @since 5.1.4
     */
    @Override
    public DynamicStatisticResult dataStatistic(OpenRequestContext context, DynamicQueryContext queryContext, List<QueryRowData> queryListResult) throws Exception {
        return super.dataStatistic(context, queryContext, queryListResult);
    }

}