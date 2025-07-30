package moredev.configinfo.mobilefactory.approle.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：APP角色表模型
 * @author yhp
 * 2024-02-25
 */
@Table("T_APP_ROLE")
@DataVersion
public class AppRole implements BaseDomain {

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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 菜单ID
	*/
	@Column(name = "TAR_MENU_ID")
	@JsonProperty("tarMenuId")
	private String tarMenuId;
	/**
	* APP功能模块ID
	*/
	@Column(name = "TAR_MOUDLE_ID")
	@JsonProperty("tarMoudleId")
	private String tarMoudleId;
	/**
	* 角色ID
	*/
	@Column(name = "TAR_ROLE_ID")
	@JsonProperty("tarRoleId")
	private String tarRoleId;
	/**
	* 显示顺序
	*/
	@Column(name = "TAR_SEQ")
	@JsonProperty("tarSeq")
	private BigDecimal tarSeq;
	/**
	* 功能细项ID
	*/
	@Column(name = "TAS_FUN_ID")
	@JsonProperty("tasFunId")
	private String tasFunId;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getTarMenuId() {
		return this.tarMenuId;
	}

	public void setTarMenuId(String tarMenuId) {
		this.tarMenuId = tarMenuId;
	}

	public String getTarMoudleId() {
		return this.tarMoudleId;
	}

	public void setTarMoudleId(String tarMoudleId) {
		this.tarMoudleId = tarMoudleId;
	}

	public String getTarRoleId() {
		return this.tarRoleId;
	}

	public void setTarRoleId(String tarRoleId) {
		this.tarRoleId = tarRoleId;
	}

	public BigDecimal getTarSeq() {
		return this.tarSeq;
	}

	public void setTarSeq(BigDecimal tarSeq) {
		this.tarSeq = tarSeq;
	}

	public String getTasFunId() {
		return this.tasFunId;
	}

	public void setTasFunId(String tasFunId) {
		this.tasFunId = tasFunId;
	}


}