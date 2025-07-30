package com.more.buss.db.wms.receive;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：物料条码打印记录模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_CO_ITEM_PRINT_INFO")
@DataVersion
public class CoItemPrintInfo implements BaseDomain {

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
	* 客户编码
	*/
	@Column(name = "CUST_CODE")
	@JsonProperty("custCode")
	private String custCode;
	/**
	* 日期码
	*/
	@Column(name = "DATE_CODE")
	@JsonProperty("dateCode")
	private String dateCode;
	/**
	* 09码
	*/
	@Column(name = "DIDSN")
	@JsonProperty("didsn")
	private String didsn;
	/**
	* 工厂代码
	*/
	@Column(name = "FACTORY_CODE")
	@JsonProperty("factoryCode")
	private String factoryCode;
	/**
	* 采购入库单
	*/
	@Column(name = "IN_DOC")
	@JsonProperty("inDoc")
	private String inDoc;
	/**
	* 是否校验Y||N
	*/
	@Column(name = "IS_CHECK")
	@JsonProperty("isCheck")
	private String isCheck;
	/**
	* 是否打印并入库
	*/
	@Column(name = "IS_RECEIVE")
	@JsonProperty("isReceive")
	private String isReceive;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 原厂料号
	*/
	@Column(name = "ITEM_CODE_RAW")
	@JsonProperty("itemCodeRaw")
	private String itemCodeRaw;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料行
	*/
	@Column(name = "ITEM_SEQ")
	@JsonProperty("itemSeq")
	private BigDecimal itemSeq;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 原厂SN
	*/
	@Column(name = "ITEM_SN_RAW")
	@JsonProperty("itemSnRaw")
	private String itemSnRaw;
	/**
	* 批次号
	*/
	@Column(name = "LOT_NO")
	@JsonProperty("lotNo")
	private String lotNo;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 厂商代码
	*/
	@Column(name = "MF_CODE")
	@JsonProperty("mfCode")
	private String mfCode;
	/**
	* 采购单号
	*/
	@Column(name = "PO_DOC")
	@JsonProperty("poDoc")
	private String poDoc;
	/**
	* 打印来源数据字典:PRINT_SOURCE
	*/
	@Column(name = "PRINT_SOURCE")
	@JsonProperty("printSource")
	private String printSource;
	/**
	* MP码
	*/
	@Column(name = "PSN")
	@JsonProperty("psn")
	private String psn;
	/**
	* 库存组织
	*/
	@Column(name = "STOCK_ORG")
	@JsonProperty("stockOrg")
	private String stockOrg;
	/**
	* 供应商编码
	*/
	@Column(name = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;
	/**
	* 模板ID
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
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

	public String getCustCode() {
		return this.custCode;
	}

	public void setCustCode(String custCode) {
		this.custCode = custCode;
	}

	public String getDateCode() {
		return this.dateCode;
	}

	public void setDateCode(String dateCode) {
		this.dateCode = dateCode;
	}

	public String getDidsn() {
		return this.didsn;
	}

	public void setDidsn(String didsn) {
		this.didsn = didsn;
	}

	public String getFactoryCode() {
		return this.factoryCode;
	}

	public void setFactoryCode(String factoryCode) {
		this.factoryCode = factoryCode;
	}

	public String getInDoc() {
		return this.inDoc;
	}

	public void setInDoc(String inDoc) {
		this.inDoc = inDoc;
	}

	public String getIsCheck() {
		return this.isCheck;
	}

	public void setIsCheck(String isCheck) {
		this.isCheck = isCheck;
	}

	public String getIsReceive() {
		return this.isReceive;
	}

	public void setIsReceive(String isReceive) {
		this.isReceive = isReceive;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemCodeRaw() {
		return this.itemCodeRaw;
	}

	public void setItemCodeRaw(String itemCodeRaw) {
		this.itemCodeRaw = itemCodeRaw;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public BigDecimal getItemSeq() {
		return this.itemSeq;
	}

	public void setItemSeq(BigDecimal itemSeq) {
		this.itemSeq = itemSeq;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemSnRaw() {
		return this.itemSnRaw;
	}

	public void setItemSnRaw(String itemSnRaw) {
		this.itemSnRaw = itemSnRaw;
	}

	public String getLotNo() {
		return this.lotNo;
	}

	public void setLotNo(String lotNo) {
		this.lotNo = lotNo;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMfCode() {
		return this.mfCode;
	}

	public void setMfCode(String mfCode) {
		this.mfCode = mfCode;
	}

	public String getPoDoc() {
		return this.poDoc;
	}

	public void setPoDoc(String poDoc) {
		this.poDoc = poDoc;
	}

	public String getPrintSource() {
		return this.printSource;
	}

	public void setPrintSource(String printSource) {
		this.printSource = printSource;
	}

	public String getPsn() {
		return this.psn;
	}

	public void setPsn(String psn) {
		this.psn = psn;
	}

	public String getStockOrg() {
		return this.stockOrg;
	}

	public void setStockOrg(String stockOrg) {
		this.stockOrg = stockOrg;
	}

	public String getSupplierCode() {
		return this.supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}