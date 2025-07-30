package moredev.common.cls.command;

import java.io.Serializable;

/**
 * @author cjf
 * @Title 命令打印消息对象
 * @Description 〈功能详细描述〉
 * @ClassName
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 * @see
 * @since
 */
public class CommandPrintMessage implements Serializable {
	// 模板
	private String template;
	// 打印数量
	private String printCount;
	// 打印顺序
	private String printSeq;
	// 输入内容
	private String inputString;
	// 打印机
	private String printer;

	public String getTemplate() {
		return template;
	}

	public void setTemplate(String template) {
		this.template = template;
	}

	public String getPrintCount() {
		return printCount;
	}

	public void setPrintCount(String printCount) {
		this.printCount = printCount;
	}

	public String getPrintSeq() {
		return printSeq;
	}

	public void setPrintSeq(String printSeq) {
		this.printSeq = printSeq;
	}

	public String getInputString() {
		return inputString;
	}

	public void setInputString(String inputString) {
		this.inputString = inputString;
	}

	public String getPrinter() {
		return printer;
	}

	public void setPrinter(String printer) {
		this.printer = printer;
	}

}
