
package com.more.mes.base.factorycalendar.func;

import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.factorycalendar.dao.FactoryCalendarDao;

public class CalendarTimeDel implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	String requestPostData = context.getRequestPostData(request);
    	String userId = context.getUserPrincipal().getUserId();
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	try {
    		JSONObject jsonObject = null;
    	    if(StrKit.isNotEmpty(requestPostData)) {
    	    	jsonObject = new JSONObject(requestPostData);
    	    }else {
    			return (T) Result.fail("参数不能为空");
    		}
    	    String id = jsonObject.optString("id");
    	    String[] ids = id.split(",");
    	    List<String> calendarIds = Arrays.asList(ids);
    	    FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
			String calendarDelSql = "DELETE FROM T_CO_CALENDAR WHERE ID = ?";
			String restDelSql = "DELETE FROM T_CO_CALENDAR_RESTTIME WHERE WORK_ID IN (SELECT ID FROM T_CO_CALENDAR_WORKTIME WHERE CALENDAR_ID = ?)";
			String workTimeDelSql = "DELETE FROM T_CO_CALENDAR_WORKTIME WHERE CALENDAR_ID = ?";
			for (String calendarId : calendarIds) {
				context.getDaoSupport().executeSQL(calendarDelSql, new Object[] { calendarId });
				context.getDaoSupport().executeSQL(restDelSql, new Object[] { calendarId });
				context.getDaoSupport().executeSQL(workTimeDelSql, new Object[] { calendarId });
			}
    	    return (T)Result.success("删除成功");
		} catch (Exception e) {
			// TODO: handle exception

			return (T)Result.fail("删除失败"+e.getMessage());
		}
	}
}
