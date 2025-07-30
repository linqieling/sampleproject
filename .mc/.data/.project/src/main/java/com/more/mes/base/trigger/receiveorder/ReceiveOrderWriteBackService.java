
package  com.more.mes.base.trigger.receiveorder;

import com.more.fw.api.timer.JobExecutionException;

import moredev.wmsinfo.wmsmanage.stockmanagement.erp.ReceiveOrderWriteBackBase;

import java.util.List;
import java.util.Map;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

public class ReceiveOrderWriteBackService extends ReceiveOrderWriteBackBase implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	  String dataAuth = "";
	  ReceiveOrderWriteBackBase service = new ReceiveOrderWriteBackService();
	  service.sync("DJ02", dataAuth);
  }

  @Override
  public List<Map<String, Object>> dealData(List<Map<String, Object>> listDetail) {
	  int size=listDetail.size();
	  for(int i=0;i<size;i++) {
		  Map<String,Object> temp=listDetail.get(i);
		  temp.put("res", "OK");
		  temp.put("msg", "处理成功");
	  }
	  return listDetail;
  }
}
