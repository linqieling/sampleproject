package moredev.agv.container.port.http;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.annotation.DisableSysTransaction;

import net.bytebuddy.asm.Advice.This;

/**
 * 
 * @Title AGV任务完成回调
 * @description AGV任务完成回调
 * @ClassName AgvCallBack.java
 * @author mkc
 * @version 1.0 developer 2023年6月8日 上午10:21:05 created
 * @see AgvCallBack.java
 * @since 2023年6月8日 上午10:21:05
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class AgvCallBack implements IHttpService<Object> {
	private final Logger log = LoggerFactory.getLogger(This.class);
	
	//使用注解DisableSysTransaction可以禁用平台提供的默认事务
    @DisableSysTransaction
	@Override
	public Object exeFunc(IHttpServiceContext context) {
    	Map<String,String> resMap = new HashMap<>();
		try {
			String paramJson = context.parseRequestBodyAsJson();
			log.error("===============AGV任务完成回调回调入参：" + paramJson);
			BussAgvCallBack bussAgvCallBack = new BussAgvCallBack();
			return bussAgvCallBack.agvCallBack(paramJson);
		}catch(Exception e) {
			log.error("AGV任务完成回调异常:",e);
			resMap.put("RESULT", "NG");
			resMap.put("MSG", "AGV任务完成回调异常:" + e.getMessage());
			return resMap;
		}
	}

}
