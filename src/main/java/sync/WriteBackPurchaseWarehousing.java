package sync;

import com.google.gson.Gson;
import com.kingdee.bos.webapi.entity.RepoRet;
import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * @author 苏航
 * 2024-11-21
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
        LOGGER.info("【采购入库单回写定时任务】：回写采购入库单开始-------------》start");
        getReceiveMateriel("CGSL2025121711");
        LOGGER.info("【采购入库单回写定时任务】：回写采购入库单结束-------------》end");
    }

    /**
     * 获取待回写的收料通知单
     * @param docNo
     */
    public void getReceiveMateriel(String docNo){
        String sql;
        List<Map<String, Object>> list;
        if (StringUtils.isNotBlank(docNo)){
            sql = "\tSELECT t1.doc_no FROM t_wms_receive_doc t1\n" +
                    "\tLEFT JOIN t_wms_receive_item t2 on t1.id = t2.receive_doc_id\n" +
                    "\tWHERE t1.doc_status  = '3' AND t2.erp_receive_return_status is NULL AND t1.doc_no = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo});
        }else {
            sql = "\tSELECT t1.doc_no FROM t_wms_receive_doc t1\n" +
                    "\tLEFT JOIN t_wms_receive_item t2 on t1.id = t2.receive_doc_id\n" +
                    "\tWHERE t1.doc_status  = '3' AND t2.erp_receive_return_status is NULL";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
        }
        saveReceiveMaterielToErp(list);
    }

    /**
     * 更具入库单号获取需要回传给erp的信息
     * @param docNo
     * @return
     */
    public List<Map<String, Object>> getUploadInfo(String docNo){
        String sql = "\tSELECT t1.doc_no,t2.handover_qty receive_num,t2.connect_doc,t4.ITEM_CODE,t4.ITEM_NAME,t4.UNIT,t5.erp_dept_code,t5.erp_purchaser_id," +
                "t6.erp_price_unit,t6.erp_price,t6.erp_tax_price,t6.erp_entry_tax_rate,t2.handover_qty * t6.erp_tax_price TOTAL_PRICE\n" +
                "\tFROM t_wms_receive_doc t1\n" +
                "\tLEFT JOIN t_wms_receive_item t2 on t1.id = t2.receive_doc_id\n" +
                "\tLEFT JOIN t_co_supplier t3 on t1.supplier_id = t3.ID\n" +
                "\tLEFT JOIN t_co_item t4 on t2.item_code_id = t4.ID\n" +
                "\tLEFT JOIN t_wms_po_info t5 on t2.connect_doc = t5.po_doc\n" +
                "\tLEFT JOIN t_wms_po_detail t6 on t6.po_id = t5.id \n" +
                "\tWHERE t1.doc_type = 'DJ02' AND t1.doc_no = ? \n" +
                "\tGROUP BY t1.doc_no,t2.handover_qty,t2.connect_doc,t4.ITEM_CODE,t4.ITEM_NAME,t4.UNIT,t5.erp_dept_code,t5.erp_purchaser_id,t6.erp_price_unit,t6.erp_price,t6.erp_tax_price,t6.\t\t      erp_entry_tax_rate";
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
                "    \"IsVerifyBaseDataField\": \"false\",\n" +
                "    \"IsEntryBatchFill\": \"true\",\n" +
                "    \"ValidateFlag\": \"true\",\n" +
                "    \"NumberSearch\": \"true\",\n" +
                "    \"IsAutoAdjustField\": \"true\",\n" +
                "    \"InterationFlags\": \"\",\n" +
                "    \"IgnoreInterationFlag\": \"\",\n" +
                "    \"IsControlPrecision\": \"false\",\n" +
                "    \"ValidateRepeatJson\": \"false\",\n" +
                "    \"Model\": \n" ;
        int index = 0;
        for (Map<String, Object> map : list) {
            json+=  "    {\n" +
                    "        \"FID\": 0,\n" +
                    "        \"FBillTypeID\": {\n" +
                    "            \"FNUMBER\": \"RKD01_SYS\"\n" +
                    "        },\n" +
                    "        \"FBusinessType\": \"CG\",\n" +
                    "        \"FBillNo\": \""+map.get("DOC_NO")+"\",\n" +
                    "        \"FDate\": \""+getCurrDateStr()+"\",\n" +
                    "        \"FStockOrgId\": {\n" +
                    "            \"FNumber\": \"100\"\n" +
                    "        },\n" +
                    "        \"FDemandOrgId\": {\n" +
                    "            \"FNumber\": \"100\"\n" +
                    "        },\n" +
                    "        \"FPurchaseOrgId\": {\n" +
                    "            \"FNumber\": \"100\"\n" +
                    "        },\n" +
                    "        \"FCorrespondOrgId\": {\n" +
                    "            \"FNumber\": \"100\"\n" +
                    "        },\n" +
                    "        \"FPurchaseDeptId\": {\n" +
                    "            \"FNumber\": \""+map.get("ERP_DEPT_CODE")+"\"\n" +
                    "        },\n" +
                    "        \"FPurchaserId\": {\n" +
                    "            \"FNumber\": \""+map.get("ERP_PURCHASER_ID")+"\"\n" +
                    "        },\n" +
                    "        \"FSupplierId\": {\n" +
                    "            \"FNumber\": \"0010044\"\n" +
                    "        },\n" +
                    "        \"FSupplyId\": {\n" +
                    "            \"FNumber\": \"0010044\"\n" +
                    "        },\n" +
                    "        \"FSettleId\": {\n" +
                    "            \"FNumber\": \"0010044\"\n" +
                    "        },\n" +
                    "        \"FChargeId\": {\n" +
                    "            \"FNumber\": \"0010044\"\n" +
                    "        },\n" +
                    "        \"FOwnerTypeIdHead\": \"BD_OwnerOrg\",\n" +
                    "        \"FOwnerIdHead\": {\n" +
                    "            \"FNumber\": \"100\"\n" +
                    "        },\n" +
                    "        \"FCDateOffsetValue\": 0,\n" +
//                    "        \"FProviderContactID\": {\n" +
//                    "            \"FCONTACTNUMBER\": \"CXR000122\"\n" +
//                    "        },\n" +
                    "        \"FSplitBillType\": \"A\",\n" +
//                    "        \"FSupplyEMail\": \"yun.peng@fly-linktech.com\",\n" +
                    "        \"FSalOutStockOrgId\": {\n" +
                    "            \"FNumber\": \"100\"\n" +
                    "        },\n" +
                    "        \"F_PJTS_CheckBox_re5\": false,\n" +
                    "        \"F_PJTS_PrintTimes_dvn\": 0,\n" +
                    "        \"FInStockFin\": {\n" +
                    "            \"FSettleOrgId\": {\n" +
                    "                \"FNumber\": \"100\"\n" +
                    "            },\n" +
                    "            \"FPayConditionId\": {\n" +
                    "                \"FNumber\": \"FKTJ07_SYS\"\n" +
                    "            },\n" +
                    "            \"FSettleCurrId\": {\n" +
                    "                \"FNumber\": \"PRE001\"\n" +
                    "            },\n" +
                    "            \"FIsIncludedTax\": false,\n" +
                    "            \"FPriceTimePoint\": \"1\",\n" +
                    "            \"FLocalCurrId\": {\n" +
                    "                \"FNumber\": \"PRE001\"\n" +
                    "            },\n" +
                    "            \"FExchangeTypeId\": {\n" +
                    "                \"FNumber\": \"HLTX01_SYS\"\n" +
                    "            },\n" +
                    "            \"FExchangeRate\": 1.0,\n" +
                    "            \"FISPRICEEXCLUDETAX\": true,\n" +
                    "            \"FAllDisCount\": 0.0,\n" +
                    "            \"FHSExchangeRate\": 1.0\n" +
                    "        },\n" +
                    "        \"FInStockEntry\": [\n" +
                    "            {\n" +
                    "                \"FRowType\": \"Standard\",\n" +
                    "                \"FMaterialId\": {\n" +
                    "                    \"FNumber\": \""+map.get("ITEM_CODE")+"\"\n" +
                    "                },\n" +
                    "                \"FUnitID\": {\n" +
                    "                    \"FNumber\": \""+map.get("UNIT")+"\"\n" +
                    "                },\n" +
                    "                \"FMaterialDesc\": \""+map.get("ITEM_NAME")+"\",\n" +
                    "                \"FWWPickMtlQty\": 0.0,\n" +
                    "                \"FRealQty\": "+map.get("RECEIVE_NUM")+",\n" +
                    "                \"FPriceUnitID\": {\n" +
                    "                    \"FNumber\": \""+map.get("ERP_PRICE_UNIT")+"\"\n" +
                    "                },\n" +
                    "                \"FPrice\": "+map.get("ERP_PRICE")+",\n" +
                    "                \"FDisPriceQty\": 0.0,\n" +
                    "                \"FStockStatusId\": {\n" +
                    "                    \"FNumber\": \"KCZT01_SYS\"\n" +
                    "                },\n" +
                    "                \"FGiveAway\": false,\n" +
                    "                \"FOWNERTYPEID\": \"BD_OwnerOrg\",\n" +
                    "                \"FExtAuxUnitQty\": 0.0,\n" +
                    "                \"FCheckInComing\": false,\n" +
                    "                \"FIsReceiveUpdateStock\": false,\n" +
                    "                \"FInvoicedJoinQty\": 0.0,\n" +
                    "                \"FPriceBaseQty\": "+map.get("RECEIVE_NUM")+",\n" +
                    "                \"FRemainInStockUnitId\": {\n" +
                    "                    \"FNumber\": \""+map.get("ERP_PRICE_UNIT")+"\"\n" +
                    "                },\n" +
                    "                \"FBILLINGCLOSE\": false,\n" +
                    "                \"FRemainInStockQty\": "+map.get("RECEIVE_NUM")+",\n" +
                    "                \"FAPNotJoinQty\": "+map.get("RECEIVE_NUM")+",\n" +
                    "                \"FRemainInStockBaseQty\": "+map.get("RECEIVE_NUM")+",\n" +
                    "                \"FTaxPrice\": "+map.get("ERP_TAX_PRICE")+",\n" +
                    "                \"FEntryTaxRate\": "+map.get("ERP_ENTRY_TAX_RATE")+",\n" +
                    "                \"FDiscountRate\": 0.0,\n" +
                    "                \"FCostPrice\": 0.0,\n" +
                    "                \"FAuxUnitQty\": 0.0,\n" +
                    "                \"FOWNERID\": {\n" +
                    "                    \"FNumber\": \"100\"\n" +
                    "                },\n" +
                    "                \"FSRCBILLTYPEID\": \"PUR_PurchaseOrder\",\n" +
                    "                \"FSRCBillNo\": \""+map.get("CONNECT_DOC")+"\",\n" +
                    "                \"FAllAmountExceptDisCount\": "+map.get("TOTAL_PRICE")+",\n" + // 数量*含税单价
                    "                \"FPriceDiscount\": 0.0,\n" +
                    "                \"FConsumeSumQty\": 0.0,\n" +
                    "                \"FBaseConsumeSumQty\": 0.0,\n" +
                    "                \"FRejectsDiscountAmount\": 0.0,\n" +
                    "                \"FBeforeDisPriceQty\": 0.0,\n" +
                    "                \"FSalOutStockEntryId\": 0,\n" +
                    "                \"FPayableEntryID\": 0,\n" +
                    "                \"FSUBREQBILLSEQ\": 0,\n" +
                    "                \"FSUBREQENTRYID\": 0,\n" +
                    "                \"FTaxDetailSubEntity\": [\n" +
                    "                    {\n" +
                    "                        \"FTaxRate\": 0.0\n" +
                    "                    }\n" +
                    "                ]\n" +
                    "            }\n" +
                    "        ]\n" +
                    "    }\n";
                    if (index < list.size()-1) json += ",";
                    index++;
        }
        json += "}";
        return json;
    }

    /**
     * 保存采购入库单到erp
     * @param list
     */
    public void saveReceiveMaterielToErp(List<Map<String, Object>> list){
        for (Map<String, Object> map : list) {
            String docNo = String.valueOf(map.get("doc_no"));
            List<Map<String, Object>> uploadList = getUploadInfo(docNo);
            //请求参数，要求为json字符串
            String jsonData = getJson(uploadList);
            LOGGER.info("【采购入库单回写】 json字符传------------>"+jsonData);
            try {
                //业务对象标识
                String formId = "STK_InStock";
                //调用接口
                String resultJson = client.save(formId, jsonData);
                //用于记录结果
                Gson gson = new Gson();
                //对返回结果进行解析和校验
                RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
                if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
                    System.out.printf("接口返回结果: %s%n", gson.toJson(repoRet.getResult()));
                    LOGGER.info("【采购入库单回写】 回写erp成功：---------》"+gson.toJson(repoRet.getResult()));
                } else {
                    System.out.println("接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
                    LOGGER.info("【采购入库单回写】 回写erp失败：---------》"+gson.toJson(repoRet.getResult().getResponseStatus()));
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }


}
