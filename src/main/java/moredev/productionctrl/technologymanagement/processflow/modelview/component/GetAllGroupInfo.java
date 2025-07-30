
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import moredev.configinfo.processconfiguration.operationinformation.model.vo.CoGroupVo;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
/**
 *  获取工序信息
 * @author 黄琦杰
 * 2023-01-06
 */
public class GetAllGroupInfo implements FuncService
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
		String dataAuth = userPrincipal.getDataAuth();
		JSONObject requestData = new JSONObject(requestPostData);
		String testStep = requestData.optString("testStep");
		List<CoGroupVo> coGroups = new ArrayList<CoGroupVo>();
		if(StrKit.isNotBlank(testStep)) {
			coGroups = technicService.getAllGroupInfo(testStep, dataAuth);
		}
		return (T) Result.success(coGroups);
	}
}
