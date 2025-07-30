
package moredev.datacenter.kbcode.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;

import moredev.datacenter.kbcode.inventorycode.service.InventoryKbServcie;
import moredev.datacenter.kbcode.inventorycode.service.impl.InventoryKbServcieImpl;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 * 统计盘点看板数据
 * @author 林桂辉
 * 2024-03-01
 */
public class InventoryJob implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	  InventoryKbServcie inventoryKbServcie=new InventoryKbServcieImpl();
	  //盘点看板_仓库盘点单信息
	  inventoryKbServcie.addKbInventoryDocInfo();
	  //盘点看板_当天单据的状态占比
	  inventoryKbServcie.addKbInventoryDocStatus();
	  //盘点看板_最近7天盘点准确率
	  inventoryKbServcie.addKbInventoryStockPercent();
	  //盘点看板_当日盘亏信息
	  inventoryKbServcie.addKbInventoryTodayLoss();
	  //盘点看板_当日盘盈信息
	  inventoryKbServcie.addKbInventoryTodayProfit();
	  
  }
}
