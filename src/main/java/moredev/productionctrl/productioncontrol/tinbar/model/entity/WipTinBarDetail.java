package moredev.productionctrl.productioncontrol.tinbar.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：锡条详情信息模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_WIP_TIN_BAR_DETAIL")
@DataVersion
public class WipTinBarDetail implements BaseDomain {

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
	@Column(name = "TIN_ID")
	@JsonProperty("tinId")
	private String tinId;
	/**
	* 锡条料号ID
	*/
	@Column(name = "TIN_ITEM_CODE_ID")
	@JsonProperty("tinItemCodeId")
	private String tinItemCodeId;
	/**
	* 锡条数量
	*/
	@Column(name = "TIN_QTY")
	@JsonProperty("tinQty")
	private BigDecimal tinQty;
	/**
	* 锡条SN
	*/
	@Column(name = "TIN_SN")
	@JsonProperty("tinSn")
	private String tinSn;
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

	public String getTinId() {
		return this.tinId;
	}

	public void setTinId(String tinId) {
		this.tinId = tinId;
	}

	public String getTinItemCodeId() {
		return this.tinItemCodeId;
	}

	public void setTinItemCodeId(String tinItemCodeId) {
		this.tinItemCodeId = tinItemCodeId;
	}

	public BigDecimal getTinQty() {
		return this.tinQty;
	}

	public void setTinQty(BigDecimal tinQty) {
		this.tinQty = tinQty;
	}

	public String getTinSn() {
		return this.tinSn;
	}

	public void setTinSn(String tinSn) {
		this.tinSn = tinSn;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}