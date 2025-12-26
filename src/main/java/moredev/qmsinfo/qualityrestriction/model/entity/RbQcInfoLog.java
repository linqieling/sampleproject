package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：红兔子检验履历模型
 * @author wy
 * 2024-07-10
 */
@Table("T_RB_QC_INFO_LOG")
@DataVersion
public class RbQcInfoLog implements BaseDomain {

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
	* 下限值
	*/
	@Column(name = "MIN_VALUE")
	@JsonProperty("minValue")
	private String minValue;
	/**
	* 上限值
	*/
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	/**
	* 标准值
	*/
	@Column(name = "STANDARD_VALUE")
	@JsonProperty("standardValue")
	private String standardValue;
	/**
	* 检验类型 数据字典:FIXTURE_QC_TYPE
	*/
	@Column(name = "QC_TYPE")
	@JsonProperty("qcType")
	private String qcType;
	/**
	* 单位 数据字典:TEST_UNIT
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
	@Column(name = "IOT_POINT")
	@JsonProperty("iotPoint")
	private String iotPoint;
	/**
	* 检验时间
	*/
	@Column(name = "TEST_TIME")
	@JsonProperty("testTime")
	private Date testTime;
	/**
	* 检验人
	*/
	@Column(name = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;
	/**
	* 检验值
	*/
	@Column(name = "TEST_VALUE")
	@JsonProperty("testValue")
	private String testValue;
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
	* 检验结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 检验单ID
	*/
	@Column(name = "INSPECTINFO_ID")
	@JsonProperty("inspectinfoId")
	private String inspectinfoId;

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

	public String getMinValue() {
		return this.minValue;
	}

	public void setMinValue(String minValue) {
		this.minValue = minValue;
	}

	public String getMaxValue() {
		return this.maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public String getStandardValue() {
		return this.standardValue;
	}

	public void setStandardValue(String standardValue) {
		this.standardValue = standardValue;
	}

	public String getQcType() {
		return this.qcType;
	}

	public void setQcType(String qcType) {
		this.qcType = qcType;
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

	public String getIotPoint() {
		return this.iotPoint;
	}

	public void setIotPoint(String iotPoint) {
		this.iotPoint = iotPoint;
	}

	public Date getTestTime() {
		return this.testTime;
	}

	public void setTestTime(Date testTime) {
		this.testTime = testTime;
	}

	public String getTestUser() {
		return this.testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public String getTestValue() {
		return this.testValue;
	}

	public void setTestValue(String testValue) {
		this.testValue = testValue;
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

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getInspectinfoId() {
		return this.inspectinfoId;
	}

	public void setInspectinfoId(String inspectinfoId) {
		this.inspectinfoId = inspectinfoId;
	}


}