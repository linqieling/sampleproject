package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：盘点单信息物料详情表模型
 * @author suh
 * 2024-12-06
 */
@Table("T_WMS_INVENTORY_ITEM")
@DataVersion
public class WmsInventoryItem implements BaseDomain {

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
	* 库存数量
	*/
	@Column(name = "STOCK_QTY")
	@JsonProperty("stockQty")
	private BigDecimal stockQty;
	/**
	* 盘点数量
	*/
	@Column(name = "INV_QTY")
	@JsonProperty("invQty")
	private BigDecimal invQty;
	/**
	* 盈亏数量
	*/
	@Column(name = "PROFIT_QTY")
	@JsonProperty("profitQty")
	private BigDecimal profitQty;
	/**
	* 回传数量
	*/
	@Column(name = "UPLOAD_QTY", defaultValue = "0")
	@JsonProperty("uploadQty")
	private BigDecimal uploadQty;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 物料状态
	*/
	@Column(name = "ITEM_STATUS")
	@JsonProperty("itemStatus")
	private String itemStatus;
	/**
	* 盘点单ID
	*/
	@Column(name = "DOC_ID")
	@JsonProperty("docId")
	private String docId;
	/**
	* 仓库ID
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* ERP返回状态
	*/
	@Column(name = "ERP_RETURN_STATUS")
	@JsonProperty("erpReturnStatus")
	private String erpReturnStatus;
	/**
	* ERP返回信息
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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public BigDecimal getStockQty() {
		return this.stockQty;
	}

	public void setStockQty(BigDecimal stockQty) {
		this.stockQty = stockQty;
	}

	public BigDecimal getInvQty() {
		return this.invQty;
	}

	public void setInvQty(BigDecimal invQty) {
		this.invQty = invQty;
	}

	public BigDecimal getProfitQty() {
		return this.profitQty;
	}

	public void setProfitQty(BigDecimal profitQty) {
		this.profitQty = profitQty;
	}

	public BigDecimal getUploadQty() {
		return this.uploadQty;
	}

	public void setUploadQty(BigDecimal uploadQty) {
		this.uploadQty = uploadQty;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getItemStatus() {
		return this.itemStatus;
	}

	public void setItemStatus(String itemStatus) {
		this.itemStatus = itemStatus;
	}

	public String getDocId() {
		return this.docId;
	}

	public void setDocId(String docId) {
		this.docId = docId;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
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


}