package moredev.configinfo.qualityconfiguration.sampletype.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：检验项目类型视图模型
* @author lgh
* 2022-12-20
*/
@BussVirtualTable
public class ViewQmSampleType   {

	/**
	* 检验项目类型主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人ID
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人ID
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构ID
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* AQL值
	*/
	@BussVirtualColumn(alias = "AQL_VALUE")
	@JsonProperty("aqlValue")
	private String aqlValue;
	/**
	* 缺陷等级
	*/
	@BussVirtualColumn(alias = "ERROR_LEVEL")
	@JsonProperty("errorLevel")
	private String errorLevel;
	/**
	* 抽样方案ID
	*/
	@BussVirtualColumn(alias = "PLAN_ID")
	@JsonProperty("planId")
	private String planId;
	/**
	* 抽样标准
	*/
	@BussVirtualColumn(alias = "SAMPLE_SCHEME")
	@JsonProperty("sampleScheme")
	private String sampleScheme;
	/**
	* 检验类型
	*/
	@BussVirtualColumn(alias = "SAMPLE_TYPE")
	@JsonProperty("sampleType")
	private String sampleType;
	/**
	* 水平等级
	*/
	@BussVirtualColumn(alias = "TEST_GRADE")
	@JsonProperty("testGrade")
	private String testGrade;
	/**
	* 检验项目类型
	*/
	@BussVirtualColumn(alias = "TEST_ITEM_TYPE")
	@JsonProperty("testItemType")
	private String testItemType;
	/**
	* 检验水平
	*/
	@BussVirtualColumn(alias = "TEST_LEVEL")
	@JsonProperty("testLevel")
	private String testLevel;
	/**
	* 检验阶别
	*/
	@BussVirtualColumn(alias = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 轻微AQL
	*/
	@BussVirtualColumn(alias = "MIN_AQL")
	@JsonProperty("minAql")
	private String minAql;
	/**
	* 严重AQL
	*/
	@BussVirtualColumn(alias = "MAJ_AQL")
	@JsonProperty("majAql")
	private String majAql;
	/**
	* 致命AQL
	*/
	@BussVirtualColumn(alias = "CRI_AQL")
	@JsonProperty("criAql")
	private String criAql;
	/**
	* 全检
	*/
	@BussVirtualColumn(alias = "ALL_TEST")
	@JsonProperty("allTest")
	private String allTest;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 抽样方案名称
	*/
	@BussVirtualColumn(alias = "PLAN_NAME")
	@JsonProperty("planName")
	private String planName;
	/**
	* 创建人名称
	*/
	@BussVirtualColumn(alias = "CREATE_USER_NAME")
	@JsonProperty("createUserName")
	private String createUserName;
	/**
	* 修改人名称
	*/
	@BussVirtualColumn(alias = "EDIT_USER_NAME")
	@JsonProperty("editUserName")
	private String editUserName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getAqlValue() {
		return this.aqlValue;
	}

	public void setAqlValue(String aqlValue) {
		this.aqlValue = aqlValue;
	}

	public String getErrorLevel() {
		return this.errorLevel;
	}

	public void setErrorLevel(String errorLevel) {
		this.errorLevel = errorLevel;
	}

	public String getPlanId() {
		return this.planId;
	}

	public void setPlanId(String planId) {
		this.planId = planId;
	}

	public String getSampleScheme() {
		return this.sampleScheme;
	}

	public void setSampleScheme(String sampleScheme) {
		this.sampleScheme = sampleScheme;
	}

	public String getSampleType() {
		return this.sampleType;
	}

	public void setSampleType(String sampleType) {
		this.sampleType = sampleType;
	}

	public String getTestGrade() {
		return this.testGrade;
	}

	public void setTestGrade(String testGrade) {
		this.testGrade = testGrade;
	}

	public String getTestItemType() {
		return this.testItemType;
	}

	public void setTestItemType(String testItemType) {
		this.testItemType = testItemType;
	}

	public String getTestLevel() {
		return this.testLevel;
	}

	public void setTestLevel(String testLevel) {
		this.testLevel = testLevel;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getMinAql() {
		return this.minAql;
	}

	public void setMinAql(String minAql) {
		this.minAql = minAql;
	}

	public String getMajAql() {
		return this.majAql;
	}

	public void setMajAql(String majAql) {
		this.majAql = majAql;
	}

	public String getCriAql() {
		return this.criAql;
	}

	public void setCriAql(String criAql) {
		this.criAql = criAql;
	}

	public String getAllTest() {
		return this.allTest;
	}

	public void setAllTest(String allTest) {
		this.allTest = allTest;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getPlanName() {
		return this.planName;
	}

	public void setPlanName(String planName) {
		this.planName = planName;
	}

	public String getCreateUserName() {
		return this.createUserName;
	}

	public void setCreateUserName(String createUserName) {
		this.createUserName = createUserName;
	}

	public String getEditUserName() {
		return this.editUserName;
	}

	public void setEditUserName(String editUserName) {
		this.editUserName = editUserName;
	}


}