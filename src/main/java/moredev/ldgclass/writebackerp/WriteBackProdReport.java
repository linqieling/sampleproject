package moredev.ldgclass.writebackerp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.kingdee.bos.webapi.entity.RepoRet;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.sdk.ServiceFacade;
import com.google.gson.Gson;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

import java.util.Map;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
/**
 *
 * @author 李帝光
 * 2025-08-14
 */
public class WriteBackProdReport implements Job {

  private static final Logger LOGGER = LoggerFactory.getLogger(WriteBackProdReport.class);

  //金蝶连接对象
  K3CloudApi client = new K3CloudApi();

  String projectNo;

  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
    LOGGER.info("【生产汇报单回写定时任务】：下推生产汇报单开始-------------》start");
    getProdReport();
    LOGGER.info("【生产汇报单回写定时任务】：下推生产汇报单结束-------------》end");
  }
  /**
   * 获取生产订单信息
   * @param docNo 生产订单号
   */
  public void getProdReport() throws JobExecutionException {
    LOGGER.info("获取生产订单下推生产汇报单信息111111111111111111111111111111111-------------》start");
//    String sql = "SELECT \n" +
//            "\trd.doc_no, pb.project_no, ri.handover_qty\n" +
//            "FROM\n" +
//            "\tt_wms_receive_doc rd\n" +
//            "\tLEFT JOIN t_wms_receive_item ri ON rd.id = ri.receive_doc_id \n" +
//            "\tLEFT JOIN t_pm_mo_base mb ON ri.connect_doc = mb.mo_number\n" +
//            "\tLEFT JOIN t_pm_project_base pb ON\tmb.project_id = pb.id\n" +
//            "WHERE\n" +
//            "\trd.doc_status = '3' \n" +
//            "\tAND rd.doc_type = 'DJ05' \n" +
//            "\tAND ri.erp_receive_return_status IS NULL \n" +
//            "\tAND rd.doc_no = 'WG-00000000000000' ";

    String sql = "SELECT project_no, output_qty\n" +
            "\tFROM t_pm_project_base\n" +
            "\tWHERE close_time::DATE = CURRENT_DATE\n" +
            "\tAND status = '3'\n" +
            "\tAND upload_qty IS NULL\n" +
            "\tAND project_no = 'EPB000000000000'";

    List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
    for (Map<String, Object> map : list) {
      projectNo = map.get("PROJECT_NO").toString();
      String outputQty = map.get("OUTPUT_QTY").toString();
      pushProdReport(outputQty);
    }
  }

  /**
   * 下推生产汇报单
   * @param outputQty 输出数量
   */
  public void pushProdReport(String outputQty) throws JobExecutionException  {
    LOGGER.info("更新下推的信息3333333333333333333-------------》start");
    String jsonPush = "{\n" +
            "    \"Ids\": \"\",\n" +
            "    \"Numbers\": [\"" + projectNo + "\"],\n" +
            "    \"EntryIds\": \"\",\n" +
            "    \"RuleId\": \"PRD_MO2MORPT\",\n" +
            "    \"TargetBillTypeId\": \"\",\n" +
            "    \"TargetOrgId\": 0,\n" +
            "    \"TargetFormId\": \"\",\n" +
            "    \"IsEnableDefaultRule\": \"false\",\n" +
            "    \"IsDraftWhenSaveFail\": \"false\",\n" +
            "    \"CustomParams\": {}\n" +
            "}";

    // 调用接口
    String resultJson = "";
    try {
      resultJson = client.push("PRD_MO", jsonPush);
    } catch (Exception e) {
      throw new JobExecutionException(e.getMessage());
    }

    //用于记录结果
    Gson gson = new Gson();

    //对返回结果进行解析和校验
    RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
    String msg = gson.toJson(repoRet.getResult().getResponseStatus());
    JSONObject jsonObject = new JSONObject(msg);
    String fId = String.valueOf(jsonObject.getJSONArray("SuccessEntitys").getJSONObject(0).getInt("Id"));
    String fNumber = jsonObject.getJSONArray("SuccessEntitys").getJSONObject(0).getString("Number");
    String fEntryId = String.valueOf(jsonObject.getJSONArray("SuccessEntitys").getJSONObject(0).getJSONObject("EntryIds").getJSONArray("FEntity").get(0));

    if (!repoRet.getResult().getResponseStatus().isIsSuccess()){
      LOGGER.info("【生产订单下推生产汇报单】 修改数量失败！接口返回结果: " + msg);
      updateStatus(fNumber,"",msg);
      throw new JobExecutionException("【生产订单下推生产汇报单】失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
    }

    saveProdReport(fId, fEntryId, outputQty,fNumber);
    updateStatus(fNumber,outputQty,"回写生产汇报单成功！");
  }

  /**
   * 保存生产汇报单
   * @param fId 单据ID
   * @param fEntryId 明细ID
   * @param outputQty 输出数量
   * @param fNumber 单据编号
   */
  public void saveProdReport(String fId, String fEntryId, String outputQty,String fNumber) throws JobExecutionException {
    LOGGER.info("保存生产汇报单111111111111111111111111111111111-------------》start");

    String json = "{\n" +
            "    \"NeedUpDateFields\": [\"FFinishQty\"],\n" +
            "    \"NeedReturnFields\": [],\n" +
        //    "    \"IsAutoSubmitAndAudit\": \"true\",\n" +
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
            "        \"FID\": "+fId+",\n" +
            "        \"FEntity\": [\n" +
            "            {\n" +
            "                \"FEntryId\": "+fEntryId+",\n" +
            "                \"FFinishQty\": "+outputQty+"\n" +
            "\n" +
            "            }\n" +
            "        ]\n" +
            "    }\n" +
            "}";
    // 调用接口
    String resultJson = "";
    try {
      resultJson = client.save("PRD_MORPT", json);
    } catch (Exception e) {
      throw new JobExecutionException(e.getMessage());
    }
    // 用于记录结果
    Gson gson = new Gson();
    // 对返回结果进行解析和校验
    RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
    String msg = "";
    if (!repoRet.getResult().getResponseStatus().isIsSuccess()){
      msg = gson.toJson(repoRet.getResult().getResponseStatus());
      LOGGER.info("【保存生产汇报单】 修改数量失败！接口返回结果: " + msg);
      updateStatus(fNumber,"",msg);
      throw new JobExecutionException("【保存生产汇报单】失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
    }
  }

  /**
   * 更新数据
   * @param fNumber 单据编号
   * @param outputQty 输出数量
   * @param msg 消息
   */
  public void updateStatus(String fNumber,String outputQty,String msg){
    // 如果输出数量为空
    if (StringUtils.isBlank(outputQty)) {
      String sql = "UPDATE t_pm_project_base set erp_morpt_no = ?,erp_return_msg = ? WHERE project_no = ? ";
      ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {fNumber,msg,projectNo});
    }
    else {
      String sql = "UPDATE t_pm_project_base set erp_morpt_no = ?,upload_qty = ?,erp_return_msg = ? WHERE project_no = ? ";
      ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {fNumber,outputQty,msg,projectNo});
    }
  }

}
