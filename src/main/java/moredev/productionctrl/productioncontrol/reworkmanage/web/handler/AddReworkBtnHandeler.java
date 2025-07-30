package moredev.productionctrl.productioncontrol.reworkmanage.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.productionctrl.productioncontrol.reworkmanage.dao.BussRework;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;

import java.math.BigDecimal;
import java.util.List;
/**
 * 
 * @ClassName: AddReworkBtnHandeler
 * @Description: 生成返工单
 * @author wangxiang
 * @date 2023-03-29 14:06:32
 */
@DynamicInsertHandler(pageCode = "pageAddRework", areaCode = "btnAddRework")
public class AddReworkBtnHandeler extends AbstractInsertHandlerAdapter {
    /**
     * 数据接收处理,可以得到浏览器提交的body参数 <br/>
     * 可以做一些Http的头部校验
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
    public List < InsertForm > dataBind(OpenRequestContext context, String requestBody) throws Exception {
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
    public List < InsertFormDomain > convertToDomain(OpenRequestContext context, List < InsertForm > formList) throws Exception {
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
    public void dataValidate(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList) throws Exception {
        super.dataValidate(context, formList, domainList);
    }
    /**
     * 数据权限处理
     * <br/> 验证操作的数据模型是否在页面数据源之内
     * <br/> 验证操作的字段是否在列权限范围内
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataPermission(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList) throws Exception {
        super.dataPermission(context, formList, domainList);
    }
    /**
     * 数据保存处理
     * <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @return 成功返回添加对象
     * @throws Exception 异常
     */
    @Override
    public Object save(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList) throws Exception {
        UserPrincipal userPrincipal = context.getUserPrincipal();
        InsertFormDomain formDomain = domainList.get(0);
        //表单对象
        ReworkInfo reworkInfo = (ReworkInfo) formDomain.getDomain();
        //组织机构
        String dataAuth = userPrincipal.getDataAuth();
        //生成返工单号
        String reworkMo = BussRework.getReworkNo(dataAuth);
        //返工工艺ID
        String techId = reworkInfo.getReworkProcess();
        // 投入工序
        String reworkGroup = reworkInfo.getReworkGroup();
        //制令单号
        String moNumber = reworkInfo.getMoNumber();
        //工序顺序
        String groupSeq = BussRework.getGroupSeq(reworkGroup);
        //如果为原单返工禁止修改工艺
        if ("Y".equals(reworkInfo.getIsNoRework())) {
            if (0 == BussRework.checkUpdateProcess(moNumber, techId, dataAuth)) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("原单返工禁止修改工艺", "default_module"));
            }
        }
        //制令单信息
        PmMoBase moBase = BussRework.getMoNumberInfo(moNumber, dataAuth);
        //返工计划数
        BigDecimal planQty = reworkInfo.getPlanQty();
        if (planQty == null) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("计划数量未填写", "default_module"));
        }
        if (NumberKit.isGreater(planQty, NumberKit.sub(moBase.getPlanQty(), moBase.getInputQty()))) {
            if (!"Y".equals(reworkInfo.getIsNoRework())) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("该返工制令单的剩余投入量不满足需要返工的产品数量", "default_module"));
            }
        }
        // 判断该返工制令单是否已经存在状态为开立的返工单，若存在，不允许重复建立
        int count = BussRework.checkIsExists(moNumber, dataAuth);
        if (count > 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("该返工制令单已存在状态为开立/判定中的返工单,不允许重复建立", "default_module"));
        }
        reworkInfo.setDocNo(reworkMo);
        reworkInfo.setReworkGroupSeq(groupSeq);
        reworkInfo.setStatus("1");
        //存库
        super.save(context, formList, domainList);
        //返回对象
        return reworkInfo;
    }
    /**
     * 数据保存完成后处理
     * <br/>在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     * @since 4.2.2
     */
    @Override
    public void saveCompleted(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList) throws Exception {
        super.saveCompleted(context, formList, domainList);
    }
}
