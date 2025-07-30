package moredev.mesinfo.productionplan.productiontasks.web.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.mesinfo.productionplan.productiontasks.model.vo.SaveRapidOnLineVo;
import moredev.mesinfo.productionplan.productiontasks.service.MoOnlineServiceImpl;

@RestController
@RequestMapping("/webmvc/api/moOnline")
public class MoOnlineContorller {
	@Autowired
	private MoOnlineServiceImpl onlineServiceImpl;

	/**
	 * 
	 * @Description: 制令单下线
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/downLineDevice")
	@ResponseBody
	public Object downLineDevice(@RequestBody List<String> moList) {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		return onlineServiceImpl.downLineDevice(moList);
	}

	/**
	 * 
	 * @Description: 快速转产-加载异同信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/rapidOnLineDevices")
	@ResponseBody
	public Object rapidOnLineDevices() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return onlineServiceImpl.rapidOnLineDevices(data);
	}

	/**
	 * 
	 * @Description: 快速转产-保存
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/SaveRapidDevicesInfo")
	@ResponseBody
	public Object SaveRapidDevicesInfo(@RequestBody SaveRapidOnLineVo saveRapidOnLineVo) {

		return onlineServiceImpl.SaveRapidDevicesInfo(saveRapidOnLineVo);
	}
	
	/**
	 * 
	 * @Description: 获取制令单信息
	 * @author yhp
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getAreaInfoById")
	public Result get(@RequestBody CoArea coArea) {
		Map<String, Object> localCoAreaMap = new HashMap<String, Object>();
		try {
			localCoAreaMap = onlineServiceImpl.getAreaInfoById(coArea.getId());

		}catch (Exception e) {
			return Result.success("fail", localCoAreaMap);
		}

		return Result.success("success", localCoAreaMap);
	}
}
