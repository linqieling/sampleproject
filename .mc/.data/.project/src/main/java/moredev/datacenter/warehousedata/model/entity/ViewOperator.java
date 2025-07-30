package moredev.datacenter.warehousedata.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：操作员虚拟表模型
* @author cgc
* 2023-04-10
*/
@BussVirtualTable
@DataVersion
public class ViewOperator   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* LOGIN_NAME
	*/
	@BussVirtualColumn(alias = "LOGIN_NAME")
	@JsonProperty("loginName")
	private String loginName;
	/**
	* NAME
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* 操作员
	*/
	@BussVirtualColumn(alias = "OPERATOR")
	@JsonProperty("operator")
	private String operator;
	/**
	* ENABLE
	*/
	@BussVirtualColumn(alias = "ENABLE")
	@JsonProperty("enable")
	private String enable;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* EDIT_USER
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* EDIT_TIME
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* ENABLE_NAME
	*/
	@BussVirtualColumn(alias = "ENABLE_NAME")
	@JsonProperty("enableName")
	private String enableName;
	/**
	* CREATE_USER_NAME
	*/
	@BussVirtualColumn(alias = "CREATE_USER_NAME")
	@JsonProperty("createUserName")
	private String createUserName;
	/**
	* EDIT_USER_NAME
	*/
	@BussVirtualColumn(alias = "EDIT_USER_NAME")
	@JsonProperty("editUserName")
	private String editUserName;
	/**
	* DEPT_NAME
	*/
	@BussVirtualColumn(alias = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getLoginName() {
		return this.loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getOperator() {
		return this.operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getEnable() {
		return this.enable;
	}

	public void setEnable(String enable) {
		this.enable = enable;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getEnableName() {
		return this.enableName;
	}

	public void setEnableName(String enableName) {
		this.enableName = enableName;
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

	public String getDeptName() {
		return this.deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}


}