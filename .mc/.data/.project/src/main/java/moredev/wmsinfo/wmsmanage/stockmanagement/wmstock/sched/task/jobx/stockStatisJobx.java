
package moredev.wmsinfo.wmsmanage.stockmanagement.wmstock.sched.task.jobx;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.mes.base.wms.wmsstock.BussWmsStock;
/**
 * @Title 定期统计库存
 * @Description 定期统计库存
 * @ClassName stockStatisJobx
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-11-3 wzy 创建类 
 */
public class stockStatisJobx implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
	  BussWmsStock bussWmsStock = new BussWmsStock();
	  bussWmsStock.stockStatis();
  }
}
