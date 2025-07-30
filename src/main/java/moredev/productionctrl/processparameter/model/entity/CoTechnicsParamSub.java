package moredev.productionctrl.processparameter.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_产品工艺参数设置详情表模型
 * @author suh
 * 2025-04-29
 */
@Table("T_CO_TECHNICS_PARAM_SUB")
@DataVersion
public class CoTechnicsParamSub implements BaseDomain {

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
	* 工序代码
	*/
	@Column(name = "GROUP_PARAM_ID")
	@JsonProperty("groupParamId")
	private String groupParamId;
	/**
	* 是否显示
	*/
	@Column(name = "IS_DISPLAY")
	@JsonProperty("isDisplay")
	private String isDisplay;
	/**
	* 上限值
	*/
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	/**
	* 下限值
	*/
	@Column(name = "MIN_VALUE")
	@JsonProperty("minValue")
	private String minValue;
	/**
	* 参数属性
	*/
	@Column(name = "PARAM_ATTR")
	@JsonProperty("paramAttr")
	private String paramAttr;
	/**
	* 参数编码
	*/
	@Column(name = "PARAM_CODE")
	@JsonProperty("paramCode")
	private String paramCode;
	/**
	* 主表ID
	*/
	@Column(name = "PARAM_ID")
	@JsonProperty("paramId")
	private String paramId;
	/**
	* 值域
	*/
	@Column(name = "PARAM_RANGE")
	@JsonProperty("paramRange")
	private String paramRange;
	/**
	* 单位
	*/
	@Column(name = "PARAM_UNIT")
	@JsonProperty("paramUnit")
	private String paramUnit;
	/**
	* 参考值
	*/
	@Column(name = "REFERENCE_VALUE")
	@JsonProperty("referenceValue")
	private String referenceValue;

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

	public String getGroupParamId() {
		return this.groupParamId;
	}

	public void setGroupParamId(String groupParamId) {
		this.groupParamId = groupParamId;
	}

	public String getIsDisplay() {
		return this.isDisplay;
	}

	public void setIsDisplay(String isDisplay) {
		this.isDisplay = isDisplay;
	}

	public String getMaxValue() {
		return this.maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public String getMinValue() {
		return this.minValue;
	}

	public void setMinValue(String minValue) {
		this.minValue = minValue;
	}

	public String getParamAttr() {
		return this.paramAttr;
	}

	public void setParamAttr(String paramAttr) {
		this.paramAttr = paramAttr;
	}

	public String getParamCode() {
		return this.paramCode;
	}

	public void setParamCode(String paramCode) {
		this.paramCode = paramCode;
	}

	public String getParamId() {
		return this.paramId;
	}

	public void setParamId(String paramId) {
		this.paramId = paramId;
	}

	public String getParamRange() {
		return this.paramRange;
	}

	public void setParamRange(String paramRange) {
		this.paramRange = paramRange;
	}

	public String getParamUnit() {
		return this.paramUnit;
	}

	public void setParamUnit(String paramUnit) {
		this.paramUnit = paramUnit;
	}

	public String getReferenceValue() {
		return this.referenceValue;
	}

	public void setReferenceValue(String referenceValue) {
		this.referenceValue = referenceValue;
	}


}