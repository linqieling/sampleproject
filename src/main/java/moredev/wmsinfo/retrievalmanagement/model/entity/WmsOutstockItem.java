package moredev.wmsinfo.retrievalmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：出库单物料料号信息表模型
 * @author suh
 * 2025-07-14
 */
@Table("T_WMS_OUTSTOCK_ITEM")
@DataVersion
public class WmsOutstockItem implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 批次号
	*/
	@Column(name = "BATCH_NUMBER")
	@JsonProperty("batchNumber")
	private String batchNumber;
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
	* 出库单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 物料行号
	*/
	@Column(name = "ITEM_SEQ")
	@JsonProperty("itemSeq")
	private BigDecimal itemSeq;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 出库数量
	*/
	@Column(name = "OUT_QTY", defaultValue = "0")
	@JsonProperty("outQty")
	private BigDecimal outQty;
	/**
	* 交接数量
	*/
	@Column(name = "HANDOVER_QTY")
	@JsonProperty("handoverQty")
	private BigDecimal handoverQty;
	/**
	* 物料id
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 回传数量
	*/
	@Column(name = "UPLOAD_QTY", defaultValue = "0")
	@JsonProperty("uploadQty")
	private BigDecimal uploadQty;
	/**
	* 出库日期
	*/
	@Column(name = "DELIVERY_DATE")
	@JsonProperty("deliveryDate")
	private Date deliveryDate;
	/**
	* 关联单号
	*/
	@Column(name = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	* 物料行状态
	*/
	@Column(name = "STATUS", defaultValue = "1")
	@JsonProperty("status")
	private String status;
	/**
	* 计量单位组详情ID
	*/
	@Column(name = "UG_DETAIL_ID")
	@JsonProperty("ugDetailId")
	private String ugDetailId;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 属性管控类型
	*/
	@Column(name = "CONTROL_TYPE")
	@JsonProperty("controlType")
	private String controlType;
	/**
	* 属性管控值
	*/
	@Column(name = "CONTROL_VALUE")
	@JsonProperty("controlValue")
	private String controlValue;
	/**
	* 单机用量
	*/
	@Column(name = "SINGLE_QTY")
	@JsonProperty("singleQty")
	private BigDecimal singleQty;
	/**
	* 需求数量
	*/
	@Column(name = "REQUEST_QTY")
	@JsonProperty("requestQty")
	private BigDecimal requestQty;
	/**
	* 使用超发量
	*/
	@Column(name = "EXCEED_QTY")
	@JsonProperty("exceedQty")
	private BigDecimal exceedQty;
	/**
	* 首个出库时间
	*/
	@Column(name = "FIRST_TIME")
	@JsonProperty("firstTime")
	private Date firstTime;
	/**
	* 达到计划量时间
	*/
	@Column(name = "FINISH_TIME")
	@JsonProperty("finishTime")
	private Date finishTime;
	/**
	* 出库单ID
	*/
	@Column(name = "OUTSTOCK_DOC_ID")
	@JsonProperty("outstockDocId")
	private String outstockDocId;
	/**
	* 定制件编号
	*/
	@Column(name = "CUSTOMIZED_CODE")
	@JsonProperty("customizedCode")
	private String customizedCode;
	/**
	* 规格描述
	*/
	@Column(name = "SPEC_DESC")
	@JsonProperty("specDesc")
	private String specDesc;
	/**
	* 特异性组合ID
	*/
	@Column(name = "ATTR_GROUP_ID")
	@JsonProperty("attrGroupId")
	private String attrGroupId;
	/**
	* 指定规格(不用)
	*/
	@Column(name = "SPECIAL_SPECS")
	@JsonProperty("specialSpecs")
	private String specialSpecs;
	/**
	* 指定规格
	*/
	@Column(name = "SPECIFY_SPEC")
	@JsonProperty("specifySpec")
	private String specifySpec;
	/**
	* 仓库ID
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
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
	* 内部订单号
	*/
	@Column(name = "ORDER_CODE")
	@JsonProperty("orderCode")
	private String orderCode;
	/**
	* 成本中心代码
	*/
	@Column(name = "COST_CENTER")
	@JsonProperty("costCenter")
	private String costCenter;
	/**
	* 预算类型
	*/
	@Column(name = "BUDGET_TYPE")
	@JsonProperty("budgetType")
	private String budgetType;
	/**
	* 费用类型
	*/
	@Column(name = "COST_TYPE")
	@JsonProperty("costType")
	private String costType;
	/**
	* 配送数量
	*/
	@BussVirtualColumn(alias = "DELIVERY_NUM")
	@JsonProperty("deliveryNum")
	private BigDecimal deliveryNum;
	/**
	* 产品版本(只是用于导入使用)
	*/
	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 回传erp状态
	*/
	@Column(name = "ERP_RETURN_STATUS")
	@JsonProperty("erpReturnStatus")
	private String erpReturnStatus;
	/**
	* erp返回信息
	*/
	@Column(name = "ERP_RETURN_MSG")
	@JsonProperty("erpReturnMsg")
	private String erpReturnMsg;
	/**
	* 关结时间
	*/
	@Column(name = "CLOSE_TIME")
	@JsonProperty("closeTime")
	private Date closeTime;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	public String getBatchNumber() {
		return this.batchNumber;
	}

	public void setBatchNumber(String batchNumber) {
		this.batchNumber = batchNumber;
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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public BigDecimal getItemSeq() {
		return this.itemSeq;
	}

	public void setItemSeq(BigDecimal itemSeq) {
		this.itemSeq = itemSeq;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public BigDecimal getOutQty() {
		return this.outQty;
	}

	public void setOutQty(BigDecimal outQty) {
		this.outQty = outQty;
	}

	public BigDecimal getHandoverQty() {
		return this.handoverQty;
	}

	public void setHandoverQty(BigDecimal handoverQty) {
		this.handoverQty = handoverQty;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public BigDecimal getUploadQty() {
		return this.uploadQty;
	}

	public void setUploadQty(BigDecimal uploadQty) {
		this.uploadQty = uploadQty;
	}

	public Date getDeliveryDate() {
		return this.deliveryDate;
	}

	public void setDeliveryDate(Date deliveryDate) {
		this.deliveryDate = deliveryDate;
	}

	public String getConnectDoc() {
		return this.connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getUgDetailId() {
		return this.ugDetailId;
	}

	public void setUgDetailId(String ugDetailId) {
		this.ugDetailId = ugDetailId;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getControlType() {
		return this.controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public String getControlValue() {
		return this.controlValue;
	}

	public void setControlValue(String controlValue) {
		this.controlValue = controlValue;
	}

	public BigDecimal getSingleQty() {
		return this.singleQty;
	}

	public void setSingleQty(BigDecimal singleQty) {
		this.singleQty = singleQty;
	}

	public BigDecimal getRequestQty() {
		return this.requestQty;
	}

	public void setRequestQty(BigDecimal requestQty) {
		this.requestQty = requestQty;
	}

	public BigDecimal getExceedQty() {
		return this.exceedQty;
	}

	public void setExceedQty(BigDecimal exceedQty) {
		this.exceedQty = exceedQty;
	}

	public Date getFirstTime() {
		return this.firstTime;
	}

	public void setFirstTime(Date firstTime) {
		this.firstTime = firstTime;
	}

	public Date getFinishTime() {
		return this.finishTime;
	}

	public void setFinishTime(Date finishTime) {
		this.finishTime = finishTime;
	}

	public String getOutstockDocId() {
		return this.outstockDocId;
	}

	public void setOutstockDocId(String outstockDocId) {
		this.outstockDocId = outstockDocId;
	}

	public String getCustomizedCode() {
		return this.customizedCode;
	}

	public void setCustomizedCode(String customizedCode) {
		this.customizedCode = customizedCode;
	}

	public String getSpecDesc() {
		return this.specDesc;
	}

	public void setSpecDesc(String specDesc) {
		this.specDesc = specDesc;
	}

	public String getAttrGroupId() {
		return this.attrGroupId;
	}

	public void setAttrGroupId(String attrGroupId) {
		this.attrGroupId = attrGroupId;
	}

	public String getSpecialSpecs() {
		return this.specialSpecs;
	}

	public void setSpecialSpecs(String specialSpecs) {
		this.specialSpecs = specialSpecs;
	}

	public String getSpecifySpec() {
		return this.specifySpec;
	}

	public void setSpecifySpec(String specifySpec) {
		this.specifySpec = specifySpec;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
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

	public String getOrderCode() {
		return this.orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getCostCenter() {
		return this.costCenter;
	}

	public void setCostCenter(String costCenter) {
		this.costCenter = costCenter;
	}

	public String getBudgetType() {
		return this.budgetType;
	}

	public void setBudgetType(String budgetType) {
		this.budgetType = budgetType;
	}

	public String getCostType() {
		return this.costType;
	}

	public void setCostType(String costType) {
		this.costType = costType;
	}

	public BigDecimal getDeliveryNum() {
		return this.deliveryNum;
	}

	public void setDeliveryNum(BigDecimal deliveryNum) {
		this.deliveryNum = deliveryNum;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getErpReturnStatus() {
		return this.erpReturnStatus;
	}

	public void setErpReturnStatus(String erpReturnStatus) {
		this.erpReturnStatus = erpReturnStatus;
	}

	public String getErpReturnMsg() {
		return this.erpReturnMsg;
	}

	public void setErpReturnMsg(String erpReturnMsg) {
		this.erpReturnMsg = erpReturnMsg;
	}

	public Date getCloseTime() {
		return this.closeTime;
	}

	public void setCloseTime(Date closeTime) {
		this.closeTime = closeTime;
	}


}