
package moredev.ldgclass.writebackerp;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author 李帝光
 * 2025-08-15
 */
public class WriteBackProdInStock implements Job {
    private static final Logger LOGGER = LoggerFactory.getLogger(WriteBackProdReport.class);
    
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	// TODO
      
  }
}
