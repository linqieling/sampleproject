package moredev.productionctrl.jigmodel.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：工装库存信息模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_JIG_STOCK_INFO")
@DataVersion
public class JigStockInfo implements BaseDomain {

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
	* 入库操作人
	*/
	@Column(name = "INSTOCK_EMP")
	@JsonProperty("instockEmp")
	private String instockEmp;
	/**
	* 入库时间
	*/
	@Column(name = "INSTOCK_TIME")
	@JsonProperty("instockTime")
	private Date instockTime;
	/**
	* 工装料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 工装名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 工装SN
	*/
	@Column(name = "JIG_SN")
	@JsonProperty("jigSn")
	private String jigSn;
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
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 采购单ID
	*/
	@Column(name = "PO_DOC_ID")
	@JsonProperty("poDocId")
	private String poDocId;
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
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 供应商ID
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 标签模板
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 累计使用次数
	*/
	@Column(name = "TOTAL_USE_COUNT")
	@JsonProperty("totalUseCount")
	private BigDecimal totalUseCount;
	/**
	* 当前使用次数
	*/
	@Column(name = "USE_COUNT")
	@JsonProperty("useCount")
	private BigDecimal useCount;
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

	public String getInstockEmp() {
		return this.instockEmp;
	}

	public void setInstockEmp(String instockEmp) {
		this.instockEmp = instockEmp;
	}

	public Date getInstockTime() {
		return this.instockTime;
	}

	public void setInstockTime(Date instockTime) {
		this.instockTime = instockTime;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getJigSn() {
		return this.jigSn;
	}

	public void setJigSn(String jigSn) {
		this.jigSn = jigSn;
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

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getPoDocId() {
		return this.poDocId;
	}

	public void setPoDocId(String poDocId) {
		this.poDocId = poDocId;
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

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public BigDecimal getTotalUseCount() {
		return this.totalUseCount;
	}

	public void setTotalUseCount(BigDecimal totalUseCount) {
		this.totalUseCount = totalUseCount;
	}

	public BigDecimal getUseCount() {
		return this.useCount;
	}

	public void setUseCount(BigDecimal useCount) {
		this.useCount = useCount;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}