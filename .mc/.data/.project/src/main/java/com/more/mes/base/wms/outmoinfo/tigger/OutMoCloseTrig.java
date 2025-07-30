package com.more.mes.base.wms.outmoinfo.tigger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;

/**
 * 
 * @Title JIT备料关结
 * @description JIT备料关结
 * @ClassName OutMoCloseTrig.java
 * @author mkc
 * @version 1.0 developer 2023年4月17日 上午9:00:34 created
 * @see OutMoCloseTrig.java
 * @since 2023年4月17日 上午9:00:34
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class OutMoCloseTrig implements Job {
	private Logger log = LoggerFactory.getLogger(This.class);
	
	/**
	 * ExecutionWorkContext 任务执行上下文
	 *  Map<String,Object> params 传人参数
	 *  Object result 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		try {
			//和前端计算不一致，先按照原来3.0逻辑处理
			//若计划量<2*(备料间隔/标准工时)，则当前备料数=计划量，下次备料数=0，累积备料数=计划量，下次备料时间为空，状态为关结
			daoSupport.executeSQL(" UPDATE T_WMS_OUT_MO_INFO\r\n" + 
					"   SET CURRENT_QTY = PLAN_QTY,\r\n" + 
					"       NEXT_QTY    = 0,\r\n" + 
					"       TOTAL_QTY   = PLAN_QTY,\r\n" + 
					"       NEXT_TIME   = NULL,\r\n" + 
					"       STATUS      = '3'\r\n" + 
					" WHERE STATUS <> '3'\r\n" + 
					"   AND PLAN_QTY < 2 * ((PREPARE_INTERVAL * 3600) / STANDARD_HOUR) ");
		} catch (Exception e) {
			log.error("JIT备料关结定时任务异常:",e);
			throw new JobExecutionException(e.getMessage());
		}
	}
}
