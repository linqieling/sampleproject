package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制令单上线日志表模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_PM_MO_ONLINE_LOG")
@DataVersion
public class PmMoOnlineLog implements BaseDomain {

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
	* 工单ID
	*/
	@Column(name = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* 工单号
	*/
	@Column(name = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;
	/**
	* 产品料号
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 产品版本
	*/
	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 上线时间
	*/
	@Column(name = "ONLINE_TIME")
	@JsonProperty("onlineTime")
	private Date onlineTime;
	/**
	* 上线人
	*/
	@Column(name = "ONLINE_EMP")
	@JsonProperty("onlineEmp")
	private String onlineEmp;
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 生产线别
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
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
	* 管控类型  数据字典  MO_CONTREL_TYPE
	*/
	@Column(name = "CONTREL_TYPE")
	@JsonProperty("contrelType")
	private String contrelType;
	/**
	* 条码拼板数
	*/
	@Column(name = "PANEL_QTY")
	@JsonProperty("panelQty")
	private BigDecimal panelQty;
	/**
	* 连板数
	*/
	@Column(name = "LINK_QTY")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* SMT轨道
	*/
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	/**
	* 工艺名称
	*/
	@Column(name = "TECHNICS_NAME")
	@JsonProperty("technicsName")
	private String technicsName;
	/**
	* 工艺JSON
	*/
	@Column(name = "TECHNICS_JSON")
	@JsonProperty("technicsJson")
	private String technicsJson;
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
	* 工艺ID
	*/
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* 贴装模式  1  独立模式    2  交叉模式
	*/
	@Column(name = "MOUNT_MODE")
	@JsonProperty("mountMode")
	private String mountMode;
	/**
	* 下线时间
	*/
	@Column(name = "OFFLINE_TIME")
	@JsonProperty("offlineTime")
	private Date offlineTime;
	/**
	* 下线人
	*/
	@Column(name = "OFFLINE_EMP")
	@JsonProperty("offlineEmp")
	private String offlineEmp;
	/**
	* 制令单Id
	*/
	@Column(name = "MO_ID")
	@JsonProperty("moId")
	private String moId;
	/**
	* 线别ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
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

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public Date getOnlineTime() {
		return this.onlineTime;
	}

	public void setOnlineTime(Date onlineTime) {
		this.onlineTime = onlineTime;
	}

	public String getOnlineEmp() {
		return this.onlineEmp;
	}

	public void setOnlineEmp(String onlineEmp) {
		this.onlineEmp = onlineEmp;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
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

	public String getContrelType() {
		return this.contrelType;
	}

	public void setContrelType(String contrelType) {
		this.contrelType = contrelType;
	}

	public BigDecimal getPanelQty() {
		return this.panelQty;
	}

	public void setPanelQty(BigDecimal panelQty) {
		this.panelQty = panelQty;
	}

	public BigDecimal getLinkQty() {
		return this.linkQty;
	}

	public void setLinkQty(BigDecimal linkQty) {
		this.linkQty = linkQty;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getTechnicsName() {
		return this.technicsName;
	}

	public void setTechnicsName(String technicsName) {
		this.technicsName = technicsName;
	}

	public String getTechnicsJson() {
		return this.technicsJson;
	}

	public void setTechnicsJson(String technicsJson) {
		this.technicsJson = technicsJson;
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

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getMountMode() {
		return this.mountMode;
	}

	public void setMountMode(String mountMode) {
		this.mountMode = mountMode;
	}

	public Date getOfflineTime() {
		return this.offlineTime;
	}

	public void setOfflineTime(Date offlineTime) {
		this.offlineTime = offlineTime;
	}

	public String getOfflineEmp() {
		return this.offlineEmp;
	}

	public void setOfflineEmp(String offlineEmp) {
		this.offlineEmp = offlineEmp;
	}

	public String getMoId() {
		return this.moId;
	}

	public void setMoId(String moId) {
		this.moId = moId;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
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


}