package moredev.wmsinfo.buildarea.web.handler;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.wms.storekeeperitem.ItemControl;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.util.ImportFilterUtils;

/**
 * @author 张庭枫 2024-03-14
 */
@DynamicImportHandler(pageCode = "standard_1b92c379027045c197f02de8fd514c99", areaCode = "tableItemControlList")
public class StoreKeeperManagerImportHandler extends AbstractImportHandlerAdapter {

	private final Logger LOGGER = LoggerFactory.getLogger(StoreKeeperManagerImportHandler.class);

	private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	private ImportFilterUtils importFilterUtils;

//    private Boolean needToJudge = true;

	/**
	 * 预处理（该方法中平台未做事务，二开时可按需加事务）
	 *
	 * @param context 导入导出请求上下文
	 * @param task    导入任务信息
	 * @throws Exception
	 */
	@Override
	public void importBefore(DataImportExportContext context, ImportTask task) throws Exception {
		try {
			UserPrincipal userPrincipal = context.getUserPrincipal();
			String dataAuth = userPrincipal.getDataAuth();
			IWrapper<ItemControl> iWrapper = WrapperBuilder.create(ItemControl.class).eq(ItemControl::getDataAuth,
					dataAuth);
			List<ItemControl> testItems = daoSupport.findAll(iWrapper);
			importFilterUtils = new ImportFilterUtils("StoreKeeperManagerImportHandler",
					testItems.parallelStream().map(ItemControl::getStoreEmp).collect(Collectors.toList()));
//            needToJudge = true;
			super.importBefore(context, task);
		} catch (Exception e) {
			if (null != importFilterUtils) {
				importFilterUtils.close();
			}
			throw e;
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
	public Map<Integer, String> readRowAfter(DataImportExportContext context, ImportTask task, int sheetIndex,
			int rowNumber, Map<Integer, String> originRowData) throws Exception {
		try {
			String name = originRowData.get(0);
			importFilterUtils.mightContainInExcelBloom(name);
			LOGGER.error("readRowAfter.originRowData=={}",JsonKit.toJson(originRowData));
			return super.readRowAfter(context, task, sheetIndex, rowNumber, originRowData);
		} catch (Exception e) {
			importFilterUtils.close();
			throw e;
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
	public ExcelRowData convertRowDataAfter(DataImportExportContext context, ImportTask task, ExcelRowData rowData)
			throws Exception {
		try {
			LOGGER.error("convertRowDataAfter.rowData=={}",JsonKit.toJson(rowData.getFinalColumnValues()));
			return super.convertRowDataAfter(context, task, rowData);
		} catch (Exception e) {
			importFilterUtils.close();
			throw e;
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
			LOGGER.error("writeDbBefore.rowData=={}",JsonKit.toJson(rowData.getFinalColumnValues()));
			importFilterUtils.mightContainInDbBloom(StrKit.toString(rowData.getFinalColumnValues().get(0).getValue()));
			//isHasDuplication();
			super.writeDbBefore(context, task, rowData);
		} catch (Exception e) {
			importFilterUtils.close();
			throw e;
		}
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
		try {
			//isHasDuplication();
			Integer totalSuccessCount = task.getTotalSuccessCount();
			if ( totalSuccessCount==0){
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), "导入失败,未导入数据");
			}
			super.importEnd(context, task);
		} finally {
			importFilterUtils.close();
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

	private void isHasDuplication() {
//        if (needToJudge) {
		String duplicateInExcel = importFilterUtils.outputDuplicateInExcel();
		String duplicateInDb = importFilterUtils.outputDuplicateInDb();
		if (StrKit.isNotBlank(duplicateInExcel)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), "库管员姓名: " + duplicateInExcel + "与表格中数据重复");
		}
		if (StrKit.isNotBlank(duplicateInDb)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), "库管员姓名: " + duplicateInDb + "与系统中已有数据重复");
		}
//            needToJudge = false;
//        }
	}
}
