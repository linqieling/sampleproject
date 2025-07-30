package com.more.mes.base.job.func;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.more.buss.db.job.entity.JobInfo;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;
/**
 * 新增任务管理数据
 * @author 罗青寒
 *
 */

@RestController
@RequestMapping("/webmvc/api/jobInfo")

public class JobController {
	private static Logger logging = LoggerFactory.getLogger(This.class);
	@PostMapping("/jobAdd")
	@ResponseBody
	public Object saveJobList() {
		//登录权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		DaoSupport daoSupport = HttpRequestContextHolder.getHttpRequestContext().getDaoSupport();
		//任务管理关联组织机构表
//		List<JobInfo> coJobInfoList = jobInfoForm.getJobInfoList();
////		JSONObject  data  = new JSONObject(requestPostData);
//		//判断为空
//		if (coJobInfoList.size() == 0) {
//			return Result.fail(ServiceFacade.getMessageSource().getProText("列表为空", "default_module"));
//		}
		//存在验证
//		for (int i = 0; i < coJobInfoList.size(); i++) {
//			boolean flat = JobSaveValidate.jobInfoIsExistbyJobId(coJobInfoList.get(0).getJobId(), coJobInfoList.get(0).getDataAuth());
//			if (flat) {
//				return Result.fail(ServiceFacade.getMessageSource().getProText("当前组织下已有此任务管理!", "default_module"));
//			}
//		}
		
		try {
			//zy 2023.08.31 修改后端可以批量新增
			Gson gson = new Gson();
		    JsonArray datas = gson.fromJson(requestPostData, JsonArray.class);
		    for (JsonElement element : datas) {
				JsonObject jsonObject = element.getAsJsonObject();
				JobInfo jobInfo = new JobInfo();
				String classDesc = jsonObject.get("classDesc").getAsString();
				String dataAuthId = jsonObject.get("dataAuth").getAsString();
				String dataAuthName = jsonObject.get("dataAuthName").getAsString();
				String classId = jsonObject.get("classId").getAsString();
				String dataAuth = userPrincipal.getDataAuth();
				String userId = userPrincipal.getUserId();
				
				 
				//gyh 23.9.15 添加判断当前组织下是否有此任务管理功能
				int a = ServiceFacade.getDaoSupport().queryForInt("select count(1) from T_CO_JOB_INFO where JOB_ID = ? AND DATA_AUTH_ID = ? AND DATA_AUTH = ? ",
						new Object[] {classId,dataAuthId,dataAuth});
				if (a != 0) {
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("当前组织下已有此任务管理","default_module"));
				} 
				
				jobInfo.setId(IdKit.randomUUID().replaceAll("-", ""));
				jobInfo.setCreateUser(userId);
				jobInfo.setCreateTime(new Date());
				jobInfo.setDataAuth(dataAuth);
				jobInfo.setJobId(classId);
				jobInfo.setJobName(classDesc);
				jobInfo.setDataAuthName(dataAuthName);
				jobInfo.setDataAuthId(dataAuthId);
				daoSupport.insert(jobInfo);
			}
//			JobInfo jobInfo = new JobInfo();
//			String classDesc = data.optString("classDesc");
//			String dataAuthId = data.optString("dataAuthId");
//			String dataAuthName = data.optString("dataAuthName");
//			String classId = data.optString("classId");
//			String dataAuth = userPrincipal.getDataAuth();
//			String userId = userPrincipal.getUserId();
//			jobInfo.setId(IdKit.randomUUID().replaceAll("-", ""));
//			jobInfo.setCreateUser(userId);
//			jobInfo.setCreateTime(new Date());
//			jobInfo.setDataAuth(dataAuth);
//			jobInfo.setJobId(classId);
//			jobInfo.setJobName(classDesc);
//			jobInfo.setDataAuthName(dataAuthName);
//			jobInfo.setDataAuthId(dataAuthId);
//			daoSupport.insert(jobInfo);
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
		}
		return (Object)Result.success();
	}
	
	 
}
