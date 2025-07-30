package com.more.mes.base.snconfigure.func.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

public class BarcodeConfigDto implements Serializable {
	private static final long serialVersionUID = 1L;
	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;
	/**
	 * 创建人
	 */
	private String createUser;
	/**
	 * 组织机构
	 */
	private String dataAuth;
	/**
	 * 部门
	 */
	private String deptId;
	/**
	 * 修改时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date editTime;
	/**
	 * 修改人
	 */
	private String editUser;
	/**
	 * 主键
	 */
	private String id;
	/**
	 * 配置编码
	 */
	private String configureCode;
	/**
	 * 配置名称
	 */
	private String configureName;
	/**
	 * 配置类型
	 */
	private String configureType;
	/**
	 * 默认标志
	 */
	private String isDefault;
	/**
	 * 备注
	 */
	private String memo;

	/****************** 扩展字段信息 ******************/

	/**
	 * 唯一性管控
	 */
	private String controlFlag;
	/**
	 * 配置明细信息列表
	 */
	private List<BarcodeConfigDetailDto> configDetailList;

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

	public String getConfigureCode() {
		return configureCode;
	}

	public void setConfigureCode(String configureCode) {
		this.configureCode = configureCode;
	}

	public String getConfigureName() {
		return configureName;
	}

	public void setConfigureName(String configureName) {
		this.configureName = configureName;
	}

	public String getConfigureType() {
		return configureType;
	}

	public void setConfigureType(String configureType) {
		this.configureType = configureType;
	}

	public String getIsDefault() {
		return isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getControlFlag() {
		return controlFlag;
	}

	public void setControlFlag(String controlFlag) {
		this.controlFlag = controlFlag;
	}

	public List<BarcodeConfigDetailDto> getConfigDetailList() {
		return configDetailList;
	}

	public void setConfigDetailList(List<BarcodeConfigDetailDto> configDetailList) {
		this.configDetailList = configDetailList;
	}

}
