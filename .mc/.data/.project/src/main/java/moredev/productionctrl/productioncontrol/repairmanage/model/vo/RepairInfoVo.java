package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class RepairInfoVo {

	@Column(name = "ID")
	@JsonProperty("id")
	private String id;

	@Column(name = "ERROR_REASON")
	@JsonProperty("errorReason")
	private String errorReason;

	@Column(name = "ERROR_REASON_NAME")
	@JsonProperty("errorReasonName")
	private String errorReasonName;

	@Column(name = "REASON_DESC")
	@JsonProperty("reasonDesc")
	private String reasonDesc;

	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@Column(name = "WORK_STATIONSN")
	@JsonProperty("workStationSn")
	private String workStationSn;

	@Column(name = "AREA_NAME")
	@JsonProperty("areaAame")
	private String areaAame;

	@Column(name = "DUTY_DEPT")
	@JsonProperty("dutyDept")
	private String dutyDept;

	@Column(name = "DUTY_DEPT_NAME")
	@JsonProperty("dutyDeptName")
	private String dutyDeptName;

	@Column(name = "REPAIR_RESULT")
	@JsonProperty("repairResult")
	private String repairResult;

	@Column(name = "REPAIR_RESULT_NAME")
	@JsonProperty("repairResultName")
	private String repairResultName;

	@Column(name = "REPAIR_WAY")
	@JsonProperty("repairWay")
	private String repairWay;

	@Column(name = "REPAIR_WAY_NAME")
	@JsonProperty("repairWayName")
	private String repairWayName;

	@Column(name = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private Date repairTime;

	@Column(name = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;

	@Column(name = "REPAIR_USER_NAME")
	@JsonProperty("repairUserName")
	private String repairUserName;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getErrorReason() {
		return errorReason;
	}

	public void setErrorReason(String errorReason) {
		this.errorReason = errorReason;
	}

	public String getErrorReasonName() {
		return errorReasonName;
	}

	public void setErrorReasonName(String errorReasonName) {
		this.errorReasonName = errorReasonName;
	}

	public String getReasonDesc() {
		return reasonDesc;
	}

	public void setReasonDesc(String reasonDesc) {
		this.reasonDesc = reasonDesc;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getWorkStationSn() {
		return workStationSn;
	}

	public void setWorkStationSn(String workStationSn) {
		this.workStationSn = workStationSn;
	}

	public String getAreaAame() {
		return areaAame;
	}

	public void setAreaAame(String areaAame) {
		this.areaAame = areaAame;
	}

	public String getDutyDept() {
		return dutyDept;
	}

	public void setDutyDept(String dutyDept) {
		this.dutyDept = dutyDept;
	}

	public String getDutyDeptName() {
		return dutyDeptName;
	}

	public void setDutyDeptName(String dutyDeptName) {
		this.dutyDeptName = dutyDeptName;
	}

	public String getRepairResult() {
		return repairResult;
	}

	public void setRepairResult(String repairResult) {
		this.repairResult = repairResult;
	}

	public String getRepairResultName() {
		return repairResultName;
	}

	public void setRepairResultName(String repairResultName) {
		this.repairResultName = repairResultName;
	}

	public String getRepairWay() {
		return repairWay;
	}

	public void setRepairWay(String repairWay) {
		this.repairWay = repairWay;
	}

	public String getRepairWayName() {
		return repairWayName;
	}

	public void setRepairWayName(String repairWayName) {
		this.repairWayName = repairWayName;
	}

	public Date getRepairTime() {
		return repairTime;
	}

	public void setRepairTime(Date repairTime) {
		this.repairTime = repairTime;
	}

	public String getRepairUser() {
		return repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public String getRepairUserName() {
		return repairUserName;
	}

	public void setRepairUserName(String repairUserName) {
		this.repairUserName = repairUserName;
	}

}
