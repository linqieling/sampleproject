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
 * 2024-12-04
 */
public class WriteBackProductionRequisition extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(WriteBackProductionRequisition.class);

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
        LOGGER.info("【生产领料单回写定时任务】：回写采购入库单开始-------------》start");
        getReceiveMateriel("SBKF20241115008");
        LOGGER.info("【生产领料单回写定时任务】：回写采购入库单结束-------------》end");
    }

    /**
     * 获取待回写的生产领料单
     * @param docNo
     */
    public void getReceiveMateriel(String docNo) throws JobExecutionException {
        String sql;
        if (StringUtils.isNotBlank(docNo)){
            uploadQtyToErp(docNo);
        }else {
            sql = "\tSELECT t1.doc_no FROM t_wms_outstock_doc t1\n" +
                    "\tLEFT JOIN t_wms_outstock_item t2 on t1.id = t2.outstock_doc_id\n" +
                    "\tWHERE t1.doc_status = '3' AND t1.doc_type = 'DJ11' AND t2.erp_return_status is null\n" +
                    "\tGROUP BY t1.doc_no";
            List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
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
        String sql = "\tSELECT t2.item_code,t1.handover_qty receive_num FROM t_wms_outstock_item t1\n" +
                "\tLEFT JOIN t_co_item t2 on t1.item_code_id = t2.id\n" +
                "\tWHERE t1.doc_no = ? AND t1.handover_qty > 0";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo});
    }

    /**
     * 回写数量到erp
     * @param docNo
     */
    public void uploadQtyToErp(String docNo) throws JobExecutionException {
        List<Map<String, Object>> list = getUploadInfo(docNo);
        String fromId = "PRD_PickMtrl";
        String keys = "FID,FEntity_FEntryID,FMaterialId.FNumber,FMaterialName";
        String filter = "FBillNo = '"+docNo+"'";
        List<Map<String, Object>> erpList = getErpInfo(client,fromId,keys,filter);
        String fId = String.valueOf(erpList.get(0).get("FID"));
        String json = "{\n" +
                "    \"NeedUpDateFields\": [\n" +
                "        \"FActualQty\"\n" +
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
                    "                \"FActualQty\": "+receiveNum+"\n" +
                    "            }";
            if (index < list.size() -1) json+= ",";
            index++;
        }
        json += "        ]\n" +
                "    }\n" +
                "}";

        LOGGER.info("【回写生产领料单】 回写数量 json -------》"+json);
        //业务对象标识
        String formId = "PRD_PickMtrl";
        //调用接口
        String resultJson;
        try {
            resultJson = client.save(formId,json);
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
            LOGGER.info("【回写生产领料单】 修改数量成功！接口返回结果: %s%n", msg);
            updateStatus(docNo,"1","回写成功！");
        } else {
            msg = gson.toJson(repoRet.getResult().getResponseStatus());
            LOGGER.info("【回写生产领料单】 修改数量失败！接口返回结果: " + msg);
            updateStatus(docNo,"",msg);
            throw new JobExecutionException("【回写生产领料单】 修改数量失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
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