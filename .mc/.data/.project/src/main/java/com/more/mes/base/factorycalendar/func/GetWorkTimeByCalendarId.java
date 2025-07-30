
package com.more.mes.base.factorycalendar.func;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.buss.db.factorycalendar.CalendarWorkTime;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.factorycalendar.dao.FactoryCalendarDao;

public class GetWorkTimeByCalendarId implements FuncService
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
		JSONObject dataJo = new JSONObject(requestPostData);
		String calendarId = dataJo.optString("calendarId");
		FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
		if (StrKit.isBlank(calendarId)) {
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("日历Id不能为空", "default_module"));
		}
		List<CalendarWorkTime> workTimes = factoryCalendarDao.getCalendarWorkTimeByCalendarId(calendarId);
		return (T) Result.success(workTimes);
	}
}
