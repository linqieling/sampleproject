package com.more.buss.db.wms.scrap;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：仓库物料报废信息表模型
 * @author lgh
 * 2024-01-17
 */
@Table("T_WMS_SCRAP_DOC")
@DataVersion
public class ScrapDoc implements BaseDomain {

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
	* 单据号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 单据类型
	*/
	@Column(name = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;
	/**
	* 报废类型
	*/
	@Column(name = "SCRAP_TYPE")
	@JsonProperty("scrapType")
	private String scrapType;
	/**
	* 仓库编码
	*/
	@Column(name = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	/**
	* 报废原因
	*/
	@Column(name = "SCRAP_REASON")
	@JsonProperty("scrapReason")
	private String scrapReason;
	/**
	* 审核人
	*/
	@Column(name = "AUDIT_EMP")
	@JsonProperty("auditEmp")
	private String auditEmp;
	/**
	* 审核时间
	*/
	@Column(name = "AUDIT_TIME")
	@JsonProperty("auditTime")
	private Date auditTime;
	/**
	* 审核批注
	*/
	@Column(name = "AUDIT_MEMO")
	@JsonProperty("auditMemo")
	private String auditMemo;
	/**
	* 责任人
	*/
	@Column(name = "DUTY_EMP")
	@JsonProperty("dutyEmp")
	private String dutyEmp;
	/**
	* 责任部门
	*/
	@Column(name = "DUTY_DEPT")
	@JsonProperty("dutyDept")
	private String dutyDept;
	/**
	* 单据状态
	*/
	@Column(name = "DOC_STATUS")
	@JsonProperty("docStatus")
	private String docStatus;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 流程实例ID
	*/
	@Column(name = "PROCESS_ID")
	@JsonProperty("processId")
	private String processId;
	/**
	* 库存组织
	*/
	@Column(name = "STOCK_AUTH")
	@JsonProperty("stockAuth")
	private String stockAuth;
	/**
	* 仓库ID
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
	* 总报废数量
	*/
	@BussVirtualColumn(alias = "SCRAP_QTY_SUM")
	@JsonProperty("scrapQtySum")
	private BigDecimal scrapQtySum;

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

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getScrapType() {
		return this.scrapType;
	}

	public void setScrapType(String scrapType) {
		this.scrapType = scrapType;
	}

	public String getWhCode() {
		return this.whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public String getScrapReason() {
		return this.scrapReason;
	}

	public void setScrapReason(String scrapReason) {
		this.scrapReason = scrapReason;
	}

	public String getAuditEmp() {
		return this.auditEmp;
	}

	public void setAuditEmp(String auditEmp) {
		this.auditEmp = auditEmp;
	}

	public Date getAuditTime() {
		return this.auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public String getAuditMemo() {
		return this.auditMemo;
	}

	public void setAuditMemo(String auditMemo) {
		this.auditMemo = auditMemo;
	}

	public String getDutyEmp() {
		return this.dutyEmp;
	}

	public void setDutyEmp(String dutyEmp) {
		this.dutyEmp = dutyEmp;
	}

	public String getDutyDept() {
		return this.dutyDept;
	}

	public void setDutyDept(String dutyDept) {
		this.dutyDept = dutyDept;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getProcessId() {
		return this.processId;
	}

	public void setProcessId(String processId) {
		this.processId = processId;
	}

	public String getStockAuth() {
		return this.stockAuth;
	}

	public void setStockAuth(String stockAuth) {
		this.stockAuth = stockAuth;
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

	public BigDecimal getScrapQtySum() {
		return this.scrapQtySum;
	}

	public void setScrapQtySum(BigDecimal scrapQtySum) {
		this.scrapQtySum = scrapQtySum;
	}


}