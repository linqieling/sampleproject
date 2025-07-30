package moredev.productionctrl.accefixture.acceitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_辅料库存信息表模型
 * @author ztf
 * 2024-02-25
 */
@Table("T_ACCE_STOCK_INFO")
@DataVersion
public class AcceStockInfo implements BaseDomain {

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
	* 管控规则方式  1.按料号  2.个性化
	*/
	@Column(name = "CONTROL_TYPE")
	@JsonProperty("controlType")
	private String controlType;
	/**
	* 回温时长下限  min
	*/
	@Column(name = "THAWING_MIN")
	@JsonProperty("thawingMin")
	private BigDecimal thawingMin;
	/**
	* 回温时长上限  min
	*/
	@Column(name = "THAWING_MAX")
	@JsonProperty("thawingMax")
	private BigDecimal thawingMax;
	/**
	* 最大回温次数
	*/
	@Column(name = "THAWING_COUNT_MAX")
	@JsonProperty("thawingCountMax")
	private BigDecimal thawingCountMax;
	/**
	* 开罐保质期  min
	*/
	@Column(name = "OPEN_CYCLE")
	@JsonProperty("openCycle")
	private BigDecimal openCycle;
	/**
	* 开罐提醒时长  min
	*/
	@Column(name = "OPEN_REMIND")
	@JsonProperty("openRemind")
	private BigDecimal openRemind;
	/**
	* 回温衰减  %
	*/
	@Column(name = "THAWING_DECAY")
	@JsonProperty("thawingDecay")
	private BigDecimal thawingDecay;
	/**
	* ROHS
	*/
	@Column(name = "IS_ROHS")
	@JsonProperty("isRohs")
	private String isRohs;
	/**
	* 搅拌管控
	*/
	@Column(name = "IS_MIXING")
	@JsonProperty("isMixing")
	private String isMixing;
	/**
	* 粘力测试管控
	*/
	@Column(name = "IS_VISCOSITY")
	@JsonProperty("isViscosity")
	private String isViscosity;
	/**
	* 粘力下限
	*/
	@Column(name = "VISCOSITY_MIN")
	@JsonProperty("viscosityMin")
	private BigDecimal viscosityMin;
	/**
	* 粘力上限
	*/
	@Column(name = "VISCOSITY_MAX")
	@JsonProperty("viscosityMax")
	private BigDecimal viscosityMax;
	/**
	* 标签模板
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 是否退料
	*/
	@Column(name = "IS_RETURN")
	@JsonProperty("isReturn")
	private String isReturn;
	/**
	* 回温次数
	*/
	@Column(name = "THAWING_COUNT")
	@JsonProperty("thawingCount")
	private BigDecimal thawingCount;
	/**
	* 回温信息
	*/
	@Column(name = "THAWING_ID")
	@JsonProperty("thawingId")
	private String thawingId;
	/**
	* 搅拌信息
	*/
	@Column(name = "MIXING_ID")
	@JsonProperty("mixingId")
	private String mixingId;
	/**
	* 粘力测试信息
	*/
	@Column(name = "VISCOSITY_ID")
	@JsonProperty("viscosityId")
	private String viscosityId;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 辅料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 状态  数据字典:ACCE_STATUS
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 重量  g
	*/
	@Column(name = "WEIGHT")
	@JsonProperty("weight")
	private BigDecimal weight;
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
	@Column(name = "STOCK_CYCLE")
	@JsonProperty("stockCycle")
	private BigDecimal stockCycle;
	/**
	* 过期提醒天数
	*/
	@Column(name = "CYCLE_REMIND")
	@JsonProperty("cycleRemind")
	private BigDecimal cycleRemind;
	/**
	* 开罐总时长min
	*/
	@Column(name = "OPEN_TOTAL_TIME")
	@JsonProperty("openTotalTime")
	private BigDecimal openTotalTime;
	/**
	* 开罐报废时间
	*/
	@Column(name = "EXPIRE_OPEN")
	@JsonProperty("expireOpen")
	private Date expireOpen;
	/**
	* 过炉间隔（min）
	*/
	@Column(name = "REFLOW_TIME")
	@JsonProperty("reflowTime")
	private BigDecimal reflowTime;
	/**
	* 搅拌时长上限
	*/
	@Column(name = "MIXING_MAX")
	@JsonProperty("mixingMax")
	private BigDecimal mixingMax;
	/**
	* 搅拌时长下限
	*/
	@Column(name = "MIXING_MIN")
	@JsonProperty("mixingMin")
	private BigDecimal mixingMin;
	/**
	* 开罐时间
	*/
	@Column(name = "OPEN_TIME")
	@JsonProperty("openTime")
	private Date openTime;
	/**
	* 开罐操作人
	*/
	@Column(name = "OPEN_EMP")
	@JsonProperty("openEmp")
	private String openEmp;
	/**
	* 生产批号
	*/
	@Column(name = "PRODUCT_LOT")
	@JsonProperty("productLot")
	private String productLot;
	/**
	* 安全库存
	*/
	@BussVirtualColumn(alias = "SAFTY_STOCK")
	@JsonProperty("saftyStock")
	private BigDecimal saftyStock;
	/**
	* 安全库存单位
	*/
	@BussVirtualColumn(alias = "SAFTY_STOCK_UNIT")
	@JsonProperty("saftyStockUnit")
	private String saftyStockUnit;
	/**
	* 辅料类型
	*/
	@BussVirtualColumn(alias = "CODE")
	@JsonProperty("code")
	private String code;
	/**
	* 供应商ID
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 采购单明细ID
	*/
	@Column(name = "PO_DETAIL_ID")
	@JsonProperty("poDetailId")
	private String poDetailId;
	/**
	* 保存同时打印标签
	*/
	@Column(name = "IS_PRINT")
	@JsonProperty("isPrint")
	private String isPrint;
	/**
	* 入库方式
	*/
	@Column(name = "INSTOCK_TYPE")
	@JsonProperty("instockType")
	private String instockType;
	/**
	* 辅料料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 库位ID
	*/
	@Column(name = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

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

	public String getControlType() {
		return this.controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public BigDecimal getThawingMin() {
		return this.thawingMin;
	}

	public void setThawingMin(BigDecimal thawingMin) {
		this.thawingMin = thawingMin;
	}

	public BigDecimal getThawingMax() {
		return this.thawingMax;
	}

	public void setThawingMax(BigDecimal thawingMax) {
		this.thawingMax = thawingMax;
	}

	public BigDecimal getThawingCountMax() {
		return this.thawingCountMax;
	}

	public void setThawingCountMax(BigDecimal thawingCountMax) {
		this.thawingCountMax = thawingCountMax;
	}

	public BigDecimal getOpenCycle() {
		return this.openCycle;
	}

	public void setOpenCycle(BigDecimal openCycle) {
		this.openCycle = openCycle;
	}

	public BigDecimal getOpenRemind() {
		return this.openRemind;
	}

	public void setOpenRemind(BigDecimal openRemind) {
		this.openRemind = openRemind;
	}

	public BigDecimal getThawingDecay() {
		return this.thawingDecay;
	}

	public void setThawingDecay(BigDecimal thawingDecay) {
		this.thawingDecay = thawingDecay;
	}

	public String getIsRohs() {
		return this.isRohs;
	}

	public void setIsRohs(String isRohs) {
		this.isRohs = isRohs;
	}

	public String getIsMixing() {
		return this.isMixing;
	}

	public void setIsMixing(String isMixing) {
		this.isMixing = isMixing;
	}

	public String getIsViscosity() {
		return this.isViscosity;
	}

	public void setIsViscosity(String isViscosity) {
		this.isViscosity = isViscosity;
	}

	public BigDecimal getViscosityMin() {
		return this.viscosityMin;
	}

	public void setViscosityMin(BigDecimal viscosityMin) {
		this.viscosityMin = viscosityMin;
	}

	public BigDecimal getViscosityMax() {
		return this.viscosityMax;
	}

	public void setViscosityMax(BigDecimal viscosityMax) {
		this.viscosityMax = viscosityMax;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getIsReturn() {
		return this.isReturn;
	}

	public void setIsReturn(String isReturn) {
		this.isReturn = isReturn;
	}

	public BigDecimal getThawingCount() {
		return this.thawingCount;
	}

	public void setThawingCount(BigDecimal thawingCount) {
		this.thawingCount = thawingCount;
	}

	public String getThawingId() {
		return this.thawingId;
	}

	public void setThawingId(String thawingId) {
		this.thawingId = thawingId;
	}

	public String getMixingId() {
		return this.mixingId;
	}

	public void setMixingId(String mixingId) {
		this.mixingId = mixingId;
	}

	public String getViscosityId() {
		return this.viscosityId;
	}

	public void setViscosityId(String viscosityId) {
		this.viscosityId = viscosityId;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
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

	public BigDecimal getWeight() {
		return this.weight;
	}

	public void setWeight(BigDecimal weight) {
		this.weight = weight;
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

	public BigDecimal getStockCycle() {
		return this.stockCycle;
	}

	public void setStockCycle(BigDecimal stockCycle) {
		this.stockCycle = stockCycle;
	}

	public BigDecimal getCycleRemind() {
		return this.cycleRemind;
	}

	public void setCycleRemind(BigDecimal cycleRemind) {
		this.cycleRemind = cycleRemind;
	}

	public BigDecimal getOpenTotalTime() {
		return this.openTotalTime;
	}

	public void setOpenTotalTime(BigDecimal openTotalTime) {
		this.openTotalTime = openTotalTime;
	}

	public Date getExpireOpen() {
		return this.expireOpen;
	}

	public void setExpireOpen(Date expireOpen) {
		this.expireOpen = expireOpen;
	}

	public BigDecimal getReflowTime() {
		return this.reflowTime;
	}

	public void setReflowTime(BigDecimal reflowTime) {
		this.reflowTime = reflowTime;
	}

	public BigDecimal getMixingMax() {
		return this.mixingMax;
	}

	public void setMixingMax(BigDecimal mixingMax) {
		this.mixingMax = mixingMax;
	}

	public BigDecimal getMixingMin() {
		return this.mixingMin;
	}

	public void setMixingMin(BigDecimal mixingMin) {
		this.mixingMin = mixingMin;
	}

	public Date getOpenTime() {
		return this.openTime;
	}

	public void setOpenTime(Date openTime) {
		this.openTime = openTime;
	}

	public String getOpenEmp() {
		return this.openEmp;
	}

	public void setOpenEmp(String openEmp) {
		this.openEmp = openEmp;
	}

	public String getProductLot() {
		return this.productLot;
	}

	public void setProductLot(String productLot) {
		this.productLot = productLot;
	}

	public BigDecimal getSaftyStock() {
		return this.saftyStock;
	}

	public void setSaftyStock(BigDecimal saftyStock) {
		this.saftyStock = saftyStock;
	}

	public String getSaftyStockUnit() {
		return this.saftyStockUnit;
	}

	public void setSaftyStockUnit(String saftyStockUnit) {
		this.saftyStockUnit = saftyStockUnit;
	}

	public String getCode() {
		return this.code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getPoDetailId() {
		return this.poDetailId;
	}

	public void setPoDetailId(String poDetailId) {
		this.poDetailId = poDetailId;
	}

	public String getIsPrint() {
		return this.isPrint;
	}

	public void setIsPrint(String isPrint) {
		this.isPrint = isPrint;
	}

	public String getInstockType() {
		return this.instockType;
	}

	public void setInstockType(String instockType) {
		this.instockType = instockType;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getStorageId() {
		return this.storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}