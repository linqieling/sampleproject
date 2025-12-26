package moredev.configinfo.warehouse.unitgroup.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_计量单位详情表模型
 * @author lcb
 * 2025-06-06
 */
@Table("T_CO_UNIT_GROUP_DETAIL")
@DataVersion
public class CoUnitGroupDetail implements BaseDomain {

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
	* 计量单位组
	*/
	@Column(name = "UNIT_GROUP")
	@JsonProperty("unitGroup")
	private String unitGroup;
	/**
	* 详情描述
	*/
	@Column(name = "UNIT_DESC")
	@JsonProperty("unitDesc")
	private String unitDesc;
	/**
	* 辅助计量数
	*/
	@Column(name = "SUB_QTY")
	@JsonProperty("subQty")
	private BigDecimal subQty;
	/**
	* 辅助计量单位
	*/
	@Column(name = "SUB_UNIT")
	@JsonProperty("subUnit")
	private String subUnit;
	/**
	* 主计量数
	*/
	@Column(name = "MAIN_QTY")
	@JsonProperty("mainQty")
	private BigDecimal mainQty;
	/**
	* 主计量单位
	*/
	@Column(name = "MAIN_UNIT")
	@JsonProperty("mainUnit")
	private String mainUnit;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 是否主单位
	*/
	@Column(name = "IS_BASE_UNIT")
	@JsonProperty("isBaseUnit")
	private String isBaseUnit;
	/**
	* 单位编码
	*/
	@Column(name = "UNIT_CODE")
	@JsonProperty("unitCode")
	private String unitCode;
	/**
	* 舍入模式
	*/
	@Column(name = "ROUND_MODE")
	@JsonProperty("roundMode")
	private String roundMode;
	/**
	* 保留小数位
	*/
	@Column(name = "DECIMAL_PLACES")
	@JsonProperty("decimalPlaces")
	private BigDecimal decimalPlaces;
	/**
	* 计量单位ID
	*/
	@Column(name = "UNIT_ID")
	@JsonProperty("unitId")
	private String unitId;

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

	public String getUnitGroup() {
		return this.unitGroup;
	}

	public void setUnitGroup(String unitGroup) {
		this.unitGroup = unitGroup;
	}

	public String getUnitDesc() {
		return this.unitDesc;
	}

	public void setUnitDesc(String unitDesc) {
		this.unitDesc = unitDesc;
	}

	public BigDecimal getSubQty() {
		return this.subQty;
	}

	public void setSubQty(BigDecimal subQty) {
		this.subQty = subQty;
	}

	public String getSubUnit() {
		return this.subUnit;
	}

	public void setSubUnit(String subUnit) {
		this.subUnit = subUnit;
	}

	public BigDecimal getMainQty() {
		return this.mainQty;
	}

	public void setMainQty(BigDecimal mainQty) {
		this.mainQty = mainQty;
	}

	public String getMainUnit() {
		return this.mainUnit;
	}

	public void setMainUnit(String mainUnit) {
		this.mainUnit = mainUnit;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getIsBaseUnit() {
		return this.isBaseUnit;
	}

	public void setIsBaseUnit(String isBaseUnit) {
		this.isBaseUnit = isBaseUnit;
	}

	public String getUnitCode() {
		return this.unitCode;
	}

	public void setUnitCode(String unitCode) {
		this.unitCode = unitCode;
	}

	public String getRoundMode() {
		return this.roundMode;
	}

	public void setRoundMode(String roundMode) {
		this.roundMode = roundMode;
	}

	public BigDecimal getDecimalPlaces() {
		return this.decimalPlaces;
	}

	public void setDecimalPlaces(BigDecimal decimalPlaces) {
		this.decimalPlaces = decimalPlaces;
	}

	public String getUnitId() {
		return this.unitId;
	}

	public void setUnitId(String unitId) {
		this.unitId = unitId;
	}


}