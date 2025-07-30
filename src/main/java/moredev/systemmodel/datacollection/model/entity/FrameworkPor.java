package moredev.systemmodel.datacollection.model.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;

@Table("T_FRAMEWORK_POR")
public class FrameworkPor implements Serializable {

	/**
	 * MAC地址
	 */
	@Column(name = "TFP_MAC")
	@JsonProperty("tfpMac")
	private String tfpMac;

	/**
	 * IP地址
	 */
	@Column(name = "TFP_IP")
	@JsonProperty("tfpIp")
	private String tfpIp;

	/**
	 * CPU个数
	 */
	@Column(name = "TFP_CPU")
	@JsonProperty("tfpCpu")
	private BigDecimal tfpCpu;

	/**
	 * 内存(MB)
	 */
	@Column(name = "TFP_MEMORY")
	@JsonProperty("tfpMemory")
	private BigDecimal tfpMemory;

	/**
	 * .NET版本
	 */
	@Column(name = "TFP_NET_VER")
	@JsonProperty("tfpNetVer")
	private String tfpNetVer;

	/**
	 * 支持最大线程数
	 */
	@Column(name = "TFP_MAX")
	@JsonProperty("tfpMax")
	private String tfpMax;

	/**
	 * 支持最小线程数
	 */
	@Column(name = "TFP_MIN")
	@JsonProperty("tfpMin")
	private BigDecimal tfpMin;

	/**
	 * 当前分配最大线程数
	 */
	@Column(name = "TFP_CURR_MAX")
	@JsonProperty("tfpCurrMax")
	private BigDecimal tfpCurrMax;

	/**
	 * 当前分配最小线程数
	 */
	@Column(name = "TFP_CURR_MIN")
	@JsonProperty("tfpCurrMin")
	private BigDecimal tfpCurrMin;

	/**
	 * 创建人
	 */
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;

	/**
	 * 创建时间
	 */
	@Column(name = "CREATE_TIME")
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
	@Column(name = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;

	/**
	 * 部门
	 */
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;

	/**
	 * 组织机构
	 */
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	public FrameworkPor() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getTfpMac() {
		return tfpMac;
	}

	public void setTfpMac(String tfpMac) {
		this.tfpMac = tfpMac;
	}

	public String getTfpIp() {
		return tfpIp;
	}

	public void setTfpIp(String tfpIp) {
		this.tfpIp = tfpIp;
	}

	public BigDecimal getTfpCpu() {
		return tfpCpu;
	}

	public void setTfpCpu(BigDecimal tfpCpu) {
		this.tfpCpu = tfpCpu;
	}

	public BigDecimal getTfpMemory() {
		return tfpMemory;
	}

	public void setTfpMemory(BigDecimal tfpMemory) {
		this.tfpMemory = tfpMemory;
	}

	public String getTfpNetVer() {
		return tfpNetVer;
	}

	public void setTfpNetVer(String tfpNetVer) {
		this.tfpNetVer = tfpNetVer;
	}

	public String getTfpMax() {
		return tfpMax;
	}

	public void setTfpMax(String tfpMax) {
		this.tfpMax = tfpMax;
	}

	public BigDecimal getTfpMin() {
		return tfpMin;
	}

	public void setTfpMin(BigDecimal tfpMin) {
		this.tfpMin = tfpMin;
	}

	public BigDecimal getTfpCurrMax() {
		return tfpCurrMax;
	}

	public void setTfpCurrMax(BigDecimal tfpCurrMax) {
		this.tfpCurrMax = tfpCurrMax;
	}

	public BigDecimal getTfpCurrMin() {
		return tfpCurrMin;
	}

	public void setTfpCurrMin(BigDecimal tfpCurrMin) {
		this.tfpCurrMin = tfpCurrMin;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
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

}
