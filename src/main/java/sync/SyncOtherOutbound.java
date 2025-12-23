package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SyncOtherOutbound extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncOtherOutbound.class);

    //表名
    final String tableName = "T_WMS_OUTSTOCK_DOC";
    //金蝶连接对象
    K3CloudApi client = new K3CloudApi();

    /**
     * ExecutionWorkContext 任务执行上下文
     *  Map<String,Object> params 传人参数
     *  Object result 返回内容
     */
    @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {
        // TODO
        LOGGER.info("【其他出库同步定时任务】：同其他出库开始-------------》start");
        getOtherOutbound("");
        LOGGER.info("【其他出库同步定时任务】：同步其他出库结束-------------》end");
    }


    public void getOtherOutbound(String docNo) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists;
        try {
            //循环读取数据
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuilder sbf = new StringBuilder();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"STK_OutStockApply\",");
                sbf.append("\"FieldKeys\":\"FID,FBillNo,FDocumentStatus,FBillTypeID.FName,FDate,FCreateDate,FModifyDate,FBillTypeID.FName\",");
                if (StringUtils.isNotBlank(docNo)) {
                    sbf.append("\"FilterString\": \"FBillNo = '").append(docNo).append("' \",");
                }else {
                    String maxEditTime = getMaxTimeWhereAnd(tableName,"ERP_EDIT_TIME","DOC_TYPE","DJ14","ERP_EDIT_TIME");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '").append(maxEditTime).append("' AND FDocumentStatus = 'C'\",");
                }
                sbf.append("\"OrderString\":\"FCREATEDATE\",");
                sbf.append("\"TopRowCount\":0,");
                sbf.append("\"StartRow\":").append(startPage).append(",");
                sbf.append("\"Limit\":10000,");
                sbf.append("\"SubSystemId\":\"\"");
                sbf.append(" }");
                //调用接口
                lists = client.executeBillQuery(sbf.toString());
                listInfo.addAll(lists);
                pageIdx++;
            }while (!lists.isEmpty());
            LOGGER.info("【其他出库同步定时任务】：获取ERP数据条数 ------------------》：{}", listInfo.size());
            //调用保存
            saveOtherOutbound(listInfo);
        }catch (Exception e){
            LOGGER.error("【其他出库同步定时任务】：同步单据失败，失败报错：{}", printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存其他出库单
     * @param listInfo
     * @throws JobExecutionException
     */
    public void saveOtherOutbound(List<List<Object>> listInfo) throws JobExecutionException {
        List<WmsOutstockDoc> addList = new ArrayList<WmsOutstockDoc>();
        List<WmsOutstockDoc> upList = new ArrayList<WmsOutstockDoc>();
        WmsOutstockDoc wmsOutstockDoc;
        for (List<Object> receiveDoc : listInfo) {
            int forType = 0;
            String docId = getOldId(tableName,"doc_no",String.valueOf(receiveDoc.get(1)));
            String docNo = String.valueOf(receiveDoc.get(1));
            wmsOutstockDoc = new WmsOutstockDoc();
            if (StringUtils.isBlank(docId)) {
                docId = GetUUid();
                wmsOutstockDoc.setDocStatus("1");
                forType = 1;
            }
            //新增时如果存在，则跳过
            if (forType == 1 && StringUtils.isNotBlank(getOldId(tableName,"doc_no",String.valueOf(receiveDoc.get(1))))) continue;

            wmsOutstockDoc.setId(docId);
            wmsOutstockDoc.setDeptId(deptId);
            wmsOutstockDoc.setCreateUser(createUser);
            wmsOutstockDoc.setCreateTime(new Date());
            wmsOutstockDoc.setDataAuth(dataAuth);
            wmsOutstockDoc.setDocNo(docNo);
            wmsOutstockDoc.setDocType("DJ14");
            wmsOutstockDoc.setPlanOutstockDate(parseDate(String.valueOf(receiveDoc.get(4))));
            wmsOutstockDoc.setIsUrgent("N");
            wmsOutstockDoc.setIsUploadErp("N");
            //wmsOutstockDoc.setSupplierId(getOldId("T_CO_SUPPLIER","supplier_code",String.valueOf(receiveDoc.get(3))));
            wmsOutstockDoc.setDataVersion(new Long("0"));
            wmsOutstockDoc.setErpCreateTime(parseDate(String.valueOf(receiveDoc.get(5))));
            wmsOutstockDoc.setErpEditTime(parseDate(String.valueOf(receiveDoc.get(6))));
            wmsOutstockDoc.setMemo(String.valueOf(receiveDoc.get(7)));
            if (forType == 1){
                addList.add(wmsOutstockDoc);
            }else{
                upList.add(wmsOutstockDoc);
            }
            getReceiveMaterielItem(forType,docId,docNo);
        }
        //批量保存
        if(addList.size() > 0)ServiceFacade.getDaoSupport().insertBatch(addList);
        //批量修改
        if (upList.size() > 0) ServiceFacade.getDaoSupport().updateBatch(upList);
    }

    /**
     * 获取采购退料订单
     * @param type
     * @param docId
     * @param docNo
     * @return
     * @throws JobExecutionException
     */
    public void getReceiveMaterielItem(int type,String docId,String docNo) throws JobExecutionException {
        List<WmsOutstockItem> addList = new ArrayList<WmsOutstockItem>();
        List<WmsOutstockItem> upList = new ArrayList<WmsOutstockItem>();
        List<List<Object>> listInfo = new ArrayList<>();
        try {
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"STK_OutStockApply\",");
            sbf.append("\"FieldKeys\":\"FMaterialId.FNumber,FMaterialName,FModel,FUnitId.FName,FStockId.FNumber,FQty \",");
            sbf.append("\"FilterString\": \"FBillNo = '"+docNo+"'\",");
            sbf.append("\"OrderString\":\"FCREATEDATE\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":0,");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            //调用接口
            listInfo = client.executeBillQuery(sbf.toString());
            WmsOutstockItem wmsOutstockItem;
            BigDecimal itemSeq = BigDecimal.ONE;
            for (List<Object> objects : listInfo) {
                int forType = type;
                wmsOutstockItem = new WmsOutstockItem();
                String itemId = getOldId("t_co_item","item_code",String.valueOf(objects.get(0)));
                String whId = getOldId("T_WMS_AREA","area_sn",String.valueOf(objects.get(4)));
                String outItemId = getDetailId("t_wms_outstock_item","doc_no","item_code_id",docNo,itemId);
                if(StringUtils.isBlank(outItemId)){
                    outItemId = GetUUid();
                    wmsOutstockItem.setStatus("1");
                    forType = 1;
                }
                //新增时判断是否存在，存在则跳过
                if (forType == 1 && StringUtils.isNotBlank(getDetailId("t_wms_outstock_item","doc_no","item_code_id",docNo,itemId))) continue;

                wmsOutstockItem.setId(outItemId);
                wmsOutstockItem.setDeptId(deptId);
                wmsOutstockItem.setCreateUser(createUser);
                wmsOutstockItem.setCreateTime(new Date());
                wmsOutstockItem.setDataAuth(dataAuth);
                wmsOutstockItem.setDocNo(docNo);
                wmsOutstockItem.setItemSeq(itemSeq);
//                wmsOutstockItem.setHandoverQty(new BigDecimal(handOverQty));
                wmsOutstockItem.setPlanQty(new BigDecimal(String.valueOf(objects.get(5))));
                wmsOutstockItem.setOutstockDocId(docId);
                wmsOutstockItem.setWhId(whId);
                wmsOutstockItem.setItemCodeId(itemId);
                wmsOutstockItem.setDataVersion(new Long("0"));
                itemSeq = itemSeq.add(BigDecimal.ONE);
                if (forType == 1){
                    addList.add(wmsOutstockItem);
                }else {
                    upList.add(wmsOutstockItem);
                }
            }
            if (addList.size() > 0 ) ServiceFacade.getDaoSupport().insertBatch(addList);
            if (upList.size() > 0 ) ServiceFacade.getDaoSupport().updateBatch(upList);
        }catch (Exception e){
            LOGGER.error("【其他出库同步定时任务】：其他出库订单同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

}
