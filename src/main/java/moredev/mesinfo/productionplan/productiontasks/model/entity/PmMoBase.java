package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制令单信息基础表模型
 * @author diguang.li
 * 2025-09-06
 */
@Table("T_PM_MO_BASE")
@DataVersion
public class PmMoBase implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 生产线别ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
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
	* 中转条码
	*/
	@Column(name = "TRANSFER_SN")
	@JsonProperty("transferSn")
	private String transferSn;
	/**
	* 最大维修次数
	*/
	@Column(name = "MAX_REPAIR_QTY")
	@JsonProperty("maxRepairQty")
	private BigDecimal maxRepairQty;
	/**
	* 贴装模式 1 独立模式 2 交叉模式
	*/
	@Column(name = "MOUNT_MODE")
	@JsonProperty("mountMode")
	private String mountMode;
	/**
	* 下达数据来源
	*/
	@Column(name = "RELEASE_FLAG", defaultValue = "1")
	@JsonProperty("releaseFlag")
	private String releaseFlag;
	/**
	* 不良报废标识
	*/
	@Column(name = "IS_SCARP", defaultValue = "N")
	@JsonProperty("isScarp")
	private String isScarp;
	/**
	* 工单ID
	*/
	@Column(name = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 工单状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 加工面
	*/
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* PCB料号 SMT
	*/
	@Column(name = "PCB_ITEM_CODE")
	@JsonProperty("pcbItemCode")
	private String pcbItemCode;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 投入数量
	*/
	@Column(name = "INPUT_QTY")
	@JsonProperty("inputQty")
	private BigDecimal inputQty;
	/**
	* 产出数量
	*/
	@Column(name = "OUTPUT_QTY")
	@JsonProperty("outputQty")
	private BigDecimal outputQty;
	/**
	* 报废数量
	*/
	@Column(name = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;
	/**
	* 预计开工时间
	*/
	@Column(name = "PLAN_START_TIME")
	@JsonProperty("planStartTime")
	private Date planStartTime;
	/**
	* 预计完工时间
	*/
	@Column(name = "PLAN_END_TIME")
	@JsonProperty("planEndTime")
	private Date planEndTime;
	/**
	* 实际上线时间
	*/
	@Column(name = "ACTUAL_ONLINE_TIME")
	@JsonProperty("actualOnlineTime")
	private Date actualOnlineTime;
	/**
	* 实际开工时间
	*/
	@Column(name = "ACTUAL_START_TIME")
	@JsonProperty("actualStartTime")
	private Date actualStartTime;
	/**
	* 实际完工时间
	*/
	@Column(name = "ACTUAL_END_TIME")
	@JsonProperty("actualEndTime")
	private Date actualEndTime;
	/**
	* 产品条码规则
	*/
	@Column(name = "SN_RULE_ID")
	@JsonProperty("snRuleId")
	private String snRuleId;
	/**
	* 管控类型 数据字典 PRO_CONTROL_TYPE
	*/
	@Column(name = "CONTROL_TYPE")
	@JsonProperty("controlType")
	private String controlType;
	/**
	* 拼板数
	*/
	@Column(name = "PANEL_QTY", defaultValue = "1")
	@JsonProperty("panelQty")
	private BigDecimal panelQty;
	/**
	* SMT轨道
	*/
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	/**
	* 工艺ID
	*/
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* 关结原因
	*/
	@Column(name = "CLOSE_REASON")
	@JsonProperty("closeReason")
	private String closeReason;
	/**
	* 关结时间
	*/
	@Column(name = "CLOSE_TIME")
	@JsonProperty("closeTime")
	private Date closeTime;
	/**
	* 关结人
	*/
	@Column(name = "CLOSE_EMP")
	@JsonProperty("closeEmp")
	private String closeEmp;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 开始工序
	*/
	@Column(name = "START_GROUP")
	@JsonProperty("startGroup")
	private String startGroup;
	/**
	* 结束工序
	*/
	@Column(name = "END_GROUP")
	@JsonProperty("endGroup")
	private String endGroup;
	/**
	* 连板数
	*/
	@Column(name = "LINK_QTY", defaultValue = "1")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* 产品料号ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 成品物料料号（半成品特用）
	*/
	@Column(name = "CP_ITEM_CODE")
	@JsonProperty("cpItemCode")
	private String cpItemCode;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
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

	public BigDecimal getMaxRepairQty() {
		return this.maxRepairQty;
	}

	public void setMaxRepairQty(BigDecimal maxRepairQty) {
		this.maxRepairQty = maxRepairQty;
	}

	public String getMountMode() {
		return this.mountMode;
	}

	public void setMountMode(String mountMode) {
		this.mountMode = mountMode;
	}

	public String getReleaseFlag() {
		return this.releaseFlag;
	}

	public void setReleaseFlag(String releaseFlag) {
		this.releaseFlag = releaseFlag;
	}

	public String getIsScarp() {
		return this.isScarp;
	}

	public void setIsScarp(String isScarp) {
		this.isScarp = isScarp;
	}

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getPcbItemCode() {
		return this.pcbItemCode;
	}

	public void setPcbItemCode(String pcbItemCode) {
		this.pcbItemCode = pcbItemCode;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public BigDecimal getInputQty() {
		return this.inputQty;
	}

	public void setInputQty(BigDecimal inputQty) {
		this.inputQty = inputQty;
	}

	public BigDecimal getOutputQty() {
		return this.outputQty;
	}

	public void setOutputQty(BigDecimal outputQty) {
		this.outputQty = outputQty;
	}

	public BigDecimal getScrapQty() {
		return this.scrapQty;
	}

	public void setScrapQty(BigDecimal scrapQty) {
		this.scrapQty = scrapQty;
	}

	public Date getPlanStartTime() {
		return this.planStartTime;
	}

	public void setPlanStartTime(Date planStartTime) {
		this.planStartTime = planStartTime;
	}

	public Date getPlanEndTime() {
		return this.planEndTime;
	}

	public void setPlanEndTime(Date planEndTime) {
		this.planEndTime = planEndTime;
	}

	public Date getActualOnlineTime() {
		return this.actualOnlineTime;
	}

	public void setActualOnlineTime(Date actualOnlineTime) {
		this.actualOnlineTime = actualOnlineTime;
	}

	public Date getActualStartTime() {
		return this.actualStartTime;
	}

	public void setActualStartTime(Date actualStartTime) {
		this.actualStartTime = actualStartTime;
	}

	public Date getActualEndTime() {
		return this.actualEndTime;
	}

	public void setActualEndTime(Date actualEndTime) {
		this.actualEndTime = actualEndTime;
	}

	public String getSnRuleId() {
		return this.snRuleId;
	}

	public void setSnRuleId(String snRuleId) {
		this.snRuleId = snRuleId;
	}

	public String getControlType() {
		return this.controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public BigDecimal getPanelQty() {
		return this.panelQty;
	}

	public void setPanelQty(BigDecimal panelQty) {
		this.panelQty = panelQty;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getCloseReason() {
		return this.closeReason;
	}

	public void setCloseReason(String closeReason) {
		this.closeReason = closeReason;
	}

	public Date getCloseTime() {
		return this.closeTime;
	}

	public void setCloseTime(Date closeTime) {
		this.closeTime = closeTime;
	}

	public String getCloseEmp() {
		return this.closeEmp;
	}

	public void setCloseEmp(String closeEmp) {
		this.closeEmp = closeEmp;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getStartGroup() {
		return this.startGroup;
	}

	public void setStartGroup(String startGroup) {
		this.startGroup = startGroup;
	}

	public String getEndGroup() {
		return this.endGroup;
	}

	public void setEndGroup(String endGroup) {
		this.endGroup = endGroup;
	}

	public BigDecimal getLinkQty() {
		return this.linkQty;
	}

	public void setLinkQty(BigDecimal linkQty) {
		this.linkQty = linkQty;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getCpItemCode() {
		return this.cpItemCode;
	}

	public void setCpItemCode(String cpItemCode) {
		this.cpItemCode = cpItemCode;
	}


}