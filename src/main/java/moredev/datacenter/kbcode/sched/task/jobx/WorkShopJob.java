
package moredev.datacenter.kbcode.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.workshopcode.servcie.WorkShopKbService;
import moredev.datacenter.kbcode.workshopcode.servcie.impl.WorkShopKbServiceImpl;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 * 统计车间看板数据
 * @author 林桂辉
 * 2024-03-06
 */
public class WorkShopJob implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	  WorkShopKbService workShopKbService=new WorkShopKbServiceImpl();
	  //车间看板_车间基础信息
	  workShopKbService.addKbWorkShopBasicInfo();
	  //车间看板_制令单信息区域
	  workShopKbService.addKbWorkShopMoNumberInfo();
	  //车间看板_预警信息
	  workShopKbService.addKbWorkShopWarnInfo();
	  //车间看板_产品生产数量
	  workShopKbService.addKbWorkShopProductNum();
	  //车间看板_前五大不良
	  workShopKbService.addKbWorkShopTopFiveBad();
	  //车间看板_时段产量
	  workShopKbService.addKbWorkShopTimeProduct();
	  //车间看板_生产效率对比
	  workShopKbService.addKbWorkShopQualityTrend();
	  //车间看板_线体产量对比
	  workShopKbService.addKbWorkShopProductCompare();
	  //车间看板_生产直通率
	  workShopKbService.addKbWorkShopPassRate();
  }
}
