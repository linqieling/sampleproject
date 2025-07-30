package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupParam;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;

public class SaveGroupParamInfo implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());
	private TechnicsService technicService = new TechnicsService();
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		try {
			String requestPostData = context.getRequestPostData();
			JSONObject requestData = new JSONObject(requestPostData);
			UserPrincipal userPrincipal = context.getUserPrincipal();
			String groupId = requestData.optString("groupId");
			String groupCode = requestData.optString("groupCode");
			List<CoGroupParam> coGroupParams = JsonKit.parseJson(requestData.optString("result"), CoGroupParam.class);
			String msg = technicService.saveCoGroupParamInfo(coGroupParams, groupId, groupCode, userPrincipal);
			return (T) Result.success(msg);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.error(e);
			return (T) Result.fail("获取工艺参数失败" + e.getMessage());
		}
	}

}
