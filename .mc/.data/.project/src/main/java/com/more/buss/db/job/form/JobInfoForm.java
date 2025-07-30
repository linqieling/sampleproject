package com.more.buss.db.job.form;

import com.more.buss.db.job.entity.JobInfo;
import com.sun.tools.javac.util.List;

public class JobInfoForm {
	/**
	 * 任务管理关联组织机构表
	 * @return
	 */
	public List<JobInfo> JobInfoList;

	public List<JobInfo> getJobInfoList() {
		return JobInfoList;
	}

	public void setJobInfoList(List<JobInfo> jobInfoList) {
		JobInfoList = jobInfoList;
	}
	
}
