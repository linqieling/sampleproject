package moredev.defaultmodule.qmsinfo.mrbitem.web.handler;

import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.common.enums.MrbAddTypeEnum;

import java.util.List;
import java.util.Map;

/**
*
* @author 林逸轩
* 2024-04-23
*/ 
@DynamicImportHandler(pageCode = "pageMRBConfig",areaCode = "blockMRBConfig")
public class MrbImportHandler extends AbstractImportHandlerAdapter {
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
        // 2024-04-23，林逸轩，#37495，通过新增方式选中值来校验各字段是否必填
        // 获取导入的行数据进行循环判断
        List<DynamicColValue> rowValues = rowData.getOriginColumnValues();
        if (rowValues != null && !rowValues.isEmpty()) {
            // 物料ABC类、新增方式、物料料号、物料分组
            String abcType = "", addType = "", itemCodeId = "", itemGenre = "";
            for (DynamicColValue dynamicColValue : rowValues) {
                if ("abcType".equals(dynamicColValue.getFieldName()))
                    abcType = StrKit.toString(dynamicColValue.getValue());
                if ("addType".equals(dynamicColValue.getFieldName()))
                    addType = StrKit.toString(dynamicColValue.getValue());
                if ("itemCodeId".equals(dynamicColValue.getFieldName()))
                    itemCodeId = StrKit.toString(dynamicColValue.getValue());
                if ("itemGenre".equals(dynamicColValue.getFieldName()))
                    itemGenre = StrKit.toString(dynamicColValue.getValue());
            }

            switch (MrbAddTypeEnum.getByCode(addType)) {
                case MRB_ADD_ABC_TYPE : if (StrKit.isBlank(abcType)) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("新增方式为物料ABC类时，物料ABC类不可为空，导入失败！",
                                    "default_module"));
                }
                case MRB_ADD_ITEM_CODE : if (StrKit.isBlank(itemCodeId)) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("新增方式为物料料号时，物料料号不可为空，导入失败！",
                                    "default_module"));
                }
                case MRB_ADD_ITEM_GENRE : if (StrKit.isBlank(itemGenre)) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("新增方式为物料分组时，物料分组不可为空，导入失败！",
                                    "default_module"));
                }
            }
        }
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
