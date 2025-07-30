package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author 苏航
 * 2024-11-21
 */
public class SyncPurchaseOrder extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncPurchaseOrder.class);

    //表名
    final String tableName = "T_WMS_PO_INFO";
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
        LOGGER.info("【采购订单同步定时任务】：同步采购订单开始-------------》start");
        getPurchaseOrder(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getSupplier(2);
        LOGGER.info("【采购订单同步定时任务】：同步采购订单结束-------------》end");
    }

    /**
     * 获取采购订单
     * @param type（1，新增，2，修改）
     */
    public void getPurchaseOrder(int type) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"PUR_PurchaseOrder\",");
                sbf.append("\"FieldKeys\":\"FID,FBillNo,FDocumentStatus,FDate,FSupplierId.FNumber,FMODIFYDATE,FCREATEDATE,FBusinessType,FCloseStatus,FPurchaseDeptId.FNumber,FPurchaserId.FNumber\",");
                if (1==type){
                    String maxCreateTime = getMaxTime(tableName,"ERP_CREATE_TIME","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' AND FDocumentStatus = 'C'\",");
                }else{
                    String maxEditTime = getMaxTime(tableName,"ERP_EDIT_TIME","ERP_EDIT_TIME");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+maxEditTime+"' AND FDocumentStatus = 'C'\",");
                }
                //sbf.append("\"FilterString\": \"FBillNo >= 'CGDD20250629001' \",");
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
            savePurchaseOrder(listInfo,type);
        }catch (Exception e){
            LOGGER.error("【采购订单同步定时任务】：采购订单同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存采购订单
     * @param listInfo
     * @param type
     */
    public void savePurchaseOrder(List<List<Object>> listInfo,int type) throws JobExecutionException {
        List<PurchaseOrder> purchaseOrders = new ArrayList<PurchaseOrder>();
        List<PurchaseOrderDetail> purchaseOrderDetails = new ArrayList<PurchaseOrderDetail>();
        PurchaseOrder purchaseOrder;
        for (List<Object> item : listInfo) {
            purchaseOrder = new PurchaseOrder();
            String poDoc = String.valueOf(item.get(1));
            String poId;
            if (type == 1 ){
                poId = GetUUid();
            }else {
                poId = getOldId(tableName,"po_doc",poDoc);
            }

            //新增时如果存在，则跳过
            if (type == 1 && StringUtils.isNotBlank(getOldId(tableName,"po_doc",poDoc))) continue;

            String status = String.valueOf(item.get(8));
            if (status.equals("A")){
                status = "1";
            }else if (status.equals("B")){
                status = "3";
            }
            //组装采购单信息
            purchaseOrder.setId(poId);
            purchaseOrder.setDeptId(deptId);
            purchaseOrder.setCreateUser(createUser);
            purchaseOrder.setCreateTime(new Date());
            purchaseOrder.setDataAuth(dataAuth);
            purchaseOrder.setArrivalTime(parseDate(String.valueOf(item.get(3))));
            purchaseOrder.setOpenMan(createUser);
            purchaseOrder.setOpenTime(parseDate(String.valueOf(item.get(3))));
            purchaseOrder.setPoDoc(poDoc);
            purchaseOrder.setStatus(status);
            purchaseOrder.setSupplierId(getOldId("t_co_supplier","supplier_code",String.valueOf(item.get(4))));
            purchaseOrder.setDataAuth(dataAuth);
            purchaseOrder.setErpCreateTime(parseDate(String.valueOf(item.get(6))));
            purchaseOrder.setErpEditTime(parseDate(String.valueOf(item.get(5))));
            purchaseOrder.setErpDeptCode(String.valueOf(item.get(9)));
            purchaseOrder.setErpPurchaserId(String.valueOf(item.get(10)));
            purchaseOrders.add(purchaseOrder);
            purchaseOrderDetails.addAll(getPurchaseDetail(poDoc,poId,type));
        }
        if(type == 1){
            //批量保存
            ServiceFacade.getDaoSupport().insertBatch(purchaseOrders);
            ServiceFacade.getDaoSupport().insertBatch(purchaseOrderDetails);
        }else {
            //批量修改
            ServiceFacade.getDaoSupport().updateBatch(purchaseOrders);
            ServiceFacade.getDaoSupport().updateBatch(purchaseOrderDetails);
        }
    }

    /**
     * 获取采购详情信息
     * @param poDoc
     * @param poId
     * @param type
     * @return
     * @throws JobExecutionException
     */
    public  List<PurchaseOrderDetail> getPurchaseDetail(String poDoc,String poId,int type) throws JobExecutionException {
        List<PurchaseOrderDetail> purchaseOrderDetails = new ArrayList<PurchaseOrderDetail>();
        List<List<Object>> listInfo = new ArrayList<>();
        try {
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"PUR_PurchaseOrder\",");
            sbf.append("\"FieldKeys\":\"FBillNo,FMaterialId.FNumber,FQty,FDeliveryDate,FEntryNote,FBASERECEIVEQTY,FBASEMRBQTY,FPrice,FPriceUnitID.FNumber,FTaxPrice,FEntryTaxRate\",");
            sbf.append("\"FilterString\": \"FBillNo = '"+poDoc+"'\",");
            sbf.append("\"OrderString\":\"FCREATEDATE\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":0,");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            //调用接口
            listInfo = client.executeBillQuery(sbf.toString());
            PurchaseOrderDetail purchaseOrderDetail;
            BigDecimal itemSeq = BigDecimal.ONE;
            for (List<Object> objects : listInfo) {
                purchaseOrderDetail = new PurchaseOrderDetail();
                String itemId = getOldId("t_co_item","item_code",String.valueOf(objects.get(1)));
                String detailId;
                if (type == 1 ){
                    detailId = GetUUid();
                }else {
                    detailId = getDetailId("t_wms_po_detail","po_id","item_code_id",poId,itemId);
                }
                purchaseOrderDetail.setId(detailId);
                purchaseOrderDetail.setDeptId(deptId);
                purchaseOrderDetail.setCreateUser(createUser);
                purchaseOrderDetail.setCreateTime(new Date());
                purchaseOrderDetail.setDataAuth(dataAuth);
                purchaseOrderDetail.setItemSeq(itemSeq);
                purchaseOrderDetail.setPlanNum(new BigDecimal(String.valueOf(objects.get(2))));
                purchaseOrderDetail.setPoId(poId);
                purchaseOrderDetail.setItemCodeId(itemId);
                purchaseOrderDetail.setDataVersion(new Long(0));
                purchaseOrderDetail.setDeliveryDate(parseDate(String.valueOf(objects.get(3))));
                purchaseOrderDetail.setErpPrice(new BigDecimal(String.valueOf(objects.get(7))));
                purchaseOrderDetail.setErpPriceUnit(String.valueOf(objects.get(8)));
                purchaseOrderDetail.setErpTaxPrice(new BigDecimal(String.valueOf(objects.get(9))));
                purchaseOrderDetail.setErpEntryTaxRate(new BigDecimal(String.valueOf(objects.get(10))));
                itemSeq = itemSeq.add(BigDecimal.ONE);
                purchaseOrderDetails.add(purchaseOrderDetail);
            }
        }catch (Exception e){
            LOGGER.error("【采购订单同步定时任务】：采购详情同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
        return purchaseOrderDetails;
    }
}
