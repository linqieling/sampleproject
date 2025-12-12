package com.more.buss.db.stockmateria;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_库存物料信息表模型
 * @author lql
 * 2025-12-09
 */
@Table("T_WMS_STOCK_INFO")
@DataVersion
public class WmsStockInfo implements BaseDomain {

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
	* 物料SN状态 数据字典ITEM_SN_STATUS
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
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
	* 检验时间
	*/
	@Column(name = "INSPECT_TIME")
	@JsonProperty("inspectTime")
	private Date inspectTime;
	/**
	* 入库时间
	*/
	@Column(name = "INSTOCK_TIME")
	@JsonProperty("instockTime")
	private Date instockTime;
	/**
	* 入库操作人
	*/
	@Column(name = "INSTOCK_EMP")
	@JsonProperty("instockEmp")
	private String instockEmp;
	/**
	* 保质期
	*/
	@Column(name = "INVALID_DATE")
	@JsonProperty("invalidDate")
	private Date invalidDate;
	/**
	* 入库单号
	*/
	@Column(name = "IN_DOC")
	@JsonProperty("inDoc")
	private String inDoc;
	/**
	* 是否冻结
	*/
	@Column(name = "IS_FREEZE")
	@JsonProperty("isFreeze")
	private String isFreeze;
	/**
	* 是否检验
	*/
	@Column(name = "IS_INSPECT")
	@JsonProperty("isInspect")
	private String isInspect;
	/**
	* 是否退料
	*/
	@Column(name = "IS_RETURN")
	@JsonProperty("isReturn")
	private String isReturn;
	/**
	* 是否报废
	*/
	@Column(name = "IS_SCRAP")
	@JsonProperty("isScrap")
	private String isScrap;
	/**
	* 批次号
	*/
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 亮灯标识
	*/
	@Column(name = "LIGHT_STATUS")
	@JsonProperty("lightStatus")
	private String lightStatus;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 亮灯单据号
	*/
	@Column(name = "LIGHT_DOC")
	@JsonProperty("lightDoc")
	private String lightDoc;
	/**
	* 制造商名称
	*/
	@Column(name = "MANUFACTURER")
	@JsonProperty("manufacturer")
	private String manufacturer;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 出库单号
	*/
	@Column(name = "OUT_DOC")
	@JsonProperty("outDoc")
	private String outDoc;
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
	* 生产日期
	*/
	@Column(name = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private Date productDate;
	/**
	* 品质状态 数据字典 QC_STATUS
	*/
	@Column(name = "QC_STATUS")
	@JsonProperty("qcStatus")
	private String qcStatus;
	/**
	* 09码
	*/
	@Column(name = "SN09_CODE")
	@JsonProperty("sn09Code")
	private String sn09Code;
	/**
	* 组织属性
	*/
	@Column(name = "STOCK_AUTH")
	@JsonProperty("stockAuth")
	private String stockAuth;
	/**
	* 最后库位关联
	*/
	@Column(name = "STORAGE_TIME")
	@JsonProperty("storageTime")
	private Date storageTime;
	/**
	* 货主存组织代码
	*/
	@Column(name = "CONSIGNOR")
	@JsonProperty("consignor")
	private String consignor;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 供应商ID
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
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
	* 库区ID
	*/
	@Column(name = "DISTRICT_ID")
	@JsonProperty("districtId")
	private String districtId;
	/**
	* 库位ID
	*/
	@Column(name = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 存货类别
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 物料分组
	*/
	@Column(name = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 生产类别
	*/
	@Column(name = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料ABC类
	*/
	@Column(name = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* AGV容器ID
	*/
	@Column(name = "AGV_CONTAINER_ID")
	@JsonProperty("agvContainerId")
	private String agvContainerId;
	/**
	* 是否拆分
	*/
	@Column(name = "IS_SPLIT", defaultValue = "0")
	@JsonProperty("isSplit")
	private String isSplit;
	/**
	* 重量
	*/
	@Column(name = "WEIGHT")
	@JsonProperty("weight")
	private String weight;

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

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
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

	public Date getInspectTime() {
		return this.inspectTime;
	}

	public void setInspectTime(Date inspectTime) {
		this.inspectTime = inspectTime;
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

	public String getSn09Code() {
		return this.sn09Code;
	}

	public void setSn09Code(String sn09Code) {
		this.sn09Code = sn09Code;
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

	public String getAgvContainerId() {
		return this.agvContainerId;
	}

	public void setAgvContainerId(String agvContainerId) {
		this.agvContainerId = agvContainerId;
	}

	public String getIsSplit() {
		return this.isSplit;
	}

	public void setIsSplit(String isSplit) {
		this.isSplit = isSplit;
	}

	public String getWeight() {
		return this.weight;
	}

	public void setWeight(String weight) {
		this.weight = weight;
	}


}