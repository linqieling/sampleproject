package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.handler;

import java.util.List;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.doctype.BussDocType;

/**
 * @author lj
 * 2024-05-06
 */
@DynamicUpdateHandler(pageCode = "pageEditWmsDocTypeInfo", areaCode = "blockAddWmsDocTypeInfo")
public class UpdateDocTypeInfo extends AbstractUpdateHandlerAdapter {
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
    public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
        return super.dataBind(context, requestBody);
    }

    /**
     * 数据转换处理，可以得到由视图对象转化的领域对象
     * <br/>可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
     *
     * @param context  请求上下文
     * @param formList 视图对象
     * @return 领域对象
     * @throws Exception 异常
     */
    @Override
    public List<UpdateFormDomain> convertToDomain(OpenRequestContext context, List<UpdateForm> formList) throws Exception {
        return super.convertToDomain(context, formList);
    }

    /**
     * 数据有效性校验处理
     * <br/>验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段
     * <br/>可以调整需要跳过的验证的字段，不需要xss验证的字段
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataValidate(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
        super.dataValidate(context, formList, domainList);
        UserPrincipal userPrincipal = context.getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        UpdateFormDomain formDomain = domainList.get(0);

        //校验同组织下单据编码唯一性
        List<? extends UpdateFormDomain> children = formDomain.getChildren();
        for (UpdateFormDomain subDomain : children) {
            // bug：39937，删除的时候不校验数据是否重复
            if (subDomain.getDomain() instanceof WmsDocDispatchType && !StrKit.equals(subDomain.getSysAction(), "delete")) {
                WmsDocDispatchType docDispatchType = (WmsDocDispatchType) subDomain.getDomain();
                String sql = "select COUNT(1) FROM T_WMS_DOC_DISPATCH_TYPE T WHERE T.DISPATCH_SN=? AND T.DATA_AUTH=? AND T.ID != ?";
                DaoSupport daoSupport = ServiceFacade.getDaoSupport();
                int count = daoSupport.queryForInt(sql, docDispatchType.getDispatchSn(), dataAuth, docDispatchType.getId());
                if (count > 0) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("当前组织机构下已存在【%s】收发类型代码", "default_module", docDispatchType.getDispatchSn()));
                }
            }
        }

    }

    /**
     * 数据权限处理
     * <br/> 验证操作的数据模型是否在页面数据源之内
     * <br/> 验证操作的字段是否在列权限范围内
     * <br/> 验证操作的数据是否在行权限范围内
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataPermission(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
        super.dataPermission(context, formList, domainList);
    }

    /**
     * 数据修改处理
     * <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @return 成功返回200，不返回对象
     * @throws Exception 异常
     */
    @Override
    public Object update(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
        return super.update(context, formList, domainList);
    }

    /**
     * 数据修改完成后处理
     * <br/>在update方法完成后执行，本方法不在update方法事务内，运行报错不会回滚已保存的数据
     * <br/>本方法默认在一个新的事务中，如果本方法执行抛出异常，则本方法事务回滚
     * <br/>若要禁用本方法的事务行为，可以在方法上增加注解:@DisableSysTransaction,或者使用try--catch代码块使本方法不会抛出任何异常
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     * @since 4.2.2
     */
    @Override
    public void updateCompleted(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
        super.updateCompleted(context, formList, domainList);
    }
}
