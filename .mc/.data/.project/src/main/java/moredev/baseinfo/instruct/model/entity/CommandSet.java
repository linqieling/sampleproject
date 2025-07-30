package moredev.baseinfo.instruct.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：指令集模型
* @author chs
* 2023-04-03
*/
@BussVirtualTable
@DataVersion
public class CommandSet   {

	/**
	* TCS_CODE
	*/
	@BussVirtualColumn(alias = "TCS_CODE")
	@JsonProperty("tcsCode")
	private String tcsCode;
	/**
	* TCS_NAME
	*/
	@BussVirtualColumn(alias = "TCS_NAME")
	@JsonProperty("tcsName")
	private String tcsName;
	/**
	* TCS_REMARK
	*/
	@BussVirtualColumn(alias = "TCS_REMARK")
	@JsonProperty("tcsRemark")
	private String tcsRemark;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* EDIT_USER
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* EDIT_TIME
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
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

	public String getTcsCode() {
		return this.tcsCode;
	}

	public void setTcsCode(String tcsCode) {
		this.tcsCode = tcsCode;
	}

	public String getTcsName() {
		return this.tcsName;
	}

	public void setTcsName(String tcsName) {
		this.tcsName = tcsName;
	}

	public String getTcsRemark() {
		return this.tcsRemark;
	}

	public void setTcsRemark(String tcsRemark) {
		this.tcsRemark = tcsRemark;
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


}