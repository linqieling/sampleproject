package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：老化信息表模型
 * @author lj
 * 2024-05-16
 */
@Table("T_WIP_AGING_INFO")
@DataVersion
public class WipAgingInfo implements BaseDomain {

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
	* 配置老化时长
	*/
	@Column(name = "AGING_INTERVAL")
	@JsonProperty("agingInterval")
	private BigDecimal agingInterval;
	/**
	* 开始时间
	*/
	@Column(name = "BEGIN_TIME")
	@JsonProperty("beginTime")
	private Date beginTime;
	/**
	* 开始操作员
	*/
	@Column(name = "BEGIN_USER")
	@JsonProperty("beginUser")
	private String beginUser;
	/**
	* 产品过站ID
	*/
	@Column(name = "BEGIN_WD_ID")
	@JsonProperty("beginWdId")
	private String beginWdId;
	/**
	* 开始工作中心
	*/
	@Column(name = "BEGIN_WORK_STATIONID")
	@JsonProperty("beginWorkStationid")
	private String beginWorkStationid;
	/**
	* 开始工作中心SN
	*/
	@Column(name = "BEGIN_WORK_STATIONSN")
	@JsonProperty("beginWorkStationsn")
	private String beginWorkStationsn;
	/**
	* 数据状态（-1 无效 0 正常）
	*/
	@Column(name = "DATA_STATUS")
	@JsonProperty("dataStatus")
	private String dataStatus;
	/**
	* 结束时间
	*/
	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;
	/**
	* 结束操作员
	*/
	@Column(name = "END_USER")
	@JsonProperty("endUser")
	private String endUser;
	/**
	* 老化结束过站ID
	*/
	@Column(name = "END_WD_ID")
	@JsonProperty("endWdId")
	private String endWdId;
	/**
	* 结束工作中心
	*/
	@Column(name = "END_WORK_STATIONID")
	@JsonProperty("endWorkStationid")
	private String endWorkStationid;
	/**
	* 结束工作中心SN
	*/
	@Column(name = "END_WORK_STATIONSN")
	@JsonProperty("endWorkStationsn")
	private String endWorkStationsn;
	/**
	* 制令单号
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
	* 实际老化时长
	*/
	@Column(name = "REAL_AGING_INTERVAL")
	@JsonProperty("realAgingInterval")
	private BigDecimal realAgingInterval;
	/**
	* 产品在制ID
	*/
	@Column(name = "WT_ID")
	@JsonProperty("wtId")
	private String wtId;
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

	public BigDecimal getAgingInterval() {
		return this.agingInterval;
	}

	public void setAgingInterval(BigDecimal agingInterval) {
		this.agingInterval = agingInterval;
	}

	public Date getBeginTime() {
		return this.beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
	}

	public String getBeginUser() {
		return this.beginUser;
	}

	public void setBeginUser(String beginUser) {
		this.beginUser = beginUser;
	}

	public String getBeginWdId() {
		return this.beginWdId;
	}

	public void setBeginWdId(String beginWdId) {
		this.beginWdId = beginWdId;
	}

	public String getBeginWorkStationid() {
		return this.beginWorkStationid;
	}

	public void setBeginWorkStationid(String beginWorkStationid) {
		this.beginWorkStationid = beginWorkStationid;
	}

	public String getBeginWorkStationsn() {
		return this.beginWorkStationsn;
	}

	public void setBeginWorkStationsn(String beginWorkStationsn) {
		this.beginWorkStationsn = beginWorkStationsn;
	}

	public String getDataStatus() {
		return this.dataStatus;
	}

	public void setDataStatus(String dataStatus) {
		this.dataStatus = dataStatus;
	}

	public Date getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getEndUser() {
		return this.endUser;
	}

	public void setEndUser(String endUser) {
		this.endUser = endUser;
	}

	public String getEndWdId() {
		return this.endWdId;
	}

	public void setEndWdId(String endWdId) {
		this.endWdId = endWdId;
	}

	public String getEndWorkStationid() {
		return this.endWorkStationid;
	}

	public void setEndWorkStationid(String endWorkStationid) {
		this.endWorkStationid = endWorkStationid;
	}

	public String getEndWorkStationsn() {
		return this.endWorkStationsn;
	}

	public void setEndWorkStationsn(String endWorkStationsn) {
		this.endWorkStationsn = endWorkStationsn;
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

	public BigDecimal getRealAgingInterval() {
		return this.realAgingInterval;
	}

	public void setRealAgingInterval(BigDecimal realAgingInterval) {
		this.realAgingInterval = realAgingInterval;
	}

	public String getWtId() {
		return this.wtId;
	}

	public void setWtId(String wtId) {
		this.wtId = wtId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}