package moredev.productionctrl.technology.ecnchangemanage.web.handler;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractExportHandlerAdapter;
import com.more.fw.api.buss.wisform.handler.dynamic.QueryHandler;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ExportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.mvc.annotation.DynamicExportHandler;
import com.more.fw.common.tools.ArrayKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.ListKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnDept;

/**
*
* @author 方俊雄
* 2023-06-07
*/
@DynamicExportHandler(pageCode = "pageECNChangeManage",areaCode = "tableECNInfo")
public class ECNChangeManageExportHandle extends AbstractExportHandlerAdapter {
	private static final Logger LOGGER = LoggerFactory.getLogger(ECNChangeManageQueryHandle.class);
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
        List<DynamicColValue> finalColumnValues = rowData.getFinalColumnValues();
        for (DynamicColValue dynamicColValue : finalColumnValues) {
            if ("receiveDept".equals(dynamicColValue.getFieldName())) {	
                // 最终数据必须是文本或者数字
                if (!StrKit.isBlankOrUndefined((String) dynamicColValue.getValue())) {
                	
                	// 获取ID列表
        			String[] receiveDeptStrs =  dynamicColValue.getValue().toString().split(",");
        			// 判断是否需要查询替换
        			if(ArrayKit.isNotEmpty(receiveDeptStrs) && receiveDeptStrs.length >= 1) {
        				
        				List<CoEcnDept> list = ServiceFacade.getDaoSupport().queryForBeanList(
        					    WrapperBuilder.create(CoEcnDept.class)
        					    .in(CoEcnDept::getId,ListKit.of(receiveDeptStrs)));
        				
        				List<String> res = list.stream().map(CoEcnDept::getName).collect(Collectors.toList());
        				String strRes = StrKit.join(",", res);
        				dynamicColValue.setValue(strRes);
        			}
                    
                }
            }
        }
        // 重新设置最终数据
        data.setFinalColumnValues(finalColumnValues);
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
