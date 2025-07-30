
package moredev.modelview.component;

import java.util.Map;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;

import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.service.QmSamplingPlanService;

/**
 *
 * @author 王毅 2024-03-05
 */
public class QuerySamplingPlan implements FuncService {
	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	@Override
	public Map<String, java.lang.Object> exeFunc(ModelRequestContext context) {

		String requestPostData = context.getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		
				QmSamplingPlanService qmSamplingPlanService = new QmSamplingPlanService();
	
				Map<String, java.lang.Object> sampleCode = qmSamplingPlanService.getAddSampleCode(data, context.getUserPrincipal());
				
		return  sampleCode;
	}
}
