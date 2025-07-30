package moredev.devicemanagementsystem.configinfo.applyconfiguration.rentunit.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_租用单位模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_CO_DEVICE_HIREUNIT")
@DataVersion
public class CoDeviceHireunit implements BaseDomain {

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
	* 单位地址
	*/
	@Column(name = "NUIT_ADDRESS")
	@JsonProperty("nuitAddress")
	private String nuitAddress;
	/**
	* 联系人
	*/
	@Column(name = "NUIT_CONTACTOR")
	@JsonProperty("nuitContactor")
	private String nuitContactor;
	/**
	* 客户地址
	*/
	@Column(name = "CUS_ADDRESS")
	@JsonProperty("cusAddress")
	private String cusAddress;
	/**
	* 邮箱
	*/
	@Column(name = "NUIT_EMAIL")
	@JsonProperty("nuitEmail")
	private String nuitEmail;
	/**
	* 传真
	*/
	@Column(name = "NUIT_FAX")
	@JsonProperty("nuitFax")
	private String nuitFax;
	/**
	* 单位名称
	*/
	@Column(name = "NUIT_NAME")
	@JsonProperty("nuitName")
	private String nuitName;
	/**
	* 单位编码
	*/
	@Column(name = "NUIT_CODE")
	@JsonProperty("nuitCode")
	private String nuitCode;
	/**
	* 联系电话
	*/
	@Column(name = "NUIT_PHONE")
	@JsonProperty("nuitPhone")
	private String nuitPhone;
	/**
	* 备注
	*/
	@Column(name = "NUIT_REMARK")
	@JsonProperty("nuitRemark")
	private String nuitRemark;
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

	public String getNuitAddress() {
		return this.nuitAddress;
	}

	public void setNuitAddress(String nuitAddress) {
		this.nuitAddress = nuitAddress;
	}

	public String getNuitContactor() {
		return this.nuitContactor;
	}

	public void setNuitContactor(String nuitContactor) {
		this.nuitContactor = nuitContactor;
	}

	public String getCusAddress() {
		return this.cusAddress;
	}

	public void setCusAddress(String cusAddress) {
		this.cusAddress = cusAddress;
	}

	public String getNuitEmail() {
		return this.nuitEmail;
	}

	public void setNuitEmail(String nuitEmail) {
		this.nuitEmail = nuitEmail;
	}

	public String getNuitFax() {
		return this.nuitFax;
	}

	public void setNuitFax(String nuitFax) {
		this.nuitFax = nuitFax;
	}

	public String getNuitName() {
		return this.nuitName;
	}

	public void setNuitName(String nuitName) {
		this.nuitName = nuitName;
	}

	public String getNuitCode() {
		return this.nuitCode;
	}

	public void setNuitCode(String nuitCode) {
		this.nuitCode = nuitCode;
	}

	public String getNuitPhone() {
		return this.nuitPhone;
	}

	public void setNuitPhone(String nuitPhone) {
		this.nuitPhone = nuitPhone;
	}

	public String getNuitRemark() {
		return this.nuitRemark;
	}

	public void setNuitRemark(String nuitRemark) {
		this.nuitRemark = nuitRemark;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}