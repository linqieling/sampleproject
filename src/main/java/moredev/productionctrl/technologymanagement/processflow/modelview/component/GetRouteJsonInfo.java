
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
/**
 *
 * @author 黄琦杰
 * 2023-01-17
 */
public class GetRouteJsonInfo implements FuncService
{
	@Autowired
	private TechnicsService technicService = new TechnicsService();
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		String requestPostData = context.getRequestPostData();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		JSONObject requestData = new JSONObject(requestPostData);
		String techId = requestData.optString("techId");
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("routeJson", technicService.getRouteJsonInfo(techId));
		resultMap.put("technicsModel", technicService.findCoTechnicsModelVoListByTechId(techId));
		return (T) Result.success("查询成功", resultMap);
	}
}
