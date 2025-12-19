package com.more.buss.db.baseinfo.qm.sample;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_检验项目类型模型
 * @author chi.zhang
 * 2025-12-18
 */
@Table("T_QM_SAMPLE_TYPE")
@DataVersion
public class QmSampleType implements BaseDomain {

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
	* AQL值
	*/
	@Column(name = "AQL_VALUE")
	@JsonProperty("aqlValue")
	private String aqlValue;
	/**
	* 缺陷等级(数据字典:ERROR_LEVEL)
	*/
	@Column(name = "ERROR_LEVEL")
	@JsonProperty("errorLevel")
	private String errorLevel;
	/**
	* 抽样方案ID
	*/
	@Column(name = "PLAN_ID")
	@JsonProperty("planId")
	private String planId;
	/**
	* 抽样标准(数据字典:SAMPLE_SCHEME)
	*/
	@Column(name = "SAMPLE_SCHEME")
	@JsonProperty("sampleScheme")
	private String sampleScheme;
	/**
	* 检验类型(数据字典:SAMPLE_TYPE)
	*/
	@Column(name = "SAMPLE_TYPE")
	@JsonProperty("sampleType")
	private String sampleType;
	/**
	* 水平等级(数据字典:TEST_GRADE)
	*/
	@Column(name = "TEST_GRADE")
	@JsonProperty("testGrade")
	private String testGrade;
	/**
	* 检验项目类型(数据字典:TEST_ITEM_TYPE)
	*/
	@Column(name = "TEST_ITEM_TYPE")
	@JsonProperty("testItemType")
	private String testItemType;
	/**
	* 检验水平(数据字典:TEST_LEVEL)
	*/
	@Column(name = "TEST_LEVEL")
	@JsonProperty("testLevel")
	private String testLevel;
	/**
	* 检验阶别(数据字典TEST_STEP)
	*/
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 轻微AQL
	*/
	@Column(name = "MIN_AQL")
	@JsonProperty("minAql")
	private String minAql;
	/**
	* 严重AQL
	*/
	@Column(name = "MAJ_AQL")
	@JsonProperty("majAql")
	private String majAql;
	/**
	* 致命AQL
	*/
	@Column(name = "CRI_AQL")
	@JsonProperty("criAql")
	private String criAql;
	/**
	* 全检(Y/N)
	*/
	@Column(name = "ALL_TEST")
	@JsonProperty("allTest")
	private String allTest;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 事业部类型:1线束,2连接器
	*/
	@Column(name = "BUSINESS_TYPE", defaultValue = "1")
	@JsonProperty("businessType")
	private String businessType;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getBusinessType() {
		return this.businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}


}