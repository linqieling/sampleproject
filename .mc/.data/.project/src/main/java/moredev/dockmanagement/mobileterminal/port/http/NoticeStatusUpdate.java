
package moredev.dockmanagement.mobileterminal.port.http;

import org.json.JSONObject;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * 通知消息状态（已读/未读）更新
 * 
 * @author 黄琦杰 2023-12-29
 */
public class NoticeStatusUpdate implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String requestPostData = context.getRequestPostData();
		JSONObject requestJo = new JSONObject(requestPostData);
		String id = requestJo.optString("id");
		// 消息状态 保留字段、后续可用于做标为未读等功能的接口
		String status = requestJo.optString("status", "Y");
		if (StrKit.isBlank(id)) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("单据主键不能为空", "default_module"));
		}
		String updateSql = "UPDATE T_DOCK_MESSAGE SET IS_READ = ? WHERE ID = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.executeSQL(updateSql, new Object[] { status, id });
		return Result.success();
	}

}
