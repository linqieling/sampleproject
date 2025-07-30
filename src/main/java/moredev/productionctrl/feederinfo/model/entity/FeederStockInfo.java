package moredev.productionctrl.feederinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：FEEDER库存信息模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_FEEDER_STOCK_INFO")
@DataVersion
public class FeederStockInfo implements BaseDomain {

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
	* 当前使用点数
	*/
	@Column(name = "CURRENT_USE_QTY")
	@JsonProperty("currentUseQty")
	private BigDecimal currentUseQty;
	/**
	* FEEDER ID
	*/
	@Column(name = "FEEDER_ID")
	@JsonProperty("feederId")
	private String feederId;
	/**
	* 制具SN
	*/
	@Column(name = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* FEEDER规格
	*/
	@Column(name = "FEEDER_SPEC")
	@JsonProperty("feederSpec")
	private String feederSpec;
	/**
	* FEEDER类型（1 单通道 2 双通道 3 三通道）
	*/
	@Column(name = "FEEDER_TYPE")
	@JsonProperty("feederType")
	private String feederType;
	/**
	* 保养周期
	*/
	@Column(name = "MAINTAIN_DAY")
	@JsonProperty("maintainDay")
	private BigDecimal maintainDay;
	/**
	* 保养点数
	*/
	@Column(name = "MAINTAIN_QTY")
	@JsonProperty("maintainQty")
	private BigDecimal maintainQty;
	/**
	* 保养时间
	*/
	@Column(name = "MAINTAIN_TIME")
	@JsonProperty("maintainTime")
	private Date maintainTime;
	/**
	* 保养操作人
	*/
	@Column(name = "MAINTAIN_USER")
	@JsonProperty("maintainUser")
	private String maintainUser;
	/**
	* 使用周期上限
	*/
	@Column(name = "MAX_USE_DAY")
	@JsonProperty("maxUseDay")
	private BigDecimal maxUseDay;
	/**
	* 使用点数上限
	*/
	@Column(name = "MAX_USE_QTY")
	@JsonProperty("maxUseQty")
	private BigDecimal maxUseQty;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 生产日期
	*/
	@Column(name = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private Date productDate;
	/**
	* 提醒周期
	*/
	@Column(name = "REMAIN_DAY")
	@JsonProperty("remainDay")
	private BigDecimal remainDay;
	/**
	* 提醒点数
	*/
	@Column(name = "REMAIN_QTY")
	@JsonProperty("remainQty")
	private BigDecimal remainQty;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 标签模板
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 累计使用点数
	*/
	@Column(name = "TOTAL_USE_QTY")
	@JsonProperty("totalUseQty")
	private BigDecimal totalUseQty;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 新增方式
	*/
	@Column(name = "ADD_TYPE")
	@JsonProperty("addType")
	private String addType;
	/**
	* 保养状态
	*/
	@BussVirtualColumn(alias = "MAINTAIN_STATE")
	@JsonProperty("maintainState")
	private String maintainState;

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

	public BigDecimal getCurrentUseQty() {
		return this.currentUseQty;
	}

	public void setCurrentUseQty(BigDecimal currentUseQty) {
		this.currentUseQty = currentUseQty;
	}

	public String getFeederId() {
		return this.feederId;
	}

	public void setFeederId(String feederId) {
		this.feederId = feederId;
	}

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public String getFeederSpec() {
		return this.feederSpec;
	}

	public void setFeederSpec(String feederSpec) {
		this.feederSpec = feederSpec;
	}

	public String getFeederType() {
		return this.feederType;
	}

	public void setFeederType(String feederType) {
		this.feederType = feederType;
	}

	public BigDecimal getMaintainDay() {
		return this.maintainDay;
	}

	public void setMaintainDay(BigDecimal maintainDay) {
		this.maintainDay = maintainDay;
	}

	public BigDecimal getMaintainQty() {
		return this.maintainQty;
	}

	public void setMaintainQty(BigDecimal maintainQty) {
		this.maintainQty = maintainQty;
	}

	public Date getMaintainTime() {
		return this.maintainTime;
	}

	public void setMaintainTime(Date maintainTime) {
		this.maintainTime = maintainTime;
	}

	public String getMaintainUser() {
		return this.maintainUser;
	}

	public void setMaintainUser(String maintainUser) {
		this.maintainUser = maintainUser;
	}

	public BigDecimal getMaxUseDay() {
		return this.maxUseDay;
	}

	public void setMaxUseDay(BigDecimal maxUseDay) {
		this.maxUseDay = maxUseDay;
	}

	public BigDecimal getMaxUseQty() {
		return this.maxUseQty;
	}

	public void setMaxUseQty(BigDecimal maxUseQty) {
		this.maxUseQty = maxUseQty;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Date getProductDate() {
		return this.productDate;
	}

	public void setProductDate(Date productDate) {
		this.productDate = productDate;
	}

	public BigDecimal getRemainDay() {
		return this.remainDay;
	}

	public void setRemainDay(BigDecimal remainDay) {
		this.remainDay = remainDay;
	}

	public BigDecimal getRemainQty() {
		return this.remainQty;
	}

	public void setRemainQty(BigDecimal remainQty) {
		this.remainQty = remainQty;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public BigDecimal getTotalUseQty() {
		return this.totalUseQty;
	}

	public void setTotalUseQty(BigDecimal totalUseQty) {
		this.totalUseQty = totalUseQty;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getAddType() {
		return this.addType;
	}

	public void setAddType(String addType) {
		this.addType = addType;
	}

	public String getMaintainState() {
		return this.maintainState;
	}

	public void setMaintainState(String maintainState) {
		this.maintainState = maintainState;
	}


}