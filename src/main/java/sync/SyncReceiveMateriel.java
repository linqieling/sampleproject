package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 *
 * @author 苏航
 * 2024-11-22
 */
public class SyncReceiveMateriel extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncReceiveMateriel.class);

    //表名
    final String tableName = "t_wms_receive_doc";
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
        LOGGER.info("【收料通知单同步定时任务】：同步收料通知单开始-------------》start");
        getReceiveMateriel(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        getReceiveMateriel(2);
        LOGGER.info("【收料通知单同步定时任务】：同步收料通知单结束-------------》end");
    }

    /**
     * 获取收料通知信息
     * @param type（1，新增，2，修改）
     */
    public void getReceiveMateriel(int type) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"PUR_ReceiveBill\",");
                sbf.append("\"FieldKeys\":\"FID,FBillNo,FDocumentStatus,FSupplyId.FNumber,FDate,FCreateDate,FModifyDate  \",");
                if (1==type){
                    String maxCreateTime = getMaxTimeWhereAnd(tableName,"ERP_CREATE_TIME","DOC_TYPE","DJ02","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' AND FCreatorId != '119884' \",");
                }else{
                    String maxEditTime = getMaxTimeWhereAnd(tableName,"ERP_EDIT_TIME","DOC_TYPE","DJ02","ERP_EDIT_TIME");
                    //sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+maxEditTime+"' AND FCreatorId != '119884' \",");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+maxEditTime+"' AND FCreatorId != '119884' \",");
                    //sbf.append("\"FilterString\": \"FMODIFYDATE >= '20250101' AND FCreatorId != '119884' \",");
                    //sbf.append("\"FilterString\": \"FBillNo = 'CGSL2025072137' \",");
                }
                sbf.append("\"OrderString\":\"FCREATEDATE\",");
                sbf.append("\"TopRowCount\":0,");
                sbf.append("\"StartRow\":"+startPage+",");
                sbf.append("\"Limit\":10000,");
                sbf.append("\"SubSystemId\":\"\"");
                sbf.append(" }");
                //调用接口  
                lists = client.executeBillQuery(sbf.toString());
               LOGGER.info("销售入库单信息"+lists);
                listInfo.addAll(lists);
                pageIdx++;
            }while (lists != null && lists.size() > 0);
            saveReceiveMateriel(listInfo,type);
        }catch (Exception e){
            LOGGER.info("【收料通知单同步定时任务】：同步收料通知单失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存收料通知单
     * @param listInfo
     * @param type
     */
    public void saveReceiveMateriel(List<List<Object>> listInfo,int type) throws JobExecutionException {
        List<WmsReceiveDoc> addWmsReceiveDocs = new ArrayList<WmsReceiveDoc>();
        List<WmsReceiveDoc> upWmsReceiveDocs = new ArrayList<WmsReceiveDoc>();
        WmsReceiveDoc wmsReceiveDoc;
        for (List<Object> receiveDoc : listInfo) {
            int forType = type;
            String docId = "";
            String docNo = String.valueOf(receiveDoc.get(1));
            wmsReceiveDoc = new WmsReceiveDoc();
            if (forType == 1){
                docId = GetUUid();
                wmsReceiveDoc.setDocStatus("1");
            }else {
                docId = getOldId(tableName,"doc_no",String.valueOf(receiveDoc.get(1)));
                if (StringUtils.isBlank(docId)){
                    forType=1;
                    docId = GetUUid();
                }
            }

            //新增时如果存在，则跳过
            if (forType == 1 && StringUtils.isNotBlank(getOldId(tableName,"doc_no",String.valueOf(receiveDoc.get(1))))) continue;

            wmsReceiveDoc.setId(docId);
            wmsReceiveDoc.setDeptId(deptId);
            wmsReceiveDoc.setCreateUser(createUser);
            wmsReceiveDoc.setCreateTime(new Date());
            wmsReceiveDoc.setDataAuth(dataAuth);
            wmsReceiveDoc.setDocNo(docNo);
            wmsReceiveDoc.setDocType("DJ02");
            wmsReceiveDoc.setPlanReceiveDate(parseDate(String.valueOf(receiveDoc.get(4))));
            LOGGER.info("计划时间"+parseDate(String.valueOf(receiveDoc.get(4))));
            wmsReceiveDoc.setIsUploadErp("N");
            wmsReceiveDoc.setDocSource("5");
            wmsReceiveDoc.setSupplierId(getOldId("T_CO_SUPPLIER","supplier_code",String.valueOf(receiveDoc.get(3))));
            wmsReceiveDoc.setDataVersion(new Long("0"));
            wmsReceiveDoc.setErpCreateTime(parseDate(String.valueOf(receiveDoc.get(5))));
            wmsReceiveDoc.setErpEditTime(parseDate(String.valueOf(receiveDoc.get(6))));
            if (forType == 1){
                addWmsReceiveDocs.add(wmsReceiveDoc);
            }else{
                upWmsReceiveDocs.add(wmsReceiveDoc);
            }
            getReceiveMaterielItem(forType,docId,docNo);
        }
        //批量保存
        if (addWmsReceiveDocs.size() > 0) ServiceFacade.getDaoSupport().insertBatch(addWmsReceiveDocs);
        //批量修改
        if (upWmsReceiveDocs.size() > 0) ServiceFacade.getDaoSupport().updateBatch(upWmsReceiveDocs);
    }

    /**
     * 获取收料通知单明细
     * @param type
     * @param docId
     * @param docNo
     * @return
     * @throws JobExecutionException
     */
    public void getReceiveMaterielItem(int type,String docId,String docNo) throws JobExecutionException {
        List<WmsReceiveItem> addWmsReceiveItems = new ArrayList<WmsReceiveItem>();
        List<WmsReceiveItem> upWmsReceiveItems = new ArrayList<WmsReceiveItem>();
        List<List<Object>> listInfo = new ArrayList<>();
        try {
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"PUR_ReceiveBill\",");
            sbf.append("\"FieldKeys\":\"FMaterialId.FNumber,FMaterialName,FMateriaModel,FUnitId.FName,FSUPDELQTY,FActReceiveQty,FReturnQty,FStockID.FNumber,FENTRYSTATUS,FSrcBillNo\",");
             sbf.append("\"FilterString\": \"FBillNo = '"+docNo+"' AND FENTRYSTATUS = 'A'\",");
            sbf.append("\"OrderString\":\"FCREATEDATE\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":0,");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            //调用接口
            listInfo = client.executeBillQuery(sbf.toString());
            WmsReceiveItem wmsReceiveItem;
            BigDecimal itemSeq = BigDecimal.ONE;
//            LOGGER.info("【收料通知单同步定时任务】------------》明细信息："+listInfo);
            for (List<Object> objects : listInfo) {
                int forType = type;
                wmsReceiveItem = new WmsReceiveItem();
                String itemId = getOldId("t_co_item","item_code",String.valueOf(objects.get(0)));
                String poDoc = String.valueOf(objects.get(9));
                String poId = getOldId("T_WMS_PO_INFO","po_doc",poDoc);
                String whId = getOldId("T_WMS_AREA","area_sn",String.valueOf(objects.get(7)));
                String poDetailId = getDetailId("t_wms_po_detail","po_id","item_code_id",poId,itemId);
                String receiveItemId = "";

                if (forType == 1 ){
//                    LOGGER.info("【收料通知单同步定时任务】------------》进入新增：");
                    receiveItemId = GetUUid();
                }else {
//                    LOGGER.info("【收料通知单同步定时任务】------------》进入修改：");

                   List<Map<String, Object>> receiveList = receiveList(docNo,itemId,poDoc);
                    if (null == receiveList || receiveList.size() == 0) {
                        forType = 1;
                        receiveItemId = GetUUid();
//                        LOGGER.info("【收料通知单同步定时任务】------------》receiveItemId为空！！！！！！！");
                    } else {
                        if (receiveList.size() == 1) {
                            receiveItemId = String.valueOf(receiveList.get(0).get("id"));
                        } else {
                            receiveItemId = getDetailIds("t_wms_receive_item"
                                    ,new String[]{"doc_no","item_code_id","connect_doc"}
                                    ,new String[]{docNo,itemId,poDoc},itemSeq);
                            if ("".equals(receiveItemId)){
                                receiveItemId = String.valueOf(receiveList.get(0).get("id"));
                            }

                        }
                    }
//                    receiveItemId = getDetailId("t_wms_receive_item"
//                            ,new String[]{"doc_no","item_code_id","connect_doc"}
//                            ,new String[]{docNo,itemId,poDoc});
//                    LOGGER.info("【收料通知单同步定时任务】------------》receiveItemId："+receiveItemId +",itemId:"+itemId+",docNo"+docNo+",docId"+docId);
//                    if ("".equals(receiveItemId)){
//                        forType = 1;
//                        receiveItemId = GetUUid();
//                    }
                    
                }
                if (forType == 1 && StringUtils.isNotBlank(getDetailId("t_wms_receive_item","doc_no","item_code_id",docNo,itemId))) continue;
//                LOGGER.info("【收料通知单同步定时任务】------------》开始填充信息！！！！！");

                wmsReceiveItem.setId(receiveItemId);
                wmsReceiveItem.setDeptId(deptId);
                wmsReceiveItem.setCreateUser(createUser);
                wmsReceiveItem.setCreateTime(new Date());
                wmsReceiveItem.setDataAuth(dataAuth);
                wmsReceiveItem.setDocNo(docNo);
                wmsReceiveItem.setItemSeq(itemSeq);
                wmsReceiveItem.setPlanQty(new BigDecimal(String.valueOf(objects.get(4))));
                wmsReceiveItem.setStatus("1");
                wmsReceiveItem.setConnectDoc(poDoc);
                wmsReceiveItem.setReceiveDocId(docId);
                whId = "1e3bffaf-4d06-46be-9820-5f49b1f9219e";
                wmsReceiveItem.setWhId(whId);
                wmsReceiveItem.setItemCodeId(itemId);
                wmsReceiveItem.setDataVersion(new Long("0"));
                wmsReceiveItem.setPoDetailId(poDetailId);
                itemSeq = itemSeq.add(BigDecimal.ONE);
                if (forType == 1){
                    addWmsReceiveItems.add(wmsReceiveItem);
                }else {
                    upWmsReceiveItems.add(wmsReceiveItem);
                }
            }
            if (addWmsReceiveItems.size() > 0 ) ServiceFacade.getDaoSupport().insertBatch(addWmsReceiveItems);
            if (upWmsReceiveItems.size() > 0 ) ServiceFacade.getDaoSupport().updateBatch(upWmsReceiveItems);
        }catch (Exception e){
            LOGGER.error("【收料通知单同步定时任务】：收料通知单同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }
}