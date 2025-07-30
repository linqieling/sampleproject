package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制具操作履历模型
 * @author yly
 * 2024-02-25
 */
@Table("T_FIXTURE_OP_INFO_LOG")
@DataVersion
public class FixtureOpInfoLog implements BaseDomain {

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
	* 左上张力 N/cm
	*/
	@Column(name = "TENSION_LT")
	@JsonProperty("tensionLt")
	private BigDecimal tensionLt;
	/**
	* 左下张力 N/cm
	*/
	@Column(name = "TENSION_LB")
	@JsonProperty("tensionLb")
	private BigDecimal tensionLb;
	/**
	* 中心张力 N/cm
	*/
	@Column(name = "TENSION_C")
	@JsonProperty("tensionC")
	private BigDecimal tensionC;
	/**
	* 右上张力 N/cm
	*/
	@Column(name = "TENSION_RT")
	@JsonProperty("tensionRt")
	private BigDecimal tensionRt;
	/**
	* 右下张力 N/cm
	*/
	@Column(name = "TENSION_RB")
	@JsonProperty("tensionRb")
	private BigDecimal tensionRb;
	/**
	* 平整度
	*/
	@Column(name = "FLATNESS")
	@JsonProperty("flatness")
	private BigDecimal flatness;
	/**
	* 厚度
	*/
	@Column(name = "TINCKNESS")
	@JsonProperty("tinckness")
	private BigDecimal tinckness;
	/**
	* 操作时间
	*/
	@Column(name = "OPERATE_TIME")
	@JsonProperty("operateTime")
	private Date operateTime;
	/**
	* 制具SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 操作编码
	*/
	@Column(name = "OPERATE_CODE")
	@JsonProperty("operateCode")
	private String operateCode;
	/**
	* 制具类型
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 制具料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具规格
	*/
	@Column(name = "ITEM_SPE")
	@JsonProperty("itemSpe")
	private String itemSpe;
	/**
	* 制具名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 供应商
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 操作人
	*/
	@Column(name = "OPERATE_USER")
	@JsonProperty("operateUser")
	private String operateUser;
	/**
	* 操作方式
	*/
	@Column(name = "OPERATE_METHOD")
	@JsonProperty("operateMethod")
	private String operateMethod;
	/**
	* 操作类型
	*/
	@Column(name = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 采购单
	*/
	@Column(name = "ORDERS")
	@JsonProperty("orders")
	private String orders;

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

	public BigDecimal getTensionLt() {
		return this.tensionLt;
	}

	public void setTensionLt(BigDecimal tensionLt) {
		this.tensionLt = tensionLt;
	}

	public BigDecimal getTensionLb() {
		return this.tensionLb;
	}

	public void setTensionLb(BigDecimal tensionLb) {
		this.tensionLb = tensionLb;
	}

	public BigDecimal getTensionC() {
		return this.tensionC;
	}

	public void setTensionC(BigDecimal tensionC) {
		this.tensionC = tensionC;
	}

	public BigDecimal getTensionRt() {
		return this.tensionRt;
	}

	public void setTensionRt(BigDecimal tensionRt) {
		this.tensionRt = tensionRt;
	}

	public BigDecimal getTensionRb() {
		return this.tensionRb;
	}

	public void setTensionRb(BigDecimal tensionRb) {
		this.tensionRb = tensionRb;
	}

	public BigDecimal getFlatness() {
		return this.flatness;
	}

	public void setFlatness(BigDecimal flatness) {
		this.flatness = flatness;
	}

	public BigDecimal getTinckness() {
		return this.tinckness;
	}

	public void setTinckness(BigDecimal tinckness) {
		this.tinckness = tinckness;
	}

	public Date getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Date operateTime) {
		this.operateTime = operateTime;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getOperateCode() {
		return this.operateCode;
	}

	public void setOperateCode(String operateCode) {
		this.operateCode = operateCode;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSpe() {
		return this.itemSpe;
	}

	public void setItemSpe(String itemSpe) {
		this.itemSpe = itemSpe;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getOperateUser() {
		return this.operateUser;
	}

	public void setOperateUser(String operateUser) {
		this.operateUser = operateUser;
	}

	public String getOperateMethod() {
		return this.operateMethod;
	}

	public void setOperateMethod(String operateMethod) {
		this.operateMethod = operateMethod;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getOrders() {
		return this.orders;
	}

	public void setOrders(String orders) {
		this.orders = orders;
	}


}