package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;

import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;

public class GetGroupParamInfo implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());
	private TechnicsService technicService = new TechnicsService();
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			String requestPostData = context.getRequestPostData();
			JSONObject requestData = new JSONObject(requestPostData);
			String groupCodeId = requestData.optString("groupCodeId");
			return (T) Result.success(technicService.getCoGroupParamByGroupId(groupCodeId));
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.error(e);
			return (T) Result.fail("获取工艺参数失败" + e.getMessage());
		}
	}

}
