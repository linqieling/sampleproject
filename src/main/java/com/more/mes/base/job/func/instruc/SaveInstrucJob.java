
package com.more.mes.base.job.func.instruc;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.job.BussJob;
import com.more.mes.util.resolve.DataResolveUtil;

public class SaveInstrucJob implements FuncService
{
   	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		// 将请求数据进行解析，统一返回
		JSONObject resolvePostData = DataResolveUtil.resolvePostData(context, "jobId");
		if(!"0".equals(resolvePostData.getString("code"))) {
			return (T) Result.fail(resolvePostData.optString("msg"));
		}
		JSONObject jsonObject = resolvePostData.getJSONObject("data");
//		String insType = jsonObject.optString("insType");
		String jobId = jsonObject.optString("jobId");
		JSONArray list = jsonObject.optJSONArray("list");
		try {
			BussJob.handleInstrucJobData(jobId,list,userPrincipal);
		} catch (Exception e) {
			// TODO: handle exception
			
			return (T) Result.fail("数据处理异常");
		}
		
		return (T) Result.success();
	}
}
