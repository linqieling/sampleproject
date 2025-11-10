package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_工单信息基础表模型
 * @author diguang.li
 * 2025-09-06
 */
@Table("T_PM_PROJECT_BASE")
@DataVersion
public class PmProjectBase implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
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
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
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
	* 实际完工时间
	*/
	@Column(name = "ACTUAL_END_TIME")
	@JsonProperty("actualEndTime")
	private Date actualEndTime;
	/**
	* 工单号
	*/
	@Column(name = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;
	/**
	* 实际开工时间
	*/
	@Column(name = "ACTUAL_START_TIME")
	@JsonProperty("actualStartTime")
	private Date actualStartTime;
	/**
	* 关结人
	*/
	@Column(name = "CLOSE_EMP")
	@JsonProperty("closeEmp")
	private String closeEmp;
	/**
	* 关结时间
	*/
	@Column(name = "CLOSE_TIME")
	@JsonProperty("closeTime")
	private Date closeTime;
	/**
	* 关结原因
	*/
	@Column(name = "CLOSE_REASON")
	@JsonProperty("closeReason")
	private String closeReason;
	/**
	* 投入数量
	*/
	@Column(name = "INPUT_QTY")
	@JsonProperty("inputQty")
	private BigDecimal inputQty;
	/**
	* 号段管控
	*/
	@Column(name = "IS_CONTROL_SN", defaultValue = "N")
	@JsonProperty("isControlSn")
	private String isControlSn;
	/**
	* ERP标识
	*/
	@Column(name = "IS_ERP")
	@JsonProperty("isErp")
	private String isErp;
	/**
	* 批次号
	*/
	@Column(name = "LOT_NUMBER")
	@JsonProperty("lotNumber")
	private String lotNumber;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 产品版本
	*/
	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 制令单是否自动
	*/
	@Column(name = "OFONESELF")
	@JsonProperty("ofoneself")
	private String ofoneself;
	/**
	* 产出数量
	*/
	@Column(name = "OUTPUT_QTY")
	@JsonProperty("outputQty")
	private BigDecimal outputQty;
	/**
	* 包装顺序管控
	*/
	@Column(name = "PACK_SEQ", defaultValue = "N")
	@JsonProperty("packSeq")
	private String packSeq;
	/**
	* 计划交货日期
	*/
	@Column(name = "PLAN_DELIVERY_DATE")
	@JsonProperty("planDeliveryDate")
	private Date planDeliveryDate;
	/**
	* 预计完工时间
	*/
	@Column(name = "PLAN_END_TIME")
	@JsonProperty("planEndTime")
	private Date planEndTime;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 预计开工时间
	*/
	@Column(name = "PLAN_START")
	@JsonProperty("planStart")
	private Date planStart;
	/**
	* 加工面
	*/
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 工单阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 工单数据来源
	*/
	@Column(name = "PROJECT_SOURCE")
	@JsonProperty("projectSource")
	private String projectSource;
	/**
	* 工单类型
	*/
	@Column(name = "PROJECT_TYPE")
	@JsonProperty("projectType")
	private String projectType;
	/**
	* 下达状态
	*/
	@Column(name = "RELEASE_STATUS", defaultValue = "1")
	@JsonProperty("releaseStatus")
	private String releaseStatus;
	/**
	* 销售单号
	*/
	@Column(name = "SALES_NO")
	@JsonProperty("salesNo")
	private String salesNo;
	/**
	* 报废数量
	*/
	@Column(name = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;
	/**
	* 工单状态
	*/
	@Column(name = "STATUS", defaultValue = "1")
	@JsonProperty("status")
	private String status;
	/**
	* 回传数量
	*/
	@Column(name = "UPLOAD_QTY")
	@JsonProperty("uploadQty")
	private BigDecimal uploadQty;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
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
	/**
	* 计划完成率
	*/
	@BussVirtualColumn(alias = "COMPLETE_RATE")
	@JsonProperty("completeRate")
	private BigDecimal completeRate;
	/**
	* 车间ID
	*/
	@Column(name = "FACTORY_FLOOR_ID")
	@JsonProperty("factoryFloorId")
	private String factoryFloorId;
	/**
	* 已领料套数
	*/
	@Column(name = "MATERIAL_QTY")
	@JsonProperty("materialQty")
	private BigDecimal materialQty;
	/**
	* ERP修改时间
	*/
	@Column(name = "ERP_EDIT_TIME")
	@JsonProperty("erpEditTime")
	private Date erpEditTime;
	/**
	* ERP创建时间
	*/
	@Column(name = "ERP_CREATE_TIME")
	@JsonProperty("erpCreateTime")
	private Date erpCreateTime;
	/**
	* ERP返回信息
	*/
	@Column(name = "ERP_RETURN_MSG")
	@JsonProperty("erpReturnMsg")
	private String erpReturnMsg;
	/**
	* 汇报单编号
	*/
	@Column(name = "ERP_MORPT_NO")
	@JsonProperty("erpMorptNo")
	private String erpMorptNo;
	/**
	* 生产设备
	*/
	@Column(name = "PROD_DEVICE")
	@JsonProperty("prodDevice")
	private String prodDevice;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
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

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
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

	public Date getActualEndTime() {
		return this.actualEndTime;
	}

	public void setActualEndTime(Date actualEndTime) {
		this.actualEndTime = actualEndTime;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}

	public Date getActualStartTime() {
		return this.actualStartTime;
	}

	public void setActualStartTime(Date actualStartTime) {
		this.actualStartTime = actualStartTime;
	}

	public String getCloseEmp() {
		return this.closeEmp;
	}

	public void setCloseEmp(String closeEmp) {
		this.closeEmp = closeEmp;
	}

	public Date getCloseTime() {
		return this.closeTime;
	}

	public void setCloseTime(Date closeTime) {
		this.closeTime = closeTime;
	}

	public String getCloseReason() {
		return this.closeReason;
	}

	public void setCloseReason(String closeReason) {
		this.closeReason = closeReason;
	}

	public BigDecimal getInputQty() {
		return this.inputQty;
	}

	public void setInputQty(BigDecimal inputQty) {
		this.inputQty = inputQty;
	}

	public String getIsControlSn() {
		return this.isControlSn;
	}

	public void setIsControlSn(String isControlSn) {
		this.isControlSn = isControlSn;
	}

	public String getIsErp() {
		return this.isErp;
	}

	public void setIsErp(String isErp) {
		this.isErp = isErp;
	}

	public String getLotNumber() {
		return this.lotNumber;
	}

	public void setLotNumber(String lotNumber) {
		this.lotNumber = lotNumber;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getOfoneself() {
		return this.ofoneself;
	}

	public void setOfoneself(String ofoneself) {
		this.ofoneself = ofoneself;
	}

	public BigDecimal getOutputQty() {
		return this.outputQty;
	}

	public void setOutputQty(BigDecimal outputQty) {
		this.outputQty = outputQty;
	}

	public String getPackSeq() {
		return this.packSeq;
	}

	public void setPackSeq(String packSeq) {
		this.packSeq = packSeq;
	}

	public Date getPlanDeliveryDate() {
		return this.planDeliveryDate;
	}

	public void setPlanDeliveryDate(Date planDeliveryDate) {
		this.planDeliveryDate = planDeliveryDate;
	}

	public Date getPlanEndTime() {
		return this.planEndTime;
	}

	public void setPlanEndTime(Date planEndTime) {
		this.planEndTime = planEndTime;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public Date getPlanStart() {
		return this.planStart;
	}

	public void setPlanStart(Date planStart) {
		this.planStart = planStart;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getProjectSource() {
		return this.projectSource;
	}

	public void setProjectSource(String projectSource) {
		this.projectSource = projectSource;
	}

	public String getProjectType() {
		return this.projectType;
	}

	public void setProjectType(String projectType) {
		this.projectType = projectType;
	}

	public String getReleaseStatus() {
		return this.releaseStatus;
	}

	public void setReleaseStatus(String releaseStatus) {
		this.releaseStatus = releaseStatus;
	}

	public String getSalesNo() {
		return this.salesNo;
	}

	public void setSalesNo(String salesNo) {
		this.salesNo = salesNo;
	}

	public BigDecimal getScrapQty() {
		return this.scrapQty;
	}

	public void setScrapQty(BigDecimal scrapQty) {
		this.scrapQty = scrapQty;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getUploadQty() {
		return this.uploadQty;
	}

	public void setUploadQty(BigDecimal uploadQty) {
		this.uploadQty = uploadQty;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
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

	public BigDecimal getCompleteRate() {
		return this.completeRate;
	}

	public void setCompleteRate(BigDecimal completeRate) {
		this.completeRate = completeRate;
	}

	public String getFactoryFloorId() {
		return this.factoryFloorId;
	}

	public void setFactoryFloorId(String factoryFloorId) {
		this.factoryFloorId = factoryFloorId;
	}

	public BigDecimal getMaterialQty() {
		return this.materialQty;
	}

	public void setMaterialQty(BigDecimal materialQty) {
		this.materialQty = materialQty;
	}

	public Date getErpEditTime() {
		return this.erpEditTime;
	}

	public void setErpEditTime(Date erpEditTime) {
		this.erpEditTime = erpEditTime;
	}

	public Date getErpCreateTime() {
		return this.erpCreateTime;
	}

	public void setErpCreateTime(Date erpCreateTime) {
		this.erpCreateTime = erpCreateTime;
	}

	public String getErpReturnMsg() {
		return this.erpReturnMsg;
	}

	public void setErpReturnMsg(String erpReturnMsg) {
		this.erpReturnMsg = erpReturnMsg;
	}

	public String getErpMorptNo() {
		return this.erpMorptNo;
	}

	public void setErpMorptNo(String erpMorptNo) {
		this.erpMorptNo = erpMorptNo;
	}

	public String getProdDevice() {
		return this.prodDevice;
	}

	public void setProdDevice(String prodDevice) {
		this.prodDevice = prodDevice;
	}


}