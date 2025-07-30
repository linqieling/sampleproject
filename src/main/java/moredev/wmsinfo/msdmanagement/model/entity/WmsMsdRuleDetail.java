package moredev.wmsinfo.msdmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_MSD物料管控规则明细模型
 * @author trainadmin
 * 2024-02-25
 */
@Table("T_WMS_MSD_RULE_DETAIL")
@DataVersion
public class WmsMsdRuleDetail implements BaseDomain {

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
	* 偏差温度
	*/
	@Column(name = "BAKE_DEVIATION")
	@JsonProperty("bakeDeviation")
	private BigDecimal bakeDeviation;
	/**
	* 烘烤下限(H)
	*/
	@Column(name = "BAKE_LOWER_LIMIT")
	@JsonProperty("bakeLowerLimit")
	private BigDecimal bakeLowerLimit;
	/**
	* 烘烤温度
	*/
	@Column(name = "BAKE_TEMP")
	@JsonProperty("bakeTemp")
	private BigDecimal bakeTemp;
	/**
	* 烘烤上限(H)
	*/
	@Column(name = "BAKE_UPPER_LIMIT")
	@JsonProperty("bakeUpperLimit")
	private BigDecimal bakeUpperLimit;
	/**
	* 暴露时长下限
	*/
	@Column(name = "EXPOSURE_LOWER_LIMIT")
	@JsonProperty("exposureLowerLimit")
	private BigDecimal exposureLowerLimit;
	/**
	* 暴露时长上限
	*/
	@Column(name = "EXPOSURE_UPPER_LIMIT")
	@JsonProperty("exposureUpperLimit")
	private BigDecimal exposureUpperLimit;
	/**
	* MSD管控规则ID
	*/
	@Column(name = "RULE_ID")
	@JsonProperty("ruleId")
	private String ruleId;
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

	public BigDecimal getBakeDeviation() {
		return this.bakeDeviation;
	}

	public void setBakeDeviation(BigDecimal bakeDeviation) {
		this.bakeDeviation = bakeDeviation;
	}

	public BigDecimal getBakeLowerLimit() {
		return this.bakeLowerLimit;
	}

	public void setBakeLowerLimit(BigDecimal bakeLowerLimit) {
		this.bakeLowerLimit = bakeLowerLimit;
	}

	public BigDecimal getBakeTemp() {
		return this.bakeTemp;
	}

	public void setBakeTemp(BigDecimal bakeTemp) {
		this.bakeTemp = bakeTemp;
	}

	public BigDecimal getBakeUpperLimit() {
		return this.bakeUpperLimit;
	}

	public void setBakeUpperLimit(BigDecimal bakeUpperLimit) {
		this.bakeUpperLimit = bakeUpperLimit;
	}

	public BigDecimal getExposureLowerLimit() {
		return this.exposureLowerLimit;
	}

	public void setExposureLowerLimit(BigDecimal exposureLowerLimit) {
		this.exposureLowerLimit = exposureLowerLimit;
	}

	public BigDecimal getExposureUpperLimit() {
		return this.exposureUpperLimit;
	}

	public void setExposureUpperLimit(BigDecimal exposureUpperLimit) {
		this.exposureUpperLimit = exposureUpperLimit;
	}

	public String getRuleId() {
		return this.ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}