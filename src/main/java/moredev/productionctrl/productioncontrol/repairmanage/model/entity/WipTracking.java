package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品在制表模型
 * @author diguang.li
 * 2025-08-29
 */
@Table("T_WIP_TRACKING")
@DataVersion
public class WipTracking implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 品质状态  0正常  1不良  2维修  3报废
	*/
	@Column(name = "ERROR_FLAG")
	@JsonProperty("errorFlag")
	private String errorFlag;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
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
	* 转换SN
	*/
	@Column(name = "TRANSFER_SN")
	@JsonProperty("transferSn")
	private String transferSn;
	/**
	* 是否移除
	*/
	@Column(name = "IS_REMOVE")
	@JsonProperty("isRemove")
	private String isRemove;
	/**
	* 下个工序顺序
	*/
	@Column(name = "NEXT_GROUP_SEQ")
	@JsonProperty("nextGroupSeq")
	private BigDecimal nextGroupSeq;
	/**
	* 阴阳面是否允许再次投入（Y、N）
	*/
	@Column(name = "IS_SEC_INPUT")
	@JsonProperty("isSecInput")
	private String isSecInput;
	/**
	* 下个工序
	*/
	@Column(name = "NEXT_GROUP_CODE")
	@JsonProperty("nextGroupCode")
	private String nextGroupCode;
	/**
	* 工作中心SN
	*/
	@Column(name = "WORK_STATIONSN")
	@JsonProperty("workStationsn")
	private String workStationsn;
	/**
	* 流程结束（Y、N）
	*/
	@Column(name = "ROUTE_END")
	@JsonProperty("routeEnd")
	private String routeEnd;
	/**
	* 流程工序ID（T_CO_TECHNICS_ROUTE_GROUP）
	*/
	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 单面结束（Y、N）
	*/
	@Column(name = "SC_END")
	@JsonProperty("scEnd")
	private String scEnd;
	/**
	* 工艺ID
	*/
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* 印刷时间
	*/
	@Column(name = "PRINTER_TIME")
	@JsonProperty("printerTime")
	private Date printerTime;
	/**
	* 回流焊开始时间
	*/
	@Column(name = "REFLOW_START")
	@JsonProperty("reflowStart")
	private Date reflowStart;
	/**
	* 是否冻结（Y、N）
	*/
	@Column(name = "IS_FREEZE", defaultValue = "N")
	@JsonProperty("isFreeze")
	private String isFreeze;
	/**
	* 产品数量
	*/
	@Column(name = "PRO_QTY")
	@JsonProperty("proQty")
	private BigDecimal proQty;
	/**
	* 产品料号
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 客户编码
	*/
	@Column(name = "CUST_CODE")
	@JsonProperty("custCode")
	private String custCode;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 产品批次
	*/
	@Column(name = "PRO_LOT")
	@JsonProperty("proLot")
	private String proLot;
	/**
	* SN类型  数据字典  SN_TYPE
	*/
	@Column(name = "SN_TYPE")
	@JsonProperty("snType")
	private String snType;
	/**
	* 工作中心
	*/
	@Column(name = "WORK_STATIONID")
	@JsonProperty("workStationid")
	private String workStationid;
	/**
	* 当前工序
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 当前工序顺序
	*/
	@Column(name = "GROUP_SEQ")
	@JsonProperty("groupSeq")
	private BigDecimal groupSeq;
	/**
	* 当前工序测试次数
	*/
	@Column(name = "TEST_COUNT")
	@JsonProperty("testCount")
	private BigDecimal testCount;
	/**
	* 组别ID
	*/
	@Column(name = "SN_RELID")
	@JsonProperty("snRelid")
	private String snRelid;
	/**
	* 关联数量
	*/
	@Column(name = "LINK_QTY")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* 过站时间
	*/
	@Column(name = "IN_TIME")
	@JsonProperty("inTime")
	private Date inTime;
	/**
	* 操作员
	*/
	@Column(name = "OPERATOR")
	@JsonProperty("operator")
	private String operator;
	/**
	* 是否报废（Y、N）
	*/
	@Column(name = "IS_SCRAP")
	@JsonProperty("isScrap")
	private String isScrap;
	/**
	* 是否返工（Y、N）
	*/
	@Column(name = "IS_REWORK")
	@JsonProperty("isRework")
	private String isRework;
	/**
	* 不良数量
	*/
	@Column(name = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* 报废数量
	*/
	@Column(name = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;
	/**
	* 维修状态
	*/
	@Column(name = "REPAIR_STATUS", defaultValue = "-1")
	@JsonProperty("repairStatus")
	private String repairStatus;
	/**
	* 物料id
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* AGV容器ID
	*/
	@Column(name = "AGV_CONTAINER_ID")
	@JsonProperty("agvContainerId")
	private String agvContainerId;
	/**
	* 维修开始时间
	*/
	@Column(name = "REPAIR_START_TIME")
	@JsonProperty("repairStartTime")
	private Date repairStartTime;
	/**
	* 维修结束时间
	*/
	@Column(name = "REPAIR_END_TIME")
	@JsonProperty("repairEndTime")
	private Date repairEndTime;
	/**
	* 维修时长（min）
	*/
	@Column(name = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private BigDecimal repairTime;
	/**
	* 是否超时
	*/
	@Column(name = "IS_TIME_OUT")
	@JsonProperty("isTimeOut")
	private String isTimeOut;
	/**
	* 维修人
	*/
	@Column(name = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;
	/**
	* 维修次数
	*/
	@Column(name = "REPAIR_QTY")
	@JsonProperty("repairQty")
	private BigDecimal repairQty;
	/**
	* 不良备注
	*/
	@Column(name = "NG_REMARK")
	@JsonProperty("ngRemark")
	private String ngRemark;
	/**
	* 模具ID
	*/
	@Column(name = "MOLD_ID")
	@JsonProperty("moldId")
	private String moldId;
	/**
	* 设备编码
	*/
	@Column(name = "DEVICE_CODE")
	@JsonProperty("deviceCode")
	private String deviceCode;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	public String getErrorFlag() {
		return this.errorFlag;
	}

	public void setErrorFlag(String errorFlag) {
		this.errorFlag = errorFlag;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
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

	public String getTransferSn() {
		return this.transferSn;
	}

	public void setTransferSn(String transferSn) {
		this.transferSn = transferSn;
	}

	public String getIsRemove() {
		return this.isRemove;
	}

	public void setIsRemove(String isRemove) {
		this.isRemove = isRemove;
	}

	public BigDecimal getNextGroupSeq() {
		return this.nextGroupSeq;
	}

	public void setNextGroupSeq(BigDecimal nextGroupSeq) {
		this.nextGroupSeq = nextGroupSeq;
	}

	public String getIsSecInput() {
		return this.isSecInput;
	}

	public void setIsSecInput(String isSecInput) {
		this.isSecInput = isSecInput;
	}

	public String getNextGroupCode() {
		return this.nextGroupCode;
	}

	public void setNextGroupCode(String nextGroupCode) {
		this.nextGroupCode = nextGroupCode;
	}

	public String getWorkStationsn() {
		return this.workStationsn;
	}

	public void setWorkStationsn(String workStationsn) {
		this.workStationsn = workStationsn;
	}

	public String getRouteEnd() {
		return this.routeEnd;
	}

	public void setRouteEnd(String routeEnd) {
		this.routeEnd = routeEnd;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getScEnd() {
		return this.scEnd;
	}

	public void setScEnd(String scEnd) {
		this.scEnd = scEnd;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public Date getPrinterTime() {
		return this.printerTime;
	}

	public void setPrinterTime(Date printerTime) {
		this.printerTime = printerTime;
	}

	public Date getReflowStart() {
		return this.reflowStart;
	}

	public void setReflowStart(Date reflowStart) {
		this.reflowStart = reflowStart;
	}

	public String getIsFreeze() {
		return this.isFreeze;
	}

	public void setIsFreeze(String isFreeze) {
		this.isFreeze = isFreeze;
	}

	public BigDecimal getProQty() {
		return this.proQty;
	}

	public void setProQty(BigDecimal proQty) {
		this.proQty = proQty;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getCustCode() {
		return this.custCode;
	}

	public void setCustCode(String custCode) {
		this.custCode = custCode;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getProLot() {
		return this.proLot;
	}

	public void setProLot(String proLot) {
		this.proLot = proLot;
	}

	public String getSnType() {
		return this.snType;
	}

	public void setSnType(String snType) {
		this.snType = snType;
	}

	public String getWorkStationid() {
		return this.workStationid;
	}

	public void setWorkStationid(String workStationid) {
		this.workStationid = workStationid;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public BigDecimal getGroupSeq() {
		return this.groupSeq;
	}

	public void setGroupSeq(BigDecimal groupSeq) {
		this.groupSeq = groupSeq;
	}

	public BigDecimal getTestCount() {
		return this.testCount;
	}

	public void setTestCount(BigDecimal testCount) {
		this.testCount = testCount;
	}

	public String getSnRelid() {
		return this.snRelid;
	}

	public void setSnRelid(String snRelid) {
		this.snRelid = snRelid;
	}

	public BigDecimal getLinkQty() {
		return this.linkQty;
	}

	public void setLinkQty(BigDecimal linkQty) {
		this.linkQty = linkQty;
	}

	public Date getInTime() {
		return this.inTime;
	}

	public void setInTime(Date inTime) {
		this.inTime = inTime;
	}

	public String getOperator() {
		return this.operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getIsScrap() {
		return this.isScrap;
	}

	public void setIsScrap(String isScrap) {
		this.isScrap = isScrap;
	}

	public String getIsRework() {
		return this.isRework;
	}

	public void setIsRework(String isRework) {
		this.isRework = isRework;
	}

	public BigDecimal getNgQty() {
		return this.ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public BigDecimal getScrapQty() {
		return this.scrapQty;
	}

	public void setScrapQty(BigDecimal scrapQty) {
		this.scrapQty = scrapQty;
	}

	public String getRepairStatus() {
		return this.repairStatus;
	}

	public void setRepairStatus(String repairStatus) {
		this.repairStatus = repairStatus;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getAgvContainerId() {
		return this.agvContainerId;
	}

	public void setAgvContainerId(String agvContainerId) {
		this.agvContainerId = agvContainerId;
	}

	public Date getRepairStartTime() {
		return this.repairStartTime;
	}

	public void setRepairStartTime(Date repairStartTime) {
		this.repairStartTime = repairStartTime;
	}

	public Date getRepairEndTime() {
		return this.repairEndTime;
	}

	public void setRepairEndTime(Date repairEndTime) {
		this.repairEndTime = repairEndTime;
	}

	public BigDecimal getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(BigDecimal repairTime) {
		this.repairTime = repairTime;
	}

	public String getIsTimeOut() {
		return this.isTimeOut;
	}

	public void setIsTimeOut(String isTimeOut) {
		this.isTimeOut = isTimeOut;
	}

	public String getRepairUser() {
		return this.repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public BigDecimal getRepairQty() {
		return this.repairQty;
	}

	public void setRepairQty(BigDecimal repairQty) {
		this.repairQty = repairQty;
	}

	public String getNgRemark() {
		return this.ngRemark;
	}

	public void setNgRemark(String ngRemark) {
		this.ngRemark = ngRemark;
	}

	public String getMoldId() {
		return this.moldId;
	}

	public void setMoldId(String moldId) {
		this.moldId = moldId;
	}

	public String getDeviceCode() {
		return this.deviceCode;
	}

	public void setDeviceCode(String deviceCode) {
		this.deviceCode = deviceCode;
	}


}