package moredev.wmsinfo.retrievalmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：销售订单明细表模型
 * @author lql
 * 2025-11-24
 */
@Table("T_SALES_ORDER_DETAIL")
@DataVersion
public class SalesOrderDetail implements BaseDomain {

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
	* 交货日期
	*/
	@Column(name = "DELIVERY_DATE")
	@JsonProperty("deliveryDate")
	private Date deliveryDate;
	/**
	* 行号项次
	*/
	@Column(name = "ITEM_SEQ")
	@JsonProperty("itemSeq")
	private BigDecimal itemSeq;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_NUM")
	@JsonProperty("planNum")
	private BigDecimal planNum;
	/**
	* 销售订单ID
	*/
	@Column(name = "SALES_ID")
	@JsonProperty("salesId")
	private String salesId;
	/**
	* 接收数量
	*/
	@Column(name = "RECEIVE_NUM")
	@JsonProperty("receiveNum")
	private BigDecimal receiveNum;
	/**
	* 退料数量
	*/
	@Column(name = "RETURN_QTY")
	@JsonProperty("returnQty")
	private BigDecimal returnQty;
	/**
	* 计量单位组详情ID
	*/
	@Column(name = "UG_DETAIL_ID")
	@JsonProperty("ugDetailId")
	private String ugDetailId;
	/**
	* 已下达数量
	*/
	@Column(name = "ALREADY_NUM")
	@JsonProperty("alreadyNum")
	private BigDecimal alreadyNum;
	/**
	* 本次下达数量
	*/
	@Column(name = "READY_NUM")
	@JsonProperty("readyNum")
	private BigDecimal readyNum;
	/**
	* 特性组合ID
	*/
	@Column(name = "ATTR_GROUP_ID")
	@JsonProperty("attrGroupId")
	private String attrGroupId;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 仓库ID
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
	/**
	* 物料版本号
	*/
	@Column(name = "ITEM_VERSION")
	@JsonProperty("itemVersion")
	private String itemVersion;
	/**
	* 物料状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* ERP计价单位
	*/
	@Column(name = "ERP_PRICE_UNIT")
	@JsonProperty("erpPriceUnit")
	private String erpPriceUnit;
	/**
	* 单价
	*/
	@Column(name = "ERP_PRICE")
	@JsonProperty("erpPrice")
	private BigDecimal erpPrice;
	/**
	* ERP含税单价
	*/
	@Column(name = "ERP_TAX_PRICE")
	@JsonProperty("erpTaxPrice")
	private BigDecimal erpTaxPrice;
	/**
	* ERP税率
	*/
	@Column(name = "ERP_ENTRY_TAX_RATE")
	@JsonProperty("erpEntryTaxRate")
	private BigDecimal erpEntryTaxRate;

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

	public Date getDeliveryDate() {
		return this.deliveryDate;
	}

	public void setDeliveryDate(Date deliveryDate) {
		this.deliveryDate = deliveryDate;
	}

	public BigDecimal getItemSeq() {
		return this.itemSeq;
	}

	public void setItemSeq(BigDecimal itemSeq) {
		this.itemSeq = itemSeq;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public BigDecimal getPlanNum() {
		return this.planNum;
	}

	public void setPlanNum(BigDecimal planNum) {
		this.planNum = planNum;
	}

	public String getSalesId() {
		return this.salesId;
	}

	public void setSalesId(String salesId) {
		this.salesId = salesId;
	}

	public BigDecimal getReceiveNum() {
		return this.receiveNum;
	}

	public void setReceiveNum(BigDecimal receiveNum) {
		this.receiveNum = receiveNum;
	}

	public BigDecimal getReturnQty() {
		return this.returnQty;
	}

	public void setReturnQty(BigDecimal returnQty) {
		this.returnQty = returnQty;
	}

	public String getUgDetailId() {
		return this.ugDetailId;
	}

	public void setUgDetailId(String ugDetailId) {
		this.ugDetailId = ugDetailId;
	}

	public BigDecimal getAlreadyNum() {
		return this.alreadyNum;
	}

	public void setAlreadyNum(BigDecimal alreadyNum) {
		this.alreadyNum = alreadyNum;
	}

	public BigDecimal getReadyNum() {
		return this.readyNum;
	}

	public void setReadyNum(BigDecimal readyNum) {
		this.readyNum = readyNum;
	}

	public String getAttrGroupId() {
		return this.attrGroupId;
	}

	public void setAttrGroupId(String attrGroupId) {
		this.attrGroupId = attrGroupId;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public String getItemVersion() {
		return this.itemVersion;
	}

	public void setItemVersion(String itemVersion) {
		this.itemVersion = itemVersion;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getErpPriceUnit() {
		return this.erpPriceUnit;
	}

	public void setErpPriceUnit(String erpPriceUnit) {
		this.erpPriceUnit = erpPriceUnit;
	}

	public BigDecimal getErpPrice() {
		return this.erpPrice;
	}

	public void setErpPrice(BigDecimal erpPrice) {
		this.erpPrice = erpPrice;
	}

	public BigDecimal getErpTaxPrice() {
		return this.erpTaxPrice;
	}

	public void setErpTaxPrice(BigDecimal erpTaxPrice) {
		this.erpTaxPrice = erpTaxPrice;
	}

	public BigDecimal getErpEntryTaxRate() {
		return this.erpEntryTaxRate;
	}

	public void setErpEntryTaxRate(BigDecimal erpEntryTaxRate) {
		this.erpEntryTaxRate = erpEntryTaxRate;
	}


}