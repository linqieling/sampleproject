package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;

/**
 *
 * @author 苏航
 * 2024-11-26
 */
public class SyncPurchasedReturnMaterials extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncPurchasedReturnMaterials.class);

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
        LOGGER.info("【采购退料订单同步定时任务】：同步采购退料订单开始-------------》start");
        getPurchasedReturnMaterials(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getPurchasedReturnMaterials(2);
        LOGGER.info("【采购退料订单同步定时任务】：同步采购退料订单结束-------------》end");
    }

    /**
     * 获取采购退料订单信息
     * @param type
     */
    public void getPurchasedReturnMaterials(int type)throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"PUR_MRB\",");
                sbf.append("\"FieldKeys\":\"FID,FBillNo,FDocumentStatus,FSupplierID.FNumber,FDate,FCreateDate,FModifyDate\",");
                if (1==type){
                    String maxCreateTime = getMaxTimeWhereAnd(tableName,"ERP_CREATE_TIME","DOC_TYPE","DJ13","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' \",");
                }else{
                    String maxEditTime = getMaxTimeWhereAnd(tableName,"ERP_EDIT_TIME","DOC_TYPE","DJ13","ERP_EDIT_TIME");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+maxEditTime+"' \",");
                }
                sbf.append("\"OrderString\":\"FCREATEDATE\",");
                sbf.append("\"TopRowCount\":0,");
                sbf.append("\"StartRow\":"+startPage+",");
                sbf.append("\"Limit\":10000,");
                sbf.append("\"SubSystemId\":\"\"");
                sbf.append(" }");
                //调用接口
                lists = client.executeBillQuery(sbf.toString());
                listInfo.addAll(lists);
                pageIdx++;
            }while (lists != null && lists.size() > 0);
            savePurchasedReturnMaterials(listInfo,type);
        }catch (Exception e){
            LOGGER.info("【采购退料订单同步定时任务】：同步采购退料订单失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存采购退料订单
     * @param listInfo
     * @param type
     */
    public void savePurchasedReturnMaterials(List<List<Object>> listInfo,int type) throws JobExecutionException {
        List<WmsOutstockDoc> addList = new ArrayList<WmsOutstockDoc>();
        List<WmsOutstockDoc> upList = new ArrayList<WmsOutstockDoc>();
        WmsOutstockDoc wmsOutstockDoc;
        for (List<Object> receiveDoc : listInfo) {
            int forType = type;
            String docId;
            String docNo = String.valueOf(receiveDoc.get(1));
            wmsOutstockDoc = new WmsOutstockDoc();
            if (forType == 1){
                docId = GetUUid();
                wmsOutstockDoc.setDocStatus("1");
            }else {
                docId = getOldId(tableName,"doc_no",String.valueOf(receiveDoc.get(1)));
                if (StringUtils.isBlank(docId)){
                    forType=1;
                    docId = GetUUid();
                }
            }

            //新增时如果存在，则跳过
            if (forType == 1 && StringUtils.isNotBlank(getOldId(tableName,"doc_no",String.valueOf(receiveDoc.get(1))))) continue;

            wmsOutstockDoc.setId(docId);
            wmsOutstockDoc.setDeptId(deptId);
            wmsOutstockDoc.setCreateUser(createUser);
            wmsOutstockDoc.setCreateTime(new Date());
            wmsOutstockDoc.setDataAuth(dataAuth);
            wmsOutstockDoc.setDocNo(docNo);
            wmsOutstockDoc.setDocType("DJ13");
            wmsOutstockDoc.setPlanOutstockDate(parseDate(String.valueOf(receiveDoc.get(4))));
            wmsOutstockDoc.setIsUrgent("N");
            wmsOutstockDoc.setIsUploadErp("N");
            wmsOutstockDoc.setSupplierId(getOldId("T_CO_SUPPLIER","supplier_code",String.valueOf(receiveDoc.get(3))));
            wmsOutstockDoc.setDataVersion(new Long("0"));
            wmsOutstockDoc.setErpCreateTime(parseDate(String.valueOf(receiveDoc.get(5))));
            wmsOutstockDoc.setErpEditTime(parseDate(String.valueOf(receiveDoc.get(6))));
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
            sbf.append("\"FormId\":\"PUR_MRB\",");
            sbf.append("\"FieldKeys\":\"FMaterialId.FNumber,FMaterialName,FMateriaModel,FUnitId.FName,FStockID.FName,FORDERNO,FSTOCKID.FNumber,FRMREALQTY\",");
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
                String poDoc = String.valueOf(objects.get(5));
                String poId = getOldId("T_WMS_PO_INFO","po_doc",poDoc);
                String whId = getOldId("T_WMS_AREA","area_sn",String.valueOf(objects.get(6)));
                String handOverQty = "0";
                String requestQty = "0";
                List<Map<String,Object>> list = getPoQty(poId,itemId);
                if (null != list && list.size() > 0){
                    handOverQty = String.valueOf(list.get(0).get("receive_num"));
                    requestQty = String.valueOf(list.get(0).get("plan_num"));
                }
                String outItemId;
                if (forType == 1 ){
                    outItemId = GetUUid();
                    wmsOutstockItem.setStatus("1");
                }else {
                    outItemId = getDetailId("t_wms_outstock_item","doc_no","item_code_id",docNo,itemId);
                    if (StringUtils.isBlank(outItemId)){
                        forType = 1;
                        outItemId = GetUUid();
                    }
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
                wmsOutstockItem.setConnectDoc(poDoc);
//                wmsOutstockItem.setHandoverQty(new BigDecimal(handOverQty));
                wmsOutstockItem.setRequestQty(new BigDecimal(requestQty));
                wmsOutstockItem.setPlanQty(new BigDecimal(String.valueOf(objects.get(7))));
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
            LOGGER.error("【采购退料订单同步定时任务】：采购退料订单同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 获取采购订单数量
     * @param poId
     * @param itemId
     * @return
     */
    public List<Map<String,Object>> getPoQty(String poId, String itemId){
        List<Map<String,Object>> resList = new ArrayList<Map<String,Object>>();
        String sql = "SELECT COALESCE(receive_num, '0') receive_num,plan_num FROM t_wms_po_detail WHERE po_id = ? AND item_code_id =?";
        resList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{poId,itemId});
        return resList;
    }

}