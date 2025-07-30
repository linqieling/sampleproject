package com.more.buss.db.baseinfo.material;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品BOM物料虚拟表模型
 * @author ldt
 * 2024-08-29
 */
@BussVirtualTable
@DataVersion
public class CoBomItemView {

	/**
	* 物料表CO_ITEM主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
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
	* 大族ERP字段MASTERID
	*/
	@BussVirtualColumn(alias = "MASTERID")
	@JsonProperty("masterid")
	private BigDecimal masterid;
	/**
	* 是否启用指定规格
	*/
	@BussVirtualColumn(alias = "IS_SPEC")
	@JsonProperty("isSpec")
	private BigDecimal isSpec;
	/**
	* 是否启用定制件
	*/
	@BussVirtualColumn(alias = "IS_CUSTOMIZED")
	@JsonProperty("isCustomized")
	private BigDecimal isCustomized;
	/**
	* 组织机构编码
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 物料ABC类
	*/
	@BussVirtualColumn(alias = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 客户ID
	*/
	@BussVirtualColumn(alias = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 过期提醒天数
	*/
	@BussVirtualColumn(alias = "CYCLE_REMIND")
	@JsonProperty("cycleRemind")
	private BigDecimal cycleRemind;
	/**
	* 呆滞周期
	*/
	@BussVirtualColumn(alias = "DULL_CYCLE")
	@JsonProperty("dullCycle")
	private BigDecimal dullCycle;
	/**
	* 是否允许超发
	*/
	@BussVirtualColumn(alias = "IS_EXCESS_PICK")
	@JsonProperty("isExcessPick")
	private String isExcessPick;
	/**
	* 是否允许超收
	*/
	@BussVirtualColumn(alias = "IS_EXCESS_RECEIVE")
	@JsonProperty("isExcessReceive")
	private String isExcessReceive;
	/**
	* 是否免检
	*/
	@BussVirtualColumn(alias = "IS_IQC_FREE")
	@JsonProperty("isIqcFree")
	private String isIqcFree;
	/**
	* 是否LCR测试标志
	*/
	@BussVirtualColumn(alias = "IS_LCR")
	@JsonProperty("isLcr")
	private String isLcr;
	/**
	* MSD管控标志
	*/
	@BussVirtualColumn(alias = "IS_MSD")
	@JsonProperty("isMsd")
	private String isMsd;
	/**
	* 是否PCB
	*/
	@BussVirtualColumn(alias = "IS_PCB")
	@JsonProperty("isPcb")
	private String isPcb;
	/**
	* RoHS标志
	*/
	@BussVirtualColumn(alias = "IS_ROHS")
	@JsonProperty("isRohs")
	private String isRohs;
	/**
	* 同步云标签标识
	*/
	@BussVirtualColumn(alias = "IS_SYNC_ML")
	@JsonProperty("isSyncMl")
	private String isSyncMl;
	/**
	* 生产分类
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 物料组别
	*/
	@BussVirtualColumn(alias = "ITEM_GROUP")
	@JsonProperty("itemGroup")
	private String itemGroup;
	/**
	* 机型-成品使用
	*/
	@BussVirtualColumn(alias = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* 物料来源
	*/
	@BussVirtualColumn(alias = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;
	/**
	* 存货类别
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* LCR上限值
	*/
	@BussVirtualColumn(alias = "LCR_MAX")
	@JsonProperty("lcrMax")
	private BigDecimal lcrMax;
	/**
	* LCR下限值
	*/
	@BussVirtualColumn(alias = "LCR_MIN")
	@JsonProperty("lcrMin")
	private BigDecimal lcrMin;
	/**
	* LCR标准值
	*/
	@BussVirtualColumn(alias = "LCR_STAND")
	@JsonProperty("lcrStand")
	private BigDecimal lcrStand;
	/**
	* LCR测试单位
	*/
	@BussVirtualColumn(alias = "LCR_UNIT")
	@JsonProperty("lcrUnit")
	private String lcrUnit;
	/**
	* 长度
	*/
	@BussVirtualColumn(alias = "LENGTH")
	@JsonProperty("length")
	private BigDecimal length;
	/**
	* 最大安全库存
	*/
	@BussVirtualColumn(alias = "MAX_STOCK")
	@JsonProperty("maxStock")
	private BigDecimal maxStock;
	/**
	* 最小包装量
	*/
	@BussVirtualColumn(alias = "MIN_PACK")
	@JsonProperty("minPack")
	private BigDecimal minPack;
	/**
	* 最小安全库存
	*/
	@BussVirtualColumn(alias = "MIN_STOCK")
	@JsonProperty("minStock")
	private BigDecimal minStock;
	/**
	* 湿敏等级
	*/
	@BussVirtualColumn(alias = "MSD_LEVEL")
	@JsonProperty("msdLevel")
	private String msdLevel;
	/**
	* PCB暴露时长
	*/
	@BussVirtualColumn(alias = "PCB_EXPOSE_TIME")
	@JsonProperty("pcbExposeTime")
	private BigDecimal pcbExposeTime;
	/**
	* PCB暴露提醒时长
	*/
	@BussVirtualColumn(alias = "PCB_EXPOSE_WARN")
	@JsonProperty("pcbExposeWarn")
	private BigDecimal pcbExposeWarn;
	/**
	* PCB连板数
	*/
	@BussVirtualColumn(alias = "PCB_LINK")
	@JsonProperty("pcbLink")
	private BigDecimal pcbLink;
	/**
	* 送检批量
	*/
	@BussVirtualColumn(alias = "QC_QTY")
	@JsonProperty("qcQty")
	private BigDecimal qcQty;
	/**
	* 复检方案
	*/
	@BussVirtualColumn(alias = "RECHECK_ID")
	@JsonProperty("recheckId")
	private String recheckId;
	/**
	* 单价
	*/
	@BussVirtualColumn(alias = "SINGLE_PRICE")
	@JsonProperty("singlePrice")
	private BigDecimal singlePrice;
	/**
	* 生产分类值
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR_VAL")
	@JsonProperty("itemAttrVal")
	private String itemAttrVal;
	/**
	* 生产分组值
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE_VAL")
	@JsonProperty("itemGenreVal")
	private String itemGenreVal;
	/**
	* 质保期
	*/
	@BussVirtualColumn(alias = "STOCK_CYCLE")
	@JsonProperty("stockCycle")
	private BigDecimal stockCycle;
	/**
	* 供应商ID
	*/
	@BussVirtualColumn(alias = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 厚度
	*/
	@BussVirtualColumn(alias = "THICKNESS")
	@JsonProperty("thickness")
	private BigDecimal thickness;
	/**
	* 单位
	*/
	@BussVirtualColumn(alias = "UNIT")
	@JsonProperty("unit")
	private String unit;
	/**
	* 计量单位组
	*/
	@BussVirtualColumn(alias = "UNIT_GROUP_ID")
	@JsonProperty("unitGroupId")
	private String unitGroupId;
	/**
	* 宽度
	*/
	@BussVirtualColumn(alias = "WIDTH")
	@JsonProperty("width")
	private BigDecimal width;
	/**
	* 是否启用批次管控
	*/
	@BussVirtualColumn(alias = "IS_BATCH_CONTROL")
	@JsonProperty("isBatchControl")
	private String isBatchControl;
	/**
	* 是否启用序列号
	*/
	@BussVirtualColumn(alias = "IS_SERIAL")
	@JsonProperty("isSerial")
	private String isSerial;
	/**
	* 启用状态
	*/
	@BussVirtualColumn(alias = "ENABLE_STATUS")
	@JsonProperty("enableStatus")
	private String enableStatus;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;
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
	* BOM_ID
	*/
	@BussVirtualColumn(alias = "BOM_ID")
	@JsonProperty("bomId")
	private String bomId;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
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

	public BigDecimal getMasterid() {
		return this.masterid;
	}

	public void setMasterid(BigDecimal masterid) {
		this.masterid = masterid;
	}

	public BigDecimal getIsSpec() {
		return this.isSpec;
	}

	public void setIsSpec(BigDecimal isSpec) {
		this.isSpec = isSpec;
	}

	public BigDecimal getIsCustomized() {
		return this.isCustomized;
	}

	public void setIsCustomized(BigDecimal isCustomized) {
		this.isCustomized = isCustomized;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public BigDecimal getCycleRemind() {
		return this.cycleRemind;
	}

	public void setCycleRemind(BigDecimal cycleRemind) {
		this.cycleRemind = cycleRemind;
	}

	public BigDecimal getDullCycle() {
		return this.dullCycle;
	}

	public void setDullCycle(BigDecimal dullCycle) {
		this.dullCycle = dullCycle;
	}

	public String getIsExcessPick() {
		return this.isExcessPick;
	}

	public void setIsExcessPick(String isExcessPick) {
		this.isExcessPick = isExcessPick;
	}

	public String getIsExcessReceive() {
		return this.isExcessReceive;
	}

	public void setIsExcessReceive(String isExcessReceive) {
		this.isExcessReceive = isExcessReceive;
	}

	public String getIsIqcFree() {
		return this.isIqcFree;
	}

	public void setIsIqcFree(String isIqcFree) {
		this.isIqcFree = isIqcFree;
	}

	public String getIsLcr() {
		return this.isLcr;
	}

	public void setIsLcr(String isLcr) {
		this.isLcr = isLcr;
	}

	public String getIsMsd() {
		return this.isMsd;
	}

	public void setIsMsd(String isMsd) {
		this.isMsd = isMsd;
	}

	public String getIsPcb() {
		return this.isPcb;
	}

	public void setIsPcb(String isPcb) {
		this.isPcb = isPcb;
	}

	public String getIsRohs() {
		return this.isRohs;
	}

	public void setIsRohs(String isRohs) {
		this.isRohs = isRohs;
	}

	public String getIsSyncMl() {
		return this.isSyncMl;
	}

	public void setIsSyncMl(String isSyncMl) {
		this.isSyncMl = isSyncMl;
	}

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getItemGroup() {
		return this.itemGroup;
	}

	public void setItemGroup(String itemGroup) {
		this.itemGroup = itemGroup;
	}

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}

	public String getItemSource() {
		return this.itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public BigDecimal getLcrMax() {
		return this.lcrMax;
	}

	public void setLcrMax(BigDecimal lcrMax) {
		this.lcrMax = lcrMax;
	}

	public BigDecimal getLcrMin() {
		return this.lcrMin;
	}

	public void setLcrMin(BigDecimal lcrMin) {
		this.lcrMin = lcrMin;
	}

	public BigDecimal getLcrStand() {
		return this.lcrStand;
	}

	public void setLcrStand(BigDecimal lcrStand) {
		this.lcrStand = lcrStand;
	}

	public String getLcrUnit() {
		return this.lcrUnit;
	}

	public void setLcrUnit(String lcrUnit) {
		this.lcrUnit = lcrUnit;
	}

	public BigDecimal getLength() {
		return this.length;
	}

	public void setLength(BigDecimal length) {
		this.length = length;
	}

	public BigDecimal getMaxStock() {
		return this.maxStock;
	}

	public void setMaxStock(BigDecimal maxStock) {
		this.maxStock = maxStock;
	}

	public BigDecimal getMinPack() {
		return this.minPack;
	}

	public void setMinPack(BigDecimal minPack) {
		this.minPack = minPack;
	}

	public BigDecimal getMinStock() {
		return this.minStock;
	}

	public void setMinStock(BigDecimal minStock) {
		this.minStock = minStock;
	}

	public String getMsdLevel() {
		return this.msdLevel;
	}

	public void setMsdLevel(String msdLevel) {
		this.msdLevel = msdLevel;
	}

	public BigDecimal getPcbExposeTime() {
		return this.pcbExposeTime;
	}

	public void setPcbExposeTime(BigDecimal pcbExposeTime) {
		this.pcbExposeTime = pcbExposeTime;
	}

	public BigDecimal getPcbExposeWarn() {
		return this.pcbExposeWarn;
	}

	public void setPcbExposeWarn(BigDecimal pcbExposeWarn) {
		this.pcbExposeWarn = pcbExposeWarn;
	}

	public BigDecimal getPcbLink() {
		return this.pcbLink;
	}

	public void setPcbLink(BigDecimal pcbLink) {
		this.pcbLink = pcbLink;
	}

	public BigDecimal getQcQty() {
		return this.qcQty;
	}

	public void setQcQty(BigDecimal qcQty) {
		this.qcQty = qcQty;
	}

	public String getRecheckId() {
		return this.recheckId;
	}

	public void setRecheckId(String recheckId) {
		this.recheckId = recheckId;
	}

	public BigDecimal getSinglePrice() {
		return this.singlePrice;
	}

	public void setSinglePrice(BigDecimal singlePrice) {
		this.singlePrice = singlePrice;
	}

	public String getItemAttrVal() {
		return this.itemAttrVal;
	}

	public void setItemAttrVal(String itemAttrVal) {
		this.itemAttrVal = itemAttrVal;
	}

	public String getItemGenreVal() {
		return this.itemGenreVal;
	}

	public void setItemGenreVal(String itemGenreVal) {
		this.itemGenreVal = itemGenreVal;
	}

	public BigDecimal getStockCycle() {
		return this.stockCycle;
	}

	public void setStockCycle(BigDecimal stockCycle) {
		this.stockCycle = stockCycle;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public BigDecimal getThickness() {
		return this.thickness;
	}

	public void setThickness(BigDecimal thickness) {
		this.thickness = thickness;
	}

	public String getUnit() {
		return this.unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getUnitGroupId() {
		return this.unitGroupId;
	}

	public void setUnitGroupId(String unitGroupId) {
		this.unitGroupId = unitGroupId;
	}

	public BigDecimal getWidth() {
		return this.width;
	}

	public void setWidth(BigDecimal width) {
		this.width = width;
	}

	public String getIsBatchControl() {
		return this.isBatchControl;
	}

	public void setIsBatchControl(String isBatchControl) {
		this.isBatchControl = isBatchControl;
	}

	public String getIsSerial() {
		return this.isSerial;
	}

	public void setIsSerial(String isSerial) {
		this.isSerial = isSerial;
	}

	public String getEnableStatus() {
		return this.enableStatus;
	}

	public void setEnableStatus(String enableStatus) {
		this.enableStatus = enableStatus;
	}

	public String getDeptName() {
		return this.deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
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

	public String getBomId() {
		return this.bomId;
	}

	public void setBomId(String bomId) {
		this.bomId = bomId;
	}


}