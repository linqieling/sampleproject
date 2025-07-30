
package com.more.mes.base.job.func;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.job.BussJob;
import com.more.mes.util.resolve.DataResolveUtil;

public class SaveJobUser implements FuncService
{	
	private static final Logger LOGGER = LoggerFactory.getLogger(SaveJobUser.class);
   /**
       * @Description 保存用户
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		String dataAuth = context.getUserPrincipal().getDataAuth();
		// 将请求数据进行解析，统一返回
		JSONObject resolvePostData = DataResolveUtil.resolvePostData(context, "jobId");
		if(!"0".equals(resolvePostData.getString("code"))) {
			return (T) Result.fail(resolvePostData.optString("msg"));
		}
		JSONObject jsonObject = resolvePostData.getJSONObject("data");
    	UserPrincipal userPrincipal = context.getUserPrincipal();
		String strY = jsonObject.optString("strY");
		String jobId = jsonObject.optString("jobId");
		try {
			// 根据jobId 删除用户
			BussJob.delUserJob(jobId);
			// 向数据库逐个插入 CoUserJob 对象
			BussJob.insertUserJob(strY,userPrincipal,jobId);
		} catch (Exception e) {
			LOGGER.error(e.toString());
			LOGGER.error(e.getCause().toString());
			return (T) Result.fail("工种用户保存失败");
		}
		
		return (T) Result.success();
		
	}
}
