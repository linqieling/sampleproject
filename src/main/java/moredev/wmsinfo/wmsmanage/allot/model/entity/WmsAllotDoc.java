package moredev.wmsinfo.wmsmanage.allot.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：调拨单主表模型
 * @author crx
 * 2024-04-29
 */
@Table("T_WMS_ALLOT_DOC")
@DataVersion
public class WmsAllotDoc implements BaseDomain {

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
	* 调拨单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 收发类型
	*/
	@Column(name = "DISPATCH_SN")
	@JsonProperty("dispatchSn")
	private String dispatchSn;
	/**
	* 单据状态
	*/
	@Column(name = "DOC_STATUS")
	@JsonProperty("docStatus")
	private String docStatus;
	/**
	* 是否不良品调拨
	*/
	@Column(name = "IS_BAD_ALLOT")
	@JsonProperty("isBadAllot")
	private String isBadAllot;
	/**
	* 计划调拨日期
	*/
	@Column(name = "PLAN_ALLOT_DATE")
	@JsonProperty("planAllotDate")
	private Date planAllotDate;
	/**
	* 实际调拨日期
	*/
	@Column(name = "ALLOT_DATE")
	@JsonProperty("allotDate")
	private Date allotDate;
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
	* 关节原因
	*/
	@Column(name = "CLOSE_REASON")
	@JsonProperty("closeReason")
	private String closeReason;
	/**
	* 是否加急
	*/
	@Column(name = "IS_URGENT")
	@JsonProperty("isUrgent")
	private String isUrgent;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 是否需要同步ERP
	*/
	@Column(name = "IS_UPLOAD_ERP")
	@JsonProperty("isUploadErp")
	private String isUploadErp;
	/**
	* 单据类型
	*/
	@Column(name = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;
	/**
	* 调入组织
	*/
	@Column(name = "DATA_AUTH_IN")
	@JsonProperty("dataAuthIn")
	private String dataAuthIn;
	/**
	* 单据来源
	*/
	@Column(name = "DOC_SOURCE")
	@JsonProperty("docSource")
	private String docSource;
	/**
	* 完成时间
	*/
	@Column(name = "FINISH_TIME")
	@JsonProperty("finishTime")
	private Date finishTime;
	/**
	* 调出组织
	*/
	@Column(name = "DATA_AUTH_OUT")
	@JsonProperty("dataAuthOut")
	private String dataAuthOut;
	/**
	* 亮灯标识
	*/
	@Column(name = "LIGHT_FLAG")
	@JsonProperty("lightFlag")
	private String lightFlag;
	/**
	* 调出库存组织
	*/
	@Column(name = "STOCK_AUTH_OUT")
	@JsonProperty("stockAuthOut")
	private String stockAuthOut;
	/**
	* 调入库存组织
	*/
	@Column(name = "STOCK_AUTH_IN")
	@JsonProperty("stockAuthIn")
	private String stockAuthIn;
	/**
	* 责任部门
	*/
	@Column(name = "DUTY_DEPT")
	@JsonProperty("dutyDept")
	private String dutyDept;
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
	* 部门费用代码
	*/
	@Column(name = "COST_CODE")
	@JsonProperty("costCode")
	private String costCode;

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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDispatchSn() {
		return this.dispatchSn;
	}

	public void setDispatchSn(String dispatchSn) {
		this.dispatchSn = dispatchSn;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}

	public String getIsBadAllot() {
		return this.isBadAllot;
	}

	public void setIsBadAllot(String isBadAllot) {
		this.isBadAllot = isBadAllot;
	}

	public Date getPlanAllotDate() {
		return this.planAllotDate;
	}

	public void setPlanAllotDate(Date planAllotDate) {
		this.planAllotDate = planAllotDate;
	}

	public Date getAllotDate() {
		return this.allotDate;
	}

	public void setAllotDate(Date allotDate) {
		this.allotDate = allotDate;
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

	public String getCloseReason() {
		return this.closeReason;
	}

	public void setCloseReason(String closeReason) {
		this.closeReason = closeReason;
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

	public String getIsUploadErp() {
		return this.isUploadErp;
	}

	public void setIsUploadErp(String isUploadErp) {
		this.isUploadErp = isUploadErp;
	}

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getDataAuthIn() {
		return this.dataAuthIn;
	}

	public void setDataAuthIn(String dataAuthIn) {
		this.dataAuthIn = dataAuthIn;
	}

	public String getDocSource() {
		return this.docSource;
	}

	public void setDocSource(String docSource) {
		this.docSource = docSource;
	}

	public Date getFinishTime() {
		return this.finishTime;
	}

	public void setFinishTime(Date finishTime) {
		this.finishTime = finishTime;
	}

	public String getDataAuthOut() {
		return this.dataAuthOut;
	}

	public void setDataAuthOut(String dataAuthOut) {
		this.dataAuthOut = dataAuthOut;
	}

	public String getLightFlag() {
		return this.lightFlag;
	}

	public void setLightFlag(String lightFlag) {
		this.lightFlag = lightFlag;
	}

	public String getStockAuthOut() {
		return this.stockAuthOut;
	}

	public void setStockAuthOut(String stockAuthOut) {
		this.stockAuthOut = stockAuthOut;
	}

	public String getStockAuthIn() {
		return this.stockAuthIn;
	}

	public void setStockAuthIn(String stockAuthIn) {
		this.stockAuthIn = stockAuthIn;
	}

	public String getDutyDept() {
		return this.dutyDept;
	}

	public void setDutyDept(String dutyDept) {
		this.dutyDept = dutyDept;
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

	public String getCostCode() {
		return this.costCode;
	}

	public void setCostCode(String costCode) {
		this.costCode = costCode;
	}


}