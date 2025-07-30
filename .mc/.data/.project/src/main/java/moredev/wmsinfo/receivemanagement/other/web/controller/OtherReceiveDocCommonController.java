package moredev.wmsinfo.receivemanagement.other.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import moredev.wmsinfo.receivemanagement.other.model.vo.ResponseVo;
import moredev.wmsinfo.receivemanagement.other.service.OtherReceiveDocService;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年9月16日 下午4:20:32
 */
@RestController
@RequestMapping("/webmvc/api/wms/otherReceive")
public class OtherReceiveDocCommonController {

	private OtherReceiveDocService otherReceiveDocService = new OtherReceiveDocService();

	/**
	 * 
	 * @Description:TODO
	 * @author hqj
	 * @date 2022年9月16日 下午4:21:22
	 * @param id
	 * @return
	 */
	@PutMapping("/close/{id}")
	@ResponseBody
	public Object closeOtherReceiveDoc(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		if (otherReceiveDocService.dataValidate(id, dataAuth)) {
			otherReceiveDocService.closeReceiveDocById(id, userPrincipal);
			return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
		} else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("物料未交接完成，不允许关结", "default_module"));
		}
	}

	@GetMapping("/get/{id}")
	@ResponseBody
	public List<SelectorDataSourceVo> get(@PathVariable("id") String id) {
		List<SelectorDataSourceVo> queryForBeanList = otherReceiveDocService.getSelectorList();
		return queryForBeanList;
	}
 
	@PostMapping("/getResponse")
	public Object getResponse() {
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(requestPostData);
		String docNumber = (String) jsonObject.get("docNumber");
		String message = (String) jsonObject.get("message");
		ResponseVo responseVo = otherReceiveDocService.getResponse(docNumber, message, dataAuth);
		return Result.success(responseVo);
	}

}
