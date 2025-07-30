package com.more.mes.base.job.func.validate;

import com.more.fw.sdk.ServiceFacade;

public class JobSaveValidate {
	
	/**
	 * 判断当前组织下是否有此任务管理
	 */
	public static boolean jobInfoIsExistbyJobId(String jobId,String dataAuth) {
		int a = ServiceFacade.getDaoSupport().queryForInt("select count(1) from T_CO_JOB_INFO where JOB_ID = ? AND DATA_AUTH = ? ",new Object[] {jobId,dataAuth});
		if (a != 0) {
			return true;
		}else {
			return false;
		}
	}
}