package com.more.buss.db.wmsinfo.warehousedata;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_库存呆滞模型
* @author psp
* 2023-09-11
*/
@BussVirtualTable
@DataVersion
public class ViewWmsStockDullVo   {

	/**
	* AUTH_NAME
	*/
	@BussVirtualColumn(alias = "AUTH_NAME")
	@JsonProperty("authName")
	private String authName;
	/**
	* ITEM_SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* WH_NAME
	*/
	@BussVirtualColumn(alias = "WH_NAME")
	@JsonProperty("whName")
	private String whName;
	/**
	* WH_SN
	*/
	@BussVirtualColumn(alias = "WH_SN")
	@JsonProperty("whSn")
	private String whSn;
	/**
	* DISTRICT_NAME
	*/
	@BussVirtualColumn(alias = "DISTRICT_NAME")
	@JsonProperty("districtName")
	private String districtName;
	/**
	* DISTRICT_SN
	*/
	@BussVirtualColumn(alias = "DISTRICT_SN")
	@JsonProperty("districtSn")
	private String districtSn;
	/**
	* STORAGE_NAME
	*/
	@BussVirtualColumn(alias = "STORAGE_NAME")
	@JsonProperty("storageName")
	private String storageName;
	/**
	* STORAGE_SN
	*/
	@BussVirtualColumn(alias = "STORAGE_SN")
	@JsonProperty("storageSn")
	private String storageSn;
	/**
	* STATUS
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* QC_STATUS
	*/
	@BussVirtualColumn(alias = "QC_STATUS")
	@JsonProperty("qcStatus")
	private String qcStatus;
	/**
	* ITEM_CODE
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* ITEM_NAME
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* ITEM_ATTR
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* DULL_DAY
	*/
	@BussVirtualColumn(alias = "DULL_DAY")
	@JsonProperty("dullDay")
	private BigDecimal dullDay;
	/**
	* ITEM_QTY
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* ITEM_LOT
	*/
	@BussVirtualColumn(alias = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* ITEM_SPEC
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* SUPPLIER_NAME
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* SUPPLIER_CODE
	*/
	@BussVirtualColumn(alias = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;
	/**
	* CUSTOMER
	*/
	@BussVirtualColumn(alias = "CUSTOMER")
	@JsonProperty("customer")
	private String customer;
	/**
	* CUST_CODE
	*/
	@BussVirtualColumn(alias = "CUST_CODE")
	@JsonProperty("custCode")
	private String custCode;
	/**
	* ITEM_GENRE
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* GENRE_CODE
	*/
	@BussVirtualColumn(alias = "GENRE_CODE")
	@JsonProperty("genreCode")
	private String genreCode;
	/**
	* ITEM_TYPE
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* TYPE_CODE
	*/
	@BussVirtualColumn(alias = "TYPE_CODE")
	@JsonProperty("typeCode")
	private String typeCode;
	/**
	* ITEM_MODEL
	*/
	@BussVirtualColumn(alias = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* ABC_TYPE
	*/
	@BussVirtualColumn(alias = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* PACK_FIRST
	*/
	@BussVirtualColumn(alias = "PACK_FIRST")
	@JsonProperty("packFirst")
	private String packFirst;
	/**
	* PACK_SECOND
	*/
	@BussVirtualColumn(alias = "PACK_SECOND")
	@JsonProperty("packSecond")
	private String packSecond;
	/**
	* PACK_THIRD
	*/
	@BussVirtualColumn(alias = "PACK_THIRD")
	@JsonProperty("packThird")
	private String packThird;
	/**
	* PACK_FORTH
	*/
	@BussVirtualColumn(alias = "PACK_FORTH")
	@JsonProperty("packForth")
	private String packForth;
	/**
	* MANUFACTURER
	*/
	@BussVirtualColumn(alias = "MANUFACTURER")
	@JsonProperty("manufacturer")
	private String manufacturer;
	/**
	* IN_DOC
	*/
	@BussVirtualColumn(alias = "IN_DOC")
	@JsonProperty("inDoc")
	private String inDoc;
	/**
	* OUT_DOC
	*/
	@BussVirtualColumn(alias = "OUT_DOC")
	@JsonProperty("outDoc")
	private String outDoc;
	/**
	* LIGHT_DOC
	*/
	@BussVirtualColumn(alias = "LIGHT_DOC")
	@JsonProperty("lightDoc")
	private String lightDoc;
	/**
	* INSTOCK_TIME
	*/
	@BussVirtualColumn(alias = "INSTOCK_TIME")
	@JsonProperty("instockTime")
	private Date instockTime;
	/**
	* INSTOCK_EMP
	*/
	@BussVirtualColumn(alias = "INSTOCK_EMP")
	@JsonProperty("instockEmp")
	private String instockEmp;
	/**
	* FIRST_INSTOCK_TIME
	*/
	@BussVirtualColumn(alias = "FIRST_INSTOCK_TIME")
	@JsonProperty("firstInstockTime")
	private Date firstInstockTime;
	/**
	* PRODUCT_DATE
	*/
	@BussVirtualColumn(alias = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private Date productDate;
	/**
	* EDIT_USER
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* EDIT_TIME
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private String editTime;
	/**
	* ITEM_SN_SOURCE
	*/
	@BussVirtualColumn(alias = "ITEM_SN_SOURCE")
	@JsonProperty("itemSnSource")
	private String itemSnSource;
	/**
	* ITEM_INIT_QTY
	*/
	@BussVirtualColumn(alias = "ITEM_INIT_QTY")
	@JsonProperty("itemInitQty")
	private BigDecimal itemInitQty;

	public String getAuthName() {
		return this.authName;
	}

	public void setAuthName(String authName) {
		this.authName = authName;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getWhName() {
		return this.whName;
	}

	public void setWhName(String whName) {
		this.whName = whName;
	}

	public String getWhSn() {
		return this.whSn;
	}

	public void setWhSn(String whSn) {
		this.whSn = whSn;
	}

	public String getDistrictName() {
		return this.districtName;
	}

	public void setDistrictName(String districtName) {
		this.districtName = districtName;
	}

	public String getDistrictSn() {
		return this.districtSn;
	}

	public void setDistrictSn(String districtSn) {
		this.districtSn = districtSn;
	}

	public String getStorageName() {
		return this.storageName;
	}

	public void setStorageName(String storageName) {
		this.storageName = storageName;
	}

	public String getStorageSn() {
		return this.storageSn;
	}

	public void setStorageSn(String storageSn) {
		this.storageSn = storageSn;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getQcStatus() {
		return this.qcStatus;
	}

	public void setQcStatus(String qcStatus) {
		this.qcStatus = qcStatus;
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

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
	}

	public BigDecimal getDullDay() {
		return this.dullDay;
	}

	public void setDullDay(BigDecimal dullDay) {
		this.dullDay = dullDay;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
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

	public String getCustomer() {
		return this.customer;
	}

	public void setCustomer(String customer) {
		this.customer = customer;
	}

	public String getCustCode() {
		return this.custCode;
	}

	public void setCustCode(String custCode) {
		this.custCode = custCode;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getGenreCode() {
		return this.genreCode;
	}

	public void setGenreCode(String genreCode) {
		this.genreCode = genreCode;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getTypeCode() {
		return this.typeCode;
	}

	public void setTypeCode(String typeCode) {
		this.typeCode = typeCode;
	}

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public String getPackFirst() {
		return this.packFirst;
	}

	public void setPackFirst(String packFirst) {
		this.packFirst = packFirst;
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

	public String getPackForth() {
		return this.packForth;
	}

	public void setPackForth(String packForth) {
		this.packForth = packForth;
	}

	public String getManufacturer() {
		return this.manufacturer;
	}

	public void setManufacturer(String manufacturer) {
		this.manufacturer = manufacturer;
	}

	public String getInDoc() {
		return this.inDoc;
	}

	public void setInDoc(String inDoc) {
		this.inDoc = inDoc;
	}

	public String getOutDoc() {
		return this.outDoc;
	}

	public void setOutDoc(String outDoc) {
		this.outDoc = outDoc;
	}

	public String getLightDoc() {
		return this.lightDoc;
	}

	public void setLightDoc(String lightDoc) {
		this.lightDoc = lightDoc;
	}

	public Date getInstockTime() {
		return this.instockTime;
	}

	public void setInstockTime(Date instockTime) {
		this.instockTime = instockTime;
	}

	public String getInstockEmp() {
		return this.instockEmp;
	}

	public void setInstockEmp(String instockEmp) {
		this.instockEmp = instockEmp;
	}

	public Date getFirstInstockTime() {
		return this.firstInstockTime;
	}

	public void setFirstInstockTime(Date firstInstockTime) {
		this.firstInstockTime = firstInstockTime;
	}

	public Date getProductDate() {
		return this.productDate;
	}

	public void setProductDate(Date productDate) {
		this.productDate = productDate;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getEditTime() {
		return this.editTime;
	}

	public void setEditTime(String editTime) {
		this.editTime = editTime;
	}

	public String getItemSnSource() {
		return this.itemSnSource;
	}

	public void setItemSnSource(String itemSnSource) {
		this.itemSnSource = itemSnSource;
	}

	public BigDecimal getItemInitQty() {
		return this.itemInitQty;
	}

	public void setItemInitQty(BigDecimal itemInitQty) {
		this.itemInitQty = itemInitQty;
	}


}