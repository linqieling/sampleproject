
package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import moredev.wmsinfo.retrievalmanagement.model.entity.SalesOrder;
import moredev.wmsinfo.retrievalmanagement.model.entity.SalesOrderDetail;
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
 * @author 林茄玲
 * 2025-11-24
 */
public class SyncSalesOrder extends SyncBase implements Job {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(SyncSalesOrder.class);

  //表名
  final String tableName = "T_SALES_ORDER";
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
    LOGGER.info("【销售订单同步定时任务】：同步销售订单开始-------------》start");
    getSalesOrder(1);
    //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
//    getSalesOrder(2); 
    LOGGER.info("【销售订单同步定时任务】：同步销售订单开始-------------》end");

  }

  public void getSalesOrder(int type) throws JobExecutionException {
    int pageIdx = 1;
    int pageSize = 10000;
    List<List<Object>> listInfo = new ArrayList<>();
    List<List<Object>> lists = null;
    try {
      do{
        int startPage = (pageIdx - 1) * pageSize;
        StringBuffer sbf = new StringBuffer();
        sbf.append("{ "); 
        sbf.append("\"FormId\":\"SAL_SaleOrder\",");
        sbf.append("\"FieldKeys\":\"FID,FBillNo,FDocumentStatus,FDate,FCustId.FNumber,FMODIFYDATE,FCREATEDATE,FBusinessType,FCloseStatus,FSaleDeptId.FNumber,FSalerId.FNumber,FBillTypeID.FNumber\",");
        if (1==type){
          String maxCreateTime = getMaxTime(tableName,"ERP_CREATE_TIME","ERP_CREATE_TIME");
//          sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' AND FDocumentStatus = 'C'\",");
          sbf.append("\"FilterString\": \"FCREATEDATE >= '2024-01-01 00:00:00' AND FDocumentStatus = 'C'\",");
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
        LOGGER.info("【销售订单同步定时任务】：返回主表列表-------------》"+lists);
        listInfo.addAll(lists);
        pageIdx++;
      }while (lists != null && lists.size() > 0);
      saveSalesOrder(listInfo,type);
    }catch (Exception e){
      LOGGER.info("【工单同步定时任务】：同步工单失败，失败报错："+ printError(e));
      throw new JobExecutionException(e.getMessage());
    }
  }

  /**
   * 保存销售订单
   * @param listInfo
   * @param type
   */
  public void saveSalesOrder(List<List<Object>> listInfo,int type) throws JobExecutionException {
    List<SalesOrder> salesOrders = new ArrayList<SalesOrder>();
    List<SalesOrderDetail> salesOrderDetails = new ArrayList<SalesOrderDetail>();
    SalesOrder salesOrder;
    for (List<Object> item : listInfo) {
      salesOrder = new SalesOrder();
      String salesDoc = String.valueOf(item.get(1));
      String saleId;
      if (type == 1 ){
        saleId = GetUUid();
      }else {
        saleId = getOldId(tableName,"sales_doc",salesDoc);
      }

      //新增时如果存在，则跳过
      if (type == 1 && StringUtils.isNotBlank(getOldId(tableName,"sales_doc",salesDoc))) continue;

      String status = String.valueOf(item.get(8));
      if (status.equals("A")){
        status = "1";
      }else if (status.equals("B")){
        status = "3";
      }
      //组装销售单信息
      salesOrder.setId(saleId);
      salesOrder.setDeptId(deptId);
      salesOrder.setCreateUser(createUser);
      salesOrder.setCreateTime(new Date());
      salesOrder.setDataAuth(dataAuth);
      salesOrder.setArrivalTime(parseDate(String.valueOf(item.get(3))));
      salesOrder.setOpenMan(createUser);
      salesOrder.setOpenTime(parseDate(String.valueOf(item.get(3))));
      salesOrder.setSalesDoc(salesDoc);
      salesOrder.setStatus(status);
      salesOrder.setCustomerId(getOldId("t_co_customer","cust_code",String.valueOf(item.get(4))));
      salesOrder.setDataAuth(dataAuth);
      salesOrder.setErpCreateTime(parseDate(String.valueOf(item.get(6))));
      salesOrder.setErpEditTime(parseDate(String.valueOf(item.get(5))));
      salesOrder.setErpDeptCode(String.valueOf(item.get(9)));
      salesOrder.setErpSalespersonId(String.valueOf(item.get(10)));
      salesOrder.setDocType(String.valueOf(item.get(11)));
      salesOrders.add(salesOrder);
      salesOrderDetails.addAll(getSalesOrderDetail(salesDoc,saleId,type));
    }
    if(type == 1){
      //批量保存
      ServiceFacade.getDaoSupport().insertBatch(salesOrders);
      ServiceFacade.getDaoSupport().insertBatch(salesOrderDetails);
    }else {
      //批量修改
      ServiceFacade.getDaoSupport().updateBatch(salesOrders);
      ServiceFacade.getDaoSupport().updateBatch(salesOrderDetails);
    }
  }

  /**
   * 获取销售详情信息
   * @param salesDoc
   * @param saleId
   * @param type
   * @return
   * @throws JobExecutionException
   */
  public  List<SalesOrderDetail> getSalesOrderDetail(String salesDoc, String saleId, int type) throws JobExecutionException {
    LOGGER.info("【销售订单同步定时任务】：销售单据编码-------------》"+salesDoc);
    List<SalesOrderDetail> salesOrderDetails = new ArrayList<SalesOrderDetail>();
    List<List<Object>> listInfo = new ArrayList<>();
    try {
      StringBuffer sbf = new StringBuffer();
      sbf.append("{ ");
      sbf.append("\"FormId\":\"SAL_SaleOrder\",");
      sbf.append("\"FieldKeys\":\"FBillNo,FMaterialId.FNumber,FQty,FDeliveryDate,FEntryNote,FBaseDeliQty,FBaseReturnQty,FPrice,FPriceUnitID.FNumber,FTaxPrice,FEntryTaxRate\",");
      sbf.append("\"FilterString\": \"FBillNo = '"+salesDoc+"'\",");
      sbf.append("\"OrderString\":\"FCREATEDATE\",");
      sbf.append("\"TopRowCount\":0,");
      sbf.append("\"StartRow\":0,");
      sbf.append("\"Limit\":10000,");
      sbf.append("\"SubSystemId\":\"\"");
      sbf.append(" }");
      //调用接口
      listInfo = client.executeBillQuery(sbf.toString());
      LOGGER.info("【销售订单同步定时任务】：返回列表-------------》"+listInfo);
      SalesOrderDetail salesOrderDetail;
      BigDecimal itemSeq = BigDecimal.ONE;
      for (List<Object> objects : listInfo) {
        salesOrderDetail = new SalesOrderDetail();
        String itemId = getOldId("t_co_item","item_code",String.valueOf(objects.get(1)));
        String detailId;
        if (type == 1 ){
          detailId = GetUUid();
        }else {
          detailId = getDetailId("t_sales_order_detail","sales_id","item_code_id",saleId,itemId);
        }
        salesOrderDetail.setId(detailId);
        salesOrderDetail.setDeptId(deptId);
        salesOrderDetail.setCreateUser(createUser);
        salesOrderDetail.setCreateTime(new Date());
        salesOrderDetail.setDataAuth(dataAuth);
        salesOrderDetail.setItemSeq(itemSeq);
        salesOrderDetail.setPlanNum(new BigDecimal(String.valueOf(objects.get(2))));
        salesOrderDetail.setSalesId(saleId);
        salesOrderDetail.setItemCodeId(itemId);
        salesOrderDetail.setDataVersion(new Long(0));
        salesOrderDetail.setDeliveryDate(parseDate(String.valueOf(objects.get(3))));
        salesOrderDetail.setErpPrice(new BigDecimal(String.valueOf(objects.get(7))));
        salesOrderDetail.setErpPriceUnit(String.valueOf(objects.get(8)));
        salesOrderDetail.setErpTaxPrice(new BigDecimal(String.valueOf(objects.get(9))));
        salesOrderDetail.setErpEntryTaxRate(new BigDecimal(String.valueOf(objects.get(10))));
        itemSeq = itemSeq.add(BigDecimal.ONE);
        salesOrderDetails.add(salesOrderDetail);
      }
    }catch (Exception e){
      LOGGER.error("【销售订单同步定时任务】：销售详情同步失败，失败报错："+ printError(e));
      throw new JobExecutionException(e.getMessage());
    }
    return salesOrderDetails;
  }



}
