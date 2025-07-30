package com.more.buss.db.barcodeconfigura;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：条码生成变量模型
 * @author lqp
 * 2024-02-25
 */
@Table("T_CO_BARCODE_VARIABLES")
@DataVersion
public class BarcodeVariables implements BaseDomain {

	/**
	* 进制
	*/
	@Column(name = "DECIMAL_DIGITS")
	@JsonProperty("decimalDigits")
	private BigDecimal decimalDigits;
	/**
	* 位数
	*/
	@Column(name = "DISPLAY_VAL_FIGURE")
	@JsonProperty("displayValFigure")
	private BigDecimal displayValFigure;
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
	* 变量名称
	*/
	@Column(name = "VARIABLE_NAME")
	@JsonProperty("variableName")
	private String variableName;
	/**
	* 变量类型
	*/
	@Column(name = "BARCODE_TYPE")
	@JsonProperty("barcodeType")
	private String barcodeType;
	/**
	* 共享标识
	*/
	@Column(name = "SHARE_SIGN")
	@JsonProperty("shareSign")
	private String shareSign;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	public BigDecimal getDecimalDigits() {
		return this.decimalDigits;
	}

	public void setDecimalDigits(BigDecimal decimalDigits) {
		this.decimalDigits = decimalDigits;
	}

	public BigDecimal getDisplayValFigure() {
		return this.displayValFigure;
	}

	public void setDisplayValFigure(BigDecimal displayValFigure) {
		this.displayValFigure = displayValFigure;
	}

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

	public String getVariableName() {
		return this.variableName;
	}

	public void setVariableName(String variableName) {
		this.variableName = variableName;
	}

	public String getBarcodeType() {
		return this.barcodeType;
	}

	public void setBarcodeType(String barcodeType) {
		this.barcodeType = barcodeType;
	}

	public String getShareSign() {
		return this.shareSign;
	}

	public void setShareSign(String shareSign) {
		this.shareSign = shareSign;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}