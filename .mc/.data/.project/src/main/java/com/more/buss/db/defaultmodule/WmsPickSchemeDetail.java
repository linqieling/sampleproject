package com.more.buss.db.defaultmodule;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：拣货方案明细表模型
 * @author lgh
 * 2024-02-25
 */
@Table("T_WMS_PICK_SCHEME_DETAIL")
@DataVersion
public class WmsPickSchemeDetail implements BaseDomain {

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
	* FIFO放宽天数
	*/
	@Column(name = "FIFO_DAY")
	@JsonProperty("fifoDay")
	private BigDecimal fifoDay;
	/**
	* 方案ID
	*/
	@Column(name = "SCHEME_ID")
	@JsonProperty("schemeId")
	private String schemeId;
	/**
	* 策略顺序
	*/
	@Column(name = "ORDER_BY")
	@JsonProperty("orderBy")
	private BigDecimal orderBy;
	/**
	* 策略代码
	*/
	@Column(name = "TACTICS_SN")
	@JsonProperty("tacticsSn")
	private String tacticsSn;
	/**
	* 策略名称
	*/
	@Column(name = "TACTICS_NAME")
	@JsonProperty("tacticsName")
	private String tacticsName;
	/**
	* 策略描述
	*/
	@Column(name = "TACTICS_DESC")
	@JsonProperty("tacticsDesc")
	private String tacticsDesc;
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

	public BigDecimal getFifoDay() {
		return this.fifoDay;
	}

	public void setFifoDay(BigDecimal fifoDay) {
		this.fifoDay = fifoDay;
	}

	public String getSchemeId() {
		return this.schemeId;
	}

	public void setSchemeId(String schemeId) {
		this.schemeId = schemeId;
	}

	public BigDecimal getOrderBy() {
		return this.orderBy;
	}

	public void setOrderBy(BigDecimal orderBy) {
		this.orderBy = orderBy;
	}

	public String getTacticsSn() {
		return this.tacticsSn;
	}

	public void setTacticsSn(String tacticsSn) {
		this.tacticsSn = tacticsSn;
	}

	public String getTacticsName() {
		return this.tacticsName;
	}

	public void setTacticsName(String tacticsName) {
		this.tacticsName = tacticsName;
	}

	public String getTacticsDesc() {
		return this.tacticsDesc;
	}

	public void setTacticsDesc(String tacticsDesc) {
		this.tacticsDesc = tacticsDesc;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}