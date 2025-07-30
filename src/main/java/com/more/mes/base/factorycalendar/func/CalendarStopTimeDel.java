
package com.more.mes.base.factorycalendar.func;

import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;
import org.springframework.ui.Model;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

public class CalendarStopTimeDel implements FuncService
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
    	    String delSql = "DELETE FROM T_CO_CALENDAR_STOP_TIME WHERE ID = ?";
    	    for (String string : calendarIds) {
				context.getDaoSupport().executeSQL(delSql,new Object[] {string});	
			}
    	    return (T)Result.success("删除成功");
		} catch (Exception e) {
			// TODO: handle exception
			return (T)Result.fail("删除失败"+e.getMessage());
		}
		
	}
}
