package com.more.mes.base.job;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.typeofwork.CoJobCmdlist;
import com.more.buss.db.typeofwork.CoUserJob;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Description:工种设置方法
 * @version 1.0
 * @author hqj
 * @date 2022年8月19日 下午3:12:39
 */
public class BussJob {
	private static final Logger LOGGER = LoggerFactory.getLogger(BussJob.class);
	private static final String ADD = "1";
	private static final String ADD_ALL = "2";
	private static final String DEL = "3";
	/**
	 * 
	 * @Description: 根据is_in 查询工种配置/未配置用户信息
	 * @author hqj
	 * @date 2022年8月19日 下午5:22:05
	 * @param jobId  工种ID
	 * @param deptId 部门ID
	 * @param is_in  是否配置
	 * @return
	 * @throws Exception
	 */
	public static List<Map<String, Object>> getUserJobInfo(String jobId, String deptId, boolean isIn) throws Exception {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		// Map<String, Object> map = new HashMap<String, Object>();
		String sqlLs = "SELECT T.ID,T.LOGIN_NAME,T.NAME " + " FROM SY_USER T " + " WHERE T.ID " + (isIn ? "" : " NOT ")
				+ " IN (SELECT A.USER_ID FROM T_CO_USER_JOB A WHERE A.JOB_ID =:jobId)";
		Map<String, String> paramMap = new HashMap<String, String>();
		paramMap.put("jobId", jobId);
		if (StrKit.isNotBlank(deptId)) {
			sqlLs = sqlLs + " AND T.DEPT_ID =:deptId ORDER BY T.NAME ";
			paramMap.put("deptId", deptId);
		} else {
			sqlLs = sqlLs + " ORDER BY T.NAME ";
		}

		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sqlLs, paramMap);
		daoSupport.convertMapKey(queryForMapList, MapKeyCaseType.LOWER);
		return queryForMapList;
	}

	/**
	 * 
	 * @Description: 根据job_id 字段删除SY_USER_JOB表中的数据
	 * @author hqj
	 * @date 2022年8月22日 上午10:02:46
	 * @param jobId 工种ID
	 */
	public static void delUserJob(String jobId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String delSql = "delete from T_CO_USER_JOB where job_id = ?";
		daoSupport.executeSQL(delSql, jobId);
	}

	/**
	 * 
	 * @Description: 根据strY向数据库插入CoUserJob对象
	 * @author hqj
	 * @date 2022年8月22日 上午10:24:47
	 * @param strY          工种用户字符串（多个，以“，”分割）
	 * @param userPrincipal 用户令牌对象
	 * @param jobId         工种ID
	 */
	public static void insertUserJob(String strY, UserPrincipal userPrincipal, String jobId) {
		String dataAuth = userPrincipal.getDataAuth();
		String deptId = userPrincipal.getDeptId();
		String userId = userPrincipal.getUserId();
		if (StrKit.isNotBlank(strY)) {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			String[] jobUserid = strY.split(",");

			// 逐个新增工种用户
			for (int i = 0; i < jobUserid.length; i++) {
				// 如果jobUserid[i]不为空，则向数据库插入该对象
				if (StrKit.isNotBlank(jobUserid[i])) {
					CoUserJob cuj = new CoUserJob();
					cuj.setDataAuth(dataAuth);
					cuj.setDeptId(deptId);
					cuj.setJobId(jobId);
//					cuj.setId(IdKit.simpleUUID());
					cuj.setUserId(jobUserid[i]);
					cuj.setCreateTime(DateKit.currentTime());
					cuj.setCreateUser(userId);
					daoSupport.insert(cuj);
				}
			}
		}
	}

	/**
	 * 
	 * @Description: 获取由已配置指令集构成的树
	 * @author hqj
	 * @date 2022年8月23日 上午10:31:17
	 * @param jobId
	 * @param commandId
	 * @return
	 */
	public static Map<String, Map<String, Object>> getInstrucJobTree(String jobId, String commandId, String dataAuth) {
		// 已配置的所有指令集
		List<Map<String, Object>> selectInstrucJobList = getSelectInstrucJobList(jobId, commandId, dataAuth);
		// 返回的结果集
		Map<String, Map<String, Object>> result = resolveJobList(selectInstrucJobList);
		return result;
	}

	/**
	 * 
	 * @Description:获取由未配置指令集构成的树
	 * @author hqj
	 * @date 2022年8月23日 下午1:57:22
	 * @param jobId
	 * @param commandId
	 * @param dataAuth
	 * @return
	 */
	public static Map<String, Map<String, Object>> getNotInstrucJobTree(String jobId, String commandId,
			String dataAuth) {
		// 已配置的所有指令集
		List<Map<String, Object>> noSelectInstrucJobList = getNoSelectInstrucJobList(jobId, commandId, dataAuth);
		// 返回的结果集
		Map<String, Map<String, Object>> result = resolveJobList(noSelectInstrucJobList);
		return result;
	}

	/**
	 * 
	 * @Description: 将给定的jobList解析为树形结构
	 * @author hqj
	 * @date 2022年8月23日 上午11:05:32
	 * @param selectInstrucJobList 通过数据库查询的jobList
	 *                             Map中有tcl_code、tcl_name、tcs_code、tcs_name
	 * @return
	 */
	private static Map<String, Map<String, Object>> resolveJobList(List<Map<String, Object>> selectInstrucJobList) {
		Map<String, Map<String, Object>> result = new HashMap<String, Map<String, Object>>();
		for (Map<String, Object> map : selectInstrucJobList) {
			// 指令集编码
			String tcsCode = (String) map.get("tcs_code");
			// 指令名称
			String tclName = (String) map.get("tcl_name");
			// map中指令名称为空，则跳过该数据
			if (StrKit.isBlank(tclName)) {
				continue;
			}
			// 返回的map中具有对应指令集，则往children中插入该指令信息
			if (result.containsKey(map.get("tcs_code"))) {
				Map<String, Object> subMap = result.get(map.get("tcs_code"));
				// 取出children添加map
				List<Map<String, Object>> childrenList = (List<Map<String, Object>>) subMap.get("children");
				childrenList.add(map);
				// 将children 重新放回map中
				subMap.put("children", childrenList);
				result.put(tcsCode, subMap);
			} else {
				// 指令集名称
				String tcsName = (String) map.get("tcs_name");
				if (StrKit.isNotBlank(tcsName)) {
					// subMap 存放指令集名称 及指令集下的所有指令
					Map<String, Object> subMap = new HashMap<String, Object>();
					// 声明childrenList，并将children中的数据放入
					List<Map<String, Object>> childrenList = new ArrayList<Map<String, Object>>();
					childrenList.add(map);
					subMap.put("tcs_name", tcsName);
					subMap.put("children", childrenList);
					result.put(tcsCode, subMap);
				}
			}
		}
		return result;
	}

	/**
	 * 
	 * @Description:根据JOBId 返回已配置的指令集的信息 通过commandId限制对应指令集
	 * @author hqj
	 * @date 2022年8月23日 上午10:22:18
	 * @param jobId     工种ID
	 * @param commandId 指令集编码
	 * @param dataAuth
	 * @return
	 */
	public static List<Map<String, Object>> getSelectInstrucJobList(String jobId, String commandId, String dataAuth) {
		Map<String, Object> paramMap = new HashMap<String, Object>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT\r\n" + "	B.TCL_CODE,\r\n" + "	B.TCL_NAME,\r\n" + "	B.TCS_CODE,\r\n"
				+ "	B.TCS_NAME \r\n" + "FROM\r\n" + "	T_CO_JOB_CMDLIST\r\n" + "	A LEFT JOIN (\r\n" + "	SELECT "
				+ "T.TCL_CODE,\r\n" + "		T.TCS_CODE,\r\n" + "		T1.TCS_NAME,\r\n" + "		T2.TCL_NAME \r\n"
				+ "	FROM\r\n" + "		T_COMMAND_SET_DETAIL\r\n"
				+ "		T LEFT JOIN T_COMMAND_SET T1 ON T.TCS_CODE = T1.TCS_CODE\r\n"
				+ "		LEFT JOIN T_COMMAND_LIST T2 ON T.TCL_CODE = T2.TCL_CODE \r\n"
				+ "	) B ON A.CMJ_TCL_CODE = B.TCL_CODE  AND A.CMJ_TCS_CODE = B.TCS_CODE  \r\n" + "WHERE\r\n"
				+ "	A.JOB_ID =:jobId AND DATA_AUTH =:dataAuth \r\n";
		paramMap.put("jobId", jobId);
		paramMap.put("dataAuth", dataAuth);
		if (StrKit.isNotBlank(commandId)) {
			selectSql += "	AND B.tcs_code =:tcsCode\r\n";
			paramMap.put("tcsCode", commandId);
		}
		// 已被选择的指令集的集合
		List<Map<String, Object>> selectInstrucJobList = daoSupport.queryForMapList(selectSql, paramMap);
		daoSupport.convertMapKey(selectInstrucJobList, MapKeyCaseType.LOWER);
		return selectInstrucJobList;
	}

	/**
	 * 
	 * @Description:根据jobId 获取未被选择的指令集合 ，根据commandId指定指令集
	 * @author hqj
	 * @date 2022年8月23日 下午1:48:25
	 * @param jobId     工种编码
	 * @param commandId 指令集编码
	 * @param dataAuth
	 * @return
	 */
	public static List<Map<String, Object>> getNoSelectInstrucJobList(String jobId, String commandId, String dataAuth) {
		Map<String, Object> paramMap = new HashMap<String, Object>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT T.TCL_CODE,\r\n" + "	T.TCS_CODE,\r\n" + "	T1.TCS_NAME,\r\n"
				+ "	T2.TCL_NAME \r\n" + "FROM\r\n"
				+ "	T_COMMAND_SET_DETAIL T LEFT JOIN T_COMMAND_SET T1 ON T.TCS_CODE = T1.TCS_CODE\r\n"
				+ "	LEFT JOIN T_COMMAND_LIST T2 ON T.TCL_CODE = T2.TCL_CODE \r\n" + "WHERE\r\n"
				+ "	NOT EXISTS ( SELECT T3.cmj_tcl_code FROM T_CO_JOB_CMDLIST T3 WHERE T3.JOB_ID =:jobId AND T3.DATA_AUTH=:dataAuth AND T.TCL_CODE = T3.CMJ_TCL_CODE  AND T.TCS_CODE = T3.CMJ_TCS_CODE) ";
		paramMap.put("jobId", jobId);
		paramMap.put("dataAuth", dataAuth);
		if (StrKit.isNotBlank(commandId)) {
			selectSql += "	AND T.TCS_CODE = :tcsCode";
			paramMap.put("tcsCode", commandId);
		}
		// 未被选择的指令集的集合
		List<Map<String, Object>> noSelectInstrucJobList = daoSupport.queryForMapList(selectSql, paramMap);
		daoSupport.convertMapKey(noSelectInstrucJobList, MapKeyCaseType.LOWER);
		return noSelectInstrucJobList;
	}

	/**
	 * 
	 * @Description: 工种指令集处理方法
	 * @author hqj
	 * @date 2022年8月23日 下午5:24:13
	 * @param insType       1 添加 2全部添加 3 移除 4 全部移除
	 * @param jobId
	 * @param list
	 * @param userPrincipal
	 */
	public static void handleInstrucJobData(String insType, String jobId, JSONArray list, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String userid = "";
		String deptid = "";
		String dataAuth = "";
		if (null != userPrincipal) {
			userid = userPrincipal.getUserId();
			deptid = userPrincipal.getDeptId();
			dataAuth = userPrincipal.getDataAuth();
		}
		// 添加
		if (ADD.equals(insType)) {
			for (int i = 0; i < list.length(); i++) {
				JSONObject jsonObject = list.getJSONObject(i);
				String tclCode = jsonObject.optString("tcl_code");
				String tcsCode = jsonObject.optString("tcs_code");
				insertJobCommand(tclCode, tcsCode, userid, deptid, dataAuth, jobId, daoSupport);
			}
		}
		// 全部添加
		else if (ADD_ALL.equals(insType)) {
			insertAllJobCommands(userid, deptid, jobId, dataAuth, daoSupport);
		}
		// 移除
		else if (DEL.equals(insType)) {
			for (int i = 0; i < list.length(); i++) {
				JSONObject jsonObject = list.getJSONObject(i);
				String tclCode = jsonObject.optString("tcl_code");
//				String tcs_code = jsonObject.optString("tcs_code");
				delJobCommand(tclCode, dataAuth, jobId, daoSupport);
			}
		}
		// 全部移除
		else {
			delAllJobCommand(dataAuth, jobId, daoSupport);
		}
	}

	/**
	 * 
	 * @Description:将所有指令集加入工种中
	 * @author hqj
	 * @date 2022年8月24日 上午10:07:03
	 * @param userid
	 * @param deptid
	 * @param jobId
	 * @param dataAuth
	 * @param daoSupport
	 */
	private static void insertAllJobCommands(String userid, String deptid, String jobId, String dataAuth,
			DaoSupport daoSupport) {
		String sql = "SELECT T\r\n" + "	.TCL_CODE,\r\n" + "	T.TCS_CODE \r\n" + "FROM\r\n"
				+ "	T_COMMAND_SET_DETAIL T \r\n" + "WHERE\r\n" + "	NOT EXISTS (\r\n" + "	SELECT\r\n"
				+ "		T1.CMJ_TCL_CODE \r\n" + "	FROM\r\n" + "		T_CO_JOB_CMDLIST T1 \r\n" + "	WHERE\r\n"
				+ "		T.TCL_CODE = T1.CMJ_TCL_CODE \r\n" + "		AND T1.JOB_ID = ? \r\n"
				+ "		AND T1.DATA_AUTH = ? \r\n" + "	)";
		List<Map<String, Object>> resultMapList = daoSupport.queryForMapList(sql, jobId, dataAuth);
		for (Map<String, Object> map : resultMapList) {
			String tclCode = (String) map.get("tcl_code");
			String tcsCode = (String) map.get("tcs_code");
			insertJobCommand(tclCode, tcsCode, userid, deptid, dataAuth, jobId, daoSupport);
		}
	}

	/**
	 * 
	 * @Description:根据工种ID及DATA_AUTH删除全部指令集
	 * @author hqj
	 * @date 2022年8月23日 下午6:04:08
	 * @param dataAuth
	 * @param jobId
	 * @param daoSupport
	 */

	private static void delAllJobCommand(String dataAuth, String jobId, DaoSupport daoSupport) {
		// TODO Auto-generated method stub

		String sql = "DELETE FROM T_CO_JOB_CMDLIST WHERE JOB_ID = ? AND DATA_AUTH = ? ";
		daoSupport.executeSQL(sql, new Object[] { jobId, dataAuth });
	}

	/**
	 * 
	 * @Description: 根据工种ID以及tcl_code删除对应指令数据
	 * @author hqj
	 * @date 2022年8月23日 下午6:05:28
	 * @param tcl_code
	 * @param dataAuth
	 * @param jobId
	 * @param daoSupport
	 */
	private static void delJobCommand(String tclCode, String dataAuth, String jobId, DaoSupport daoSupport) {
		String sql = "DELETE FROM T_CO_JOB_CMDLIST WHERE JOB_ID = ? AND DATA_AUTH = ? AND CMJ_TCL_CODE = ?";
		daoSupport.executeSQL(sql, new Object[] { jobId, dataAuth, tclCode });
	}

	private static void insertJobCommand(String tclCode, String tcsCode, String userid, String deptid, String dataAuth,
			String jobId, DaoSupport daoSupport) {
		CoJobCmdlist cjcl = new CoJobCmdlist();
		cjcl.setCmjTclCode(tclCode);
		cjcl.setCmjTcsCode(tcsCode);
		cjcl.setCreateUser(userid);
		cjcl.setDataAuth(dataAuth);
		cjcl.setDeptId(deptid);
		cjcl.setCreateTime(DateKit.currentTime());
		cjcl.setJobId(jobId);
		daoSupport.insert(cjcl);
	}

	/**
	 * 
	 * @Description:TODO
	 * @author hqj
	 * @date 2022年8月26日 下午3:31:37
	 * @param jobId
	 * @param list
	 * @param userPrincipal
	 */
	public static void handleInstrucJobData(String jobId, JSONArray list, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String userid = "";
		String deptid = "";
		String dataAuth = "";
		if (null != userPrincipal) {
			userid = userPrincipal.getUserId();
			deptid = userPrincipal.getDeptId();
			dataAuth = userPrincipal.getDataAuth();
		}
		// 删除全部指令
		delAllJobCommand(dataAuth, jobId, daoSupport);
		// 增加指令
		for (int i = 0; i < list.length(); i++) {
			JSONObject jsonObject = list.getJSONObject(i);
			String tclCode = jsonObject.optString("tcl_code");
			String tcsCode = jsonObject.optString("tcs_code");
			insertJobCommand(tclCode, tcsCode, userid, deptid, dataAuth, jobId, daoSupport);
		}

	}
}
