
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.productionctrl.technologymanagement.processflow.model.vo.TechnicsInfoVo;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;

public class GetTechnicsInfo implements FuncService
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
		String dataAuth = userPrincipal.getDataAuth();
		JSONObject requestData = new JSONObject(requestPostData);
		String techId = requestData.optString("techId");
		TechnicsInfoVo technicsInfoVo = technicService.getTechnicsInfo(techId, userPrincipal);
		return (T) Result.success(technicsInfoVo);
	}
}
