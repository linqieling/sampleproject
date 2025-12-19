package moredev.suhclass.productclass.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.suhclass.productclass.service.WmsMergeInfoService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
*
* @author 苏航
* 2025-07-31
*/
@RestController
@RequestMapping("/webmvc/api/merge")
public class MergeItemController {

	@Autowired
	WmsMergeInfoService wmsMergeInfoService;
	
	/**
	 * 获取合并物料信息
	 * @return
	 */
	@PostMapping("/getMergeItemInfo")
	@ResponseBody
	public Response getItemInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(wmsMergeInfoService.getMergeItemInfo(data));
	}

	/**
	 * 获取合并物料信息
	 * @return
	 */
	@PostMapping("/mergeItem")
	@ResponseBody
	public Response mergeItem() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(wmsMergeInfoService.mergeItem(data,userPrincipal));
	}

	/**
	 * 获取包装物料信息
	 * @return
	 */
	@PostMapping("/getPackItemInfo")
	@ResponseBody
	public Response getPackItemInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(wmsMergeInfoService.getPackItemInfo(data));
	}

	/**
	 * 获取容器物料信息
	 * @return
	 */
	@PostMapping("/getContainerInfo")
	@ResponseBody
	public Response getContainerInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(wmsMergeInfoService.getContainerInfo(data));
	}
}
