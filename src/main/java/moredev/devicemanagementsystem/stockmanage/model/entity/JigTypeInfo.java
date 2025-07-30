package moredev.devicemanagementsystem.stockmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_工装建档类型表模型
 * @author wy
 * 2024-02-25
 */
@Table("T_JIG_TYPE_INFO")
@DataVersion
public class JigTypeInfo implements BaseDomain {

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
	* 工装料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 工装名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 工装类型
	*/
	@Column(name = "JIG_TYPE")
	@JsonProperty("jigType")
	private String jigType;
	/**
	* 保养次数
	*/
	@Column(name = "MAINTAIN_COUNT")
	@JsonProperty("maintainCount")
	private BigDecimal maintainCount;
	/**
	* 保养周期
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
	* 保养提醒次数
	*/
	@Column(name = "REMIND_COUNT")
	@JsonProperty("remindCount")
	private BigDecimal remindCount;
	/**
	* 保养提醒天数
	*/
	@Column(name = "REMIND_DAY")
	@JsonProperty("remindDay")
	private BigDecimal remindDay;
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
	* 登录名
	*/
	@Column(name = "T2_LOGIN_NAME")
	@JsonProperty("t2LoginName")
	private String t2LoginName;
	/**
	* 修改人登录名
	*/
	@Column(name = "T3_LOGIN_NAME")
	@JsonProperty("t3LoginName")
	private String t3LoginName;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 工装料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;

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

	public String getJigType() {
		return this.jigType;
	}

	public void setJigType(String jigType) {
		this.jigType = jigType;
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

	public String getT2LoginName() {
		return this.t2LoginName;
	}

	public void setT2LoginName(String t2LoginName) {
		this.t2LoginName = t2LoginName;
	}

	public String getT3LoginName() {
		return this.t3LoginName;
	}

	public void setT3LoginName(String t3LoginName) {
		this.t3LoginName = t3LoginName;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}


}