package moredev.wmsinfo.receivemanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：入库单主表模型
 * @author ly
 * 2025-12-22
 */
@Table("T_WMS_RECEIVE_DOC")
@DataVersion
public class WmsReceiveDoc implements BaseDomain {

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
	* 入库单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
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
	* 关结原因
	*/
	@Column(name = "CLOSE_RESON")
	@JsonProperty("closeReson")
	private String closeReson;
	/**
	* 单据类型
	*/
	@Column(name = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;
	/**
	* 单据状态
	*/
	@Column(name = "DOC_STATUS")
	@JsonProperty("docStatus")
	private String docStatus;
	/**
	* 计划入库日期
	*/
	@Column(name = "PLAN_RECEIVE_DATE")
	@JsonProperty("planReceiveDate")
	private Date planReceiveDate;
	/**
	* 实际入库日期
	*/
	@Column(name = "RECEIVE_DATE")
	@JsonProperty("receiveDate")
	private Date receiveDate;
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
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 是否加急
	*/
	@Column(name = "IS_URGENT", defaultValue = "N")
	@JsonProperty("isUrgent")
	private String isUrgent;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 收发类型
	*/
	@Column(name = "DISPATCH_SN")
	@JsonProperty("dispatchSn")
	private String dispatchSn;
	/**
	* 是否需要同步ERP
	*/
	@Column(name = "IS_UPLOAD_ERP")
	@JsonProperty("isUploadErp")
	private String isUploadErp;
	/**
	* 单据来源
	*/
	@Column(name = "DOC_SOURCE")
	@JsonProperty("docSource")
	private String docSource;
	/**
	* 销售出库单
	*/
	@Column(name = "OUT_DOC")
	@JsonProperty("outDoc")
	private String outDoc;
	/**
	* 完成时间
	*/
	@Column(name = "FINISH_TIME")
	@JsonProperty("finishTime")
	private Date finishTime;
	/**
	* 跨组织入库
	*/
	@Column(name = "DATA_AUTH_RECEIVE")
	@JsonProperty("dataAuthReceive")
	private String dataAuthReceive;
	/**
	* 云标签同步标识
	*/
	@Column(name = "IS_SYNC_ML")
	@JsonProperty("isSyncMl")
	private String isSyncMl;
	/**
	* 责任部门
	*/
	@Column(name = "DUTY_DEPT")
	@JsonProperty("dutyDept")
	private String dutyDept;
	/**
	* 是否收集过CBR信息
	*/
	@Column(name = "IS_CBR")
	@JsonProperty("isCbr")
	private String isCbr;
	/**
	* 库存组织
	*/
	@Column(name = "STOCK_AUTH")
	@JsonProperty("stockAuth")
	private String stockAuth;
	/**
	* 账户别名
	*/
	@Column(name = "ACCOUNT_ALIASES")
	@JsonProperty("accountAliases")
	private String accountAliases;
	/**
	* 申请部门
	*/
	@Column(name = "APPLY_DEPT")
	@JsonProperty("applyDept")
	private String applyDept;
	/**
	* 供应商ID
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 供应链系统单据类型（0到货单，1送货单）
	*/
	@Column(name = "SCM_RECEIVE_TYPE")
	@JsonProperty("scmReceiveType")
	private String scmReceiveType;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 线边仓
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 部门费用代码
	*/
	@Column(name = "COST_CODE")
	@JsonProperty("costCode")
	private String costCode;
	/**
	* 回写SAP
	*/
	@Column(name = "IS_SAP", defaultValue = "N")
	@JsonProperty("isSap")
	private String isSap;
	/**
	* ERP创建时间
	*/
	@Column(name = "ERP_CREATE_TIME")
	@JsonProperty("erpCreateTime")
	private Date erpCreateTime;
	/**
	* ERP修改时间
	*/
	@Column(name = "ERP_EDIT_TIME")
	@JsonProperty("erpEditTime")
	private Date erpEditTime;
	/**
	* 检验状态
	*/
	@Column(name = "INSPECTIONSTATUS")
	@JsonProperty("inspectionstatus")
	private String inspectionstatus;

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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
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

	public String getCloseReson() {
		return this.closeReson;
	}

	public void setCloseReson(String closeReson) {
		this.closeReson = closeReson;
	}

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}

	public Date getPlanReceiveDate() {
		return this.planReceiveDate;
	}

	public void setPlanReceiveDate(Date planReceiveDate) {
		this.planReceiveDate = planReceiveDate;
	}

	public Date getReceiveDate() {
		return this.receiveDate;
	}

	public void setReceiveDate(Date receiveDate) {
		this.receiveDate = receiveDate;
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

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getIsUrgent() {
		return this.isUrgent;
	}

	public void setIsUrgent(String isUrgent) {
		this.isUrgent = isUrgent;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getDispatchSn() {
		return this.dispatchSn;
	}

	public void setDispatchSn(String dispatchSn) {
		this.dispatchSn = dispatchSn;
	}

	public String getIsUploadErp() {
		return this.isUploadErp;
	}

	public void setIsUploadErp(String isUploadErp) {
		this.isUploadErp = isUploadErp;
	}

	public String getDocSource() {
		return this.docSource;
	}

	public void setDocSource(String docSource) {
		this.docSource = docSource;
	}

	public String getOutDoc() {
		return this.outDoc;
	}

	public void setOutDoc(String outDoc) {
		this.outDoc = outDoc;
	}

	public Date getFinishTime() {
		return this.finishTime;
	}

	public void setFinishTime(Date finishTime) {
		this.finishTime = finishTime;
	}

	public String getDataAuthReceive() {
		return this.dataAuthReceive;
	}

	public void setDataAuthReceive(String dataAuthReceive) {
		this.dataAuthReceive = dataAuthReceive;
	}

	public String getIsSyncMl() {
		return this.isSyncMl;
	}

	public void setIsSyncMl(String isSyncMl) {
		this.isSyncMl = isSyncMl;
	}

	public String getDutyDept() {
		return this.dutyDept;
	}

	public void setDutyDept(String dutyDept) {
		this.dutyDept = dutyDept;
	}

	public String getIsCbr() {
		return this.isCbr;
	}

	public void setIsCbr(String isCbr) {
		this.isCbr = isCbr;
	}

	public String getStockAuth() {
		return this.stockAuth;
	}

	public void setStockAuth(String stockAuth) {
		this.stockAuth = stockAuth;
	}

	public String getAccountAliases() {
		return this.accountAliases;
	}

	public void setAccountAliases(String accountAliases) {
		this.accountAliases = accountAliases;
	}

	public String getApplyDept() {
		return this.applyDept;
	}

	public void setApplyDept(String applyDept) {
		this.applyDept = applyDept;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getScmReceiveType() {
		return this.scmReceiveType;
	}

	public void setScmReceiveType(String scmReceiveType) {
		this.scmReceiveType = scmReceiveType;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getCostCode() {
		return this.costCode;
	}

	public void setCostCode(String costCode) {
		this.costCode = costCode;
	}

	public String getIsSap() {
		return this.isSap;
	}

	public void setIsSap(String isSap) {
		this.isSap = isSap;
	}

	public Date getErpCreateTime() {
		return this.erpCreateTime;
	}

	public void setErpCreateTime(Date erpCreateTime) {
		this.erpCreateTime = erpCreateTime;
	}

	public Date getErpEditTime() {
		return this.erpEditTime;
	}

	public void setErpEditTime(Date erpEditTime) {
		this.erpEditTime = erpEditTime;
	}

	public String getInspectionstatus() {
		return this.inspectionstatus;
	}

	public void setInspectionstatus(String inspectionstatus) {
		this.inspectionstatus = inspectionstatus;
	}


}