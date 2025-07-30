package moredev.productionctrl.technologymanagement.techitem.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：关键物料设置详情表模型
 * @author ljl
 * 2025-07-28
 */
@Table("T_CO_TECH_ITEM_SUB")
@DataVersion
public class CoTechItemSub implements BaseDomain {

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
	* 组立顺序
	*/
	@Column(name = "ASSY_SEQ")
	@JsonProperty("assySeq")
	private BigDecimal assySeq;
	/**
	* 条码规则
	*/
	@Column(name = "BARCODE_RULE")
	@JsonProperty("barcodeRule")
	private String barcodeRule;
	/**
	* 管控数量
	*/
	@Column(name = "CONTROL_QTY")
	@JsonProperty("controlQty")
	private BigDecimal controlQty;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 物料来源
	*/
	@Column(name = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;
	/**
	* 物料类型
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 印刷机型号
	*/
	@Column(name = "PRINT_TYPE")
	@JsonProperty("printType")
	private String printType;
	/**
	* 管控提示
	*/
	@Column(name = "TIPS_MSG")
	@JsonProperty("tipsMsg")
	private String tipsMsg;
	/**
	* 主表ID
	*/
	@Column(name = "TI_ID")
	@JsonProperty("tiId")
	private String tiId;
	/**
	* 使用次数
	*/
	@Column(name = "USE_QTY")
	@JsonProperty("useQty")
	private BigDecimal useQty;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 可选物料(Y/N)
	*/
	@Column(name = "IS_OPTIONAL", defaultValue = "Y")
	@JsonProperty("isOptional")
	private String isOptional;
	/**
	* 规则名称
	*/
	@BussVirtualColumn(alias = "RULE_NAME")
	@JsonProperty("ruleName")
	private String ruleName;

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

	public BigDecimal getAssySeq() {
		return this.assySeq;
	}

	public void setAssySeq(BigDecimal assySeq) {
		this.assySeq = assySeq;
	}

	public String getBarcodeRule() {
		return this.barcodeRule;
	}

	public void setBarcodeRule(String barcodeRule) {
		this.barcodeRule = barcodeRule;
	}

	public BigDecimal getControlQty() {
		return this.controlQty;
	}

	public void setControlQty(BigDecimal controlQty) {
		this.controlQty = controlQty;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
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

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getPrintType() {
		return this.printType;
	}

	public void setPrintType(String printType) {
		this.printType = printType;
	}

	public String getTipsMsg() {
		return this.tipsMsg;
	}

	public void setTipsMsg(String tipsMsg) {
		this.tipsMsg = tipsMsg;
	}

	public String getTiId() {
		return this.tiId;
	}

	public void setTiId(String tiId) {
		this.tiId = tiId;
	}

	public BigDecimal getUseQty() {
		return this.useQty;
	}

	public void setUseQty(BigDecimal useQty) {
		this.useQty = useQty;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getIsOptional() {
		return this.isOptional;
	}

	public void setIsOptional(String isOptional) {
		this.isOptional = isOptional;
	}

	public String getRuleName() {
		return this.ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}


}