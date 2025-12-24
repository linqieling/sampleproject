package moredev.suhclass.productclass.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.suhclass.productclass.service.PrintDcSnService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author 苏航  
 * 2025-05-19
 */
@RestController
@RequestMapping("/webmvc/api/printdc")
public class PrintDcSnController {

	@Autowired
	private PrintDcSnService printDcSnService;

	/**
	* 生成电测sn
	* @return
	*/
	@PostMapping("/createDcSn")
	@ResponseBody
	public Response createDcSn() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(printDcSnService.createDcSn(data, userPrincipal));
	}
	
	

	/**
	 * 生成电测sn 新
	 * @return
	 */
	@PostMapping("/createDcSnNew")
	@ResponseBody
	public Response createDcSnNew() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(printDcSnService.createDcSnNew(data, userPrincipal));
	}
	
	
	
	/**
	 * 对标标签过站
	 * @return
	 */
	@PostMapping("/dbTransit")
	@ResponseBody
	public Response dbTransit() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(printDcSnService.dbTransit(data, userPrincipal));
	}


	

	/** 
	 * 单个模板ID查询
	 * @return
	 */
	@PostMapping("/singlePrint")
	@ResponseBody
	public Response singlePrint() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(printDcSnService.singlePrint(data, userPrincipal));
	}



	/**
	 * 根据批次号查找物料版本
	 * @return
	 */
	@PostMapping("/printVersion")
	@ResponseBody
	public Response printVersion() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return Result.success(printDcSnService.printVersion(data));
	}

}
