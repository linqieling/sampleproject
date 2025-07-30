package moredev.baseinfo.configurationcenter.production.workshop.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:
 * @version 1.0
 * @author hqj
 * @date 2022年10月26日 下午7:23:54
 */
public class WorkUserInfoVo {
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;

	@Column(name = "LOGIN_NAME")
	@JsonProperty("loginName")
	private String loginName;

	@Column(name = "USER_NAME")
	@JsonProperty("userName")
	private String userName;

	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;

	@Column(name = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getLoginName() {
		return loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getDeptId() {
		return deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getDeptName() {
		return deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

}