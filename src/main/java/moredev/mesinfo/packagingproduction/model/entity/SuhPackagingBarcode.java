package moredev.mesinfo.packagingproduction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：包装条码规则配置模型
 * @author lql
 * 2025-04-15
 */
@Table("T_SUH_PACKAGING_BARCODE")
@DataVersion
public class SuhPackagingBarcode implements BaseDomain {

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
	* 条码配置ID
	*/
	@Column(name = "CONFIGURE_ID")
	@JsonProperty("configureId")
	private String configureId;
	/**
	* 条码规则ID
	*/
	@Column(name = "RULE_ID")
	@JsonProperty("ruleId")
	private String ruleId;
	/**
	* 包装产品数
	*/
	@Column(name = "PACKAGE_TOTAL")
	@JsonProperty("packageTotal")
	private BigDecimal packageTotal;
	/**
	* 小包装数
	*/
	@Column(name = "SMALL_PACKAGE")
	@JsonProperty("smallPackage")
	private BigDecimal smallPackage;
	/**
	* 是否气密测试
	*/
	@Column(name = "IS_AIRTIGHT")
	@JsonProperty("isAirtight")
	private String isAirtight;
	/**
	* 是否电测
	*/
	@Column(name = "IS_VOLTAGE")
	@JsonProperty("isVoltage")
	private String isVoltage;
	/**
	* 是否网络测试
	*/
	@Column(name = "IS_NETWORK")
	@JsonProperty("isNetwork")
	private String isNetwork;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* sn长度
	*/
	@Column(name = "SN_LENGTH")
	@JsonProperty("snLength")
	private BigDecimal snLength;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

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

	public String getConfigureId() {
		return this.configureId;
	}

	public void setConfigureId(String configureId) {
		this.configureId = configureId;
	}

	public String getRuleId() {
		return this.ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public BigDecimal getPackageTotal() {
		return this.packageTotal;
	}

	public void setPackageTotal(BigDecimal packageTotal) {
		this.packageTotal = packageTotal;
	}

	public BigDecimal getSmallPackage() {
		return this.smallPackage;
	}

	public void setSmallPackage(BigDecimal smallPackage) {
		this.smallPackage = smallPackage;
	}

	public String getIsAirtight() {
		return this.isAirtight;
	}

	public void setIsAirtight(String isAirtight) {
		this.isAirtight = isAirtight;
	}

	public String getIsVoltage() {
		return this.isVoltage;
	}

	public void setIsVoltage(String isVoltage) {
		this.isVoltage = isVoltage;
	}

	public String getIsNetwork() {
		return this.isNetwork;
	}

	public void setIsNetwork(String isNetwork) {
		this.isNetwork = isNetwork;
	}

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public BigDecimal getSnLength() {
		return this.snLength;
	}

	public void setSnLength(BigDecimal snLength) {
		this.snLength = snLength;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}


}