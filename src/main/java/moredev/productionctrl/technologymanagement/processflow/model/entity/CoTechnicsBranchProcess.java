package moredev.productionctrl.technologymanagement.processflow.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：分支工序半成品记录模型
 * @author ztf
 * 2024-02-25
 */
@Table("T_CO_TECHNICS_BRANCH_PROCESS")
@DataVersion
public class CoTechnicsBranchProcess implements BaseDomain {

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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 工艺ID
	*/
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* 工序ID
	*/
	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 工序编码
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 工序名称
	*/
	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 半成品料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 条码规则ID
	*/
	@Column(name = "BARCODE_ID")
	@JsonProperty("barcodeId")
	private String barcodeId;
	/**
	* 批次数量
	*/
	@Column(name = "BATCH_QUANTITY")
	@JsonProperty("batchQuantity")
	private BigDecimal batchQuantity;
	/**
	* 需求数量
	*/
	@Column(name = "DEMAND_COUNT")
	@JsonProperty("demandCount")
	private BigDecimal demandCount;
	/**
	* 关键物料个体规则ID
	*/
	@Column(name = "TECH_ITEM_RULE_ID")
	@JsonProperty("techItemRuleId")
	private String techItemRuleId;
	/**
	* 关键物料管控ID
	*/
	@Column(name = "TECH_ITEM_ID")
	@JsonProperty("techItemId")
	private String techItemId;
	/**
	* 半成品产品ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getBarcodeId() {
		return this.barcodeId;
	}

	public void setBarcodeId(String barcodeId) {
		this.barcodeId = barcodeId;
	}

	public BigDecimal getBatchQuantity() {
		return this.batchQuantity;
	}

	public void setBatchQuantity(BigDecimal batchQuantity) {
		this.batchQuantity = batchQuantity;
	}

	public BigDecimal getDemandCount() {
		return this.demandCount;
	}

	public void setDemandCount(BigDecimal demandCount) {
		this.demandCount = demandCount;
	}

	public String getTechItemRuleId() {
		return this.techItemRuleId;
	}

	public void setTechItemRuleId(String techItemRuleId) {
		this.techItemRuleId = techItemRuleId;
	}

	public String getTechItemId() {
		return this.techItemId;
	}

	public void setTechItemId(String techItemId) {
		this.techItemId = techItemId;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}


}