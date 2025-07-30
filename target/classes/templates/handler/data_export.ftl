package ${dbType};

import com.alibaba.excel.ExcelWriter;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractExportHandlerAdapter;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.handler.dynamic.QueryHandler;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ExportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.SubscribeObjectVO;
import com.more.fw.api.mvc.annotation.DynamicExportHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;

<#if classCodeTypeAlias?? && classCodeTypeAlias != "base">
import org.springframework.context.annotation.Conditional;
</#if>
<#if classCodeTypeAlias?? && classCodeTypeAlias == "oracle">
import com.more.fw.api.condition.OracleCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "pg">
import com.more.fw.api.condition.PostgreSQLCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "sqlserver">
import com.more.fw.api.condition.SQLServerCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "mysql">
import com.more.fw.api.condition.MySQLCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "dm">
import com.more.fw.api.condition.DmCondition;
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "kingbase">
import com.more.fw.api.condition.KingbaseCondition;
</#if>


/**
* //描述类的作用
* @author ${author}
* ${date}
*/
<#if classCodeTypeAlias?? && classCodeTypeAlias == "oracle">
@Conditional(OracleCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "pg">
@Conditional(PostgreSQLCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "sqlserver">
@Conditional(SQLServerCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "mysql">
@Conditional(MySQLCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "dm">
@Conditional(DmCondition.class)
<#elseif classCodeTypeAlias?? && classCodeTypeAlias == "kingbase">
@Conditional(KingbaseCondition.class)
</#if>
@DynamicExportHandler(pageCode = "${pageCode}",areaCode = "${areaCode}")
public class  extends AbstractExportHandlerAdapter {
    private static final Logger logger = LoggerFactory.getLogger(.class);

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
     * 订阅表，为自定义导出做的准备
     * <br/>在导出时，会自动根据配置的订阅表，记录这些表的id到内存中，并在回调方法exportSubTableObjects时传入
     * <br/>由于订阅表的id是放在内存中，所以请谨慎评估本功能的内存占用
     *
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @return 表标识数组，默认为空。需要时就重写该方法
     * @since 5.3.1
     */
    @Override
    public String[] subscribeObjectsForCustomExport(DataImportExportContext context, ExportTask task) {
        return super.subscribeObjectsForCustomExport(context, task);
    }

    /**
     * 每一行数据调一次<br/>可以做些数据类型和格式转换
     *
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @param rowData 行数据
     * @return 行数据
     * @throws Exception
     */
    @Override
    public ExcelRowData writeRowBefore(DataImportExportContext context, ExportTask task, ExcelRowData rowData) throws Exception {
        return super.writeRowBefore(context, task, rowData);
    }

    /**
     * 自定义导出更多的表数据
     * excelWriter创建sheet的方法如下：<br/>
     * 1、创建一个名称为sheetName1的sheet：<br/><span>WriteSheet writeSheet = EasyExcel.writerSheet(sheetName1).build()<span/><br/>
     * 2、使用Excel模板中的第3个sheet：<br/><span>WriteSheet writeSheet = EasyExcel.writerSheet(3).build()<span/><br/>
     * <br/>查询数据务必使用分页查询，以免内存占用过多
     *
     * @param context          导入导出请求上下文
     * @param task             导出任务
     * @param excelWriter      excel工具类的写入实例
     * @param subscribeObjects 订阅的表数据(目前只有表id的数据记录集)
     * @throws Exception
     * @since 5.3.1
     */
    @Override
    public void customExportMoreObjects(DataImportExportContext context, ExportTask task, ExcelWriter excelWriter, List<SubscribeObjectVO> subscribeObjects) throws Exception {
        super.customExportMoreObjects(context, task, excelWriter, subscribeObjects);
    }

    /**
     * 完成导出任务,用于自定义导出Excel的场景
     *
     * @param context   导入导出请求上下文
     * @param task      导出任务
     * @param excelFile excel文件
     * @throws Exception
     */
    @Override
    public void completeTask(DataImportExportContext context, ExportTask task, File excelFile) throws Exception {
        super.completeTask(context, task, excelFile);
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
     * 数据导出时分页查询db的分页大小<br/>默认1000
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
     * @return
     * @see QueryHandler
     * @see AbstractQueryHandlerAdapter
     * @since 4.2.4.1
     */
    @Override
    public QueryHandler getQueryHandler() {
        return super.getQueryHandler();
    }
}
