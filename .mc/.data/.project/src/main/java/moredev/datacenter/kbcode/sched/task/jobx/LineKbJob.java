
package moredev.datacenter.kbcode.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.linecode.service.LineKbServcie;
import moredev.datacenter.kbcode.linecode.service.impl.LineKbServiceImpl;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 * 统计线体看板数据
 * @author 林桂辉
 * 2024-03-05
 */
public class LineKbJob implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	 LineKbServcie lineKbServcie=new LineKbServiceImpl();
	 lineKbServcie.addKbLineDocBasicInfo();
	 lineKbServcie.addKbLineLowWarning();
	 lineKbServcie.addKbLineTimeProduction();
	 lineKbServcie.addKbLineTopFiveBadRate();
	 lineKbServcie.addKbLineMassPassRate();
  }
}
