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
        getOtherOutbound("");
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
                    "\tWHERE t1.doc_status = '3' AND t1.doc_type = 'DJ14' AND t2.erp_return_status is null AND t1.doc_no = ? \n" +
                    "\tGROUP BY t1.doc_no";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo});
        }else {
            sql = "\tSELECT t1.doc_no FROM t_wms_outstock_doc t1\n" +
                    "\tLEFT JOIN t_wms_outstock_item t2 on t1.id = t2.outstock_doc_id\n" +
                    "\tWHERE t1.doc_status = '3' AND t1.doc_type = 'DJ14' AND t2.erp_return_status is null\n" +
                    "\tGROUP BY t1.doc_no";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
        }
        saveOtherOutboundToErp(list);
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
     * 拼接传输erp的json
     * @param list
     * @return
     */
    public String getJson(List<Map<String, Object>> list){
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
                "        \"FID\": 0,\n" +
                "        \"FBillNo\": \""+list.get(0).get("DOC_NO")+"\",\n" +
                "        \"FBillTypeID\": {\n" +
                "            \"FNUMBER\": \"QTCKD06_SYS\"\n" +
                "        },\n" +
                "        \"FStockOrgId\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FPickOrgId\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FStockDirect\": \"GENERAL\",\n" +
                "        \"FDate\": \""+getCurrDateStr()+"\",\n" +
                "        \"FDeptId\": {\n" +
                "            \"FNumber\": \"22\"\n" +
                "        },\n" +
                "        \"FBizType\": \"0\",\n" +
                "        \"FOwnerTypeIdHead\": \"BD_OwnerOrg\",\n" +
                "        \"FOwnerIdHead\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FBaseCurrId\": {\n" +
                "            \"FNumber\": \"PRE001\"\n" +
                "        },\n" +
                "        \"F_PJTS_Assistant_qtr\": {\n" +
                "            \"FNumber\": \"14\"\n" +
                "        },\n" +
                "        \"FEntity\": [" ;
        int index = 0;
        for (Map<String, Object> map : list) {
            json+=  "{\n" +
                    "                \"FMaterialId\": {\n" +
                    "                    \"FNumber\": \""+map.get("ITEM_CODE")+"\"\n" +
                    "                },\n" +
                    "                \"FUnitID\": {\n" +
                    "                    \"FNumber\": \""+map.get("UNIT")+"\"\n" +
                    "                },\n" +
                    "                \"FQty\": "+map.get("HANDOVER_QTY")+",\n" +
                    "                \"FBaseUnitId\": {\n" +
                    "                    \"FNumber\": \""+map.get("UNIT")+"\"\n" +
                    "                },\n" +
                    "                \"FStockId\": {\n" +
                    "                    \"FNumber\": \""+map.get("AREA_SN")+"\"\n" +
                    "                },\n" +
                    "                \"FSrcBillTypeId\": \"\",\n" +
                    "                \"FOwnerTypeId\": \"BD_OwnerOrg\",\n" +
                    "                \"FSrcBillNo\": \"\",\n" +
                    "                \"FOwnerId\": {\n" +
                    "                    \"FNumber\": \"100\"\n" +
                    "                },\n" +
                    "                \"FStockStatusId\": {\n" +
                    "                    \"FNumber\": \"KCZT01_SYS\"\n" +
                    "                },\n" +
                    "                \"FKeeperTypeId\": \"BD_KeeperOrg\",\n" +
                    "                \"FDistribution\": false,\n" +
                    "                \"FKeeperId\": {\n" +
                    "                    \"FNumber\": \"100\"\n" +
                    "                },\n" +
                    "                \"FExtAuxUnitQty\": 0.0,\n" +
                    "                \"F_LXVA_Amount_re5\": 0.0\n" +
                    "            }";
            if (index < list.size()-1) json += ",";
            index++;
        }
        json += "        ]\n" +
                "    }\n" +
                "}";
        return json;
    }

    /**
     * 保存其他出库单到erp
     * @param list
     */
    public void saveOtherOutboundToErp(List<Map<String, Object>> list) throws JobExecutionException {
        for (Map<String, Object> map : list) {
            String docNo = String.valueOf(map.get("doc_no"));
            List<Map<String, Object>> uploadList = getUploadInfo(docNo);
            //请求参数，要求为json字符串
            String jsonData = getJson(uploadList);
            LOGGER.info("【其他出库单回写】 json字符传------------>"+jsonData);
            try {
                //业务对象标识
                String formId = "STK_MisDelivery";
                //调用接口
                String resultJson = client.save(formId, jsonData);
                //用于记录结果
                Gson gson = new Gson();
                //对返回结果进行解析和校验
                RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
                if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
                    updateStatus(docNo,"1","回写成功！");
                    LOGGER.info("【其他出库单回写】 回写erp成功：---------》"+gson.toJson(repoRet.getResult()));
                } else {
                    updateStatus(docNo,null,gson.toJson(repoRet.getResult().getResponseStatus()));
                    LOGGER.info("【其他出库单回写】 回写erp失败：---------》"+gson.toJson(repoRet.getResult().getResponseStatus()));
                }
            } catch (Exception e) {
                LOGGER.error("【其他出库单回写】 回写erp异常！---------》"+e.getMessage());
                throw new JobExecutionException(e.getMessage());
            }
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
