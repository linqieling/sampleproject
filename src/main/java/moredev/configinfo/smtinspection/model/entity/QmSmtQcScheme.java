package moredev.configinfo.smtinspection.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：SMT巡检方案模型
 * @author csj
 * 2024-02-25
 */
@Table("T_QM_SMT_QC_SCHEME")
@DataVersion
public class QmSmtQcScheme implements BaseDomain {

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
	* 投产后时间
	*/
	@Column(name = "AFTER_TIME")
	@JsonProperty("afterTime")
	private BigDecimal afterTime;
	/**
	* 提前预警时间
	*/
	@Column(name = "BEFORE_TIME")
	@JsonProperty("beforeTime")
	private BigDecimal beforeTime;
	/**
	* 是否默认
	*/
	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 是否换班巡检
	*/
	@Column(name = "IS_TRANSFER")
	@JsonProperty("isTransfer")
	private String isTransfer;
	/**
	* 巡检模式
	*/
	@Column(name = "QC_MODE")
	@JsonProperty("qcMode")
	private String qcMode;
	/**
	* 巡检方式
	*/
	@Column(name = "QC_TYPE")
	@JsonProperty("qcType")
	private String qcType;
	/**
	* 单号规则
	*/
	@Column(name = "RULE_ID")
	@JsonProperty("ruleId")
	private String ruleId;
	/**
	* 方案名称
	*/
	@Column(name = "SCHEME_NAME")
	@JsonProperty("schemeName")
	private String schemeName;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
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

	public BigDecimal getAfterTime() {
		return this.afterTime;
	}

	public void setAfterTime(BigDecimal afterTime) {
		this.afterTime = afterTime;
	}

	public BigDecimal getBeforeTime() {
		return this.beforeTime;
	}

	public void setBeforeTime(BigDecimal beforeTime) {
		this.beforeTime = beforeTime;
	}

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getIsTransfer() {
		return this.isTransfer;
	}

	public void setIsTransfer(String isTransfer) {
		this.isTransfer = isTransfer;
	}

	public String getQcMode() {
		return this.qcMode;
	}

	public void setQcMode(String qcMode) {
		this.qcMode = qcMode;
	}

	public String getQcType() {
		return this.qcType;
	}

	public void setQcType(String qcType) {
		this.qcType = qcType;
	}

	public String getRuleId() {
		return this.ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public String getSchemeName() {
		return this.schemeName;
	}

	public void setSchemeName(String schemeName) {
		this.schemeName = schemeName;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}