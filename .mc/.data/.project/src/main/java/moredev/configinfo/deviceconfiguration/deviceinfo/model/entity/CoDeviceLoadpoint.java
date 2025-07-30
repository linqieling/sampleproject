package moredev.configinfo.deviceconfiguration.deviceinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备料站信息表模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_CO_DEVICE_LOADPOINT")
@DataVersion
public class CoDeviceLoadpoint implements BaseDomain {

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
	* 料站
	*/
	@Column(name = "CDL_LOADPOINT")
	@JsonProperty("cdlLoadpoint")
	private String cdlLoadpoint;
	/**
	* TABLE
	*/
	@Column(name = "CDL_TABLE")
	@JsonProperty("cdlTable")
	private String cdlTable;
	/**
	* 设备SN
	*/
	@Column(name = "CD_DEVICE_SN")
	@JsonProperty("cdDeviceSn")
	private String cdDeviceSn;
	/**
	* 设备ID
	*/
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	* 站位
	*/
	@Column(name = "LOADPOINT")
	@JsonProperty("loadpoint")
	private BigDecimal loadpoint;
	/**
	* 说明
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* Table序号
	*/
	@Column(name = "TABLE_NO")
	@JsonProperty("tableNo")
	private BigDecimal tableNo;
	/**
	* 轨道
	*/
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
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

	public String getCdlLoadpoint() {
		return this.cdlLoadpoint;
	}

	public void setCdlLoadpoint(String cdlLoadpoint) {
		this.cdlLoadpoint = cdlLoadpoint;
	}

	public String getCdlTable() {
		return this.cdlTable;
	}

	public void setCdlTable(String cdlTable) {
		this.cdlTable = cdlTable;
	}

	public String getCdDeviceSn() {
		return this.cdDeviceSn;
	}

	public void setCdDeviceSn(String cdDeviceSn) {
		this.cdDeviceSn = cdDeviceSn;
	}

	public String getDeviceId() {
		return this.deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public BigDecimal getLoadpoint() {
		return this.loadpoint;
	}

	public void setLoadpoint(BigDecimal loadpoint) {
		this.loadpoint = loadpoint;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public BigDecimal getTableNo() {
		return this.tableNo;
	}

	public void setTableNo(BigDecimal tableNo) {
		this.tableNo = tableNo;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}