package moredev.devicemanagementsystem.sparesmanagement.sparerecord.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.lang.Long;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_备件盘点_备件明细模型
* @author nyj
* 2023-03-29
*/
@Table("T_SPARE_DETAIL")
@DataVersion
public class SpareDetail   implements BaseDomain  {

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
	@Column(name = "CREATE_TIME")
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
	@Column(name = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 盘点编号
	*/
	@Column(name = "INVENTORY_ID")
	@JsonProperty("inventoryId")
	private String inventoryId;
	/**
	* 盘点数量
	*/
	@Column(name = "INVENTORY_NUM")
	@JsonProperty("inventoryNum")
	private String inventoryNum;
	/**
	* 盘点人
	*/
	@Column(name = "INVENTORY_PEOPLE")
	@JsonProperty("inventoryPeople")
	private String inventoryPeople;
	/**
	* 盘点时间
	*/
	@Column(name = "INVENTORY_TIME")
	@JsonProperty("inventoryTime")
	private Date inventoryTime;
	/**
	* 盈亏数量
	*/
	@Column(name = "PROFIT_LOSS")
	@JsonProperty("profitLoss")
	private String profitLoss;
	/**
	* 备件规格
	*/
	@Column(name = "SPARE_CLASS")
	@JsonProperty("spareClass")
	private String spareClass;
	/**
	* 备件料号
	*/
	@Column(name = "SPARE_CODE")
	@JsonProperty("spareCode")
	private String spareCode;
	/**
	* 备件名称
	*/
	@Column(name = "SPARE_NAME")
	@JsonProperty("spareName")
	private String spareName;
	/**
	* 备件编号
	*/
	@Column(name = "SPARE_SN")
	@JsonProperty("spareSn")
	private String spareSn;
	/**
	* 盘点状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 库区
	*/
	@Column(name = "STOCK_AREA")
	@JsonProperty("stockArea")
	private String stockArea;
	/**
	* 库位
	*/
	@Column(name = "STOCK_SN")
	@JsonProperty("stockSn")
	private String stockSn;
	/**
	* 库存数量
	*/
	@Column(name = "STOCK_SUM")
	@JsonProperty("stockSum")
	private String stockSum;
	/**
	* 供应商
	*/
	@Column(name = "SUPPLIER")
	@JsonProperty("supplier")
	private String supplier;
	/**
	* 仓库
	*/
	@Column(name = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	/**
	* 供应商名称
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 备件ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;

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

	public String getInventoryId() {
		return this.inventoryId;
	}

	public void setInventoryId(String inventoryId) {
		this.inventoryId = inventoryId;
	}

	public String getInventoryNum() {
		return this.inventoryNum;
	}

	public void setInventoryNum(String inventoryNum) {
		this.inventoryNum = inventoryNum;
	}

	public String getInventoryPeople() {
		return this.inventoryPeople;
	}

	public void setInventoryPeople(String inventoryPeople) {
		this.inventoryPeople = inventoryPeople;
	}

	public Date getInventoryTime() {
		return this.inventoryTime;
	}

	public void setInventoryTime(Date inventoryTime) {
		this.inventoryTime = inventoryTime;
	}

	public String getProfitLoss() {
		return this.profitLoss;
	}

	public void setProfitLoss(String profitLoss) {
		this.profitLoss = profitLoss;
	}

	public String getSpareClass() {
		return this.spareClass;
	}

	public void setSpareClass(String spareClass) {
		this.spareClass = spareClass;
	}

	public String getSpareCode() {
		return this.spareCode;
	}

	public void setSpareCode(String spareCode) {
		this.spareCode = spareCode;
	}

	public String getSpareName() {
		return this.spareName;
	}

	public void setSpareName(String spareName) {
		this.spareName = spareName;
	}

	public String getSpareSn() {
		return this.spareSn;
	}

	public void setSpareSn(String spareSn) {
		this.spareSn = spareSn;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getStockArea() {
		return this.stockArea;
	}

	public void setStockArea(String stockArea) {
		this.stockArea = stockArea;
	}

	public String getStockSn() {
		return this.stockSn;
	}

	public void setStockSn(String stockSn) {
		this.stockSn = stockSn;
	}

	public String getStockSum() {
		return this.stockSum;
	}

	public void setStockSum(String stockSum) {
		this.stockSum = stockSum;
	}

	public String getSupplier() {
		return this.supplier;
	}

	public void setSupplier(String supplier) {
		this.supplier = supplier;
	}

	public String getWhCode() {
		return this.whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public String getSupplierName() {
		return this.supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}


}