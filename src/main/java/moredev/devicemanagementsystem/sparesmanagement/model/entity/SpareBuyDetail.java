package moredev.devicemanagementsystem.sparesmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_备件申购明细模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_SPARE_BUY_DETAIL")
@DataVersion
public class SpareBuyDetail implements BaseDomain {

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
	* 品牌
	*/
	@Column(name = "BRAND")
	@JsonProperty("brand")
	private String brand;
	/**
	* 采购单号
	*/
	@Column(name = "BUY_SN")
	@JsonProperty("buySn")
	private String buySn;
	/**
	* 核定数量
	*/
	@Column(name = "CHECK_NUM")
	@JsonProperty("checkNum")
	private BigDecimal checkNum;
	/**
	* 周期
	*/
	@Column(name = "CYCLE")
	@JsonProperty("cycle")
	private String cycle;
	/**
	* 申购数量
	*/
	@Column(name = "DECLARE_NUM")
	@JsonProperty("declareNum")
	private BigDecimal declareNum;
	/**
	* 申请人
	*/
	@Column(name = "DECLARE_PERSON")
	@JsonProperty("declarePerson")
	private String declarePerson;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 回厂时间
	*/
	@Column(name = "RETURN_TIME")
	@JsonProperty("returnTime")
	private Date returnTime;
	/**
	* 备件名称
	*/
	@Column(name = "SPARE_NAME")
	@JsonProperty("spareName")
	private String spareName;
	/**
	* 备件料号
	*/
	@Column(name = "SPARE_SN")
	@JsonProperty("spareSn")
	private String spareSn;
	/**
	* 备件规格
	*/
	@Column(name = "SPARE_SPEC")
	@JsonProperty("spareSpec")
	private String spareSpec;
	/**
	* 单位
	*/
	@Column(name = "UNIT")
	@JsonProperty("unit")
	private String unit;
	/**
	* 用途
	*/
	@Column(name = "USE")
	@JsonProperty("use")
	private String use;
	/**
	* 经营体/车间
	*/
	@Column(name = "WORKSHOP")
	@JsonProperty("workshop")
	private String workshop;
	/**
	* 备件采购单ID
	*/
	@Column(name = "WSB_ID")
	@JsonProperty("wsbId")
	private String wsbId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 备件id
	*/
	@Column(name = "SPARE_ID")
	@JsonProperty("spareId")
	private String spareId;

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

	public String getBrand() {
		return this.brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getBuySn() {
		return this.buySn;
	}

	public void setBuySn(String buySn) {
		this.buySn = buySn;
	}

	public BigDecimal getCheckNum() {
		return this.checkNum;
	}

	public void setCheckNum(BigDecimal checkNum) {
		this.checkNum = checkNum;
	}

	public String getCycle() {
		return this.cycle;
	}

	public void setCycle(String cycle) {
		this.cycle = cycle;
	}

	public BigDecimal getDeclareNum() {
		return this.declareNum;
	}

	public void setDeclareNum(BigDecimal declareNum) {
		this.declareNum = declareNum;
	}

	public String getDeclarePerson() {
		return this.declarePerson;
	}

	public void setDeclarePerson(String declarePerson) {
		this.declarePerson = declarePerson;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Date getReturnTime() {
		return this.returnTime;
	}

	public void setReturnTime(Date returnTime) {
		this.returnTime = returnTime;
	}

	public String getSpareName() {
		return this.spareName;
	}

	public void setSpareName(String spareName) {
		this.spareName = spareName;
	}

	public String getSpareSn() {
		return this.spareSn;
	}

	public void setSpareSn(String spareSn) {
		this.spareSn = spareSn;
	}

	public String getSpareSpec() {
		return this.spareSpec;
	}

	public void setSpareSpec(String spareSpec) {
		this.spareSpec = spareSpec;
	}

	public String getUnit() {
		return this.unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getUse() {
		return this.use;
	}

	public void setUse(String use) {
		this.use = use;
	}

	public String getWorkshop() {
		return this.workshop;
	}

	public void setWorkshop(String workshop) {
		this.workshop = workshop;
	}

	public String getWsbId() {
		return this.wsbId;
	}

	public void setWsbId(String wsbId) {
		this.wsbId = wsbId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getSpareId() {
		return this.spareId;
	}

	public void setSpareId(String spareId) {
		this.spareId = spareId;
	}


}