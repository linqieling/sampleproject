package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.handler;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.common.cls.command.MultilingualUtil;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import com.more.fw.api.result.ResponseCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * @author 王毅
 * 2024-04-08
 */
@DynamicImportHandler(pageCode = "standard_ba36934f1a9645b3b56f3bc07a160956", areaCode = "blockWmsReceiveDocList")
public class WmsReceiveDocListImportHandle extends AbstractImportHandlerAdapter {
    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 预处理（该方法中平台未做事务，二开时可按需加事务）
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @throws Exception
     */
    @Override
    public void importBefore(DataImportExportContext context, ImportTask task) throws Exception {
        super.importBefore(context, task);
    }

    /**
     * Excel数据读取后处理
     *
     * @param context       导入导出请求上下文
     * @param task          导入任务信息
     * @param sheetIndex    工作簿的索引，从0开始
     * @param rowNumber     行号，从0开始
     * @param originRowData Excel原始的行数据,key是列号，从0开始
     * @return 返回一个新的行数据
     * @throws Exception
     */
    @Override
    public Map<Integer, String> readRowAfter(DataImportExportContext context, ImportTask task, int sheetIndex, int rowNumber, Map<Integer, String> originRowData) throws Exception {
        return super.readRowAfter(context, task, sheetIndex, rowNumber, originRowData);
    }

    /**
     * Excel行数据转换后处理<br/>
     * 包括数据类型转换和主子表数据的规整
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @param rowData 由默认处理器转换后的Excel行数据（包括子表的数据）
     * @return 返回被重写后的转换后的Excel行数据（包括子表的数据）
     */
    @Override
    public ExcelRowData convertRowDataAfter(DataImportExportContext context, ImportTask task, ExcelRowData rowData) throws Exception {


        ExcelRowData excelRowData = super.convertRowDataAfter(context, task, rowData);

        Map<String, List<ExcelRowData>> children = excelRowData.getChildren();
        // 退货单号
        String docNo = (String) excelRowData.getFinalColumnValues().get(0).getValue();
        // 客户编号
        String customCode = StrKit.toString(excelRowData.getFinalColumnValues().get(6).getValue());
        if (children.isEmpty()) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText(docNo + "子项数据为空,至少填写一笔物料", "default_module"));
        }

        //通过 获取 children 中唯一键对应的值来获取入库单物料料号列表
        List<ExcelRowData> childrenExcelRowDataList = children.get(children.keySet().iterator().next());
        // 遍历入库单物料料号列表列表进行验证
        childrenExcelRowDataList.stream().forEach(childrenExcelRowData -> {
            List<DynamicColValue> finalColumnValues = childrenExcelRowData.getFinalColumnValues();
            String itemSeq = (String) finalColumnValues.get(0).getValue();
            String itemCodeId = (String) finalColumnValues.get(1).getValue();
            //与销售发货单保持一致，产品保存 wy 2024/4/28
            String bomVer = (String) finalColumnValues.get(6).getValue();
            CoBom coBom = findCoBomByItemCodeIdAndModelVer(itemCodeId, bomVer, context.getUserPrincipal().getDataAuth());
            //入库单物料料号表里面的产品bomId字段,关联产品Bom表 wy 2024/4/28
            childrenExcelRowData.putFinalColumnValue("modelCodeId",coBom.getId());

            BigDecimal planQty = new BigDecimal((String) finalColumnValues.get(2).getValue());
            String connectDoc = (String) finalColumnValues.get(3).getValue();
            //检测销售单号是否在系统销售单中
            /* 2024-04-24，林逸轩，#38666，修复使用connectDoc去查出库单表的docNo导致空指针异常
            int count = BussReceive.getOutDocInfo(connectDoc, itemCodeId,
                    "DJ12", context.getUserPrincipal().getDataAuth());
            */
            // 2024/08/05 lj #38666 条件T1.DATA_VERSION= ? 错误，改为T1.MODEL_VER = ? ,T1.CONNECT_DOC = ? 改为 T.DOC_NO 
            String sql = " SELECT count(1) FROM T_WMS_OUTSTOCK_DOC T LEFT JOIN T_WMS_OUTSTOCK_ITEM T1 "
                    + " ON T1.OUTSTOCK_DOC_ID = T.ID LEFT JOIN T_CO_BOM T2 ON T1.MODEL_CODE_ID = T2.ID "
                    + " WHERE T.DOC_NO = ? AND T.DOC_TYPE = ? "
                    + " AND T.DATA_AUTH = ? AND ((T1.ITEM_CODE_ID = ? and T1.MODEL_VER = ?) "
                    + " OR (T2.ITEM_CODE_ID = ? AND T2.MODEL_VER = ?))"
                    + " AND T.CUST_ID = ?";
            int count = daoSupport.queryForInt(sql, connectDoc, "DJ12", context.getUserPrincipal().getDataAuth(),
                    itemCodeId, bomVer, itemCodeId, bomVer, customCode);
            if (count < 1) {
                //wy 验证销售单号的时候可以保证客户一致性问题 2024/4/28
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("销售单号不在系统销售单中或请保持客户一致", "default_module"));
            }
            // 2024-04-24，林逸轩，#38666，修复使用connectDoc去查出库单表的docNo导致空指针异常
            IWrapper<WmsOutstockDoc> wmsOutstockDocWrapper = WrapperBuilder.create(WmsOutstockDoc.class).eq(WmsOutstockDoc::getDocNo, connectDoc);
            WmsOutstockDoc wmsOutstockDoc = daoSupport.queryForBean(wmsOutstockDocWrapper);

            if (ObjectKit.isEmpty(wmsOutstockDoc)) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("查询不到对应的出库单信息，请检查销售单号", "default_module"));
            }
            /*
                IWrapper<WmsOutstockItem> wmsOutstockItemWrapper = WrapperBuilder.create(WmsOutstockItem.class).eq(WmsOutstockItem::getItemCodeId, itemCodeId)
                .eq(WmsOutstockItem::getOutstockDocId, wmsOutstockDoc.getId()).eq(WmsOutstockItem::getItemSeq, itemSeq);
            */

            // 查询出库单和出库单项信息进行验证
            IWrapper<WmsOutstockItem> wmsOutstockItemWrapper = WrapperBuilder.create(WmsOutstockItem.class)
                    .eq(WmsOutstockItem::getItemCodeId, itemCodeId)
                    .eq(WmsOutstockItem::getOutstockDocId, wmsOutstockDoc.getId())
                    // .eq(WmsOutstockItem::getConnectDoc, connectDoc)
                    .eq(WmsOutstockItem::getItemSeq, new BigDecimal(itemSeq))
                    .eq(WmsOutstockItem::getDataAuth, context.getUserPrincipal().getDataAuth());
            List<WmsOutstockItem> itemList = daoSupport.queryForBeanList(wmsOutstockItemWrapper);
            if (itemList == null || itemList.isEmpty()) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("物料不在系统销售单中，请仔细核对料号，项次", "default_module"));
            }

            IWrapper<WmsReceiveItem> wmsReceiveItemWrapper = WrapperBuilder.create(WmsReceiveItem.class).eq(WmsReceiveItem::getItemCodeId, itemCodeId)
                    .eq(WmsReceiveItem::getConnectDoc, connectDoc).eq(WmsReceiveItem::getItemSeq, new BigDecimal(itemSeq));
            List<WmsReceiveItem> wmsReceiveItems = daoSupport.queryForBeanList(wmsReceiveItemWrapper);
            //计算 planQty 字段的总和
            planQty = wmsReceiveItems.stream()
                    .map(WmsReceiveItem::getPlanQty)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).add(planQty);
            BigDecimal outQty = itemList.stream()
                    .map(WmsOutstockItem::getOutQty)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 检查计划数量是否大于出库数量
            if (planQty.compareTo(outQty) > 0) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("计划数量不能大于出库数量", "default_module"));
            }


        });

        return excelRowData;
    }
    /**
     * 执行db操作，更新或者插入
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @param rowData Excel行数据
     * @return 执行受影响的行数(主表 + 子表)
     * @throws Exception
     */
    @Override
    public void writeDbBefore(DataImportExportContext context, ImportTask task, ExcelRowData rowData) throws Exception {
        super.writeDbBefore(context, task, rowData);
    }

    /**
     * 导入完成后执行，最后提交事务（该方法中平台未做事务，二开时可按需加事务）
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @throws Exception
     */
    @Override
    public void importEnd(DataImportExportContext context, ImportTask task) throws Exception {
        super.importEnd(context, task);
    }

    /**
     * 批量操作db的批量数 默认1000
     *
     * @return
     */
    @Override
    public int writeDbBatchSize() {
        return super.writeDbBatchSize();
    }

    private CoBom findCoBomByItemCodeIdAndModelVer(String itemCodeId, String modelVer, String dataAuth) {
        IWrapper<CoBom> cWrapper1 = WrapperBuilder.create(CoBom.class);
        cWrapper1.eq(CoBom::getItemCodeId, itemCodeId).eq(CoBom::getModelVer, modelVer).eq(CoBom::getDataAuth,
                dataAuth);
        CoBom coBom = daoSupport.queryForBean(cWrapper1);
        if (coBom==null){
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("产品料号不存在"));
        }
        return coBom;
    }
}
