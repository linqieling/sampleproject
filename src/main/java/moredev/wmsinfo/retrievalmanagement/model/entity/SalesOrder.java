package moredev.wmsinfo.retrievalmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：销售订单表模型
 * @author lql
 * 2025-11-25
 */
@Table("T_SALES_ORDER")
@DataVersion
public class SalesOrder implements BaseDomain {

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
	* 到货时间
	*/
	@Column(name = "ARRIVAL_TIME")
	@JsonProperty("arrivalTime")
	private Date arrivalTime;
	/**
	* 关结人
	*/
	@Column(name = "CLOSE_MAN")
	@JsonProperty("closeMan")
	private String closeMan;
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
	* 云标签同步标识
	*/
	@Column(name = "IS_SYNC_ML")
	@JsonProperty("isSyncMl")
	private String isSyncMl;
	/**
	* 最后同步时间
	*/
	@Column(name = "LAST_SYNC_TIME")
	@JsonProperty("lastSyncTime")
	private Date lastSyncTime;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 开单人
	*/
	@Column(name = "OPEN_MAN")
	@JsonProperty("openMan")
	private String openMan;
	/**
	* 开单时间
	*/
	@Column(name = "OPEN_TIME")
	@JsonProperty("openTime")
	private Date openTime;
	/**
	* 销售单号
	*/
	@Column(name = "SALES_DOC")
	@JsonProperty("salesDoc")
	private String salesDoc;
	/**
	* 单据状态
	*/
	@Column(name = "STATUS", defaultValue = "1")
	@JsonProperty("status")
	private String status;
	/**
	* 客户ID
	*/
	@Column(name = "CUSTOMER_ID")
	@JsonProperty("customerId")
	private String customerId;
	/**
	* 收发类型
	*/
	@Column(name = "DISPATCH_SN")
	@JsonProperty("dispatchSn")
	private String dispatchSn;
	/**
	* 单据类型
	*/
	@Column(name = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;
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
	* ERP销售部门编码
	*/
	@Column(name = "ERP_DEPT_CODE")
	@JsonProperty("erpDeptCode")
	private String erpDeptCode;
	/**
	* ERP销售员ID
	*/
	@Column(name = "ERP_SALESPERSON_ID")
	@JsonProperty("erpSalespersonId")
	private String erpSalespersonId;
	/**
	* 价税合计
	*/
	@Column(name = "FBILLALLAMOUNT")
	@JsonProperty("fbillallamount")
	private BigDecimal fbillallamount;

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

	public Date getArrivalTime() {
		return this.arrivalTime;
	}

	public void setArrivalTime(Date arrivalTime) {
		this.arrivalTime = arrivalTime;
	}

	public String getCloseMan() {
		return this.closeMan;
	}

	public void setCloseMan(String closeMan) {
		this.closeMan = closeMan;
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

	public String getIsSyncMl() {
		return this.isSyncMl;
	}

	public void setIsSyncMl(String isSyncMl) {
		this.isSyncMl = isSyncMl;
	}

	public Date getLastSyncTime() {
		return this.lastSyncTime;
	}

	public void setLastSyncTime(Date lastSyncTime) {
		this.lastSyncTime = lastSyncTime;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getOpenMan() {
		return this.openMan;
	}

	public void setOpenMan(String openMan) {
		this.openMan = openMan;
	}

	public Date getOpenTime() {
		return this.openTime;
	}

	public void setOpenTime(Date openTime) {
		this.openTime = openTime;
	}

	public String getSalesDoc() {
		return this.salesDoc;
	}

	public void setSalesDoc(String salesDoc) {
		this.salesDoc = salesDoc;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCustomerId() {
		return this.customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getDispatchSn() {
		return this.dispatchSn;
	}

	public void setDispatchSn(String dispatchSn) {
		this.dispatchSn = dispatchSn;
	}

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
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

	public String getErpDeptCode() {
		return this.erpDeptCode;
	}

	public void setErpDeptCode(String erpDeptCode) {
		this.erpDeptCode = erpDeptCode;
	}

	public String getErpSalespersonId() {
		return this.erpSalespersonId;
	}

	public void setErpSalespersonId(String erpSalespersonId) {
		this.erpSalespersonId = erpSalespersonId;
	}

	public BigDecimal getFbillallamount() {
		return this.fbillallamount;
	}

	public void setFbillallamount(BigDecimal fbillallamount) {
		this.fbillallamount = fbillallamount;
	}


}