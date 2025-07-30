package moredev.configinfo.mobilefactory.appuser.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：用户APP配置表模型
 * @author yhp
 * 2024-02-25
 */
@Table("T_APP_USER")
@DataVersion
public class AppUser implements BaseDomain {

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
	* 功能细项ID
	*/
	@Column(name = "TAU_FUN_ID")
	@JsonProperty("tauFunId")
	private String tauFunId;
	/**
	* APP功能模块ID
	*/
	@Column(name = "TAU_MOUDLE_ID")
	@JsonProperty("tauMoudleId")
	private String tauMoudleId;
	/**
	* 顺序
	*/
	@Column(name = "TAU_SEQ")
	@JsonProperty("tauSeq")
	private BigDecimal tauSeq;
	/**
	* 用户ID
	*/
	@Column(name = "TAU_USER_ID")
	@JsonProperty("tauUserId")
	private String tauUserId;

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

	public String getTauFunId() {
		return this.tauFunId;
	}

	public void setTauFunId(String tauFunId) {
		this.tauFunId = tauFunId;
	}

	public String getTauMoudleId() {
		return this.tauMoudleId;
	}

	public void setTauMoudleId(String tauMoudleId) {
		this.tauMoudleId = tauMoudleId;
	}

	public BigDecimal getTauSeq() {
		return this.tauSeq;
	}

	public void setTauSeq(BigDecimal tauSeq) {
		this.tauSeq = tauSeq;
	}

	public String getTauUserId() {
		return this.tauUserId;
	}

	public void setTauUserId(String tauUserId) {
		this.tauUserId = tauUserId;
	}


}