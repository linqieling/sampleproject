package moredev.productionctrl.productioncontrol.wipstoptime.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：线体无效时间信息模型
 * @author diguang.li
 * 2025-12-16
 */
@Table("T_WIP_STOP_TIME_INFO")
@DataVersion
public class WipStopTimeInfo implements BaseDomain {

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
	* 线别ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 审核意见
	*/
	@Column(name = "AUDIT_MEMO")
	@JsonProperty("auditMemo")
	private String auditMemo;
	/**
	* 审核时间
	*/
	@Column(name = "AUDIT_TIME")
	@JsonProperty("auditTime")
	private Date auditTime;
	/**
	* 审核人
	*/
	@Column(name = "AUDIT_USER")
	@JsonProperty("auditUser")
	private String auditUser;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 维护原因
	*/
	@Column(name = "MT_REASON")
	@JsonProperty("mtReason")
	private String mtReason;
	/**
	* 维护时间
	*/
	@Column(name = "MT_TIME")
	@JsonProperty("mtTime")
	private Date mtTime;
	/**
	* 维护人
	*/
	@Column(name = "MT_USER")
	@JsonProperty("mtUser")
	private String mtUser;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 停线开始时间
	*/
	@Column(name = "STOP_BEGIN")
	@JsonProperty("stopBegin")
	private Date stopBegin;
	/**
	* 停线结束时间
	*/
	@Column(name = "STOP_END")
	@JsonProperty("stopEnd")
	private Date stopEnd;
	/**
	* 停线来源
	*/
	@Column(name = "STOP_SOURCE")
	@JsonProperty("stopSource")
	private String stopSource;
	/**
	* 停线时长MIN
	*/
	@Column(name = "STOP_TIME")
	@JsonProperty("stopTime")
	private BigDecimal stopTime;
	/**
	* 停线类型
	*/
	@Column(name = "STOP_TYPE")
	@JsonProperty("stopType")
	private String stopType;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 工序名称
	*/
	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 停机类型
	*/
	@Column(name = "ANDON_TYPE")
	@JsonProperty("andonType")
	private String andonType;
	/**
	* 区域
	*/
	@Column(name = "AREA")
	@JsonProperty("area")
	private String area;
	/**
	* 机器号
	*/
	@Column(name = "DEVICE_NO")
	@JsonProperty("deviceNo")
	private String deviceNo;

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

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getAuditMemo() {
		return this.auditMemo;
	}

	public void setAuditMemo(String auditMemo) {
		this.auditMemo = auditMemo;
	}

	public Date getAuditTime() {
		return this.auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public String getAuditUser() {
		return this.auditUser;
	}

	public void setAuditUser(String auditUser) {
		this.auditUser = auditUser;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getMtReason() {
		return this.mtReason;
	}

	public void setMtReason(String mtReason) {
		this.mtReason = mtReason;
	}

	public Date getMtTime() {
		return this.mtTime;
	}

	public void setMtTime(Date mtTime) {
		this.mtTime = mtTime;
	}

	public String getMtUser() {
		return this.mtUser;
	}

	public void setMtUser(String mtUser) {
		this.mtUser = mtUser;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Date getStopBegin() {
		return this.stopBegin;
	}

	public void setStopBegin(Date stopBegin) {
		this.stopBegin = stopBegin;
	}

	public Date getStopEnd() {
		return this.stopEnd;
	}

	public void setStopEnd(Date stopEnd) {
		this.stopEnd = stopEnd;
	}

	public String getStopSource() {
		return this.stopSource;
	}

	public void setStopSource(String stopSource) {
		this.stopSource = stopSource;
	}

	public BigDecimal getStopTime() {
		return this.stopTime;
	}

	public void setStopTime(BigDecimal stopTime) {
		this.stopTime = stopTime;
	}

	public String getStopType() {
		return this.stopType;
	}

	public void setStopType(String stopType) {
		this.stopType = stopType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getAndonType() {
		return this.andonType;
	}

	public void setAndonType(String andonType) {
		this.andonType = andonType;
	}

	public String getArea() {
		return this.area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getDeviceNo() {
		return this.deviceNo;
	}

	public void setDeviceNo(String deviceNo) {
		this.deviceNo = deviceNo;
	}


}