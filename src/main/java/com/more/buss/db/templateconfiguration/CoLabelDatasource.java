package com.more.buss.db.templateconfiguration;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：模板数据源信息表模型
 * @author twq
 * 2024-02-25
 */
@Table("T_CO_LABEL_DATASOURCE")
@DataVersion
public class CoLabelDatasource implements BaseDomain {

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
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 打印数据项 物料料号别名
	*/
	@Column(name = "CODE_ALIAS")
	@JsonProperty("codeAlias")
	private String codeAlias;
	/**
	* 打印数据项 数量别名
	*/
	@Column(name = "NUM_ALIAS")
	@JsonProperty("numAlias")
	private String numAlias;
	/**
	* 数据库语句
	*/
	@Column(name = "SQL_TEXT")
	@JsonProperty("sqlText")
	private String sqlText;
	/**
	* 模板ID
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* ZPL_CODE
	*/
	@Column(name = "ZPL_CODE")
	@JsonProperty("zplCode")
	private String zplCode;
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
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getCodeAlias() {
		return this.codeAlias;
	}

	public void setCodeAlias(String codeAlias) {
		this.codeAlias = codeAlias;
	}

	public String getNumAlias() {
		return this.numAlias;
	}

	public void setNumAlias(String numAlias) {
		this.numAlias = numAlias;
	}

	public String getSqlText() {
		return this.sqlText;
	}

	public void setSqlText(String sqlText) {
		this.sqlText = sqlText;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getZplCode() {
		return this.zplCode;
	}

	public void setZplCode(String zplCode) {
		this.zplCode = zplCode;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}