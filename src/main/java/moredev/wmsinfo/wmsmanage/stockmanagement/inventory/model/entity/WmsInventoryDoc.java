package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：盘点单信息主表模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WMS_INVENTORY_DOC")
@DataVersion
public class WmsInventoryDoc implements BaseDomain {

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
	* 盘点单号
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
	* 单据状态  数据字典INV_DOC_STATUS
	*/
	@Column(name = "INV_DOC_STATUS")
	@JsonProperty("invDocStatus")
	private String invDocStatus;
	/**
	* 单据创建方式  数据字典DOC_CREATE_TYPE
	*/
	@Column(name = "DOC_CREATE_TYPE")
	@JsonProperty("docCreateType")
	private String docCreateType;
	/**
	* 盘点方式  数据字典INV_WAY
	*/
	@Column(name = "INV_WAY")
	@JsonProperty("invWay")
	private String invWay;
	/**
	* 盘点范围  数据字典INV_RANGE
	*/
	@Column(name = "INV_RANGE")
	@JsonProperty("invRange")
	private String invRange;
	/**
	* 盘点模式  数据字典INV_MODE
	*/
	@Column(name = "INV_MODE")
	@JsonProperty("invMode")
	private String invMode;
	/**
	* 盘点方案ID
	*/
	@Column(name = "TACHTICS_ID")
	@JsonProperty("tachticsId")
	private String tachticsId;
	/**
	* 盘点方案UUID
	*/
	@Column(name = "TACHTICS_UUID")
	@JsonProperty("tachticsUuid")
	private String tachticsUuid;
	/**
	* 盘点日期
	*/
	@Column(name = "INV_DATE")
	@JsonProperty("invDate")
	private Date invDate;
	/**
	* 审核人
	*/
	@Column(name = "AUDIT_EMP")
	@JsonProperty("auditEmp")
	private String auditEmp;
	/**
	* 审核日期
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
	* 关结原因
	*/
	@Column(name = "CLOSE_RESON")
	@JsonProperty("closeReson")
	private String closeReson;
	/**
	* 是否加急  Y/N
	*/
	@Column(name = "IS_URGENT")
	@JsonProperty("isUrgent")
	private String isUrgent;
	/**
	* 备注99
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 是否需要同步ERP  Y/N
	*/
	@Column(name = "IS_UPLOAD_ERP")
	@JsonProperty("isUploadErp")
	private String isUploadErp;
	/**
	* 流程实例ID
	*/
	@Column(name = "PROCESS_ID")
	@JsonProperty("processId")
	private String processId;
	/**
	* 亮灯标志
	*/
	@Column(name = "LIGHT_FLAG")
	@JsonProperty("lightFlag")
	private String lightFlag;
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

	public String getInvDocStatus() {
		return this.invDocStatus;
	}

	public void setInvDocStatus(String invDocStatus) {
		this.invDocStatus = invDocStatus;
	}

	public String getDocCreateType() {
		return this.docCreateType;
	}

	public void setDocCreateType(String docCreateType) {
		this.docCreateType = docCreateType;
	}

	public String getInvWay() {
		return this.invWay;
	}

	public void setInvWay(String invWay) {
		this.invWay = invWay;
	}

	public String getInvRange() {
		return this.invRange;
	}

	public void setInvRange(String invRange) {
		this.invRange = invRange;
	}

	public String getInvMode() {
		return this.invMode;
	}

	public void setInvMode(String invMode) {
		this.invMode = invMode;
	}

	public String getTachticsId() {
		return this.tachticsId;
	}

	public void setTachticsId(String tachticsId) {
		this.tachticsId = tachticsId;
	}

	public String getTachticsUuid() {
		return this.tachticsUuid;
	}

	public void setTachticsUuid(String tachticsUuid) {
		this.tachticsUuid = tachticsUuid;
	}

	public Date getInvDate() {
		return this.invDate;
	}

	public void setInvDate(Date invDate) {
		this.invDate = invDate;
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

	public String getCloseReson() {
		return this.closeReson;
	}

	public void setCloseReson(String closeReson) {
		this.closeReson = closeReson;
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

	public String getProcessId() {
		return this.processId;
	}

	public void setProcessId(String processId) {
		this.processId = processId;
	}

	public String getLightFlag() {
		return this.lightFlag;
	}

	public void setLightFlag(String lightFlag) {
		this.lightFlag = lightFlag;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}