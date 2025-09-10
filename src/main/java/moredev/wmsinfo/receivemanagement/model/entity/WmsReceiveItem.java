package moredev.wmsinfo.receivemanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：入库单物料料号列表模型
 * @author lql
 * 2025-09-08
 */
@Table("T_WMS_RECEIVE_ITEM")
@DataVersion
public class WmsReceiveItem implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 入库单ID
	*/
	@Column(name = "RECEIVE_DOC_ID")
	@JsonProperty("receiveDocId")
	private String receiveDocId;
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
	* 物料批次号
	*/
	@Column(name = "BATCH_NO")
	@JsonProperty("batchNo")
	private String batchNo;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "CON_MO_NUMBER")
	@JsonProperty("conMoNumber")
	private String conMoNumber;
	/**
	* 退料类型
	*/
	@Column(name = "RETURN_TYPE")
	@JsonProperty("returnType")
	private String returnType;
	/**
	* 已打印数量
	*/
	@Column(name = "PRINT_QTY")
	@JsonProperty("printQty")
	private BigDecimal printQty;
	/**
	* IQC不良入库回传ERP状态
	*/
	@Column(name = "ERP_NG_WH_RETURN_STATUS")
	@JsonProperty("erpNgWhReturnStatus")
	private String erpNgWhReturnStatus;
	/**
	* 接受回传状态，采购入库单使用
	*/
	@Column(name = "ERP_OK_RETURN_STATUS")
	@JsonProperty("erpOkReturnStatus")
	private String erpOkReturnStatus;
	/**
	* 关联单据行号（PO等）
	*/
	@Column(name = "CONNECT_SEQ")
	@JsonProperty("connectSeq")
	private BigDecimal connectSeq;
	/**
	* 物料行ERP回传状态，主要用在回传取数用
	*/
	@Column(name = "ERP_RETURN_STATUS")
	@JsonProperty("erpReturnStatus")
	private String erpReturnStatus;
	/**
	* 收料回传状态，采购入库单使用
	*/
	@Column(name = "ERP_RECEIVE_RETURN_STATUS")
	@JsonProperty("erpReceiveReturnStatus")
	private String erpReceiveReturnStatus;
	/**
	* 拒绝回传状态，采购入库单使用
	*/
	@Column(name = "ERP_NG_RETURN_STATUS")
	@JsonProperty("erpNgReturnStatus")
	private String erpNgReturnStatus;
	/**
	* 产品版本(导入需要)
	*/
	@Column(name = "BOM_VER")
	@JsonProperty("bomVer")
	private String bomVer;
	/**
	* 入库单号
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
	* 赠品数量
	*/
	@Column(name = "GIFT_QTY")
	@JsonProperty("giftQty")
	private BigDecimal giftQty;
	/**
	* 收料数量
	*/
	@Column(name = "RECEIVE_QTY")
	@JsonProperty("receiveQty")
	private BigDecimal receiveQty;
	/**
	* 交接数量
	*/
	@Column(name = "HANDOVER_QTY")
	@JsonProperty("handoverQty")
	private BigDecimal handoverQty;
	/**
	* 回传数量
	*/
	@Column(name = "UPLOAD_QTY", defaultValue = "0")
	@JsonProperty("uploadQty")
	private BigDecimal uploadQty;
	/**
	* 物料行状态
	*/
	@Column(name = "STATUS", defaultValue = "1")
	@JsonProperty("status")
	private String status;
	/**
	* 关联单号
	*/
	@Column(name = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 同步云标签标识F失败N未上传U更新标识Y已上传
	*/
	@Column(name = "IS_SYNC_ML", defaultValue = "N")
	@JsonProperty("isSyncMl")
	private String isSyncMl;
	/**
	* 计量单位组详情ID
	*/
	@Column(name = "UG_DETAIL_ID")
	@JsonProperty("ugDetailId")
	private String ugDetailId;
	/**
	* 关结时间
	*/
	@Column(name = "CLOSE_TIME")
	@JsonProperty("closeTime")
	private Date closeTime;
	/**
	* 首个交接时间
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
	* 上架数量
	*/
	@Column(name = "SHELVE_QTY")
	@JsonProperty("shelveQty")
	private BigDecimal shelveQty;
	/**
	* 采购单明细ID
	*/
	@Column(name = "PO_DETAIL_ID")
	@JsonProperty("poDetailId")
	private String poDetailId;
	/**
	* 仓库ID
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
	/**
	* 特性组合ID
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
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 产品BOMID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 领料出库单号
	*/
	@BussVirtualColumn(alias = "CON_DOC_NO")
	@JsonProperty("conDocNo")
	private String conDocNo;
	/**
	* 物料版本号
	*/
	@Column(name = "ITEM_VERSION")
	@JsonProperty("itemVersion")
	private String itemVersion;
	/**
	* 内部订单号（研发中心入库）
	*/
	@Column(name = "ORDERCODE")
	@JsonProperty("ordercode")
	private String ordercode;
	/**
	* 成本中心代码
	*/
	@Column(name = "COST_CENTER")
	@JsonProperty("costCenter")
	private String costCenter;
	/**
	* 费用类型
	*/
	@Column(name = "COST_TYPE")
	@JsonProperty("costType")
	private String costType;
	/**
	* 预算类型
	*/
	@Column(name = "BUDGET_TYPE")
	@JsonProperty("budgetType")
	private String budgetType;
	/**
	* 物料凭证中的项目
	*/
	@Column(name = "ITEM_NO")
	@JsonProperty("itemNo")
	private String itemNo;
	/**
	* 序列号
	*/
	@Column(name = "SERIAL_NO")
	@JsonProperty("serialNo")
	private String serialNo;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 关结人
	*/
	@Column(name = "CLOSE_USER")
	@JsonProperty("closeUser")
	private String closeUser;
	/**
	* ERP返回信息
	*/
	@Column(name = "ERP_RETURN_MSG")
	@JsonProperty("erpReturnMsg")
	private String erpReturnMsg;
	/**
	* 金蝶明细ID
	*/
	@Column(name = "F_ENTRY_ID")
	@JsonProperty("fEntryId")
	private String fEntryId;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	public String getReceiveDocId() {
		return this.receiveDocId;
	}

	public void setReceiveDocId(String receiveDocId) {
		this.receiveDocId = receiveDocId;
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

	public String getBatchNo() {
		return this.batchNo;
	}

	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}

	public String getConMoNumber() {
		return this.conMoNumber;
	}

	public void setConMoNumber(String conMoNumber) {
		this.conMoNumber = conMoNumber;
	}

	public String getReturnType() {
		return this.returnType;
	}

	public void setReturnType(String returnType) {
		this.returnType = returnType;
	}

	public BigDecimal getPrintQty() {
		return this.printQty;
	}

	public void setPrintQty(BigDecimal printQty) {
		this.printQty = printQty;
	}

	public String getErpNgWhReturnStatus() {
		return this.erpNgWhReturnStatus;
	}

	public void setErpNgWhReturnStatus(String erpNgWhReturnStatus) {
		this.erpNgWhReturnStatus = erpNgWhReturnStatus;
	}

	public String getErpOkReturnStatus() {
		return this.erpOkReturnStatus;
	}

	public void setErpOkReturnStatus(String erpOkReturnStatus) {
		this.erpOkReturnStatus = erpOkReturnStatus;
	}

	public BigDecimal getConnectSeq() {
		return this.connectSeq;
	}

	public void setConnectSeq(BigDecimal connectSeq) {
		this.connectSeq = connectSeq;
	}

	public String getErpReturnStatus() {
		return this.erpReturnStatus;
	}

	public void setErpReturnStatus(String erpReturnStatus) {
		this.erpReturnStatus = erpReturnStatus;
	}

	public String getErpReceiveReturnStatus() {
		return this.erpReceiveReturnStatus;
	}

	public void setErpReceiveReturnStatus(String erpReceiveReturnStatus) {
		this.erpReceiveReturnStatus = erpReceiveReturnStatus;
	}

	public String getErpNgReturnStatus() {
		return this.erpNgReturnStatus;
	}

	public void setErpNgReturnStatus(String erpNgReturnStatus) {
		this.erpNgReturnStatus = erpNgReturnStatus;
	}

	public String getBomVer() {
		return this.bomVer;
	}

	public void setBomVer(String bomVer) {
		this.bomVer = bomVer;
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

	public BigDecimal getGiftQty() {
		return this.giftQty;
	}

	public void setGiftQty(BigDecimal giftQty) {
		this.giftQty = giftQty;
	}

	public BigDecimal getReceiveQty() {
		return this.receiveQty;
	}

	public void setReceiveQty(BigDecimal receiveQty) {
		this.receiveQty = receiveQty;
	}

	public BigDecimal getHandoverQty() {
		return this.handoverQty;
	}

	public void setHandoverQty(BigDecimal handoverQty) {
		this.handoverQty = handoverQty;
	}

	public BigDecimal getUploadQty() {
		return this.uploadQty;
	}

	public void setUploadQty(BigDecimal uploadQty) {
		this.uploadQty = uploadQty;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getConnectDoc() {
		return this.connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getIsSyncMl() {
		return this.isSyncMl;
	}

	public void setIsSyncMl(String isSyncMl) {
		this.isSyncMl = isSyncMl;
	}

	public String getUgDetailId() {
		return this.ugDetailId;
	}

	public void setUgDetailId(String ugDetailId) {
		this.ugDetailId = ugDetailId;
	}

	public Date getCloseTime() {
		return this.closeTime;
	}

	public void setCloseTime(Date closeTime) {
		this.closeTime = closeTime;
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

	public BigDecimal getShelveQty() {
		return this.shelveQty;
	}

	public void setShelveQty(BigDecimal shelveQty) {
		this.shelveQty = shelveQty;
	}

	public String getPoDetailId() {
		return this.poDetailId;
	}

	public void setPoDetailId(String poDetailId) {
		this.poDetailId = poDetailId;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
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

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getConDocNo() {
		return this.conDocNo;
	}

	public void setConDocNo(String conDocNo) {
		this.conDocNo = conDocNo;
	}

	public String getItemVersion() {
		return this.itemVersion;
	}

	public void setItemVersion(String itemVersion) {
		this.itemVersion = itemVersion;
	}

	public String getOrdercode() {
		return this.ordercode;
	}

	public void setOrdercode(String ordercode) {
		this.ordercode = ordercode;
	}

	public String getCostCenter() {
		return this.costCenter;
	}

	public void setCostCenter(String costCenter) {
		this.costCenter = costCenter;
	}

	public String getCostType() {
		return this.costType;
	}

	public void setCostType(String costType) {
		this.costType = costType;
	}

	public String getBudgetType() {
		return this.budgetType;
	}

	public void setBudgetType(String budgetType) {
		this.budgetType = budgetType;
	}

	public String getItemNo() {
		return this.itemNo;
	}

	public void setItemNo(String itemNo) {
		this.itemNo = itemNo;
	}

	public String getSerialNo() {
		return this.serialNo;
	}

	public void setSerialNo(String serialNo) {
		this.serialNo = serialNo;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCloseUser() {
		return this.closeUser;
	}

	public void setCloseUser(String closeUser) {
		this.closeUser = closeUser;
	}

	public String getErpReturnMsg() {
		return this.erpReturnMsg;
	}

	public void setErpReturnMsg(String erpReturnMsg) {
		this.erpReturnMsg = erpReturnMsg;
	}

	public String getFEntryId() {
		return this.fEntryId;
	}

	public void setFEntryId(String fEntryId) {
		this.fEntryId = fEntryId;
	}


}