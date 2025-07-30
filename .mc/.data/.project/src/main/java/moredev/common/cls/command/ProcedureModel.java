package moredev.common.cls.command;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.algorithm.enums.AlgorParamType;
import com.more.fw.common.tools.StrKit;

/**
 * @author caojf
 * @Title 存储过程对象模型
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since 2020-07-30 增加java类型 caojf
 */
public class ProcedureModel implements Serializable {
	// 指令代码
	private String commandCode;
	// 动作代码
	private String actionCode;
	// 存储过程代码
	private String procCode;
	// 存储过程名称
	private String procName;
	// 存储过程顺序
	private int procIndex;
	// 关联类ID
	private String classId;
	// 算法类型(C:java)
	private String executeType;
	// 存储过程参数
	private List<ProcedureParamModel> procParams;
	// java算法构造函数参数
	private Map<String, AlgorParamType> algorParams;
	// java类型算法时new的当前实例
	private Object javaIns;

	public String getCommandCode() {
		return commandCode;
	}

	public void setCommandCode(String commandCode) {
		this.commandCode = commandCode;
	}

	public String getActionCode() {
		return actionCode;
	}

	public void setActionCode(String actionCode) {
		this.actionCode = actionCode;
	}

	public String getProcCode() {
		return procCode;
	}

	public void setProcCode(String procCode) {
		this.procCode = procCode;
	}

	public String getProcName() {
		return procName;
	}

	public void setProcName(String procName) {
		this.procName = procName;
	}

	public int getProcIndex() {
		return procIndex;
	}

	public void setProcIndex(int procIndex) {
		this.procIndex = procIndex;
	}

	public List<ProcedureParamModel> getProcParams() {
		return procParams;
	}

	public void setProcParams(List<ProcedureParamModel> procParams) {
		this.procParams = procParams;
	}

	public String getClassId() {
		return classId;
	}

	public void setClassId(String classId) {
		this.classId = classId;
	}

	public String getExecuteType() {
		return executeType;
	}

	public void setExecuteType(String executeType) {
		this.executeType = executeType;
	}

	public Map<String, AlgorParamType> getAlgorParams() {
		return algorParams;
	}

	public void setAlgorParams(Map<String, AlgorParamType> algorParams) {
		this.algorParams = algorParams;
	}

	public Object getJavaIns() {
		return javaIns;
	}

	public void setJavaIns(Object javaIns) {
		this.javaIns = javaIns;
	}

	/**
	 * @Description: 设置参数值
	 * @Param: paramName 参数名称
	 * @Param: paramValue 参数值
	 * @return:
	 * @Author:caojf
	 * @Date:2020-09-28 增加pg库部分数据类型的
	 */
	public void setProcParamValue(String paramName, Object paramValue) {

		if ("C".equals(this.executeType) && (this.algorParams == null || this.algorParams.size() == 0)) {
			if (procParams == null) {
				procParams = new ArrayList<ProcedureParamModel>();
			}
			ProcedureParamModel mParam = new ProcedureParamModel();
			mParam.setProcCode(this.getProcCode());
			mParam.setParamInOutType("IN");
			mParam.setParamName(paramName);
			mParam.setParamValue(paramValue);
			procParams.add(mParam);
		}
		if (procParams != null && procParams.size() > 0) {
			for (int i = 0; i < procParams.size(); i++) {
				ProcedureParamModel mParam = procParams.get(i);
				if (mParam.getParamName().equals(paramName) && (mParam.getParamInOutType().equals("IN")
						|| mParam.getParamInOutType().equals("IN/OUT") || mParam.getParamInOutType().equals("INOUT"))) {
					if (mParam.getParamDataType().contains("INT") || mParam.getParamDataType().equals("NUMERIC")) {
						mParam.setParamValue(StrKit.toInt(StrKit.toString(paramValue), 1));
					} else if (mParam.getParamDataType().equals("BOOLEAN")) {
						mParam.setParamValue(StrKit.toBoolean(StrKit.toString(paramValue)));
					} else {
						mParam.setParamValue(paramValue);
					}
				}
			}
//           以下写法有效率问题，改为直接用for循环
//            List<ProcedureParamModel> mParamList = procParams.stream().filter(n -> n.getParamName().equals(paramName)
//                    && (n.getParamInOutType().equals("IN")
//                    || n.getParamInOutType().equals("IN/OUT") || n.getParamInOutType().equals("INOUT"))).collect(Collectors.toList());
//            if (mParamList != null && mParamList.size() > 0) {
//                ProcedureParamModel mParam = mParamList.get(0);
//                if (mParam.getParamDataType().contains("INT") || mParam.getParamDataType().equals("NUMERIC")) {
//                    mParam.setParamValue(StringUtils.toInteger(paramValue));
//                } else if (mParam.getParamDataType().equals("BOOLEAN")) {
//                    mParam.setParamValue(StringUtils.toboolean(paramValue));
//                } else {
//                    mParam.setParamValue(paramValue);
//                }
//            }
		}

	}

	/**
	 * @Description: 设置参数值
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public void setProcParamValue1(String paramName, Object paramValue) {
		if (procParams != null && procParams.size() > 0) {
			for (int i = 0; i < procParams.size(); i++) {
				ProcedureParamModel _mParam = procParams.get(i);
				if (_mParam.getParamName().equals(paramName)
						&& (_mParam.getParamInOutType().equals("IN") || _mParam.getParamInOutType().equals("IN/OUT")
								|| _mParam.getParamInOutType().equals("INOUT"))) {
					_mParam.setParamValue(paramValue);
					break;
				}
			}
		}
	}

	/**
	 * @Description: 获取参数值
	 * @Param: paramName 参数名称
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	public Object getProParamValue(String paramName) {
		if (procParams != null && procParams.size() > 0) {
			Object paramValue = null;
			try {
				paramValue = procParams.stream().filter(n -> n.getParamName().equals(paramName)).findFirst().get()
						.getParamValue();
			} catch (Exception ex) {
				return null;
			}
			return paramValue;
		}
		return null;
	}
//    /**
//     * @Description: 初始化存储过程参数
//     * @Param:
//     * @return:
//     * @Author:caojf
//     * @Date:
//     */
//    public void initProcedureParams() {
//        if (this.getProcCode() != null) {
//            CommandDbHelper mHelper = new CommandDbHelper();
//            mHelper.initProcedureParams(this);
//        }
//    }
//
//    /**
//     * @Description: 执行存储过程
//     * @Param:
//     * @return:
//     * @Author:caojf
//     * @Date:
//     */
//    public List<ProcedureParamModel> execProcedure() throws Exception {
//        return new CommandDbHelper().execProcedure(this);
//    }
}