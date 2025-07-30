
package moredev.dockmanagement.mobileterminal.port.http;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.PagingUtils;
import moredev.dockmanagement.business.service.DockCarAppointService;
import moredev.dockmanagement.business.service.impl.DockCarAppointServiceImpl;

/**
 * 获取预约记录列表
 * 
 * @author 黄琦杰 2023-12-21
 */
public class GetAppointmentRecordList implements IHttpService<Object> {

	@Autowired
	DockCarAppointService dockCarAppointService = new DockCarAppointServiceImpl();

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String strJson = context.getRequestPostData();
		Map<String, Object> objectMap = JsonKit.jsonToMap(strJson, String.class, Object.class);
		String searchContent = StrKit.toString(objectMap.get("searchContent"));
		String pageSizeStr = StrKit.toString(objectMap.get("pageSize"));
		String unionId = StrKit.toString(objectMap.get("unionid"));
		String openId = StrKit.toString(objectMap.get("openid"));
		String index = StrKit.toString(objectMap.get("index"));
		if (StrKit.isBlank(openId)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("未获取到微信授权信息无法检索预约历史记录", "default_module"));
		}
		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSizeStr, 20));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSizeStr);

		return dockCarAppointService.getAppointHistoryList(searchContent, openId, unionId, queryPager);
	}

}
