package moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：物料基础信息表模型
 * @author lql
 * 2025-12-12
 */
@Table("T_CO_ITEM")
@DataVersion
public class CoItem implements BaseDomain {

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
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 客户料号
	*/
	@Column(name = "SUP_ITEM_CODE")
	@JsonProperty("supItemCode")
	private String supItemCode;
	/**
	* ERP创建时间
	*/
	@Column(name = "ERP_CREATE_TIME")
	@JsonProperty("erpCreateTime")
	private Date erpCreateTime;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* ERP数据ID
	*/
	@Column(name = "MASTERID")
	@JsonProperty("masterid")
	private BigDecimal masterid;
	/**
	* 是否启用定制件
	*/
	@Column(name = "IS_CUSTOMIZED")
	@JsonProperty("isCustomized")
	private BigDecimal isCustomized;
	/**
	* 捷翼号
	*/
	@Column(name = "JY_NO")
	@JsonProperty("jyNo")
	private String jyNo;
	/**
	* 是否启用指定规格
	*/
	@Column(name = "IS_SPEC")
	@JsonProperty("isSpec")
	private BigDecimal isSpec;
	/**
	* 定制件编码
	*/
	@Column(name = "CUSTOMIZATION_CODE")
	@JsonProperty("customizationCode")
	private String customizationCode;
	/**
	* 客户ksk（包装外箱用）
	*/
	@Column(name = "KSK")
	@JsonProperty("ksk")
	private String ksk;
	/**
	* 单位
	*/
	@Column(name = "UNIT")
	@JsonProperty("unit")
	private String unit;
	/**
	* 定制件名称
	*/
	@Column(name = "CUSTOMIZATION_NAME")
	@JsonProperty("customizationName")
	private String customizationName;
	/**
	* 物料ABC类
	*/
	@Column(name = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* ERP修改日期
	*/
	@Column(name = "ERP_EDIT_TIME")
	@JsonProperty("erpEditTime")
	private Date erpEditTime;
	/**
	* 类型
	*/
	@Column(name = "CONTROL_TYPE")
	@JsonProperty("controlType")
	private String controlType;
	/**
	* 标准包装数
	*/
	@Column(name = "PACK_NUM")
	@JsonProperty("packNum")
	private BigDecimal packNum;
	/**
	* 重量下限
	*/
	@Column(name = "MIN_WEIGHT")
	@JsonProperty("minWeight")
	private BigDecimal minWeight;
	/**
	* 重量上限
	*/
	@Column(name = "MAX_WEIGHT")
	@JsonProperty("maxWeight")
	private BigDecimal maxWeight;
	/**
	* 供应商料号
	*/
	@Column(name = "SUP_CODE")
	@JsonProperty("supCode")
	private String supCode;
	/**
	* 打印标签版本号
	*/
	@Column(name = "PRINT_VERSION")
	@JsonProperty("printVersion")
	private String printVersion;
	/**
	* 远峰对标机型号
	*/
	@Column(name = "LABEL_MODEL")
	@JsonProperty("labelModel")
	private String labelModel;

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

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getSupItemCode() {
		return this.supItemCode;
	}

	public void setSupItemCode(String supItemCode) {
		this.supItemCode = supItemCode;
	}

	public Date getErpCreateTime() {
		return this.erpCreateTime;
	}

	public void setErpCreateTime(Date erpCreateTime) {
		this.erpCreateTime = erpCreateTime;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public BigDecimal getMasterid() {
		return this.masterid;
	}

	public void setMasterid(BigDecimal masterid) {
		this.masterid = masterid;
	}

	public BigDecimal getIsCustomized() {
		return this.isCustomized;
	}

	public void setIsCustomized(BigDecimal isCustomized) {
		this.isCustomized = isCustomized;
	}

	public String getJyNo() {
		return this.jyNo;
	}

	public void setJyNo(String jyNo) {
		this.jyNo = jyNo;
	}

	public BigDecimal getIsSpec() {
		return this.isSpec;
	}

	public void setIsSpec(BigDecimal isSpec) {
		this.isSpec = isSpec;
	}

	public String getCustomizationCode() {
		return this.customizationCode;
	}

	public void setCustomizationCode(String customizationCode) {
		this.customizationCode = customizationCode;
	}

	public String getKsk() {
		return this.ksk;
	}

	public void setKsk(String ksk) {
		this.ksk = ksk;
	}

	public String getUnit() {
		return this.unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getCustomizationName() {
		return this.customizationName;
	}

	public void setCustomizationName(String customizationName) {
		this.customizationName = customizationName;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public Date getErpEditTime() {
		return this.erpEditTime;
	}

	public void setErpEditTime(Date erpEditTime) {
		this.erpEditTime = erpEditTime;
	}

	public String getControlType() {
		return this.controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public BigDecimal getPackNum() {
		return this.packNum;
	}

	public void setPackNum(BigDecimal packNum) {
		this.packNum = packNum;
	}

	public BigDecimal getMinWeight() {
		return this.minWeight;
	}

	public void setMinWeight(BigDecimal minWeight) {
		this.minWeight = minWeight;
	}

	public BigDecimal getMaxWeight() {
		return this.maxWeight;
	}

	public void setMaxWeight(BigDecimal maxWeight) {
		this.maxWeight = maxWeight;
	}

	public String getSupCode() {
		return this.supCode;
	}

	public void setSupCode(String supCode) {
		this.supCode = supCode;
	}

	public String getPrintVersion() {
		return this.printVersion;
	}

	public void setPrintVersion(String printVersion) {
		this.printVersion = printVersion;
	}

	public String getLabelModel() {
		return this.labelModel;
	}

	public void setLabelModel(String labelModel) {
		this.labelModel = labelModel;
	}


}