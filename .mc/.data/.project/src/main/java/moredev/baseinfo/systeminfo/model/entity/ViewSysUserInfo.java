package moredev.baseinfo.systeminfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：系统用户信息表模型
* @author wzy
* 2023-08-08
*/
@BussVirtualTable
@DataVersion
public class ViewSysUserInfo   {

	/**
	* 用户主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 部门主键
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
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
	* 人员编号
	*/
	@BussVirtualColumn(alias = "LOGIN_NAME")
	@JsonProperty("loginName")
	private String loginName;
	/**
	* 人员名称
	*/
	@BussVirtualColumn(alias = "USER_NAME")
	@JsonProperty("userName")
	private String userName;
	/**
	* 部门名称
	*/
	@BussVirtualColumn(alias = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;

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

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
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

	public String getLoginName() {
		return this.loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}

	public String getUserName() {
		return this.userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getDeptName() {
		return this.deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}


}