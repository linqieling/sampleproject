package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：循环盘点方案基础表模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WMS_INVENTORY_TACTICS")
@DataVersion
public class WmsInventoryTactics implements BaseDomain {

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
	* 物料ABC类 数据字典ABC_TYPE
	*/
	@Column(name = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 周期数 第几个周期
	*/
	@Column(name = "CYCLE_TIMES")
	@JsonProperty("cycleTimes")
	private BigDecimal cycleTimes;
	/**
	* 盘点模式 数据字典INV_MODE
	*/
	@Column(name = "INV_MODE")
	@JsonProperty("invMode")
	private String invMode;
	/**
	* 盘点范围 数据字典INV_RANGE
	*/
	@Column(name = "INV_RANGE")
	@JsonProperty("invRange")
	private String invRange;
	/**
	* 盘点周期
	*/
	@Column(name = "INV_SYCLE")
	@JsonProperty("invSycle")
	private BigDecimal invSycle;
	/**
	* 盘点方式 数据字典INV_WAY
	*/
	@Column(name = "INV_WAY")
	@JsonProperty("invWay")
	private String invWay;
	/**
	* 是否区分仓库 YN
	*/
	@Column(name = "IS_DTF_WH")
	@JsonProperty("isDtfWh")
	private String isDtfWh;
	/**
	* 是否有效 YN
	*/
	@Column(name = "IS_VAILD")
	@JsonProperty("isVaild")
	private String isVaild;
	/**
	* 物料分组 数据字典ITEM_GENRE
	*/
	@Column(name = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 最后生成盘点单时间
	*/
	@Column(name = "LAST_TRRIGER_TIME")
	@JsonProperty("lastTrrigerTime")
	private Date lastTrrigerTime;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 提醒方式 数据字典REMIND_TYPE
	*/
	@Column(name = "REMIND_TYPE")
	@JsonProperty("remindType")
	private String remindType;
	/**
	* 在库时长 天
	*/
	@Column(name = "STOCK_DURATION")
	@JsonProperty("stockDuration")
	private BigDecimal stockDuration;
	/**
	* 盘点方案名称
	*/
	@Column(name = "TACTICS_NAME")
	@JsonProperty("tacticsName")
	private String tacticsName;
	/**
	* 盘点方案UUID 随方案内容变更
	*/
	@Column(name = "TACTICS_UUID")
	@JsonProperty("tacticsUuid")
	private String tacticsUuid;
	/**
	* 仓库ID
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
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

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public BigDecimal getCycleTimes() {
		return this.cycleTimes;
	}

	public void setCycleTimes(BigDecimal cycleTimes) {
		this.cycleTimes = cycleTimes;
	}

	public String getInvMode() {
		return this.invMode;
	}

	public void setInvMode(String invMode) {
		this.invMode = invMode;
	}

	public String getInvRange() {
		return this.invRange;
	}

	public void setInvRange(String invRange) {
		this.invRange = invRange;
	}

	public BigDecimal getInvSycle() {
		return this.invSycle;
	}

	public void setInvSycle(BigDecimal invSycle) {
		this.invSycle = invSycle;
	}

	public String getInvWay() {
		return this.invWay;
	}

	public void setInvWay(String invWay) {
		this.invWay = invWay;
	}

	public String getIsDtfWh() {
		return this.isDtfWh;
	}

	public void setIsDtfWh(String isDtfWh) {
		this.isDtfWh = isDtfWh;
	}

	public String getIsVaild() {
		return this.isVaild;
	}

	public void setIsVaild(String isVaild) {
		this.isVaild = isVaild;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public Date getLastTrrigerTime() {
		return this.lastTrrigerTime;
	}

	public void setLastTrrigerTime(Date lastTrrigerTime) {
		this.lastTrrigerTime = lastTrrigerTime;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getRemindType() {
		return this.remindType;
	}

	public void setRemindType(String remindType) {
		this.remindType = remindType;
	}

	public BigDecimal getStockDuration() {
		return this.stockDuration;
	}

	public void setStockDuration(BigDecimal stockDuration) {
		this.stockDuration = stockDuration;
	}

	public String getTacticsName() {
		return this.tacticsName;
	}

	public void setTacticsName(String tacticsName) {
		this.tacticsName = tacticsName;
	}

	public String getTacticsUuid() {
		return this.tacticsUuid;
	}

	public void setTacticsUuid(String tacticsUuid) {
		this.tacticsUuid = tacticsUuid;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}