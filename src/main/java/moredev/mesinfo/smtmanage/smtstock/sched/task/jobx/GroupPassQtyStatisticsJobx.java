
package moredev.mesinfo.smtmanage.smtstock.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;

import java.sql.Types;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 * @Title 定时统计工序过站记录
 * @Description 定时统计工序过站记录
 * @ClassName GroupPassQtyStatisticsJobx
 * @Author zxm
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2023-02-20 zxm 创建类 
 */


public class GroupPassQtyStatisticsJobx implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
         String dataSource = "P_SC_GROUP_OUTPUT_STATIS";
		int[] outMap = new int[] {Types.VARCHAR};
		Object[] paramArray = new Object[] {null};
		
		Object[] executeProcedure = null;
		executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);//接收返回值
		String res = executeProcedure[0].toString();//结果
  }
}
