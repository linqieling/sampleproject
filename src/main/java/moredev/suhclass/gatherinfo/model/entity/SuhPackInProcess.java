package moredev.suhclass.gatherinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：临时包装生产在制表模型
 * @author suh
 * 2025-01-14
 */
@Table("T_SUH_PACK_IN_PROCESS")
@DataVersion
public class SuhPackInProcess implements BaseDomain {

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
	* 包装SN
	*/
	@Column(name = "PACK_SN")
	@JsonProperty("packSn")
	private String packSn;
	/**
	* 开始时间
	*/
	@Column(name = "START_TIME")
	@JsonProperty("startTime")
	private Date startTime;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_NUM")
	@JsonProperty("planNum")
	private BigDecimal planNum;
	/**
	* 包装数量
	*/
	@Column(name = "PACK_NUM")
	@JsonProperty("packNum")
	private BigDecimal packNum;
	/**
	* 产品编码
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 在制状态
	*/
	@Column(name = "IP_STATUS")
	@JsonProperty("ipStatus")
	private String ipStatus;
	/**
	* 结束时间
	*/
	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;
	/**
	* 工位
	*/
	@Column(name = "STATION")
	@JsonProperty("station")
	private String station;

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

	public String getPackSn() {
		return this.packSn;
	}

	public void setPackSn(String packSn) {
		this.packSn = packSn;
	}

	public Date getStartTime() {
		return this.startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public BigDecimal getPlanNum() {
		return this.planNum;
	}

	public void setPlanNum(BigDecimal planNum) {
		this.planNum = planNum;
	}

	public BigDecimal getPackNum() {
		return this.packNum;
	}

	public void setPackNum(BigDecimal packNum) {
		this.packNum = packNum;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getIpStatus() {
		return this.ipStatus;
	}

	public void setIpStatus(String ipStatus) {
		this.ipStatus = ipStatus;
	}

	public Date getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getStation() {
		return this.station;
	}

	public void setStation(String station) {
		this.station = station;
	}


}