package moredev.productionctrl.technology.productconfiguration.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品料号配置信息模型
 * @author csj
 * 2024-02-25
 */
@Table("T_CO_MODEL_INFO")
@DataVersion
public class CoModelInfo implements BaseDomain {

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
	* 老化时长（H）
	*/
	@Column(name = "AGING_TIME")
	@JsonProperty("agingTime")
	private BigDecimal agingTime;
	/**
	* 管控类型
	*/
	@Column(name = "CONTROL_TYPE")
	@JsonProperty("controlType")
	private String controlType;
	/**
	* 是否默认（Y或N）
	*/
	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 喷码标准工时（H）
	*/
	@Column(name = "JETCODE_TIME")
	@JsonProperty("jetcodeTime")
	private BigDecimal jetcodeTime;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 产品料号
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 产品版本
	*/
	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 维修周期预警（H）
	*/
	@Column(name = "REPAIR_ALARM_TIME")
	@JsonProperty("repairAlarmTime")
	private BigDecimal repairAlarmTime;
	/**
	* 维修周期（H）
	*/
	@Column(name = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private BigDecimal repairTime;
	/**
	* 产品标准重量（G）
	*/
	@Column(name = "WEIGHT")
	@JsonProperty("weight")
	private BigDecimal weight;
	/**
	* 重量偏差范围（%）
	*/
	@Column(name = "WEIGHT_RANGE")
	@JsonProperty("weightRange")
	private BigDecimal weightRange;
	/**
	* 产品_BOM_ID
	*/
	@Column(name = "MODEL_ID")
	@JsonProperty("modelId")
	private String modelId;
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

	public BigDecimal getAgingTime() {
		return this.agingTime;
	}

	public void setAgingTime(BigDecimal agingTime) {
		this.agingTime = agingTime;
	}

	public String getControlType() {
		return this.controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public BigDecimal getJetcodeTime() {
		return this.jetcodeTime;
	}

	public void setJetcodeTime(BigDecimal jetcodeTime) {
		this.jetcodeTime = jetcodeTime;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public BigDecimal getRepairAlarmTime() {
		return this.repairAlarmTime;
	}

	public void setRepairAlarmTime(BigDecimal repairAlarmTime) {
		this.repairAlarmTime = repairAlarmTime;
	}

	public BigDecimal getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(BigDecimal repairTime) {
		this.repairTime = repairTime;
	}

	public BigDecimal getWeight() {
		return this.weight;
	}

	public void setWeight(BigDecimal weight) {
		this.weight = weight;
	}

	public BigDecimal getWeightRange() {
		return this.weightRange;
	}

	public void setWeightRange(BigDecimal weightRange) {
		this.weightRange = weightRange;
	}

	public String getModelId() {
		return this.modelId;
	}

	public void setModelId(String modelId) {
		this.modelId = modelId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}