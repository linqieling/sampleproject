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

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author 苏航
 * 2024-12-02
 *
 */
public class WriteBackPurchaseWarehousing extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(WriteBackPurchaseWarehousing.class);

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
        LOGGER.info("【收料通知单回写定时任务】：回写收料通知单开始-------------》start");
        getPurchaseWarehousing("CGSL2025121711");
//        getPurchaseWarehousing("CGSL2024120303");
//        pushPurchaseWarehousing("CGSL2024120303");        
        LOGGER.info("【收料通知单回写定时任务】：回写收料通知单结束-------------》end");
    }

    /**
     * 获取待回写的收料通知单
     * @param docNo
     */
    public void getPurchaseWarehousing(String docNo) throws JobExecutionException {
        String sql;
        List<Map<String, Object>> list;
        if (StringUtils.isNotBlank(docNo)){
            LOGGER.info("【收料通知单回写定时任务】：指定入库单号-------------》docNo:"+docNo);
            uploadQtyToErp(docNo);
        }else {
            LOGGER.info("【收料通知单回写定时任务】：未指定入库单号查询全部-------------》");
            sql = "\tSELECT t1.doc_no FROM t_wms_receive_doc t1\n" +
                    "\tLEFT JOIN t_wms_receive_item t2 on t1.id = t2.receive_doc_id\n" +
                    "\tWHERE t1.doc_status  = '3' AND t1.doc_type = 'DJ02' AND t2.erp_receive_return_status is NULL \n" +
                    "\tGROUP BY t1.doc_no ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
            LOGGER.info("【收料通知单回写定时任务】：回传单号列表-------------》"+list);
            for (Map<String, Object> map : list) {
                uploadQtyToErp(map.get("DOC_NO").toString());
            }
        }
    }

    /**
     * 获取需要上传的信息
     * @param docNo
     * @return
     */
    public List<Map<String, Object>> getUploadInfo(String docNo){
        String sql = "\tSELECT t2.item_code,t1.handover_qty receive_num FROM t_wms_receive_item t1\n" +
                "\tLEFT JOIN t_co_item t2 on t1.item_code_id = t2.id\n" +
                "\tWHERE t1.doc_no = ?";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo});
    }

    /**
     * 回写数量到erp
     * @param docNo
     */
    public void uploadQtyToErp(String docNo) throws JobExecutionException {
        List<Map<String, Object>> list = getUploadInfo(docNo);
        String fromId = "PUR_ReceiveBill";
        String keys = "FID,FBillNo,FDetailEntity_FEntryID,FMaterialId.FNumber,FActReceiveQty";
        String filter = "FBillNo = '"+docNo+"'";
        List<Map<String, Object>> erpList = getErpInfo(client,fromId,keys,filter);
        String fId = String.valueOf(erpList.get(0).get("FID"));
        String json = "{\n" +
                "    \"NeedUpDateFields\": [\n" +
                "        \"FActReceiveQty\"\n" +
                "    ],\n" +
                "    \"NeedReturnFields\": [],\n" +
                "    \"IsAutoSubmitAndAudit\": \"true\",\n" +
                "    \"IsDeleteEntry\": \"true\",\n" +
                "    \"SubSystemId\": \"\",\n" +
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
                "        \"FDetailEntity\": [";
        int index = 0;
        for (Map<String, Object> map : list) {
            String receiveNum = String.valueOf(map.get("RECEIVE_NUM"));
            if (StringUtils.isBlank(receiveNum)) continue;
            String itemCode = String.valueOf(map.get("ITEM_CODE"));
            //用物料编码找出对应的erp信息
            List<Map<String, Object>> erpMap = erpList.stream()
                    .filter(fMap -> itemCode.equals(fMap.get("FMaterialId.FNumber")))
                    .collect(Collectors.toList());
            String fEntryID = String.valueOf(erpMap.get(0).get("FDetailEntity_FEntryID"));
            json += "            {\n" +
                    "                \"FEntryID\": \""+fEntryID+"\",\n" +
                    "                \"FActReceiveQty\": "+receiveNum+"\n" +
                    "            }";
            if (index < list.size() -1) json+= ",";
            index++;
        }
        json += "        ]\n" +
                "    }\n" +
                "}";

        LOGGER.info("【回写收料通知单】 回写数量 json -------》"+json);
        //业务对象标识
        String formId = "PUR_ReceiveBill";
        //调用接口
        String resultJson = null;
        try {
            resultJson = client.save(formId,json);
        } catch (Exception e) {
            throw new JobExecutionException(e.getMessage());
        }
        //用于记录结果
        Gson gson = new Gson();
        //对返回结果进行解析和校验
        RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
        if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
            LOGGER.info("【回写收料通知单】 修改数量成功！接口返回结果: %s%n", gson.toJson(repoRet.getResult()));
        } else {
            LOGGER.info("【回写收料通知单】 修改数量失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
            throw new JobExecutionException("【回写收料通知单】 修改数量失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
        }
        //修改完数量后调用下推
        pushPurchaseWarehousing(docNo);
    }

    /**
     * 下推采购订单
     * @param docNo
     */
    public void pushPurchaseWarehousing(String docNo) throws JobExecutionException {
        String jsonData = "{\"Ids\":\"\",\"Numbers\":[\""+docNo+"\"],\"EntryIds\":\"\",\"RuleId\":\"PUR_ReceiveBill-STK_InStock\",\"TargetBillTypeId\":\"\",\"TargetOrgId\":0,\"TargetFormId\":\"\",\"IsEnableDefaultRule\":\"false\",\"IsDraftWhenSaveFail\":\"false\",\"CustomParams\":{}}";
        try{
            LOGGER.info("【回写收料通知单】 下推成功json----------->"+jsonData);
            //业务对象标识
            String formId = "PUR_ReceiveBill";
            //调用接口
            String resultJson = client.push(formId,jsonData);
            //用于记录结果
            Gson gson = new Gson();
            //对返回结果进行解析和校验
            String msg = "";
            RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
            if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
                msg = gson.toJson(repoRet.getResult());
                updateStatus(docNo,"1","回写成功！");
                LOGGER.info("【回写收料通知单】 下推成功！接口返回结果: %s%n", msg);
            } else {
                msg = gson.toJson(repoRet.getResult().getResponseStatus());
                updateStatus(docNo,"",msg);
                LOGGER.info("【回写收料通知单】 下推失败！接口返回结果: " + msg);
                throw new JobExecutionException("【回写收料通知单】 下推失败！接口返回结果: " + msg);
            }
        } catch (Exception e) {
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 更新回传状态
     * @param docNo
     */
    public void updateStatus(String docNo,String status,String msg){
        String sql = "UPDATE t_wms_receive_item set erp_receive_return_status = ?,erp_return_msg = ? WHERE doc_no = ? ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {status,msg,docNo});
    }
}
