package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制具保养信息模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_FIXTURE_MAINTAIN_INFO")
@DataVersion
public class FixtureMaintainInfo implements BaseDomain {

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
	* 平整度 μm
	*/
	@Column(name = "FLATNESS")
	@JsonProperty("flatness")
	private BigDecimal flatness;
	/**
	* 制具料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具料号ID(物料ID)
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 制具SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 保养时间
	*/
	@Column(name = "MAINTAIN_TIME")
	@JsonProperty("maintainTime")
	private Date maintainTime;
	/**
	* 保养人
	*/
	@Column(name = "MAINTAIN_USER")
	@JsonProperty("maintainUser")
	private String maintainUser;
	/**
	* 中心张力 N/cm
	*/
	@Column(name = "TENSION_C")
	@JsonProperty("tensionC")
	private BigDecimal tensionC;
	/**
	* 左下张力 N/cm
	*/
	@Column(name = "TENSION_LB")
	@JsonProperty("tensionLb")
	private BigDecimal tensionLb;
	/**
	* 左上张力 N/cm
	*/
	@Column(name = "TENSION_LT")
	@JsonProperty("tensionLt")
	private BigDecimal tensionLt;
	/**
	* 右下张力 N/cm
	*/
	@Column(name = "TENSION_RB")
	@JsonProperty("tensionRb")
	private BigDecimal tensionRb;
	/**
	* 右上张力 N/cm
	*/
	@Column(name = "TENSION_RT")
	@JsonProperty("tensionRt")
	private BigDecimal tensionRt;
	/**
	* 厚度 μm
	*/
	@Column(name = "TINCKNESS")
	@JsonProperty("tinckness")
	private BigDecimal tinckness;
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

	public BigDecimal getFlatness() {
		return this.flatness;
	}

	public void setFlatness(BigDecimal flatness) {
		this.flatness = flatness;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public Date getMaintainTime() {
		return this.maintainTime;
	}

	public void setMaintainTime(Date maintainTime) {
		this.maintainTime = maintainTime;
	}

	public String getMaintainUser() {
		return this.maintainUser;
	}

	public void setMaintainUser(String maintainUser) {
		this.maintainUser = maintainUser;
	}

	public BigDecimal getTensionC() {
		return this.tensionC;
	}

	public void setTensionC(BigDecimal tensionC) {
		this.tensionC = tensionC;
	}

	public BigDecimal getTensionLb() {
		return this.tensionLb;
	}

	public void setTensionLb(BigDecimal tensionLb) {
		this.tensionLb = tensionLb;
	}

	public BigDecimal getTensionLt() {
		return this.tensionLt;
	}

	public void setTensionLt(BigDecimal tensionLt) {
		this.tensionLt = tensionLt;
	}

	public BigDecimal getTensionRb() {
		return this.tensionRb;
	}

	public void setTensionRb(BigDecimal tensionRb) {
		this.tensionRb = tensionRb;
	}

	public BigDecimal getTensionRt() {
		return this.tensionRt;
	}

	public void setTensionRt(BigDecimal tensionRt) {
		this.tensionRt = tensionRt;
	}

	public BigDecimal getTinckness() {
		return this.tinckness;
	}

	public void setTinckness(BigDecimal tinckness) {
		this.tinckness = tinckness;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}