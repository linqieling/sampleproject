package moredev.datacenter.production.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryFilterValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.warehousedata.web.handler.InventorySummaryQueryHandler;

import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.orm.DaoSupport;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 *
 * @author 周晓梅
 * 2023-03-06
 */
@DynamicQueryHandler(pageCode = "pageProductRetrospectInfo", areaCode = "tableMoInfo")
public class ProductRetrospectInfoQueryHandler extends AbstractQueryHandlerAdapter {

    String moNumber = "";
    String projectNo = "";
    String proSn = "";
    String req = "";
    String dataAuth = "";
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

        DynamicQuery queryBean = super.dataBind(context, requestBody);
        //获取查询条件 name 对应的值（可能存在多个，这里使用getFirstFilterValue快速获取第一个值）
        req = requestBody;
        QueryFilterValue moNumberValues = queryBean.getFirstFilterValue("moNumber");
        if (moNumberValues != null) {
            moNumber = moNumberValues.getValue().toString();
        }
        QueryFilterValue projectNoValues = queryBean.getFirstFilterValue("projectNo");
        if (projectNoValues != null) {
            projectNo = projectNoValues.getValue().toString();
        }
        QueryFilterValue proSnValues = queryBean.getFirstFilterValue("proSn");
        if (proSnValues != null) {
            proSn = proSnValues.getValue().toString();
        }

        QueryFilterValue dataAuthValues = queryBean.getFirstFilterValue("dataAuth");
        List < QueryFilterValue > filterValue = queryBean.getFilterValue("dataAuth");

        //		if(dataAuthValues != null) {
        //			dataAuth = dataAuthValues.getValue().toString();
        //		}
        dataAuth = "";
        if (filterValue.size() > 0) {
            for (QueryFilterValue queryFilterValue: filterValue) {
                dataAuth = dataAuth + "'" + queryFilterValue.getValue() + "',";
            }
            dataAuth = dataAuth.substring(0, dataAuth.length() - 1);
        }
        return queryBean;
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
        UserPrincipal userPrincipal = context.getUserPrincipal();
        String userId = userPrincipal.getUserId();
        String userSql = "SELECT t.dept_id from sy_data_auth T WHERE USER_ID = ?";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String, Object>> dataAuthList = daoSupport.queryForMapList(userSql, new Object[] { userId });
        String dataAuthWhere = "";
        for (Map<String, Object> map : dataAuthList) {
        	dataAuthWhere = dataAuthWhere + "'" + map.get("DEPT_ID") + "'" + ",";
        }
        dataAuthWhere = dataAuthWhere.substring(0,dataAuthWhere.length()-1);
        String sss = "";
        
        String sqlend = ") \"vScMoBaseInfo\" ";
        String where = "";
    	
    	if (!StrKit.toString(dataAuth).equals("")) {
    		where =  " where 1=1 AND T.data_auth in ( " + dataAuth + ")";
    	}else {
    		where = " where 1=1 AND T.data_auth in (" + dataAuthWhere + ")" ;
    	}
    		
        if(sql.indexOf("\"vScMoBaseInfo\" WHERE")>0) {
        	sss = sql.substring(sql.indexOf("\"vScMoBaseInfo\" WHERE"),sql.length());
        	
        	if (sss.indexOf("\"vScMoBaseInfo\".MO_NUMBER") > 0) {
        		where = where + " AND T.MO_NUMBER like \'%" + moNumber + "%\'";
        	}
        	if (sss.indexOf("\"vScMoBaseInfo\".PROJECT_NO") > 0) {
        		where = where + " AND T.PROJECT_NO like \'%" + projectNo + "%\'";
        	}
        	if (sss.indexOf("\"vScMoBaseInfo\".PRO_SN") > 0) {

        		where = where +  " AND T.MO_NUMBER IN (SELECT A.MO_NUMBER\r\n" + "  FROM T_WIP_TRACKING A WHERE 1=1 \r\n"
        				+ " AND A.PRO_SN like  \'%" + proSn + "%\' AND A.DATA_AUTH in (" + dataAuthWhere + "))";
        		
        	}
        }

        where = where +  " order by t.create_time desc";
        // 获取制令单信息列表
        String sqlMoBaseInfo = " SELECT \"vScMoBaseInfo\".DATA_AUTH_NAME AS DATAAUTHNAME,\n" + 
        		"       \"vScMoBaseInfo\".PROJECT_NO     AS PROJECTNO,\n" + 
        		"       \"vScMoBaseInfo\".MO_NUMBER      AS MONUMBER,\n" + 
        		"       \"vScMoBaseInfo\".AREA_NAME      AS AREANAME,\n" + 
        		"       \"vScMoBaseInfo\".MODEL_CODE     AS MODELCODE,\n" + 
        		"       \"vScMoBaseInfo\".MODEL_VER      AS MODELVER,\n" + 
        		"       \"vScMoBaseInfo\".PRODUCT_SIDE   AS PRODUCTSIDE,\n" + 
        		"       \"vScMoBaseInfo\".PRODUCT_STEP   AS PRODUCTSTEP,\n" + 
        		"       \"vScMoBaseInfo\".PLAN_QTY       AS PLANQTY,\n" + 
        		"       \"vScMoBaseInfo\".INPUT_QTY      AS INPUTQTY,\n" + 
        		"       \"vScMoBaseInfo\".OUTPUT_QTY     AS OUTPUTQTY,\n" + 
        		"       \"vScMoBaseInfo\".SCRAP_QTY      AS SCRAPQTY,\n" + 
        		"       \"vScMoBaseInfo\".DATA_AUTH      AS DATAAUTH FROM ( SELECT * FROM V_SC_MO_BASE_INFO T  ";
        		
        
        String sqlAll = sqlMoBaseInfo + where + sqlend;
        return super.query(context, queryContext, sqlAll, sqlParamMap);
       // return super.query(context, queryContext, sql, sqlParamMap);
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