package moredev.common.cls.command;

import java.io.Serializable;

/**
 * @author caojf
 * @Title 存储过程参数模型
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since
 */
public class ProcedureParamModel implements Serializable {
	// 存储过程代码
	private String procCode;
	// 参数名称
	private String paramName;
	// 参数顺序
	private int paramIndex;
	// 参数数据类型
	private String paramDataType;
	// 参数输入输出类型 IN，IN/OUT，OUT
	private String paramInOutType;
	// 参数值
	private Object paramValue;

	public String getProcCode() {
		return procCode;
	}

	public void setProcCode(String procCode) {
		this.procCode = procCode;
	}

	public String getParamName() {
		return paramName;

	}

	public void setParamName(String paramName) {
		this.paramName = paramName;
	}

	public int getParamIndex() {
		return paramIndex;
	}

	public void setParamIndex(int paramIndex) {
		this.paramIndex = paramIndex;
	}

	public String getParamDataType() {
		return paramDataType;
	}

	public void setParamDataType(String paramDataType) {
		this.paramDataType = paramDataType;
	}

	public String getParamInOutType() {
		return paramInOutType;
	}

	public void setParamInOutType(String paramInOutType) {
		this.paramInOutType = paramInOutType;
	}

	public Object getParamValue() {
		return paramValue;
	}

	public void setParamValue(Object paramValue) {
		this.paramValue = paramValue;
	}
}
