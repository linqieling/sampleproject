
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteLog;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
/**
 *
 * @author 黄琦杰
 * 2023-02-06
 */
public class GetFlowHistoryInfo implements FuncService
{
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
		String id = requestData.optString("id");
		CoTechnicsRouteLog coTechnicsRouteLog = technicService.getCoTechnicsRouteLog(id);
		return (T) Result.success(coTechnicsRouteLog);
	}
}
