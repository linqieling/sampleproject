package moredev.wmsinfo.wmsmanage.allot.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：调拨单物料料号列表模型
 * @author suh
 * 2024-12-05
 */
@Table("T_WMS_ALLOT_ITEM")
@DataVersion
public class WmsAllotItem implements BaseDomain {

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
	* 回传数量
	*/
	@Column(name = "UPLOAD_QTY", defaultValue = "0")
	@JsonProperty("uploadQty")
	private BigDecimal uploadQty;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 关联单号
	*/
	@Column(name = "CONNECT_NO")
	@JsonProperty("connectNo")
	private String connectNo;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 首个调拨时间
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
	* 物料行ERP回传状态，主要用在回传取数用
	*/
	@Column(name = "ERP_RETURN_STATUS")
	@JsonProperty("erpReturnStatus")
	private String erpReturnStatus;
	/**
	* 项次
	*/
	@Column(name = "ITEM_SEQ")
	@JsonProperty("itemSeq")
	private BigDecimal itemSeq;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 调拨数量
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
	* 调拨单ID
	*/
	@Column(name = "DOC_ID")
	@JsonProperty("docId")
	private String docId;
	/**
	* 物料料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 调入仓库
	*/
	@Column(name = "IN_WH_ID")
	@JsonProperty("inWhId")
	private String inWhId;
	/**
	* 调出仓库
	*/
	@Column(name = "OUT_WH_ID")
	@JsonProperty("outWhId")
	private String outWhId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 计划调拨日期
	*/
	@Column(name = "PLAN_ALLOT_DATE")
	@JsonProperty("planAllotDate")
	private Date planAllotDate;
	/**
	* erp返回向您西
	*/
	@Column(name = "ERP_RETURN_MSG")
	@JsonProperty("erpReturnMsg")
	private String erpReturnMsg;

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

	public String getConnectNo() {
		return this.connectNo;
	}

	public void setConnectNo(String connectNo) {
		this.connectNo = connectNo;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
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

	public String getErpReturnStatus() {
		return this.erpReturnStatus;
	}

	public void setErpReturnStatus(String erpReturnStatus) {
		this.erpReturnStatus = erpReturnStatus;
	}

	public BigDecimal getItemSeq() {
		return this.itemSeq;
	}

	public void setItemSeq(BigDecimal itemSeq) {
		this.itemSeq = itemSeq;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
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

	public String getDocId() {
		return this.docId;
	}

	public void setDocId(String docId) {
		this.docId = docId;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getInWhId() {
		return this.inWhId;
	}

	public void setInWhId(String inWhId) {
		this.inWhId = inWhId;
	}

	public String getOutWhId() {
		return this.outWhId;
	}

	public void setOutWhId(String outWhId) {
		this.outWhId = outWhId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public Date getPlanAllotDate() {
		return this.planAllotDate;
	}

	public void setPlanAllotDate(Date planAllotDate) {
		this.planAllotDate = planAllotDate;
	}

	public String getErpReturnMsg() {
		return this.erpReturnMsg;
	}

	public void setErpReturnMsg(String erpReturnMsg) {
		this.erpReturnMsg = erpReturnMsg;
	}


}