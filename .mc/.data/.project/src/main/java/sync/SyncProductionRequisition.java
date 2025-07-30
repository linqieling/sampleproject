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
import java.util.Map;

/**
 *
 * @author 苏航
 * 2024-12-04
 */
public class SyncProductionRequisition extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncProductionRequisition.class);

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
        LOGGER.info("【生产领料单同步定时任务】：同步生产领料单开始-------------》start");
        getProductionRequisition(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getPurchasedReturnMaterials(2);
        LOGGER.info("【生产领料单同步定时任务】：同步生产领料单结束-------------》end");
    }

    /**
     * 获取生产领料单信息
     * @param type
     */
    public void getProductionRequisition(int type)throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"PRD_PickMtrl\",");
                sbf.append("\"FieldKeys\":\"FID,FBillNo,FDocumentStatus,FDate,FCreateDate,FModifyDate\",");
                if (1==type){
                    String maxCreateTime = getMaxTimeWhereAnd(tableName,"ERP_CREATE_TIME","DOC_TYPE","DJ11","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' \",");
                }else{
                    String maxEditTime = getMaxTimeWhereAnd(tableName,"ERP_EDIT_TIME","DOC_TYPE","DJ11","ERP_EDIT_TIME");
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
            saveProductionRequisition(listInfo,type);
        }catch (Exception e){
            LOGGER.info("【生产领料单同步定时任务】：同步生产领料单失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存生产领料单
     * @param listInfo
     * @param type
     */
    public void saveProductionRequisition(List<List<Object>> listInfo,int type) throws JobExecutionException {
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

            //生产车间
            String areaSn = "TS_001";


            wmsOutstockDoc.setId(docId);
            wmsOutstockDoc.setDeptId(deptId);
            wmsOutstockDoc.setCreateUser(createUser);
            wmsOutstockDoc.setCreateTime(new Date());
            wmsOutstockDoc.setDataAuth(dataAuth);
            wmsOutstockDoc.setDocNo(docNo);
            wmsOutstockDoc.setDocType("DJ11");
            wmsOutstockDoc.setPlanOutstockDate(parseDate(String.valueOf(receiveDoc.get(3))));
            wmsOutstockDoc.setIsUrgent("N");
            wmsOutstockDoc.setIsUploadErp("N");
            wmsOutstockDoc.setAreaSn(areaSn);
//            wmsOutstockDoc.setSupplierId(getOldId("T_CO_SUPPLIER","supplier_code",String.valueOf(receiveDoc.get(3))));
            wmsOutstockDoc.setDataVersion(new Long("0"));
            wmsOutstockDoc.setErpCreateTime(parseDate(String.valueOf(receiveDoc.get(4))));
            wmsOutstockDoc.setErpEditTime(parseDate(String.valueOf(receiveDoc.get(5))));
            if (forType == 1){
                addList.add(wmsOutstockDoc);
            }else{
                upList.add(wmsOutstockDoc);
            }
            getProductionRequisitionItem(forType,docId,docNo);
        }
        //批量保存
        if(addList.size() > 0) ServiceFacade.getDaoSupport().insertBatch(addList);
        //批量修改
        if (upList.size() > 0) ServiceFacade.getDaoSupport().updateBatch(upList);
    }

    /**
     * 获取生产领料单
     * @param type
     * @param docId
     * @param docNo
     * @return
     * @throws JobExecutionException
     */
    public void getProductionRequisitionItem(int type,String docId,String docNo) throws JobExecutionException {
        List<WmsOutstockItem> addList = new ArrayList<WmsOutstockItem>();
        List<WmsOutstockItem> upList = new ArrayList<WmsOutstockItem>();
        List<List<Object>> listInfo = new ArrayList<>();
        try {
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"PRD_PickMtrl\",");
            sbf.append("\"FieldKeys\":\"FMaterialId.FNumber,FMaterialName,FUnitId.FName,FStockID.FName,FSTOCKID.FNumber,FMoBillNo,FAppQty\",");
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
                String projectNo = String.valueOf(objects.get(5));
                String whId = getOldId("T_WMS_AREA","area_sn",String.valueOf(objects.get(4)));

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
                wmsOutstockItem.setConnectDoc(projectNo);
                wmsOutstockItem.setPlanQty(new BigDecimal(String.valueOf(objects.get(6))));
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
            LOGGER.error("【生产领料单同步定时任务】：生产领料单同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }


}