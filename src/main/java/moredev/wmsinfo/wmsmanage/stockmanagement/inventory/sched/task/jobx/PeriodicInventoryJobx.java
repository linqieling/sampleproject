
package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;

import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.dao.InventoryDao;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 * @Title 定期盘点
 * @Description 定期盘点
 * @ClassName PeriodicInventoryJobx
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-31 wzy 创建类 
 */
public class PeriodicInventoryJobx implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void  execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	    InventoryDao inventory = new InventoryDao();
	  	inventory.periodicInventory();
  }
}
