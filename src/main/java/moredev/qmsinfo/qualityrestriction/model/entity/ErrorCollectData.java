package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：防错数据采集模型
 * @author hqj
 * 2025-06-04
 */
@Table("T_ERROR_COLLECT_DATA")
@DataVersion
public class ErrorCollectData implements BaseDomain {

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
	* 项目名称
	*/
	@Column(name = "PROJECT_NAME")
	@JsonProperty("projectName")
	private String projectName;
	/**
	* 项目类型
	*/
	@Column(name = "PROJECT_TYPE")
	@JsonProperty("projectType")
	private String projectType;
	/**
	* 标准值
	*/
	@Column(name = "STANDARD_VALUE")
	@JsonProperty("standardValue")
	private String standardValue;
	/**
	* 上限值
	*/
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	/**
	* 下限值
	*/
	@Column(name = "MIN_VALUE")
	@JsonProperty("minValue")
	private String minValue;
	/**
	* 单位
	*/
	@Column(name = "UNIT")
	@JsonProperty("unit")
	private String unit;
	/**
	* 必须采集标志(Y/N)
	*/
	@Column(name = "COLLECT_MARK")
	@JsonProperty("collectMark")
	private String collectMark;
	/**
	* 关联设备类型
	*/
	@Column(name = "CONNECT_DEVICE_TYPE")
	@JsonProperty("connectDeviceType")
	private String connectDeviceType;
	/**
	* 采集方式
	*/
	@Column(name = "COLLECT_TYPE")
	@JsonProperty("collectType")
	private String collectType;
	/**
	* IOT配置点
	*/
	@Column(name = "LOT_POINT")
	@JsonProperty("lotPoint")
	private String lotPoint;
	/**
	* 防错样件ID
	*/
	@Column(name = "ERROR_PROOF_ID")
	@JsonProperty("errorProofId")
	private String errorProofId;
	/**
	* 标定值
	*/
	@Column(name = "CALIBRATION_VALUE")
	@JsonProperty("calibrationValue")
	private String calibrationValue;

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

	public String getProjectName() {
		return this.projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public String getProjectType() {
		return this.projectType;
	}

	public void setProjectType(String projectType) {
		this.projectType = projectType;
	}

	public String getStandardValue() {
		return this.standardValue;
	}

	public void setStandardValue(String standardValue) {
		this.standardValue = standardValue;
	}

	public String getMaxValue() {
		return this.maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public String getMinValue() {
		return this.minValue;
	}

	public void setMinValue(String minValue) {
		this.minValue = minValue;
	}

	public String getUnit() {
		return this.unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getCollectMark() {
		return this.collectMark;
	}

	public void setCollectMark(String collectMark) {
		this.collectMark = collectMark;
	}

	public String getConnectDeviceType() {
		return this.connectDeviceType;
	}

	public void setConnectDeviceType(String connectDeviceType) {
		this.connectDeviceType = connectDeviceType;
	}

	public String getCollectType() {
		return this.collectType;
	}

	public void setCollectType(String collectType) {
		this.collectType = collectType;
	}

	public String getLotPoint() {
		return this.lotPoint;
	}

	public void setLotPoint(String lotPoint) {
		this.lotPoint = lotPoint;
	}

	public String getErrorProofId() {
		return this.errorProofId;
	}

	public void setErrorProofId(String errorProofId) {
		this.errorProofId = errorProofId;
	}

	public String getCalibrationValue() {
		return this.calibrationValue;
	}

	public void setCalibrationValue(String calibrationValue) {
		this.calibrationValue = calibrationValue;
	}


}