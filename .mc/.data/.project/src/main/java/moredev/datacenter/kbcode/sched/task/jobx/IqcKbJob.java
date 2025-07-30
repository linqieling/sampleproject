
package moredev.datacenter.kbcode.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.iqccode.servcie.IqcKbServcie;
import moredev.datacenter.kbcode.iqccode.servcie.impl.IqcKbServiceImpl;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 * 统计IQC看板数据
 * @author 林桂辉
 * 2024-03-01
 */
public class IqcKbJob implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	  IqcKbServcie iqcKbServcie=new IqcKbServiceImpl();
	  //IQC看板_IQC检验单信息
	  iqcKbServcie.addKbIqcDocInfo();
	  //IQC看板_当天检验耗时TOP5
	  iqcKbServcie.addKbIqcConsumeTime();
	  //IQC看板_前五大不良
	  iqcKbServcie.addKbIqcErrorInfo();
	  //IQC看板_七天合格率趋势
	  iqcKbServcie.addKbIqcPassRate();
	  //IQC看板_七天样本不良率
	  iqcKbServcie.addKbIqcBadRate();
	  //IQC看板_当天检验单汇总
	  iqcKbServcie.addKbIqcTodaySum();
	  
  }
}
