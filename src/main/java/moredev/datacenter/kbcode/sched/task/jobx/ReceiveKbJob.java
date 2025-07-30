
package moredev.datacenter.kbcode.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.receivecode.service.ReceiveKbService;
import moredev.datacenter.kbcode.receivecode.service.impl.ReceiveKbServiceImpl;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 * 收料看板
 * @author 林桂辉
 * 2024-02-29
 */
public class ReceiveKbJob implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
    ReceiveKbService receiveKbService = new ReceiveKbServiceImpl();
	// 处理采购入库单信息
	receiveKbService.addReceiveDocInfo();
	// 当天单据的状态占比
	receiveKbService.addReceiveDocStatus();
	// 当天收料物料的数量TOP5
	receiveKbService.addReceiveDocItemQtyTop5();
	// 当天单据收料耗时TOP5(H)
	receiveKbService.addReceiveDocSlowTop5();
	// 当天待上架清单
	receiveKbService.addReceiveDocPutawayInfo();
  }
}
