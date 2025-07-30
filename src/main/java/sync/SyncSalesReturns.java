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
import java.util.*;


/**
 *
 * @author 苏航
 * 2024-11-27
 */
public class SyncSalesReturns extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncSalesReturns.class);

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
        LOGGER.info("【销售退货通知单同步定时任务】：同步销售退货通知单开始-------------》start");
        getSalesReturns(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getSalesDelivery(2);
        LOGGER.info("【销售退货通知单同步定时任务】：同步销售退货通知单结束-------------》end");
    }

    /**
     * 获取销售退货通知单信息
     * @param type
     */
    public void getSalesReturns(int type)throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"SAL_RETURNNOTICE\",");
                sbf.append("\"FieldKeys\":\"FID,FBillNo,FDocumentStatus,FRetcustId.FNumber,FDeliveryDate,FCreateDate,FModifyDate\",");
                if (1==type){
                    String maxCreateTime = getMaxTimeWhereAnd(tableName,"ERP_CREATE_TIME","DOC_TYPE","DJ04","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' \",");
                }else{
                    String maxEditTime = getMaxTimeWhereAnd(tableName,"ERP_EDIT_TIME","DOC_TYPE","DJ04","ERP_EDIT_TIME");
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
            saveSalesReturns(listInfo,type);
        }catch (Exception e){
            LOGGER.info("【销售退货通知单同步定时任务】：同步销售退货通知单失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存销售退货通知单
     * @param listInfo
     * @param type
     */
    public void saveSalesReturns(List<List<Object>> listInfo,int type) throws JobExecutionException {
        List<WmsReceiveDoc> addList = new ArrayList<WmsReceiveDoc>();
        List<WmsReceiveDoc> upList = new ArrayList<WmsReceiveDoc>();
        WmsReceiveDoc wmsReceiveDoc;
        for (List<Object> receiveDoc : listInfo) {
            int forType = type;
            String docId;
            String docNo = String.valueOf(receiveDoc.get(1));
            String custId = getOldId("T_CO_CUSTOMER","cust_code",String.valueOf(receiveDoc.get(3)));
            wmsReceiveDoc = new WmsReceiveDoc();
            if (forType == 1){
                docId = GetUUid();
                wmsReceiveDoc.setDocStatus("1");
            }else {
                docId = getOldId(tableName,"doc_no",docNo);
                if (StringUtils.isBlank(docId)){
                    docId = GetUUid();
                    forType = 1;
                }
            }

            //新增时如果存在，则跳过
            if (forType == 1 && StringUtils.isNotBlank(getOldId(tableName,"doc_no",docNo))) continue;

            wmsReceiveDoc.setId(docId);
            wmsReceiveDoc.setDeptId(deptId);
            wmsReceiveDoc.setCreateUser(createUser);
            wmsReceiveDoc.setCreateTime(new Date());
            wmsReceiveDoc.setDataAuth(dataAuth);
            wmsReceiveDoc.setDocNo(docNo);
            wmsReceiveDoc.setDocType("DJ04");
            wmsReceiveDoc.setPlanReceiveDate(parseDate(String.valueOf(receiveDoc.get(4))));
            wmsReceiveDoc.setIsUploadErp("N");
            wmsReceiveDoc.setDocSource("5");
            wmsReceiveDoc.setCustId(custId);
            wmsReceiveDoc.setDataVersion(new Long("0"));
            wmsReceiveDoc.setErpCreateTime(parseDate(String.valueOf(receiveDoc.get(5))));
            wmsReceiveDoc.setErpEditTime(parseDate(String.valueOf(receiveDoc.get(6))));
            if (forType ==1){
                addList.add(wmsReceiveDoc);
            }else {
                upList.add(wmsReceiveDoc);
            }
            getSalesReturnsItem(forType,docId,docNo,custId);
        }
        //批量保存
        if (addList.size() > 0) ServiceFacade.getDaoSupport().insertBatch(addList);
        //批量修改
        if (upList.size() > 0) ServiceFacade.getDaoSupport().updateBatch(upList);
    }

    /**
     * 获取销售退货通知单
     * @param type
     * @param docId
     * @param docNo
     * @return
     * @throws JobExecutionException
     */
    public void getSalesReturnsItem(int type,String docId,String docNo,String custId) throws JobExecutionException {
        List<WmsReceiveItem> addList = new ArrayList<WmsReceiveItem>();
        List<WmsReceiveItem> upList = new ArrayList<WmsReceiveItem>();

        List<List<Object>> listInfo = new ArrayList<>();
        try {
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"SAL_RETURNNOTICE\",");
            sbf.append("\"FieldKeys\":\"FMaterialId.FNumber,FMaterialName,FUnitId.FName,FStockID.FNumber,FOrderNo,FQty\",");
            sbf.append("\"FilterString\": \"FBillNo = '"+docNo+"'\",");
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
            for (List<Object> objects : listInfo) {
                int forType = type;
                wmsReceiveItem = new WmsReceiveItem();
                String itemId = getOldId("t_co_item","item_code",String.valueOf(objects.get(0)));
                String srcDoc = String.valueOf(objects.get(4));
                String whId = getOldId("T_WMS_AREA","area_sn",String.valueOf(objects.get(3)));
                String receiveItemId;
                if (forType == 1 ){
                    receiveItemId = GetUUid();
                    wmsReceiveItem.setStatus("1");
                }else {
                    receiveItemId = getDetailId("t_wms_receive_item","doc_no","item_code_id",docNo,itemId);
                    if (StringUtils.isBlank(receiveItemId)){
                        receiveItemId = GetUUid();
                        forType = 1;
                    }
                }

                if (forType == 1 && StringUtils.isNotBlank(getDetailId("t_wms_receive_item","doc_no","item_code_id",docNo,itemId))) continue;

                wmsReceiveItem.setId(receiveItemId);
                wmsReceiveItem.setDeptId(deptId);
                wmsReceiveItem.setCreateUser(createUser);
                wmsReceiveItem.setCreateTime(new Date());
                wmsReceiveItem.setDataAuth(dataAuth);
                wmsReceiveItem.setDocNo(docNo);
                wmsReceiveItem.setItemSeq(itemSeq);
                wmsReceiveItem.setPlanQty(new BigDecimal(String.valueOf(objects.get(5))));
                wmsReceiveItem.setConnectDoc(srcDoc);
                wmsReceiveItem.setReceiveDocId(docId);
                wmsReceiveItem.setWhId(whId);
                wmsReceiveItem.setItemCodeId(itemId);
                wmsReceiveItem.setModelCodeId(getBomIdByCreateTime(itemId,""));
                wmsReceiveItem.setCustId(custId);
                wmsReceiveItem.setDataVersion(new Long("0"));
                itemSeq = itemSeq.add(BigDecimal.ONE);
                if (forType == 1){
                    addList.add(wmsReceiveItem);
                }else {
                    upList.add(wmsReceiveItem);
                }
            }
            //批量保存
            if (addList.size() > 0)ServiceFacade.getDaoSupport().insertBatch(addList);
            //批量修改
            if (upList.size() > 0)ServiceFacade.getDaoSupport().updateBatch(upList);
        }catch (Exception e){
            LOGGER.error("【销售退货通知单同步定时任务】：销售退货通知单同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 获取最新的bomid
     * @param itemId
     * @param modelVer
     * @return
     */
    public String getBomIdByCreateTime(String itemId,String modelVer){
        String sql = "SELECT id FROM t_co_bom WHERE item_code_id = ? ORDER BY erp_create_time desc LIMIT 1";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemId});
        if (null != list && list.size() > 0){
            return list.get(0).get("id").toString();
        }
        return "";
    }

    /**
     * 获取erp入库单号
     * @param docNo
     * @return
     */
    public String getErpReceiveDocNo(String docNo) throws JobExecutionException {
        Map<String,Object> resMap = new HashMap<>();
        //请求参数，要求为json字符串
        StringBuffer sbf = new StringBuffer();
        sbf.append("{ ");
        sbf.append("\"FormId\":\"SAL_RETURNNOTICE\",");
        sbf.append("\"FieldKeys\":\"FID,FBillNo,FOrderNo\",");
        sbf.append("\"FilterString\": \"FBillNo = '"+docNo+"'\",");
        sbf.append("\"OrderString\":\"\",");
        sbf.append("\"TopRowCount\":0,");
        sbf.append("\"StartRow\":0,");
        sbf.append("\"Limit\":10000,");
        sbf.append("\"SubSystemId\":\"\"");
        sbf.append(" }");
        try {
            //调用接口
            List<List<Object>> lists = client.executeBillQuery(sbf.toString());
            if (null!=lists && lists.size() > 0 ) {
//                resMap.put("id",lists.get(0).get(0));
//                resMap.put("status",lists.get(0).get(2));
                return lists.get(0).get(2).toString();
            }
        } catch (Exception e) {
            LOGGER.error("【销售退货通知单同步定时任务】：获取erp出库单号报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
        return "";
    }

}
