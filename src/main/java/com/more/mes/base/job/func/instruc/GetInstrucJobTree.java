
package com.more.mes.base.job.func.instruc;

import com.more.fw.api.buss.service.FuncService;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.job.BussJob;
import com.more.mes.util.resolve.DataResolveUtil;


public class GetInstrucJobTree implements FuncService
{
   /** 操作功能类源码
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
		String jobId=jsonObject.optString("jobId");
		String commandId = jsonObject.optString("commandId");
		Map<String, Map<String, Object>> instrucJobTreeList = BussJob.getInstrucJobTree(jobId,commandId,dataAuth);
		return (T) Result.success(instrucJobTreeList);
	}
}
