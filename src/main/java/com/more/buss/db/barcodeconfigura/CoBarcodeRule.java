package com.more.buss.db.barcodeconfigura;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：条码规则模型
 * @author gyh
 * 2024-02-25
 */
@Table("T_CO_BARCODE_RULE")
@DataVersion
public class CoBarcodeRule implements BaseDomain {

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
	* 解析方法
	*/
	@Column(name = "ANALYSIS_METHOD")
	@JsonProperty("analysisMethod")
	private String analysisMethod;
	/**
	* 解析类型
	*/
	@Column(name = "ANALYTIC_TYPE", defaultValue = "1")
	@JsonProperty("analyticType")
	private String analyticType;
	/**
	* 条码长度
	*/
	@Column(name = "BARCODE_LENGTH")
	@JsonProperty("barcodeLength")
	private BigDecimal barcodeLength;
	/**
	* 条码类型
	*/
	@Column(name = "BARCODE_TYPE")
	@JsonProperty("barcodeType")
	private String barcodeType;
	/**
	* 检验字符
	*/
	@Column(name = "CHECK_CHAR")
	@JsonProperty("checkChar")
	private String checkChar;
	/**
	* 是否默认
	*/
	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 是否有效
	*/
	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;
	/**
	* 匹配字符
	*/
	@Column(name = "MATCH_CHAR")
	@JsonProperty("matchChar")
	private String matchChar;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 规则名称
	*/
	@Column(name = "RULE_NAME")
	@JsonProperty("ruleName")
	private String ruleName;
	/**
	* 分隔符
	*/
	@Column(name = "SEPARATOR")
	@JsonProperty("separator")
	private String separator;
	/**
	* 起始位置
	*/
	@Column(name = "START_POS")
	@JsonProperty("startPos")
	private BigDecimal startPos;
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

	public String getAnalysisMethod() {
		return this.analysisMethod;
	}

	public void setAnalysisMethod(String analysisMethod) {
		this.analysisMethod = analysisMethod;
	}

	public String getAnalyticType() {
		return this.analyticType;
	}

	public void setAnalyticType(String analyticType) {
		this.analyticType = analyticType;
	}

	public BigDecimal getBarcodeLength() {
		return this.barcodeLength;
	}

	public void setBarcodeLength(BigDecimal barcodeLength) {
		this.barcodeLength = barcodeLength;
	}

	public String getBarcodeType() {
		return this.barcodeType;
	}

	public void setBarcodeType(String barcodeType) {
		this.barcodeType = barcodeType;
	}

	public String getCheckChar() {
		return this.checkChar;
	}

	public void setCheckChar(String checkChar) {
		this.checkChar = checkChar;
	}

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

	public String getMatchChar() {
		return this.matchChar;
	}

	public void setMatchChar(String matchChar) {
		this.matchChar = matchChar;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getRuleName() {
		return this.ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public String getSeparator() {
		return this.separator;
	}

	public void setSeparator(String separator) {
		this.separator = separator;
	}

	public BigDecimal getStartPos() {
		return this.startPos;
	}

	public void setStartPos(BigDecimal startPos) {
		this.startPos = startPos;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}