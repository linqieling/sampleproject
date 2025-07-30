package com.more.mes.base.wms.receive.func;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.common.barcode.GetSnService;

import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * @author wangxiang
 * @ClassName: PoReceiveDocInsertHandler
 * @Description: 采购入库
 * @date 2022-12-20 19:00:51
 */
@DynamicInsertHandler(pageCode = "pageAddReceiveDoc", areaCode = "blockAddReceiveDoc")
public class PoReceiveDocInsertHandler extends AbstractInsertHandlerAdapter {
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
    public List<InsertForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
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
    public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList) throws Exception {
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
    public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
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
    public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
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
    public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
        //单表单
        for (InsertFormDomain insertFormDomain : domainList) {
            BaseDomain baseDomain = insertFormDomain.getDomain();
            // 得到持久化的domain对象
            WmsReceiveDoc receiveDoc = (WmsReceiveDoc) baseDomain;

            GetSnService gss = new GetSnService();
            String docNo = gss.getSnForDocNum("DJ02", receiveDoc.getDispatchSn(),
                    context.getUserPrincipal().getUserId(), context.getUserPrincipal().getDataAuth());

            if (StrKit.containsIgnoreCase(docNo, "NG")) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("生成单号规则配置异常:", "default_module") + docNo);
            }
            receiveDoc.setDocNo(docNo);// 入库单号
            receiveDoc.setDocStatus("1");
            receiveDoc.setIsUploadErp("N");
            receiveDoc.setDocSource("1");
            // 物料清单
            List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
            List<WmsReceiveItem> receiveItemlist = new ArrayList<WmsReceiveItem>();
            if (children.size() == 0) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("没有添加物料清单", "default_module"));
            }
            // 采购入库单供应商
            String supplierId = receiveDoc.getSupplierId();
            for (int i = 0; i < children.size(); i++) {
                WmsReceiveItem receiveItem = (WmsReceiveItem) children.get(i).getDomain();
                //项次+物料重复验证
                String strI = receiveItem.getItemCodeId() + receiveItem.getItemSeq() + receiveItem.getConnectDoc() + receiveItem.getWhId();
                for (int j = 0; j < children.size() && j != i; j++) {
                    WmsReceiveItem receiveItemJ = (WmsReceiveItem) children.get(j).getDomain();
                    //项次+物料
                    String strJ = receiveItemJ.getItemCodeId() + receiveItemJ.getItemSeq() + receiveItemJ.getConnectDoc() + receiveItemJ.getWhId();
                    if (strJ.equals(strI)) {
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("注 : 相同物料料号 ，项次，关联单据，仓库需有一个不同 ", "default_module"));
                    }
                }
                // 采购单供应商验证
                boolean flat = BussReceive.poInfoSupCheck(supplierId, receiveItem.getConnectDoc());
                if (!flat) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("采购单%s不属于当前所选供应商", "default_module", receiveItem.getConnectDoc()));
                }
                //采购数量验证，入库单计划数量 <= 采购单计划数量 - 已经下达数量
                boolean flat1 = BussReceive.poDetailPlanNumCheck(receiveItem.getPlanQty(), receiveItem.getPoDetailId());
                if (!flat1) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("第%s行物料计划数量需小于等于采购单计划数量减去已下达数量", "default_module", i + 1));
                }
                receiveItem.setDocNo(receiveDoc.getDocNo());// 采购入库单
                receiveItem.setReceiveDocId(receiveDoc.getId());// 关联入库单
                receiveItem.setStatus("1");
                receiveItemlist.add(receiveItem);
                // 蔡仁雄，bug：38558，更新采购明细已下达数量
                //已下达数量
                PurchaseOrderDetail poDetailTmp = ServiceFacade.getDaoSupport().find(receiveItem.getPoDetailId(), PurchaseOrderDetail.class);
                poDetailTmp.setAlreadyNum(ObjectKit.defaultIfNull(poDetailTmp.getAlreadyNum(), BigDecimal.ZERO).add(receiveItem.getPlanQty()));
                ServiceFacade.getDaoSupport().update(poDetailTmp);
                // 采购单单据状态更新成操作中
                ServiceFacade.getDaoSupport().executeSQL("UPDATE T_WMS_PO_INFO SET STATUS = '2' WHERE STATUS = '1' AND ID = (SELECT PO_ID FROM T_WMS_PO_DETAIL WHERE ID = ?)", receiveItem.getPoDetailId());
            }
        }
//		BussReceive.addReceiveDoc(receiveDoc, receiveItemlist);
        return super.save(context, formList, domainList);
    }
}
