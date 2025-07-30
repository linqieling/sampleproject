package moredev.baseinfo.instruct.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：指令表模型
* @author hqj
* 2022-10-18
*/
@BussVirtualTable
public class CommandList   {

	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* EDIT_TIME
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* EDIT_USER
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* TCL_CLASSIFY
	*/
	@BussVirtualColumn(alias = "TCL_CLASSIFY")
	@JsonProperty("tclClassify")
	private String tclClassify;
	/**
	* TCL_CODE
	*/
	@BussVirtualColumn(alias = "TCL_CODE")
	@JsonProperty("tclCode")
	private String tclCode;
	/**
	* TCL_DE_INPUT
	*/
	@BussVirtualColumn(alias = "TCL_DE_INPUT")
	@JsonProperty("tclDeInput")
	private String tclDeInput;
	/**
	* TCL_NAME
	*/
	@BussVirtualColumn(alias = "TCL_NAME")
	@JsonProperty("tclName")
	private String tclName;
	/**
	* TCL_REMARK
	*/
	@BussVirtualColumn(alias = "TCL_REMARK")
	@JsonProperty("tclRemark")
	private String tclRemark;
	/**
	* TCL_SYS_FLAG
	*/
	@BussVirtualColumn(alias = "TCL_SYS_FLAG")
	@JsonProperty("tclSysFlag")
	private String tclSysFlag;
	/**
	* TCL_TYPE
	*/
	@BussVirtualColumn(alias = "TCL_TYPE")
	@JsonProperty("tclType")
	private String tclType;

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getTclClassify() {
		return this.tclClassify;
	}

	public void setTclClassify(String tclClassify) {
		this.tclClassify = tclClassify;
	}

	public String getTclCode() {
		return this.tclCode;
	}

	public void setTclCode(String tclCode) {
		this.tclCode = tclCode;
	}

	public String getTclDeInput() {
		return this.tclDeInput;
	}

	public void setTclDeInput(String tclDeInput) {
		this.tclDeInput = tclDeInput;
	}

	public String getTclName() {
		return this.tclName;
	}

	public void setTclName(String tclName) {
		this.tclName = tclName;
	}

	public String getTclRemark() {
		return this.tclRemark;
	}

	public void setTclRemark(String tclRemark) {
		this.tclRemark = tclRemark;
	}

	public String getTclSysFlag() {
		return this.tclSysFlag;
	}

	public void setTclSysFlag(String tclSysFlag) {
		this.tclSysFlag = tclSysFlag;
	}

	public String getTclType() {
		return this.tclType;
	}

	public void setTclType(String tclType) {
		this.tclType = tclType;
	}


}