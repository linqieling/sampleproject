package moredev.wmsinfo.wmsmanage.stockmanagement.freezingmanagement.web.handler;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractExportHandlerAdapter;
import com.more.fw.api.buss.wisform.core.query.SqlFilter;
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
import com.more.fw.sdk.sql.SqlFilterBuilder;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 陈国琛
 * 2023-04-28
 */
@DynamicExportHandler(pageCode = "pageOutMaterielInfo", areaCode = "blockOutMaterielInfo")
public class OutMaterielInfoExportHandler extends AbstractExportHandlerAdapter {

    private static final Logger logger = LoggerFactory.getLogger(This.class);

    // 判断导出范围: 0 查询数据, 1 选中数据

    /**
     * 预处理
     *
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @throws Exception
     */
    @Override
    public void exportBefore(DataImportExportContext context, ExportTask task) throws Exception {
        // 2024年4月11日 ztf bug:37175 增加读取前端id集合
        List<String> idList = new ArrayList<>();
        Map<String, Object> exportFilter = task.getExportFilter();
        ArrayList<Map<String, Object>> andMap = (ArrayList<Map<String, Object>>) exportFilter.get("and");
        for (Map<String, Object> stringObjectMap : andMap) {
            if (stringObjectMap.containsKey("id")) {
                ArrayList<String> strings = (ArrayList<String>) ((LinkedHashMap<String, Object>) stringObjectMap.get("id")).get("in");
                idList.addAll(strings);
            }
        }
        // 2024年4月19日 ztf bug:37176 获取过滤条件
        SqlFilter fromJsonFilter = SqlFilterBuilder.createFromJsonFilter(task.getExportFilter());
        logger.error("fromJsonFilter=={}", fromJsonFilter);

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
                WriteSheet writeSheet = EasyExcel.writerSheet("生产领料单主表").build();
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataList = new ArrayList<List<Object>>();
                String sql1 = "SELECT\n" +
                        "	dataAuth.NAME AS DATAAUTH_NAME,\n" +
                        "	wmsOutstockDoc.DOC_NO AS DOCNO,\n" +
                        "	T1.DISPATCH_NAME,\n" +
                        "	T2.TYPE_NAME,\n" +
                        "	a.value AS DOC_STATUS,\n" +
                        "	b.value AS ISURGENT,\n" +
                        "	c.value AS ISUPLOADERP,\n" +
                        "	TO_CHAR( wmsOutstockDoc.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD' ) AS PLANOUTSTOCKDATE,\n" +
                        "	TO_CHAR( wmsOutstockDoc.OUTSTOCK_DATE, 'YYYY-MM-DD' ) AS OUTSTOCKDATE,\n" +
                        "	OUTDATAAUTH.NAME AS OUTDATAAUTH_NAME,\n" +
                        "	wmsOutstockDoc.RECEIVE_DOC AS RECEIVEDOC,\n" +
                        "	createUser.NAME AS CREATEUSER_NAME,\n" +
                        "	TO_CHAR( wmsOutstockDoc.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss' ) AS CREATETIME,\n" +
                        "	wmsOutstockDoc.MEMO AS MEMO,\n" +
                        "	CLOSEEMP.NAME AS CLOSEEMP_NAME,\n" +
                        "	TO_CHAR( wmsOutstockDoc.CLOSE_TIME, 'YYYY-MM-DD HH24:mi:ss' ) AS CLOSETIME\n" +
                        "FROM\n" +
                        "	T_WMS_OUTSTOCK_DOC wmsOutstockDoc\n" +
                        "	LEFT JOIN SY_DEPT dataAuth ON wmsOutstockDoc.DATA_AUTH = dataAuth.ID\n" +
                        "	LEFT JOIN SY_DEPT OUTDATAAUTH ON wmsOutstockDoc.DATA_AUTH_OUT = OUTDATAAUTH.ID\n" +
                        "	LEFT JOIN SY_USER createUser ON wmsOutstockDoc.CREATE_USER = createUser.ID\n" +
                        "	LEFT JOIN SY_USER CLOSEEMP ON wmsOutstockDoc.CLOSE_EMP = CLOSEEMP.ID\n" +
                        "	LEFT JOIN T_WMS_DOC_DISPATCH_TYPE T1 ON wmsOutstockDoc.DISPATCH_SN = T1.DISPATCH_SN\n" +
                        "	LEFT JOIN T_WMS_DOC_TYPE T2 ON wmsOutstockDoc.DOC_TYPE  = T2.TYPE_SN  AND wmsOutstockDoc.DATA_AUTH  = T2.DATA_AUTH\n" +
                        "	LEFT JOIN sy_dict_val a ON a.code = wmsOutstockDoc.DOC_STATUS \n" +
                        "	AND a.dict_code = 'DOC_STATUS'\n" +
                        "	LEFT JOIN sy_dict_val b ON b.code = wmsOutstockDoc.IS_URGENT \n" +
                        "	AND b.dict_code = 'ISYESNO'\n" +
                        "	LEFT JOIN sy_dict_val c ON c.code = wmsOutstockDoc.IS_UPLOAD_ERP \n" +
                        "	AND c.dict_code = 'ISYESNO'\n" +
                        "	WHERE wmsOutstockDoc.DATA_AUTH = :data_auth \n" +
                        "	and wmsOutstockDoc.DOC_TYPE = 'DJ11' ";
                List<Map<String, Object>> wmsOutstockDoc;
                HashMap<String, Object> paramMap = new HashMap<>();
                paramMap.put("data_auth", dataAuth);
                if (CollKit.isNotEmpty(idList)) {
                    sql1 += " AND wmsOutstockDoc.id IN (:idList) ";
                    paramMap.put("idList", idList);
                }
                sql1 += "	group by dataAuth.NAME,wmsOutstockDoc.DOC_NO,T1.DISPATCH_NAME,T2.TYPE_NAME,a.value,b.value,c.value,\n" +
                        "	TO_CHAR( wmsOutstockDoc.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD' ),\n" +
                        "	TO_CHAR( wmsOutstockDoc.OUTSTOCK_DATE, 'YYYY-MM-DD' ),\n" +
                        "	OUTDATAAUTH.NAME,\n" +
                        "	wmsOutstockDoc.RECEIVE_DOC,\n" +
                        "	createUser.NAME,\n" +
                        "	TO_CHAR( wmsOutstockDoc.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss' ),\n" +
                        "	wmsOutstockDoc.MEMO,\n" +
                        "	CLOSEEMP.NAME,\n" +
                        "	TO_CHAR( wmsOutstockDoc.CLOSE_TIME, 'YYYY-MM-DD HH24:mi:ss' ) ";
                wmsOutstockDoc = ServiceFacade.getDaoSupport().queryForMapList(sql1, paramMap);
                wmsOutstockDoc = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDoc);
                newDataList.add(CollKit.newArrayList("组织机构", "出库单号", "收发类型", "单据类型", "单据状态", "是否加急", "是否上传ERP", "计划出库日期", "实际出库时间", "跨组织机构", "跨组织入库单", "开单人", "开单时间", "备注", "关结人", "关结时间"));
                for (Map<String, Object> map : wmsOutstockDoc) {
                    newDataList.add(CollKit.newArrayList((String) map.get("DATAAUTH_NAME"),
                            (String) map.get("DOCNO"),
                            (String) map.get("DISPATCH_NAME"),
                            (String) map.get("TYPE_NAME"),
                            (String) map.get("DOC_STATUS"),
                            (String) map.get("ISURGENT"),
                            (String) map.get("ISUPLOADERP"),
                            (String) map.get("PLANOUTSTOCKDATE"),
                            (String) map.get("OUTSTOCKDATE"),
                            (String) map.get("OUTDATAAUTH_NAME"),
                            (String) map.get("RECEIVEDOC"),
                            (String) map.get("CREATEUSER_NAME"),
                            (String) map.get("CREATETIME"),
                            (String) map.get("MEMO"),
                            (String) map.get("CLOSEEMP_NAME"),
                            (String) map.get("CLOSETIME")));
                }

                WriteSheet writeSheetDetail = EasyExcel.writerSheet("生产领料单明细表").build();
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataListDetail = new ArrayList<List<Object>>();
                String sqlDetail = "SELECT  \n" +
                        " dataAuth.NAME AS WMSOUTSTOCKITEM_DATAAUTH_NAME,  \n" +
                        " wmsOutstockItem.DOC_NO AS WMSOUTSTOCKITEM_DOCNO,  \n" +
                        " ('' || wmsOutstockItem.ITEM_SEQ) AS WMSOUTSTOCKITEM_ITEMSEQ,  \n" +
                        " coItem.ITEM_CODE AS ITEM_CODE,  \n" +
                        " coItem.ITEM_NAME AS ITEM_NAME,  \n" +
                        " coItem.ITEM_SPEC AS ITEM_SPEC,  \n" +
                        " a.value AS DOC_STATUS,  \n" +
                        " wmsOutstockItem.CONNECT_DOC AS WMSOUTSTOCKITEM_CONNECTDOC,  \n" +
                        " wmsArea.AREA_NAME AS AREA_NAME,  \n" +
                        " ('' || wmsOutstockItem.PLAN_QTY) AS WMSOUTSTOCKITEM_PLANQTY,  \n" +
                        " ('' || wmsOutstockItem.OUT_QTY) AS WMSOUTSTOCKITEM_OUTQTY,  \n" +
                        " ('' || wmsOutstockItem.HANDOVER_QTY) AS WMSOUTSTOCKITEM_HANDOVERQTY,  \n" +
                        " b.value AS WMSOUTSTOCKITEM_CONTROLTYPE,  \n" +
                        " wmsOutstockItem.CONTROL_VALUE AS WMSOUTSTOCKITEM_CONTROLVALUE,  \n" +
                        " wmsOutstockItem.MEMO AS WMSOUTSTOCKITEM_MEMO  \n" +
                        " FROM  \n" +
                        " T_WMS_OUTSTOCK_DOC wmsOutstockDoc  \n" +
                        " LEFT JOIN T_WMS_OUTSTOCK_ITEM wmsOutstockItem ON wmsOutstockDoc.ID = wmsOutstockItem.OUTSTOCK_DOC_ID  \n" +
                        " LEFT JOIN SY_DEPT  dataAuth ON wmsOutstockItem.DATA_AUTH =  dataAuth.ID  \n" +
                        " LEFT JOIN T_CO_ITEM coItem ON wmsOutstockItem.ITEM_CODE_ID = coItem.ID  \n" +
                        " LEFT JOIN T_WMS_AREA wmsArea ON wmsOutstockItem.WH_ID = wmsArea.ID  \n" +
                        " LEFT JOIN sy_dict_val a ON a.code = wmsOutstockItem.STATUS   \n" +
                        " AND a.dict_code = 'DOC_STATUS'  \n" +
                        " LEFT JOIN sy_dict_val b ON b.code = wmsOutstockItem.CONTROL_TYPE  \n" +
                        " AND b.dict_code = 'ATTR_CONTROL_TYPE'  \n" +
                        " WHERE wmsOutstockDoc.DATA_AUTH = :data_auth  \n" +
                        " and wmsOutstockItem.id is not null\n" +
                        " and wmsOutstockDoc.DOC_TYPE = 'DJ11'";

                List<Map<String, Object>> wmsOutstockDocDetail;
                HashMap<String, Object> paramDetailMap = new HashMap<>();
                paramDetailMap.put("data_auth", dataAuth);
                if (CollKit.isNotEmpty(idList)) {
                    sqlDetail += " AND wmsOutstockDoc.id IN (:idList) ";
                    paramDetailMap.put("idList", idList);
                }
                sqlDetail += " group by dataAuth.NAME,\n" +
                        "	wmsOutstockItem.DOC_NO,\n" +
                        "	( '' || wmsOutstockItem.ITEM_SEQ ),\n" +
                        "	coItem.ITEM_CODE,\n" +
                        "	coItem.ITEM_NAME,\n" +
                        "	coItem.ITEM_SPEC,\n" +
                        "	a.value,\n" +
                        "	wmsOutstockItem.CONNECT_DOC,\n" +
                        "	wmsArea.AREA_NAME,\n" +
                        "	( '' || wmsOutstockItem.PLAN_QTY ),\n" +
                        "	( '' || wmsOutstockItem.OUT_QTY ),\n" +
                        "	( '' || wmsOutstockItem.HANDOVER_QTY ),\n" +
                        "	b.value,\n" +
                        "	wmsOutstockItem.CONTROL_VALUE,\n" +
                        "	wmsOutstockItem.MEMO";
                wmsOutstockDocDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlDetail, paramDetailMap);
                wmsOutstockDocDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocDetail);
                newDataListDetail.add(CollKit.newArrayList("组织机构", "出库单号", "关联单号", "项次", "物料料号", "物料名称", "物料规格", "状态", "仓库", "计划数量", "出库数量", "交接数量", "属性管控类型", "属性管控值", "备注"));
                for (Map<String, Object> map : wmsOutstockDocDetail) {
                    newDataListDetail.add(CollKit.newArrayList((String) map.get("WMSOUTSTOCKITEM_DATAAUTH_NAME"),
                            (String) map.get("WMSOUTSTOCKITEM_DOCNO"),
                            (String) map.get("WMSOUTSTOCKITEM_CONNECTDOC"),
                            (String) map.get("WMSOUTSTOCKITEM_ITEMSEQ"),
                            (String) map.get("ITEM_CODE"),
                            (String) map.get("ITEM_NAME"),
                            (String) map.get("ITEM_SPEC"),
                            (String) map.get("DOC_STATUS"),
                            (String) map.get("AREA_NAME"),
                            (String) map.get("WMSOUTSTOCKITEM_PLANQTY"),
                            (String) map.get("WMSOUTSTOCKITEM_OUTQTY"),
                            (String) map.get("WMSOUTSTOCKITEM_HANDOVERQTY"),
                            (String) map.get("WMSOUTSTOCKITEM_CONTROLTYPE"),
                            (String) map.get("WMSOUTSTOCKITEM_CONTROLVALUE"),
                            (String) map.get("WMSOUTSTOCKITEM_MEMO")));
                }

                WriteSheet writeSheetSnDetail = EasyExcel.writerSheet("生产领料单SN明细表").build();
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataListSnDetail = new ArrayList<List<Object>>();
                String sqlSnDetail = "SELECT\n" +
                        "coItem.ITEM_CODE as ITEM_CODE,\n" +
                        "wmsOutstockDetail.ITEM_SN as ITEM_SN,\n" +
                        "wmsOutstockDetail.ITEM_LOT as ITEM_LOT,\n" +
                        "('' || wmsOutstockDetail.ITEM_QTY ) as ITEM_QTY,\n" +
                        "wmsArea.AREA_NAME as AREA_NAME,\n" +
                        "coItem.ITEM_NAME as ITEM_NAME,\n" +
                        "coItem.ITEM_SPEC as ITEM_SPEC,\n" +
                        "TO_CHAR( wmsOutstockDetail.CREATE_TIME, 'YYYY-MM-DD' ) as CREATE_TIME,\n" +
                        "createUser.NAME as CREATE_USER,\n" +
                        "TO_CHAR( wmsOutstockDetail.HANDOVER_TIME, 'YYYY-MM-DD' )  as HANDOVER_TIME,\n" +
                        "handOverUser.NAME as HANDOVER_EMP,\n" +
                        "a.value as ERP_STATUS,\n" +
                        "wmsOutstockDetail.ERP_MSG  as ERP_MSG,\n" +
                        "TO_CHAR( wmsOutstockDetail.ERP_TIME, 'YYYY-MM-DD' )  as ERP_TIME,\n" +
                        "wmsOutstockDetail.PACK_FIRST  as PACK_FIRST,\n" +
                        "wmsOutstockDetail.PACK_SECOND as  PACK_SECOND,\n" +
                        "wmsOutstockDetail.PACK_THIRD as  PACK_THIRD,\n" +
                        "wmsOutstockDetail.PACK_FORTH  as  PACK_FORTH\n" +
                        "FROM\n" +
                        "	T_WMS_OUTSTOCK_DOC wmsOutstockDoc\n" +
                        "	LEFT JOIN T_WMS_OUTSTOCK_ITEM wmsOutstockItem ON wmsOutstockDoc.ID = wmsOutstockItem.OUTSTOCK_DOC_ID\n" +
                        "	LEFT JOIN T_WMS_OUTSTOCK_DETAIL wmsOutstockDetail ON wmsOutstockItem.ID = wmsOutstockDetail.ITEM_ID\n" +
                        "	LEFT JOIN SY_DEPT dataAuth ON wmsOutstockDetail.DATA_AUTH = dataAuth.ID\n" +
                        "	LEFT JOIN T_CO_ITEM coItem ON wmsOutstockDetail.ITEM_CODE_ID = coItem.ID\n" +
                        "	LEFT JOIN T_WMS_AREA wmsArea ON wmsOutstockDetail.WH_ID = wmsArea.ID\n" +
                        "	LEFT JOIN SY_USER createUser ON wmsOutstockDetail.CREATE_USER = createUser.ID\n" +
                        "	LEFT JOIN SY_USER handOverUser ON wmsOutstockDetail.HANDOVER_EMP = handOverUser.ID\n" +
                        "	LEFT JOIN sy_dict_val a ON a.code = wmsOutstockDetail.ERP_STATUS \n" +
                        "	AND a.dict_code = 'ERP_STATUS'\n" +
                        "	WHERE wmsOutstockDetail.ITEM_ID IS NOT NULL\n" +
                        "	and wmsOutstockDoc.DATA_AUTH = :data_auth \n" +
                        "	and wmsOutstockDoc.DOC_TYPE = 'DJ11' ";
                List<Map<String, Object>> wmsOutstockDocSnDetail;
                HashMap<String, Object> paramSnDetailMap = new HashMap<>();
                paramSnDetailMap.put("data_auth", dataAuth);
                if (CollKit.isNotEmpty(idList)) {
                    sqlSnDetail += " AND wmsOutstockDoc.id IN (:idList) ";
                    paramSnDetailMap.put("idList", idList);
                }
                sqlSnDetail += "   group by 	coItem.ITEM_CODE,\n" +
                        "	wmsOutstockDetail.ITEM_SN,\n" +
                        "	wmsOutstockDetail.ITEM_LOT,\n" +
                        "	( '' || wmsOutstockDetail.ITEM_QTY ),\n" +
                        "	wmsArea.AREA_NAME,\n" +
                        "	coItem.ITEM_NAME,\n" +
                        "	coItem.ITEM_SPEC,\n" +
                        "	TO_CHAR( wmsOutstockDetail.CREATE_TIME, 'YYYY-MM-DD' ),\n" +
                        "	createUser.NAME,\n" +
                        "	TO_CHAR( wmsOutstockDetail.HANDOVER_TIME, 'YYYY-MM-DD' ),\n" +
                        "	handOverUser.NAME,\n" +
                        "	a.value,\n" +
                        "	wmsOutstockDetail.ERP_MSG,\n" +
                        "	TO_CHAR( wmsOutstockDetail.ERP_TIME, 'YYYY-MM-DD' ),\n" +
                        "	wmsOutstockDetail.PACK_FIRST,\n" +
                        "	wmsOutstockDetail.PACK_SECOND,\n" +
                        "	wmsOutstockDetail.PACK_THIRD,\n" +
                        "	wmsOutstockDetail.PACK_FORTH ";
                wmsOutstockDocSnDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlSnDetail, paramSnDetailMap);
                wmsOutstockDocSnDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocSnDetail);
                newDataListSnDetail.add(CollKit.newArrayList("物料料号", "物料SN", "物料批次", "物料数量", "仓库", "物料品名", "物料规格", "出库时间", "出库人", "交接时间", "交接人", "回传ERP状态", "ERP返回信息", "回传时间", "一级容器", "二级容器", "三级容器", "四级容器"));
                for (Map<String, Object> map : wmsOutstockDocSnDetail) {
                    newDataListSnDetail.add(CollKit.newArrayList((String) map.get("ITEM_CODE"),
                            (String) map.get("ITEM_SN"),
                            (String) map.get("ITEM_LOT"),
                            (String) map.get("ITEM_QTY"),
                            (String) map.get("AREA_NAME"),
                            (String) map.get("ITEM_NAME"),
                            (String) map.get("ITEM_SPEC"),
                            (String) map.get("CREATE_TIME"),
                            (String) map.get("CREATE_USER"),
                            (String) map.get("HANDOVER_TIME"),
                            (String) map.get("HANDOVER_EMP"),
                            (String) map.get("ERP_STATUS"),
                            (String) map.get("ERP_MSG"),
                            (String) map.get("ERP_TIME"),
                            (String) map.get("PACK_FIRST"),
                            (String) map.get("PACK_SECOND"),
                            (String) map.get("PACK_THIRD"),
                            (String) map.get("PACK_FORTH")));
                }
                //newDataList.add();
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
     */
    @SuppressWarnings("rawtypes")
    @Override
    public QueryHandler getQueryHandler() {
        return super.getQueryHandler();
    }
}