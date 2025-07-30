package com.more.mes.util.log;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.operateloger.SysTableChangeLog;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Title 添加进操作日志表
 * @Description 将对数据库进行操作的记录写进操作日志表
 * @ClassName TableOperateLoger
 * @Author wzy
 * @Copyright: Copyright © 2011-2020 morewis
 * @ChangeLog: 2022-8-16 wzy 创建类
 * 
 */
public class TableOperateLoger {
	private static final Logger LOGGER = LoggerFactory.getLogger(TableOperateLoger.class);

	/**
	 * @Description: 添加进操作日志表
	 * @Param: dataAuth 组织机构
	 * @Param: tableName 持久模型表名称
	 * @Param: empId 员工id
	 * @Param: empName 员工名称
	 * @Param: opType 操作类型 1新增 2修改 3删除
	 * @Param: opContent 操作内容 - json数据
	 * @Param: sourceCode 操作来源类
	 * @Param: sourceDataId 操作记录ID
	 * @Param: sourceType 操作来源 1：电脑 2：pda
	 * @Author: wzy
	 * @ChangeLog: 2022-8-15 wzy 创建方法
	 */
	public static void SaveTablerOperateLog(String tableName, String dataAuth, String empId, String empName,
			String opType, String opContent, String sourceCode, String sourceDataId, String sourceType) {
		SysTableChangeLog tableChangeLog = new SysTableChangeLog();
		tableChangeLog.setId(IdKit.simpleUUID());
		tableChangeLog.setCreateTime(DateKit.currentTime());
		tableChangeLog.setDataAuth(dataAuth);
		tableChangeLog.setOpContent(opContent);
		tableChangeLog.setCreateUser(empId);
		tableChangeLog.setEmpName(empName);
		tableChangeLog.setOpType(opType);
		tableChangeLog.setSourceCode(sourceCode);
		tableChangeLog.setSourceDataId(sourceDataId);
		tableChangeLog.setSourceType(sourceType);
		tableChangeLog.setTableName(tableName);
		ServiceFacade.getDaoSupport().insert(tableChangeLog);
	}

	/**
	 * 电脑端 日志写入通用方法
	 * 
	 * @param userPrincipal UserPrincipal对象
	 * @param object        具备id 后的Domain对象（针对新增需先调用daoSupport.insert方法后返回的Domain对象）
	 * @param sourceCode    操作来源类
	 * @param optype        操作类型 1新增 2修改 3删除
	 * @Author: hqj
	 * @ChangeLog: 2022-8-17 hqj 创建方法
	 */
	public static void SaveTablerOperateLogForCom(UserPrincipal userPrincipal, BaseDomain object, String sourceCode,
			String optype) {
		String dataAuth = "";
		String userId = "";
		String userName = "";
		// 匿名登录时 userPrincipal可能为空 ，需要对该对象进行非空判断，防止报错
		if (userPrincipal != null) {
			dataAuth = userPrincipal.getDataAuth();
			userId = userPrincipal.getUserId();
			userName = userPrincipal.getUserDetails().getName();
		}
		String sourceDataId = object.getId();
		String tableName = object.getClass().getAnnotation(Table.class).value();
		String opContent = "";
		try {
			opContent = JsonKit.toJson(object);
		} catch (JsonProcessingException e) {
			LOGGER.error(e.toString());
			LOGGER.error(e.getCause().toString());
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			// 操作类型为删除时，将opContent 赋值为空
			if (optype.equals("3")) {
				opContent = "";
			}
			SaveTablerOperateLog(tableName, dataAuth, userId, userName, optype, opContent, sourceCode, sourceDataId,
					"1");
		}

	}
	

	

	
}
