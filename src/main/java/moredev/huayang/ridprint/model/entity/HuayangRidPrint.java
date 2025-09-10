package moredev.huayang.ridprint.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：华阳RID打印标签记录表模型
 * @author ljl
 * 2025-09-09
 */
@Table("T_HUAYANG_RID_PRINT")
@DataVersion
public class HuayangRidPrint implements BaseDomain {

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
	* 标签SN
	*/
	@Column(name = "PRODUCTION_SN")
	@JsonProperty("productionSn")
	private String productionSn;
	/**
	* 数量
	*/
	@Column(name = "PRODUCTION_NUM")
	@JsonProperty("productionNum")
	private BigDecimal productionNum;
	/**
	* 华阳物料ID
	*/
	@Column(name = "HUAYANG_ITEM_ID")
	@JsonProperty("huayangItemId")
	private String huayangItemId;
	/**
	* 零件号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 出货日期
	*/
	@Column(name = "SHIPPING_DATE")
	@JsonProperty("shippingDate")
	private Date shippingDate;
	/**
	* rid编码
	*/
	@Column(name = "RID_SN")
	@JsonProperty("ridSn")
	private String ridSn;
	/**
	* 供应商编码
	*/
	@Column(name = "SUP_CODE")
	@JsonProperty("supCode")
	private String supCode;
	/**
	* 供应商物料编码
	*/
	@Column(name = "SUP_ITEM_CODE")
	@JsonProperty("supItemCode")
	private String supItemCode;
	/**
	* L/N编码
	*/
	@Column(name = "LN_SN")
	@JsonProperty("lnSn")
	private String lnSn;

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

	public String getProductionSn() {
		return this.productionSn;
	}

	public void setProductionSn(String productionSn) {
		this.productionSn = productionSn;
	}

	public BigDecimal getProductionNum() {
		return this.productionNum;
	}

	public void setProductionNum(BigDecimal productionNum) {
		this.productionNum = productionNum;
	}

	public String getHuayangItemId() {
		return this.huayangItemId;
	}

	public void setHuayangItemId(String huayangItemId) {
		this.huayangItemId = huayangItemId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public Date getShippingDate() {
		return this.shippingDate;
	}

	public void setShippingDate(Date shippingDate) {
		this.shippingDate = shippingDate;
	}

	public String getRidSn() {
		return this.ridSn;
	}

	public void setRidSn(String ridSn) {
		this.ridSn = ridSn;
	}

	public String getSupCode() {
		return this.supCode;
	}

	public void setSupCode(String supCode) {
		this.supCode = supCode;
	}

	public String getSupItemCode() {
		return this.supItemCode;
	}

	public void setSupItemCode(String supItemCode) {
		this.supItemCode = supItemCode;
	}

	public String getLnSn() {
		return this.lnSn;
	}

	public void setLnSn(String lnSn) {
		this.lnSn = lnSn;
	}


}