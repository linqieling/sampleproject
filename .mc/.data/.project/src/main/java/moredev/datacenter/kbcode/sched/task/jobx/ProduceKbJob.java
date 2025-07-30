
package moredev.datacenter.kbcode.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.producecode.service.ProductKbService;
import moredev.datacenter.kbcode.producecode.service.impl.ProductKbServiceImpl;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 *备料看板
 * @author 林桂辉
 * 2024-02-29
 */
public class ProduceKbJob implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	ProductKbService productKbService=new ProductKbServiceImpl();
	//备料看板_生产领料单信息
	productKbService.addKbProduceDocInfo();
	//备料看板_当天单据的状态占比
	productKbService.addKbProduceTodayStatus();
	//备料看板_当天拣货物料数量TOP5
	productKbService.addKbProduceTodayItemNum();
	//备料看板_当天单据备料耗时TOP5
	productKbService.addKbProduceTodayTime();
  }
}
