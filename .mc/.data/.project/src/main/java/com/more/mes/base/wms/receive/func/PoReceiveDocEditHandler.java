package com.more.mes.base.wms.receive.func;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.receive.BussReceive;

import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * @author wangxiang
 * @ClassName: PoReceiveDocEditHandler
 * @Description: 采购入库修改handler
 * @date 2022-12-20 19:35:28
 */
@DynamicUpdateHandler(pageCode = "pageEditReceiveDoc", areaCode = "blockEditReceiveDoc")
public class PoReceiveDocEditHandler extends AbstractUpdateHandlerAdapter {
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
        //只能修改开立中的采购单
        for (int i = 0; i < domainList.size(); i++) {
            UpdateFormDomain domain = domainList.get(i);
            WmsReceiveDoc receiveDoc = (WmsReceiveDoc) domain.getDomain();
            String id = receiveDoc.getId();
            //入库单明细，供应商校验
            //物料清单;
            List<? extends UpdateFormDomain> children = domain.getChildren();
            if (children.size() == 0) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("没有添加物料清单", "default_module"));
            }
            WmsReceiveDoc wmsReceiveDoc = ServiceFacade.getDaoSupport().find(id, WmsReceiveDoc.class);
            String docSource = wmsReceiveDoc.getDocSource();
            //采购入库单供应商
            String supplierId = receiveDoc.getSupplierId();
            Set<String> checkedItems = new HashSet<>();
            for (int j = 0; j < children.size(); j++) {
                WmsReceiveItem receiveItem = (WmsReceiveItem) children.get(j).getDomain();
                //操作标识，delete代表删除的明细，跳过验证
                String sysAction = children.get(j).getSysAction();
                if ("delete".equals(sysAction)) {
                    continue;
                }
                //项次+物料 重复验证
                String strJ = receiveItem.getItemCodeId() + receiveItem.getItemSeq() + receiveItem.getConnectDoc() + receiveItem.getWhId();
//				for (int k = 0; k < children.size() && j!=k ; k++) {
//					WmsReceiveItem receiveItemK = (WmsReceiveItem) children.get(k).getDomain();
//					//项次+物料
//					String strK = receiveItemK.getItemCodeId()+ receiveItemK.getItemSeq()+receiveItem.getConnectDoc()+receiveItem.getWhId();
//					if(strJ.equals(strK)) {
//						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("注 : 相同物料料号 ，项次，关联单据，仓库需要其中一个不同 ", "default_module"));
//					}
//				}
                if (checkedItems.contains(strJ)) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("注 : 相同物料料号 ，项次需不同 ", "default_module"));
                }

                checkedItems.add(strJ);

                if (!"4".equals(docSource)) {

                    // 采购单供应商验证
                    boolean flat = BussReceive.poInfoSupCheck(supplierId, receiveItem.getConnectDoc());
                    if (!flat) {
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText("采购单%s不属于当前所选供应商", "default_module",
                                        receiveItem.getConnectDoc()));
                    }
                    // 采购数量验证，入库单计划数量 <= 采购单计划数量 - 已经下达数量
                    boolean flat1 = BussReceive.poDetailPlanNumCheck(receiveItem.getPlanQty(),
                            receiveItem.getConnectDoc(), receiveItem.getItemCodeId(), receiveItem.getItemSeq(),
                            receiveItem.getId(), receiveDoc.getDataAuth());
                    if (!flat1) {
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("第%s行物料计划数量需小于等于采购单计划数量减去已下达数量", "default_module", j + 1));
                    }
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
        Object update = super.update(context, formList, domainList);
        // 蔡仁雄，bug：38558，更新采购明细已下达数量
        for (UpdateFormDomain updateFormDomain : domainList) {
            List<? extends UpdateFormDomain> children = updateFormDomain.getChildren();
            for (UpdateFormDomain child : children) {
                WmsReceiveItem receiveItem = (WmsReceiveItem) child.getDomain();
                long alreadyNum = ServiceFacade.getDaoSupport().queryForLong("SELECT COALESCE(SUM(T.PLAN_QTY),0) AS ALREADY_NUM FROM T_WMS_RECEIVE_ITEM T WHERE PO_DETAIL_ID = ?", receiveItem.getPoDetailId());
                PurchaseOrderDetail poDetailTmp = ServiceFacade.getDaoSupport().find(receiveItem.getPoDetailId(), PurchaseOrderDetail.class);
                poDetailTmp.setAlreadyNum(BigDecimal.valueOf(alreadyNum));
                ServiceFacade.getDaoSupport().update(poDetailTmp);
            }
        }
        return update;
    }
}
