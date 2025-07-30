package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：系统部门虚拟表模型
* @author gyh
* 2023-11-03
*/
@BussVirtualTable
@DataVersion
public class ViewSyDept   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 单位名称
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* AREA
	*/
	@BussVirtualColumn(alias = "AREA")
	@JsonProperty("area")
	private String area;
	/**
	* UP_ID
	*/
	@BussVirtualColumn(alias = "UP_ID")
	@JsonProperty("upId")
	private String upId;
	/**
	* ROLE_ID
	*/
	@BussVirtualColumn(alias = "ROLE_ID")
	@JsonProperty("roleId")
	private String roleId;
	/**
	* JOB_ID
	*/
	@BussVirtualColumn(alias = "JOB_ID")
	@JsonProperty("jobId")
	private String jobId;
	/**
	* ERP_CODE
	*/
	@BussVirtualColumn(alias = "ERP_CODE")
	@JsonProperty("erpCode")
	private String erpCode;
	/**
	* 是否组织机构
	*/
	@BussVirtualColumn(alias = "IS_AUTH")
	@JsonProperty("isAuth")
	private String isAuth;
	/**
	* PARTITION_CODE
	*/
	@BussVirtualColumn(alias = "PARTITION_CODE")
	@JsonProperty("partitionCode")
	private String partitionCode;
	/**
	* DEP_SN
	*/
	@BussVirtualColumn(alias = "DEP_SN")
	@JsonProperty("depSn")
	private String depSn;
	/**
	* PATH
	*/
	@BussVirtualColumn(alias = "PATH")
	@JsonProperty("path")
	private String path;
	/**
	* DING_CORP_ID
	*/
	@BussVirtualColumn(alias = "DING_CORP_ID")
	@JsonProperty("dingCorpId")
	private String dingCorpId;
	/**
	* DING_CORP_SECRET
	*/
	@BussVirtualColumn(alias = "DING_CORP_SECRET")
	@JsonProperty("dingCorpSecret")
	private String dingCorpSecret;
	/**
	* DING_AGENT_ID
	*/
	@BussVirtualColumn(alias = "DING_AGENT_ID")
	@JsonProperty("dingAgentId")
	private String dingAgentId;
	/**
	* WX_CORP_ID
	*/
	@BussVirtualColumn(alias = "WX_CORP_ID")
	@JsonProperty("wxCorpId")
	private String wxCorpId;
	/**
	* WX_CORP_SECRET
	*/
	@BussVirtualColumn(alias = "WX_CORP_SECRET")
	@JsonProperty("wxCorpSecret")
	private String wxCorpSecret;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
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
	* CORP_WX_ID
	*/
	@BussVirtualColumn(alias = "CORP_WX_ID")
	@JsonProperty("corpWxId")
	private String corpWxId;
	/**
	* CORP_WX_SECRET
	*/
	@BussVirtualColumn(alias = "CORP_WX_SECRET")
	@JsonProperty("corpWxSecret")
	private String corpWxSecret;
	/**
	* CORP_WX_AGENT_ID
	*/
	@BussVirtualColumn(alias = "CORP_WX_AGENT_ID")
	@JsonProperty("corpWxAgentId")
	private String corpWxAgentId;
	/**
	* DEFAULT_DEPT
	*/
	@BussVirtualColumn(alias = "DEFAULT_DEPT")
	@JsonProperty("defaultDept")
	private String defaultDept;
	/**
	* DELETED
	*/
	@BussVirtualColumn(alias = "DELETED")
	@JsonProperty("deleted")
	private String deleted;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getArea() {
		return this.area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getUpId() {
		return this.upId;
	}

	public void setUpId(String upId) {
		this.upId = upId;
	}

	public String getRoleId() {
		return this.roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}

	public String getJobId() {
		return this.jobId;
	}

	public void setJobId(String jobId) {
		this.jobId = jobId;
	}

	public String getErpCode() {
		return this.erpCode;
	}

	public void setErpCode(String erpCode) {
		this.erpCode = erpCode;
	}

	public String getIsAuth() {
		return this.isAuth;
	}

	public void setIsAuth(String isAuth) {
		this.isAuth = isAuth;
	}

	public String getPartitionCode() {
		return this.partitionCode;
	}

	public void setPartitionCode(String partitionCode) {
		this.partitionCode = partitionCode;
	}

	public String getDepSn() {
		return this.depSn;
	}

	public void setDepSn(String depSn) {
		this.depSn = depSn;
	}

	public String getPath() {
		return this.path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getDingCorpId() {
		return this.dingCorpId;
	}

	public void setDingCorpId(String dingCorpId) {
		this.dingCorpId = dingCorpId;
	}

	public String getDingCorpSecret() {
		return this.dingCorpSecret;
	}

	public void setDingCorpSecret(String dingCorpSecret) {
		this.dingCorpSecret = dingCorpSecret;
	}

	public String getDingAgentId() {
		return this.dingAgentId;
	}

	public void setDingAgentId(String dingAgentId) {
		this.dingAgentId = dingAgentId;
	}

	public String getWxCorpId() {
		return this.wxCorpId;
	}

	public void setWxCorpId(String wxCorpId) {
		this.wxCorpId = wxCorpId;
	}

	public String getWxCorpSecret() {
		return this.wxCorpSecret;
	}

	public void setWxCorpSecret(String wxCorpSecret) {
		this.wxCorpSecret = wxCorpSecret;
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

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCorpWxId() {
		return this.corpWxId;
	}

	public void setCorpWxId(String corpWxId) {
		this.corpWxId = corpWxId;
	}

	public String getCorpWxSecret() {
		return this.corpWxSecret;
	}

	public void setCorpWxSecret(String corpWxSecret) {
		this.corpWxSecret = corpWxSecret;
	}

	public String getCorpWxAgentId() {
		return this.corpWxAgentId;
	}

	public void setCorpWxAgentId(String corpWxAgentId) {
		this.corpWxAgentId = corpWxAgentId;
	}

	public String getDefaultDept() {
		return this.defaultDept;
	}

	public void setDefaultDept(String defaultDept) {
		this.defaultDept = defaultDept;
	}

	public String getDeleted() {
		return this.deleted;
	}

	public void setDeleted(String deleted) {
		this.deleted = deleted;
	}


}