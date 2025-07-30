
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
/**
 *
 * @author 黄琦杰
 * 2023-01-13
 */
public class DelTechnicsInfo implements FuncService
{
	TechnicsService technicsService = new TechnicsService();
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
		JSONArray ids = requestData.getJSONArray("id");
		for (int i = 0; i < ids.length(); i++) {
			String techId = ids.getString(i);
			long count = technicsService.getMoOnlineCount(techId);
			if (count > 0) {
				CoTechnics coTechnics = technicsService.getTechnicsById(techId);
				return (T) Result.fail("删除失败，" + coTechnics.getTechnicsCode()+ "被上线制令单占用，不能删除");
			}

			count = technicsService.getPreposeTechCount(techId);
			if (count > 0) {
				CoTechnics coTechnics = technicsService.getTechnicsById(techId);
				return (T) Result.fail("删除失败，" + coTechnics.getTechnicsCode() + "被引用为前置工艺，不能删除");
			}
		}
		technicsService.deleteByTechnicsIds(ids);
		return (T) Result.success("删除成功");
	}
}
