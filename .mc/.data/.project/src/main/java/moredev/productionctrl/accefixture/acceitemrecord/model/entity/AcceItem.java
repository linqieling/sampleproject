package moredev.productionctrl.accefixture.acceitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_辅料料号信息表模型
 * @author lgh
 * 2024-02-25
 */
@Table("T_ACCE_ITEM")
@DataVersion
public class AcceItem implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 过期提醒天数
	*/
	@Column(name = "CYCLE_REMIND")
	@JsonProperty("cycleRemind")
	private BigDecimal cycleRemind;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 回温时长上限min
	*/
	@Column(name = "THAWING_MAX")
	@JsonProperty("thawingMax")
	private BigDecimal thawingMax;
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
	* 辅料类型数据字典:ACCE_TYPE
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 安全库存
	*/
	@Column(name = "SAFTY_STOCK")
	@JsonProperty("saftyStock")
	private BigDecimal saftyStock;
	/**
	* 回温时长min
	*/
	@Column(name = "THAWING_MIN")
	@JsonProperty("thawingMin")
	private BigDecimal thawingMin;
	/**
	* 最大回温次数
	*/
	@Column(name = "THAWING_COUNT")
	@JsonProperty("thawingCount")
	private BigDecimal thawingCount;
	/**
	* 搅拌时长min
	*/
	@Column(name = "MIXING_MIN")
	@JsonProperty("mixingMin")
	private BigDecimal mixingMin;
	/**
	* 搅拌时长上限min
	*/
	@Column(name = "MIXING_MAX")
	@JsonProperty("mixingMax")
	private BigDecimal mixingMax;
	/**
	* 开罐保质期min
	*/
	@Column(name = "OPEN_CYCLE")
	@JsonProperty("openCycle")
	private BigDecimal openCycle;
	/**
	* 开罐提醒时长min
	*/
	@Column(name = "OPEN_REMIND")
	@JsonProperty("openRemind")
	private BigDecimal openRemind;
	/**
	* 回温衰减%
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
	* 条码生成规则
	*/
	@Column(name = "SN_GEN_RULE")
	@JsonProperty("snGenRule")
	private String snGenRule;
	/**
	* 条码校验规则
	*/
	@Column(name = "SN_CHECK_RULE")
	@JsonProperty("snCheckRule")
	private String snCheckRule;
	/**
	* 安全库存单位
	*/
	@Column(name = "SAFTY_STOCK_UNIT")
	@JsonProperty("saftyStockUnit")
	private String saftyStockUnit;
	/**
	* 保质期
	*/
	@Column(name = "STOCK_CYCLE")
	@JsonProperty("stockCycle")
	private BigDecimal stockCycle;
	/**
	* 过炉间隔（min）
	*/
	@Column(name = "REFLOW_TIME")
	@JsonProperty("reflowTime")
	private BigDecimal reflowTime;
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
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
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

	public BigDecimal getCycleRemind() {
		return this.cycleRemind;
	}

	public void setCycleRemind(BigDecimal cycleRemind) {
		this.cycleRemind = cycleRemind;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public BigDecimal getThawingMax() {
		return this.thawingMax;
	}

	public void setThawingMax(BigDecimal thawingMax) {
		this.thawingMax = thawingMax;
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

	public BigDecimal getThawingMin() {
		return this.thawingMin;
	}

	public void setThawingMin(BigDecimal thawingMin) {
		this.thawingMin = thawingMin;
	}

	public BigDecimal getThawingCount() {
		return this.thawingCount;
	}

	public void setThawingCount(BigDecimal thawingCount) {
		this.thawingCount = thawingCount;
	}

	public BigDecimal getMixingMin() {
		return this.mixingMin;
	}

	public void setMixingMin(BigDecimal mixingMin) {
		this.mixingMin = mixingMin;
	}

	public BigDecimal getMixingMax() {
		return this.mixingMax;
	}

	public void setMixingMax(BigDecimal mixingMax) {
		this.mixingMax = mixingMax;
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

	public String getSnGenRule() {
		return this.snGenRule;
	}

	public void setSnGenRule(String snGenRule) {
		this.snGenRule = snGenRule;
	}

	public String getSnCheckRule() {
		return this.snCheckRule;
	}

	public void setSnCheckRule(String snCheckRule) {
		this.snCheckRule = snCheckRule;
	}

	public String getSaftyStockUnit() {
		return this.saftyStockUnit;
	}

	public void setSaftyStockUnit(String saftyStockUnit) {
		this.saftyStockUnit = saftyStockUnit;
	}

	public BigDecimal getStockCycle() {
		return this.stockCycle;
	}

	public void setStockCycle(BigDecimal stockCycle) {
		this.stockCycle = stockCycle;
	}

	public BigDecimal getReflowTime() {
		return this.reflowTime;
	}

	public void setReflowTime(BigDecimal reflowTime) {
		this.reflowTime = reflowTime;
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

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}