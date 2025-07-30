package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：设备在线LOG表模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_PM_DEVICE_ONLINE_LOG")
@DataVersion
public class PmDeviceOnlineLog implements BaseDomain {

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
	* 转产原因
	*/
	@Column(name = "CHANGE_REASON")
	@JsonProperty("changeReason")
	private String changeReason;
	/**
	* 设备ID
	*/
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	* 设备型号
	*/
	@Column(name = "DEVICE_MODEL")
	@JsonProperty("deviceModel")
	private String deviceModel;
	/**
	* 设备名称
	*/
	@Column(name = "DEVICE_NAME")
	@JsonProperty("deviceName")
	private String deviceName;
	/**
	* 设备编码
	*/
	@Column(name = "DEVICE_SN")
	@JsonProperty("deviceSn")
	private String deviceSn;
	/**
	* 设备状态数据字典:ONLINE_DEVICE_TYPE
	*/
	@Column(name = "DEVICE_STATUS")
	@JsonProperty("deviceStatus")
	private String deviceStatus;
	/**
	* 设备类型
	*/
	@Column(name = "DEVICE_TYPE")
	@JsonProperty("deviceType")
	private String deviceType;
	/**
	* 差异信息
	*/
	@Column(name = "DIFFERENCE_INFO")
	@JsonProperty("differenceInfo")
	private String differenceInfo;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 制令单上线LOG ID
	*/
	@Column(name = "MO_LOG_ID")
	@JsonProperty("moLogId")
	private String moLogId;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 转产制令单
	*/
	@Column(name = "MO_NUMBER_NEW")
	@JsonProperty("moNumberNew")
	private String moNumberNew;
	/**
	* SMT轨道
	*/
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	/**
	* 差异料处理
	*/
	@Column(name = "TREATMENT_TYPE")
	@JsonProperty("treatmentType")
	private String treatmentType;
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

	public String getChangeReason() {
		return this.changeReason;
	}

	public void setChangeReason(String changeReason) {
		this.changeReason = changeReason;
	}

	public String getDeviceId() {
		return this.deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getDeviceModel() {
		return this.deviceModel;
	}

	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}

	public String getDeviceName() {
		return this.deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getDeviceSn() {
		return this.deviceSn;
	}

	public void setDeviceSn(String deviceSn) {
		this.deviceSn = deviceSn;
	}

	public String getDeviceStatus() {
		return this.deviceStatus;
	}

	public void setDeviceStatus(String deviceStatus) {
		this.deviceStatus = deviceStatus;
	}

	public String getDeviceType() {
		return this.deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}

	public String getDifferenceInfo() {
		return this.differenceInfo;
	}

	public void setDifferenceInfo(String differenceInfo) {
		this.differenceInfo = differenceInfo;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMoLogId() {
		return this.moLogId;
	}

	public void setMoLogId(String moLogId) {
		this.moLogId = moLogId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getMoNumberNew() {
		return this.moNumberNew;
	}

	public void setMoNumberNew(String moNumberNew) {
		this.moNumberNew = moNumberNew;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getTreatmentType() {
		return this.treatmentType;
	}

	public void setTreatmentType(String treatmentType) {
		this.treatmentType = treatmentType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}