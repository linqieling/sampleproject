
package moredev.dockmanagement.mobileterminal.port.http;

import org.json.JSONObject;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.PagingUtils;
import moredev.dockmanagement.business.service.DockCarAppointService;
import moredev.dockmanagement.business.service.impl.DockCarAppointServiceImpl;

/**
 *
 * 获取通知列表
 * 
 * @author 黄琦杰 2023-12-29
 */
public class GetNoticeList implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String requestPostData = context.getRequestPostData();
		JSONObject requestJo = new JSONObject(requestPostData);
		String unionId = requestJo.optString("unionid");
		String index = requestJo.optString("index");
		String pageSize = requestJo.optString("pageSize");
		String openId = requestJo.optString("openid");
		if (StrKit.isBlank(unionId)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("未获取到微信授权信息无法检索消息公告:unionid", "default_module"));
		}
		DockCarAppointService dockCarAppointService = new DockCarAppointServiceImpl();
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);
		return dockCarAppointService.getMessageList(null, unionId, queryPager);
	}

}
