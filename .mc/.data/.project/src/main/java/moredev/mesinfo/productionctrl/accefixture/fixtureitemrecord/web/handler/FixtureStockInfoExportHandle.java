package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.handler;

import java.math.BigDecimal;
import java.util.List;

import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractExportHandlerAdapter;
import com.more.fw.api.buss.wisform.handler.dynamic.QueryHandler;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ExportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.mvc.annotation.DynamicExportHandler;
import com.more.fw.common.tools.StrKit;


/**
*
* @author 王毅
* 2024-03-13
*/
@DynamicExportHandler(pageCode = "pageFixtureStockInfoIndex",areaCode = "tableFixtureStockInfoIndex")
public class FixtureStockInfoExportHandle extends AbstractExportHandlerAdapter {
   
     int useCountIndex=0;
     int maintainCountIndex=0;
     int remindCountIndex=0;
     int maintainStatus2Index=0;
     int countIndex=0;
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


    	BigDecimal useCountInt = BigDecimal.ZERO;
    	BigDecimal maintainCountInt = BigDecimal.ZERO;
    	BigDecimal remindCountInt = BigDecimal.ZERO;
        List<DynamicColValue> finalColumnValues = rowData.getFinalColumnValues();
        if (countIndex==0){
        for (int i = 0; i < finalColumnValues.size(); i++) {
            DynamicColValue  dynamicColValue=finalColumnValues.get(i);
        	//获取导出的字段名
            String fieldName = dynamicColValue.getFieldName();

            switch (fieldName) {
                case "useCount":
                    useCountIndex=i;
                    countIndex++;
                    if (isNotBlank(dynamicColValue.getValue())) {
                        useCountInt = toBigDecimal(dynamicColValue.getValue());

                    }
                    break;
                case "maintainCount":
                    maintainCountIndex=i;
                    countIndex++;
                    if (isNotBlank(dynamicColValue.getValue())) {
                        maintainCountInt = toBigDecimal(dynamicColValue.getValue());

                    }
                    break;
                case "remindCount":
                    remindCountIndex=i;
                    countIndex++;
                    if (isNotBlank(dynamicColValue.getValue())) {
                        remindCountInt = toBigDecimal(dynamicColValue.getValue());

                    }
                    break;
                case "maintainStatus2":
                    maintainStatus2Index=i;

                    break;
            }
               
            
        }
        }
        else{
            DynamicColValue  dynamicColUseCountValue =finalColumnValues.get(useCountIndex);
            DynamicColValue  dynamicColMaintainCountValue =finalColumnValues.get(maintainCountIndex);
            DynamicColValue  dynamicColRemindCountValue =finalColumnValues.get(remindCountIndex);
            if (isNotBlank(dynamicColUseCountValue.getValue())) {
                maintainCountInt = toBigDecimal(dynamicColUseCountValue.getValue());

            }
            if (isNotBlank(dynamicColMaintainCountValue.getValue())) {
                maintainCountInt = toBigDecimal(dynamicColMaintainCountValue.getValue());

            }
            if (isNotBlank(dynamicColRemindCountValue.getValue())) {
                maintainCountInt = toBigDecimal(dynamicColRemindCountValue.getValue());

            }


        }

        DynamicColValue  dynamicColValue =finalColumnValues.get(maintainStatus2Index);
        BigDecimal sub = maintainCountInt.subtract(remindCountInt);
        String value = useCountInt.compareTo(sub) >= 0 ? "到期" : "正常";
        dynamicColValue.setValue(value);
        if (useCountInt.compareTo(maintainCountInt) >= 0) {
            dynamicColValue.setValue("过期");
        }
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
    private boolean isNotBlank(Object value) {
        return StrKit.isNotBlank(StrKit.toString(value));
    }

    private BigDecimal toBigDecimal(Object value) {
        
        return new BigDecimal(StrKit.toString(value));
    }
}
