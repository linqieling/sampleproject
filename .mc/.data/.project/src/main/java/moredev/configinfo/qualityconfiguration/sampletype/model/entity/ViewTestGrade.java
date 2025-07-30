package moredev.configinfo.qualityconfiguration.sampletype.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：水平等级选择虚拟表模型
* @author cgc-c
* 2023-09-07
*/
@BussVirtualTable
@DataVersion
public class ViewTestGrade   {

	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* SAMPLE_SCHEME
	*/
	@BussVirtualColumn(alias = "SAMPLE_SCHEME")
	@JsonProperty("sampleScheme")
	private String sampleScheme;
	/**
	* TEST_STEP
	*/
	@BussVirtualColumn(alias = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* TEST_LEVEL
	*/
	@BussVirtualColumn(alias = "TEST_LEVEL")
	@JsonProperty("testLevel")
	private String testLevel;
	/**
	* TEST_GRADE
	*/
	@BussVirtualColumn(alias = "TEST_GRADE")
	@JsonProperty("testGrade")
	private String testGrade;

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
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

	public String getSampleScheme() {
		return this.sampleScheme;
	}

	public void setSampleScheme(String sampleScheme) {
		this.sampleScheme = sampleScheme;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getTestLevel() {
		return this.testLevel;
	}

	public void setTestLevel(String testLevel) {
		this.testLevel = testLevel;
	}

	public String getTestGrade() {
		return this.testGrade;
	}

	public void setTestGrade(String testGrade) {
		this.testGrade = testGrade;
	}


}