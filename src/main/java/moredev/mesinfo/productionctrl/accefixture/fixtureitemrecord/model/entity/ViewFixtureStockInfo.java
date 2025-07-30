package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：制具库存信息虚拟表模型
* @author cgc-c
* 2023-08-21
*/
@BussVirtualTable
@DataVersion
public class ViewFixtureStockInfo   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER_NAME")
	@JsonProperty("createUserName")
	private String createUserName;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@BussVirtualColumn(alias = "EDIT_USER_NAME")
	@JsonProperty("editUserName")
	private String editUserName;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 制具SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 检验状态
	*/
	@BussVirtualColumn(alias = "TEST_STATUS")
	@JsonProperty("testStatus")
	private String testStatus;
	/**
	* 审核结果
	*/
	@BussVirtualColumn(alias = "AUDIT_RESULT")
	@JsonProperty("auditResult")
	private String auditResult;
	/**
	* ITEM_CODE_ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 制具料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 制具规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 制具类型编码
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 安全库存
	*/
	@BussVirtualColumn(alias = "SAFTY_STOCK")
	@JsonProperty("saftyStock")
	private BigDecimal saftyStock;
	/**
	* 制具类型
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE_NAME")
	@JsonProperty("itemTypeName")
	private String itemTypeName;
	/**
	* QCID
	*/
	@BussVirtualColumn(alias = "QCID")
	@JsonProperty("qcid")
	private String qcid;
	/**
	* 检验结果
	*/
	@BussVirtualColumn(alias = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* SUPPLIER_ID
	*/
	@BussVirtualColumn(alias = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 供应商
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* POID
	*/
	@BussVirtualColumn(alias = "POID")
	@JsonProperty("poid")
	private String poid;
	/**
	* 采购单
	*/
	@BussVirtualColumn(alias = "PO_DOC")
	@JsonProperty("poDoc")
	private String poDoc;
	/**
	* STORAGE_ID
	*/
	@BussVirtualColumn(alias = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 库位
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 入库人
	*/
	@BussVirtualColumn(alias = "INSTOCK_EMP")
	@JsonProperty("instockEmp")
	private String instockEmp;
	/**
	* 入库时间
	*/
	@BussVirtualColumn(alias = "INSTOCK_TIME")
	@JsonProperty("instockTime")
	private Date instockTime;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getCreateUserName() {
		return this.createUserName;
	}

	public void setCreateUserName(String createUserName) {
		this.createUserName = createUserName;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUserName() {
		return this.editUserName;
	}

	public void setEditUserName(String editUserName) {
		this.editUserName = editUserName;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getTestStatus() {
		return this.testStatus;
	}

	public void setTestStatus(String testStatus) {
		this.testStatus = testStatus;
	}

	public String getAuditResult() {
		return this.auditResult;
	}

	public void setAuditResult(String auditResult) {
		this.auditResult = auditResult;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public BigDecimal getSaftyStock() {
		return this.saftyStock;
	}

	public void setSaftyStock(BigDecimal saftyStock) {
		this.saftyStock = saftyStock;
	}

	public String getItemTypeName() {
		return this.itemTypeName;
	}

	public void setItemTypeName(String itemTypeName) {
		this.itemTypeName = itemTypeName;
	}

	public String getQcid() {
		return this.qcid;
	}

	public void setQcid(String qcid) {
		this.qcid = qcid;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getSupplierName() {
		return this.supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getPoid() {
		return this.poid;
	}

	public void setPoid(String poid) {
		this.poid = poid;
	}

	public String getPoDoc() {
		return this.poDoc;
	}

	public void setPoDoc(String poDoc) {
		this.poDoc = poDoc;
	}

	public String getStorageId() {
		return this.storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getInstockEmp() {
		return this.instockEmp;
	}

	public void setInstockEmp(String instockEmp) {
		this.instockEmp = instockEmp;
	}

	public Date getInstockTime() {
		return this.instockTime;
	}

	public void setInstockTime(Date instockTime) {
		this.instockTime = instockTime;
	}


}