
package moredev.baseinfo.systemtask.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

import java.util.List;
import java.util.Map;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

/**
 * @Title 定时清理表数据触任务
 * @Description 定时清理表数据触任务
 * @ClassName DeleteTableDataJobx
 * @Author wzy
 * @Copyright: Copyright © 2012-2020 morewis
 * @ChangeLog: 2022-11-1 wzy 创建类
 */
public class DeleteTableDataJobx implements Job {
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		// TODO
		// 删除指令历史记录表 7天前的数据
		if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			ServiceFacade.getDaoSupport()
			.executeSQL("DELETE FROM T_FW_TASK_OPT_LOG WHERE CREATE_TIME < NOW()- (7||'day' )::INTERVAL");
			ServiceFacade.getDaoSupport()
					.executeSQL("DELETE FROM T_FW_TASK_LOG WHERE CREATE_TIME < NOW()- (7||'day' )::INTERVAL");
			ServiceFacade.getDaoSupport()
					.executeSQL("DELETE FROM T_FW_TASK_PROC_LOG WHERE CREATE_TIME < NOW()- (7||'day' )::INTERVAL");
			ServiceFacade.getDaoSupport()
					.executeSQL("DELETE FROM T_FW_TASK_PROC_PARA_LOG WHERE CREATE_TIME < NOW()- (7||'day' )::INTERVAL");
			// 删除pda 接口log记录 7天前的数据
			ServiceFacade.getDaoSupport()
					.executeSQL("DELETE FROM T_PDA_HTTP_LOG WHERE CREATE_TIME < NOW()- (7||'day' )::INTERVAL");
			// 删除供应链 接口log记录 7天前的数据
			ServiceFacade.getDaoSupport()
					.executeSQL("DELETE FROM T_SCM_HTTP_LOG WHERE CREATE_TIME < NOW()- (7||'day' )::INTERVAL");
		} else {
			ServiceFacade.getDaoSupport().executeSQL("DELETE FROM T_FW_TASK_OPT_LOG WHERE CREATE_TIME < SYSDATE-7");
			ServiceFacade.getDaoSupport().executeSQL("DELETE FROM T_FW_TASK_LOG WHERE CREATE_TIME < SYSDATE-7");
			ServiceFacade.getDaoSupport().executeSQL("DELETE FROM T_FW_TASK_PROC_LOG WHERE CREATE_TIME < SYSDATE-7");
			ServiceFacade.getDaoSupport()
					.executeSQL("DELETE FROM T_FW_TASK_PROC_PARA_LOG WHERE CREATE_TIME < SYSDATE-7");
			// 删除pda 接口log记录 7天前的数据
			ServiceFacade.getDaoSupport().executeSQL("DELETE FROM T_PDA_HTTP_LOG WHERE CREATE_TIME < SYSDATE - 7");
			// 删除供应链 接口log记录 7天前的数据
			ServiceFacade.getDaoSupport().executeSQL("DELETE FROM T_SCM_HTTP_LOG WHERE CREATE_TIME < SYSDATE - 7");
		}
		// 删除导入临时表
		if ("oracle".equals(ServiceFacade.getDaoSupport().getDbType().getName())
				|| "dm".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			List<Map<String, Object>> mList = ServiceFacade.getDaoSupport()
					.queryForMapList("SELECT 'DROP TABLE ' || TABLE_NAME SQL_TEXT \n " + "    FROM USER_TABLES\n"
							+ "   WHERE TABLE_NAME LIKE 'TMP_IMP%'\n" + "     AND LAST_ANALYZED < SYSDATE - 1");
			if (mList != null && mList.size() > 0) {
				for (Map<String, Object> mMap : mList) {
					ServiceFacade.getDaoSupport().executeSQL(StrKit.toString(mMap.get("SQL_TEXT")));
				}
			}
		}
		
		// 删除导入临时表
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			List<Map<String, Object>> mList = ServiceFacade.getDaoSupport()
					.queryForMapList("SELECT 'DROP TABLE ' || TABLE_NAME SQL_TEXT \n " + "    FROM USER_TABLES\n"
							+ "   WHERE TABLE_NAME LIKE 'TMP_IMP%'\n" + "     AND LAST_ANALYZED < NOW() - 1");
			if (mList != null && mList.size() > 0) {
				for (Map<String, Object> mMap : mList) {
					ServiceFacade.getDaoSupport().executeSQL(StrKit.toString(mMap.get("SQL_TEXT")));
				}
			}
		}
	}
}
