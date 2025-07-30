package com.more.buss.db.defaultmodule;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_拣货策略表模型
 * @author lgh
 * 2024-02-25
 */
@Table("T_WMS_PICK_TACTICS")
@DataVersion
public class WmsPickTactics implements BaseDomain {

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
	* 策略描述
	*/
	@Column(name = "TACTICS_DESC")
	@JsonProperty("tacticsDesc")
	private String tacticsDesc;
	/**
	* 策略名称
	*/
	@Column(name = "TACTICS_NAME")
	@JsonProperty("tacticsName")
	private String tacticsName;
	/**
	* 策略代码
	*/
	@Column(name = "TACTICS_SN")
	@JsonProperty("tacticsSn")
	private String tacticsSn;
	/**
	* 策略值
	*/
	@Column(name = "TACTICS_VALUE")
	@JsonProperty("tacticsValue")
	private String tacticsValue;
	/**
	* 策略类型 1-查询语句，2-排序语句
	*/
	@Column(name = "TACTICS_USE")
	@JsonProperty("tacticsUse")
	private String tacticsUse;
	/**
	* 方案ID(废弃)
	*/
	@Column(name = "SCHEME_ID")
	@JsonProperty("schemeId")
	private String schemeId;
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

	public String getTacticsDesc() {
		return this.tacticsDesc;
	}

	public void setTacticsDesc(String tacticsDesc) {
		this.tacticsDesc = tacticsDesc;
	}

	public String getTacticsName() {
		return this.tacticsName;
	}

	public void setTacticsName(String tacticsName) {
		this.tacticsName = tacticsName;
	}

	public String getTacticsSn() {
		return this.tacticsSn;
	}

	public void setTacticsSn(String tacticsSn) {
		this.tacticsSn = tacticsSn;
	}

	public String getTacticsValue() {
		return this.tacticsValue;
	}

	public void setTacticsValue(String tacticsValue) {
		this.tacticsValue = tacticsValue;
	}

	public String getTacticsUse() {
		return this.tacticsUse;
	}

	public void setTacticsUse(String tacticsUse) {
		this.tacticsUse = tacticsUse;
	}

	public String getSchemeId() {
		return this.schemeId;
	}

	public void setSchemeId(String schemeId) {
		this.schemeId = schemeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}