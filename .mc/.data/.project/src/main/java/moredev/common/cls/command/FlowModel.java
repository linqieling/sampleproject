package moredev.common.cls.command;

import java.io.Serializable;

/**
 * @author caojf
 * @Title 流程码模型对象
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since
 */
public class FlowModel implements Serializable {
	// 指令代码
	private String commandCode;
	// 动作代码
	private String actionCode;
	// 流程码
	private String flowCode;
	// 下一动作
	private String nextActionCode;
	// 备注
	private String remark;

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

	public String getFlowCode() {
		return flowCode;
	}

	public void setFlowCode(String flowCode) {
		this.flowCode = flowCode;
	}

	public String getNextActionCode() {
		return nextActionCode;
	}

	public void setNextActionCode(String nextActionCode) {
		this.nextActionCode = nextActionCode;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
}
