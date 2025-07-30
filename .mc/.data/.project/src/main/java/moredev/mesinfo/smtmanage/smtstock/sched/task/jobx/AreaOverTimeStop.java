
package moredev.mesinfo.smtmanage.smtstock.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;

import java.sql.Types;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 *
 * @author yhp
 * 2023-04-06
 */
public class AreaOverTimeStop implements Job {
	private Logger logging = LoggerFactory.getLogger(This.class);
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	 String dataSource = "P_SC_STOPTIME_AREA";
		int[] outMap = new int[] {Types.VARCHAR};
		Object[] paramArray = new Object[] {""};
		
		Object[] executeProcedure = null;
		try {
			executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);//接收返回值
			String res = executeProcedure[0].toString();//结果
			logging.error("========AreaOverTimeStop=======" + res);
		}catch (Exception e) {
			logging.error(e.getMessage());
		}
  }
}
