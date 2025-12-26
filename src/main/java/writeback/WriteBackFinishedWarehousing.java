package writeback;

import com.google.gson.Gson;
import com.kingdee.bos.webapi.entity.RepoRet;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.util.List;
import java.util.Map;

public class WriteBackFinishedWarehousing extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(WriteBackFinishedWarehousing.class);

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
        LOGGER.info("【完工入库单回写定时任务】：回写完工入库单开始-------------》start");
        //指定单号传入工单号
        getProductionReturn("");
   
        LOGGER.info("【完工入库单回写定时任务】：回写完工入库单结束-------------》end");
    }

    /**
     * 获取待回写的完工入库单
     * @param docNo
     */
    public void getProductionReturn(String docNo) throws JobExecutionException {
        LOGGER.info("erp回写完工入库单111111111111111111111111111111111-------------》start" + docNo);
        try{
            String sql = "SELECT\n" +
                    "  t3.id,\n" +
                    "  t3.project_no,\n" +
                    "  t5.item_code,\n" +
                    "\tt5.unit,\n" +
                    "\tt3.plan_qty,\n" +
                    "\tSUM(t1.receive_qty) receive_qty\n" +
                    "FROM\n" +
                    "\tt_wms_receive_item t1\n" +
                    "\tLEFT JOIN t_wms_receive_doc t6 on t6.id = t1.receive_doc_id\n" +
                    "\tLEFT JOIN t_pm_mo_base t2 on t1.connect_doc = t2.mo_number\n" +
                    "\tLEFT JOIN t_pm_project_base t3 on t2.project_id = t3.id\n" +
                    "\tLEFT JOIN t_co_bom t4 on t3.model_code_id = t4.id\n" +
                    "\tLEFT JOIN t_co_item t5 on t4.item_code_id = t5.id\n" +
                    "WHERE t1.status = '3' "
                    + "AND (t1.erp_receive_return_status != '3' OR t1.erp_receive_return_status IS NULL) ";
            //if (StringUtils.isNotBlank(docNo)) {

            //sql += " AND t3.project_no = '" + docNo + "' ";
            // sql += " AND t3.project_no IN ( " +
            //  "'EPB20251201034' " +
            //  ")";
            //}
            sql += " AND t6.close_time > '2025-12-25'  ";
            sql += " AND t3.ID IS NOT NULL  ";
            sql += " GROUP BY t3.id,t3.project_no,t5.item_code,t5.unit,t3.plan_qty ";
            List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
            for (Map<String, Object> map : list) {
                pushSCRK(map);
            }
        }catch (Exception e){
            LOGGER.error("【完工入库单回写定时任务】：回写失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }


    public void pushSCRK(Map<String, Object> params) throws JobExecutionException {
        String fromId = "PRD_MO";
        String keys = "FID,FTreeEntity_FEntryId,FBillNo,FWorkShopID.FNumber,FWorkShopID.FName,FMaterialId.FNumber,FTreeEntity_FSeq";
        String filter = "FBillNo = '"+params.get("project_no")+"' AND FMaterialId.FNumber = '"+params.get("item_code")+"' ";
        List<Map<String, Object>> erpList = getErpInfo(client,fromId,keys,filter);
        if (erpList.isEmpty()) throw new JobExecutionException("查询ERP信息失败！请检查。");
        String fId = String.valueOf(erpList.get(0).get("FID"));
        String entryId = String.valueOf(erpList.get(0).get("FTreeEntity_FEntryId"));
        String workNumber = String.valueOf(erpList.get(0).get("FWorkShopID.FNumber"));
        String workName = String.valueOf(erpList.get(0).get("FWorkShopID.FName"));
        String fSeq = String.valueOf(erpList.get(0).get("FTreeEntity_FSeq"));
        String whCode = "1001";//默认成品仓
        int isProduct = getIsProduct(params.get("project_no").toString());
        if (workName.contains("连接器")){
            whCode = "2301";
            if (isProduct >= 1){
                whCode = "9003";
            }
        }else {
            if (isProduct >= 1) {
                whCode = "2001";
            }
        }
        String jsonData = "{\n" +
                "    \"NeedUpDateFields\": [],\n" +
                "    \"NeedReturnFields\": [],\n" +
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
                "        \"FID\": 0,\n" +
                "        \"FBillType\": {\n" +
                "            \"FNUMBER\": \"SCRKD02_SYS\"\n" +
                "        },\n" +
                "        \"FDate\": \""+getCurrDateStr()+"\",\n" +
                "        \"FStockOrgId\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FPrdOrgId\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FOwnerTypeId0\": \"BD_OwnerOrg\",\n" +
                "        \"FOwnerId0\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FIsEntrust\": false,\n" +
                "        \"FCurrId\": {\n" +
                "            \"FNumber\": \"PRE001\"\n" +
                "        },\n" +
                "        \"FEntrustInStockId\": 0,\n" +
                "        \"FEntity\": [\n" +
                "            {\n" +
                "                \"FSrcEntryId\": "+entryId+",\n" +
                "                \"FIsNew\": false,\n" +
                "                \"FMaterialId\": {\n" +
                "                    \"FNumber\": \""+params.get("item_code")+"\"\n" +
                "                },\n" +
                "                \"FCheckProduct\": true,\n" +
                "                \"FProductType\": \"1\",\n" +
                "                \"FInStockType\": \"1\",\n" +
                "                \"FUnitID\": {\n" +
                "                    \"FNumber\": \""+params.get("unit")+"\"\n" +
                "                },\n" +
                "                \"FMustQty\":"+params.get("plan_qty")+",\n" +
                "                \"FRealQty\": "+params.get("receive_qty")+",\n" +
                "                \"FCostRate\": 100.000000,\n" +
                "                \"FBaseUnitId\": {\n" +
                "                    \"FNumber\": \""+params.get("unit")+"\"\n" +
                "                },\n" +
                "                \"FBaseMustQty\": "+params.get("plan_qty")+",\n" +
                "                \"FBaseRealQty\": "+params.get("receive_qty")+",\n" +
                "                \"FOwnerTypeId\": \"BD_OwnerOrg\",\n" +
                "                \"FOwnerId\": {\n" +
                "                    \"FNumber\": \"100\"\n" +
                "                },\n" +
                "                \"FStockId\": {\n" +
                "                    \"FNumber\": \""+whCode+"\"\n" +
                "                },\n" +
                "                \"FISBACKFLUSH\": true,\n" +
                "                \"FWorkShopId1\": {\n" +
                "                    \"FNumber\": \""+workNumber+"\"\n" +
                "                },\n" +
                "                \"FMoBillNo\": \""+params.get("project_no")+"\",\n" +
                "                \"FMoId\": "+fId+",\n" +
                "                \"FMoEntryId\": "+entryId+",\n" +
                "                \"FMoEntrySeq\": "+fSeq+",\n" +
                "                \"FStockUnitId\": {\n" +
                "                    \"FNumber\": \""+params.get("unit")+"\"\n" +
                "                },\n" +
                "                \"FStockRealQty\": "+params.get("receive_qty")+",\n" +
                "                \"FSecRealQty\": 0.0,\n" +
                "                \"FSrcBillType\": \"PRD_MO\",\n" +
                "                \"FSrcInterId\": "+fId+",\n" +
                "                \"FSrcBillNo\": \""+params.get("project_no")+"\",\n" +
                "                \"FBasePrdRealQty\": "+params.get("receive_qty")+",\n" +
                "                \"FIsFinished\": false,\n" +
                "                \"FStockStatusId\": {\n" +
                "                    \"FNumber\": \"KCZT01_SYS\"\n" +
                "                },\n" +
                "                \"FSrcEntrySeq\": "+fSeq+",\n" +
                "                \"FMOMAINENTRYID\": "+entryId+",\n" +
                "                \"FKeeperTypeId\": \"BD_KeeperOrg\",\n" +
                "                \"FKeeperId\": {\n" +
                "                    \"FNumber\": \"100\"\n" +
                "                },\n" +
                "                \"FSelReStkQty\": 0.0,\n" +
                "                \"FBaseSelReStkQty\": 0.0,\n" +
                "                \"FIsOverLegalOrg\": false,\n" +
                "                \"F_PJTS_Base_83g\": {\n" +
                "                    \"FNUMBER\": \"共用\"\n" +
                "                },\n" +
                "                \"FOperNumber\": 0,\n" +
                "                \"FReportPrdOrgId\": {\n" +
                "                    \"FNumber\": \"100\"\n" +
                "                }\n" +
                "            }\n" +
                "        ]\n" +
                "    }\n" +
                "}";
        try{
            //业务对象标识
            String formId = "PRD_INSTOCK";
            //调用接口
            String resultJson = client.save(formId,jsonData);
            //用于记录结果
            Gson gson = new Gson();
            //对返回结果进行解析和校验
            RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
            if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
                LOGGER.info("【回写完工入库单】 接口返回结果: %s%n", gson.toJson(repoRet.getResult()));
                updateStatus(params.get("id").toString(),"3","回传成功");
            } else {
                LOGGER.info("【回写完工入库单】 接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
                updateStatus(params.get("id").toString(),"3","回传失败：失败原因："+gson.toJson(repoRet.getResult().getResponseStatus()));
                throw new JobExecutionException("【回写完工入库单】 保存生产入库单失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));               
            }
        } catch (Exception e) {
        	updateStatus(params.get("id").toString(),"1","回传失败：失败原因："+e.getMessage());
            throw new JobExecutionException(e.getMessage());
        }
    }
    
    /**
     * 查询产品是成品还是半成品
     * @param projectNo
     * @return
     */
    public int getIsProduct(String projectNo){
        String sql = "SELECT\n" +
                "\tCOUNT(1)\n" +
                "FROM\n" +
                "\tt_pm_mo_base t1\n" +
                "\tLEFT JOIN t_pm_project_base t2 ON t1.project_id = t2.ID\n" +
                "WHERE t2.project_no = ?\n" +
                "AND t1.cp_item_code IS NOT NULL";
        return ServiceFacade.getDaoSupport().queryForInt(sql, projectNo);
    }



    /**
     * 更新回传状态
     * @param projectId
     */
    public void updateStatus(String projectId,String status,String msg){
        String sql = "UPDATE t_wms_receive_item set erp_receive_return_status = ?,erp_return_msg = ? WHERE connect_doc IN (\n" +
                "\tSELECT mo_number FROM t_pm_mo_base where project_id = ?\n" +
                ") ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {status,msg,projectId});
    }

}
