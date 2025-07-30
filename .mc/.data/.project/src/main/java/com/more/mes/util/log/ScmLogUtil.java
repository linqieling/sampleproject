package com.more.mes.util.log;

import java.math.BigDecimal;
import java.util.Date;

import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.scm.ScmLog;

/**
 * @Title 供应链接口日志
 * @Description供应链接口日志
 * @ClassName ScmLogUtil
 * @Author wzy
 * @Copyright: Copyright © 2011-2020 morewis
 * @ChangeLog: 2022-11-10 wzy 创建类 
 *           
 */
public class ScmLogUtil {
	
	/**
	 * @MethodName: saveScmLog
	 * @Description:保存供应链接口信息
	 * @author wzy
	 * @date 2022-11-10
	 * @param dataAuth  组织机构
	 * @param deptId    部门id
	 * @param beginTime 开始时间
	 * @param endTime   结束时间
	 * @param className 调用接口类名
	 * @param reqdata   请求内容
	 * @param res       请求结果 1：成功 2：失败
	 * @param content   接口模块
	 * @param model     接口方法
	 * @param method
	 */
	public static void saveScmLog(String dataAuth,String deptId,Date beginTime,Date endTime,
			String className,String reqdata,String res,String content,String model,String method) {
		ScmLog log = new ScmLog();
		log.setDataAuth(dataAuth);
		log.setDeptId(deptId);
		log.setCreateTime(DateKit.currentTime());
		log.setClassName(className);
		log.setId(IdKit.simpleUUID());
		log.setEndTime(endTime);
		log.setReqdata(reqdata);
		log.setRes(res);
//		log.setTookTime(new BigDecimal(endTime.getTime() - beginTime.getTime()));
		log.setBeginTime(beginTime);
		log.setContent(content);
		log.setModel(model);
		log.setMethod(method);
		ServiceFacade.getDaoSupport().insert(log);
	}
}
