package moredev.baseinfo.configurationcenter.production.workshop.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_线体负责人信息模型
 * @author trainadmin
 * 2024-02-25
 */
@Table("T_CO_AREA_CHARGE")
@DataVersion
public class CoAreaCharge implements BaseDomain {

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
	* 区域ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 设备负责人
	*/
	@Column(name = "DEVICE_EMP")
	@JsonProperty("deviceEmp")
	private String deviceEmp;
	/**
	* 主负责人
	*/
	@Column(name = "MAIN_EMP")
	@JsonProperty("mainEmp")
	private String mainEmp;
	/**
	* 品质负责人
	*/
	@Column(name = "QM_EMP")
	@JsonProperty("qmEmp")
	private String qmEmp;
	/**
	* 工艺负责人
	*/
	@Column(name = "TECH_EMP")
	@JsonProperty("techEmp")
	private String techEmp;
	/**
	* 班别
	*/
	@Column(name = "WORK_CLASS")
	@JsonProperty("workClass")
	private String workClass;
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

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getDeviceEmp() {
		return this.deviceEmp;
	}

	public void setDeviceEmp(String deviceEmp) {
		this.deviceEmp = deviceEmp;
	}

	public String getMainEmp() {
		return this.mainEmp;
	}

	public void setMainEmp(String mainEmp) {
		this.mainEmp = mainEmp;
	}

	public String getQmEmp() {
		return this.qmEmp;
	}

	public void setQmEmp(String qmEmp) {
		this.qmEmp = qmEmp;
	}

	public String getTechEmp() {
		return this.techEmp;
	}

	public void setTechEmp(String techEmp) {
		this.techEmp = techEmp;
	}

	public String getWorkClass() {
		return this.workClass;
	}

	public void setWorkClass(String workClass) {
		this.workClass = workClass;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}