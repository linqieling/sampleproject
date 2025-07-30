
package com.more.mes.base.trigger.outorder;

import com.more.fw.api.timer.JobExecutionException;

import moredev.wmsinfo.wmsmanage.stockmanagement.erp.OutOrderWriteBackBase;

import java.util.List;
import java.util.Map;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

public class OutOrderWriteBackService extends OutOrderWriteBackBase implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	  String dataAuth = "";
	  OutOrderWriteBackBase service = new OutOrderWriteBackService();
	  service.sync("DJ13", dataAuth);
  }

  @Override
  public List<Map<String, Object>> dealData(List<Map<String, Object>> listDetail) {
	// TODO Auto-generated method stub
	  int size=listDetail.size();
      for(int i=0;i<size;i++) {
          Map<String,Object> temp=listDetail.get(i);
          temp.put("res", "OK");
          temp.put("msg", "处理成功");
      }
      return listDetail;
  }
}
