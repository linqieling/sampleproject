package com.more.mes.base.wms.outmoinfo.tigger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import net.bytebuddy.asm.Advice.This;
/**
 * 
 * @Title JIT备料定时任务
 * @description JIT备料定时任务
 * @ClassName OutMoInfoTime.java
 * @author mkc
 * @version 1.0 developer 2023年4月13日 上午10:35:22 created
 * @see OutMoInfoTime.java
 * @since 2023年4月13日 上午10:35:22
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class OutMoInfoTime implements Job {
	private Logger log = LoggerFactory.getLogger(This.class);
	
	/**
	 * ExecutionWorkContext 任务执行上下文
	 *  Map<String,Object> params 传人参数
	 *  Object result 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
//		JdbcTransactionManager transactionManager = null;
//		JdbcTransactionStatus transactionStatus = null;
//		JdbcTransactionDefinition transactionDefinition = null;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
		Map<String, Object> params = new HashMap<>();
		try {
			//获取未关结的制令单
			// 2024年4月28日 ztf bug:38004 前置查询条件,避免过长循环
			String sql = "";
			if ("pg".equals(dbType)) {
				sql = "select\n" +
						"\tMO_NUMBER \n" +
						"from\n" +
						"\tT_PM_MO_BASE T\n" +
						"where\n" +
						"\tT.STATUS <> '3'\n" +
						"\tand exists (\n" +
						"\tselect\n" +
						"\t\t1\n" +
						"\tfrom\n" +
						"\t\tT_SYS_PARAMETER_INI T2\n" +
						"\twhere\n" +
						"\t\tT2.VR_CLASS = 'WMS032'\n" +
						"\t\tand T2.DATA_AUTH = T.DATA_AUTH\n" +
						"\t\tand T2.VR_VALUE <> '0')\n" +
						"\tand exists (\n" +
						"\tSELECT 1\n" +
						"                FROM V_W_OUT_MO_INFO A\n" +
						"                LEFT JOIN T_WMS_OUT_MO_CONFIG B\n" +
						"                  ON A.\"PRODUCT_STEP\" = B.PRODUCT_STEP\n" +
						"                 AND A.\"DATA_AUTH\" = B.DATA_AUTH\n" +
						"               WHERE A.\"PLAN_START_TIME\" < NOW()::TIMESTAMP + (COALESCE(B.ADVANCE_TIME, 0)||'HOUR')::INTERVAL\n" +
						"                 AND A.\"MO_NUMBER\" = COALESCE(T.MO_NUMBER , A.\"MO_NUMBER\")\n" +
						"                 AND COALESCE(A.\"WOM_ID\", 'N') = CASE\n" +
						"                       WHEN B.IS_AUTO = '0' THEN\n" +
						"                        A.\"WOM_ID\"\n" +
						"                       ELSE\n" +
						"                        COALESCE(A.\"WOM_ID\", 'N')\n" +
						"                     END\n" +
						"                 AND B.IS_OPEN = 'Y'\n" +
						"\t)";
			} else {
				sql = "select\n" +
						"\tMO_NUMBER \n" +
						"from\n" +
						"\tT_PM_MO_BASE T\n" +
						"where\n" +
						"\tT.STATUS <> '3'\n" +
						"\tand exists (\n" +
						"\tselect\n" +
						"\t\t1\n" +
						"\tfrom\n" +
						"\t\tT_SYS_PARAMETER_INI T2\n" +
						"\twhere\n" +
						"\t\tT2.VR_CLASS = 'WMS032'\n" +
						"\t\tand T2.DATA_AUTH = T.DATA_AUTH\n" +
						"\t\tand T2.VR_VALUE <> '0')\n" +
						"\tand exists (\n" +
						"\tSELECT 1\n" +
						"                FROM V_W_OUT_MO_INFO A\n" +
						"                LEFT JOIN T_WMS_OUT_MO_CONFIG B\n" +
						"                  ON A.PRODUCT_STEP = B.PRODUCT_STEP\n" +
						"                 AND A.DATA_AUTH = B.DATA_AUTH\n" +
						"               WHERE A.PLAN_START_TIME < SYSDATE + NVL(B.ADVANCE_TIME, 0)\n" +
						"                 AND A.MO_NUMBER = NVL(T.MO_NUMBER , A.MO_NUMBER)\n" +
						"                 AND NVL(WOM_ID, 'N') = CASE\n" +
						"                       WHEN B.IS_AUTO = '0' THEN\n" +
						"                        WOM_ID\n" +
						"                       ELSE\n" +
						"                        NVL(WOM_ID, 'N')\n" +
						"                     END\n" +
						"                 AND B.IS_OPEN = 'Y'\n" +
						"\t)";
			}
			// List<PmMoBase> moList = daoSupport.queryForBeanList("SELECT T.MO_NUMBER FROM T_PM_MO_BASE T WHERE T.STATUS <> '3' ", PmMoBase.class);
			List<PmMoBase> moList = daoSupport.queryForBeanList(sql, PmMoBase.class);
			if (moList != null && !moList.isEmpty()) {
				for (int i = 0; i < moList.size(); i++) {
//					transactionDefinition = context.getTransactionSupport().getTransactionDefinition();
//					transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
//					transactionManager = context.getTransactionSupport().getTransactionManager();
//					transactionStatus = transactionManager.getTransaction(transactionDefinition);
					//调用存储过程
					params = new HashMap<>();
					params.put("M_MO", moList.get(i).getMoNumber());
					Map<String, Object> producerResMap = daoSupport.executeProcedure("P_W_OUT_MO_INFO_TIME", params);
					String res = StrKit.toString(producerResMap.get("RES"));
					if (!"OK".equals(res)) {
						// transactionManager.rollback(transactionStatus);
						log.error("---error--- \r\n{}", res);
					}
//					else {
//						transactionManager.commit(transactionStatus);
//					}
				}
			}
		} catch (Exception e) {
			log.error("JIT备料定时任务异常:",e);
			throw new JobExecutionException("入参：" + params + ";原因：" + e.getMessage());
		}
	}
}
