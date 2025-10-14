package moredev.ldgclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：自动机工位参数表模型
 * @author diguang.li
 * 2025-09-11
 */
@Table("T_SC_ZDJ_WORKCS")
@DataVersion
public class ScZdjWorkcs implements BaseDomain {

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
	* 自动机ID
	*/
	@Column(name = "ZDJ_ID")
	@JsonProperty("zdjId")
	private String zdjId;
	/**
	* 自动机工位ID
	*/
	@Column(name = "ZDJ_WORK_ID")
	@JsonProperty("zdjWorkId")
	private String zdjWorkId;
	/**
	* 参数编码
	*/
	@Column(name = "CS_CODE")
	@JsonProperty("csCode")
	private String csCode;
	/**
	* 参数名称
	*/
	@Column(name = "CS_NAME")
	@JsonProperty("csName")
	private String csName;
	/**
	* 数据类型（博之旺）
	*/
	@Column(name = "CS_TYPE")
	@JsonProperty("csType")
	private String csType;
	/**
	* 小数位
	*/
	@Column(name = "DECIMAL_PLACES")
	@JsonProperty("decimalPlaces")
	private BigDecimal decimalPlaces;
	/**
	* 是否关键参数
	*/
	@Column(name = "IS_KEYCS")
	@JsonProperty("isKeycs")
	private String isKeycs;
	/**
	* 工站号
	*/
	@Column(name = "WORKSTATION_NO")
	@JsonProperty("workstationNo")
	private BigDecimal workstationNo;
	/**
	* 工站名称
	*/
	@Column(name = "WORKSTATION_NAME")
	@JsonProperty("workstationName")
	private String workstationName;
	/**
	* 配方
	*/
	@Column(name = "ZDJ_METHOD")
	@JsonProperty("zdjMethod")
	private String zdjMethod;
	/**
	* 参数值
	*/
	@Column(name = "CS_VALUE")
	@JsonProperty("csValue")
	private String csValue;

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

	public String getZdjId() {
		return this.zdjId;
	}

	public void setZdjId(String zdjId) {
		this.zdjId = zdjId;
	}

	public String getZdjWorkId() {
		return this.zdjWorkId;
	}

	public void setZdjWorkId(String zdjWorkId) {
		this.zdjWorkId = zdjWorkId;
	}

	public String getCsCode() {
		return this.csCode;
	}

	public void setCsCode(String csCode) {
		this.csCode = csCode;
	}

	public String getCsName() {
		return this.csName;
	}

	public void setCsName(String csName) {
		this.csName = csName;
	}

	public String getCsType() {
		return this.csType;
	}

	public void setCsType(String csType) {
		this.csType = csType;
	}

	public BigDecimal getDecimalPlaces() {
		return this.decimalPlaces;
	}

	public void setDecimalPlaces(BigDecimal decimalPlaces) {
		this.decimalPlaces = decimalPlaces;
	}

	public String getIsKeycs() {
		return this.isKeycs;
	}

	public void setIsKeycs(String isKeycs) {
		this.isKeycs = isKeycs;
	}

	public BigDecimal getWorkstationNo() {
		return this.workstationNo;
	}

	public void setWorkstationNo(BigDecimal workstationNo) {
		this.workstationNo = workstationNo;
	}

	public String getWorkstationName() {
		return this.workstationName;
	}

	public void setWorkstationName(String workstationName) {
		this.workstationName = workstationName;
	}

	public String getZdjMethod() {
		return this.zdjMethod;
	}

	public void setZdjMethod(String zdjMethod) {
		this.zdjMethod = zdjMethod;
	}

	public String getCsValue() {
		return this.csValue;
	}

	public void setCsValue(String csValue) {
		this.csValue = csValue;
	}


}