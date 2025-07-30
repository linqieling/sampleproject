package moredev.wmsinfo.wmsmanage.stockmanagement.freezingmanagement.web.handler;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractExportHandlerAdapter;
import com.more.fw.api.buss.wisform.handler.dynamic.QueryHandler;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ExportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiRejectException;
import com.more.fw.api.mvc.annotation.DynamicExportHandler;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.FileKit;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import net.bytebuddy.asm.Advice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
*
* @author 郭俊雄
* 2024-02-01
*/
@DynamicExportHandler(pageCode = "pageOtherReceiveDocList",areaCode = "blockOtherReceiveDocList")
public class OthersReceiveDocExportHandler extends AbstractExportHandlerAdapter {
    private Logger logger = LoggerFactory.getLogger(Advice.This.class);
    /**
     * 预处理
     *
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @throws Exception
     */
    @Override
    public void exportBefore(DataImportExportContext context, ExportTask task) throws Exception {
            // 生成一个临时的Excel文件
            File excelFile = null;
            try {
                // 临时目录
                String tempDirPath = FilePathKit.join(ServiceFacade.getAppToolService().getTemp(), "excelExport");
                String dataAuth = context.getUserPrincipal().getDataAuth();
                (new File(tempDirPath)).mkdirs();
                // 创建一个临时文件
                excelFile = new File(tempDirPath + "/" + IdKit.getSortedID() + ".xlsx");
                // 执行Excel写入逻辑
                try (ExcelWriter excelWriter = EasyExcel.write(excelFile).inMemory(false).build()) {
                    // 获取一个sheet
                    WriteSheet writeSheet = EasyExcel.writerSheet("入库单主表").build();
                    // 执行数据查询逻辑
                    ArrayList<List<Object>> newDataList = new ArrayList<List<Object>>();
                    String sql1 = "SELECT\n" +
                            "\tdataAuth.NAME AS DATAAUTH_NAME,\n" +
                            "\twmsReceiveDoc.DOC_NO AS DOCNO,\n" +
                            "\tT1.DISPATCH_NAME,\n" +
                            "\ta.value AS DOC_STATUS,\n" +
                            "\tb.value AS ISURGENT,\n" +
                            "\tc.value AS ISUPLOADERP,\n" +
                            "\tTO_CHAR( wmsReceiveDoc.PLAN_RECEIVE_DATE, 'YYYY-MM-DD' ) AS PLANRECEIVEDATE,\n" +
                            "\tTO_CHAR( wmsReceiveDoc.RECEIVE_DATE, 'YYYY-MM-DD' ) AS RECEIVEDATE,\n" +
                            "\tcreateUser.NAME AS CREATEUSER_NAME,\n" +
                            "\tTO_CHAR( wmsReceiveDoc.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss' ) AS CREATETIME,\n" +
                            "\twmsReceiveDoc.MEMO AS MEMO,\n" +
                            "\tCLOSEEMP.NAME AS CLOSEEMP_NAME,\n" +
                            "\tTO_CHAR( wmsReceiveDoc.CLOSE_TIME, 'YYYY-MM-DD HH24:mi:ss' ) AS CLOSETIME\n" +
                            "FROM\n" +
                            "\tT_WMS_RECEIVE_DOC wmsReceiveDoc\n" +
                            "LEFT JOIN SY_DEPT dataAuth ON\n" +
                            "\twmsReceiveDoc.DATA_AUTH = dataAuth.ID\n" +
                            "LEFT JOIN SY_USER createUser ON\n" +
                            "\twmsReceiveDoc.CREATE_USER = createUser.ID\n" +
                            "LEFT JOIN SY_USER CLOSEEMP ON\n" +
                            "\twmsReceiveDoc.CLOSE_EMP = CLOSEEMP.ID\n" +
                            "LEFT JOIN T_WMS_DOC_DISPATCH_TYPE T1 ON\n" +
                            "\twmsReceiveDoc.DISPATCH_SN = T1.DISPATCH_SN\n" +
                            "LEFT JOIN sy_dict_val a ON\n" +
                            "\ta.code = wmsReceiveDoc.DOC_STATUS\n" +
                            "\tAND a.dict_code = 'DOC_STATUS'\n" +
                            "LEFT JOIN sy_dict_val b ON\n" +
                            "\tb.code = wmsReceiveDoc.IS_URGENT\n" +
                            "\tAND b.dict_code = 'ISYESNO'\n" +
                            "LEFT JOIN sy_dict_val c ON\n" +
                            "\tc.code = wmsReceiveDoc.IS_UPLOAD_ERP\n" +
                            "\tAND c.dict_code = 'ISYESNO'\n" +
                            "WHERE\n" +
                            "\twmsReceiveDoc.DATA_AUTH = ?\n" +
                            "\tAND \n" +
                            "\twmsReceiveDoc.DOC_TYPE = 'DJ06'\n" +
                            "GROUP BY\n" +
                            "\tdataAuth.NAME,\n" +
                            "\twmsReceiveDoc.DOC_NO,\n" +
                            "\tT1.DISPATCH_NAME,\n" +
                            "\ta.value,\n" +
                            "\tb.value,\n" +
                            "\tc.value,\n" +
                            "\tTO_CHAR( wmsReceiveDoc.PLAN_RECEIVE_DATE, 'YYYY-MM-DD' ),\n" +
                            "\tTO_CHAR( wmsReceiveDoc.RECEIVE_DATE, 'YYYY-MM-DD' ),\n" +
                            "\tcreateUser.NAME,\n" +
                            "\tTO_CHAR( wmsReceiveDoc.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss' ),\n" +
                            "\twmsReceiveDoc.MEMO,\n" +
                            "\tCLOSEEMP.NAME,\n" +
                            "\tTO_CHAR( wmsReceiveDoc.CLOSE_TIME, 'YYYY-MM-DD HH24:mi:ss' )";
                    List<Map<String, Object>> wmsOutstockDoc = ServiceFacade.getDaoSupport().queryForMapList(sql1, dataAuth);
                    wmsOutstockDoc = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDoc);
                    newDataList.add(CollKit.newArrayList("组织机构","入库单号","收发类型","单据状态","是否加急","是否回传ERP","计划入库日期","计划出库日期","开单人","开单时间","备注","关结人","关结时间"));
                    for (Map<String, Object> map : wmsOutstockDoc) {
                        newDataList.add(CollKit.newArrayList(
                                map.get("DATAAUTH_NAME"),
                                map.get("DOCNO"),
                                map.get("DISPATCH_NAME"),
                                map.get("DOC_STATUS"),
                                map.get("ISURGENT"),
                                map.get("ISUPLOADERP"),
                                map.get("PLANRECEIVEDATE"),
                                map.get("RECEIVEDATE"),
                                map.get("CREATEUSER_NAME"),
                                map.get("CREATETIME"),
                                map.get("MEMO"),
                                map.get("CLOSEEMP_NAME"),
                                map.get("CLOSETIME")));
                    }

                    WriteSheet writeSheetDetail = EasyExcel.writerSheet("其他入库单明细表").build();
                    // 执行数据查询逻辑
                    ArrayList<List<Object>> newDataListDetail = new ArrayList<List<Object>>();
                    String sqlDetail = "SELECT\n" +
                            "\twmsReceiveItem.DOC_NO AS WMSRECEIVEITEM_DOCNO,\n" +
                            "\t('' || wmsReceiveItem.ITEM_SEQ) AS WMSRECEIVEITEM_ITEMSEQ,\n" +
                            "\tcoItem.ITEM_CODE AS ITEM_CODE,\n" +
                            "\ta.value AS DOC_STATUS,\n" +
                            "\twmsReceiveItem.CONNECT_DOC AS WMSRECEIVEITEM_CONNECTDOC,\n" +
                            "\twmsArea.AREA_NAME AS AREA_NAME,\n" +
                            "\tcoItem.ITEM_NAME AS ITEM_NAME,\n" +
                            "\tcoItem.ITEM_SPEC AS ITEM_SPEC,\n" +
                            "\t('' || wmsReceiveItem.PLAN_QTY) AS WMSRECEIVEITEM_PLANQTY,\n" +
                            "\t('' || wmsReceiveItem.RECEIVE_QTY) AS WMSRECEIVEITEM_RECEIVEQTY,\n" +
                            "\t('' || wmsReceiveItem.HANDOVER_QTY) AS WMSRECEIVEITEM_HANDOVERQTY,\n" +
                            "\twmsReceiveItem.UPLOAD_QTY AS WMSRECEIVEITEM_UPLOADQTY\n" +
                            "FROM\n" +
                            "\tT_WMS_RECEIVE_DOC wmsReceiveDoc\n" +
                            "LEFT JOIN T_WMS_RECEIVE_ITEM wmsReceiveItem ON\n" +
                            "\twmsReceiveDoc.ID = wmsReceiveItem.RECEIVE_DOC_ID\n" +
                            "LEFT JOIN T_CO_ITEM coItem ON\n" +
                            "\twmsReceiveItem.ITEM_CODE_ID = coItem.ID\n" +
                            "LEFT JOIN T_WMS_AREA wmsArea ON\n" +
                            "\twmsReceiveItem.WH_ID = wmsArea.ID\n" +
                            "LEFT JOIN sy_dict_val a ON\n" +
                            "\ta.code = wmsReceiveItem.STATUS\n" +
                            "\tAND a.dict_code = 'DOC_STATUS'\n" +
                            "WHERE\n" +
                            "\twmsReceiveDoc.DATA_AUTH =?\n" +
                            "\tAND\n" +
                            "    wmsReceiveItem.id IS NOT NULL\n" +
                            "\tAND wmsReceiveDoc.DOC_TYPE = 'DJ06'\n" +
                            "GROUP BY\n" +
                            "\twmsReceiveItem.DOC_NO,\n" +
                            "\t('' || wmsReceiveItem.ITEM_SEQ),\n" +
                            "\tcoItem.ITEM_CODE,\n" +
                            "\ta.value,\n" +
                            "\tcoItem.ITEM_SPEC,\n" +
                            "\twmsReceiveItem.CONNECT_DOC,\n" +
                            "\twmsArea.AREA_NAME,\n" +
                            "\tcoItem.ITEM_NAME,\n" +
                            "\tcoItem.ITEM_SPEC,\n" +
                            "\t( '' || wmsReceiveItem.PLAN_QTY ),\n" +
                            "\t( '' || wmsReceiveItem.RECEIVE_QTY ),\n" +
                            "\t( '' || wmsReceiveItem.HANDOVER_QTY ),\n" +
                            "\twmsReceiveItem.UPLOAD_QTY";
                    List<Map<String, Object>> wmsOutstockDocDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlDetail, dataAuth);
                    wmsOutstockDocDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocDetail);
                    newDataListDetail.add(CollKit.newArrayList("入库单号","项次","物料料号","状态","关联单号","仓库","物料名称","物料规格","计划数量","收料数量","入库数量","回传数量"));
                    for (Map<String, Object> map : wmsOutstockDocDetail) {
                        newDataListDetail.add(CollKit.newArrayList(
                                map.get("WMSRECEIVEITEM_DOCNO"),
                                map.get("WMSRECEIVEITEM_ITEMSEQ"),
                                map.get("ITEM_CODE"),
                                map.get("DOC_STATUS"),
                                map.get("WMSRECEIVEITEM_CONNECTDOC"),
                                map.get("AREA_NAME"),
                                map.get("ITEM_NAME"),
                                map.get("ITEM_SPEC"),
                                map.get("WMSRECEIVEITEM_PLANQTY"),
                                map.get("WMSRECEIVEITEM_RECEIVEQTY"),
                                map.get("WMSRECEIVEITEM_HANDOVERQTY"),
                                map.get("WMSRECEIVEITEM_UPLOADQTY")));
                    }

                    WriteSheet writeSheetSnDetail = EasyExcel.writerSheet("其他入库单SN明细表").build();
                    // 执行数据查询逻辑
                    ArrayList<List<Object>> newDataListSnDetail = new ArrayList<List<Object>>();
                    String sqlSnDetail = "SELECT\n" +
                            "\twmsReceiveDoc.DOC_NO AS DOC_NO,\n" +
                            "\t('' || wmsReceiveItem.ITEM_SEQ) AS WMSRECEIVEITEM_ITEMSEQ,\n" +
                            "\tcoItem.ITEM_CODE AS ITEM_CODE,\n" +
                            "\twmsReceiveDetail.ITEM_SN AS ITEM_SN,\n" +
                            "\twmsReceiveDetail.ITEM_LOT AS ITEM_LOT,\n" +
                            "\t('' || wmsReceiveDetail.ITEM_QTY ) AS ITEM_QTY,\n" +
                            "\twmsArea.AREA_NAME AS AREA_NAME,\n" +
                            "\tcoItem.ITEM_NAME AS ITEM_NAME,\n" +
                            "\tcoItem.ITEM_SPEC AS ITEM_SPEC,\n" +
                            "\tTO_CHAR( wmsReceiveDetail.CREATE_TIME, 'YYYY-MM-DD' ) AS CREATE_TIME,\n" +
                            "\tcreateUser.NAME AS CREATE_USER,\n" +
                            "\tTO_CHAR( wmsReceiveDetail.HANDOVER_TIME, 'YYYY-MM-DD' ) AS HANDOVER_TIME,\n" +
                            "\thandOverUser.NAME AS HANDOVER_EMP,\n" +
                            "\ta.value AS ERP_STATUS,\n" +
                            "\twmsReceiveDetail.ERP_MSG AS ERP_MSG,\n" +
                            "\twmsReceiveDetail.PACK_FIRST AS PACK_FIRST,\n" +
                            "\twmsReceiveDetail.PACK_SECOND AS PACK_SECOND,\n" +
                            "\twmsReceiveDetail.PACK_THIRD AS PACK_THIRD,\n" +
                            "\twmsReceiveDetail.PACK_FORTH AS PACK_FORTH\n" +
                            "FROM\n" +
                            "\tT_WMS_RECEIVE_DOC wmsReceiveDoc\n" +
                            "LEFT JOIN T_WMS_RECEIVE_ITEM wmsReceiveItem ON\n" +
                            "\twmsReceiveDoc.ID = wmsReceiveItem.RECEIVE_DOC_ID\n" +
                            "LEFT JOIN T_WMS_RECEIVE_DETAIL wmsReceiveDetail ON\n" +
                            "\twmsReceiveItem.ID = wmsReceiveDetail.ITEM_ID\n" +
                            "LEFT JOIN SY_DEPT dataAuth ON\n" +
                            "\twmsReceiveDetail.DATA_AUTH = dataAuth.ID\n" +
                            "LEFT JOIN T_CO_ITEM coItem ON\n" +
                            "\twmsReceiveDetail.ITEM_CODE_ID = coItem.ID\n" +
                            "LEFT JOIN T_WMS_AREA wmsArea ON\n" +
                            "\twmsReceiveDetail.WH_ID = wmsArea.ID\n" +
                            "LEFT JOIN SY_USER createUser ON\n" +
                            "\twmsReceiveDetail.CREATE_USER = createUser.ID\n" +
                            "LEFT JOIN SY_USER handOverUser ON\n" +
                            "\twmsReceiveDetail.HANDOVER_EMP = handOverUser.ID\n" +
                            "LEFT JOIN sy_dict_val a ON\n" +
                            "\ta.code = wmsReceiveDetail.ERP_STATUS\n" +
                            "\tAND a.dict_code = 'ERP_STATUS'\n" +
                            "WHERE\n" +
                            "\twmsReceiveDetail.ITEM_ID IS NOT NULL\n" +
                            "\tAND wmsReceiveDoc.DATA_AUTH = ?\n" +
                            "\tAND wmsReceiveDoc.DOC_TYPE = 'DJ06'\n" +
                            "GROUP BY\n" +
                            "\twmsReceiveDoc.DOC_NO,\n" +
                            "\t('' || wmsReceiveItem.ITEM_SEQ),\n" +
                            "\tcoItem.ITEM_CODE,\n" +
                            "\twmsReceiveDetail.ITEM_SN,\n" +
                            "\twmsReceiveDetail.ITEM_LOT,\n" +
                            "\t( '' || wmsReceiveDetail.ITEM_QTY ),\n" +
                            "\twmsArea.AREA_NAME,\n" +
                            "\tcoItem.ITEM_NAME,\n" +
                            "\tcoItem.ITEM_SPEC,\n" +
                            "\tTO_CHAR( wmsReceiveDetail.CREATE_TIME, 'YYYY-MM-DD' ),\n" +
                            "\tcreateUser.NAME,\n" +
                            "\tTO_CHAR( wmsReceiveDetail.HANDOVER_TIME, 'YYYY-MM-DD' ),\n" +
                            "\thandOverUser.NAME,\n" +
                            "\ta.value,\n" +
                            "\twmsReceiveDetail.ERP_MSG,\n" +
                            "\twmsReceiveDetail.PACK_FIRST,\n" +
                            "\twmsReceiveDetail.PACK_SECOND,\n" +
                            "\twmsReceiveDetail.PACK_THIRD,\n" +
                            "\twmsReceiveDetail.PACK_FORTH";
                    List<Map<String, Object>> wmsOutstockDocSnDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlSnDetail, dataAuth);
                    wmsOutstockDocSnDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocSnDetail);
                    newDataListSnDetail.add(CollKit.newArrayList("入库单号","项次","物料料号","物料SN","物料批次","物料数量","仓库","物料名称","物料规格","入库时间","入库人","交接时间","交接人","回传ERP状态","ERP消息","一级容器","二级容器","三级容器","四级容器"));
                    for (Map<String, Object> map : wmsOutstockDocSnDetail) {
                        newDataListSnDetail.add(CollKit.newArrayList(
                                map.get("DOC_NO"),
                                map.get("WMSRECEIVEITEM_ITEMSEQ"),
                                map.get("ITEM_CODE"),
                                map.get("ITEM_SN"),
                                map.get("ITEM_LOT"),
                                map.get("ITEM_QTY"),
                                map.get("AREA_NAME"),
                                map.get("ITEM_NAME"),
                                map.get("ITEM_SPEC"),
                                map.get("CREATE_TIME"),
                                map.get("CREATE_USER"),
                                map.get("HANDOVER_TIME"),
                                map.get("HANDOVER_EMP"),
                                map.get("ERP_STATUS"),
                                map.get("ERP_MSG"),
                                map.get("PACK_FIRST"),
                                map.get("PACK_SECOND"),
                                map.get("PACK_THIRD"),
                                map.get("PACK_FORTH")));
                    }
                    // 把内容写入sheet
                    excelWriter.write(newDataList, writeSheet);
                    excelWriter.write(newDataListDetail, writeSheetDetail);
                    excelWriter.write(newDataListSnDetail, writeSheetSnDetail);

                    excelWriter.close();
                    // 完成导出任务并上传Excel文件到文件系统，导出的Excel文件需要上传到文件系统才能被下载
                    // 这一步很关键，不能遗漏，否则导出任务将一直是失败的状态
                    super.completeTask(context, task, excelFile);
                }
            } catch (Exception e) {
                // 做异常处理
                logger.info("数据导出失败", e);
                throw e;
            } finally {
                // 清理文件
                if (excelFile != null) {
                    FileKit.del(excelFile);
                }
            }
            // 抛这个异常，表示导出流程结束，不用做后续的操作
            // 这一步很关键，不能遗漏，否则系统内置的导出流程会继续执行
            throw new ExtApiRejectException();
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
