package moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：物料扩展表模型
 * @author jy
 * 2025-05-23
 */
@Table("T_CO_ITEM_EXTEND")
@DataVersion
public class CoItemExtend implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 生产分类 - 原料 成品
	*/
	@Column(name = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* 复检方案
	*/
	@Column(name = "RECHECK_ID")
	@JsonProperty("recheckId")
	private String recheckId;
	/**
	* 质保期
	*/
	@Column(name = "STOCK_CYCLE")
	@JsonProperty("stockCycle")
	private BigDecimal stockCycle;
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
	* 物料ID
	*/
	@Column(name = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* 物料ABC类
	*/
	@Column(name = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 过期提醒天数
	*/
	@Column(name = "CYCLE_REMIND")
	@JsonProperty("cycleRemind")
	private BigDecimal cycleRemind;
	/**
	* 呆滞周期
	*/
	@Column(name = "DULL_CYCLE")
	@JsonProperty("dullCycle")
	private BigDecimal dullCycle;
	/**
	* 是否允许超发
	*/
	@Column(name = "IS_EXCESS_PICK")
	@JsonProperty("isExcessPick")
	private String isExcessPick;
	/**
	* 是否允许超收
	*/
	@Column(name = "IS_EXCESS_RECEIVE")
	@JsonProperty("isExcessReceive")
	private String isExcessReceive;
	/**
	* 是否免检
	*/
	@Column(name = "IS_IQC_FREE")
	@JsonProperty("isIqcFree")
	private String isIqcFree;
	/**
	* 是否LCR测试标志
	*/
	@Column(name = "IS_LCR")
	@JsonProperty("isLcr")
	private String isLcr;
	/**
	* MSD管控标志
	*/
	@Column(name = "IS_MSD")
	@JsonProperty("isMsd")
	private String isMsd;
	/**
	* 是否PCB
	*/
	@Column(name = "IS_PCB")
	@JsonProperty("isPcb")
	private String isPcb;
	/**
	* RoHS标志
	*/
	@Column(name = "IS_ROHS")
	@JsonProperty("isRohs")
	private String isRohs;
	/**
	* 同步云标签标识
	*/
	@Column(name = "IS_SYNC_ML")
	@JsonProperty("isSyncMl")
	private String isSyncMl;
	/**
	* 客户代码
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 物料分组
	*/
	@Column(name = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 供应商代码
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 物料组别
	*/
	@Column(name = "ITEM_GROUP")
	@JsonProperty("itemGroup")
	private String itemGroup;
	/**
	* 机型 - 成品使用
	*/
	@Column(name = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* 物料来源
	*/
	@Column(name = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;
	/**
	* 存货类别
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* LCR上限值
	*/
	@Column(name = "LCR_MAX")
	@JsonProperty("lcrMax")
	private BigDecimal lcrMax;
	/**
	* LCR下限值
	*/
	@Column(name = "LCR_MIN")
	@JsonProperty("lcrMin")
	private BigDecimal lcrMin;
	/**
	* LCR标准值
	*/
	@Column(name = "LCR_STAND")
	@JsonProperty("lcrStand")
	private BigDecimal lcrStand;
	/**
	* LCR测试单位 数据字典:LCR_UNIT
	*/
	@Column(name = "LCR_UNIT")
	@JsonProperty("lcrUnit")
	private String lcrUnit;
	/**
	* 长度mm
	*/
	@Column(name = "LENGTH")
	@JsonProperty("length")
	private BigDecimal length;
	/**
	* 最大安全库存
	*/
	@Column(name = "MAX_STOCK")
	@JsonProperty("maxStock")
	private BigDecimal maxStock;
	/**
	* 最小包装量
	*/
	@Column(name = "MIN_PACK")
	@JsonProperty("minPack")
	private BigDecimal minPack;
	/**
	* 最小安全库存
	*/
	@Column(name = "MIN_STOCK")
	@JsonProperty("minStock")
	private BigDecimal minStock;
	/**
	* 湿敏等级
	*/
	@Column(name = "MSD_LEVEL")
	@JsonProperty("msdLevel")
	private String msdLevel;
	/**
	* PCB暴露时长
	*/
	@Column(name = "PCB_EXPOSE_TIME")
	@JsonProperty("pcbExposeTime")
	private BigDecimal pcbExposeTime;
	/**
	* PCB暴露提醒时长
	*/
	@Column(name = "PCB_EXPOSE_WARN")
	@JsonProperty("pcbExposeWarn")
	private BigDecimal pcbExposeWarn;
	/**
	* PCB连扳数
	*/
	@Column(name = "PCB_LINK")
	@JsonProperty("pcbLink")
	private BigDecimal pcbLink;
	/**
	* 送检批量
	*/
	@Column(name = "QC_QTY")
	@JsonProperty("qcQty")
	private BigDecimal qcQty;
	/**
	* 单价
	*/
	@Column(name = "SINGLE_PRICE")
	@JsonProperty("singlePrice")
	private BigDecimal singlePrice;
	/**
	* 厚度
	*/
	@Column(name = "THICKNESS")
	@JsonProperty("thickness")
	private BigDecimal thickness;
	/**
	* 单位
	*/
	@Column(name = "UNIT")
	@JsonProperty("unit")
	private String unit;
	/**
	* 计量单位组
	*/
	@Column(name = "UNIT_GROUP_ID")
	@JsonProperty("unitGroupId")
	private String unitGroupId;
	/**
	* 宽度 mm
	*/
	@Column(name = "WIDTH")
	@JsonProperty("width")
	private BigDecimal width;
	/**
	* 是否批次管控
	*/
	@Column(name = "IS_BATCH_CONTROL")
	@JsonProperty("isBatchControl")
	private String isBatchControl;
	/**
	* 是否启用序列号
	*/
	@Column(name = "IS_SERIAL")
	@JsonProperty("isSerial")
	private String isSerial;
	/**
	* 启用状态
	*/
	@Column(name = "ENABLE_STATUS")
	@JsonProperty("enableStatus")
	private String enableStatus;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 表面积
	*/
	@Column(name = "AREA")
	@JsonProperty("area")
	private BigDecimal area;
	/**
	* 毛重
	*/
	@Column(name = "WEIGHT")
	@JsonProperty("weight")
	private BigDecimal weight;
	/**
	* 转化率
	*/
	@Column(name = "CON_RATE")
	@JsonProperty("conRate")
	private BigDecimal conRate;
	/**
	* 模具穴数
	*/
	@Column(name = "HOLENUMBER")
	@JsonProperty("holenumber")
	private BigDecimal holenumber;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
	}

	public String getRecheckId() {
		return this.recheckId;
	}

	public void setRecheckId(String recheckId) {
		this.recheckId = recheckId;
	}

	public BigDecimal getStockCycle() {
		return this.stockCycle;
	}

	public void setStockCycle(BigDecimal stockCycle) {
		this.stockCycle = stockCycle;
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

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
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

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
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

	public BigDecimal getSinglePrice() {
		return this.singlePrice;
	}

	public void setSinglePrice(BigDecimal singlePrice) {
		this.singlePrice = singlePrice;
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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public BigDecimal getArea() {
		return this.area;
	}

	public void setArea(BigDecimal area) {
		this.area = area;
	}

	public BigDecimal getWeight() {
		return this.weight;
	}

	public void setWeight(BigDecimal weight) {
		this.weight = weight;
	}

	public BigDecimal getConRate() {
		return this.conRate;
	}

	public void setConRate(BigDecimal conRate) {
		this.conRate = conRate;
	}

	public BigDecimal getHolenumber() {
		return this.holenumber;
	}

	public void setHolenumber(BigDecimal holenumber) {
		this.holenumber = holenumber;
	}


}