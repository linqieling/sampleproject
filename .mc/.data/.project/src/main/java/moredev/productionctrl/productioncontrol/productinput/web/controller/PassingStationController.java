package moredev.productionctrl.productioncontrol.productinput.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.productionctrl.productioncontrol.model.entity.WipDcItemInfo;
import moredev.productionctrl.productioncontrol.productinput.model.form.ProductInputForm;
import moredev.productionctrl.productioncontrol.productinput.service.IPassIngStationService;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 
 * @ClassName: ProductInputController
 * @Description: 产品投入controller
 * @author wangxiang
 * @date 2023-04-03 14:21:39
 */

@RestController
@RequestMapping("/webmvc/api/passingStation")
public class PassingStationController {

	@Autowired
	private IPassIngStationService passingStation;


	/**
	 * 
	 * @MethodName: getTrackingInfo
	 * @Description: 获取制令单等信息
	 * @author WZY
	 * @return Object
	 * @date 2023-04-7 19:21:19
	 */
	@PostMapping("/getTrackingInfo")
	@ResponseBody
	public Object getTrackingInfo(@RequestBody ProductInputForm form) {
		return passingStation.getTrackingInfo(form);
	}

	/**
	 * 
	 * @MethodName: 校验输入的是否是不良代码
	 * @Description:
	 * @author WZY
	 * @return Object
	 * @date 2023-04-7 19:21:19
	 */
	@PostMapping("/checkErrorCode")
	@ResponseBody
	public Object checkErrorCode(@RequestBody ProductInputForm form) {
		return passingStation.checkErrorCode(form);
	}

	/**
	 * 
	 * @MethodName: checkDcItem
	 * @Description: 校验是否存在数采项目
	 * @author WZY
	 * @return Object
	 * @date 2023-04-7 19:21:19
	 */
	@PostMapping("/checkDcItem")
	@ResponseBody
	public Object checkDcItem(@RequestBody ProductInputForm form) {
		return passingStation.checkDcItem(form);
	}

	/**
	 * 
	 * @MethodName: saveProDcItem
	 * @Description: 保存产品数采项目
	 * @author WZY
	 * @return Object
	 * @date 2023-04-10 19:21:19
	 */
	@PostMapping("/saveProDcItem")
	@ResponseBody
	public Object saveProDcItem(@RequestBody List<WipDcItemInfo> dcItemInfos) {
		return passingStation.saveProDcItem(dcItemInfos);
	}

	/**
	 * 
	 * @MethodName: passSaveSnAct
	 * @Description: 产品过站
	 * @author WZY
	 * @return Object
	 * @date 2023-04-10 19:21:19
	 */
	@PostMapping("/passSaveSnAct")
	@ResponseBody
	public Object passSaveSnAct(@RequestBody ProductInputForm form) {
		return passingStation.passSaveSnAct(form);
	}
    
	/**
	 * 
	 * @Description:根据工序Id获取产品过站数
	 * @author hqj
	 * @date 2023年9月18日 下午4:31:05
	 * @return
	 */
	@PostMapping("/getPassStationNum")
	@ResponseBody
	public Object getPassStationNum() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JSONObject postData = new JSONObject(requestPostData);
		String groupId = postData.optString("groupId");
		return Result.success(passingStation.getPassStationNum(groupId, userPrincipal.getDataAuth()));
	}

}
