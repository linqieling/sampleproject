package com.more.buss.db.stockmateria;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.lang.Long;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_库存物料模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class WmsStock   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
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
	private Date editTime;
	/**
	* 组织机构id
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 检验时间
	*/
	@BussVirtualColumn(alias = "INSPECT_TIME")
	@JsonProperty("inspectTime")
	private Date inspectTime;
	/**
	* 入库操作人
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
	/**
	* 保质期
	*/
	@BussVirtualColumn(alias = "INVALID_DATE")
	@JsonProperty("invalidDate")
	private Date invalidDate;
	/**
	* 入库单号
	*/
	@BussVirtualColumn(alias = "IN_DOC")
	@JsonProperty("inDoc")
	private String inDoc;
	/**
	* 是否冻结
	*/
	@BussVirtualColumn(alias = "IS_FREEZE")
	@JsonProperty("isFreeze")
	private String isFreeze;
	/**
	* 是否检验
	*/
	@BussVirtualColumn(alias = "IS_INSPECT")
	@JsonProperty("isInspect")
	private String isInspect;
	/**
	* 是否退料
	*/
	@BussVirtualColumn(alias = "IS_RETURN")
	@JsonProperty("isReturn")
	private String isReturn;
	/**
	* 是否报废
	*/
	@BussVirtualColumn(alias = "IS_SCRAP")
	@JsonProperty("isScrap")
	private String isScrap;
	/**
	* 批次号
	*/
	@BussVirtualColumn(alias = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 亮灯标识
	*/
	@BussVirtualColumn(alias = "LIGHT_STATUS")
	@JsonProperty("lightStatus")
	private String lightStatus;
	/**
	* 库存数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 亮灯单号
	*/
	@BussVirtualColumn(alias = "LIGHT_DOC")
	@JsonProperty("lightDoc")
	private String lightDoc;
	/**
	* 制造商名称
	*/
	@BussVirtualColumn(alias = "MANUFACTURER")
	@JsonProperty("manufacturer")
	private String manufacturer;
	/**
	* 备注
	*/
	@BussVirtualColumn(alias = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 出库单号
	*/
	@BussVirtualColumn(alias = "OUT_DOC")
	@JsonProperty("outDoc")
	private String outDoc;
	/**
	* 容器SN
	*/
	@BussVirtualColumn(alias = "PACK_FIRST")
	@JsonProperty("packFirst")
	private String packFirst;
	/**
	* 四级容器
	*/
	@BussVirtualColumn(alias = "PACK_FORTH")
	@JsonProperty("packForth")
	private String packForth;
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
	* 生产日期
	*/
	@BussVirtualColumn(alias = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private Date productDate;
	/**
	* 品质状态 数据字典 QC_STATUS
	*/
	@BussVirtualColumn(alias = "QC_STATUS")
	@JsonProperty("qcStatus")
	private String qcStatus;
	/**
	* 物料SN状态 数据字典ITEM_SN_STATUS
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* STOCK_AUTH
	*/
	@BussVirtualColumn(alias = "STOCK_AUTH")
	@JsonProperty("stockAuth")
	private String stockAuth;
	/**
	* STORAGE_TIME
	*/
	@BussVirtualColumn(alias = "STORAGE_TIME")
	@JsonProperty("storageTime")
	private Date storageTime;
	/**
	* CONSIGNOR
	*/
	@BussVirtualColumn(alias = "CONSIGNOR")
	@JsonProperty("consignor")
	private String consignor;
	/**
	* CUST_ID
	*/
	@BussVirtualColumn(alias = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* SUPPLIER_ID
	*/
	@BussVirtualColumn(alias = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* WH_ID
	*/
	@BussVirtualColumn(alias = "WH_ID")
	@JsonProperty("whId")
	private String whId;
	/**
	* ITEM_CODE_ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* DISTRICT_ID
	*/
	@BussVirtualColumn(alias = "DISTRICT_ID")
	@JsonProperty("districtId")
	private String districtId;
	/**
	* STORAGE_ID
	*/
	@BussVirtualColumn(alias = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 存货类别
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 生产分类
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* 09码
	*/
	@BussVirtualColumn(alias = "SN09_CODE")
	@JsonProperty("sn09Code")
	private String sn09Code;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料ABC类
	*/
	@BussVirtualColumn(alias = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* DATA_VERSION
	*/
	@BussVirtualColumn(alias = "DATA_VERSION")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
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

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public Date getInspectTime() {
		return this.inspectTime;
	}

	public void setInspectTime(Date inspectTime) {
		this.inspectTime = inspectTime;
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

	public Date getInvalidDate() {
		return this.invalidDate;
	}

	public void setInvalidDate(Date invalidDate) {
		this.invalidDate = invalidDate;
	}

	public String getInDoc() {
		return this.inDoc;
	}

	public void setInDoc(String inDoc) {
		this.inDoc = inDoc;
	}

	public String getIsFreeze() {
		return this.isFreeze;
	}

	public void setIsFreeze(String isFreeze) {
		this.isFreeze = isFreeze;
	}

	public String getIsInspect() {
		return this.isInspect;
	}

	public void setIsInspect(String isInspect) {
		this.isInspect = isInspect;
	}

	public String getIsReturn() {
		return this.isReturn;
	}

	public void setIsReturn(String isReturn) {
		this.isReturn = isReturn;
	}

	public String getIsScrap() {
		return this.isScrap;
	}

	public void setIsScrap(String isScrap) {
		this.isScrap = isScrap;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public String getLightStatus() {
		return this.lightStatus;
	}

	public void setLightStatus(String lightStatus) {
		this.lightStatus = lightStatus;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getLightDoc() {
		return this.lightDoc;
	}

	public void setLightDoc(String lightDoc) {
		this.lightDoc = lightDoc;
	}

	public String getManufacturer() {
		return this.manufacturer;
	}

	public void setManufacturer(String manufacturer) {
		this.manufacturer = manufacturer;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getOutDoc() {
		return this.outDoc;
	}

	public void setOutDoc(String outDoc) {
		this.outDoc = outDoc;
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

	public Date getProductDate() {
		return this.productDate;
	}

	public void setProductDate(Date productDate) {
		this.productDate = productDate;
	}

	public String getQcStatus() {
		return this.qcStatus;
	}

	public void setQcStatus(String qcStatus) {
		this.qcStatus = qcStatus;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getStockAuth() {
		return this.stockAuth;
	}

	public void setStockAuth(String stockAuth) {
		this.stockAuth = stockAuth;
	}

	public Date getStorageTime() {
		return this.storageTime;
	}

	public void setStorageTime(Date storageTime) {
		this.storageTime = storageTime;
	}

	public String getConsignor() {
		return this.consignor;
	}

	public void setConsignor(String consignor) {
		this.consignor = consignor;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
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

	public String getDistrictId() {
		return this.districtId;
	}

	public void setDistrictId(String districtId) {
		this.districtId = districtId;
	}

	public String getStorageId() {
		return this.storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
	}

	public String getSn09Code() {
		return this.sn09Code;
	}

	public void setSn09Code(String sn09Code) {
		this.sn09Code = sn09Code;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}