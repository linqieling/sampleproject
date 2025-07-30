package com.more.mes.base.wms.issue.func;

import java.util.List;

import com.more.buss.db.defaultmodule.WmsPickScheme;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.pickscheme.BussWmsPickConfigure;


/**
 * @ClassName   删除拣货方案信息
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月14日
 */
@DynamicDeleteHandler(pageCode = "standard_5a9b3841a44a45cab1e32a40e141f379", areaCode = "block_njjdwwr2lik")
public class DelPickScheme extends AbstractDeleteHandlerAdapter {
    /**
     * 数据接收处理,可以得到浏览器提交的body参数
     * <br/>可以做一些Http的头部校验
     *
     * @param context 请求上下文
     * @return requestBody请求体
     * @throws Exception 异常
     */
    @Override
    public String dataAccept(OpenRequestContext context) throws Exception {
        return super.dataAccept(context);
    }
    /**
     * 数据绑定处理，可以得到由body参数转化的视图对象
     * <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
     *
     * @param context     请求上下文
     * @param requestBody 请求体
     * @return 视图对象
     * @throws Exception 异常
     */
    @Override
    public List < DeleteForm > dataBind(OpenRequestContext context, String requestBody) throws Exception {
        return super.dataBind(context, requestBody);
    }
    /**
     * 数据转换处理，可以得到由视图对象转化的领域对象
     *
     * @param context  请求上下文
     * @param formList 视图对象
     * @return 领域对象
     * @throws Exception 异常
     */
    @Override
    public List < DeleteFormDomain > convertToDomain(OpenRequestContext context, List < DeleteForm > formList)
    throws Exception {
        return super.convertToDomain(context, formList);
    }
    /**
     * 数据权限处理
     * <br/> 验证操作的数据模型是否在页面数据源之内
     * <br/> 验证操作的数据是否在行权限范围内
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataPermission(OpenRequestContext context, List < DeleteForm > formList, List < DeleteFormDomain > domainList)
    throws Exception {
        super.dataPermission(context, formList, domainList);
    }
    /**
     * 数据删除处理
     * <br/> 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @return 结果
     * @throws Exception 异常
     */
    @Override
    public Object delete(OpenRequestContext context, List < DeleteForm > formList, List < DeleteFormDomain > domainList)
    throws Exception {
    	BussWmsPickConfigure bussWmsPickConfigure=new BussWmsPickConfigure();
    	for (int i = 0; i < domainList.size(); i++) {
    		DeleteFormDomain domain=domainList.get(i);
    		WmsPickScheme wmsPickScheme=(WmsPickScheme)domain.getDomain();
    		String id=StrKit.toString(wmsPickScheme.getId());
    	    int count=bussWmsPickConfigure.getPickTacticsById(id);
	    	if(count >0) {
	    	   return Result.fail(ServiceFacade.getMessageSource().getProText("拣货方案已配置，不允许删除", "default_module"));
	    	}
		}
        return super.delete(context, formList, domainList);
    }
}
