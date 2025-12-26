package moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：物料替代方案主表模型
 * @author hqj
 * 2025-04-07
 */
@Table("T_CO_ALTERNATICE_SOLUTIONS")
@DataVersion
public class CoAlternaticeSolutions implements BaseDomain {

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
	* 方案编号
	*/
	@Column(name = "SCHEME_NO")
	@JsonProperty("schemeNo")
	private String schemeNo;
	/**
	* 是否启用
	*/
	@Column(name = "IS_ENABLE")
	@JsonProperty("isEnable")
	private String isEnable;
	/**
	* 永久有效
	*/
	@Column(name = "IS_PERMANENT")
	@JsonProperty("isPermanent")
	private String isPermanent;
	/**
	* 有效开始日期
	*/
	@Column(name = "EFFECTIVE_START_DATE")
	@JsonProperty("effectiveStartDate")
	private Date effectiveStartDate;
	/**
	* 有效结束日期
	*/
	@Column(name = "EFFECTIVE_END_DATE")
	@JsonProperty("effectiveEndDate")
	private Date effectiveEndDate;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 替代类型
	*/
	@Column(name = "SUBSTITUTION_TYPE")
	@JsonProperty("substitutionType")
	private String substitutionType;
	/**
	* 替代范围
	*/
	@Column(name = "ALTERNATIVE_SCOPE")
	@JsonProperty("alternativeScope")
	private String alternativeScope;
	/**
	* 方案名称
	*/
	@Column(name = "SCHEME_NAME")
	@JsonProperty("schemeName")
	private String schemeName;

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

	public String getSchemeNo() {
		return this.schemeNo;
	}

	public void setSchemeNo(String schemeNo) {
		this.schemeNo = schemeNo;
	}

	public String getIsEnable() {
		return this.isEnable;
	}

	public void setIsEnable(String isEnable) {
		this.isEnable = isEnable;
	}

	public String getIsPermanent() {
		return this.isPermanent;
	}

	public void setIsPermanent(String isPermanent) {
		this.isPermanent = isPermanent;
	}

	public Date getEffectiveStartDate() {
		return this.effectiveStartDate;
	}

	public void setEffectiveStartDate(Date effectiveStartDate) {
		this.effectiveStartDate = effectiveStartDate;
	}

	public Date getEffectiveEndDate() {
		return this.effectiveEndDate;
	}

	public void setEffectiveEndDate(Date effectiveEndDate) {
		this.effectiveEndDate = effectiveEndDate;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getSubstitutionType() {
		return this.substitutionType;
	}

	public void setSubstitutionType(String substitutionType) {
		this.substitutionType = substitutionType;
	}

	public String getAlternativeScope() {
		return this.alternativeScope;
	}

	public void setAlternativeScope(String alternativeScope) {
		this.alternativeScope = alternativeScope;
	}

	public String getSchemeName() {
		return this.schemeName;
	}

	public void setSchemeName(String schemeName) {
		this.schemeName = schemeName;
	}


}