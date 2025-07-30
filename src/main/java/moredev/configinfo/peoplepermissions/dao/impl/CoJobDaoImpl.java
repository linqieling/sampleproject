package moredev.configinfo.peoplepermissions.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.buss.db.typeofwork.CoJob;
import com.more.buss.db.typeofwork.CoJobCmdlist;
import com.more.buss.db.typeofwork.CoUserJob;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.peoplepermissions.dao.CoJobDao;


@Repository
public class CoJobDaoImpl implements CoJobDao{
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Override
	public int getExistByJobName(String jobName, String dataAuth,String id) {
		// TODO Auto-generated method stub
		IWrapper<CoJob> cIWrapper = WrapperBuilder.create(CoJob.class);
		cIWrapper.eq(CoJob::getJobName, jobName)
		.eq(CoJob::getDataAuth, dataAuth)
		.neq(StrKit.isNotBlank(id), CoJob::getId,id);
		int count = (int)daoSupport.count(cIWrapper);
		return count;
	}

	@Override
	public List<Map<String, Object>> getNoSelectCoJob(String jobId, String deptId) {
		// TODO Auto-generated method stub
		String sql ="select T.ID,T.NAME \r\n" + 
				"  from sy_user t\r\n" + 
				"  left join sy_data_auth t2\r\n" + 
				"    on t.id = t2.user_id\r\n" + 
				" where t2.dept_id in(select B.Data_Auth\r\n" + 
				"          from T_CO_JOB B\r\n" + 
				"         where b.id = ?) \r\n" + 
				" and t.id  not in\r\n" + 
				"       (select B.user_id\r\n" + 
				"          from T_CO_USER_JOB B\r\n" + 
				"         where b.job_id =?) " + " AND T.DELETED='0' ";
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,jobId,jobId);
		return queryForMapList;
	}

	@Override
	public List<Map<String, Object>> getSelectCoJob(String jobId, String deptId) {
		// TODO Auto-generated method stub
		String sql ="select T.ID,T.NAME \r\n" + 
				"  from sy_user t\r\n" + 
				"  left join sy_data_auth t2\r\n" + 
				"  on t.id = t2.user_id\r\n" + 
				" where (t.id, t2.dept_id) in\r\n" + 
				"       (select B.user_id, B.data_auth\r\n" + 
				"          from T_CO_USER_JOB B\r\n" + 
				"         where b.job_id =? )  AND T.DELETED='0'  ";
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,jobId);
		return queryForMapList;
	}

	@Override
	public void addCoJobInfo(CoUserJob coUserjob) {
		// TODO Auto-generated method stub
		daoSupport.insert(coUserjob);
	}

	@Override
	public void deleteCoJobInfo(CoUserJob coUserjob) {
		// TODO Auto-generated method stub
		String sql="DELETE FROM T_CO_USER_JOB T where t.user_id =? and t.job_id=?";
		daoSupport.executeSQL(sql,coUserjob.getUserId(),coUserjob.getJobId());
		
	}

	@Override
	public List<Map<String, Object>> getNotInstructionSetTree(String jobId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT T.TCL_CODE, T.TCS_CODE, T1.TCS_NAME, T2.TCL_NAME\r\n" + 
				"  FROM T_COMMAND_SET_DETAIL T\r\n" + 
				"  LEFT JOIN T_COMMAND_SET T1\r\n" + 
				"    ON T.TCS_CODE = T1.TCS_CODE\r\n" + 
				"  LEFT JOIN T_COMMAND_LIST T2\r\n" + 
				"    ON T.TCL_CODE = T2.TCL_CODE\r\n" + 
				" WHERE NOT EXISTS (SELECT T3.cmj_tcl_code\r\n" + 
				"          FROM T_CO_JOB_CMDLIST T3\r\n" + 
				"         WHERE  T.TCL_CODE = T3.CMJ_TCL_CODE\r\n" + 
				"           AND T.TCS_CODE = T3.CMJ_TCS_CODE)";
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql);
		return queryForMapList;
	}

	/**
	 *  未选择的指令集 二级
	 */
	@Override
	public List<Map<String, Object>> getOneInstrucJobTreeWisForm(String jobId, String dataAuth,String userId) {
		// TODO Auto-generated method stub
		String sql ="SELECT distinct T.TCS_CODE TCS_CODE_ONE , T1.TCS_NAME TCS_NAME_ONE\r\n" + 
				"          FROM T_COMMAND_SET_DETAIL T \r\n" + 
				"          INNER JOIN T_COMMAND_SET T1 \r\n" + 
				"            ON T.TCS_CODE = T1.TCS_CODE \r\n" + 
				"          INNER JOIN T_COMMAND_LIST T2 \r\n" + 
				"            ON T.TCL_CODE = T2.TCL_CODE \r\n" + 
				"         WHERE NOT EXISTS (SELECT T3.cmj_tcl_code \r\n" + 
				"                  FROM T_CO_JOB_CMDLIST T3 \r\n" + 
				"                 WHERE T3.JOB_ID = ? \r\n" + 
				"                   AND T3.DATA_AUTH =? \r\n" + 
				"                   AND T.TCL_CODE = T3.CMJ_TCL_CODE \r\n" + 
				"                   AND T.TCS_CODE = T3.CMJ_TCS_CODE) ";
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,jobId,dataAuth);
		return queryForMapList;
	}

	@Override
	public List<Map<String, Object>> getOneInstrucJobTreeChildrenWisForm(String jobId, String dataAuth,
			String tcsCode,String userId) {
		// TODO Auto-generated method stub
		String sql ="SELECT T.TCL_CODE, T.TCS_CODE, T1.TCS_NAME, T2.TCL_NAME\r\n" + 
				"  FROM T_COMMAND_SET_DETAIL T\r\n" + 
				"  INNER JOIN T_COMMAND_SET T1\r\n" + 
				"    ON T.TCS_CODE = T1.TCS_CODE\r\n" + 
				"  INNER JOIN T_COMMAND_LIST T2\r\n" + 
				"    ON T.TCL_CODE = T2.TCL_CODE\r\n" + 
				" WHERE NOT EXISTS (SELECT T3.cmj_tcl_code\r\n" + 
				"          FROM T_CO_JOB_CMDLIST T3\r\n" + 
				"         WHERE T3.JOB_ID = ?\r\n" + 
				"           AND T3.DATA_AUTH = ? \r\n" + 
				"           AND T.TCL_CODE = T3.CMJ_TCL_CODE\r\n" + 
				"           AND T.TCS_CODE = T3.CMJ_TCS_CODE)\r\n" + 
				"  and t.tcs_code=? ";
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,jobId,dataAuth,tcsCode);
		return queryForMapList;
	}

	@Override
	public List<Map<String, Object>> getOneInstrucJobSelectTreeWisForm(String jobId, String dataAuth,String userId) {
		// TODO Auto-generated method stub
		String sql ="SELECT distinct T.TCS_CODE TCS_CODE_ONE , T1.TCS_NAME TCS_NAME_ONE \r\n" + 
				"                  FROM T_COMMAND_SET_DETAIL T  \r\n" + 
				"                  INNER JOIN T_COMMAND_SET T1  \r\n" + 
				"                    ON T.TCS_CODE = T1.TCS_CODE  \r\n" + 
				"                  INNER JOIN T_COMMAND_LIST T2  \r\n" + 
				"                    ON T.TCL_CODE = T2.TCL_CODE  \r\n" + 
				"                 WHERE  EXISTS (SELECT T3.cmj_tcl_code  \r\n" + 
				"                          FROM T_CO_JOB_CMDLIST T3  \r\n" + 
				"                         WHERE T3.JOB_ID = ?   \r\n" + 
				"                           AND T3.DATA_AUTH =? \r\n" + 
				"                           AND T.TCL_CODE = T3.CMJ_TCL_CODE  \r\n" + 
				"                           AND T.TCS_CODE = T3.CMJ_TCS_CODE)  " ;
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,jobId,dataAuth);
		return queryForMapList;
	}

	@Override
	public List<Map<String, Object>> getOneInstrucJobSelectTreeChildrenWisForm(String jobId, String dataAuth,
			String tcsCode,String userId) {
		// TODO Auto-generated method stub
		String sql ="SELECT T.TCL_CODE, T.TCS_CODE, T1.TCS_NAME, T2.TCL_NAME \r\n" + 
				"          FROM T_COMMAND_SET_DETAIL T \r\n" + 
				"          INNER JOIN T_COMMAND_SET T1 \r\n" + 
				"            ON T.TCS_CODE = T1.TCS_CODE \r\n" + 
				"          INNER JOIN T_COMMAND_LIST T2 \r\n" + 
				"            ON T.TCL_CODE = T2.TCL_CODE \r\n" + 
				"         WHERE  EXISTS (SELECT T3.cmj_tcl_code \r\n" + 
				"                  FROM T_CO_JOB_CMDLIST T3 \r\n" + 
				"                WHERE T3.JOB_ID = ?   \r\n" + 
				"                   AND T3.DATA_AUTH =? \r\n" + 
				"                   AND T.TCL_CODE = T3.CMJ_TCL_CODE \r\n" + 
				"                   AND T.TCS_CODE = T3.CMJ_TCS_CODE) \r\n" + 
				"          and t.tcs_code=? ";
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,jobId,dataAuth,tcsCode);
		return queryForMapList;
	}

	
	
	@Override
	public int getNoSelectCoJobCount(String jobId, String deptId) {
		String sql ="select COUNT(*) \r\n" + 
				"  from sy_user t\r\n" + 
				"  left join sy_data_auth t2\r\n" + 
				"    on t.id = t2.user_id\r\n" + 
				" where t2.dept_id in(select B.Data_Auth\r\n" + 
				"          from T_CO_JOB B\r\n" + 
				"         where b.id = ?) \r\n" + 
				" and t.id  not in\r\n" + 
				"       (select B.user_id\r\n" + 
				"          from T_CO_USER_JOB B\r\n" + 
				"         where b.job_id =?)";
		int queryForMapList = daoSupport.queryForInt(sql,jobId,jobId);
		return queryForMapList;
	}

	@Override
	public int getSelectCoJobCount(String jobId, String deptId) {
		String sql ="select count(*) \r\n" + 
				"  from sy_user t\r\n" + 
				"  left join sy_data_auth t2\r\n" + 
				"  on t.id = t2.user_id\r\n" + 
				" where (t.id, t2.dept_id) in\r\n" + 
				"       (select B.user_id, B.data_auth\r\n" + 
				"          from T_CO_USER_JOB B\r\n" + 
				"         where b.job_id =? )" ; 
		int count = daoSupport.queryForInt(sql,jobId);
		return count;
	}

	@Override
	public CoJob getCoJobById(String jobId) {
		// TODO Auto-generated method stub
		IWrapper<CoJob> create = WrapperBuilder.create(CoJob.class);
		create.eq(CoJob::getId, jobId);
		CoJob queryForBean = daoSupport.queryForBean(create);
		return queryForBean;
	}

	@Override
	public void addCoJobCmdList(CoJobCmdlist coJobCmdlist) {
		// TODO Auto-generated method stub
		daoSupport.insert(coJobCmdlist);
		
	}

	@Override
	public void deleteCoJobCmdList(CoJobCmdlist coJobCmdlist) {
		// TODO Auto-generated method stub
		String sql ="DELETE  FROM T_CO_JOB_CMDLIST T WHERE T.JOB_ID= ? AND T.CMJ_TCS_CODE= ? AND T.CMJ_TCL_CODE= ?";
		daoSupport.executeSQL(sql,coJobCmdlist.getJobId(),coJobCmdlist.getCmjTcsCode(),coJobCmdlist.getCmjTclCode());
		
	}

	@Override
	public int getNoSelectCoJobListTreeCount(String jobId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT COUNT(*) \r\n" + 
				"          FROM T_COMMAND_SET_DETAIL T \r\n" + 
				"          INNER JOIN T_COMMAND_SET T1 \r\n" + 
				"            ON T.TCS_CODE = T1.TCS_CODE \r\n" + 
				"          INNER JOIN T_COMMAND_LIST T2 \r\n" + 
				"            ON T.TCL_CODE = T2.TCL_CODE \r\n" + 
				"         WHERE  NOT EXISTS (SELECT T3.cmj_tcl_code \r\n" + 
				"                  FROM T_CO_JOB_CMDLIST T3 \r\n" + 
				"                WHERE T3.JOB_ID = ?   \r\n" + 
				"                   AND T3.DATA_AUTH =? \r\n" + 
				"                   AND T.TCL_CODE = T3.CMJ_TCL_CODE \r\n" + 
				"                   AND T.TCS_CODE = T3.CMJ_TCS_CODE) \r\n" ;
		int queryForInt = daoSupport.queryForInt(sql,jobId,dataAuth);
		return queryForInt;
	}

	@Override
	public int getSelectCoJobListTreeCount(String jobId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT COUNT(*) \r\n" + 
				"          FROM T_COMMAND_SET_DETAIL T \r\n" + 
				"          INNER JOIN T_COMMAND_SET T1 \r\n" + 
				"            ON T.TCS_CODE = T1.TCS_CODE \r\n" + 
				"          INNER JOIN T_COMMAND_LIST T2 \r\n" + 
				"            ON T.TCL_CODE = T2.TCL_CODE \r\n" + 
				"         WHERE  EXISTS (SELECT T3.cmj_tcl_code \r\n" + 
				"                  FROM T_CO_JOB_CMDLIST T3 \r\n" + 
				"                WHERE T3.JOB_ID = ?   \r\n" + 
				"                   AND T3.DATA_AUTH =? \r\n" + 
				"                   AND T.TCL_CODE = T3.CMJ_TCL_CODE \r\n" + 
				"                   AND T.TCS_CODE = T3.CMJ_TCS_CODE) \r\n" ;
		int queryForInt = daoSupport.queryForInt(sql,jobId,dataAuth);
		return queryForInt;
	}

}
