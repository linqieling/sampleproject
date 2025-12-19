package moredev.productionctrl.packagemanage.productworkreport.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品报工批次信息表模型
 * @author suh
 * 2025-12-18
 */
@Table("T_WIP_TRACKING_LOT")
@DataVersion
public class WipTrackingLot implements BaseDomain {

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
	* 产品批次SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 生产工序ID
	*/
	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 良品数
	*/
	@Column(name = "OK_QTY")
	@JsonProperty("okQty")
	private BigDecimal okQty;
	/**
	* 不良数
	*/
	@Column(name = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* 报工时间
	*/
	@Column(name = "REPORT_TIME")
	@JsonProperty("reportTime")
	private Date reportTime;
	/**
	* 报工人员
	*/
	@Column(name = "REPORT_USER")
	@JsonProperty("reportUser")
	private String reportUser;
	/**
	* 工时(min)
	*/
	@Column(name = "WORK_TIMES")
	@JsonProperty("workTimes")
	private BigDecimal workTimes;
	/**
	* 不良代码
	*/
	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 不良名称
	*/
	@Column(name = "ERROR_NAME")
	@JsonProperty("errorName")
	private String errorName;
	/**
	* 生产工序名称
	*/
	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 制令单ID
	*/
	@Column(name = "MO_ID")
	@JsonProperty("moId")
	private String moId;
	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORK_STATION_ID")
	@JsonProperty("workStationId")
	private String workStationId;
	/**
	* 实际重量
	*/
	@Column(name = "ACTUAL_WEIGHT")
	@JsonProperty("actualWeight")
	private String actualWeight;
	/**
	* 工序拆分序号
	*/
	@Column(name = "SPLIT_NUM")
	@JsonProperty("splitNum")
	private String splitNum;
	/**
	* 备注
	*/
	@Column(name = "REMARK")
	@JsonProperty("remark")
	private String remark;
	/**
	* 关联批次
	*/
	@Column(name = "CONNECT_BATCH")
	@JsonProperty("connectBatch")
	private String connectBatch;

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

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public BigDecimal getOkQty() {
		return this.okQty;
	}

	public void setOkQty(BigDecimal okQty) {
		this.okQty = okQty;
	}

	public BigDecimal getNgQty() {
		return this.ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public Date getReportTime() {
		return this.reportTime;
	}

	public void setReportTime(Date reportTime) {
		this.reportTime = reportTime;
	}

	public String getReportUser() {
		return this.reportUser;
	}

	public void setReportUser(String reportUser) {
		this.reportUser = reportUser;
	}

	public BigDecimal getWorkTimes() {
		return this.workTimes;
	}

	public void setWorkTimes(BigDecimal workTimes) {
		this.workTimes = workTimes;
	}

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorName() {
		return this.errorName;
	}

	public void setErrorName(String errorName) {
		this.errorName = errorName;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getMoId() {
		return this.moId;
	}

	public void setMoId(String moId) {
		this.moId = moId;
	}

	public String getWorkStationId() {
		return this.workStationId;
	}

	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}

	public String getActualWeight() {
		return this.actualWeight;
	}

	public void setActualWeight(String actualWeight) {
		this.actualWeight = actualWeight;
	}

	public String getSplitNum() {
		return this.splitNum;
	}

	public void setSplitNum(String splitNum) {
		this.splitNum = splitNum;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getConnectBatch() {
		return this.connectBatch;
	}

	public void setConnectBatch(String connectBatch) {
		this.connectBatch = connectBatch;
	}


}