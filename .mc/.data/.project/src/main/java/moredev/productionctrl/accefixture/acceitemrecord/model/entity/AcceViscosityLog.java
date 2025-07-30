package moredev.productionctrl.accefixture.acceitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_辅料粘力测试表模型
 * @author lgh
 * 2024-02-25
 */
@Table("T_ACCE_VISCOSITY_LOG")
@DataVersion
public class AcceViscosityLog implements BaseDomain {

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
	* 辅料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 辅料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 粘力下限
	*/
	@Column(name = "VISCOSITY_MIN")
	@JsonProperty("viscosityMin")
	private BigDecimal viscosityMin;
	/**
	* 粘力上限
	*/
	@Column(name = "VISCOSITY_MAX")
	@JsonProperty("viscosityMax")
	private BigDecimal viscosityMax;
	/**
	* 粘力测试值
	*/
	@Column(name = "VISCOSITY_VALUE")
	@JsonProperty("viscosityValue")
	private BigDecimal viscosityValue;
	/**
	* 粘力测试结果
	*/
	@Column(name = "VISCOSITY_RESULT")
	@JsonProperty("viscosityResult")
	private String viscosityResult;
	/**
	* 粘力测试时间
	*/
	@Column(name = "VISCOSITY_TIME")
	@JsonProperty("viscosityTime")
	private Date viscosityTime;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public BigDecimal getViscosityMin() {
		return this.viscosityMin;
	}

	public void setViscosityMin(BigDecimal viscosityMin) {
		this.viscosityMin = viscosityMin;
	}

	public BigDecimal getViscosityMax() {
		return this.viscosityMax;
	}

	public void setViscosityMax(BigDecimal viscosityMax) {
		this.viscosityMax = viscosityMax;
	}

	public BigDecimal getViscosityValue() {
		return this.viscosityValue;
	}

	public void setViscosityValue(BigDecimal viscosityValue) {
		this.viscosityValue = viscosityValue;
	}

	public String getViscosityResult() {
		return this.viscosityResult;
	}

	public void setViscosityResult(String viscosityResult) {
		this.viscosityResult = viscosityResult;
	}

	public Date getViscosityTime() {
		return this.viscosityTime;
	}

	public void setViscosityTime(Date viscosityTime) {
		this.viscosityTime = viscosityTime;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}