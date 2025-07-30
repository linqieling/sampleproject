package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：检验单抽样方案项目类型信息子表模型
 * @author cjf
 * 2024-02-25
 */
@Table("T_QM_INSPECT_SCHEME_INFO_SUB")
@DataVersion
public class QmInspectSchemeInfoSub implements BaseDomain {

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
	* 主表ID
	*/
	@Column(name = "MAIN_ID")
	@JsonProperty("mainId")
	private String mainId;
	/**
	* 不良等级数据字典:ERROR_LEVEL
	*/
	@Column(name = "ERROR_LEVEL")
	@JsonProperty("errorLevel")
	private String errorLevel;
	/**
	* AQL值
	*/
	@Column(name = "AQL_VALUE")
	@JsonProperty("aqlValue")
	private BigDecimal aqlValue;
	/**
	* RE值
	*/
	@Column(name = "RE_VALUE")
	@JsonProperty("reValue")
	private BigDecimal reValue;
	/**
	* AC值
	*/
	@Column(name = "AC_VALUE")
	@JsonProperty("acValue")
	private BigDecimal acValue;
	/**
	* 不良数量
	*/
	@Column(name = "ERROR_QTY")
	@JsonProperty("errorQty")
	private BigDecimal errorQty;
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

	public String getMainId() {
		return this.mainId;
	}

	public void setMainId(String mainId) {
		this.mainId = mainId;
	}

	public String getErrorLevel() {
		return this.errorLevel;
	}

	public void setErrorLevel(String errorLevel) {
		this.errorLevel = errorLevel;
	}

	public BigDecimal getAqlValue() {
		return this.aqlValue;
	}

	public void setAqlValue(BigDecimal aqlValue) {
		this.aqlValue = aqlValue;
	}

	public BigDecimal getReValue() {
		return this.reValue;
	}

	public void setReValue(BigDecimal reValue) {
		this.reValue = reValue;
	}

	public BigDecimal getAcValue() {
		return this.acValue;
	}

	public void setAcValue(BigDecimal acValue) {
		this.acValue = acValue;
	}

	public BigDecimal getErrorQty() {
		return this.errorQty;
	}

	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}