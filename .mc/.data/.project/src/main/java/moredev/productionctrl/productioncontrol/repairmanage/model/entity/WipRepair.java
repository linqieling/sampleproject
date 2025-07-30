package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：维修信息表模型
 * @author lj
 * 2024-08-27
 */
@Table("T_WIP_REPAIR")
@DataVersion
public class WipRepair implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 责任部门
	*/
	@Column(name = "DUTY_DEPT")
	@JsonProperty("dutyDept")
	private String dutyDept;
	/**
	* 不良责任
	*/
	@Column(name = "ERROR_DUTY")
	@JsonProperty("errorDuty")
	private String errorDuty;
	/**
	* 不良物料ID
	*/
	@Column(name = "ERROR_ITEM_ID")
	@JsonProperty("errorItemId")
	private String errorItemId;
	/**
	* 不良点位
	*/
	@Column(name = "ERROR_POINT_LOCATION")
	@JsonProperty("errorPointLocation")
	private String errorPointLocation;
	/**
	* 不良原因
	*/
	@Column(name = "ERROR_REASON")
	@JsonProperty("errorReason")
	private String errorReason;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 原因描述
	*/
	@Column(name = "REASON_DESC")
	@JsonProperty("reasonDesc")
	private String reasonDesc;
	/**
	* 维修结果 0 NG  1 OK
	*/
	@Column(name = "REPAIR_RESULT")
	@JsonProperty("repairResult")
	private String repairResult;
	/**
	* 维修时间
	*/
	@Column(name = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private Date repairTime;
	/**
	* 维修人
	*/
	@Column(name = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;
	/**
	* 维修方法
	*/
	@Column(name = "REPAIR_WAY")
	@JsonProperty("repairWay")
	private String repairWay;
	/**
	* 解绑原因
	*/
	@Column(name = "UNBOUND_REASON")
	@JsonProperty("unboundReason")
	private String unboundReason;
	/**
	* 维修工作中心ID
	*/
	@Column(name = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 维修工作中心SN
	*/
	@Column(name = "WORKSTATION_SN")
	@JsonProperty("workstationSn")
	private String workstationSn;
	/**
	* 不良ID
	*/
	@Column(name = "WR_ID")
	@JsonProperty("wrId")
	private String wrId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDutyDept() {
		return this.dutyDept;
	}

	public void setDutyDept(String dutyDept) {
		this.dutyDept = dutyDept;
	}

	public String getErrorDuty() {
		return this.errorDuty;
	}

	public void setErrorDuty(String errorDuty) {
		this.errorDuty = errorDuty;
	}

	public String getErrorItemId() {
		return this.errorItemId;
	}

	public void setErrorItemId(String errorItemId) {
		this.errorItemId = errorItemId;
	}

	public String getErrorPointLocation() {
		return this.errorPointLocation;
	}

	public void setErrorPointLocation(String errorPointLocation) {
		this.errorPointLocation = errorPointLocation;
	}

	public String getErrorReason() {
		return this.errorReason;
	}

	public void setErrorReason(String errorReason) {
		this.errorReason = errorReason;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getReasonDesc() {
		return this.reasonDesc;
	}

	public void setReasonDesc(String reasonDesc) {
		this.reasonDesc = reasonDesc;
	}

	public String getRepairResult() {
		return this.repairResult;
	}

	public void setRepairResult(String repairResult) {
		this.repairResult = repairResult;
	}

	public Date getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(Date repairTime) {
		this.repairTime = repairTime;
	}

	public String getRepairUser() {
		return this.repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public String getRepairWay() {
		return this.repairWay;
	}

	public void setRepairWay(String repairWay) {
		this.repairWay = repairWay;
	}

	public String getUnboundReason() {
		return this.unboundReason;
	}

	public void setUnboundReason(String unboundReason) {
		this.unboundReason = unboundReason;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getWorkstationSn() {
		return this.workstationSn;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public String getWrId() {
		return this.wrId;
	}

	public void setWrId(String wrId) {
		this.wrId = wrId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}