package moredev.defaultmodule.logisticcenter.returnmanagement.web.handler;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.fw.api.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import moredev.common.util.SqlFilterUtil;
import net.bytebuddy.asm.Advice.This;

/**
*
* @author 陈国琛
* 2023-04-28
*/
@DynamicExportHandler(pageCode = "pageReworkOutList",areaCode = "blockReworkOutList")
public class ReworkOutListExportHandler extends AbstractExportHandlerAdapter {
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
    	// 生成一个临时的Excel文件
        File excelFile = null;
        try {
			UserPrincipal userPrincipal = context.getUserPrincipal();
			String userId = userPrincipal.getUserId();
			Map<String, Object>  filterMap = task.getExportFilter();
			SqlFilterUtil sqlFilterUtil = SqlFilterUtil.create();
			//拼接条件
			for (Map.Entry<String, Object> entry : filterMap.entrySet()) {
	            String key = entry.getKey(); // 字段
	            Object value = entry.getValue();
	            //如果值为list，递归取值
	            if (value instanceof List) {
	                List<Map<String, Object>> list = (List<Map<String, Object>>) value;
	                //无查询条件
	                if (list.size() == 0) {
						break;
					}
	                handleNestedList(list, sqlFilterUtil);
	            } else {
	                addMatchCondition(sqlFilterUtil, key, value);
	            }
	        }
			

	        String sqlWhere = sqlFilterUtil.getSqlWhere();

			
			
			
            // 临时目录
            String tempDirPath = FilePathKit.join(ServiceFacade.getAppToolService().getTemp(), "excelExport");
            (new File(tempDirPath)).mkdirs();
            // 创建一个临时文件
            excelFile = new File(tempDirPath + "/" + IdKit.getSortedID() + ".xlsx");
            // 执行Excel写入逻辑
            try (ExcelWriter excelWriter = EasyExcel.write(excelFile).inMemory(false).build()) {
                // 获取一个sheet
                WriteSheet writeSheet = EasyExcel.writerSheet("返工出库单主表").build();
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataList = new ArrayList<List<Object>>();
                String sql1 = "SELECT\n" + 
                		"	    a.ID ,\n" + 
                		"		dataAuth.NAME AS DATAAUTH_NAME,\n" + 
                		"		a.DOC_NO AS DOCNO,\n" + 
                		"		d.DISPATCH_NAME,\n" + 
                		"		c.TYPE_NAME,\n" + 
                		"		t1.value AS DOCSTATUS,\n" + 
                		"		t2.value AS ISURGENT,\n" + 
                		"		t3.value AS ISUPLOADERP,\n" + 
                		"		TO_CHAR(a.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD') AS PLANOUTSTOCKDATE,\n" + 
                		"		TO_CHAR(a.OUTSTOCK_DATE, 'YYYY-MM-DD') AS OUTSTOCKDATE,\n" + 
                		"		OUTDATAAUTH.NAME AS OUTDATAAUTH_NAME,\n" + 
                		"		a.RECEIVE_DOC AS RECEIVEDOC,\n" + 
                		"		createUser.NAME AS CREATEUSER_NAME,\n" + 
                		"		TO_CHAR(a.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss') AS CREATETIME,\n" + 
                		"		CLOSEUSER.NAME AS CLOSEEMP_NAME,\n" + 
                		"		TO_CHAR(a.CLOSE_TIME, 'YYYY-MM-DD HH24:mi:ss') AS CLOSETIME\n" + 
                		"FROM\n" + 
                		"		T_WMS_OUTSTOCK_DOC a\n" + 
                		"LEFT JOIN T_WMS_OUTSTOCK_ITEM b \n" + 
                		"                		    ON\n" + 
                		"		a.id = b.outstock_doc_id\n" + 
                		"LEFT JOIN T_WMS_DOC_TYPE C \n" + 
                		"                		    ON\n" + 
                		"		A.DOC_TYPE = C.TYPE_SN\n" + 
                		"LEFT JOIN T_WMS_DOC_DISPATCH_TYPE d \n" + 
                		"                		    ON\n" + 
                		"		a.DISPATCH_SN = d.DISPATCH_SN\n" + 
                		"LEFT JOIN SY_DEPT dataAuth \n" + 
                		"                		    ON\n" + 
                		"		a.DATA_AUTH = dataAuth.ID\n" + 
                		"LEFT JOIN SY_DEPT OUTDATAAUTH \n" + 
                		"                		    ON\n" + 
                		"		a.DATA_AUTH_OUT = OUTDATAAUTH.ID\n" + 
                		"LEFT JOIN SY_USER createUser \n" + 
                		"                		    ON\n" + 
                		"		a.CREATE_USER = createUser.ID\n" + 
                		"LEFT JOIN SY_USER CLOSEUSER \n" + 
                		"                		    ON\n" + 
                		"		a.CLOSE_EMP = CLOSEUSER.ID\n" + 
                		"LEFT JOIN sy_dict_val t1 \n" + 
                		"                		    ON\n" + 
                		"		t1.code = a.DOC_STATUS\n" + 
                		"	AND t1.dict_code = 'DOC_STATUS'\n" + 
                		"LEFT JOIN sy_dict_val t2 \n" + 
                		"                		    ON\n" + 
                		"		t2.code = a.IS_URGENT\n" + 
                		"	AND t2.dict_code = 'ISYESNO'\n" + 
                		"LEFT JOIN sy_dict_val t3 \n" + 
                		"                		    ON\n" + 
                		"		t3.code = a.IS_UPLOAD_ERP\n" + 
                		"	AND t3.dict_code = 'ISYESNO'\n" + 
                		"WHERE\n" + 
                		"	a.DOC_TYPE = 'DJ10'\n" + 
                		"	AND a.DATA_AUTH IN \n" + 
                		"          (\n" + 
                		"	SELECT\n" + 
                		"			aa.dept_id\n" + 
                		"	FROM\n" + 
                		"			sy_data_auth aa\n" + 
                		"	WHERE\n" + 
                		"			aa.USER_ID = ?\n" + 
                		")\n" + 
                		"GROUP BY\n" + 
                		"	a.ID ,\n" + 
                		"	    a.DOC_NO,\n" + 
                		"		dataAuth.NAME,\n" + 
                		"		d.DISPATCH_NAME,\n" + 
                		"		c.TYPE_NAME,\n" + 
                		"		t1.value,\n" + 
                		"		t2.value,\n" + 
                		"		t3.value,\n" + 
                		"		TO_CHAR(a.PLAN_OUTSTOCK_DATE, 'YYYY-MM-DD'),\n" + 
                		"		TO_CHAR(a.OUTSTOCK_DATE, 'YYYY-MM-DD'),\n" + 
                		"		OUTDATAAUTH.NAME,\n" + 
                		"		a.RECEIVE_DOC,\n" + 
                		"		createUser.NAME,\n" + 
                		"		TO_CHAR(a.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss'),\n" + 
                		"		CLOSEUSER.NAME,\n" + 
                		"		TO_CHAR(a.CLOSE_TIME, 'YYYY-MM-DD HH24:mi:ss')";
               
//                String sql2 = "select Q.* from ( " +sql1 +" ) Q where 1= 1 " ;  
//                if (!sqlWhere.isEmpty()) {
//                	sql2 = sql2 + " and " + sqlWhere;
//				}
                List<Map<String, Object>> wmsOutstockDoc = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {userId});
                wmsOutstockDoc = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDoc);            
                newDataList.add(CollKit.newArrayList("组织机构","出库单号","收发类型","单据类型","单据状态","是否加急","是否上传ERP","计划出库日期","实际出库时间","开单人","开单时间","备注","关结人","关结时间"));
                //存导出主表ID
                List<String> wmsOutstockDocIdList = new ArrayList<String>();
                for (Map<String, Object> map : wmsOutstockDoc) {
                	String id = (String)map.get("ID");
                	wmsOutstockDocIdList.add(id);
                	newDataList.add(CollKit.newArrayList((String)map.get("DATAAUTH_NAME"),
                			(String)map.get("DOCNO"), 
                			(String)map.get("DISPATCH_NAME"),
                			(String)map.get("TYPE_NAME"),
                			(String)map.get("DOCSTATUS"),
                			(String)map.get("ISURGENT"),
                			(String)map.get("ISUPLOADERP"),
                			(String)map.get("PLANOUTSTOCKDATE"),
                			(String)map.get("OUTSTOCKDATE"),
//                			(String)map.get("OUTDATAAUTH_NAME"),       			
//                			(String)map.get("RECEIVEDOC"),
                			(String)map.get("CREATEUSER_NAME"),
                			(String)map.get("CREATETIME"),
                			(String)map.get("MEMO"),
                			(String)map.get("CLOSEEMP_NAME"),
                			(String)map.get("CLOSETIME")));
				}
               
                WriteSheet writeSheetDetail = EasyExcel.writerSheet("返工出库单明细表").build();
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataListDetail = new ArrayList<List<Object>>();
                //集合转字符串
                String wmsOutstockDocIds = sqlFilterUtil.wrapWithParenthesesAndQuotes(wmsOutstockDocIdList);
                String sqlDetail = " SELECT  wmsOutstockItem.id ,\n" + 
                		"  dataAuth.NAME AS WMSOUTSTOCKITEM_DATAAUTH_NAME,\n" + 
                		"  wmsOutstockItem.DOC_NO AS WMSOUTSTOCKITEM_DOCNO,\n" + 
                		"  ( '' || wmsOutstockItem.ITEM_SEQ ) AS WMSOUTSTOCKITEM_ITEMSEQ,\n" + 
                		"  coItem.ITEM_CODE AS ITEM_CODE,\n" + 
                		"  coItem.ITEM_NAME AS ITEM_NAME,\n" + 
                		"  coItem.ITEM_SPEC AS ITEM_SPEC,\n" + 
                		"  a.value AS DOC_STATUS,\n" + 
                		"  wmsOutstockItem.CONNECT_DOC AS WMSOUTSTOCKITEM_CONNECTDOC,\n" + 
                		"  wmsArea.AREA_NAME AS AREA_NAME,\n" + 
                		"  ( '' || wmsOutstockItem.PLAN_QTY ) AS WMSOUTSTOCKITEM_PLANQTY,\n" + 
                		"  ( '' || wmsOutstockItem.OUT_QTY ) AS WMSOUTSTOCKITEM_OUTQTY,\n" + 
                		"  ( '' || wmsOutstockItem.HANDOVER_QTY ) AS WMSOUTSTOCKITEM_HANDOVERQTY,\n" + 
                		"  b.value AS WMSOUTSTOCKITEM_CONTROLTYPE,\n" + 
                		"  wmsOutstockItem.CONTROL_VALUE AS WMSOUTSTOCKITEM_CONTROLVALUE,\n" + 
                		"  wmsOutstockItem.MEMO AS WMSOUTSTOCKITEM_MEMO \n" + 
                		"FROM\n" + 
                		"T_WMS_OUTSTOCK_ITEM wmsOutstockItem \n" + 
                		"  LEFT JOIN SY_DEPT dataAuth ON wmsOutstockItem.DATA_AUTH = dataAuth.ID\n" + 
                		"  LEFT JOIN T_CO_BOM tCoBom ON tCoBom.id = wmsOutstockItem.MODEL_CODE_ID\n" + 
                		"  LEFT JOIN T_CO_ITEM coItem ON tCoBom.ITEM_CODE_ID = coItem.ID\n" + 
                		"  LEFT JOIN T_WMS_AREA wmsArea ON wmsOutstockItem.WH_ID = wmsArea.ID\n" + 
                		"  LEFT JOIN sy_dict_val a ON a.code = wmsOutstockItem.STATUS \n" + 
                		"  AND a.dict_code = 'DOC_STATUS'\n" + 
                		"  LEFT JOIN sy_dict_val b ON b.code = wmsOutstockItem.CONTROL_TYPE \n" + 
                		"  AND b.dict_code = 'ATTR_CONTROL_TYPE' \n" + 
                		"WHERE wmsOutstockItem.OUTSTOCK_DOC_ID IN (" + wmsOutstockDocIds + ")";
                
                List<Map<String, Object>> wmsOutstockDocDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlDetail);
                wmsOutstockDocDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocDetail);        
                newDataListDetail.add(CollKit.newArrayList("组织机构","出库单号","关联单号","项次","物料料号","物料名称","物料规格","状态","仓库","计划数量","出库数量","交接数量","属性管控类型","属性管控值","备注"));
                //存导出明细id
                List<String> wmsOutstockItemIdList = new ArrayList<String>();
                for (Map<String, Object> map : wmsOutstockDocDetail) {
                	String id = (String)map.get("ID");
                	wmsOutstockItemIdList.add(id);
                	newDataListDetail.add(CollKit.newArrayList((String)map.get("WMSOUTSTOCKITEM_DATAAUTH_NAME"),
                			(String)map.get("WMSOUTSTOCKITEM_DOCNO"), 
                			(String)map.get("WMSOUTSTOCKITEM_CONNECTDOC"),
                			(String)map.get("WMSOUTSTOCKITEM_ITEMSEQ"),
                			(String)map.get("ITEM_CODE"),
                			(String)map.get("ITEM_NAME"),
                			(String)map.get("ITEM_SPEC"),
                			(String)map.get("DOC_STATUS"),
                			(String)map.get("AREA_NAME"),       			
                			(String)map.get("WMSOUTSTOCKITEM_PLANQTY"),
                			(String)map.get("WMSOUTSTOCKITEM_OUTQTY"),
                			(String)map.get("WMSOUTSTOCKITEM_HANDOVERQTY"),
                			(String)map.get("WMSOUTSTOCKITEM_CONTROLTYPE"),
                			(String)map.get("WMSOUTSTOCKITEM_CONTROLVALUE"),
                			(String)map.get("WMSOUTSTOCKITEM_MEMO")));
				}
                
                WriteSheet writeSheetSnDetail = EasyExcel.writerSheet("返工出库单SN明细表").build();
                //集合转字符串
                String wmsOutstockItemIds = sqlFilterUtil.wrapWithParenthesesAndQuotes(wmsOutstockItemIdList);
                // 执行数据查询逻辑
                ArrayList<List<Object>> newDataListSnDetail = new ArrayList<List<Object>>();
                String sqlSnDetail = " SELECT\n" + 
                		"  coItem.ITEM_CODE AS ITEM_CODE,\n" + 
                		"  wmsOutstockDetail.ITEM_SN AS ITEM_SN,\n" + 
                		"  wmsOutstockDetail.ITEM_LOT AS ITEM_LOT,\n" + 
                		"  ( '' || wmsOutstockDetail.ITEM_QTY ) AS ITEM_QTY,\n" + 
                		"  wmsArea.AREA_NAME AS AREA_NAME,\n" + 
                		"  coItem.ITEM_NAME AS ITEM_NAME,\n" + 
                		" coItem.ITEM_SPEC AS ITEM_SPEC,\n" + 
                		"  TO_CHAR( wmsOutstockDetail.CREATE_TIME, 'YYYY-MM-DD' ) AS CREATE_TIME,\n" + 
                		"  createUser.NAME AS CREATE_USER,\n" + 
                		"  TO_CHAR( wmsOutstockDetail.HANDOVER_TIME, 'YYYY-MM-DD' ) AS HANDOVER_TIME,\n" + 
                		"  handOverUser.NAME AS HANDOVER_EMP,\n" + 
                		"  a.value AS ERP_STATUS,\n" + 
                		"  wmsOutstockDetail.ERP_MSG AS ERP_MSG,\n" + 
                		"  TO_CHAR( wmsOutstockDetail.ERP_TIME, 'YYYY-MM-DD' ) AS ERP_TIME,\n" + 
                		"  wmsOutstockDetail.PACK_FIRST AS PACK_FIRST,\n" + 
                		"  wmsOutstockDetail.PACK_SECOND AS PACK_SECOND,\n" + 
                		"  wmsOutstockDetail.PACK_THIRD AS PACK_THIRD,\n" + 
                		"  wmsOutstockDetail.PACK_FORTH AS PACK_FORTH \n" + 
                		"FROM\n" + 
                		" T_WMS_OUTSTOCK_DETAIL wmsOutstockDetail \n" + 
                		" LEFT JOIN T_CO_ITEM coItem ON (wmsOutstockDetail.ITEM_CODE_ID = coItem.ID or wmsOutstockDetail.ITEM_CODE = coItem.ID  )\n" + 
                		"  LEFT JOIN T_WMS_AREA wmsArea ON wmsOutstockDetail.WH_ID = wmsArea.ID\n" + 
                		"  LEFT JOIN SY_USER createUser ON wmsOutstockDetail.CREATE_USER = createUser.ID\n" + 
                		"  LEFT JOIN SY_USER handOverUser ON wmsOutstockDetail.HANDOVER_EMP = handOverUser.ID\n" + 
                		"  LEFT JOIN sy_dict_val a ON a.code = wmsOutstockDetail.ERP_STATUS \n" + 
                		"  AND a.dict_code = 'ERP_STATUS' \n" + 
                		"where wmsOutstockDetail.item_id IN (" + wmsOutstockItemIds + ")";
                List<Map<String, Object>> wmsOutstockDocSnDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlSnDetail);
                wmsOutstockDocSnDetail = MapKeyToUpperCase.upperCaseMapList(wmsOutstockDocSnDetail); 
                newDataListSnDetail.add(CollKit.newArrayList("物料料号","物料SN","物料批次","物料数量","仓库","物料品名","物料规格","出库时间","出库人","交接时间","交接人","回传ERP状态","ERP返回信息","回传时间","一级容器","二级容器","三级容器","四级容器"));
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

    private void addMatchCondition(SqlFilterUtil sqlFilterUtil, String key, Object value) {
		// TODO Auto-generated method stub
    	if (ObjectKit.isNotEmpty(value)) {
			Map<String,Object> mvMap = BeanUtil.beanToMap(value);	
			for (Map.Entry<String, Object> entry : mvMap.entrySet()) {
				String c = entry.getKey(); //查询条件
	            Object v = entry.getValue();//值            
	            key = StrUtil.toUnderlineCase(key).toUpperCase();
	            //如果有时间字段要转换,人工判断添加
	            if (key.equals("CREATE_TIME")) {
	            	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
					long time = (long)v;
					Date date = new Date(time);
					String deteString = formatter.format(date);
					String key2= "to_char("+key+",'yyyy-MM-dd')";
					sqlFilterUtil.matchCondition(c, key2, deteString);
				}else if(key.equals("CLOSE_TIME")){
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
					long time = (long)v;
					Date date = new Date(time);
					String deteString = formatter.format(date);
					String key2= "to_char("+key+",'yyyy-MM-dd')";
					sqlFilterUtil.matchCondition(c, key2, deteString);
				}else {
					String k = sqlFilterUtil.getValueAfterPound(key);
		            if (StrKit.isNotEmpty(k)) {
		            	sqlFilterUtil.matchCondition(c, "Q."+k, v);
					}else {
						sqlFilterUtil.matchCondition(c, "Q."+key, v);
					}
				}
	            
	            
			}}
    
	}
    
    private  void handleNestedList(List<Map<String, Object>> list, SqlFilterUtil sqlFilterUtil) {
        for (Map<String, Object> map : list) {
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey(); // 字段
                Object value = entry.getValue();

                if (value instanceof List) {
                    List<Map<String, Object>> list1 = (List<Map<String, Object>>) value;
                    handleNestedList(list1, sqlFilterUtil);
                } else {
                    addMatchCondition(sqlFilterUtil, key, value);
                }
            }
        }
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
