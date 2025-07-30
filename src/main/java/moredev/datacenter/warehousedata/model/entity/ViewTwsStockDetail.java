package moredev.datacenter.warehousedata.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_库存物料信息模型
 * @author wy
 * 2024-04-07
 */
@BussVirtualTable
@DataVersion
public class ViewTwsStockDetail {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 部门ID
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
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* 保质期
	*/
	@BussVirtualColumn(alias = "INVALID_DATE")
	@JsonProperty("invalidDate")
	private Date invalidDate;
	/**
	* 是否过期
	*/
	@BussVirtualColumn(alias = "IS_EXPIRED")
	@JsonProperty("isExpired")
	private String isExpired;
	/**
	* 机型
	*/
	@BussVirtualColumn(alias = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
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
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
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
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 生产分类1
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR1")
	@JsonProperty("itemAttr1")
	private String itemAttr1;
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
	private BigDecimal itemQty;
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
	* 供应商编码
	*/
	@BussVirtualColumn(alias = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;
	/**
	* 供应商名称
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 客户名称
	*/
	@BussVirtualColumn(alias = "CUST_NAME")
	@JsonProperty("custName")
	private String custName;
	/**
	* 客户编码
	*/
	@BussVirtualColumn(alias = "CUST_CODE")
	@JsonProperty("custCode")
	private String custCode;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 物料分组1
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE1")
	@JsonProperty("itemGenre1")
	private String itemGenre1;
	/**
	* 存货类别1
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE1")
	@JsonProperty("itemType1")
	private String itemType1;
	/**
	* 存货类别
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 物料ABC类
	*/
	@BussVirtualColumn(alias = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 物料ABC类1
	*/
	@BussVirtualColumn(alias = "ABC_TYPE1")
	@JsonProperty("abcType1")
	private String abcType1;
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
	private Date instockTime;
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
	private Date firstInstockTime;
	/**
	* 生产时间
	*/
	@BussVirtualColumn(alias = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private Date productDate;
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
	* 物料SN来源
	*/
	@BussVirtualColumn(alias = "ITEM_SN_SOURCE")
	@JsonProperty("itemSnSource")
	private String itemSnSource;
	/**
	* 初始数量
	*/
	@BussVirtualColumn(alias = "ITEM_INIT_QTY")
	@JsonProperty("itemInitQty")
	private BigDecimal itemInitQty;
	/**
	* 冻结标识
	*/
	@BussVirtualColumn(alias = "IS_FREEZE")
	@JsonProperty("isFreeze")
	private String isFreeze;
	/**
	* 亮灯标识
	*/
	@BussVirtualColumn(alias = "LIGHT_STATUS")
	@JsonProperty("lightStatus")
	private String lightStatus;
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
	* 仓库id
	*/
	@BussVirtualColumn(alias = "WH_ID")
	@JsonProperty("whId")
	private String whId;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 汇总方式
	*/
	@BussVirtualColumn(alias = "SUMMARY_METHOD")
	@JsonProperty("summaryMethod")
	private String summaryMethod;
	/**
	* 复检次数上限
	*/
	@BussVirtualColumn(alias = "TIMES")
	@JsonProperty("times")
	private BigDecimal times;
	/**
	* 实际复检次数
	*/
	@BussVirtualColumn(alias = "RECHECK_TIMES")
	@JsonProperty("recheckTimes")
	private BigDecimal recheckTimes;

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

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Date getInvalidDate() {
		return this.invalidDate;
	}

	public void setInvalidDate(Date invalidDate) {
		this.invalidDate = invalidDate;
	}

	public String getIsExpired() {
		return this.isExpired;
	}

	public void setIsExpired(String isExpired) {
		this.isExpired = isExpired;
	}

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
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

	public String getItemAttr1() {
		return this.itemAttr1;
	}

	public void setItemAttr1(String itemAttr1) {
		this.itemAttr1 = itemAttr1;
	}

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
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

	public String getSupplierCode() {
		return this.supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getSupplierName() {
		return this.supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getCustName() {
		return this.custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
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

	public String getItemGenre1() {
		return this.itemGenre1;
	}

	public void setItemGenre1(String itemGenre1) {
		this.itemGenre1 = itemGenre1;
	}

	public String getItemType1() {
		return this.itemType1;
	}

	public void setItemType1(String itemType1) {
		this.itemType1 = itemType1;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public String getAbcType1() {
		return this.abcType1;
	}

	public void setAbcType1(String abcType1) {
		this.abcType1 = abcType1;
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

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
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

	public String getIsFreeze() {
		return this.isFreeze;
	}

	public void setIsFreeze(String isFreeze) {
		this.isFreeze = isFreeze;
	}

	public String getLightStatus() {
		return this.lightStatus;
	}

	public void setLightStatus(String lightStatus) {
		this.lightStatus = lightStatus;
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

	public String getSummaryMethod() {
		return this.summaryMethod;
	}

	public void setSummaryMethod(String summaryMethod) {
		this.summaryMethod = summaryMethod;
	}

	public BigDecimal getTimes() {
		return this.times;
	}

	public void setTimes(BigDecimal times) {
		this.times = times;
	}

	public BigDecimal getRecheckTimes() {
		return this.recheckTimes;
	}

	public void setRecheckTimes(BigDecimal recheckTimes) {
		this.recheckTimes = recheckTimes;
	}


}