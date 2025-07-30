package com.more.buss.db.common.workstation;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年9月26日 下午4:28:20
 */
@Table("T_WORKSTATION")
public class WorkStation implements BaseDomain {

	/**
	 * 创建时间
	 */
	@Column(name = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	 * 创建人
	 */
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	 * 组织机构
	 */
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	 * 部门
	 */
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	 * 修改时间
	 */
	@Column(name = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	 * 修改人
	 */
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	 * 主键
	 */
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;

	@Column(name = "TW_STATIONID")
	@JsonProperty("twStationId")
	private String twStationId;

	@Column(name = "TW_STATIONSN")
	@JsonProperty("twStationSn")
	private String twStationSn;

	@Column(name = "TW_STATIONNAME")
	@JsonProperty("twStationName")
	private String twStationName;

	@Column(name = "TW_LANGUAGE")
	@JsonProperty("twLanguage")
	private String twLanguage;

	public String getTwStationId() {
		return twStationId;
	}

	public void setTwStationId(String twStationId) {
		this.twStationId = twStationId;
	}

	public String getTwStationSn() {
		return twStationSn;
	}

	public void setTwStationSn(String twStationSn) {
		this.twStationSn = twStationSn;
	}

	public String getTwStationName() {
		return twStationName;
	}

	public void setTwStationName(String twStationName) {
		this.twStationName = twStationName;
	}

	public String getTwLanguage() {
		return twLanguage;
	}

	public void setTwLanguage(String twLanguage) {
		this.twLanguage = twLanguage;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptId() {
		return deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public Date getEditTime() {
		return editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getEditUser() {
		return editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

}

