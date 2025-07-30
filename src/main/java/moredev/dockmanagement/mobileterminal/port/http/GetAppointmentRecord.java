
package moredev.dockmanagement.mobileterminal.port.http;

import org.json.JSONObject;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

import moredev.dockmanagement.business.model.entity.DockCarAppoint;

/**
 *
 * 根据主键获取预约单据详情
 * 
 * @author 黄琦杰 2023-12-21
 */
public class GetAppointmentRecord implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String requestPostData = context.getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		String id = jo.optString("id");
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		DockCarAppoint dockCarAppoint = daoSupport.find(id, DockCarAppoint.class);
		return Result.success(dockCarAppoint);
	}

}
