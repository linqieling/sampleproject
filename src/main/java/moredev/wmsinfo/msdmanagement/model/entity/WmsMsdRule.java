package moredev.wmsinfo.msdmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_仓库MSD物料管控规则模型
 * @author trainadmin
 * 2024-02-25
 */
@Table("T_WMS_MSD_RULE")
@DataVersion
public class WmsMsdRule implements BaseDomain {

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
	* 烘烤衰减
	*/
	@Column(name = "BAKE_DECAY")
	@JsonProperty("bakeDecay")
	private BigDecimal bakeDecay;
	/**
	* 烘烤总时长(H)
	*/
	@Column(name = "BAKE_LIMIT")
	@JsonProperty("bakeLimit")
	private BigDecimal bakeLimit;
	/**
	* 烘烤次数上限
	*/
	@Column(name = "BAKE_TIMES")
	@JsonProperty("bakeTimes")
	private BigDecimal bakeTimes;
	/**
	* 默认标志
	*/
	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 是否启用
	*/
	@Column(name = "IS_ENABLE", defaultValue = "N")
	@JsonProperty("isEnable")
	private String isEnable;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 温敏等级
	*/
	@Column(name = "MSD_LEVEL")
	@JsonProperty("msdLevel")
	private String msdLevel;
	/**
	* 规则名称
	*/
	@Column(name = "RULE_NAME")
	@JsonProperty("ruleName")
	private String ruleName;
	/**
	* 规则代码
	*/
	@Column(name = "RULE_SN")
	@JsonProperty("ruleSn")
	private String ruleSn;
	/**
	* 元件厚度(MM)
	*/
	@Column(name = "THICKNESS")
	@JsonProperty("thickness")
	private BigDecimal thickness;
	/**
	* 元件厚度下限(mm)
	*/
	@Column(name = "THICKNESS_BOTTOM")
	@JsonProperty("thicknessBottom")
	private BigDecimal thicknessBottom;
	/**
	* 元件厚度上限mm
	*/
	@Column(name = "THICKNESS_TOP")
	@JsonProperty("thicknessTop")
	private BigDecimal thicknessTop;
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

	public BigDecimal getBakeDecay() {
		return this.bakeDecay;
	}

	public void setBakeDecay(BigDecimal bakeDecay) {
		this.bakeDecay = bakeDecay;
	}

	public BigDecimal getBakeLimit() {
		return this.bakeLimit;
	}

	public void setBakeLimit(BigDecimal bakeLimit) {
		this.bakeLimit = bakeLimit;
	}

	public BigDecimal getBakeTimes() {
		return this.bakeTimes;
	}

	public void setBakeTimes(BigDecimal bakeTimes) {
		this.bakeTimes = bakeTimes;
	}

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getIsEnable() {
		return this.isEnable;
	}

	public void setIsEnable(String isEnable) {
		this.isEnable = isEnable;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMsdLevel() {
		return this.msdLevel;
	}

	public void setMsdLevel(String msdLevel) {
		this.msdLevel = msdLevel;
	}

	public String getRuleName() {
		return this.ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public String getRuleSn() {
		return this.ruleSn;
	}

	public void setRuleSn(String ruleSn) {
		this.ruleSn = ruleSn;
	}

	public BigDecimal getThickness() {
		return this.thickness;
	}

	public void setThickness(BigDecimal thickness) {
		this.thickness = thickness;
	}

	public BigDecimal getThicknessBottom() {
		return this.thicknessBottom;
	}

	public void setThicknessBottom(BigDecimal thicknessBottom) {
		this.thicknessBottom = thicknessBottom;
	}

	public BigDecimal getThicknessTop() {
		return this.thicknessTop;
	}

	public void setThicknessTop(BigDecimal thicknessTop) {
		this.thicknessTop = thicknessTop;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}