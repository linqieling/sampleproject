
package com.more.mes.base.supplier.trig;

import com.more.fw.api.timer.JobExecutionException;
import com.more.mes.common.cloud.CloudSupplySyncBase;
import com.sun.security.auth.UserPrincipal;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

/**
 * 
 * @ClassName: CloudSupplySyncService
 * @Description:供应商信息同步 
 * @author wangxiang
 * @date 2022-10-31 14:05:19
 */
public class CloudSupplySyncService extends CloudSupplySyncBase  implements Job {

  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	  com.more.fw.api.security.UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
	  
	  CloudSupplySyncBase supply= new CloudSupplySyncService();
//    //获取触发器的组织机构参数
      supply.execService(userPrincipal.getDataAuth());

  }
  
  @Override
  public boolean deal(JSONObject jsonObject, List<Map<String, Object>> dealSupplyList) {
      return true;
  }

  @Override
  public String getSql() {
      return null;
  }
}
