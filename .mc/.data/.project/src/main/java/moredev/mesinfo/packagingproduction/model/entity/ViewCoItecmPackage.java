package moredev.mesinfo.packagingproduction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：包装物料基础信息虚拟表模型
 * @author lql
 * 2025-01-08
 */
@BussVirtualTable
@DataVersion
public class ViewCoItecmPackage {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* UNIT
	*/
	@BussVirtualColumn(alias = "UNIT")
	@JsonProperty("unit")
	private String unit;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* MEMO
	*/
	@BussVirtualColumn(alias = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 物料ABC类
	*/
	@BussVirtualColumn(alias = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* EDIT_USER
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* EDIT_TIME
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* MASTERID
	*/
	@BussVirtualColumn(alias = "MASTERID")
	@JsonProperty("masterid")
	private BigDecimal masterid;
	/**
	* IS_SPEC
	*/
	@BussVirtualColumn(alias = "IS_SPEC")
	@JsonProperty("isSpec")
	private BigDecimal isSpec;
	/**
	* IS_CUSTOMIZED
	*/
	@BussVirtualColumn(alias = "IS_CUSTOMIZED")
	@JsonProperty("isCustomized")
	private BigDecimal isCustomized;
	/**
	* CUSTOMIZATION_CODE
	*/
	@BussVirtualColumn(alias = "CUSTOMIZATION_CODE")
	@JsonProperty("customizationCode")
	private String customizationCode;
	/**
	* CUSTOMIZATION_NAME
	*/
	@BussVirtualColumn(alias = "CUSTOMIZATION_NAME")
	@JsonProperty("customizationName")
	private String customizationName;
	/**
	* DATA_VERSION
	*/
	@BussVirtualColumn(alias = "DATA_VERSION")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* ERP_CREATE_TIME
	*/
	@BussVirtualColumn(alias = "ERP_CREATE_TIME")
	@JsonProperty("erpCreateTime")
	private Date erpCreateTime;
	/**
	* ERP_EDIT_TIME
	*/
	@BussVirtualColumn(alias = "ERP_EDIT_TIME")
	@JsonProperty("erpEditTime")
	private Date erpEditTime;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* SUP_ITEM_CODE
	*/
	@BussVirtualColumn(alias = "SUP_ITEM_CODE")
	@JsonProperty("supItemCode")
	private String supItemCode;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUnit() {
		return this.unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public BigDecimal getMasterid() {
		return this.masterid;
	}

	public void setMasterid(BigDecimal masterid) {
		this.masterid = masterid;
	}

	public BigDecimal getIsSpec() {
		return this.isSpec;
	}

	public void setIsSpec(BigDecimal isSpec) {
		this.isSpec = isSpec;
	}

	public BigDecimal getIsCustomized() {
		return this.isCustomized;
	}

	public void setIsCustomized(BigDecimal isCustomized) {
		this.isCustomized = isCustomized;
	}

	public String getCustomizationCode() {
		return this.customizationCode;
	}

	public void setCustomizationCode(String customizationCode) {
		this.customizationCode = customizationCode;
	}

	public String getCustomizationName() {
		return this.customizationName;
	}

	public void setCustomizationName(String customizationName) {
		this.customizationName = customizationName;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public Date getErpCreateTime() {
		return this.erpCreateTime;
	}

	public void setErpCreateTime(Date erpCreateTime) {
		this.erpCreateTime = erpCreateTime;
	}

	public Date getErpEditTime() {
		return this.erpEditTime;
	}

	public void setErpEditTime(Date erpEditTime) {
		this.erpEditTime = erpEditTime;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getSupItemCode() {
		return this.supItemCode;
	}

	public void setSupItemCode(String supItemCode) {
		this.supItemCode = supItemCode;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}


}