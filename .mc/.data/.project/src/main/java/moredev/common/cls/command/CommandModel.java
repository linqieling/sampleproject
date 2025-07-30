package moredev.common.cls.command;

import java.io.Serializable;
import java.util.List;

public class CommandModel implements Serializable {
	// 指令名称
	private String commandName;
	// 指令代码
	private String commandCode;
	// 指令集代码
	private String commandSet;
	// 动作集合
	private List<ActionModel> actionList;
	// 下一个动作
	private ActionModel nextAction;

	public String getCommandName() {
		return commandName;
	}

	public void setCommandName(String commandName) {
		this.commandName = commandName;
	}

	public String getCommandCode() {
		return commandCode;
	}

	public void setCommandCode(String commandCode) {
		this.commandCode = commandCode;
	}

	public String getCommandSet() {
		return commandSet;
	}

	public void setCommandSet(String commandSet) {
		this.commandSet = commandSet;
	}

	public List<ActionModel> getActionList() {
		return actionList;
	}

	public void setActionList(List<ActionModel> actionList) {
		this.actionList = actionList;
	}

	public ActionModel getNextAction() {
		return nextAction;
	}

	public void setNextAction(ActionModel nextAction) {
		this.nextAction = nextAction;
	}

	public CommandModel() {

	}

	public CommandModel(String cmdCode) {
		this.commandCode = cmdCode;
	}
}
