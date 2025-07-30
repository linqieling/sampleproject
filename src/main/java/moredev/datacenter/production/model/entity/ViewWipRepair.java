package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：维修知识库虚拟表模型
* @author cgc
* 2023-04-06
*/
@BussVirtualTable
@DataVersion
public class ViewWipRepair   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 部门
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 不良ID
	*/
	@BussVirtualColumn(alias = "WR_ID")
	@JsonProperty("wrId")
	private String wrId;
	/**
	* 不良代码
	*/
	@BussVirtualColumn(alias = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 不良原因
	*/
	@BussVirtualColumn(alias = "ERROR_REASON")
	@JsonProperty("errorReason")
	private String errorReason;
	/**
	* 不良原因NAME
	*/
	@BussVirtualColumn(alias = "ERROR_REASON_NAME")
	@JsonProperty("errorReasonName")
	private String errorReasonName;
	/**
	* 原因描述
	*/
	@BussVirtualColumn(alias = "REASON_DESC")
	@JsonProperty("reasonDesc")
	private String reasonDesc;
	/**
	* 不良物料ID
	*/
	@BussVirtualColumn(alias = "ERROR_ITEM_ID")
	@JsonProperty("errorItemId")
	private String errorItemId;
	/**
	* 不良物料
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 不良现象
	*/
	@BussVirtualColumn(alias = "ERROR_DESC")
	@JsonProperty("errorDesc")
	private String errorDesc;
	/**
	* 维修结果
	*/
	@BussVirtualColumn(alias = "REPAIR_RESULT")
	@JsonProperty("repairResult")
	private String repairResult;
	/**
	* 维修结果NAME
	*/
	@BussVirtualColumn(alias = "REPAIR_RESULT_NAME")
	@JsonProperty("repairResultName")
	private String repairResultName;
	/**
	* 维修工作中心SN
	*/
	@BussVirtualColumn(alias = "WORKSTATION_SN")
	@JsonProperty("workstationSn")
	private String workstationSn;
	/**
	* 维修工作中心
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 责任部门
	*/
	@BussVirtualColumn(alias = "DUTY_DEPT")
	@JsonProperty("dutyDept")
	private String dutyDept;
	/**
	* 责任部门NAME
	*/
	@BussVirtualColumn(alias = "DUTY_DEPT_NAME")
	@JsonProperty("dutyDeptName")
	private String dutyDeptName;
	/**
	* 维修方法
	*/
	@BussVirtualColumn(alias = "REPAIR_WAY")
	@JsonProperty("repairWay")
	private String repairWay;
	/**
	* 维修方法NAME
	*/
	@BussVirtualColumn(alias = "REPAIR_WAY_NAME")
	@JsonProperty("repairWayName")
	private String repairWayName;
	/**
	* 维修时间
	*/
	@BussVirtualColumn(alias = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private String repairTime;
	/**
	* 备注
	*/
	@BussVirtualColumn(alias = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 维修人
	*/
	@BussVirtualColumn(alias = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;
	/**
	* 维修人NAME
	*/
	@BussVirtualColumn(alias = "REPAIR_USER_NAME")
	@JsonProperty("repairUserName")
	private String repairUserName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getWrId() {
		return this.wrId;
	}

	public void setWrId(String wrId) {
		this.wrId = wrId;
	}

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorReason() {
		return this.errorReason;
	}

	public void setErrorReason(String errorReason) {
		this.errorReason = errorReason;
	}

	public String getErrorReasonName() {
		return this.errorReasonName;
	}

	public void setErrorReasonName(String errorReasonName) {
		this.errorReasonName = errorReasonName;
	}

	public String getReasonDesc() {
		return this.reasonDesc;
	}

	public void setReasonDesc(String reasonDesc) {
		this.reasonDesc = reasonDesc;
	}

	public String getErrorItemId() {
		return this.errorItemId;
	}

	public void setErrorItemId(String errorItemId) {
		this.errorItemId = errorItemId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getErrorDesc() {
		return this.errorDesc;
	}

	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}

	public String getRepairResult() {
		return this.repairResult;
	}

	public void setRepairResult(String repairResult) {
		this.repairResult = repairResult;
	}

	public String getRepairResultName() {
		return this.repairResultName;
	}

	public void setRepairResultName(String repairResultName) {
		this.repairResultName = repairResultName;
	}

	public String getWorkstationSn() {
		return this.workstationSn;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getDutyDept() {
		return this.dutyDept;
	}

	public void setDutyDept(String dutyDept) {
		this.dutyDept = dutyDept;
	}

	public String getDutyDeptName() {
		return this.dutyDeptName;
	}

	public void setDutyDeptName(String dutyDeptName) {
		this.dutyDeptName = dutyDeptName;
	}

	public String getRepairWay() {
		return this.repairWay;
	}

	public void setRepairWay(String repairWay) {
		this.repairWay = repairWay;
	}

	public String getRepairWayName() {
		return this.repairWayName;
	}

	public void setRepairWayName(String repairWayName) {
		this.repairWayName = repairWayName;
	}

	public String getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(String repairTime) {
		this.repairTime = repairTime;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getRepairUser() {
		return this.repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public String getRepairUserName() {
		return this.repairUserName;
	}

	public void setRepairUserName(String repairUserName) {
		this.repairUserName = repairUserName;
	}


}