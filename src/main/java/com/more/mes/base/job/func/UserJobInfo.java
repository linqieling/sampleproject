
package com.more.mes.base.job.func;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.job.BussJob;
import com.more.mes.util.resolve.DataResolveUtil;

public class UserJobInfo implements FuncService
{	
	private static final Logger LOGGER = LoggerFactory.getLogger(UserJobInfo.class);
   /**
       * @Description 获取工种用户配置信息
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T  exeFunc(ModelRequestContext context) {
		String dataAuth = context.getUserPrincipal().getDataAuth();
		// 将请求数据进行解析，统一返回
		JSONObject resolvePostData = DataResolveUtil.resolvePostData(context, "jobId");
		if(!"0".equals(resolvePostData.getString("code"))) {
			return (T) Result.fail(resolvePostData.optString("msg"));
		}
		JSONObject jsonObject = resolvePostData.getJSONObject("data");
		Map<String, List<Map<String, Object>>> result = new HashMap();
		String jobId = jsonObject.optString("jobId");
		String deptId = jsonObject.optString("deptId");
		try {
			List<Map<String, Object>> userJobYInfo = BussJob.getUserJobInfo(jobId, deptId, true);
			List<Map<String, Object>> userJobNInfo = BussJob.getUserJobInfo(jobId, deptId, false);
			result.put("userLsY", userJobYInfo);
			result.put("userLsN", userJobNInfo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			LOGGER.error(e.toString());
			LOGGER.error(e.getCause().toString());
			return (T) Result.fail("工种用户配置信息获取失败");
		}
		
		return (T)Result.success(result);
	}
}
