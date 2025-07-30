package com.more.buss.db.wmsinfo.warehousedata;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_库存呆滞表模型
* @author cgc
* 2023-06-01
*/
@BussVirtualTable
@DataVersion
public class WmsStockDullVo   {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "AUTH_NAME")
	@JsonProperty("authName")
	private String authName;
	/**
	* 仓库
	*/
	@BussVirtualColumn(alias = "WH_NAME")
	@JsonProperty("whName")
	private String whName;
	/**
	* 库区
	*/
	@BussVirtualColumn(alias = "DISTRICT_NAME")
	@JsonProperty("districtName")
	private String districtName;
	/**
	* 库位
	*/
	@BussVirtualColumn(alias = "STORAGE_NAME")
	@JsonProperty("storageName")
	private String storageName;
	/**
	* 物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 物料SN状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 呆滞天数
	*/
	@BussVirtualColumn(alias = "DULL_DAY")
	@JsonProperty("dullDay")
	private String dullDay;
	/**
	* 品质状态
	*/
	@BussVirtualColumn(alias = "QC_STATUS")
	@JsonProperty("qcStatus")
	private String qcStatus;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料品名
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 生产分类
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* 库存数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private String itemQty;
	/**
	* 批次号
	*/
	@BussVirtualColumn(alias = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 供应商名称
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 客户
	*/
	@BussVirtualColumn(alias = "CUSTOMER")
	@JsonProperty("customer")
	private String customer;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 存货类别
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 机型
	*/
	@BussVirtualColumn(alias = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* 物料ABC类
	*/
	@BussVirtualColumn(alias = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 一级容器
	*/
	@BussVirtualColumn(alias = "PACK_FIRST")
	@JsonProperty("packFirst")
	private String packFirst;
	/**
	* 二级容器
	*/
	@BussVirtualColumn(alias = "PACK_SECOND")
	@JsonProperty("packSecond")
	private String packSecond;
	/**
	* 三级容器
	*/
	@BussVirtualColumn(alias = "PACK_THIRD")
	@JsonProperty("packThird")
	private String packThird;
	/**
	* 四级容器
	*/
	@BussVirtualColumn(alias = "PACK_FORTH")
	@JsonProperty("packForth")
	private String packForth;
	/**
	* 制造商名称
	*/
	@BussVirtualColumn(alias = "MANUFACTURER")
	@JsonProperty("manufacturer")
	private String manufacturer;
	/**
	* 入库单号
	*/
	@BussVirtualColumn(alias = "IN_DOC")
	@JsonProperty("inDoc")
	private String inDoc;
	/**
	* 出库单号
	*/
	@BussVirtualColumn(alias = "OUT_DOC")
	@JsonProperty("outDoc")
	private String outDoc;
	/**
	* 亮灯单号
	*/
	@BussVirtualColumn(alias = "LIGHT_DOC")
	@JsonProperty("lightDoc")
	private String lightDoc;
	/**
	* 入库时间
	*/
	@BussVirtualColumn(alias = "INSTOCK_TIME")
	@JsonProperty("instockTime")
	private String instockTime;
	/**
	* 入库人
	*/
	@BussVirtualColumn(alias = "INSTOCK_EMP")
	@JsonProperty("instockEmp")
	private String instockEmp;
	/**
	* 首次入库时间
	*/
	@BussVirtualColumn(alias = "FIRST_INSTOCK_TIME")
	@JsonProperty("firstInstockTime")
	private String firstInstockTime;
	/**
	* 生产时间
	*/
	@BussVirtualColumn(alias = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private String productDate;
	/**
	* 修改人
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private String editTime;
	/**
	* 物料来源
	*/
	@BussVirtualColumn(alias = "ITEM_SN_SOURCE")
	@JsonProperty("itemSnSource")
	private String itemSnSource;
	/**
	* 初始数量
	*/
	@BussVirtualColumn(alias = "ITEM_INIT_QTY")
	@JsonProperty("itemInitQty")
	private String itemInitQty;

	public String getAuthName() {
		return this.authName;
	}

	public void setAuthName(String authName) {
		this.authName = authName;
	}

	public String getWhName() {
		return this.whName;
	}

	public void setWhName(String whName) {
		this.whName = whName;
	}

	public String getDistrictName() {
		return this.districtName;
	}

	public void setDistrictName(String districtName) {
		this.districtName = districtName;
	}

	public String getStorageName() {
		return this.storageName;
	}

	public void setStorageName(String storageName) {
		this.storageName = storageName;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDullDay() {
		return this.dullDay;
	}

	public void setDullDay(String dullDay) {
		this.dullDay = dullDay;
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

	public String getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(String itemQty) {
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

	public String getCustomer() {
		return this.customer;
	}

	public void setCustomer(String customer) {
		this.customer = customer;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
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

	public String getInstockTime() {
		return this.instockTime;
	}

	public void setInstockTime(String instockTime) {
		this.instockTime = instockTime;
	}

	public String getInstockEmp() {
		return this.instockEmp;
	}

	public void setInstockEmp(String instockEmp) {
		this.instockEmp = instockEmp;
	}

	public String getFirstInstockTime() {
		return this.firstInstockTime;
	}

	public void setFirstInstockTime(String firstInstockTime) {
		this.firstInstockTime = firstInstockTime;
	}

	public String getProductDate() {
		return this.productDate;
	}

	public void setProductDate(String productDate) {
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

	public String getItemInitQty() {
		return this.itemInitQty;
	}

	public void setItemInitQty(String itemInitQty) {
		this.itemInitQty = itemInitQty;
	}


}