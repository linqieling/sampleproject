package moredev.wmsinfo.retrievalmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：出库单单据主表模型
 * @author suh
 * 2025-07-14
 */
@Table("T_WMS_OUTSTOCK_DOC")
@DataVersion
public class WmsOutstockDoc implements BaseDomain {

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
	* 计划出库日期
	*/
	@Column(name = "PLAN_OUTSTOCK_DATE")
	@JsonProperty("planOutstockDate")
	private Date planOutstockDate;
	/**
	* 关结人
	*/
	@Column(name = "CLOSE_EMP")
	@JsonProperty("closeEmp")
	private String closeEmp;
	/**
	* 关结原因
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
	* 是否同步ERP
	*/
	@Column(name = "IS_UPLOAD_ERP")
	@JsonProperty("isUploadErp")
	private String isUploadErp;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 关结时间
	*/
	@Column(name = "CLOSE_TIME")
	@JsonProperty("closeTime")
	private Date closeTime;
	/**
	* 生产车间
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 单据来源
	*/
	@Column(name = "DOC_SOURCE")
	@JsonProperty("docSource")
	private String docSource;
	/**
	* 是否放行  YN
	*/
	@Column(name = "IS_RELEASE")
	@JsonProperty("isRelease")
	private String isRelease;
	/**
	* 领料类型  PICK_DOC_TYPE
	*/
	@Column(name = "PICK_DOC_TYPE")
	@JsonProperty("pickDocType")
	private String pickDocType;
	/**
	* 领料单属性  PICK_DOC_ATTR
	*/
	@Column(name = "PICK_DOC_ATTR")
	@JsonProperty("pickDocAttr")
	private String pickDocAttr;
	/**
	* 销售发货跨组织机构
	*/
	@Column(name = "DATA_AUTH_OUT")
	@JsonProperty("dataAuthOut")
	private String dataAuthOut;
	/**
	* 采购入库单
	*/
	@Column(name = "RECEIVE_DOC")
	@JsonProperty("receiveDoc")
	private String receiveDoc;
	/**
	* 完成时间
	*/
	@Column(name = "FINISH_TIME")
	@JsonProperty("finishTime")
	private Date finishTime;
	/**
	* 出库单号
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
	* 实际出库日期
	*/
	@Column(name = "OUTSTOCK_DATE")
	@JsonProperty("outstockDate")
	private Date outstockDate;
	/**
	* 亮灯标志
	*/
	@Column(name = "LIGHT_FLAG", defaultValue = "N")
	@JsonProperty("lightFlag")
	private String lightFlag;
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
	* 收货地址
	*/
	@Column(name = "CUST_ADDRESS")
	@JsonProperty("custAddress")
	private String custAddress;
	/**
	* AGV送货地址
	*/
	@Column(name = "AGV_ADDRESS")
	@JsonProperty("agvAddress")
	private String agvAddress;
	/**
	* 部门费用代码
	*/
	@Column(name = "COST_CODE")
	@JsonProperty("costCode")
	private String costCode;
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

	public Date getPlanOutstockDate() {
		return this.planOutstockDate;
	}

	public void setPlanOutstockDate(Date planOutstockDate) {
		this.planOutstockDate = planOutstockDate;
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

	public String getIsUploadErp() {
		return this.isUploadErp;
	}

	public void setIsUploadErp(String isUploadErp) {
		this.isUploadErp = isUploadErp;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Date getCloseTime() {
		return this.closeTime;
	}

	public void setCloseTime(Date closeTime) {
		this.closeTime = closeTime;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getDocSource() {
		return this.docSource;
	}

	public void setDocSource(String docSource) {
		this.docSource = docSource;
	}

	public String getIsRelease() {
		return this.isRelease;
	}

	public void setIsRelease(String isRelease) {
		this.isRelease = isRelease;
	}

	public String getPickDocType() {
		return this.pickDocType;
	}

	public void setPickDocType(String pickDocType) {
		this.pickDocType = pickDocType;
	}

	public String getPickDocAttr() {
		return this.pickDocAttr;
	}

	public void setPickDocAttr(String pickDocAttr) {
		this.pickDocAttr = pickDocAttr;
	}

	public String getDataAuthOut() {
		return this.dataAuthOut;
	}

	public void setDataAuthOut(String dataAuthOut) {
		this.dataAuthOut = dataAuthOut;
	}

	public String getReceiveDoc() {
		return this.receiveDoc;
	}

	public void setReceiveDoc(String receiveDoc) {
		this.receiveDoc = receiveDoc;
	}

	public Date getFinishTime() {
		return this.finishTime;
	}

	public void setFinishTime(Date finishTime) {
		this.finishTime = finishTime;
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

	public Date getOutstockDate() {
		return this.outstockDate;
	}

	public void setOutstockDate(Date outstockDate) {
		this.outstockDate = outstockDate;
	}

	public String getLightFlag() {
		return this.lightFlag;
	}

	public void setLightFlag(String lightFlag) {
		this.lightFlag = lightFlag;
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

	public String getCustAddress() {
		return this.custAddress;
	}

	public void setCustAddress(String custAddress) {
		this.custAddress = custAddress;
	}

	public String getAgvAddress() {
		return this.agvAddress;
	}

	public void setAgvAddress(String agvAddress) {
		this.agvAddress = agvAddress;
	}

	public String getCostCode() {
		return this.costCode;
	}

	public void setCostCode(String costCode) {
		this.costCode = costCode;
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


}