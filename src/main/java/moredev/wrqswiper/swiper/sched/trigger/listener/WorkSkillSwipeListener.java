
package moredev.wrqswiper.swiper.sched.trigger.listener;

import com.more.fw.api.timer.ExecutionTriggerContext;
import com.more.fw.api.timer.JobListener;
import com.more.fw.api.timer.JobExecutionException;
/**
 *
 * @author 王锐奇
 * 2025-07-30
 */
public class WorkSkillSwipeListener implements JobListener {

    /**
     * 获取监听器名称.需要保证唯一性
     *
     * @return 监听器名称
     */
    public String getName() {
        return null;
    }

    /**
     * 当定时器任务每次被执行前调用
     *
     * @param context 触发器上下文信息
     */
    public void jobToBeExecuted(ExecutionTriggerContext context) {

    }


    /**
     * 当定时器任务被停止时调用.
     *
     * @param context 触发器上下文信息
     */
    public void jobExecutionVetoed(ExecutionTriggerContext context) {

    }


    /**
     * 当定时器任务每次被执行后调用，context为定时器上线文内容；
     * 其中定义一个对象 triggerResult，作为定时器的执行返回结果，用于接收如webService的返回值得内容；
     * 获取方式： TriggerExecuteResult result = context.getExecuteResult();
     *  自定义java类型执行结果 ：Map<String, Object> object = (Map<String, Object>) result.getResult();
     *  Http接口请求类型执行结果 ：org.apache.http.HttpResponse response = (HttpResponse) result.getResult();
     *  Webservice类型执行结构：需根据实际返回对象进行转换  Object obj = result.getResult();
     *
     * @param context      触发器上下文信息
     * @param jobException 任务执行异常
     */
    public void jobWasExecuted(ExecutionTriggerContext context, JobExecutionException jobException) {

    }
}
