package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.handler;

import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractExportHandlerAdapter;
import com.more.fw.api.buss.wisform.handler.dynamic.QueryHandler;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ExportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.mvc.annotation.DynamicExportHandler;

/**
*
* @author 蔡韩生
* 2023-05-05
*/
@DynamicExportHandler(pageCode = "pageQueryReceiveOrderList",areaCode = "blockQueryReceiveOrderList")
public class PurInListExportHandler  extends AbstractExportHandlerAdapter {
    /**
     * 预处理
     *
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @throws Exception
     */
    @Override
    public void exportBefore(DataImportExportContext context, ExportTask task) throws Exception {
        super.exportBefore(context, task);
    }

    /**
     * 每一行数据调一次,可以做些数据类型和格式转换
     *
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @param rowData 行数据
     * @return 行数据
     * @throws Exception
     */
    @Override
    public ExcelRowData writeRowBefore(DataImportExportContext context, ExportTask task, ExcelRowData rowData)
            throws Exception {
        ExcelRowData data = super.writeRowBefore(context, task, rowData);
        return data;
    }

    /**
     * 导入完成后执行
     * 
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @throws Exception
     */
    @Override
    public void exportEnd(DataImportExportContext context, ExportTask task) throws Exception {
        super.exportEnd(context, task);
    }

    /**
     * 数据导出时分页查询db的分页大小<br/>
     * 默认1000
     *
     * @return 分页大小
     */
    @Override
    public int readDbBatchSize() {
        return super.readDbBatchSize();
    }

	/**
	 * 返回用于导出数据时的通用查询handler<br/>
	 * 如果返回null则取查询列表的自定义handler(可以没有)<br/>
	 * 如果查询列表有自定义handler但是不想用，可以返回一个new AbstractQueryHandlerAdapter对象<br/>
	 * 在new AbstractQueryHandlerAdapter对象可以加上新的自定义逻辑<br/>
	 * 框架默认实现是返回new AbstractQueryHandlerAdapter对象，即导出不使用查询列表的自定义handler
	 *
	 */
    @SuppressWarnings("rawtypes")
	@Override
	public QueryHandler getQueryHandler() {
		return super.getQueryHandler();
	}
}
