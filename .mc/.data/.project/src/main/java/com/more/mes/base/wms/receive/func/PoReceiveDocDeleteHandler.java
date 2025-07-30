package com.more.mes.base.wms.receive.func;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.receive.BussReceive;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;


@DynamicDeleteHandler(pageCode = "pageQueryReceiveOrderList", areaCode = "blockQueryReceiveOrderList")
public class PoReceiveDocDeleteHandler extends AbstractDeleteHandlerAdapter {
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
    public List<DeleteForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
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
    public List<DeleteFormDomain> convertToDomain(OpenRequestContext context, List<DeleteForm> formList)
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
    public void dataPermission(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
            throws Exception {
        super.dataPermission(context, formList, domainList);
    }
    private static final Logger LOGGER = LoggerFactory.getLogger(BussReceive.class);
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
    public Object delete(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList) throws Exception {
        //只能删除开立状态的入库单
        for (int i = 0; i < domainList.size(); i++) {
            DeleteFormDomain domain = domainList.get(i);
            String id = (String) domain.getDomain().getId();
            if (BussReceive.isMeetDelOrCloseCondition(id)) {
                continue;
            } else {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("只能删除开立状态的采购单", "default_module"));
            }

        }
        // 蔡仁雄，bug：38558，更新采购明细已下达数量fupdatePoDetailAlreadyNum
        List<String> receiveDocIdlist = domainList.stream().map(e -> e.getDomain().getId()).collect(Collectors.toList());
        LOGGER.info("[采购入库单删除] ---------------》 receiveDocIdlist-长度："+receiveDocIdlist.size());
        for (String str : receiveDocIdlist) {
            LOGGER.info("[采购入库单删除] ---------------》 receiveDocIdlist："+str);
        }
        // 入库单物料料号
        List<WmsReceiveItem> itemList = BussReceive.getWmsReceiveItemListByDocIdList(receiveDocIdlist);
        for (WmsReceiveItem wItem : itemList) {
            LOGGER.info("[采购入库单删除] ---------------》 itemList："+wItem.getId());
        }
        // 更新对应采购明细已下达数量
        for (WmsReceiveItem item : itemList) {
            BussReceive.updatePoDetailAlreadyNum(item.getPoDetailId(), item.getPlanQty());
        }
        return super.delete(context, formList, domainList);
    }
}
