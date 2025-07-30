package moredev.wmsinfo.wmsmanage.stockmanagement.freezingmanagement.web.handler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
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
import com.more.fw.api.security.UserAuthDetail;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
*
* @author 陈国琛
* 2023-04-26
*/
@DynamicExportHandler(pageCode = "pageSoldOutOrderInfo",areaCode = "blockSoldOutOrderInfo")
public class SoldOutOrderInfoExportHandler extends AbstractExportHandlerAdapter {
	private Logger logger = LoggerFactory.getLogger(This.class);

    /**
     * 预处理
     *
     * @param context 导入导出请求上下文
     * @param task    导出任务
     * @throws Exception
     */
    @Override
    public void exportBefore(DataImportExportContext context, ExportTask task) throws Exception {
    	//zy 2023.09.12 实现导出选中数据功能
		// 2024/08/15 lj #38141 补全导出查询数据功能
    	//获取前端传回的id列表
    	Map<String, Object> filter = task.getExportFilter();
    	List<String> idList = new ArrayList<>();
    	List<Map<String, Object>> andConditions = (List<Map<String, Object>>) filter.get("and");
		StringBuffer sb = new StringBuffer();
		StringBuffer condition = new StringBuffer(" ");
		StringBuffer subCondition = new StringBuffer(" ");
		Boolean isExistDataAuth = Boolean.FALSE;
    	if(andConditions != null && !andConditions.isEmpty()) {
    	    Map<String, Object> idFilter = andConditions.get(0);
    	    Map<String, Object> idCondition = (Map<String, Object>) idFilter.get("id");
			if (null != idCondition && idCondition.size() > 0) {
				List<String> ids = (List<String>) idCondition.get("in");
				if (ids != null) {
					idList.addAll(ids);
				}
			} else {
				for (int i = 0; i < andConditions.size(); i++) {
					Map<String, Object> map = andConditions.get(i);
					String key = map.keySet().stream().findFirst().orElse("");
					// 判断是否是子表条件
					if (key.contains("#")) {
						subCondition.append(addMatchCondition(key, map.get(key)));
					} else {
						condition.append(addMatchCondition(key, map.get(key)));
					}
					if("dataAuth".equals(key)){
						isExistDataAuth = Boolean.TRUE;
					}
				}  
			}  
    	}
    	if (idList != null && idList.size() > 0) {
    		sb.append(" \nAND wmsOutstockDoc.ID in(");
        	for (int i = 0; i < idList.size(); i++) {
    			sb.append("'"+idList.get(i)+"'");
    			sb.append(",");
    		}
        	sb.deleteCharAt(sb.length() - 1); 
        	sb.append(")\n");
		}
    	String filterString = sb.toString();   

		if(StrKit.isNotBlank(subCondition)){
			// 拼接子表条件
			condition.append(" AND wmsOutstockDoc.ID IN ( SELECT DISTINCT OUTSTOCK_DOC_ID FROM T_WMS_OUTSTOCK_ITEM wmsOutstockItem WHERE 1 = 1 \n")
					.append(subCondition).append("\n)\n");
		}
		if (!isExistDataAuth) {
			// 获取该用户的所有组织机构
			UserPrincipal userPrincipal = context.getUserPrincipal();
			List<UserAuthDetail> userAuthDetails = userPrincipal.getUserAuthDetails();
			String dataAuth = userAuthDetails.stream().map(item -> "'" + item.getId() + "'")
					.collect(Collectors.joining(","));
			condition.append(" AND wmsOutstockDoc.DATA_AUTH IN ( ").append(dataAuth)
					.append(" ) ");
		}
    	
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
                WriteSheet writeSheet = EasyExcel.writerSheet("销售发货主表").build();
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataList = new ArrayList<List<Object>>();
                String sql1 = "SELECT\n" + 
                		"	dataAuth.NAME AS DATAAUTH_NAME,\n" + 
                		"	wmsOutstockDoc.DOC_NO AS DOCNO,\n" + 
                		"	T1.DISPATCH_NAME,\n" + 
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
                		"	LEFT JOIN sy_dict_val a ON a.code = wmsOutstockDoc.DOC_STATUS \n" + 
                		"	AND a.dict_code = 'DOC_STATUS'\n" + 
                		"	LEFT JOIN sy_dict_val b ON b.code = wmsOutstockDoc.IS_URGENT \n" + 
                		"	AND b.dict_code = 'ISYESNO'\n" + 
                		"	LEFT JOIN sy_dict_val c ON c.code = wmsOutstockDoc.IS_UPLOAD_ERP \n" + 
                		"	AND c.dict_code = 'ISYESNO'\n" + 
                		"	WHERE " + 
//                		"   wmsOutstockDoc.DATA_AUTH = ? \n" + 
//                		"	and " + 
                		"   wmsOutstockDoc.DOC_TYPE = 'DJ12' \n" + filterString + condition +
						"	group by dataAuth.NAME,wmsOutstockDoc.DOC_NO,T1.DISPATCH_NAME,a.value,b.value,c.value,\n"
						+ 
                		"	TO_CHAR( wmsOutstockDoc.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD' ),\n" + 
                		"	TO_CHAR( wmsOutstockDoc.OUTSTOCK_DATE, 'YYYY-MM-DD' ),\n" + 
                		"	OUTDATAAUTH.NAME,\n" + 
                		"	wmsOutstockDoc.RECEIVE_DOC,\n" + 
                		"	createUser.NAME,\n" + 
                		"	TO_CHAR( wmsOutstockDoc.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss' ),\n" + 
                		"	wmsOutstockDoc.MEMO,\n" + 
                		"	CLOSEEMP.NAME,\n" + 
                		"	TO_CHAR( wmsOutstockDoc.CLOSE_TIME, 'YYYY-MM-DD HH24:mi:ss' ) ";
//                List<Map<String, Object>> wmsOutstockDoc = ServiceFacade.getDaoSupport().queryForMapList(sql1, dataAuth);
				logger.error(sql1);
                List<Map<String, Object>> wmsOutstockDoc = ServiceFacade.getDaoSupport().queryForMapList(sql1);
                wmsOutstockDoc = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDoc);            
                newDataList.add(CollKit.newArrayList("组织机构","发货单号","收发类型","单据状态","是否加急","是否上传ERP","计划出库日期","实际出库时间","跨组织机构","跨组织入库单","开单人","开单时间","备注","关结人","关结时间"));
                for (Map<String, Object> map : wmsOutstockDoc) {
                	newDataList.add(CollKit.newArrayList((String)map.get("DATAAUTH_NAME"),
                			(String)map.get("DOCNO"), 
                			(String)map.get("DISPATCH_NAME"),
                			(String)map.get("DOC_STATUS"),
                			(String)map.get("ISURGENT"),
                			(String)map.get("ISUPLOADERP"),
                			(String)map.get("PLANOUTSTOCKDATE"),
                			(String)map.get("OUTSTOCKDATE"),
                			(String)map.get("OUTDATAAUTH_NAME"),       			
                			(String)map.get("RECEIVEDOC"),
                			(String)map.get("CREATEUSER_NAME"),
                			(String)map.get("CREATETIME"),
                			(String)map.get("MEMO"),
                			(String)map.get("CLOSEEMP_NAME"),
                			(String)map.get("CLOSETIME")));
				}
                
                WriteSheet writeSheetDetail = EasyExcel.writerSheet("销售发货明细表").build();
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataListDetail = new ArrayList<List<Object>>();
                String sqlDetail = "SELECT  \n" + 
                		" dataAuth.NAME AS WMSOUTSTOCKITEM_DATAAUTH_NAME,  \n" + 
                		" wmsOutstockItem.DOC_NO AS WMSOUTSTOCKITEM_DOCNO,  \n" + 
                		" ('' || wmsOutstockItem.ITEM_SEQ) AS WMSOUTSTOCKITEM_ITEMSEQ,  \n" + 
                		" coItem.ITEM_CODE AS ITEM_CODE,  \n" + 
                		" coItem.ITEM_NAME AS ITEM_NAME,  \n" + 
                		" coItem.ITEM_SPEC AS ITEM_SPEC,  \n" + 
                		" tCoBom.MODEL_VER AS MODEL_VER,  \n" +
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
                		" LEFT JOIN T_CO_BOM tCoBom ON tCoBom.id = wmsOutstockItem.MODEL_CODE_ID \n" + 
                		" LEFT JOIN T_CO_ITEM coItem ON tCoBom.ITEM_CODE_ID = coItem.ID  \n" + 
                		" LEFT JOIN T_WMS_AREA wmsArea ON wmsOutstockItem.WH_ID = wmsArea.ID  \n" + 
                		" LEFT JOIN sy_dict_val a ON a.code = wmsOutstockItem.STATUS   \n" + 
                		" AND a.dict_code = 'DOC_STATUS'  \n" + 
                		" LEFT JOIN sy_dict_val b ON b.code = wmsOutstockItem.CONTROL_TYPE  \n" + 
                		" AND b.dict_code = 'ATTR_CONTROL_TYPE'  \n" + 
                		"	WHERE " + 
//                		"   wmsOutstockDoc.DATA_AUTH = ? \n" + 
//                		"	and " + 
                		"   wmsOutstockDoc.DOC_TYPE = 'DJ12' \n" + filterString + condition +
                		" group by dataAuth.NAME,\n" + 
                		"	wmsOutstockItem.DOC_NO,\n" + 
                		"	( '' || wmsOutstockItem.ITEM_SEQ ),\n" + 
                		"	coItem.ITEM_CODE,\n" + 
                		"	coItem.ITEM_NAME,\n" + 
                		"	coItem.ITEM_SPEC,\n" + 
                		"	tCoBom.MODEL_VER,\n" +
                		"	a.value,\n" +
                		"	wmsOutstockItem.CONNECT_DOC,\n" + 
                		"	wmsArea.AREA_NAME,\n" + 
                		"	( '' || wmsOutstockItem.PLAN_QTY ),\n" + 
                		"	( '' || wmsOutstockItem.OUT_QTY ),\n" + 
                		"	( '' || wmsOutstockItem.HANDOVER_QTY ),\n" + 
                		"	b.value,\n" + 
                		"	wmsOutstockItem.CONTROL_VALUE,\n" + 
                		"	wmsOutstockItem.MEMO";
//                List<Map<String, Object>> wmsOutstockDocDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlDetail, dataAuth);
                List<Map<String, Object>> wmsOutstockDocDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlDetail);
                wmsOutstockDocDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocDetail);        
                newDataListDetail.add(CollKit.newArrayList("组织机构","发货单号","项次","产品料号","产品名称","产品规格","产品版本","状态","销售单号","仓库","计划数量","出库数量","交接数量","属性管控类型","属性管控值","备注")); 
                for (Map<String, Object> map : wmsOutstockDocDetail) {
                	newDataListDetail.add(CollKit.newArrayList((String)map.get("WMSOUTSTOCKITEM_DATAAUTH_NAME"),
                			(String)map.get("WMSOUTSTOCKITEM_DOCNO"), 
                			(String)map.get("WMSOUTSTOCKITEM_ITEMSEQ"),
                			(String)map.get("ITEM_CODE"),
                			(String)map.get("ITEM_NAME"),
                			(String)map.get("ITEM_SPEC"),
                			(String)map.get("MODEL_VER"),
                			(String)map.get("DOC_STATUS"),
                			(String)map.get("WMSOUTSTOCKITEM_CONNECTDOC"),
                			(String)map.get("AREA_NAME"),       			
                			(String)map.get("WMSOUTSTOCKITEM_PLANQTY"),
                			(String)map.get("WMSOUTSTOCKITEM_OUTQTY"),
                			(String)map.get("WMSOUTSTOCKITEM_HANDOVERQTY"),
                			(String)map.get("WMSOUTSTOCKITEM_CONTROLTYPE"),
                			(String)map.get("WMSOUTSTOCKITEM_CONTROLVALUE"),
                			(String)map.get("WMSOUTSTOCKITEM_MEMO")));
				}
                
                
                WriteSheet writeSheetSnDetail = EasyExcel.writerSheet("销售发货SN明细表").build();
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
//                		"	and wmsOutstockDoc.DATA_AUTH = ? \n" + 
                		"	and wmsOutstockDoc.DOC_TYPE = 'DJ12' \n"+ filterString + condition +
						"	order by wmsOutstockDetail.ITEM_SN,\n" + 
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
//                List<Map<String, Object>> wmsOutstockDocSnDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlSnDetail, dataAuth);
                List<Map<String, Object>> wmsOutstockDocSnDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlSnDetail);
                wmsOutstockDocSnDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocSnDetail); 
                newDataListSnDetail.add(CollKit.newArrayList("产品料号","产品SN","产品批次","产品数量","仓库","产品品名","产品规格","发货时间","发货人","交接时间","交接人","回传ERP状态","ERP返回信息","回传时间","一级容器","二级容器","三级容器","四级容器"));
                for (Map<String, Object> map : wmsOutstockDocSnDetail) {
                	newDataListSnDetail.add(CollKit.newArrayList((String)map.get("ITEM_CODE"),
                			(String)map.get("ITEM_SN"), 
                			(String)map.get("ITEM_LOT"),
                			(String)map.get("ITEM_QTY"),
                			(String)map.get("AREA_NAME"),
                			(String)map.get("ITEM_NAME"),
                			(String)map.get("ITEM_SPEC"),
                			(String)map.get("CREATE_TIME"),
                			(String)map.get("CREATE_USER"),       			
                			(String)map.get("HANDOVER_TIME"),
                			(String)map.get("HANDOVER_EMP"),
                			(String)map.get("ERP_STATUS"),
                			(String)map.get("ERP_MSG"),
                			(String)map.get("ERP_TIME"),
                			(String)map.get("PACK_FIRST"),
                			(String)map.get("PACK_SECOND"),
                			(String)map.get("PACK_THIRD"),
                			(String)map.get("PACK_FORTH")));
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
        logger.info("当前表标识:{}，行号:{}", rowData.getObjectName(), rowData.getRowNumber());
        logger.info("导出原始数据:{}", JsonKit.toJson(rowData.getOriginColumnValues()));
        logger.info("系统转换后的最终数据:{}", JsonKit.toJson(rowData.getFinalColumnValues()));
//        List<DynamicColValue> finalColumnValues = rowData.getFinalColumnValues();
//        for (DynamicColValue dynamicColValue : finalColumnValues) {
//            if ("orderNo".equals(dynamicColValue.getFieldName())) {
//                // 最终数据必须是文本或者数字
//                if (StrKit.isBlank((String) dynamicColValue.getValue())) {
//                    dynamicColValue.setValue("orderNo Miss");
//                }
//            }
//        }
        // 重新设置最终数据
        //data.setFinalColumnValues(finalColumnValues);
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

	private String addMatchCondition(String key, Object value) {
		StringBuffer result = new StringBuffer(" ");
		// 判断是否是子表
		String tableName = getValueBeforePound(key);
		if (StrKit.isNotBlank(tableName)) {
			tableName += ".";
		} else {
			tableName = "wmsOutstockDoc.";
		}
		if (ObjectKit.isNotEmpty(value)) {
			if (value instanceof Map) {
				Map<String, Object> mvMap = BeanUtil.beanToMap(value);
				for (Map.Entry<String, Object> entry : mvMap.entrySet()) {
					String condition = entry.getKey(); //查询条件
					Object v = entry.getValue();//值

					key = StrUtil.toUnderlineCase(key).toUpperCase();
					//如果有时间字段要转换,人工判断添加
					// 判断是否是List集合，集合使用逗号拼接
					if (v instanceof List) {
						List<String> temp = (List<String>) v;
						// 以防后期更改为多选
						if ("contain".equals(condition) || "notContain".equals(condition)) {
							temp = temp.stream()
									.map(item -> "'" + item + "'")
									.collect(Collectors.toList());
							condition = "contain".equals(condition) ? "in" : "notIn";
						}
						v = String.join(",", temp);
						//判断是否为Map集合
					} else if (v instanceof Map) {
						Map<String, Object> temp = (Map<String, Object>) v;
						v = temp.get("value");
					}
					// 判断是否是子表字段 
					String newKey = getValueAfterPound(key);
					if (StrKit.isNotBlank(newKey)) {
						result.append(matchCondition(condition, tableName + newKey, v));
					} else {
						result.append(matchCondition(condition, tableName + key, v));
					}
				}
			} else if (value instanceof List) {
				List<Object> maps = (List<Object>) value;
				String finalTableName = tableName;
				maps.forEach(m -> {
					// m值的示例{  "planOutstockDate": {   "gte": 1723651200000   } }
					if (m instanceof Map) {
						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
						Map<String, Object> temp = (Map<String, Object>) m;
						// 获取第一个Map值
						Map.Entry<String, Object> firstEntry = temp.entrySet().iterator().next();
						String firstKey = firstEntry.getKey();
						// Map值再转为Map
						Map<String, Object> temp2 = (Map<String, Object>) firstEntry.getValue();
						firstEntry = temp2.entrySet().iterator().next();
						// 转换时间
						long time = (long) firstEntry.getValue();
						Date date = new Date(time);
						String deteString = formatter.format(date);

						String newKey = " to_char( " + finalTableName + StrUtil.toUnderlineCase(firstKey).toUpperCase() + ",'yyyy-MM-dd') ";
						result.append(matchCondition(firstEntry.getKey(), newKey, deteString));
					}
				});
			}
		}
		return result.toString();
	}

	/**
	 * 拼接sql条件 
	 *
	 * @param condition
	 * @param fieldName
	 * @param value
	 * @return
	 */
	private String matchCondition(String condition, String fieldName, Object value) {
		StringBuffer result = new StringBuffer(" AND ");
		switch (condition) {
			case "eq":
				result.append(fieldName).append(" = '")
						.append(value).append("'");
				break;
			case "neq":
				result.append(" ( ").append(fieldName).append(" != '")
						.append(value).append("'").append(" OR ")
						.append(fieldName)
						.append(" IS NULL ) ");;
				break;
			case "isNull":
				result.append(fieldName).append(" IS NULL ");
				break;
			case "isNotNull":
				result.append(fieldName).append(" IS NOT NULL ");
				break;
			case "lt":
				result.append(fieldName).append(" < '")
						.append(value).append("'");
				break;
			case "lte":
				result.append(fieldName).append(" <= '")
						.append(value).append("'");
				break;
			case "gt":
				result.append(fieldName).append(" > '")
						.append(value).append("'");
				break;
			case "gte":
				result.append(fieldName).append(" >= '")
						.append(value).append("'");
				break; 
			case "in":
				result.append(fieldName).append(" IN (")
						.append(value).append(")");
				break;
			case "notIn":
				result.append(" ( ").append(fieldName)
						.append(" NOT IN (")
						.append(value).append(") OR ")
						.append(fieldName)
						.append(" IS NULL ) ");
				break;
			case "leftLike":
				result.append(fieldName).append(" LIKE '")
						.append(value).append("%'");
				break;
			case "rightLike":
				result.append(fieldName).append(" LIKE '%")
						.append(value).append("'");
				break;
			case "like":
				result.append(fieldName).append(" LIKE '%")
						.append(value).append("%'");
				break;
			case "notLike":
				result.append(" ( ").append(fieldName).append(" IS NULL ")
						.append(" OR ").append(fieldName).append(" NOT LIKE '%")
						.append(value).append("%' ) ");
				break;
			case "contain":
				result.append(fieldName).append(" LIKE '%")
						.append(value).append("%'");
				break;
			default:
				throw new IllegalArgumentException("Invalid condition: " + condition);
		}
		result.append("\n");
		return result.toString();
	}

	/**
	 * 截取最后一个#号后的值
	 *
	 * @param str
	 * @return
	 */
	public String getValueAfterPound(String str) {
		int index = str.lastIndexOf('#');
		if (index >= 0 && index + 1 < str.length()) {
			return str.substring(index + 1);
		} else {
			return "";
		}
	}

	/**
	 * 截取最后一个#号前的值
	 *
	 * @param str
	 * @return
	 */
	public String getValueBeforePound(String str) {
		int index = str.lastIndexOf('#');
		if (index >= 0 && index + 1 < str.length()) {
			return str.substring(0, index);
		} else {
			return "";
		}
	}

}
