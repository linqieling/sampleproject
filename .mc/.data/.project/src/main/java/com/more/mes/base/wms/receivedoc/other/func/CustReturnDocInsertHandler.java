package com.more.mes.base.wms.receivedoc.other.func;

import java.math.BigDecimal;
import java.util.List;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.barcode.GetSnService;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

/**
 * 
 * @ClassName: CustReturnDocInsertHandler
 * @Description: 产品客退
 * @author wangxiang
 * @date 2023-03-09 11:39:33
 */
@DynamicInsertHandler(pageCode = "pageAddCustReturnReceive", areaCode = "blockAddCustReturnReceive")
public class CustReturnDocInsertHandler extends AbstractInsertHandlerAdapter {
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
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        GetSnService getSnService = new GetSnService();
        UserPrincipal userPrincipal = context.getUserPrincipal();
        for (InsertFormDomain insertFormDomain: domainList) {
            BaseDomain domain = insertFormDomain.getDomain();
            List < ? extends InsertFormDomain > children = insertFormDomain.getChildren();
            if (domain instanceof WmsReceiveDoc) {
                WmsReceiveDoc wmsReceiveDoc = (WmsReceiveDoc) domain;
                String docNo = getSnService.getSnForDocNum("DJ04", wmsReceiveDoc.getDispatchSn(),
                    userPrincipal.getUserId(),
                    userPrincipal.getDataAuth());
                if (docNo.indexOf("NG") != -1) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), docNo);
                }
                wmsReceiveDoc.setDocNo(docNo);
                wmsReceiveDoc.setDocStatus("1");
                for (InsertFormDomain childrenDomain: children) {
                    BaseDomain childDomain = childrenDomain.getDomain();
                    if (childDomain instanceof WmsReceiveItem) {

                        WmsReceiveItem receiveItem = (WmsReceiveItem) childDomain;
                        IWrapper<WmsOutstockDoc> wmsOutstockDocWrapper = WrapperBuilder.create(WmsOutstockDoc.class).eq(WmsOutstockDoc::getDocNo, receiveItem.getConnectDoc());
                        WmsOutstockDoc wmsOutstockDoc = daoSupport.queryForBean(wmsOutstockDocWrapper);
                        // 查询出库单和出库单项信息进行验证
                        IWrapper<WmsOutstockItem> wmsOutstockItemWrapper = WrapperBuilder.create(WmsOutstockItem.class).eq(WmsOutstockItem::getItemCodeId, receiveItem.getItemCodeId())
                                .eq(WmsOutstockItem::getOutstockDocId, wmsOutstockDoc.getId()).eq(WmsOutstockItem::getItemSeq, receiveItem.getItemSeq());
                        WmsOutstockItem wmsOutstockItem = daoSupport.queryForBean(wmsOutstockItemWrapper);
                        if (wmsOutstockItem == null) {
                            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("物料不在系统销售单中，请仔细核对料号，项次", "default_module"));
                        }
                        //计划数量不能大于出库数量
                        IWrapper<WmsReceiveItem> wmsReceiveItemWrapper = WrapperBuilder.create(WmsReceiveItem.class).eq(WmsReceiveItem::getItemCodeId, receiveItem.getItemCodeId())
                                .eq(WmsReceiveItem::getConnectDoc, receiveItem.getConnectDoc()).eq(WmsReceiveItem::getItemSeq, receiveItem.getItemSeq());
                        List<WmsReceiveItem> wmsReceiveItems = daoSupport.queryForBeanList(wmsReceiveItemWrapper);
                        //计算 planQty 字段的总和
                        BigDecimal planQty = wmsReceiveItems.stream()
                                .map(WmsReceiveItem::getPlanQty)
                                .reduce(BigDecimal.ZERO, BigDecimal::add).add(receiveItem.getPlanQty());
                        BigDecimal outQty = wmsOutstockItem.getOutQty();
                        if (planQty.compareTo(outQty)>0){
                            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("计划数量大于出库数量", "default_module"));
                        }
                        receiveItem.setDocNo(docNo);
                    }
                }
            }
        }
        return super.save(context, formList, domainList);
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