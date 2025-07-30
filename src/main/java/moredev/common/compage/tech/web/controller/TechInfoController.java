package moredev.common.compage.tech.web.controller;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;

import moredev.common.compage.tech.service.ITechService;

@RestController
@RequestMapping("/webmvc/api/TechPhotoInfoController")
public class TechInfoController {

	@Autowired
	private ITechService techService;
	/**
	 * 
	 * @Description:根据工艺ID获取工艺信息
	 * @author wzy
	 * @date 2023年6月26日
	 * @return
	 */
	@PostMapping("/getTechPhotoInit")
	@ResponseBody
	public Result getTechPhotoInit() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String id = data.optString("id");
		Map<String, Object> techPhoto = techService.getTechPhotoInit(id);
		return Result.success("success", techPhoto);
	}

}
