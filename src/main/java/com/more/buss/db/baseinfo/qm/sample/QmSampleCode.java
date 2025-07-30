package com.more.buss.db.baseinfo.qm.sample;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_样本大小字码表模型
 * @author zy
 * 2024-02-25
 */
@Table("T_QM_SAMPLE_CODE")
@DataVersion
public class QmSampleCode implements BaseDomain {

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
	* 列顺序
	*/
	@Column(name = "COLUMN_SEQ")
	@JsonProperty("columnSeq")
	private BigDecimal columnSeq;
	/**
	* 结束数量
	*/
	@Column(name = "END_QTY")
	@JsonProperty("endQty")
	private BigDecimal endQty;
	/**
	* 样本大小字母
	*/
	@Column(name = "LETTER")
	@JsonProperty("letter")
	private String letter;
	/**
	* 行顺序
	*/
	@Column(name = "ROW_SEQ")
	@JsonProperty("rowSeq")
	private BigDecimal rowSeq;
	/**
	* 抽样标准(数据字典SAMPLE_SCHEME)
	*/
	@Column(name = "SAMPLE_SCHEME")
	@JsonProperty("sampleScheme")
	private String sampleScheme;
	/**
	* 开始数量
	*/
	@Column(name = "START_QTY")
	@JsonProperty("startQty")
	private BigDecimal startQty;
	/**
	* 水平等级(数据字典TEST_GRADE)
	*/
	@Column(name = "TEST_GRADE")
	@JsonProperty("testGrade")
	private String testGrade;
	/**
	* 检验水平(数据字典TEST_LEVEL)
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

	public BigDecimal getColumnSeq() {
		return this.columnSeq;
	}

	public void setColumnSeq(BigDecimal columnSeq) {
		this.columnSeq = columnSeq;
	}

	public BigDecimal getEndQty() {
		return this.endQty;
	}

	public void setEndQty(BigDecimal endQty) {
		this.endQty = endQty;
	}

	public String getLetter() {
		return this.letter;
	}

	public void setLetter(String letter) {
		this.letter = letter;
	}

	public BigDecimal getRowSeq() {
		return this.rowSeq;
	}

	public void setRowSeq(BigDecimal rowSeq) {
		this.rowSeq = rowSeq;
	}

	public String getSampleScheme() {
		return this.sampleScheme;
	}

	public void setSampleScheme(String sampleScheme) {
		this.sampleScheme = sampleScheme;
	}

	public BigDecimal getStartQty() {
		return this.startQty;
	}

	public void setStartQty(BigDecimal startQty) {
		this.startQty = startQty;
	}

	public String getTestGrade() {
		return this.testGrade;
	}

	public void setTestGrade(String testGrade) {
		this.testGrade = testGrade;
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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}