package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.handler;

import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.common.tools.DateKit;

import java.util.Map;

/**
*
* @author 王翔
* 2023-01-12
*/
@DynamicImportHandler(pageCode = "pagePurchaseList",areaCode = "blockPurchaseList")
public class ImportPurchaseOrderHandler extends AbstractImportHandlerAdapter {
    /**
     * 预处理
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
        rowData.putFinalColumnValue("openMan", context.getUserPrincipal().getUserId());
        rowData.putFinalColumnValue("openTime", DateKit.currentTime());
        rowData.putFinalColumnValue("status", "1");
        
    	super.writeDbBefore(context, task, rowData);
    }

    /**
     * 导入完成后执行，最后提交事务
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
