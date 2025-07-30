package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.handler;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.FileKit;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
 
import net.bytebuddy.asm.Advice.This;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * @author 王毅
 * 2024-02-18
 */
@DynamicImportHandler(pageCode = "pageCoItemList", areaCode = "blockCoItemList")
public class CoItemInformation extends AbstractImportHandlerAdapter {
	private Logger logging = LoggerFactory.getLogger(This.class);

    /**
     * 预处理
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @throws Exception
     */
    @Override
    public void importBefore(DataImportExportContext context, ImportTask task) throws Exception {
		// 2024-04-23，林逸轩，#38643，校验导入的物料是否重复
		String tempFile = null;
		UserPrincipal userPrincipal = context.getUserPrincipal();
		try {
			tempFile = super.getImportExcelFile(context, task);
			List<String> itemCodeList = new ArrayList<String>();
			DaoSupport daoSupport = context.getDaoSupport();
			// 读取excel内容
			EasyExcel.read(tempFile).sheet(0).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
				@Override
				public void invoke(Map<Integer, String> data, AnalysisContext context) {
					// 读取行数据
					String itemCode = data.get(0);
					// 判断是否存在重复填写的物料料号
					if (itemCodeList.contains(itemCode)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("物料料号:%s重复填写，导入失败！",
										"default_module", itemCode));
					} else {
						itemCodeList.add(itemCode);
					}
				}
				@Override
				public void doAfterAllAnalysed(AnalysisContext context) {

				}
			}).doRead();

			// 查询填写的物料料号在数据库中是否存在
			IWrapper<CoItem> iWrapper = WrapperBuilder.create(CoItem.class);
			iWrapper.eq(CoItem::getDataAuth, userPrincipal.getDataAuth())
					.in(CoItem::getItemCode, itemCodeList);
			List<CoItem> itemList = daoSupport.queryForBeanList(iWrapper);

			// 将有问题的料号拼接到报错信息中并返回
			StringBuilder errorItemCode = new StringBuilder();
			if (itemList != null && !itemList.isEmpty()) {
				for (CoItem coItem : itemList) {
					if (StrKit.isBlank(errorItemCode)) {
						errorItemCode.append(coItem.getItemCode());
					} else {
						errorItemCode.append(",").append(coItem.getItemCode());
					}
				}
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("物料料号:%s已存在，导入失败！",
								"default_module", StrKit.toString(errorItemCode)));
			}
			super.importBefore(context, task);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		} finally {
			// 删除临时文件
			if (tempFile != null) {
				FileKit.del(tempFile);
			}
		}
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
    public Map < Integer, String > readRowAfter(DataImportExportContext context, ImportTask task, int sheetIndex, int rowNumber, Map < Integer, String > originRowData) throws Exception {

        try {
        	if (originRowData.size()>5) {
        		String ITEM_ATTR = originRowData.get(2);
                String ITEM_MODEL = originRowData.get(27);
                String ABC_TYPE = originRowData.get(6);
                if ("成品".equals(ITEM_ATTR)) {
					if (StrKit.isBlank(ITEM_MODEL)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("生产分类为成品，机型不可为空", "default_module"));
					}
				}else {
					if (StrKit.isBlank(ABC_TYPE)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("物料ABC类不可为空", "default_module"));
					}
				}
    		}
//        	else {
//    			String ITEM_NAME = originRowData.get(0);
//                String ITEM_CODE = originRowData.get(1);
//                String ITEM_SPEC = originRowData.get(2);
//                if (StrKit.isBlank(ITEM_NAME)) {
//                	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("物料基础信息表中物料名称不可为空", "default_module"));
//				}else if (StrKit.isBlank(ITEM_CODE)) {
//                	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("物料基础信息表中物料料号不可为空", "default_module"));
//				}else if (StrKit.isBlank(ITEM_SPEC)) {
//                	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("物料基础信息表中物料规格不可为空", "default_module"));
//				}
//			}
        	 return super.readRowAfter(context, task, sheetIndex, rowNumber, originRowData);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.toString());

		}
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

        try {
        	return super.convertRowDataAfter(context, task, rowData);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.toString());

		}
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

        try {
			super.writeDbBefore(context, task, rowData);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.toString());

		}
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
		try {
			super.importEnd(context, task);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());

		}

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
