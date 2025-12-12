package moredev.ldgclass.label.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：KSK标签打印记录模型
 * @author diguang.li
 * 2025-12-10
 */
@Table("T_KSK_LABEL_PRINT")
@DataVersion
public class KskLabelPrint implements BaseDomain {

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
	* 送货单号
	*/
	@Column(name = "DELIVERY_NO")
	@JsonProperty("deliveryNo")
	private String deliveryNo;
	/**
	* KSK零件号
	*/
	@Column(name = "KSK_CODE")
	@JsonProperty("kskCode")
	private String kskCode;
	/**
	* 数量
	*/
	@Column(name = "QTY")
	@JsonProperty("qty")
	private BigDecimal qty;
	/**
	* 供应商编码
	*/
	@Column(name = "SUPPLIER_NO", defaultValue = "VFLYTEC-CN")
	@JsonProperty("supplierNo")
	private String supplierNo;
	/**
	* 随机码
	*/
	@Column(name = "PACKAGE_NO")
	@JsonProperty("packageNo")
	private String packageNo;
	/**
	* 扫描送货单号
	*/
	@Column(name = "DELIVERY_NO_SCAN")
	@JsonProperty("deliveryNoScan")
	private String deliveryNoScan;
	/**
	* 扫描KSK零件号
	*/
	@Column(name = "KSK_CODE_SCAN")
	@JsonProperty("kskCodeScan")
	private String kskCodeScan;
	/**
	* 扫描数量
	*/
	@Column(name = "QTY_SCAN")
	@JsonProperty("qtyScan")
	private String qtyScan;
	/**
	* 扫描供应商编码
	*/
	@Column(name = "SUPPLIER_NO_SCAN", defaultValue = "VFLYTEC-CN")
	@JsonProperty("supplierNoScan")
	private String supplierNoScan;
	/**
	* 扫描随机码
	*/
	@Column(name = "PACKAGE_NO_SCAN")
	@JsonProperty("packageNoScan")
	private String packageNoScan;
	/**
	* 翼连零件
	*/
	@Column(name = "ITEM")
	@JsonProperty("item")
	private String item;
	/**
	* 翼连条码
	*/
	@Column(name = "FL_SN")
	@JsonProperty("flSn")
	private String flSn;
	/**
	* 品名描述
	*/
	@Column(name = "REMARK")
	@JsonProperty("remark")
	private String remark;
	/**
	* 交货数量
	*/
	@Column(name = "SUM_QTY")
	@JsonProperty("sumQty")
	private BigDecimal sumQty;
	/**
	* 是否分了箱(0否1是)
	*/
	@Column(name = "IS_SPLIT", defaultValue = "0")
	@JsonProperty("isSplit")
	private String isSplit;
	/**
	* 总箱ID
	*/
	@Column(name = "TOTAL_ID")
	@JsonProperty("totalId")
	private String totalId;
	/**
	* 条码范围
	*/
	@Column(name = "SN_RANGE")
	@JsonProperty("snRange")
	private String snRange;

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

	public String getDeliveryNo() {
		return this.deliveryNo;
	}

	public void setDeliveryNo(String deliveryNo) {
		this.deliveryNo = deliveryNo;
	}

	public String getKskCode() {
		return this.kskCode;
	}

	public void setKskCode(String kskCode) {
		this.kskCode = kskCode;
	}

	public BigDecimal getQty() {
		return this.qty;
	}

	public void setQty(BigDecimal qty) {
		this.qty = qty;
	}

	public String getSupplierNo() {
		return this.supplierNo;
	}

	public void setSupplierNo(String supplierNo) {
		this.supplierNo = supplierNo;
	}

	public String getPackageNo() {
		return this.packageNo;
	}

	public void setPackageNo(String packageNo) {
		this.packageNo = packageNo;
	}

	public String getDeliveryNoScan() {
		return this.deliveryNoScan;
	}

	public void setDeliveryNoScan(String deliveryNoScan) {
		this.deliveryNoScan = deliveryNoScan;
	}

	public String getKskCodeScan() {
		return this.kskCodeScan;
	}

	public void setKskCodeScan(String kskCodeScan) {
		this.kskCodeScan = kskCodeScan;
	}

	public String getQtyScan() {
		return this.qtyScan;
	}

	public void setQtyScan(String qtyScan) {
		this.qtyScan = qtyScan;
	}

	public String getSupplierNoScan() {
		return this.supplierNoScan;
	}

	public void setSupplierNoScan(String supplierNoScan) {
		this.supplierNoScan = supplierNoScan;
	}

	public String getPackageNoScan() {
		return this.packageNoScan;
	}

	public void setPackageNoScan(String packageNoScan) {
		this.packageNoScan = packageNoScan;
	}

	public String getItem() {
		return this.item;
	}

	public void setItem(String item) {
		this.item = item;
	}

	public String getFlSn() {
		return this.flSn;
	}

	public void setFlSn(String flSn) {
		this.flSn = flSn;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public BigDecimal getSumQty() {
		return this.sumQty;
	}

	public void setSumQty(BigDecimal sumQty) {
		this.sumQty = sumQty;
	}

	public String getIsSplit() {
		return this.isSplit;
	}

	public void setIsSplit(String isSplit) {
		this.isSplit = isSplit;
	}

	public String getTotalId() {
		return this.totalId;
	}

	public void setTotalId(String totalId) {
		this.totalId = totalId;
	}

	public String getSnRange() {
		return this.snRange;
	}

	public void setSnRange(String snRange) {
		this.snRange = snRange;
	}


}