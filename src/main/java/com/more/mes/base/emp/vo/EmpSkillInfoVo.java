package com.more.mes.base.emp.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class EmpSkillInfoVo {
	/**
	* 创建时间
	*/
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
	* 员工ID
	*/
	private String empId;
	/**
	* 工序编码
	*/
	private String groupCode;
	/**
	* 工序ID
	*/
	private String groupId;
	/**
	* 工序名称
	*/
	private String groupName;
	/**
	* 备注
	*/
	private String memo;
	/**
	* 生产阶别
	*/
	private String productStep;
	/**
	* 掌握情况
	*/
	private String skillLevel;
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
	public String getEmpId() {
		return empId;
	}
	public void setEmpId(String empId) {
		this.empId = empId;
	}
	public String getGroupCode() {
		return groupCode;
	}
	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public String getGroupName() {
		return groupName;
	}
	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}
	public String getMemo() {
		return memo;
	}
	public void setMemo(String memo) {
		this.memo = memo;
	}
	public String getProductStep() {
		return productStep;
	}
	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}
	public String getSkillLevel() {
		return skillLevel;
	}
	public void setSkillLevel(String skillLevel) {
		this.skillLevel = skillLevel;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	/**
	 * 员工姓名
	 */
	private String name;
}
