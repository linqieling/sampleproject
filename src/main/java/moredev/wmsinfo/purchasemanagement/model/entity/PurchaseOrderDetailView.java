package moredev.wmsinfo.purchasemanagement.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：采购明细虚拟表模型
* @author wx
* 2023-01-12
*/
@BussVirtualTable
public class PurchaseOrderDetailView   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构编码
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 采购单号
	*/
	@BussVirtualColumn(alias = "PO_DOC")
	@JsonProperty("poDoc")
	private String poDoc;
	/**
	* 项次
	*/
	@BussVirtualColumn(alias = "ITEM_SEQ")
	@JsonProperty("itemSeq")
	private BigDecimal itemSeq;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 计划数量
	*/
	@BussVirtualColumn(alias = "PLAN_NUM")
	@JsonProperty("planNum")
	private BigDecimal planNum;
	/**
	* 接收数量
	*/
	@BussVirtualColumn(alias = "RECEIVE_NUM")
	@JsonProperty("receiveNum")
	private BigDecimal receiveNum;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 供应商ID
	*/
	@BussVirtualColumn(alias = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 供应商名称
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 供应商编码
	*/
	@BussVirtualColumn(alias = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;
	/**
	* 采购单状态
	*/
	@BussVirtualColumn(alias = "DOC_STATUS")
	@JsonProperty("docStatus")
	private String docStatus;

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

	public String getPoDoc() {
		return this.poDoc;
	}

	public void setPoDoc(String poDoc) {
		this.poDoc = poDoc;
	}

	public BigDecimal getItemSeq() {
		return this.itemSeq;
	}

	public void setItemSeq(BigDecimal itemSeq) {
		this.itemSeq = itemSeq;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public BigDecimal getPlanNum() {
		return this.planNum;
	}

	public void setPlanNum(BigDecimal planNum) {
		this.planNum = planNum;
	}

	public BigDecimal getReceiveNum() {
		return this.receiveNum;
	}

	public void setReceiveNum(BigDecimal receiveNum) {
		this.receiveNum = receiveNum;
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

	public String getSupplierCode() {
		return this.supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getDeptName() {
		return this.deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}


}