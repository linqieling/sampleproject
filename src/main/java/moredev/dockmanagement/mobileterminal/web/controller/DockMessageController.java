package moredev.dockmanagement.mobileterminal.web.controller;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.CollKit;

import moredev.dockmanagement.business.service.DockCarAppointService;
import moredev.dockmanagement.business.service.impl.DockCarAppointServiceImpl;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年12月21日 下午2:06:37
 */
@RestController
@RequestMapping("/webmvc/api/railway")
public class DockMessageController {

	@Autowired
	DockCarAppointService dockCarAppointService = new DockCarAppointServiceImpl();
	
	/**
	 * 
	 * @Description:同步微信模板消息
	 * @author hqj
	 * @date 2023年12月22日 上午10:34:18
	 * @return
	 */
	@PostMapping("/syncWechatTemplate")
	@ResponseBody
	public Object syncWechatTemplate() {
		return dockCarAppointService.syncWechatTemplate();
	}

//	/**
//	 * 
//	 * @Description:测试
//	 * @author hqj
//	 * @date 2023年12月22日 上午10:34:18
//	 * @return
//	 */
//	@PostMapping("/test")
//	@ResponseBody
//	public Object test() {
//		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
//		JSONObject jo = new JSONObject(requestPostData);
//		String status = jo.optString("status");
//		DictData productDictData = ServiceFacade.getDictSource().getProductDictData("RAILWAY_PUSH_NODE", status,
//				"dock_management");
//		String dictVal = "";
//		if (null != productDictData) {
//			dictVal = productDictData.getValue();
//		}
//		return Result.success(dictVal);
//	}

	/**
	 * 
	 * @Description:同步微信模板消息
	 * @author hqj
	 * @date 2023年12月22日 上午10:34:18
	 * @return
	 */
	@PostMapping("/analysisContent")
	@ResponseBody
	public Object analysisTmplContent() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		List<String> res = new ArrayList<String>();
		List<String> analysisTmplContent = dockCarAppointService.analysisTmplContent(jo.optString("content"));
		List<String> analysisWechatTmplContent = dockCarAppointService
				.analysisTmplContent(jo.optString("wechatContent"));
		res = (List<String>) CollKit.union(analysisTmplContent, analysisWechatTmplContent);
		return Result.success(res);
	}
}

