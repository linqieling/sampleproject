package com.more.buss.db.wmsinfo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：wmsInventoryDetals模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_WMS_INVENTORY_DETAILS")
@DataVersion
public class WmsInventoryDetails implements BaseDomain {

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
	* 库区
	*/
	@Column(name = "DISTRICT_CODE")
	@JsonProperty("districtCode")
	private String districtCode;
	/**
	* 盘点单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* ERP消息
	*/
	@Column(name = "ERP_MSG")
	@JsonProperty("erpMsg")
	private String erpMsg;
	/**
	* ERP回传失败重次数
	*/
	@Column(name = "ERP_RETRY_TIMES")
	@JsonProperty("erpRetryTimes")
	private BigDecimal erpRetryTimes;
	/**
	* ERP状态
	*/
	@Column(name = "ERP_STATUS")
	@JsonProperty("erpStatus")
	private String erpStatus;
	/**
	* ERP_TIME
	*/
	@Column(name = "ERP_TIME")
	@JsonProperty("erpTime")
	private Date erpTime;
	/**
	* 盘点人
	*/
	@Column(name = "INV_EMP")
	@JsonProperty("invEmp")
	private String invEmp;
	/**
	* 盘点数量
	*/
	@Column(name = "INV_QTY")
	@JsonProperty("invQty")
	private BigDecimal invQty;
	/**
	* 盘点结果
	*/
	@Column(name = "INV_RESULT")
	@JsonProperty("invResult")
	private String invResult;
	/**
	* 盘点状态
	*/
	@Column(name = "INV_STATUS")
	@JsonProperty("invStatus")
	private String invStatus;
	/**
	* 盘点时间
	*/
	@Column(name = "INV_TIME")
	@JsonProperty("invTime")
	private Date invTime;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料详情ID
	*/
	@Column(name = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* 物料批次
	*/
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 一级容器
	*/
	@Column(name = "PACK_FIRST")
	@JsonProperty("packFirst")
	private String packFirst;
	/**
	* 四级容器
	*/
	@Column(name = "PACK_FORTH")
	@JsonProperty("packForth")
	private String packForth;
	/**
	* 二级容器
	*/
	@Column(name = "PACK_SECOND")
	@JsonProperty("packSecond")
	private String packSecond;
	/**
	* 三级容器
	*/
	@Column(name = "PACK_THIRD")
	@JsonProperty("packThird")
	private String packThird;
	/**
	* 盈亏数量
	*/
	@Column(name = "PROFIT_QTY")
	@JsonProperty("profitQty")
	private BigDecimal profitQty;
	/**
	* 库存数量
	*/
	@Column(name = "STOCK_QTY")
	@JsonProperty("stockQty")
	private BigDecimal stockQty;
	/**
	* 库位
	*/
	@Column(name = "STORAGE_CODE")
	@JsonProperty("storageCode")
	private String storageCode;
	/**
	* 仓库
	*/
	@Column(name = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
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

	public String getDistrictCode() {
		return this.districtCode;
	}

	public void setDistrictCode(String districtCode) {
		this.districtCode = districtCode;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getErpMsg() {
		return this.erpMsg;
	}

	public void setErpMsg(String erpMsg) {
		this.erpMsg = erpMsg;
	}

	public BigDecimal getErpRetryTimes() {
		return this.erpRetryTimes;
	}

	public void setErpRetryTimes(BigDecimal erpRetryTimes) {
		this.erpRetryTimes = erpRetryTimes;
	}

	public String getErpStatus() {
		return this.erpStatus;
	}

	public void setErpStatus(String erpStatus) {
		this.erpStatus = erpStatus;
	}

	public Date getErpTime() {
		return this.erpTime;
	}

	public void setErpTime(Date erpTime) {
		this.erpTime = erpTime;
	}

	public String getInvEmp() {
		return this.invEmp;
	}

	public void setInvEmp(String invEmp) {
		this.invEmp = invEmp;
	}

	public BigDecimal getInvQty() {
		return this.invQty;
	}

	public void setInvQty(BigDecimal invQty) {
		this.invQty = invQty;
	}

	public String getInvResult() {
		return this.invResult;
	}

	public void setInvResult(String invResult) {
		this.invResult = invResult;
	}

	public String getInvStatus() {
		return this.invStatus;
	}

	public void setInvStatus(String invStatus) {
		this.invStatus = invStatus;
	}

	public Date getInvTime() {
		return this.invTime;
	}

	public void setInvTime(Date invTime) {
		this.invTime = invTime;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getPackFirst() {
		return this.packFirst;
	}

	public void setPackFirst(String packFirst) {
		this.packFirst = packFirst;
	}

	public String getPackForth() {
		return this.packForth;
	}

	public void setPackForth(String packForth) {
		this.packForth = packForth;
	}

	public String getPackSecond() {
		return this.packSecond;
	}

	public void setPackSecond(String packSecond) {
		this.packSecond = packSecond;
	}

	public String getPackThird() {
		return this.packThird;
	}

	public void setPackThird(String packThird) {
		this.packThird = packThird;
	}

	public BigDecimal getProfitQty() {
		return this.profitQty;
	}

	public void setProfitQty(BigDecimal profitQty) {
		this.profitQty = profitQty;
	}

	public BigDecimal getStockQty() {
		return this.stockQty;
	}

	public void setStockQty(BigDecimal stockQty) {
		this.stockQty = stockQty;
	}

	public String getStorageCode() {
		return this.storageCode;
	}

	public void setStorageCode(String storageCode) {
		this.storageCode = storageCode;
	}

	public String getWhCode() {
		return this.whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}