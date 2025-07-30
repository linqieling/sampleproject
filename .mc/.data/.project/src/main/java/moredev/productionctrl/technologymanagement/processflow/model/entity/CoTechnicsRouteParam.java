package moredev.productionctrl.technologymanagement.processflow.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：工艺流程管控参数模型
 * @author wx
 * 2024-02-25
 */
@Table("T_CO_TECHNICS_ROUTE_PARAM")
@DataVersion
public class CoTechnicsRouteParam implements BaseDomain {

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
	* 条件符号
	*/
	@Column(name = "CONN_SYMBOL")
	@JsonProperty("connSymbol")
	private String connSymbol;
	/**
	* 条件值
	*/
	@Column(name = "CONN_VALUE")
	@JsonProperty("connValue")
	private String connValue;
	/**
	* 参数编码
	*/
	@Column(name = "PARAM_CODE")
	@JsonProperty("paramCode")
	private String paramCode;
	/**
	* 参数名称
	*/
	@Column(name = "PARAM_NAME")
	@JsonProperty("paramName")
	private String paramName;
	/**
	* 顺序
	*/
	@Column(name = "PARAM_SEQ")
	@JsonProperty("paramSeq")
	private BigDecimal paramSeq;
	/**
	* 参数类型  数据字典  PARAM_TYPE
	*/
	@Column(name = "PARAM_TYPE")
	@JsonProperty("paramType")
	private String paramType;
	/**
	* 流程控制连线ID
	*/
	@Column(name = "RG_ID")
	@JsonProperty("rgId")
	private String rgId;
	/**
	* 工艺ID
	*/
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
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

	public String getConnSymbol() {
		return this.connSymbol;
	}

	public void setConnSymbol(String connSymbol) {
		this.connSymbol = connSymbol;
	}

	public String getConnValue() {
		return this.connValue;
	}

	public void setConnValue(String connValue) {
		this.connValue = connValue;
	}

	public String getParamCode() {
		return this.paramCode;
	}

	public void setParamCode(String paramCode) {
		this.paramCode = paramCode;
	}

	public String getParamName() {
		return this.paramName;
	}

	public void setParamName(String paramName) {
		this.paramName = paramName;
	}

	public BigDecimal getParamSeq() {
		return this.paramSeq;
	}

	public void setParamSeq(BigDecimal paramSeq) {
		this.paramSeq = paramSeq;
	}

	public String getParamType() {
		return this.paramType;
	}

	public void setParamType(String paramType) {
		this.paramType = paramType;
	}

	public String getRgId() {
		return this.rgId;
	}

	public void setRgId(String rgId) {
		this.rgId = rgId;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}