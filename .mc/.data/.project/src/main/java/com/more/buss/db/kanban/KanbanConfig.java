package com.more.buss.db.kanban;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：看板配置模型
 * @author lgh
 * 2024-05-17
 */
@Table("T_CO_KANBAN_CONFIG")
@DataVersion
public class KanbanConfig implements BaseDomain {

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
	* 看板编码
	*/
	@Column(name = "KANBAN_CODE", defaultValue = "1")
	@JsonProperty("kanbanCode")
	private String kanbanCode;
	/**
	* 看板名称
	*/
	@Column(name = "KANBAN_NAME", defaultValue = "1")
	@JsonProperty("kanbanName")
	private String kanbanName;
	/**
	* 区域类型
	*/
	@Column(name = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	* 区域编码
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 区域名称
	*/
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 数据组织机构
	*/
	@Column(name = "KB_DATA_AUTH")
	@JsonProperty("kbDataAuth")
	private String kbDataAuth;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 区域主键
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 看板类型
	*/
	@Column(name = "KANBAN_TYPE")
	@JsonProperty("kanbanType")
	private String kanbanType;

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

	public String getKanbanCode() {
		return this.kanbanCode;
	}

	public void setKanbanCode(String kanbanCode) {
		this.kanbanCode = kanbanCode;
	}

	public String getKanbanName() {
		return this.kanbanName;
	}

	public void setKanbanName(String kanbanName) {
		this.kanbanName = kanbanName;
	}

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getKbDataAuth() {
		return this.kbDataAuth;
	}

	public void setKbDataAuth(String kbDataAuth) {
		this.kbDataAuth = kbDataAuth;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getKanbanType() {
		return this.kanbanType;
	}

	public void setKanbanType(String kanbanType) {
		this.kanbanType = kanbanType;
	}


}