
package moredev.dockmanagement.mobileterminal.port.http;

import org.json.JSONObject;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;

import moredev.dockmanagement.mobileterminal.utils.RailWayCommonUtil;

/**
 * 预约单据保存
 * 
 * @author 黄琦杰 2023-12-21
 */
public class SaveAppointmentRecord implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String requestPostData = context.getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		RailWayCommonUtil rwcu = new RailWayCommonUtil();
		return rwcu.dockCarAppointSave(jo);
	}

}
