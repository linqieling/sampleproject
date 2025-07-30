package moredev.suhclass.gatherinfo.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import moredev.suhclass.gatherinfo.dao.DetectionBuss;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 *
 * @author 苏航
 * 2025-02-14
 */
@RestController
@RequestMapping("/webmvc/api/detection")
public class DetectionController {

	private static final Logger LOGGER = LoggerFactory.getLogger(DetectionController.class);

	@Autowired
	private DetectionBuss detectionBuss;

	/**
	* 电测信息保存
	* @return
	*/
	@PostMapping("/electricalMeasurement")
	@ResponseBody
	public Object electricalMeasurement(@RequestBody Map<String, Object> map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return detectionBuss.saveNetWorkInfo(userPrincipal, map);
	}

	/**
	 * 关闭批次
	 * @return
	 */
	@PutMapping("/closeBatch/{batchNo}")
	public Object closeBatch(@PathVariable("batchNo") String batchNo) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return detectionBuss.closeBatch(userPrincipal, batchNo);
	}

	/**
	 * 批次维修
	 * @param map
	 * @return
	 */
	@PostMapping("/batchMaintenance")
	@ResponseBody
	public Object batchMaintenance() throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		return detectionBuss.batchMaintenance(userPrincipal, data);
	}

}
