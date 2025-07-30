package moredev.agv.container.port.http;

import cn.hutool.core.convert.Convert;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.model.entity.AgvHttpLog;
import moredev.agv.container.BussContainer;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 
 * @Title AGV任务完成回调
 * @description AGV任务完成回调
 * @ClassName BussAgvCallBack.java
 * @author mkc
 * @version 1.0 developer 2023年6月9日 下午5:50:44 created
 * @see BussAgvCallBack.java
 * @since 2023年6月9日 下午5:50:44
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class BussAgvCallBack {
	private final Logger log = LoggerFactory.getLogger(This.class);
	
	public Map<String, String> agvCallBack(String paramJson) {
		//手动事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> resMap = new HashMap<>();
		resMap.put("RESULT", "OK");
		resMap.put("MSG", "AGV任务完成回调成功！");
		BussContainer bussContainer = new BussContainer();
		try {
			transactionStatus = transactionManager.getTransaction();
			Map<String,Object> paramMap = JsonKit.jsonToMap(paramJson, String.class, Object.class);
			String taskType = Convert.toStr(paramMap.get("TASKTYPE"),"");
			String result = Convert.toStr(paramMap.get("RESULT"),"");
			AgvHttpLog agvHttpLog = new AgvHttpLog();
			agvHttpLog.setId(IdKit.simpleUUID());
			agvHttpLog.setCreateTime(DateKit.currentTime());
			agvHttpLog.setReqdata(paramJson);
			agvHttpLog.setMethod("agvCallBack");
			agvHttpLog.setType(taskType);
			agvHttpLog.setUrl("/n2base-osb/http/interface/agvCallBack");
			agvHttpLog.setDataAuth(Convert.toStr(paramMap.get("DATA_AUTH"),""));
			//只有AGV执行成功了才进行后续逻辑处理
			if("OK".equals(Convert.toStr(result, ""))) {
				//TODO TASKTYPE值还不确定，先用数字
				//0容器不放入堆垛区 1容器放入堆垛区 2容器从堆垛区入库 3调拨 4备库位物料移至主库位
				if("0".equals(taskType)) {
					resMap = bussContainer.containerIn(paramMap);
				}else if("1".equals(taskType)) {
					resMap = bussContainer.containerInStacking(paramMap);
				}else if("2".equals(taskType)) {
					resMap = bussContainer.containerStackingIn(paramMap);
				}else if("3".equals(taskType)) {
					resMap = bussContainer.containerTransfer(paramMap);
				}else if("4".equals(taskType)) {
					resMap = bussContainer.containerBackToMain(paramMap);
				}
			}
			//TODO 执行失败的时候，库位占用情况需要删除吗
			//异常返回则回滚
			if("NG".equals(resMap.get("RESULT"))) {
				transactionManager.rollback(transactionStatus);
			}else {
				transactionManager.commit(transactionStatus);
			}
			//记录接口日志
			daoSupport.insert(agvHttpLog);
		}catch(Exception e) {
			transactionManager.rollback(transactionStatus);
			log.error("AGV任务完成回调异常:",e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "AGV任务完成回调异常！" + e.getMessage());
		}
		return resMap;
	}

}
