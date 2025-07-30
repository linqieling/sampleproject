package com.more.mes.base.label.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：模板数据项虚拟表模型
* @author cjf
* 2023-06-29
*/
@BussVirtualTable
@DataVersion
public class ViewLabelDataItems   {

	/**
	* 主键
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
	* 创建人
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
	* 修改人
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
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 模板ID
	*/
	@BussVirtualColumn(alias = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 模板数据项
	*/
	@BussVirtualColumn(alias = "DATA_ITEMS_NAME")
	@JsonProperty("dataItemsName")
	private String dataItemsName;
	/**
	* 模板数据项别名
	*/
	@BussVirtualColumn(alias = "DATA_ITEMS_ALIAS")
	@JsonProperty("dataItemsAlias")
	private String dataItemsAlias;
	/**
	* 数据源字段
	*/
	@BussVirtualColumn(alias = "COLUMN_NAME")
	@JsonProperty("columnName")
	private String columnName;
	/**
	* 子级数据源
	*/
	@BussVirtualColumn(alias = "LIST_SOURCE_FLAG")
	@JsonProperty("listSourceFlag")
	private String listSourceFlag;
	/**
	* 数据源字段ID
	*/
	@BussVirtualColumn(alias = "CONF_ID")
	@JsonProperty("confId")
	private String confId;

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

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getDataItemsName() {
		return this.dataItemsName;
	}

	public void setDataItemsName(String dataItemsName) {
		this.dataItemsName = dataItemsName;
	}

	public String getDataItemsAlias() {
		return this.dataItemsAlias;
	}

	public void setDataItemsAlias(String dataItemsAlias) {
		this.dataItemsAlias = dataItemsAlias;
	}

	public String getColumnName() {
		return this.columnName;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public String getListSourceFlag() {
		return this.listSourceFlag;
	}

	public void setListSourceFlag(String listSourceFlag) {
		this.listSourceFlag = listSourceFlag;
	}

	public String getConfId() {
		return this.confId;
	}

	public void setConfId(String confId) {
		this.confId = confId;
	}


}