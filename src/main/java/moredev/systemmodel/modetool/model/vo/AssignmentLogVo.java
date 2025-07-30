package moredev.systemmodel.modetool.model.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class AssignmentLogVo {
	@Column(name = "DMP_ADDRESS")
	@JsonProperty("dmpAddress")
	private String dmpAddress;

	@Column(name = "SERVER_ADDRESS")
	@JsonProperty("serverAddress")
	private String serverAddress;

	@Column(name = "SERVER_MAC")
	@JsonProperty("serverMac")
	private String serverMac;

	@Column(name = "BEGIN_TIME")
	@JsonProperty("beginTime")
	private Date beginTime;

	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;

	@Column(name = "INPUTTEXT")
	@JsonProperty("inputText")
	private String inputText;

	@Column(name = "RETURNTEXT")
	@JsonProperty("returnText")
	private String returnText;

	@Column(name = "TFTL_ID")
	@JsonProperty("tftlId")
	private String tftlId;

	@Column(name = "TFTRL_NAME")
	@JsonProperty("tftrlName")
	private String tftrlName;

	@Column(name = "TASKID")
	@JsonProperty("taskId")
	private String taskId;

	@Column(name = "OFFSET")
	@JsonProperty("offset")
	private int offset;

	@Column(name = "LIMIT")
	@JsonProperty("limit")
	private int limit;

	public String getDmpAddress() {
		return dmpAddress;
	}

	public void setDmpAddress(String dmpAddress) {
		this.dmpAddress = dmpAddress;
	}

	public String getServerAddress() {
		return serverAddress;
	}

	public void setServerAddress(String serverAddress) {
		this.serverAddress = serverAddress;
	}

	public String getServerMac() {
		return serverMac;
	}

	public void setServerMac(String serverMac) {
		this.serverMac = serverMac;
	}

	public Date getBeginTime() {
		return beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getInputText() {
		return inputText;
	}

	public void setInputText(String inputText) {
		this.inputText = inputText;
	}

	public String getReturnText() {
		return returnText;
	}

	public void setReturnText(String returnText) {
		this.returnText = returnText;
	}

	public String getTaskId() {
		return taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}

	public int getOffset() {
		return offset;
	}

	public void setOffset(int offset) {
		this.offset = offset;
	}

	public int getLimit() {
		return limit;
	}

	public void setLimit(int limit) {
		this.limit = limit;
	}

	public String getTftlId() {
		return tftlId;
	}

	public void setTftlId(String tftlId) {
		this.tftlId = tftlId;
	}

	public String getTftrlName() {
		return tftrlName;
	}

	public void setTftrlName(String tftrlName) {
		this.tftrlName = tftrlName;
	}

}
