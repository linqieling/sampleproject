package moredev.common.cls.command;

import java.io.Serializable;
import java.util.List;

public class ActionModel implements Serializable {
	// 指令代码
	private String commandCode;
	// 动作代码
	private String actionCode;
	// 动作名称 COMMANDINIT 默认自动执行
	private String actionName;
	// 动作顺序
	private int actionIndex;
	// 分支动作 返回NG时进入
	private String errAction;
	// 动作类型 A:最后动作 B:退出指令
	private String actionType;
	// 参数保存方式 01：指令集 02：指令 03：循环至最后动作 04：最后动作
	private String paramSaveType;
	// 动作提示信息
	private String actionMessage;
	// 动作输入参数代码
	private String actionParam;
	// 动作输入参数长度
	private int actionParamLength;
	// 动作类型 A：系统 B：普通
	// private String actionType;
	// 流程码列表
	private List<FlowModel> flowList;
	// 存储过程列表
	private List<ProcedureModel> proceList;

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

	public String getActionName() {
		return actionName;
	}

	public void setActionName(String actionName) {
		this.actionName = actionName;
	}

	public int getActionIndex() {
		return actionIndex;
	}

	public void setActionIndex(int actionIndex) {
		this.actionIndex = actionIndex;
	}

	public String getErrAction() {
		return errAction;
	}

	public void setErrAction(String errAction) {
		this.errAction = errAction;
	}

	public String getActionType() {
		return actionType;
	}

	public void setActionType(String actionType) {
		this.actionType = actionType;
	}

	public String getParamSaveType() {
		return paramSaveType;
	}

	public void setParamSaveType(String paramSaveType) {
		this.paramSaveType = paramSaveType;
	}

	public String getActionMessage() {
		return actionMessage;
	}

	public void setActionMessage(String actionMessage) {
		this.actionMessage = actionMessage;
	}

	public String getActionParam() {
		return actionParam;
	}

	public void setActionParam(String actionParam) {
		this.actionParam = actionParam;
	}

	public int getActionParamLength() {
		return actionParamLength;
	}

	public void setActionParamLength(int actionParamLength) {
		this.actionParamLength = actionParamLength;
	}

	public List<FlowModel> getFlowList() {
		return flowList;
	}

	public void setFlowList(List<FlowModel> flowList) {
		this.flowList = flowList;
	}

	public List<ProcedureModel> getProceList() {
		return proceList;
	}

	public void setProceList(List<ProcedureModel> proceList) {
		this.proceList = proceList;
	}
}
