package moredev.productionctrl.packagemanage.web.handler;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.productionctrl.packagemanage.service.TechItemRuleService;

@RestController
@RequestMapping("/webmvc/api/cotechitemrule")
public class CoTechItemRuleConterller {
	
	@Autowired
	TechItemRuleService techItemRuleService;
	
	/**@Description:关键物料管控复制功能
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月16日 
	 */
	@PostMapping("/duplicateCotecItem")
    public Response duplicateCotecItem(@RequestBody Map<String, Object> map) {
		
		
		return techItemRuleService.duplicateCotecItem(map);	
		
		
	}
	/**@Description: 物料关联  关联功能
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月22日 
	 */
	@PostMapping("/materialAssociation")
	public Response materialAssociation(@RequestBody Map<String, Object> map) {
		
		return techItemRuleService.materialAssociation(map);	
	}
	
	/**@Description: 物料关联  关联功能
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月22日 
	 */
	@PostMapping("/unbindingSn")
	public Response unbindingSn(@RequestBody Map<String, Object> map) {
		
		return techItemRuleService.unbindingSn(map);	
	}
	
	/**@Description: 物料关联  ，批量解绑功能
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月22日 
	 */
	@PostMapping("/deleteDescription")
	public Response deleteDescription(@RequestBody Map<String, Object> map) {
		
		return techItemRuleService.deleteDescription(map);	
	}
	
	/**@Description: 检测物料个体关联规则是否重复
	 * @param 
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author yjh
	 * @date 2023年11月1日 
	 */
	@PostMapping("/checkCoTechItemRule")
	@ResponseBody
	public Response checkCoTechItemRule() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JSONObject data = new JSONObject(requestPostData);
		String itemCodeId = data.optString("itemCodeId");
		String isEnabled = data.optString("isEnabled");// 启用规则
		// 开启校验
		int count = 0;
		// 查找是否有满足的条件，默认是有开启条件的
		if("Y".equals(isEnabled)) {
			count = techItemRuleService.getExistByRuleIdAndEnabled(itemCodeId,isEnabled,userPrincipal.getDataAuth(),null);
		}
		if(count > 0) {// 存在
			return Result.fail("该物料料号已存在开启的关键物料个体规则");
		}else {// 不存在，则会调用服务接口
			return Result.success("该物料料号不存在开启的关键物料个体规则");
		}
	}

}
