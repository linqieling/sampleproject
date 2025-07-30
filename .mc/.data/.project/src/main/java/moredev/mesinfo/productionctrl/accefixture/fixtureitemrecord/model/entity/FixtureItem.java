package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制具料号信息模型
 * @author psp
 * 2024-02-25
 */
@Table("T_FIXTURE_ITEM")
@DataVersion
public class FixtureItem implements BaseDomain {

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
	* 上线前QC检验管控(Y/N)
	*/
	@Column(name = "IN_ONLINE_QC")
	@JsonProperty("inOnlineQc")
	private String inOnlineQc;
	/**
	* 入库检验管控(Y/N)
	*/
	@Column(name = "IS_IN_QC")
	@JsonProperty("isInQc")
	private String isInQc;
	/**
	* 制具料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 制具料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具类型(数据字典:FIXTURE_TYPE)
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 保养次数
	*/
	@Column(name = "MAINTAIN_COUNT")
	@JsonProperty("maintainCount")
	private BigDecimal maintainCount;
	/**
	* 保养周期(天)
	*/
	@Column(name = "MAINTAIN_CYCLE")
	@JsonProperty("maintainCycle")
	private BigDecimal maintainCycle;
	/**
	* 最大使用次数
	*/
	@Column(name = "MAX_USE_COUNT")
	@JsonProperty("maxUseCount")
	private BigDecimal maxUseCount;
	/**
	* 使用周期上限 天
	*/
	@Column(name = "MAX_USE_CYCLE")
	@JsonProperty("maxUseCycle")
	private BigDecimal maxUseCycle;
	/**
	* 保养提醒次数
	*/
	@Column(name = "REMIND_COUNT")
	@JsonProperty("remindCount")
	private BigDecimal remindCount;
	/**
	* 保养提醒天数 天
	*/
	@Column(name = "REMIND_DAY")
	@JsonProperty("remindDay")
	private BigDecimal remindDay;
	/**
	* 安全库存
	*/
	@Column(name = "SAFTY_STOCK")
	@JsonProperty("saftyStock")
	private BigDecimal saftyStock;
	/**
	* 安全库存单位
	*/
	@Column(name = "SAFTY_STOCK_UNIT")
	@JsonProperty("saftyStockUnit")
	private String saftyStockUnit;
	/**
	* 条码校验规则
	*/
	@Column(name = "SN_CHECK_RULE")
	@JsonProperty("snCheckRule")
	private String snCheckRule;
	/**
	* 条码生成规则
	*/
	@Column(name = "SN_GEN_RULE")
	@JsonProperty("snGenRule")
	private String snGenRule;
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

	public String getInOnlineQc() {
		return this.inOnlineQc;
	}

	public void setInOnlineQc(String inOnlineQc) {
		this.inOnlineQc = inOnlineQc;
	}

	public String getIsInQc() {
		return this.isInQc;
	}

	public void setIsInQc(String isInQc) {
		this.isInQc = isInQc;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public BigDecimal getMaintainCount() {
		return this.maintainCount;
	}

	public void setMaintainCount(BigDecimal maintainCount) {
		this.maintainCount = maintainCount;
	}

	public BigDecimal getMaintainCycle() {
		return this.maintainCycle;
	}

	public void setMaintainCycle(BigDecimal maintainCycle) {
		this.maintainCycle = maintainCycle;
	}

	public BigDecimal getMaxUseCount() {
		return this.maxUseCount;
	}

	public void setMaxUseCount(BigDecimal maxUseCount) {
		this.maxUseCount = maxUseCount;
	}

	public BigDecimal getMaxUseCycle() {
		return this.maxUseCycle;
	}

	public void setMaxUseCycle(BigDecimal maxUseCycle) {
		this.maxUseCycle = maxUseCycle;
	}

	public BigDecimal getRemindCount() {
		return this.remindCount;
	}

	public void setRemindCount(BigDecimal remindCount) {
		this.remindCount = remindCount;
	}

	public BigDecimal getRemindDay() {
		return this.remindDay;
	}

	public void setRemindDay(BigDecimal remindDay) {
		this.remindDay = remindDay;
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

	public String getSnCheckRule() {
		return this.snCheckRule;
	}

	public void setSnCheckRule(String snCheckRule) {
		this.snCheckRule = snCheckRule;
	}

	public String getSnGenRule() {
		return this.snGenRule;
	}

	public void setSnGenRule(String snGenRule) {
		this.snGenRule = snGenRule;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}