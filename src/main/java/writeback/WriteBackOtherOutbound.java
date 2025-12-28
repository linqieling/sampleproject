package writeback;

import com.google.gson.Gson;
import com.kingdee.bos.webapi.entity.RepoRet;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;
import sync.WriteBackPurchaseWarehousing;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author 苏航
 * 2024-12-05
 */
public class WriteBackOtherOutbound extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(WriteBackOtherOutbound.class);

    //表名
    final String tableName = "t_wms_outstock_doc";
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
        LOGGER.info("【其他出库单回写定时任务】：回写其他出库单开始-------------》start");
        getOtherOutbound("CKSQD003554");
        LOGGER.info("【其他出库单回写定时任务】：回写其他出库单结束-------------》end");
    }

    /**
     * 获取待回写的其他出库单
     * @param docNo
     */
    public void getOtherOutbound(String docNo) throws JobExecutionException {
        String sql;
        List<Map<String, Object>> list;
        if (StringUtils.isNotBlank(docNo)){
            sql = "\tSELECT t1.doc_no FROM t_wms_outstock_doc t1\n" +
                    "\tLEFT JOIN t_wms_outstock_item t2 on t1.id = t2.outstock_doc_id\n" +
                    "\tWHERE t1.doc_status = '3' AND t1.doc_type = 'DJ14' AND t2.erp_return_status != 1 AND t1.doc_no = ? \n" +
                    "\tGROUP BY t1.doc_no";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo});
        }else {
            sql = "\tSELECT t1.doc_no FROM t_wms_outstock_doc t1\n" +
                    "\tLEFT JOIN t_wms_outstock_item t2 on t1.id = t2.outstock_doc_id\n" +
                    "\tWHERE t1.doc_status = '3' AND t1.doc_type = 'DJ14' AND t2.erp_return_status is null\n" +
                    "\tGROUP BY t1.doc_no";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
        }
        for (Map<String, Object> map : list) {
            saveOtherOutboundToErp(map.get("DOC_NO").toString());
        }

    }

    /**
     * 更具入库单号获取需要回传给erp的信息
     * @param docNo 
     * @return
     */
    public List<Map<String, Object>> getUploadInfo(String docNo){
        String sql = "\tSELECT t1.doc_no,t2.handover_qty,t2.connect_doc,t3.ITEM_CODE,t3.ITEM_NAME,t3.UNIT,t4.area_sn\n" +
                "\tFROM t_wms_outstock_doc t1\n" +
                "\tLEFT JOIN t_wms_outstock_item t2 on t1.id = t2.outstock_doc_id\n" +
                "\tLEFT JOIN t_co_item t3 on t2.item_code_id = t3.ID\n" +
                "\tLEFT JOIN t_wms_area t4 on t4.id =  t2.wh_id\n" +
                "\tWHERE t1.doc_no = ?";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo});
    }


    /**
     * 保存其他出库单到erp
     * @param list
     */
    public void saveOtherOutboundToErp(String docNo) throws JobExecutionException {

//        String docNo = String.valueOf(map.get("doc_no"));
        List<Map<String, Object>> list = getUploadInfo(docNo);
        String fromId = "STK_OutStockApply";
        String keys = "FID,FEntity_FEntryID,FMaterialId.FNumber,FMaterialName";
        String filter = "FBillNo = '"+ docNo +"'";
        List<Map<String, Object>> erpList = getErpInfo(client, fromId, keys, filter);

        if (erpList.isEmpty()) { throw new JobExecutionException("查询ERP信息失败！请检查。"); }

        String fId = erpList.get(0).get("FID").toString();

        String json = "{\n" +
                "    \"NeedUpDateFields\": [],\n" +
                "    \"NeedReturnFields\": [],\n" +
                "    \"IsDeleteEntry\": \"true\",\n" +
                "    \"SubSystemId\": \"\",\n" +
                "    \"IsAutoSubmitAndAudit\": \"true\",\n" +
                "    \"IsVerifyBaseDataField\": \"false\",\n" +
                "    \"IsEntryBatchFill\": \"true\",\n" +
                "    \"ValidateFlag\": \"true\",\n" +
                "    \"NumberSearch\": \"true\",\n" +
                "    \"IsAutoAdjustField\": \"true\",\n" +
                "    \"InterationFlags\": \"\",\n" +
                "    \"IgnoreInterationFlag\": \"\",\n" +
                "    \"IsControlPrecision\": \"false\",\n" +
                "    \"ValidateRepeatJson\": \"false\",\n" +
                "    \"Model\": {\n" +
                "        \"FID\": \""+fId+"\",\n" +
                "        \"FEntity\": [";
        int index = 0;
        for (Map<String, Object> map : list) {
            String receiveNum = String.valueOf(map.get("RECEIVE_NUM"));
            if (StringUtils.isBlank(receiveNum)) continue;
            String itemCode = String.valueOf(map.get("ITEM_CODE"));
            //用物料编码找出对应的erp信息
            List<Map<String, Object>> erpMap = erpList.stream()
                    .filter(fMap -> itemCode.equals(fMap.get("FMaterialId.FNumber")))
                    .collect(Collectors.toList());
            String fEntryID = String.valueOf(erpMap.get(0).get("FEntity_FEntryID"));
            json += "            {\n" +
                    "                \"FEntryID\": \""+fEntryID+"\",\n" +
                    "                \"FQty\": "+receiveNum+"\n" +
                    "            }";
            if (index < list.size() -1) json+= ",";
            index++;
        }
        json += "        ]\n" +
                "    }\n" +
                "}";

        LOGGER.info("【回写其他出库通知单】 回写数量 json -------》"+json);
        //调用接口
        String resultJson;
        try {
            resultJson = client.save(fromId,json);
        } catch (Exception e) {
            throw new JobExecutionException(e.getMessage());
        }

        //用于记录结果
        Gson gson = new Gson();
        String msg = "";
        //对返回结果进行解析和校验
        RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
        if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
            msg = gson.toJson(repoRet.getResult());
            LOGGER.info("【回写其他出库通知单】 修改数量成功！接口返回结果: %s%n", msg);
            if (pushErpOrder(client,docNo,"OutStockApply-MisDelivery",fromId) == 1){
                updateStatus(docNo,"1","回写成功！");
            }else {
                updateStatus(docNo,"","修改数量成功，下推失败！");
            }
        } else {
            msg = gson.toJson(repoRet.getResult().getResponseStatus());
            LOGGER.info("【回写其他出库通知单】 修改数量失败！接口返回结果: " + msg);
            updateStatus(docNo,"",msg);
            throw new JobExecutionException("【回写其他出库通知单】 修改数量失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
        }
    }

    /**
     * 更新回传状态
     * @param docNo
     */
    public void updateStatus(String docNo,String status,String msg){
        String sql = "UPDATE t_wms_outstock_item set erp_return_status = ?,erp_return_msg = ? WHERE doc_no = ? ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {status,msg,docNo});
    }

}
