package com.more.mes.base.wms.outmoinfo.func;

import java.util.Map;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractFindOneHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicFindOneContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicFindOne;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.mvc.annotation.DynamicFindOneHandler;

/**
 * 
 * @Title JIT备料查询详情接口处理类
 * @description 4.2.5版本才支持关联三表字段获取，所以目前还需要手动添加
 * @ClassName OutMoInfoFindOneHandler.java
 * @author mkc
 * @version 1.0 developer 2023年4月12日 下午2:09:07 created
 * @see OutMoInfoFindOneHandler.java
 * @since 2023年4月12日 下午2:09:07
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@DynamicFindOneHandler(pageCode = "standard_e5639a535f644211aa5e078edfbd75dc", areaCode = "8cjc08668wh")
public class OutMoInfoFindOneHandler extends AbstractFindOneHandlerAdapter {
	
    /**
     * 数据接收处理
     *
     * @param context 请求上下文
     * @return 返回请求body字符串
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public String dataAccept(OpenRequestContext context) throws Exception {
        return super.dataAccept(context);
    }

    /**
     * 数据绑定处理，可以得到body参数的Java实体实例
     * 可以对请求的数据做些处理，比如根据一些条件进行增减
     *
     * @param context     请求上下文
     * @param requestBody 请求body字符串
     * @return 请求body的实体对象
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public DynamicFindOne dataBind(OpenRequestContext context, String requestBody) throws Exception {
        return super.dataBind(context, requestBody);
    }

    /**
     * 数据有效性校验处理
     *
     * @param context     请求上下文
     * @param findOneVO   请求body的实体对象
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public void dataValidate(OpenRequestContext context, DynamicFindOne findOneVO) throws Exception {
        super.dataValidate(context, findOneVO);
    }

    /**
     * 生成查询上下文
     *
     * @param context     请求上下文
     * @param findOneVO   请求body的实体对象
     * @return 查询上下文
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public DynamicFindOneContext buildQueryContext(OpenRequestContext context, DynamicFindOne findOneVO) throws Exception {
		//增加关联表字段：产品料号、产品名称和产品规格(必须使用关联表别名#字段的方式)
	    findOneVO.addField("coBom#CoItem#itemCode");
	    findOneVO.addField("coBom#CoItem#itemName");
	    findOneVO.addField("coBom#CoItem#itemSpec");
		// 调用父类方法构建查询上下文对象
		return super.buildQueryContext(context, findOneVO);
    }

    /**
     * 数据行权限过滤
     * 可以根据数据行列权限配置自行拼接一些过滤条件
     * <br/>可以根据数据行列权限配置自行拼接一些过滤条件
     * <br/>例如：findOneContext.setSqlWhere(findOneContext.getSqlWhere()+" AND dataAuth = '1234'");
     * @param context        请求上下文
     * @param findOneContext 查询上下文
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public void dataRowFilter(OpenRequestContext context, DynamicFindOneContext findOneContext) throws Exception {
        super.dataRowFilter(context, findOneContext);
    }

    /**
     * 生成查询的sql
     *
     * @param context        请求上下文
     * @param findOneContext 查询上下文
     * @return 一个完整的sql语句
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public String generatorSql(OpenRequestContext context, DynamicFindOneContext findOneContext) throws Exception {
        return super.generatorSql(context, findOneContext);
    }

    /**
     * 查询数据
     *
     * @param context         请求上下文
     * @param findOneContext  查询上下文
     * @param sql             一个完整的sql语句
     * @param sqlParamMap     查询sql的参数，key是参数占位符
     * @return 查询结果，map结构
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public QueryRowData query(OpenRequestContext context, DynamicFindOneContext findOneContext, String sql, Map<String, Object> sqlParamMap) throws Exception {
    	return super.query(context, findOneContext, sql, sqlParamMap);
    }

    /**
     * 数据列权限处理
     * <br/>(查询结果后处理)
     *
     * @param context        请求上下文
     * @param findOneContext 查询上下文
     * @param result         查询结果，map结构
     * @return 查询到的结果数据，map结构（可以是新的也可以是旧的）
     * @throws Exception
     * @since 4.1.20
     */
    @Override
    public QueryRowData dataPermission(OpenRequestContext context, DynamicFindOneContext findOneContext, QueryRowData result) throws Exception {
        return super.dataPermission(context, findOneContext, result);
    }
}