package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品报废履历表模型
 * @author csj
 * 2024-02-25
 */
@Table("T_WIP_SN_SCARP_RECORD")
@DataVersion
public class WipSnScarpRecord implements BaseDomain {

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
	* 制令单
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 报废状态
	*/
	@Column(name = "SCARP_FLAG")
	@JsonProperty("scarpFlag")
	private String scarpFlag;
	/**
	* 操作人员
	*/
	@Column(name = "SCARP_MAN")
	@JsonProperty("scarpMan")
	private String scarpMan;
	/**
	* 报废数量
	*/
	@Column(name = "SCARP_NUM")
	@JsonProperty("scarpNum")
	private BigDecimal scarpNum;
	/**
	* 报废原因
	*/
	@Column(name = "SCARP_REASON")
	@JsonProperty("scarpReason")
	private String scarpReason;
	/**
	* 报废时间
	*/
	@Column(name = "SCARP_TIME")
	@JsonProperty("scarpTime")
	private Date scarpTime;
	/**
	* 报废类型（0人为损坏，1物料不良，2工艺报废，3设备故障，4其他)
	*/
	@Column(name = "SCARP_TYPE")
	@JsonProperty("scarpType")
	private String scarpType;
	/**
	* 工作中心ID
	*/
	@Column(name = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 工作中心SN
	*/
	@Column(name = "WORKSTATION_SN")
	@JsonProperty("workstationSn")
	private String workstationSn;
	/**
	* 不良信息ID
	*/
	@Column(name = "WR_ID")
	@JsonProperty("wrId")
	private String wrId;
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

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getScarpFlag() {
		return this.scarpFlag;
	}

	public void setScarpFlag(String scarpFlag) {
		this.scarpFlag = scarpFlag;
	}

	public String getScarpMan() {
		return this.scarpMan;
	}

	public void setScarpMan(String scarpMan) {
		this.scarpMan = scarpMan;
	}

	public BigDecimal getScarpNum() {
		return this.scarpNum;
	}

	public void setScarpNum(BigDecimal scarpNum) {
		this.scarpNum = scarpNum;
	}

	public String getScarpReason() {
		return this.scarpReason;
	}

	public void setScarpReason(String scarpReason) {
		this.scarpReason = scarpReason;
	}

	public Date getScarpTime() {
		return this.scarpTime;
	}

	public void setScarpTime(Date scarpTime) {
		this.scarpTime = scarpTime;
	}

	public String getScarpType() {
		return this.scarpType;
	}

	public void setScarpType(String scarpType) {
		this.scarpType = scarpType;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getWorkstationSn() {
		return this.workstationSn;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public String getWrId() {
		return this.wrId;
	}

	public void setWrId(String wrId) {
		this.wrId = wrId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}