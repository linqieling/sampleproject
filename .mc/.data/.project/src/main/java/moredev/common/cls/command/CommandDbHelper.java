package moredev.common.cls.command;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

/**
 * @author caojf
 * @Title 数据库操作帮助类
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since 2020-04-28 增加PG数据库支持
 */
public class CommandDbHelper implements Serializable {
	private Logger log = LoggerFactory.getLogger(this.getClass());
	private transient Connection mConn = null;
	private boolean _autoCommit = false;

	/**
	 * @Description: 初始化数据库连接
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void initConn() {
//		try {
//			if (mConn == null || mConn.isClosed()) {//getConnection
//				mConn = ServiceFacade.getDaoSupport()
//				if (mConn == null || mConn.isClosed()) {
//					mConn = modelService.getConnectionNew();
//				} else {
//					mConn = modelService.getConnection();
//				}
//				mConn.setAutoCommit(_autoCommit);
//			}
//		} catch (SQLException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}

	}

	/**
	 * @Description: 关闭数据库连接
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void CloseConnetion() {
		try {
			if (mConn != null && !mConn.isClosed()) {
				mConn.close();
				mConn = null;
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public CommandDbHelper(boolean autoCommit) {
		_autoCommit = autoCommit;
		initConn();
	}

	public CommandDbHelper() {
		initConn();
	}

	/**
	 * @Description: 获取工作中心下用户有权限的指令或单据类型下所有指令
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public List<String> getCommandList(String empId, Map param, int type, String dataAuth) {
		List<Map<String, Object>> mMapList = new ArrayList<Map<String, Object>>();
		String sql = "";
		if (type == 1) {
			// 工作中心
			String workStation = StrKit.toString(param.get("WORKSTATION"));
			sql = "SELECT DISTINCT TCL_CODE\n" + "  FROM T_WORKSTATION_CMD A\n" + "  JOIN T_COMMAND_SET_DETAIL B\n"
					+ "    ON A.TCS_CODE = B.TCS_CODE\n" + "  JOIN T_CO_JOB_CMDLIST C\n"
					+ "    ON C.CMJ_TCL_CODE = B.TCL_CODE\n" + "   AND C.CMJ_TCS_CODE = B.TCS_CODE\n"
					+ "  JOIN T_CO_USER_JOB D\n" + "    ON D.JOB_ID = C.JOB_ID\n" + " WHERE A.TW_STATIONSN = ?\n"
					+ "   AND D.USER_ID = ?\n" + "UNION ALL\n" + "SELECT TCL_CODE\n" + "  FROM T_COMMAND_LIST\n"
					+ " WHERE 1=1 \n" + // TCL_TYPE = 'A'
					" ORDER BY TCL_CODE";
			mMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { workStation, empId });
		} else if (type == 2) {
			// 仓库
			String whCode = StrKit.toString(param.get("WH_CODE").toString());
			sql = "SELECT DISTINCT B.TCL_CODE\r\n" + "  FROM T_WMS_AREA A\r\n" + "  JOIN T_COMMAND_SET_DETAIL B\r\n"
					+ "    ON A.RELATE_ORDERSET = B.TCS_CODE\r\n" + "  JOIN T_CO_JOB_CMDLIST C\r\n"
					+ "    ON C.CMJ_TCL_CODE = B.TCL_CODE\r\n" + "   AND C.CMJ_TCS_CODE = B.TCS_CODE\r\n"
					+ "  JOIN T_CO_USER_JOB D\r\n" + "    ON D.JOB_ID = C.JOB_ID\r\n" + " WHERE A.AREA_SN = ?\r\n"
					+ "   AND A.DATA_AUTH = ?\r\n" + "   AND D.USER_ID = ?\r\n" + "UNION ALL\r\n"
					+ "SELECT TCL_CODE\r\n" + "  FROM T_COMMAND_LIST\r\n" + " WHERE 1 = 1\r\n"
					+ "   AND TCL_TYPE = 'A'\r\n";
			mMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { whCode, dataAuth, empId });
		} else if (type == 3) {
			// 单据类型
			String whCode = StrKit.toString(param.get("WH_CODE").toString());
			String docType = StrKit.toString(param.get("DOC_TYPE").toString());
			sql = "SELECT DISTINCT E.COMMAND_SN TCL_CODE\r\n" + "  FROM T_WMS_DOC_TYPE A\r\n"
					+ "  LEFT JOIN T_WMS_DOC_COMMAND E\r\n" + "    ON A.TYPE_SN = E.TYPE_SN\r\n"
					+ "   AND A.DATA_AUTH = E.DATA_AUTH\r\n" + "  JOIN T_COMMAND_SET_DETAIL B\r\n"
					+ "    ON E.COMMAND_SET = B.TCS_CODE\r\n" + "  JOIN T_CO_JOB_CMDLIST C\r\n"
					+ "    ON C.CMJ_TCL_CODE = B.TCL_CODE\r\n" + "   AND C.CMJ_TCS_CODE = B.TCS_CODE\r\n"
					+ "  JOIN T_CO_USER_JOB D\r\n" + "    ON D.JOB_ID = C.JOB_ID\r\n" + " WHERE A.TYPE_SN = ?\r\n"
					+ "   AND A.DATA_AUTH = ?\r\n" + "   AND D.USER_ID = ?\r\n" + "UNION ALL\r\n"
					+ "SELECT TCL_CODE FROM T_COMMAND_LIST WHERE 1=1 AND TCL_TYPE = 'A'";
			mMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { docType, dataAuth, empId });
			if (mMapList == null || mMapList.isEmpty()) {
				// 仓库
				sql = "SELECT DISTINCT B.TCL_CODE\r\n" + "  FROM T_WMS_AREA A\r\n" + "  JOIN T_COMMAND_SET_DETAIL B\r\n"
						+ "    ON A.RELATE_ORDERSET = B.TCS_CODE\r\n" + "  JOIN T_CO_JOB_CMDLIST C\r\n"
						+ "    ON C.CMJ_TCL_CODE = B.TCL_CODE\r\n" + "   AND C.CMJ_TCS_CODE = B.TCS_CODE\r\n"
						+ "  JOIN T_CO_USER_JOB D\r\n" + "    ON D.JOB_ID = C.JOB_ID\r\n" + " WHERE A.AREA_SN = ?\r\n"
						+ "   AND A.DATA_AUTH = ?\r\n" + "   AND D.USER_ID = ?\r\n" + "UNION ALL\r\n"
						+ "SELECT TCL_CODE\r\n" + "  FROM T_COMMAND_LIST\r\n" + " WHERE 1 = 1\r\n"
						+ "   AND TCL_TYPE = 'A'\r\n";
				mMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { whCode, dataAuth, empId });
			}
		}
		List<String> mStringList = new ArrayList<String>();
		if (mMapList != null && mMapList.size() > 0) {
			mMapList.forEach(n -> {
				mStringList.add(n.get("TCL_CODE").toString());
			});
		}
		return mStringList;
	}

	// 获取初始化信息
	public Map getWorkStationInfo(String data, int type, String dataAuth) {
		String sql = "";
		Map returnMap = new HashMap();
		if (type == 1) {
			// 工作中心
			sql = "SELECT AREA_SN , AREA_NAME , ID, GROUP_CODE  FROM T_CO_AREA WHERE AREA_TYPE  = '2' AND AREA_SN  = ? AND DATA_AUTH = ?";
			returnMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { data,dataAuth });
		} else if (type == 2) {
			// 仓库
			sql = "SELECT AREA_SN , AREA_NAME , ID  FROM T_WMS_AREA WHERE AREA_SN  = ? AND DATA_AUTH=?";
			returnMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { data, dataAuth });
		} else if (type == 3) {
			// 单据类型
			sql = "SELECT T.TYPE_SN DOC_TYPE,T.TYPE_NAME FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN=? AND T.DATA_AUTH=?";
			returnMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { data, dataAuth });
		} else if (type == 4) {
			// 单据号
			if (data != null && !"".equals(data)) {
				sql = "SELECT T.* FROM V_WMS_DOC_INFO T WHERE T.DOC_NO=? AND T.DATA_AUTH=?";
				returnMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { data, dataAuth });
			} else {
				returnMap.put("DOC_NO", "");
			}
		}
		return returnMap;
	}

	/**
	 * @Description: 执行存储过程
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:2020-07-30 增加java类算法支持 caojf
	 * @Date:2020-09-25 增加数据库占位符${db.dialect}支持 caojf
	 */
	public List<ProcedureParamModel> execProcedure(ProcedureModel proc) throws Exception {
		List<ProcedureParamModel> mPrarms = proc.getProcParams();
		Map<String, Long> mIndex = mPrarms.stream().collect(Collectors.groupingBy(n -> {
			ProcedureParamModel _param = n;
			return _param.getProcCode() + "#" + _param.getParamIndex();
		}, Collectors.counting()));
		long mIndexCount = mIndex.values().stream().filter(n -> n > 1).count();
		if (mIndexCount > 0) {
			throw new Exception("Exec【" + proc.getProcCode() + "】 Error." + "Procedure Duplicate");
		}
		List<ProcedureParamModel> outParams = mPrarms.stream().filter(n -> "OUT".equals(n.getParamInOutType())
				|| "IN/OUT".equals(n.getParamInOutType()) || "INOUT".equals(n.getParamInOutType()))
				.collect(Collectors.toList());
		try {
			if (outParams.size() > 0) {
				Map<String, Object> mObjMap = callProcedure(proc.getProcCode(), mPrarms);
				if (null == mObjMap || mObjMap.isEmpty()) {
					throw new SQLException("Out Param is null");
				}
				for (String key : mObjMap.keySet()) {
					for (ProcedureParamModel procedureParamModel : outParams) {
						if (key.equals(procedureParamModel.getParamName())) {
							procedureParamModel.setParamValue(mObjMap.get(key));
						}
					}
				}
			}
		} catch (SQLException ex) {
			throw new SQLException("Exec Procedure 【" + proc.getProcCode() + "】 Error." + ex.getMessage(), ex);
		}
		return outParams;
	}

	/**
	 * @Description:执行存储过程 由于pg的部分类型使用平台的方法有问题，故重新封装
	 * @Param:
	 * @return:
	 * @Author: caojf
	 * @Date: 2020/9/28
	 */
	public Map<String, Object> callProcedure(String procName, List<ProcedureParamModel> mPrarms) throws SQLException {

		List<Object> outList = null;
		// 存储过程传入参数
		Map<String, Object> inArgIndexValueMap = new HashMap<String, Object>();
		for (int i = 0; i < mPrarms.size(); i++) {
			ProcedureParamModel procedureParamModel = mPrarms.get(i);
			if (!"OUT".equals(procedureParamModel.getParamInOutType())) {
				inArgIndexValueMap.put(procedureParamModel.getParamName(),
						StrKit.toString(procedureParamModel.getParamValue()));
			}
		}
		Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure(procName, inArgIndexValueMap);
		return result;
	}

	/**
	 * @Description: 获取指令主表信息信息
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public Map getCommandInfo(String cmdCode) {
		String sql = "SELECT * FROM T_COMMAND_LIST WHERE TCL_CODE = ?";
		return ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { cmdCode });
	}

	/**
	 * @Description: 获取所有指令
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public List<Map<String, Object>> getAllCommandInfo() {
		String sql = "SELECT * FROM T_COMMAND_LIST ORDER BY TCL_CODE";
		return ServiceFacade.getDaoSupport().queryForMapList(sql);
	}

	/**
	 * @Description: 获取指令存储过程
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public List<Map<String, Object>> getCommandProc(String cmdCode) {
		String sql = "SELECT UPPER(A.WPL_CODE) WPL_CODE,A.TCL_CODE,A.TOA_CODE,A.TOA_INDEX,B.WPL_NAME,B.WPL_TYPE,B.WPL_REMARK,B.ID,B.WPL_DESC,B.WPL_EXECUTE_TYPE,B.MS_CLASS_CODE_ID\n"
				+ "  FROM T_COMMAND_ATION_PROCE A\n" + "LEFT JOIN T_PROCEDURE_LIST B ON A.WPL_CODE=B.WPL_CODE"
				+ " WHERE A.TCL_CODE = ?\n" + " ORDER BY A.TOA_INDEX";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { cmdCode });
	}

	/*
	 * PG: SELECT upper((routines.routine_name)::text) AS prcname,
	 * upper((parameters.parameter_name)::text) AS paraname,
	 * upper((parameters.parameter_mode)::text) AS in_out,
	 * upper((parameters.data_type)::text) AS data_type,
	 * (parameters.dtd_identifier)::integer AS colorder, 500 AS data_length FROM
	 * (information_schema.routines JOIN information_schema.parameters ON
	 * (((routines.specific_name)::text = (parameters.specific_name)::text))) WHERE
	 * ((routines.specific_schema)::name IN ( SELECT CURRENT_USER AS "current_user"
	 * FROM CURRENT_USER "current_user"("current_user"))) ORDER BY
	 * routines.routine_name, parameters.ordinal_position
	 * 
	 * 
	 * 
	 * ORACLE: CREATE OR REPLACE VIEW V_PROCE_PARA_LIST AS SELECT OBJECT_NAME
	 * PRCNAME ,ARGUMENT_NAME PARANAME , DATA_TYPE,DATA_LENGTH,DATA_SCALE
	 * SCALE,IN_OUT,SEQUENCE COLORDER,OWNER FROM ALL_ARGUMENTS WITH READ ONLY;
	 */
	/**
	 * @Description: 获取指令存储过程参数
	 * @Param:
	 * @return:
	 * @throws SQLException
	 * @Author:caojf
	 * @Date:
	 */
	public List<Map<String, Object>> getCommandProcParam(String cmdCode) throws SQLException {
		// 更改为从视图读取数据
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
		String sql = "SELECT PRCNAME OBJECT_NAME, PARANAME ARGUMENT_NAME, DATA_TYPE, IN_OUT, COLORDER \"POSITION\", DATA_TYPE PLS_TYPE\n"
				+ "  FROM V_PROCE_PARA_LIST\n" + " WHERE PRCNAME IN (SELECT UPPER(WPL_CODE)\n"
				+ "                     FROM T_COMMAND_ATION_PROCE\n" + "                    WHERE TCL_CODE = ?)\n"
					+ "  ORDER BY PRCNAME,COLORDER";

		return ServiceFacade.getDaoSupport().queryForMapList(sql,
					new Object[] { cmdCode });

		} else {
			String sql = "SELECT PRCNAME OBJECT_NAME, PARANAME ARGUMENT_NAME, DATA_TYPE, IN_OUT, COLORDER \"POSITION\", DATA_TYPE PLS_TYPE\n"
					+ "  FROM V_PROCE_PARA_LIST\n" + " WHERE PRCNAME IN (SELECT UPPER(WPL_CODE)\n"
					+ "                     FROM T_COMMAND_ATION_PROCE\n" + "                    WHERE TCL_CODE = ?)\n"
					+ " AND OWNER =? "
					+ " ORDER BY PRCNAME,COLORDER";
			// , ServiceFacade.getDaoSupport().getConnection().getSchema()
			return ServiceFacade.getDaoSupport().queryForMapList(sql,
					new Object[] { cmdCode, ServiceFacade.getPropertiesParamService()
							.getProperty("spring.datasource.druid.master.username").toUpperCase() });
		}
	}

	/**
	 * @Description: 获取存储过程参数
	 * @Param: procCode 存储过程名称
	 * @return:
	 * @throws S QLException
	 * @Author:caojf
	 * @Date:
	 */
	public List<Map<String, Object>> getProcParam(String procCode) throws SQLException {
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
		String sql = "SELECT PRCNAME   OBJECT_NAME,\n" + "       PARANAME  ARGUMENT_NAME,\n" + "       DATA_TYPE,\n"
				+ "       IN_OUT,\n" + "       COLORDER  \"POSITION\",\n" + "       DATA_TYPE PLS_TYPE\n"
					+ "  FROM V_PROCE_PARA_LIST WHERE PRCNAME = ? \n" + " ORDER BY PRCNAME, COLORDER";
			return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { procCode.toUpperCase() });
		} else {
			String sql = "SELECT PRCNAME   OBJECT_NAME,\n" + "       PARANAME  ARGUMENT_NAME,\n" + "       DATA_TYPE,\n"
					+ "       IN_OUT,\n" + "       COLORDER  \"POSITION\",\n" + "       DATA_TYPE PLS_TYPE\n"
					+ "  FROM V_PROCE_PARA_LIST WHERE PRCNAME = ? \n" + "AND OWNER =? ORDER BY PRCNAME, COLORDER";
			return ServiceFacade.getDaoSupport().queryForMapList(sql,
					new Object[] { procCode.toUpperCase(), ServiceFacade.getPropertiesParamService()
							.getProperty("spring.datasource.druid.master.username").toUpperCase() });
		}

	}

	/**
	 * @Description: 获指令动作信息
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public List<Map<String, Object>> getCommandAction(String cmdCode) {
		String sql = "SELECT *\n" + "  FROM T_COMMAND_ACTION\n" + " WHERE TCL_CODE = ?\n" + " ORDER BY TCA_INDEX";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { cmdCode });
	}

	/**
	 * @Description: 获取指令动作参数
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public List<Map<String, Object>> getCommandActionParam(String cmdCode) {
		String sql = "SELECT *\n" + "  FROM T_OPERATION_ACTION\n" + " WHERE TOA_CODE IN\n"
				+ "       (SELECT TOA_CODE FROM T_COMMAND_ACTION WHERE TCL_CODE = ?)";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { cmdCode });
	}

	/**
	 * @Description: 获取动作流程信息
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public List<Map<String, Object>> getCommandActionFlow(String cmdCode) {
		String sql = "SELECT * FROM T_COMMAND_ACTION_FLOW WHERE TCL_CODE = ?";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { cmdCode });
	}

	/**
	 * @Description: 获取数据库类型转换工具
	 * @Param:
	 * @return:
	 * @Author: caojf
	 * @Date: 2020/9/28
	 */
	public static ITypeConvert getTypeConvert() {
		ITypeConvert typeConvert = null;
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			typeConvert = new PostgreSqlTypeConvert();
		} else if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			typeConvert = new OracleTypeConvert();
		}
		return typeConvert;
	}

	/**
	 * 将对象序列化为字符串
	 *
	 * @param obj 需要序列化的对象
	 * @return 返回序列化后的字符串
	 * @throws IOException
	 * @author caojf
	 */
	public static String serialize(Object obj) throws IOException {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		ObjectOutputStream objectOutputStream;
		objectOutputStream = new ObjectOutputStream(byteArrayOutputStream);
		objectOutputStream.writeObject(obj);
		String string = byteArrayOutputStream.toString("ISO-8859-1");
		objectOutputStream.close();
		return string;
	}

	/**
	 * 将字符串反序列化为对象
	 *
	 * @param str 需要序列化的对象
	 * @return 返回反序列化后的对象
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @author caojf
	 */
	public static Object serializeToObject(String str) throws IOException, ClassNotFoundException {
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(str.getBytes("ISO-8859-1"));
		ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream);
		Object object = objectInputStream.readObject();
		objectInputStream.close();
		byteArrayInputStream.close();
		return object;
	}
}
