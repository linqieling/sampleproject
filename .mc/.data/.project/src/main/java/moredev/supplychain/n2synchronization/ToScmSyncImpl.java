
package moredev.supplychain.n2synchronization;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.CommonMethod;
import com.more.mes.util.desutils.sign.secure.encrypt.DESUtil;

import moredev.common.cls.scm.ScmSyncUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.more.mes.util.desutils.sign.secure.HttpUtil;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

/**
 * @ClassName    n2同步供应链
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月18日下午2:11:33
 */
public class ToScmSyncImpl implements Job {
   ToScmSyncImplService toScmSyncImplService=new ToScmSyncImplService();
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	 // TODO T_SYS_PARAMETER_INI
	 //数据库事务
	 JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
	 JdbcTransactionStatus transactionStatus = null;
	  try {
		transactionStatus = transactionManager.getTransaction();
		List<Map<String, Object>> list= toScmSyncImplService.getSysPraIntData();
		if (list != null & !list.isEmpty()) {
			for (int i = 0; i < list.size(); i++) {
				String n2DataAuth=StrKit.toString(list.get(i).get("DATA_AUTH"));
//				Map<String, String> paramMap = new HashMap<String, String>();
				int count=toScmSyncImplService.getOnylSysPraInt(n2DataAuth);
				// N2同步云标签
				if(count >0) {
						// 接口模块名称
//						paramMap.put("model", "salesOutSyncBatch");
//					    // 接口方法名称
//						paramMap.put("method", "salesOutSyncBatch");
						// 获取SCM的url
						String url =CommonMethod.getScmURL("salesOutSyncBatch","salesOutSyncBatch",n2DataAuth);
						Map params = new HashMap();
						Map resultMap = new HashMap();
						List<Object> dataList = new ArrayList<Object>();
						//T_WMS_RECEIVE_DOC获取需要同步的出库信息
						List<Map<String, Object>> docList=toScmSyncImplService.getWmsReceiveDocList(n2DataAuth);
						if (docList != null && !docList.isEmpty()) {
							for (int j = 0; j < docList.size(); j++) {
								String docNo=StrKit.toString(docList.get(i).get("DOC_NO"));
								List<Map<String, Object>> itemList=toScmSyncImplService.getWmsReceiveDocItemList(docNo,n2DataAuth);
								Map docMap = new HashMap();
								docMap.put("outCode", docNo);
								docMap.put("createTime", docList.get(i).get("CREATE_TIME"));
								docMap.put("outDetail", itemList);
								dataList.add(docMap);
							}
							params.put("body", dataList);
							String body = JsonKit.toJson(params); 							
							String encry = DESUtil.encrptString(body, ScmSyncUtil.getScmAppKey(n2DataAuth));
							HttpUtil util = new HttpUtil();
							resultMap.put("body", encry);
							JSONObject obj = new JSONObject(resultMap);
							JSONObject result1 = util.sendDataToScm(url, obj);
							boolean flag = (boolean) result1.get("success");
							if (flag) {
								JSONObject objectResult = (JSONObject) result1.get("res");
								// 全部新增成功
								if (objectResult.get("code").equals("200")) {
									for (int j = 0; j < docList.size(); j++) {
										String docNo=StrKit.toString(docList.get(i).get("DOC_NO"));
										//更新出库信息
										toScmSyncImplService.updateWmsReceiveDoc(docNo,n2DataAuth);
									}
									
								}
							}
						}
				   }	
				}
			}
		transactionManager.commit(transactionStatus);
	} catch (Exception e) {
		transactionManager.rollback(transactionStatus);
		// TODO: handle exception
		throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
	}
  }
}
