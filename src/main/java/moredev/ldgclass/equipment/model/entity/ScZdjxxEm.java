package moredev.ldgclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：自动机信息模型
 * @author lql
 * 2025-09-01
 */
@Table("T_SC_ZDJXX_EM")
@DataVersion
public class ScZdjxxEm implements BaseDomain {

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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 自动机设备编号
	*/
	@Column(name = "AUTOMATION_DEVICE_NUMBER")
	@JsonProperty("automationDeviceNumber")
	private String automationDeviceNumber;
	/**
	* 自动机设备名字
	*/
	@Column(name = "AUTOMATION_DEVICE_NAME")
	@JsonProperty("automationDeviceName")
	private String automationDeviceName;
	/**
	* 自动机工序编号
	*/
	@Column(name = "AUTOMATION_STATION_CODE")
	@JsonProperty("automationStationCode")
	private String automationStationCode;
	/**
	* 自动机工序名称
	*/
	@Column(name = "AUTOMATION_STATION_NAME")
	@JsonProperty("automationStationName")
	private String automationStationName;
	/**
	* 自动机IP
	*/
	@Column(name = "DEVICE_CODE")
	@JsonProperty("deviceCode")
	private String deviceCode;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getAutomationDeviceNumber() {
		return this.automationDeviceNumber;
	}

	public void setAutomationDeviceNumber(String automationDeviceNumber) {
		this.automationDeviceNumber = automationDeviceNumber;
	}

	public String getAutomationDeviceName() {
		return this.automationDeviceName;
	}

	public void setAutomationDeviceName(String automationDeviceName) {
		this.automationDeviceName = automationDeviceName;
	}

	public String getAutomationStationCode() {
		return this.automationStationCode;
	}

	public void setAutomationStationCode(String automationStationCode) {
		this.automationStationCode = automationStationCode;
	}

	public String getAutomationStationName() {
		return this.automationStationName;
	}

	public void setAutomationStationName(String automationStationName) {
		this.automationStationName = automationStationName;
	}

	public String getDeviceCode() {
		return this.deviceCode;
	}

	public void setDeviceCode(String deviceCode) {
		this.deviceCode = deviceCode;
	}


}