package com.more.mes.base.common.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 
 * @ClassName: SyDeptVo
 * @Description: 部门(组织机构)视图模型
 * @author wangxiang
 * @date 2022-09-06 09:54:05
 */
public class SyDeptVo {
	
	@BussVirtualColumn	
	@JsonProperty("id")
	private String id;
	
	@BussVirtualColumn	
	@JsonProperty("name")
	private String name;
	
	@BussVirtualColumn	
	@JsonProperty("isAuth")
	private String isAuth;
	
	@BussVirtualColumn	
	@JsonProperty("createUser")
	private String createUser;
	
	@BussVirtualColumn	
	@JsonProperty("editUser")
	private String editUser;
	
	@BussVirtualColumn	
	@JsonProperty("deptId")
	private String deptId;
	
	@BussVirtualColumn	
	@JsonProperty("dataAuth")
	private String dataAuth;
	
	@BussVirtualColumn	
	@JsonProperty("createTime")
	private Date createTime;
	
	@BussVirtualColumn	
	@JsonProperty("editTime")
	private Date editTime;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getIsAuth() {
		return isAuth;
	}

	public void setIsAuth(String isAuth) {
		this.isAuth = isAuth;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getEditUser() {
		return editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getDeptId() {
		return deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getEditTime() {
		return editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}
	
	
}
