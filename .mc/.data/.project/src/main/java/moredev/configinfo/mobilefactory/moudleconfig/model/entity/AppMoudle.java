package moredev.configinfo.mobilefactory.moudleconfig.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：APP功能模块管理模型
 * @author yhp
 * 2024-02-25
 */
@Table("T_APP_MOUDLE")
@DataVersion
public class AppMoudle implements BaseDomain {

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
	* 导航菜单ID
	*/
	@Column(name = "TAM_MENU_ID")
	@JsonProperty("tamMenuId")
	private String tamMenuId;
	/**
	* 功能模块名称
	*/
	@Column(name = "TAM_MOUDLE_NAME")
	@JsonProperty("tamMoudleName")
	private String tamMoudleName;
	/**
	* 显示顺序
	*/
	@Column(name = "TAM_SEQ")
	@JsonProperty("tamSeq")
	private BigDecimal tamSeq;
	/**
	* 图标名称
	*/
	@Column(name = "TAM_PIC_NAME")
	@JsonProperty("tamPicName")
	private String tamPicName;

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

	public String getTamMenuId() {
		return this.tamMenuId;
	}

	public void setTamMenuId(String tamMenuId) {
		this.tamMenuId = tamMenuId;
	}

	public String getTamMoudleName() {
		return this.tamMoudleName;
	}

	public void setTamMoudleName(String tamMoudleName) {
		this.tamMoudleName = tamMoudleName;
	}

	public BigDecimal getTamSeq() {
		return this.tamSeq;
	}

	public void setTamSeq(BigDecimal tamSeq) {
		this.tamSeq = tamSeq;
	}

	public String getTamPicName() {
		return this.tamPicName;
	}

	public void setTamPicName(String tamPicName) {
		this.tamPicName = tamPicName;
	}


}