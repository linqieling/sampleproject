package moredev.wmsinfo.wmsmanage.stockmanagement.freezingmanagement.web.handler;

import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
*
* @author 林逸轩
* 2024-04-19
*/
@DynamicImportHandler(pageCode = "pageOutMaterielInfo",areaCode = "blockOutMaterielInfo")
public class OutStockDocImportHandler extends AbstractImportHandlerAdapter {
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
        return super.convertRowDataAfter(context, task, rowData);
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
        // 2024-04-22，林逸轩，#38569，增加生产领料导入功能
        Map<String, List<ExcelRowData>> children = rowData.getChildren();

        // 针对主表进行判断操作
        if ("wmsOutstockDoc".equals(rowData.getObjectName())) {
            if (MapKit.isNotEmpty(children)) {
                Set<String> keySet = children.keySet();
                List<String> keyList = new ArrayList<>(keySet);
                if (!keyList.isEmpty()) {
                    // 物料料号、项次、出库单号
                    String itemCode = "", itemSeq = "", itemCode1 = "", itemSeq1 = "", docNo = "", docNo1 = "";
                    // 物料料号下标、项次下标、出库单号下标
                    int itemCodeCol = 0, itemSeqCol = 0, docNoCol = 0;
                    for (String key : keyList) {
                        // 获取明细行数据
                        List<ExcelRowData> rowDataList = children.get(key);
                        if (!rowDataList.isEmpty()) {
                            for (int i = 0; i < rowDataList.size(); i++) {
                                ExcelRowData childrenRow = rowDataList.get(i);
                                List<DynamicColValue> childrenList = childrenRow.getOriginColumnValues();
                                if (!childrenList.isEmpty()) {
                                    // 初始化时通过一次循环获得物料料号和项次数据的下标，并初始化物料料号和项次
                                    if (itemCodeCol == 0 && itemSeqCol == 0) {
                                        for (int j = 0; j < childrenList.size(); j++) {
                                            if ("itemSeq".equals(childrenList.get(j).getFieldName())) itemSeqCol = j;
                                            if ("itemCode".equals(childrenList.get(j).getFieldName())) itemCodeCol = j;
                                            if ("docNo".equals(childrenList.get(j).getFieldName())) docNoCol = j;
                                        }
                                    }
                                    // 对物料料号、项次、出库单号赋值
                                    itemCode = StrKit.toString(childrenList.get(itemCodeCol).getValue());
                                    itemSeq = StrKit.toString(childrenList.get(itemSeqCol).getValue());
                                    docNo = StrKit.toString(childrenList.get(docNoCol).getValue());
                                }
                                for (int j = i + 1; j < rowDataList.size(); j++) {
                                    List<DynamicColValue> childrenList1 = rowDataList.get(j).getOriginColumnValues();
                                    if (!childrenList.isEmpty()) {
                                        // 对作比较的物料料号、项次、出库单号赋值
                                        itemCode1 = StrKit.toString(childrenList1.get(itemCodeCol).getValue());
                                        itemSeq1 = StrKit.toString(childrenList1.get(itemSeqCol).getValue());
                                        docNo1 = StrKit.toString(childrenList1.get(docNoCol).getValue());
                                    } else {
                                        break;
                                    }
                                    // 判断相同物料的项次不可相同
                                    if (itemCode.equals(itemCode1) && itemSeq.equals(itemSeq1) && docNo.equals(docNo1)) {
                                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                                ServiceFacade.getMessageSource().getProText("同一出库单中相同物料明细的项次不可重复，导入失败！", "default_module"));
                                    }
                                }
                            }
                        } else {
                            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                    ServiceFacade.getMessageSource().getProText("物料明细为空，导入失败！", "default_module"));
                        }
                    }
                }
            }
        }
        // 设置ERP导入为否
        rowData.putFinalColumnValue("isUploadErp", "N");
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
}
