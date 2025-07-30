package moredev.wmsinfo.buildarea.web.handler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.FileKit;
import com.more.fw.sdk.ServiceFacade;

/**
 *
 * @author 张庭枫 2023-06-26
 */
@DynamicImportHandler(pageCode = "standard_1b92c379027045c197f02de8fd514c99", areaCode = "table_1uloukd2xwc")
public class StorekeeperImport extends AbstractImportHandlerAdapter {

	private static final Logger log = LoggerFactory.getLogger(StorekeeperImport.class);

	/**
	 * 预处理
	 *
	 * @param context 导入导出请求上下文
	 * @param task    导入任务信息
	 * @throws Exception
	 */
	@Override
	public void importBefore(DataImportExportContext context, ImportTask task) throws Exception {
		String tempFile = null;
		try {
			String dataAuth = context.getUserPrincipal().getDataAuth();
			// 获取导入的Excel文件
			tempFile = super.getImportExcelFile(context, task);
			log.info("文件下载到临时目录下：{}", tempFile);
			// 读取excel内容
			EasyExcel.read(tempFile).sheet(0).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
				List<String> storekeeperList = new ArrayList<String>();

				@Override
				public void invoke(Map<Integer, String> data, AnalysisContext context) {
					// 获取库管员名称列表
					storekeeperList.add(data.get(0));
				}

				@Override
				public void doAfterAllAnalysed(AnalysisContext context) {
					// 导入列表判重
					Map<String, Integer> nameMap = new HashMap<>();
					for (int i = 0; i < storekeeperList.size(); i++) {
						String name = storekeeperList.get(i);
						if (nameMap.containsKey(name)) {
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getPlatText(
											name + " 重复，第 " + (i + 1) + " 行和第 " + nameMap.get(name) + " 行重复"));
						} else {
							nameMap.put(name, i + 1);
						}
					}
					// 判定用户是否存在
					for (int i = 0; i < storekeeperList.size(); i++) {
						String name = storekeeperList.get(i);
						String sql = "SELECT COUNT(*) \n" + "FROM SY_USER T1\n" + "LEFT JOIN SY_DATA_AUTH T2\n"
								+ "ON T1.ID = T2.USER_ID\n" + "WHERE T2.DEPT_ID = ?\n" + "AND T1.NAME = ?";
						Integer count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { dataAuth, name });
						if (count < 1) {
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade
									.getMessageSource().getProText("第 %s行：%s用户不存在","default_module",i + 1,name));
						}
					}
					
				}
			}).doRead();
		} finally {
			// 删除临时文件
			if (tempFile != null) {
				FileKit.del(tempFile);
			}
		}
		// 抛这个异常，表示导入流程结束，不用做后续的操作
		// 这一步很关键，不能遗漏，否则系统内置的导入流程会继续执行
//        throw new ExtApiRejectException();
		// super.importBefore(context, task);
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
		String name = originRowData.get(0);
		String sql = "SELECT ID FROM SY_USER \n" + "WHERE NAME = ?\n";
		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { name });
		String userId = (String) map.get("ID");
		originRowData.put(0, userId);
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
	public ExcelRowData convertRowDataAfter(DataImportExportContext context, ImportTask task, ExcelRowData rowData)
			throws Exception {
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
		// 数据库判重
		String dataAuth = context.getUserPrincipal().getDataAuth();
		List<DynamicColValue> originColumnValues = rowData.getOriginColumnValues();
		Integer rowNumber = rowData.getRowNumber();
		DynamicColValue dynamicColValue = originColumnValues.get(0);
		String sql = "SELECT COUNT(*) FROM T_WMS_ITEM_CONTROL WHERE DATA_AUTH = ? AND STORE_EMP = ?";
		Integer count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { dataAuth, dynamicColValue.getValue() });
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("第%s行已存在库管员数据", "default_module", rowNumber));
		}
		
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
