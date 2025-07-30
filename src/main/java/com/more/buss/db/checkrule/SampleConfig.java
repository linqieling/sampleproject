package com.more.buss.db.checkrule;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：检验规则配置模型
 * @author luoqinghan
 * 2024-02-25
 */
@Table("T_QM_SAMPLE_CONFIG")
@DataVersion
public class SampleConfig implements BaseDomain {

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
	* 规则名称
	*/
	@Column(name = "CONFIG_NAME")
	@JsonProperty("configName")
	private String configName;
	/**
	* 批次划分方式 数据字典:DIVIDE_MODE
	*/
	@Column(name = "DIVIDE_MODE")
	@JsonProperty("divideMode")
	private String divideMode;
	/**
	* 划分值
	*/
	@Column(name = "DIVIDE_VALUE")
	@JsonProperty("divideValue")
	private BigDecimal divideValue;
	/**
	* 检验单号规则
	*/
	@Column(name = "DOC_RULE")
	@JsonProperty("docRule")
	private String docRule;
	/**
	* 初始等级 数据字典:TEST_LEVEL
	*/
	@Column(name = "INIT_LEVEL")
	@JsonProperty("initLevel")
	private String initLevel;
	/**
	* 自动审核 Y/N
	*/
	@Column(name = "IS_AUTO_AUDIT")
	@JsonProperty("isAutoAudit")
	private String isAutoAudit;
	/**
	* 默认标识 Y/N
	*/
	@Column(name = "IS_DETAULT")
	@JsonProperty("isDetault")
	private String isDetault;
	/**
	* 判定方式 数据字典:JUDGE_MODE
	*/
	@Column(name = "JUDGE_MODE")
	@JsonProperty("judgeMode")
	private String judgeMode;
	/**
	* MRB单号规则
	*/
	@Column(name = "MRB_DOC_RULE")
	@JsonProperty("mrbDocRule")
	private String mrbDocRule;
	/**
	* MRB评审单生成方式 数据字典:DOC_GEN_TYPE
	*/
	@Column(name = "MRB_GEN_TYPE")
	@JsonProperty("mrbGenType")
	private String mrbGenType;
	/**
	* NCR单号规则
	*/
	@Column(name = "NCR_DOC_RULE")
	@JsonProperty("ncrDocRule")
	private String ncrDocRule;
	/**
	* NCR报告生成方式 数据字典:DOC_GEN_TYPE
	*/
	@Column(name = "NCR_GEN_TYPE")
	@JsonProperty("ncrGenType")
	private String ncrGenType;
	/**
	* 正常-放宽
	*/
	@Column(name = "NORMAL_RELAX")
	@JsonProperty("normalRelax")
	private BigDecimal normalRelax;
	/**
	* 不良品处理方式 数据字典:PRICESS_MODE
	*/
	@Column(name = "PRICESS_MODE")
	@JsonProperty("pricessMode")
	private String pricessMode;
	/**
	* 放宽-正常
	*/
	@Column(name = "RELAX_NORMAL")
	@JsonProperty("relaxNormal")
	private BigDecimal relaxNormal;
	/**
	* 检验类型 数据字典:SAMPLE_TYPE
	*/
	@Column(name = "SAMPLE_TYPE")
	@JsonProperty("sampleType")
	private String sampleType;
	/**
	* 加严不合格批 正常-加严
	*/
	@Column(name = "STRICT_ERR_QTY")
	@JsonProperty("strictErrQty")
	private BigDecimal strictErrQty;
	/**
	* 加严计算批次 正常-加严
	*/
	@Column(name = "STRICT_LOT_QTY")
	@JsonProperty("strictLotQty")
	private BigDecimal strictLotQty;
	/**
	* 加严-正常
	*/
	@Column(name = "STRICT_NORMAL")
	@JsonProperty("strictNormal")
	private BigDecimal strictNormal;
	/**
	* 检验阶别 数据字典:TEST_STEP
	*/
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 等级转换Y/N
	*/
	@Column(name = "IS_LEVEL_CHANGE")
	@JsonProperty("isLevelChange")
	private String isLevelChange;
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

	public String getConfigName() {
		return this.configName;
	}

	public void setConfigName(String configName) {
		this.configName = configName;
	}

	public String getDivideMode() {
		return this.divideMode;
	}

	public void setDivideMode(String divideMode) {
		this.divideMode = divideMode;
	}

	public BigDecimal getDivideValue() {
		return this.divideValue;
	}

	public void setDivideValue(BigDecimal divideValue) {
		this.divideValue = divideValue;
	}

	public String getDocRule() {
		return this.docRule;
	}

	public void setDocRule(String docRule) {
		this.docRule = docRule;
	}

	public String getInitLevel() {
		return this.initLevel;
	}

	public void setInitLevel(String initLevel) {
		this.initLevel = initLevel;
	}

	public String getIsAutoAudit() {
		return this.isAutoAudit;
	}

	public void setIsAutoAudit(String isAutoAudit) {
		this.isAutoAudit = isAutoAudit;
	}

	public String getIsDetault() {
		return this.isDetault;
	}

	public void setIsDetault(String isDetault) {
		this.isDetault = isDetault;
	}

	public String getJudgeMode() {
		return this.judgeMode;
	}

	public void setJudgeMode(String judgeMode) {
		this.judgeMode = judgeMode;
	}

	public String getMrbDocRule() {
		return this.mrbDocRule;
	}

	public void setMrbDocRule(String mrbDocRule) {
		this.mrbDocRule = mrbDocRule;
	}

	public String getMrbGenType() {
		return this.mrbGenType;
	}

	public void setMrbGenType(String mrbGenType) {
		this.mrbGenType = mrbGenType;
	}

	public String getNcrDocRule() {
		return this.ncrDocRule;
	}

	public void setNcrDocRule(String ncrDocRule) {
		this.ncrDocRule = ncrDocRule;
	}

	public String getNcrGenType() {
		return this.ncrGenType;
	}

	public void setNcrGenType(String ncrGenType) {
		this.ncrGenType = ncrGenType;
	}

	public BigDecimal getNormalRelax() {
		return this.normalRelax;
	}

	public void setNormalRelax(BigDecimal normalRelax) {
		this.normalRelax = normalRelax;
	}

	public String getPricessMode() {
		return this.pricessMode;
	}

	public void setPricessMode(String pricessMode) {
		this.pricessMode = pricessMode;
	}

	public BigDecimal getRelaxNormal() {
		return this.relaxNormal;
	}

	public void setRelaxNormal(BigDecimal relaxNormal) {
		this.relaxNormal = relaxNormal;
	}

	public String getSampleType() {
		return this.sampleType;
	}

	public void setSampleType(String sampleType) {
		this.sampleType = sampleType;
	}

	public BigDecimal getStrictErrQty() {
		return this.strictErrQty;
	}

	public void setStrictErrQty(BigDecimal strictErrQty) {
		this.strictErrQty = strictErrQty;
	}

	public BigDecimal getStrictLotQty() {
		return this.strictLotQty;
	}

	public void setStrictLotQty(BigDecimal strictLotQty) {
		this.strictLotQty = strictLotQty;
	}

	public BigDecimal getStrictNormal() {
		return this.strictNormal;
	}

	public void setStrictNormal(BigDecimal strictNormal) {
		this.strictNormal = strictNormal;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getIsLevelChange() {
		return this.isLevelChange;
	}

	public void setIsLevelChange(String isLevelChange) {
		this.isLevelChange = isLevelChange;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}